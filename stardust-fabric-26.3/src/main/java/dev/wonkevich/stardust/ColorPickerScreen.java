package dev.wonkevich.stardust;

import java.util.function.IntConsumer;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import dev.wonkevich.stardust.compat.Compat;

/**
 * Выбор цвета: квадрат насыщенности и яркости, полоска оттенка, готовые цвета и поле, куда можно вставить код
 * в любом виде (#FF6FB5, rgb(255, 111, 181), hsv(330, 56%, 100%), pink...).
 */
public class ColorPickerScreen extends Screen {
	private static final int[] PRESETS = {
			0x4CFF5A, 0x9CFF4A, 0xFFE14A, 0xFFD54A, 0xFF9A3C, 0xFF4040,
			0xFF6FB5, 0xFF4CF0, 0xA45CFF, 0x4C7CFF, 0x40F0FF, 0xFFFFFF};
	private static final int SQ = 120;
	private static final int HUE_W = 12;
	private static final int PANEL_W = 290;
	private static final int PANEL_H = 196;

	private final Screen parent;
	private final IntConsumer done;
	private float hue;
	private float sat;
	private float val;
	private EditBox code;
	private boolean bad;
	private boolean updatingText;
	/** 0 - ничего, 1 - тянем по квадрату, 2 - по полоске оттенка. */
	private int dragging;
	private int left;
	private int top;

	public ColorPickerScreen(Screen parent, Component title, int initial, IntConsumer done) {
		super(title);
		this.parent = parent;
		this.done = done;
		float[] hsv = ColorCodes.toHsv(initial);
		hue = hsv[0];
		sat = hsv[1];
		val = hsv[2];
	}

	private int rgb() {
		return ColorCodes.hsv(hue, sat, val);
	}

	@Override
	protected void init() {
		left = (this.width - PANEL_W) / 2;
		top = (this.height - PANEL_H) / 2 + 6;
		int rx = left + SQ + HUE_W + 16;
		code = new EditBox(this.font, rx, top + 48, PANEL_W - (rx - left), 18, Component.translatable("stardust.picker.code"));
		code.setMaxLength(48);
		code.setValue(ColorCodes.format(rgb()));
		code.setResponder(text -> {
			if (updatingText) {
				return;
			}

			Integer c = ColorCodes.parse(text);
			bad = c == null;

			if (c != null) {
				float[] hsv = ColorCodes.toHsv(c);
				hue = hsv[0];
				sat = hsv[1];
				val = hsv[2];
			}
		});
		addRenderableWidget(code);

		int by = top + PANEL_H - 22;
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> {
			done.accept(rgb());
			onClose();
		}).bounds(left + PANEL_W / 2 - 104, by, 100, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose())
				.bounds(left + PANEL_W / 2 + 4, by, 100, 20).build());
	}

	@Override
	public void onClose() {
		Compat.setScreen(Minecraft.getInstance(), parent);
	}

	/** Цвет выбран мышкой - обновляем поле с кодом. */
	private void syncText() {
		updatingText = true;
		code.setValue(ColorCodes.format(rgb()));
		updatingText = false;
		bad = false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractBackground(g, mouseX, mouseY, partial);
		g.fill(left - 8, top - 22, left + PANEL_W + 8, top + PANEL_H + 4, 0xE0101014);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		g.centeredText(this.font, this.title, left + PANEL_W / 2, top - 16, 0xFFFFFFFF);

		// Квадрат: слева направо насыщенность, сверху вниз яркость
		for (int i = 0; i < SQ / 2; i++) {
			int top0 = 0xFF000000 | ColorCodes.hsv(hue, i / (SQ / 2f - 1), 1f);
			g.fillGradient(left + i * 2, top, left + i * 2 + 2, top + SQ, top0, 0xFF000000);
		}

		int mx = left + Math.round(sat * (SQ - 1));
		int my = top + Math.round((1 - val) * (SQ - 1));
		outline(g, mx - 2, my - 2, 5, 5, val > 0.5f ? 0xFF000000 : 0xFFFFFFFF);

		// Полоска оттенка
		int hx = left + SQ + 6;

		for (int i = 0; i < SQ; i++) {
			g.fill(hx, top + i, hx + HUE_W, top + i + 1, 0xFF000000 | ColorCodes.hsv(i / (float) SQ, 1f, 1f));
		}

		int hy = top + Math.round(hue * (SQ - 1));
		outline(g, hx - 1, hy - 1, HUE_W + 2, 3, 0xFFFFFFFF);

		// Образец и коды
		int rx = left + SQ + HUE_W + 16;
		int rw = PANEL_W - (rx - left);
		int c = rgb();
		g.fill(rx, top, rx + rw, top + 40, 0xFF000000 | c);
		outline(g, rx, top, rw, 40, 0xFF606060);
		g.text(this.font, String.format(java.util.Locale.ROOT, "RGB %d, %d, %d", (c >> 16) & 255, (c >> 8) & 255, c & 255),
				rx, top + 72, 0xFFB0B0B0, false);
		g.text(this.font, String.format(java.util.Locale.ROOT, "HSV %d°, %d%%, %d%%", Math.round(hue * 360), Math.round(sat * 100),
				Math.round(val * 100)), rx, top + 84, 0xFFB0B0B0, false);

		if (bad) {
			g.text(this.font, Component.translatable("stardust.picker.bad"), rx, top + 98, 0xFFFF5555, false);
		} else {
			g.text(this.font, Component.translatable("stardust.picker.hint"), rx, top + 98, 0xFF707070, false);
		}

		// Готовые цвета
		for (int i = 0; i < PRESETS.length; i++) {
			int px = left + (i % 6) * 21;
			int py = top + SQ + 8 + (i / 6) * 21;
			g.fill(px, py, px + 17, py + 17, 0xFF000000 | PRESETS[i]);
			outline(g, px, py, 17, 17, PRESETS[i] == c ? 0xFFFFFFFF : 0xFF404040);
		}
	}

	private static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
		g.fill(x, y, x + w, y + 1, color);
		g.fill(x, y + h - 1, x + w, y + h, color);
		g.fill(x, y, x + 1, y + h, color);
		g.fill(x + w - 1, y, x + w, y + h, color);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
		if (e.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			double x = e.x();
			double y = e.y();

			if (inside(x, y, left, top, SQ, SQ)) {
				dragging = 1;
				pick(x, y);
				return true;
			}

			if (inside(x, y, left + SQ + 6, top, HUE_W, SQ)) {
				dragging = 2;
				pick(x, y);
				return true;
			}

			for (int i = 0; i < PRESETS.length; i++) {
				int px = left + (i % 6) * 21;
				int py = top + SQ + 8 + (i / 6) * 21;

				if (inside(x, y, px, py, 17, 17)) {
					float[] hsv = ColorCodes.toHsv(PRESETS[i]);
					hue = hsv[0];
					sat = hsv[1];
					val = hsv[2];
					syncText();
					return true;
				}
			}
		}

		return super.mouseClicked(e, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
		if (dragging != 0) {
			pick(e.x(), e.y());
			return true;
		}

		return super.mouseDragged(e, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent e) {
		dragging = 0;
		return super.mouseReleased(e);
	}

	private void pick(double x, double y) {
		if (dragging == 1) {
			sat = clamp((float) (x - left) / (SQ - 1));
			val = 1 - clamp((float) (y - top) / (SQ - 1));
		} else if (dragging == 2) {
			hue = clamp((float) (y - top) / SQ);
		}

		syncText();
	}

	private static boolean inside(double x, double y, int rx, int ry, int w, int h) {
		return x >= rx && x < rx + w && y >= ry && y < ry + h;
	}

	private static float clamp(float v) {
		return v < 0 ? 0 : (v > 1 ? 1 : v);
	}
}
