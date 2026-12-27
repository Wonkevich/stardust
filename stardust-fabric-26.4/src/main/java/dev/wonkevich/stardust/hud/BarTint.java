package dev.wonkevich.stardust.hud;

import java.io.InputStream;
import java.util.Optional;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import dev.wonkevich.stardust.ColorCodes;
import dev.wonkevich.stardust.ColorMode;
import dev.wonkevich.stardust.Stardust;
import dev.wonkevich.stardust.StardustConfig;
import dev.wonkevich.stardust.compat.Compat;
import dev.wonkevich.stardust.compat.Gfx;

/**
 * Полоска опыта и цифра уровня в цвет опыта. Из текстуры полоски (игры или ресурспака) делается серая копия,
 * и она рисуется с умножением на свой цвет. В «градиенте» и «радуге» цвет бежит вдоль полоски, поэтому полоска
 * рисуется узкими кусками разного цвета.
 */
public final class BarTint {
	private static final Identifier GREY = Stardust.id("xp_bar_grey");
	private static final int W = HudComets.BAR_WIDTH;
	private static final int H = 5;
	/** Ширина куска в «градиенте» и «радуге»: переходы цвета на глаз плавные. */
	private static final int STEP = 3;

	private static ClientLevel madeFor;
	private static boolean made;

	private BarTint() {
	}

	private static boolean colorful() {
		ColorMode m = StardustConfig.colorMode;
		return StardustConfig.enabled && (m == ColorMode.SOLID || m == ColorMode.GRADIENT || m == ColorMode.RAINBOW);
	}

	public static boolean barTinted() {
		return colorful() && StardustConfig.tintBar;
	}

	public static boolean levelTinted() {
		return colorful() && StardustConfig.tintLevel;
	}

	/** Время в тиках с учётом скорости переливания (обрезано, чтобы хватало точности float). */
	private static float ticks() {
		return (System.nanoTime() / 1_000_000L % 10_000_000L) / 50f * StardustConfig.colorSpeed / 100f;
	}

	/** Цвет в точке полоски (0 - левый край, 1 - правый). */
	private static int colorAt(float x, float t) {
		return switch (StardustConfig.colorMode) {
			case GRADIENT -> ColorCodes.lerp(StardustConfig.colorA, StardustConfig.colorB, ((float) Math.sin(t / 6f - x * 5f) + 1f) / 2f);
			case RAINBOW -> ColorCodes.hsv(t / 120f - x * 0.4f, 0.72f, 1f);
			default -> StardustConfig.colorA;
		};
	}

	/** Заливка полоски шириной fill пикселей. */
	public static void progress(GuiGraphicsExtractor g, int x, int y, int fill) {
		makeTexture();
		int width = Math.min(fill, W);

		if (StardustConfig.colorMode == ColorMode.SOLID) {
			Gfx.blit(g, GREY, x, y, 0, 0, width, H, W, H, 0xFF000000 | StardustConfig.colorA);
			return;
		}

		float t = ticks();

		for (int i = 0; i < width; i += STEP) {
			int w = Math.min(STEP, width - i);
			int color = 0xFF000000 | colorAt((i + w / 2f) / (W - 1), t);
			Gfx.blit(g, GREY, x + i, y, i, 0, w, H, W, H, color);
		}
	}

	/** Цвет цифры уровня (ARGB). */
	public static int levelColor() {
		return 0xFF000000 | colorAt(0.5f, ticks());
	}

	/** Цифра уровня: как в игре (чёрная обводка), только своего цвета. */
	public static void drawLevel(GuiGraphicsExtractor g, Font font, int level) {
		if (!levelTinted()) {
			Compat.drawLevel(g, font, level);
			return;
		}

		Component text = Component.translatable("gui.experience.level", level);
		int x = (g.guiWidth() - font.width(text)) / 2;
		int y = g.guiHeight() - 24 - 9 - 2;
		int color = levelColor();
		Gfx.text(g, font, text, x + 1, y, 0xFF000000);
		Gfx.text(g, font, text, x - 1, y, 0xFF000000);
		Gfx.text(g, font, text, x, y + 1, 0xFF000000);
		Gfx.text(g, font, text, x, y - 1, 0xFF000000);
		Gfx.text(g, font, text, x, y, color);
	}

	/** Серая копия полоски. Пересоздаётся при входе в мир: вдруг сменили ресурспак. */
	private static void makeTexture() {
		Minecraft mc = Minecraft.getInstance();

		if (made && mc.level == madeFor) {
			return;
		}

		mc.getTextureManager().registerProvider(GREY, new TextureProvider2d() {
			@Override
			public TextureContents prepareState(ResourceManager resources, Identifier location) {
				return new TextureContents(greyBar(resources), null);
			}
		});
		made = true;
		madeFor = mc.level;
	}

	private static NativeImage greyBar(ResourceManager resources) {
		NativeImage img = new NativeImage(W, H, true);
		float[] shade = shade(resources);

		for (int j = 0; j < H; j++) {
			for (int i = 0; i < W; i++) {
				float k = shade[j * W + i];
				int v = Math.round(Math.max(0f, k) * 255);
				Compat.setArgb(img, i, j, k < 0 ? 0 : 0xFF000000 | (v << 16) | (v << 8) | v);
			}
		}

		return img;
	}

	/** Яркость каждого пикселя полоски 0..1 (самый яркий - 1), -1 - прозрачный. */
	private static float[] shade(ResourceManager resources) {
		try {
			Optional<Resource> res = resources.getResource(Compat.XP_BAR_TEXTURE);

			if (res.isPresent()) {
				try (InputStream in = res.get().open(); NativeImage src = NativeImage.read(in)) {
					float[] r = Compat.XP_BAR_REGION;
					int sw = src.getWidth();
					int sh = src.getHeight();
					float[] v = new float[W * H];
					float max = 0;

					for (int j = 0; j < H; j++) {
						for (int i = 0; i < W; i++) {
							int p = Compat.argb(src, (int) ((r[0] + (i + 0.5f) / W * (r[2] - r[0])) * sw), (int) ((r[1] + (j + 0.5f) / H * (r[3] - r[1])) * sh));

							if ((p >>> 24) < 128) {
								v[j * W + i] = -1;
								continue;
							}

							float m = Math.max((p >> 16) & 255, Math.max((p >> 8) & 255, p & 255)) / 255f;
							v[j * W + i] = m;
							max = Math.max(max, m);
						}
					}

					if (max > 0) {
						for (int k = 0; k < v.length; k++) {
							if (v[k] >= 0) {
								v[k] /= max;
							}
						}

						return v;
					}
				}
			}
		} catch (Exception e) {
			Stardust.LOGGER.warn("Stardust: could not read the experience bar texture", e);
		}

		// Простая полоска: тёмные края, светлая середина
		float[] rows = {0.3f, 0.65f, 0.85f, 0.6f, 0.3f};
		float[] v = new float[W * H];

		for (int j = 0; j < H; j++) {
			for (int i = 0; i < W; i++) {
				v[j * W + i] = (j == 0 || j == H - 1) && (i == 0 || i == W - 1) ? -1 : rows[j];
			}
		}

		return v;
	}
}
