package dev.wonkevich.stardust.compat;

import java.util.function.Consumer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import dev.wonkevich.stardust.Stardust;
import dev.wonkevich.stardust.mixin.RenderPipelinesAccessor;
import dev.wonkevich.stardust.mixin.RenderTypeInvoker;

/** То, что отличается между версиями игры. */
public final class Compat {
	/** Текстура ванильных шариков опыта: 64x64, 11 иконок 16x16 по ценности. */
	public static final Identifier ORB_TEXTURE = Identifier.withDefaultNamespace("textures/entity/experience/experience_orb.png");
	/** Где в текстурах игры заливка полоски опыта: файл и доли (u0, v0, u1, v1). */
	public static final Identifier XP_BAR_TEXTURE = Identifier.withDefaultNamespace("textures/gui/sprites/hud/experience_bar_progress.png");
	public static final float[] XP_BAR_REGION = {0f, 0f, 1f, 1f};
	private static RenderType comet;

	private Compat() {
	}

	/**
	 * Тип отрисовки комет: светится, складываясь с фоном, как ванильная молния, но
	 * <ul>
	 * <li>не пишет глубину - не режет соседние кометы и облака;</li>
	 * <li>не отсекает изнанку - каждый четырёхугольник рисуется один раз;</li>
	 * <li>без сортировки: при добавочном смешивании порядок не важен;</li>
	 * <li>при «Улучшенной прозрачности» (OIT) только добавляет свет, не участвуя в расчёте прозрачности.</li>
	 * </ul>
	 */
	public static RenderType cometRenderType() {
		if (comet != null) {
			return comet;
		}

		try {
			RenderPipeline.Snippet lightning = RenderPipelinesAccessor.stardust$lightningSnippet();
			DepthStencilState d = RenderPipelines.LIGHTNING.getDepthStencilState();
			RenderPipeline pipeline = RenderPipeline.builder(lightning)
					.withLocation(Stardust.id("pipeline/comet"))
					.withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
					.withDepthStencilState(new DepthStencilState(d.depthTest(), false, d.depthBiasScaleFactor(), d.depthBiasConstant()))
					.withCull(false)
					.build();
			// В стадиях «границы глубины» и «пропускание» комета ничего не рисует
			Consumer<RenderPipeline.Builder> skip = b -> b.withDepthStencilState(new DepthStencilState(CompareOp.NEVER_PASS, false));
			OitPipelineSet oit = OitPipelineSet.builder("stardust_comet",
							RenderPipeline.builder(lightning).withShaderDefine("OIT_ADDITIVE").withCull(false))
					.withDepthBoundsModifier(skip)
					.withTransmittanceModifier(skip)
					.build();
			comet = RenderTypeInvoker.stardust$create("stardust_comet", RenderSetup.builder(pipeline).setOitPipelines(oit).createRenderSetup());
		} catch (Throwable t) {
			Stardust.LOGGER.warn("Stardust: own render type failed, using lightning", t);
			comet = RenderTypes.lightning();
		}

		return comet;
	}

	/** Как у ванильного шарика опыта. */
	public static RenderType orbRenderType() {
		return RenderTypes.entityTranslucent(ORB_TEXTURE);
	}

	public static Screen screen(Minecraft mc) {
		return mc.gui.screen();
	}

	public static void setScreen(Minecraft mc, Screen screen) {
		mc.gui.setScreen(screen);
	}

	public static int selectedSlot(LocalPlayer p) {
		return p.getInventory().getSelectedSlot();
	}

	public static float mouseGuiX(Minecraft mc) {
		return (float) mc.mouseHandler.getScaledXPos(mc.getWindow());
	}

	public static float mouseGuiY(Minecraft mc) {
		return (float) mc.mouseHandler.getScaledYPos(mc.getWindow());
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
	public static void drawLevel(GuiGraphicsExtractor g, Font font, int level) {
		ContextualBar.extractExperienceLevel(g, font, level);
	}
}
