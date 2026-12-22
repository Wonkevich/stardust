package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Gui;

import dev.wonkevich.stardust.hud.BarTint;
import dev.wonkevich.stardust.hud.XpBar;

/** Цифра уровня меняется, когда до нового уровня долетела комета, а не раньше. И может быть в цвет опыта. */
@Mixin(Gui.class)
abstract class GuiMixin {
	@Redirect(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderExperienceLevel(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;I)V"))
	private void stardust$level(GuiGraphics g, Font font, int level) {
		BarTint.drawLevel(g, font, XpBar.level(level));
	}
}
