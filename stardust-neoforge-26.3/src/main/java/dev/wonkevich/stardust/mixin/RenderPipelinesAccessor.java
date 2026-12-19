package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import net.minecraft.client.renderer.RenderPipelines;

/** Заготовка ванильной молнии: шейдеры, формат вершин, привязки - на её основе собираем свой конвейер. */
@Mixin(RenderPipelines.class)
public interface RenderPipelinesAccessor {
	@Accessor("LIGHTNING_SNIPPET")
	static RenderPipeline.Snippet stardust$lightningSnippet() {
		throw new AssertionError();
	}
}
