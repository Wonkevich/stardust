package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;

import dev.wonkevich.stardust.Stardust;

/** Тик мода в конце тика клиента. На Forge через миксин, чтобы не зависеть от его шины событий. */
@Mixin(Minecraft.class)
abstract class MinecraftTickMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void stardust$tick(CallbackInfo ci) {
		Stardust.tick((Minecraft) (Object) this);
	}
}
