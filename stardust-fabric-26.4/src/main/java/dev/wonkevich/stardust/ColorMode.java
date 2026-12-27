package dev.wonkevich.stardust;

import java.util.Locale;

/** Как окрашен опыт. */
public enum ColorMode {
	/** Как ванильный шарик: переливается зелёным и жёлтым. */
	VANILLA,
	/** Постоянный цвет по ценности: зелёный, золотой, оранжевый, розовый, фиолетовый. */
	VALUE,
	/** Один свой цвет. */
	SOLID,
	/** Переливается между двумя своими цветами. */
	GRADIENT,
	/** Радуга: цвет бежит по всему спектру. */
	RAINBOW;

	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	public ColorMode next() {
		return values()[(ordinal() + 1) % values().length];
	}

	public static ColorMode byKey(String key, ColorMode fallback) {
		for (ColorMode m : values()) {
			if (m.key().equalsIgnoreCase(key.trim())) {
				return m;
			}
		}

		return fallback;
	}
}
