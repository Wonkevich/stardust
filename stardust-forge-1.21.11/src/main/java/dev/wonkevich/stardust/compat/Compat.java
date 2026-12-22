package dev.wonkevich.stardust.compat;

import org.joml.Matrix4f;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.contextualbar.ContextualBarRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import dev.wonkevich.stardust.Stardust;

/** То, что отличается между версиями игры. */
public final class Compat {
	/** Текстура ванильных шариков опыта: 64x64, 11 иконок 16x16 по ценности. */
	public static final Identifier ORB_TEXTURE = Identifier.withDefaultNamespace("textures/entity/experience_orb.png");
	/** Где в текстурах игры заливка полоски опыта: файл и доли (u0, v0, u1, v1). */
	public static final Identifier XP_BAR_TEXTURE = Identifier.withDefaultNamespace("textures/gui/sprites/hud/experience_bar_progress.png");
	public static final float[] XP_BAR_REGION = {0f, 0f, 1f, 1f};
	private static RenderType comet;

	private Compat() {
	}

	/** Кометы: светятся, складываясь с фоном, как молния, не пишут глубину и видны с обеих сторон. */
	public static RenderType cometRenderType() {
		if (comet != null) {
			return comet;
		}

		try {
			comet = CometTypes.comet();
		} catch (Throwable t) {
			Stardust.LOGGER.warn("Stardust: own render type failed, using lightning", t);
			comet = RenderTypes.lightning();
		}

		return comet;
	}

	/** Как у ванильного шарика опыта. */
	public static RenderType orbRenderType() {
		return RenderTypes.itemEntityTranslucentCull(ORB_TEXTURE);
	}

	public static void orbVertex(VertexConsumer vc, PoseStack.Pose p, float x, float y, int r, int g, int b, float u, float v, int light) {
		vc.addVertex(p, x, y, 0f).setColor(r, g, b, 128).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
				.setNormal(p, 0f, 1f, 0f);
	}

	/** Проекция камеры: по ней считается, где на экране точка мира. */
	public static Matrix4f projection() {
		Minecraft mc = Minecraft.getInstance();
		return mc.gameRenderer.getProjectionMatrix(mc.options.fov().get().floatValue());
	}

	public static Screen screen(Minecraft mc) {
		return mc.screen;
	}

	public static void setScreen(Minecraft mc, Screen screen) {
		mc.setScreen(screen);
	}

	public static int selectedSlot(LocalPlayer p) {
		return p.getInventory().getSelectedSlot();
	}

	public static float mouseGuiX(Minecraft mc) {
		return (float) (mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth());
	}

	public static float mouseGuiY(Minecraft mc) {
		return (float) (mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight());
	}

	/** Мир идёт (не заморожен командой /tick freeze). */
	public static boolean ticking(ClientLevel level) {
		return level.tickRateManager().runsNormally();
	}

	public static void addClientEntity(ClientLevel level, Entity e) {
		level.addEntity(e);
	}

	public static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, int r, int g, int b, int a) {
		vc.addVertex(pose, x, y, z).setColor(r, g, b, a);
	}

	public static int argb(NativeImage img, int x, int y) {
		return img.getPixel(x, y);
	}

	public static void setArgb(NativeImage img, int x, int y, int argb) {
		img.setPixel(x, y, argb);
	}

	public static AbstractTexture texture(NativeImage img) {
		return new DynamicTexture(() -> "stardust", img);
	}

	public static MutableComponent colored(String text, int rgb) {
		return Component.literal(text).withColor(rgb);
	}

	/** Ванильная цифра уровня над полоской. */
	public static void drawLevel(GuiGraphics g, Font font, int level) {
		ContextualBarRenderer.renderExperienceLevel(g, font, level);
	}
}
