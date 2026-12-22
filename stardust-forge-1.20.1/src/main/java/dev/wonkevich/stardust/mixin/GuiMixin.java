package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;

import dev.wonkevich.stardust.hud.BarTint;
import dev.wonkevich.stardust.hud.XpBar;

/**
 * Полоска опыта заполняется, когда в неё влетает комета, и может быть в цвет опыта.
 * Цифра уровня меняется вместе с полоской и тоже может быть в цвет опыта.
 */
@Mixin(Gui.class)
abstract class GuiMixin {
	@Redirect(method = "renderExperienceBar", at = @At(value = "FIELD",
			target = "Lnet/minecraft/client/player/LocalPlayer;experienceProgress:F", opcode = 180))
	private float stardust$progress(LocalPlayer player) {
		return XpBar.progress(player);
	}

	/** Второй рисунок в методе - заливка (первый - фон полоски). */
	@Redirect(method = "renderExperienceBar", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V", ordinal = 1))
	private void stardust$fill(GuiGraphics g, ResourceLocation tex, int x, int y, int u, int v, int w, int h) {
		if (BarTint.barTinted()) {
			BarTint.progress(g, x, y, w);
		} else {
			g.blit(tex, x, y, u, v, w, h);
		}
	}

	@Redirect(method = "renderExperienceBar", at = @At(value = "FIELD",
			target = "Lnet/minecraft/client/player/LocalPlayer;experienceLevel:I", opcode = 180))
	private int stardust$level(LocalPlayer player) {
		return XpBar.level(player.experienceLevel);
	}

	@Redirect(method = "renderExperienceBar", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I"))
	private int stardust$levelText(GuiGraphics g, Font font, String text, int x, int y, int color, boolean shadow) {
		// Чёрная обводка остаётся, меняется только цвет самой цифры
		if (color != 0 && BarTint.levelTinted()) {
			color = BarTint.levelColor();
		}

		return g.drawString(font, text, x, y, color, shadow);
	}
}
