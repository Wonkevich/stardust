package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;

import dev.wonkevich.stardust.hud.ScreenOverlay;

/** Экран смерти рисует свой красный фон без общего - полоску добавляем сразу после него. */
@Mixin(DeathScreen.class)
abstract class DeathScreenMixin {
	@Inject(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(IIIIII)V", shift = At.Shift.AFTER))
	private void stardust$bar(GuiGraphics g, int mouseX, int mouseY, float partial, CallbackInfo ci) {
		ScreenOverlay.background((DeathScreen) (Object) this, g);
	}
}
