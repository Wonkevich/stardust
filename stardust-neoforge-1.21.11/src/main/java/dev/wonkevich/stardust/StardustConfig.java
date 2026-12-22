package dev.wonkevich.stardust;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;

/**
 * Настройки в config/stardust.json. Меняются и в игре (Mod Menu или /stardust) - тогда файл
 * переписывается целиком, с комментариями. Отсутствующие или битые значения берутся по умолчанию.
 */
public final class StardustConfig {
	/** Главный выключатель: выключено - обычные шарики опыта. */
	public static boolean enabled = true;
	/** Вид: true - классические шарики, как в ванили (по умолчанию), false - кометы. */
	public static boolean classic = true;
	/** Подобранный опыт летит в полоску опыта. */
	public static boolean hudComets = true;
	/** Опыт в интерфейсах: полоска поверх затемнения, трата в столе и наковальне, печи и торговля, смерть. */
	public static boolean screens = true;
	/** Полоска заполняется, когда в неё влетает комета, а не рывком. */
	public static boolean smoothBar = true;
	/** Звук подбора - нарастающая мелодия. */
	public static boolean melody = true;
	/** Как окрашен опыт: как в ванили, по ценности, один цвет, градиент, радуга. */
	public static ColorMode colorMode = ColorMode.VANILLA;
	/** Свой цвет (для «один цвет» и начала градиента), 0xRRGGBB. */
	public static int colorA = 0xFF6FB5;
	/** Второй цвет градиента. */
	public static int colorB = 0xA45CFF;
	/** Скорость переливания, проценты (25-300). */
	public static int colorSpeed = 100;
	/** Полоска опыта тоже окрашивается (в режимах «один цвет», «градиент», «радуга»). */
	public static boolean tintBar = true;
	/** Цифра уровня тоже окрашивается. */
	public static boolean tintLevel = true;
	/** Длина хвоста, проценты (25-200). */
	public static int trailLength = 100;
	/** Яркость, проценты (25-200). */
	public static int brightness = 100;
	/** Размер комет, проценты (50-200). */
	public static int size = 100;
	/** Громкость мелодии, проценты (0-100). */
	public static int volume = 60;

	private static Path file;

	private StardustConfig() {
	}

	public static void load(Path path) {
		file = path;

		if (!Files.exists(path)) {
			save();
			return;
		}

		try {
			String text = Files.readString(path, StandardCharsets.UTF_8);
			JsonReader reader = new JsonReader(new StringReader(text));
			reader.setStrictness(Strictness.LENIENT);
			JsonElement root = JsonParser.parseReader(reader);

			if (root != null && root.isJsonObject()) {
				read(root.getAsJsonObject());
			}
		} catch (IOException | RuntimeException e) {
			Stardust.LOGGER.warn("Stardust: could not read {}, using defaults", path, e);
		}

		save();
	}

	private static void read(JsonObject o) {
		enabled = bool(o, "enabled", enabled);

		try {
			if (o.has("style")) {
				classic = "classic".equalsIgnoreCase(o.get("style").getAsString().trim());
			}
		} catch (RuntimeException ignored) {
			// битое значение - оставляем как было
		}

		hudComets = bool(o, "hud_comets", hudComets);
		screens = bool(o, "screen_effects", screens);
		smoothBar = bool(o, "smooth_bar", smoothBar);
		melody = bool(o, "melody", melody);
		try {
			// Старый формат: "colors": "pulse" / "value"
			if (o.has("colors")) {
				colorMode = "value".equalsIgnoreCase(o.get("colors").getAsString().trim()) ? ColorMode.VALUE : ColorMode.VANILLA;
			}

			if (o.has("color_mode")) {
				colorMode = ColorMode.byKey(o.get("color_mode").getAsString(), colorMode);
			}

			if (o.has("color_a")) {
				Integer a = ColorCodes.parse(o.get("color_a").getAsString());
				colorA = a != null ? a : colorA;
			}

			if (o.has("color_b")) {
				Integer b = ColorCodes.parse(o.get("color_b").getAsString());
				colorB = b != null ? b : colorB;
			}
		} catch (RuntimeException ignored) {
			// битое значение - оставляем как было
		}

		colorSpeed = num(o, "color_speed", colorSpeed, 25, 300);
		tintBar = bool(o, "tint_bar", tintBar);
		tintLevel = bool(o, "tint_level", tintLevel);

		trailLength = num(o, "trail_length", trailLength, 25, 200);
		brightness = num(o, "brightness", brightness, 25, 200);
		size = num(o, "size", size, 50, 200);
		volume = num(o, "volume", volume, 0, 100);
	}

	private static boolean bool(JsonObject o, String key, boolean def) {
		try {
			return o.has(key) ? o.get(key).getAsBoolean() : def;
		} catch (RuntimeException e) {
			return def;
		}
	}

	private static int num(JsonObject o, String key, int def, int min, int max) {
		try {
			return o.has(key) ? Math.max(min, Math.min(max, Math.round(o.get(key).getAsFloat()))) : def;
		} catch (RuntimeException e) {
			return def;
		}
	}

	public static void reset() {
		enabled = true;
		classic = true;
		hudComets = true;
		screens = true;
		smoothBar = true;
		melody = true;
		colorMode = ColorMode.VANILLA;
		colorA = 0xFF6FB5;
		colorB = 0xA45CFF;
		colorSpeed = 100;
		tintBar = true;
		tintLevel = true;
		trailLength = 100;
		brightness = 100;
		size = 100;
		volume = 60;
	}

	public static void save() {
		if (file == null) {
			return;
		}

		String text = String.format(Locale.ROOT, """
				{
				  // Stardust - Better Experience. All of this can be changed in game: Mod Menu -> Stardust or /stardust.

				  // Master switch. Off - vanilla experience orbs.
				  "enabled": %s,
				  // Look: "comets" - glowing comets with trails, "classic" - vanilla-looking orbs (in the world and on the way to the bar).
				  "style": "%s",
				  // Picked up experience flies into the experience bar.
				  "hud_comets": %s,
				  // Experience in menus: the bar stays visible over the dark background in the enchanting table, anvil, grindstone,
				  // furnaces and trading; spent levels fly into the item; dropped experience scatters on death.
				  "screen_effects": %s,
				  // The bar fills when a comet hits it instead of jumping.
				  "smooth_bar": %s,
				  // Pickup sound becomes a rising melody.
				  "melody": %s,
				  // Color: "vanilla" - shimmers green and yellow, "value" - by value (green, gold, violet), "solid" - color_a,
				  // "gradient" - shimmers between color_a and color_b, "rainbow" - runs through the whole spectrum.
				  "color_mode": "%s",
				  // Your colors: #RRGGBB, #RGB, rgb(255, 0, 128), hsv(300, 80%%, 100%%) or a name (pink, purple...).
				  "color_a": "%s",
				  "color_b": "%s",
				  // Shimmer speed, percent (25-300).
				  "color_speed": %d,
				  // The experience bar and the level number take the color too (in "solid", "gradient" and "rainbow" modes).
				  "tint_bar": %s,
				  "tint_level": %s,
				  // Trail length, percent (25-200).
				  "trail_length": %d,
				  // Brightness, percent (25-200).
				  "brightness": %d,
				  // Comet size, percent (50-200).
				  "size": %d,
				  // Melody volume, percent (0-100).
				  "volume": %d
				}
				""", enabled, classic ? "classic" : "comets", hudComets, screens, smoothBar, melody, colorMode.key(), ColorCodes.format(colorA), ColorCodes.format(colorB), colorSpeed, tintBar, tintLevel, trailLength, brightness, size, volume);

		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, text, StandardCharsets.UTF_8);
		} catch (IOException e) {
			Stardust.LOGGER.warn("Stardust: could not save {}", file, e);
		}
	}
}
