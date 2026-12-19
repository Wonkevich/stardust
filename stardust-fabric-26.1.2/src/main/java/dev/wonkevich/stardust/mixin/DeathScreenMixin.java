package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.DeathScreen;

import dev.wonkevich.stardust.hud.ScreenOverlay;

/** Экран смерти рисует свой красный фон без общего - полоску добавляем отдельно. */
@Mixin(DeathScreen.class)
abstract class DeathScreenMixin {
	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void stardust$bar(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial, CallbackInfo ci) {
		ScreenOverlay.background((DeathScreen) (Object) this, g);
	}
}
