package dev.wonkevich.stardust.compat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Рисование в интерфейсе: всё, что отличается между версиями игры. */
public final class Gfx {
	private static final Identifier BAR_BACKGROUND = Identifier.withDefaultNamespace("hud/experience_bar_background");
	private static final Identifier BAR_PROGRESS = Identifier.withDefaultNamespace("hud/experience_bar_progress");

	private Gfx() {
	}

	/** Кусок текстуры с центром в (x, y), увеличенный в scale раз и повёрнутый на rot. Цвет - ARGB. */
	public static void centered(GuiGraphicsExtractor g, Identifier tex, float x, float y, float scale, float rot,
			int u, int v, int w, int h, int texW, int texH, int argb) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);

		if (rot != 0) {
			g.pose().rotate(rot);
		}

		g.pose().scale(scale, scale);
		g.blit(RenderPipelines.GUI_TEXTURED, tex, -w / 2, -h / 2, u, v, w, h, texW, texH, argb);
		g.pose().popMatrix();
	}

	public static void blit(GuiGraphicsExtractor g, Identifier tex, int x, int y, int u, int v, int w, int h, int texW, int texH, int argb) {
		g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, u, v, w, h, texW, texH, argb);
	}

	public static void text(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int argb) {
		g.text(font, text, x, y, argb, false);
	}

	public static void xpBarBackground(GuiGraphicsExtractor g, int x, int y) {
		g.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_BACKGROUND, x, y, 182, 5);
	}

	public static void xpBarProgress(GuiGraphicsExtractor g, int x, int y, int fill) {
		g.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_PROGRESS, 182, 5, 0, 0, x, y, fill, 5);
	}

	/** Дальше рисуем поверх всего, что уже нарисовано. */
	public static void beginTop(GuiGraphicsExtractor g) {
		g.nextStratum();
	}

	public static void endTop(GuiGraphicsExtractor g) {
	}
}
