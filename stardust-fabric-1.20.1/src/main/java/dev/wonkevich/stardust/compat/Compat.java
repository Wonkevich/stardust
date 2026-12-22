package dev.wonkevich.stardust.compat;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** То, что отличается между версиями игры. */
public final class Compat {
	/** Текстура ванильных шариков опыта: 64x64, 11 иконок 16x16 по ценности. */
	public static final ResourceLocation ORB_TEXTURE = new ResourceLocation("textures/entity/experience_orb.png");
	/** Где в текстурах игры заливка полоски опыта: файл и доли (u0, v0, u1, v1). */
	public static final ResourceLocation XP_BAR_TEXTURE = new ResourceLocation("textures/gui/icons.png");
	public static final float[] XP_BAR_REGION = {0f, 69 / 256f, 182 / 256f, 74 / 256f};
	private static RenderType comet;

	private Compat() {
	}

	/** Кометы: светятся, складываясь с фоном, как молния, не пишут глубину и видны с обеих сторон. */
	public static RenderType cometRenderType() {
		if (comet == null) {
			comet = CometTypes.comet();
		}

		return comet;
	}

	/** Как у ванильного шарика опыта. */
	public static RenderType orbRenderType() {
		return RenderType.itemEntityTranslucentCull(ORB_TEXTURE);
	}

	public static void orbVertex(VertexConsumer vc, PoseStack.Pose p, float x, float y, int r, int g, int b, float u, float v, int light) {
		vc.vertex(p.pose(), x, y, 0f).color(r, g, b, 128).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
				.normal(p.normal(), 0f, 1f, 0f).endVertex();
	}

	public static Screen screen(Minecraft mc) {
		return mc.screen;
	}

	public static void setScreen(Minecraft mc, Screen screen) {
		mc.setScreen(screen);
	}

	public static int selectedSlot(LocalPlayer p) {
		return p.getInventory().selected;
	}

	public static float mouseGuiX(Minecraft mc) {
		return (float) (mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth());
	}

	public static float mouseGuiY(Minecraft mc) {
		return (float) (mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight());
	}

	/** Мир идёт (не заморожен командой /tick freeze). */
	public static boolean ticking(ClientLevel level) {
		// В 1.20.1 команды /tick ещё нет
		return true;
	}

	public static void addClientEntity(ClientLevel level, Entity e) {
		level.putNonPlayerEntity(e.getId(), e);
	}

	public static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, int r, int g, int b, int a) {
		vc.vertex(pose.pose(), x, y, z).color(r, g, b, a).endVertex();
	}

	/** Пиксель картинки. Порядок каналов здесь не важен: берём только яркость и прозрачность. */
	public static int argb(NativeImage img, int x, int y) {
		return img.getPixelRGBA(x, y);
	}

	public static void setArgb(NativeImage img, int x, int y, int argb) {
		img.setPixelRGBA(x, y, argb);
	}

	public static AbstractTexture texture(NativeImage img) {
		return new DynamicTexture(img);
	}

	public static MutableComponent colored(String text, int rgb) {
		return Component.literal(text).withStyle(s -> s.withColor(rgb));
	}

	/** Ванильная цифра уровня над полоской. */
	public static void drawLevel(GuiGraphics g, Font font, int level) {
		String text = String.valueOf(level);
		int x = (g.guiWidth() - font.width(text)) / 2;
		int y = g.guiHeight() - 31 - 4;
		g.drawString(font, text, x + 1, y, 0, false);
		g.drawString(font, text, x - 1, y, 0, false);
		g.drawString(font, text, x, y + 1, 0, false);
		g.drawString(font, text, x, y - 1, 0, false);
		g.drawString(font, text, x, y, 0x80FF20, false);
	}
}
