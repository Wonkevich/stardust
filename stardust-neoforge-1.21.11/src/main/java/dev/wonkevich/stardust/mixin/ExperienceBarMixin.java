package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.contextualbar.ExperienceBarRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

import dev.wonkevich.stardust.hud.BarTint;
import dev.wonkevich.stardust.hud.XpBar;

/** Заливка полоски опыта: показываем значение, до которого уже долетели кометы, и красим в цвет опыта. */
@Mixin(ExperienceBarRenderer.class)
abstract class ExperienceBarMixin {
	@Redirect(method = "renderBackground", at = @At(value = "FIELD",
			target = "Lnet/minecraft/client/player/LocalPlayer;experienceProgress:F", opcode = 180))
	private float stardust$progress(LocalPlayer player) {
		return XpBar.progress(player);
	}

	@Redirect(method = "renderBackground", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
	private void stardust$fill(GuiGraphics g, RenderPipeline pipeline, Identifier sprite, int texW, int texH, int u, int v,
			int x, int y, int w, int h) {
		if (BarTint.barTinted()) {
			BarTint.progress(g, x, y, w);
		} else {
			g.blitSprite(pipeline, sprite, texW, texH, u, v, x, y, w, h);
		}
	}
}
