package dev.wonkevich.stardust.compat;


import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import dev.wonkevich.stardust.Stardust;
import dev.wonkevich.stardust.mixin.RenderTypeInvoker;
import java.util.EnumMap;
import java.util.Locale;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;


/** То, что отличается между версиями игры. */
public final class Compat {
	/** Текстура ванильных шариков опыта: 64x64, 11 иконок 16x16 по ценности. */
	public static final Identifier ORB_TEXTURE = Identifier.withDefaultNamespace("textures/entity/experience/experience_orb.png");
	/** Где в текстурах игры заливка полоски опыта: файл и доли (u0, v0, u1, v1). */
	public static final Identifier XP_BAR_TEXTURE = Identifier.withDefaultNamespace("textures/gui/sprites/hud/experience_bar_progress.png");
	public static final float[] XP_BAR_REGION = {0f, 0f, 1f, 1f};

	private Compat() {
	}

	public static RenderType cometRenderType() {
		return CometPipeline.TYPE;
	}

	private static final class CometPipeline {
		private static final RenderPipeline STANDARD = build(null);
		private static final EnumMap<OitStage, RenderPipeline> STAGES = new EnumMap<>(OitStage.class);
		private static final RenderType TYPE = RenderTypeInvoker.stardust$create("stardust_comet",
				RenderSetup.builder(stage -> stage == null ? STANDARD : STAGES.computeIfAbsent(stage, CometPipeline::build)).createRenderSetup());

		private static RenderPipeline build(OitStage stage) {
			String name = stage == null ? "standard" : stage.name().toLowerCase(Locale.ROOT);
			var builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
					.withLocation(Stardust.id("pipeline/comet_" + name))
					.withBindGroupLayout(BindGroupLayouts.PROJECTION)
					.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
					.withBindGroupLayout(BindGroupLayouts.FOG)
					.withVertexShader("core/rendertype_lightning")
					.withFragmentShader("core/rendertype_lightning")
					.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
					.withPrimitiveTopology(PrimitiveTopology.QUADS)
					.withCull(false);
			if (stage == null) {
				return builder.withDepthStencilState(new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), false))
						.withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING)).build();
			}
			builder.withShaderDefine("OIT_ADDITIVE").withSnippet(switch (stage) {
				case DEPTH_BOUNDS -> RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET;
				case TRANSMITTANCE -> RenderPipelines.OIT_TRANSMITTANCE_SNIPPET;
				case ACCUMULATE -> RenderPipelines.OIT_ACCUMULATE_SNIPPET;
			});
			if (stage != OitStage.ACCUMULATE) {
				builder.withDepthStencilState(new DepthStencilState(CompareOp.NEVER_PASS, false));
			}
			return builder.build();
		}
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

	public static MutableComponent colored(String text, int rgb) {
		return Component.literal(text).withColor(rgb);
	}

	/** Ванильная цифра уровня над полоской. */
	public static void drawLevel(GuiGraphicsExtractor g, Font font, int level) {
		ContextualBar.extractExperienceLevel(g, font, level);
	}
}
