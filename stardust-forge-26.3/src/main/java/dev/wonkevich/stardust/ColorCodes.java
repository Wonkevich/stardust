package dev.wonkevich.stardust;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Разбор цвета из текста, в каком виде его ни вставь: #RGB, #RRGGBB, #AARRGGBB, RRGGBB, 0xRRGGBB, rgb(255, 0, 128),
 * «255, 0, 128», «255 0 128», hsv(300, 80%, 100%), hsl(300, 100%, 60%) или название (red, розовый...).
 */
public final class ColorCodes {
	private static final Pattern NUMBERS = Pattern.compile("-?\\d+(?:\\.\\d+)?");
	private static final Map<String, Integer> NAMES = Map.ofEntries(
			Map.entry("red", 0xFF4040), Map.entry("красный", 0xFF4040),
			Map.entry("orange", 0xFF9A3C), Map.entry("оранжевый", 0xFF9A3C),
			Map.entry("yellow", 0xFFE14A), Map.entry("жёлтый", 0xFFE14A), Map.entry("желтый", 0xFFE14A),
			Map.entry("gold", 0xFFD54A), Map.entry("золотой", 0xFFD54A),
			Map.entry("lime", 0x9CFF4A), Map.entry("салатовый", 0x9CFF4A),
			Map.entry("green", 0x4CFF5A), Map.entry("зелёный", 0x4CFF5A), Map.entry("зеленый", 0x4CFF5A),
			Map.entry("cyan", 0x40F0FF), Map.entry("бирюзовый", 0x40F0FF), Map.entry("голубой", 0x6CC8FF),
			Map.entry("blue", 0x4C7CFF), Map.entry("синий", 0x4C7CFF),
			Map.entry("purple", 0xA45CFF), Map.entry("фиолетовый", 0xA45CFF),
			Map.entry("magenta", 0xFF4CF0), Map.entry("пурпурный", 0xFF4CF0),
			Map.entry("pink", 0xFF6FB5), Map.entry("розовый", 0xFF6FB5),
			Map.entry("white", 0xFFFFFF), Map.entry("белый", 0xFFFFFF));

	private ColorCodes() {
	}

	/** Цвет 0xRRGGBB или null, если не получилось разобрать. */
	public static Integer parse(String text) {
		if (text == null) {
			return null;
		}

		String s = text.trim().toLowerCase(Locale.ROOT);

		if (s.isEmpty()) {
			return null;
		}

		Integer named = NAMES.get(s);

		if (named != null) {
			return named;
		}

		if (s.startsWith("hsv") || s.startsWith("hsb")) {
			float[] n = numbers(s, 3);
			return n == null ? null : hsv(n[0] / 360f, percent(n[1]), percent(n[2]));
		}

		if (s.startsWith("hsl")) {
			float[] n = numbers(s, 3);
			return n == null ? null : hsl(n[0] / 360f, percent(n[1]), percent(n[2]));
		}

		if (s.startsWith("rgb") || s.contains(",") || s.trim().contains(" ")) {
			float[] n = numbers(s, 3);

			if (n == null) {
				return null;
			}

			return (clamp255(n[0]) << 16) | (clamp255(n[1]) << 8) | clamp255(n[2]);
		}

		String hex = s;

		if (hex.startsWith("#")) {
			hex = hex.substring(1);
		} else if (hex.startsWith("0x")) {
			hex = hex.substring(2);
		}

		if (!hex.matches("[0-9a-f]+")) {
			return null;
		}

		return switch (hex.length()) {
			case 3 -> {
				int r = Integer.parseInt(hex.substring(0, 1), 16);
				int g = Integer.parseInt(hex.substring(1, 2), 16);
				int b = Integer.parseInt(hex.substring(2, 3), 16);
				yield (r * 17 << 16) | (g * 17 << 8) | b * 17;
			}
			case 6 -> Integer.parseInt(hex, 16);
			// С прозрачностью: AARRGGBB - прозрачность не нужна
			case 8 -> (int) (Long.parseLong(hex, 16) & 0xFFFFFF);
			default -> null;
		};
	}

	public static String format(int rgb) {
		return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
	}

	/** h, s, v в 0..1. */
	public static int hsv(float h, float s, float v) {
		h = h - (float) Math.floor(h);
		float c = v * s;
		float x = c * (1 - Math.abs((h * 6) % 2 - 1));
		float m = v - c;
		float r;
		float g;
		float b;

		switch ((int) (h * 6) % 6) {
			case 0 -> { r = c; g = x; b = 0; }
			case 1 -> { r = x; g = c; b = 0; }
			case 2 -> { r = 0; g = c; b = x; }
			case 3 -> { r = 0; g = x; b = c; }
			case 4 -> { r = x; g = 0; b = c; }
			default -> { r = c; g = 0; b = x; }
		}

		return (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255);
	}

	public static int hsl(float h, float s, float l) {
		float v = l + s * Math.min(l, 1 - l);
		float sv = v == 0 ? 0 : 2 * (1 - l / v);
		return hsv(h, sv, v);
	}

	/** {h, s, v} в 0..1. */
	public static float[] toHsv(int rgb) {
		float r = ((rgb >> 16) & 255) / 255f;
		float g = ((rgb >> 8) & 255) / 255f;
		float b = (rgb & 255) / 255f;
		float max = Math.max(r, Math.max(g, b));
		float min = Math.min(r, Math.min(g, b));
		float d = max - min;
		float h = 0;

		if (d > 1e-6f) {
			if (max == r) {
				h = ((g - b) / d) % 6;
			} else if (max == g) {
				h = (b - r) / d + 2;
			} else {
				h = (r - g) / d + 4;
			}

			h /= 6;

			if (h < 0) {
				h += 1;
			}
		}

		return new float[] {h, max == 0 ? 0 : d / max, max};
	}

	public static int lerp(int a, int b, float t) {
		int r = Math.round(((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
		int g = Math.round(((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
		int bl = Math.round((a & 255) + ((b & 255) - (a & 255)) * t);
		return (r << 16) | (g << 8) | bl;
	}

	private static float[] numbers(String s, int count) {
		Matcher m = NUMBERS.matcher(s);
		float[] out = new float[count];
		int n = 0;

		while (m.find() && n < count) {
			out[n++] = Float.parseFloat(m.group());
		}

		return n == count ? out : null;
	}

	/** 80 или 0.8 - одно и то же. */
	private static float percent(float v) {
		return Math.max(0f, Math.min(1f, v > 1f ? v / 100f : v));
	}

	private static int clamp255(float v) {
		return Math.max(0, Math.min(255, Math.round(v)));
	}
}
