package dev.wonkevich.stardust;

/**
 * Цвета опыта. По умолчанию - как у ванильного опыта: плавно переливается зелёным и жёлтым.
 * Ещё: по ценности, один свой цвет, градиент между двумя своими цветами, радуга.
 */
public final class Palette {
	private Palette() {
	}

	/**
	 * Цвет кометы в момент времени, 0xRRGGBB.
	 *
	 * @param ticks время в тиках (у каждого шарика своё) - от него идёт переливание
	 */
	public static int color(int value, float ticks) {
		float t = ticks * StardustConfig.colorSpeed / 100f;

		return switch (StardustConfig.colorMode) {
			case VANILLA -> pulse(t);
			case VALUE -> of(value);
			case SOLID -> StardustConfig.colorA;
			// Как ванильное переливание, только между своими цветами
			case GRADIENT -> ColorCodes.lerp(StardustConfig.colorA, StardustConfig.colorB, ((float) Math.sin(t / 2f) + 1f) / 2f);
			// Полный круг по спектру примерно за 6 секунд
			case RAINBOW -> ColorCodes.hsv(t / 120f, 0.72f, 1f);
		};
	}

	/** Ванильное переливание шарика опыта: зелёный - жёлтый - зелёный. */
	public static int pulse(float ticks) {
		float k = ticks / 2f;
		int r = (int) ((Math.sin(k) + 1) * 0.5 * 255);
		int b = (int) ((Math.sin(k + 4.1887903) + 1) * 0.1 * 255);
		return (r << 16) | (255 << 8) | b;
	}

	/** Постоянный цвет по ценности, 0xRRGGBB. */
	public static int of(int value) {
		if (value < 3) {
			return 0x7CFF5A;
		}

		if (value < 7) {
			return 0xC8FF3C;
		}

		if (value < 17) {
			return 0xFFD54A;
		}

		if (value < 37) {
			return 0xFF9A3C;
		}

		if (value < 73) {
			return 0xFF5FA8;
		}

		return 0xC27BFF;
	}

	/** Размер по ценности: мелочь маленькая, крупный опыт заметно больше. */
	public static float scale(int value) {
		float s = 0.75f + 0.22f * (float) (Math.log(value + 1) / Math.log(2));
		return Math.min(2.1f, s) * StardustConfig.size / 100f;
	}

	/** Смешать цвет с белым: t = 0 - цвет, t = 1 - белый. */
	public static int towardWhite(int rgb, float t) {
		int r = (rgb >> 16) & 255;
		int g = (rgb >> 8) & 255;
		int b = rgb & 255;
		r = Math.round(r + (255 - r) * t);
		g = Math.round(g + (255 - g) * t);
		b = Math.round(b + (255 - b) * t);
		return (r << 16) | (g << 8) | b;
	}
}
