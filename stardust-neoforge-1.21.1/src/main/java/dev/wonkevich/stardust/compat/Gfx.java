package dev.wonkevich.stardust.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Рисование в интерфейсе: всё, что отличается между версиями игры. */
public final class Gfx {
	private static final ResourceLocation BAR_BACKGROUND = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
	private static final ResourceLocation BAR_PROGRESS = ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");

	private Gfx() {
	}

	/** Кусок текстуры с центром в (x, y), увеличенный в scale раз и повёрнутый на rot. Цвет - ARGB. */
	public static void centered(GuiGraphics g, ResourceLocation tex, float x, float y, float scale, float rot,
			int u, int v, int w, int h, int texW, int texH, int argb) {
		PoseStack pose = g.pose();
		pose.pushPose();
		pose.translate(x, y, 0);

		if (rot != 0) {
			pose.mulPose(Axis.ZP.rotation(rot));
		}

		pose.scale(scale, scale, 1);
		blit(g, tex, -w / 2, -h / 2, u, v, w, h, texW, texH, argb);
		pose.popPose();
	}

	public static void blit(GuiGraphics g, ResourceLocation tex, int x, int y, int u, int v, int w, int h, int texW, int texH, int argb) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		g.setColor(((argb >> 16) & 255) / 255f, ((argb >> 8) & 255) / 255f, (argb & 255) / 255f, ((argb >>> 24) & 255) / 255f);
		g.blit(tex, x, y, u, v, w, h, texW, texH);
		g.setColor(1f, 1f, 1f, 1f);
		RenderSystem.disableBlend();
	}

	public static void text(GuiGraphics g, Font font, Component text, int x, int y, int argb) {
		g.drawString(font, text, x, y, argb, false);
	}

	public static void xpBarBackground(GuiGraphics g, int x, int y) {
		g.blitSprite(BAR_BACKGROUND, x, y, 182, 5);
	}

	public static void xpBarProgress(GuiGraphics g, int x, int y, int fill) {
		g.blitSprite(BAR_PROGRESS, 182, 5, 0, 0, x, y, fill, 5);
	}

	/** Дальше рисуем поверх всего, что уже нарисовано. */
	public static void beginTop(GuiGraphics g) {
		g.pose().pushPose();
		g.pose().translate(0, 0, 400);
	}

	public static void endTop(GuiGraphics g) {
		g.pose().popPose();
	}
}
