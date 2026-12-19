package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

import dev.wonkevich.stardust.world.CometRenderer;

/** Свой рисовальщик шариков опыта: регистрируем после ванильного, он его заменяет. */
@Mixin(EntityRenderers.class)
abstract class EntityRenderersMixin {
	@Shadow
	private static <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
		throw new AssertionError();
	}

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void stardust$comets(CallbackInfo ci) {
		register(EntityTypes.EXPERIENCE_ORB, CometRenderer::new);
	}
}
