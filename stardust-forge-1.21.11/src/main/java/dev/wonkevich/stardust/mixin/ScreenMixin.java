package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import dev.wonkevich.stardust.hud.ScreenOverlay;

/** Полоска опыта поверх затемнения и кометы поверх окна - только в экранах, где работает опыт. */
@Mixin(Screen.class)
abstract class ScreenMixin {
	@Inject(method = "renderBackground", at = @At("TAIL"))
	private void stardust$bar(GuiGraphics g, int mouseX, int mouseY, float partial, CallbackInfo ci) {
		ScreenOverlay.background((Screen) (Object) this, g);
	}

	@Inject(method = "renderWithTooltipAndSubtitles", at = @At("TAIL"))
	private void stardust$comets(GuiGraphics g, int mouseX, int mouseY, float partial, CallbackInfo ci) {
		ScreenOverlay.foreground((Screen) (Object) this, g);
	}
}
