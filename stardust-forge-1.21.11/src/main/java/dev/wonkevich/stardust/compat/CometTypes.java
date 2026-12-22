package dev.wonkevich.stardust.compat;

import java.util.Optional;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

import dev.wonkevich.stardust.Stardust;
import dev.wonkevich.stardust.mixin.RenderTypeInvoker;

/**
 * Comet render type: glows additively like vanilla lightning, but writes no depth (does not cut neighbouring comets
 * and clouds) and does not cull back faces (every quad is drawn once).
 */
final class CometTypes {
	private CometTypes() {
	}

	static RenderType comet() {
		RenderPipeline v = RenderPipelines.LIGHTNING;
		RenderPipeline.Snippet copy = new RenderPipeline.Snippet(Optional.of(v.getVertexShader()), Optional.of(v.getFragmentShader()),
				Optional.of(v.getShaderDefines()), Optional.of(v.getSamplers()), Optional.of(v.getUniforms()), v.getBlendFunction(),
				Optional.of(v.getDepthTestFunction()), Optional.of(v.getPolygonMode()), Optional.of(false), Optional.of(v.isWriteColor()),
				Optional.of(v.isWriteAlpha()), Optional.of(false), Optional.of(v.getColorLogic()), Optional.of(v.getVertexFormat()),
				Optional.of(v.getVertexFormatMode()));
		RenderPipeline pipeline = RenderPipeline.builder(copy).withLocation(Stardust.id("pipeline/comet")).build();
		return RenderTypeInvoker.stardust$create("stardust_comet",
				RenderSetup.builder(pipeline).setOutputTarget(OutputTarget.WEATHER_TARGET).createRenderSetup());
	}
}
