package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

import dev.wonkevich.stardust.hud.BarTint;
import dev.wonkevich.stardust.hud.XpBar;

/** Заливка полоски опыта: показываем значение, до которого уже долетели кометы, и красим в цвет опыта. */
@Mixin(ExperienceBar.class)
abstract class ExperienceBarMixin {
	@Redirect(method = "extractBackground", at = @At(value = "FIELD",
			target = "Lnet/minecraft/client/player/LocalPlayer;experienceProgress:F", opcode = 180))
	private float stardust$progress(LocalPlayer player) {
		return XpBar.progress(player);
	}

	@Redirect(method = "extractBackground", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
	private void stardust$fill(GuiGraphicsExtractor g, RenderPipeline pipeline, Identifier sprite, int texW, int texH, int u, int v,
			int x, int y, int w, int h) {
		if (BarTint.barTinted()) {
			BarTint.progress(g, x, y, w);
		} else {
			g.blitSprite(pipeline, sprite, texW, texH, u, v, x, y, w, h);
		}
	}
}
