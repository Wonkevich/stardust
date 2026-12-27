package dev.wonkevich.stardust.mixin;

import dev.wonkevich.stardust.world.CometRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(EntityRenderers.class)
abstract class EntityRenderersMixin {
	@ModifyArg(method = "bootstrap", index = 2, require = 1,
			slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/EntityTypes;EXPERIENCE_ORB:Lnet/minecraft/world/entity/EntityType;")),
			at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/entity/EntityRenderers;register(Lnet/minecraft/core/Registry;Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/client/renderer/entity/EntityRendererProvider;)Lnet/minecraft/client/renderer/entity/EntityRendererProvider;"))
	private static EntityRendererProvider<ExperienceOrb> stardust$orbRenderer(EntityRendererProvider<ExperienceOrb> vanilla) {
		return CometRenderer::new;
	}
}
