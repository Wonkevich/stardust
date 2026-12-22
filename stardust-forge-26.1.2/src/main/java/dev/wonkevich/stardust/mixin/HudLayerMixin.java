package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import dev.wonkevich.stardust.hud.HudComets;

/** Свой слой поверх интерфейса: на нулевом уровне игра цифру уровня не рисует. */
@Mixin(Gui.class)
abstract class HudLayerMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void stardust$comets(GuiGraphicsExtractor g, DeltaTracker delta, CallbackInfo ci) {
		HudComets.hudLayer(g);
	}
}
