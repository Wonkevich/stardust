package dev.wonkevich.stardust.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import dev.wonkevich.stardust.StardustConfig;

/**
 * Полоска опыта, которая заполняется кометами. Сервер присылает новый опыт сразу при подборе, а комета
 * долетает до полоски чуть позже - поэтому показываем «отстающее» значение и добавляем к нему долю,
 * когда комета влетает. Опыт, полученный без комет (печка, команды), просто плавно доливается.
 * Потраченный опыт (зачарование, наковальня, смерть) не пропадает рывком, а плавно убывает.
 */
public final class XpBar {
	/** Если кометы «потерялись», через сколько показываем настоящее значение. */
	private static final long STALE_NS = 2_500_000_000L;

	/** Показанное значение: уровень + доля полоски. -1 - ещё не знаем. */
	private static float shown = -1;
	/** До куда полоске можно дорасти сейчас (сколько опыта уже долетело). */
	private static float allowed = -1;
	/** Сколько опыта ещё в полёте. */
	private static int inFlight;
	private static long lastLaunchNs;
	private static long lastFrameNs;
	private static int lastLevel = -1;
	/** Опыт от /stardust test - только на экране, в уровнях (до выхода из мира). */
	private static float testLevels;
	/** Умерли и опыт выпал: до возрождения показываем пустую полоску (сервер обнулит опыт только при возрождении). */
	private static boolean lost;
	/** Игрок пересоздаётся при смене измерения и возрождении, а опыт приходит чуть позже - это не трата. */
	private static LocalPlayer lastPlayer;
	private static long graceUntil;

	private XpBar() {
	}

	public static boolean active() {
		return StardustConfig.enabled && StardustConfig.smoothBar;
	}

	public static void reset() {
		shown = -1;
		allowed = -1;
		inFlight = 0;
		lastLevel = -1;
		testLevels = 0;
		lost = false;
		lastPlayer = null;
	}

	/** Опыт выпал при смерти. */
	public static void loseAll() {
		lost = true;
	}

	/** Возродились. */
	public static void respawned() {
		lost = false;
	}

	/** Сколько уровней сейчас на полоске (с долей). */
	public static float shownLevels() {
		return Math.max(0f, shown);
	}

	/** Тестовая комета долетела: добавить её опыт к полоске (только на экране). */
	public static void testExperience(int value) {
		LocalPlayer p = Minecraft.getInstance().player;

		if (p == null) {
			return;
		}

		float real = real(p);
		// Сколько очков нужно на текущем уровне - как в игре
		int level = (int) Math.floor(real);
		int need = level >= 30 ? 112 + (level - 30) * 9 : (level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2);
		testLevels += value / (float) need;
	}

	/** Комета вылетела к полоске. */
	public static void launch(int value) {
		inFlight += Math.max(1, value);
		lastLaunchNs = System.nanoTime();
	}

	/** Комета влетела в полоску: открываем её долю опыта. */
	public static void hit(int value) {
		LocalPlayer p = Minecraft.getInstance().player;

		if (p == null || shown < 0) {
			return;
		}

		float real = real(p);
		int v = Math.max(1, value);
		int total = Math.max(inFlight, v);
		allowed += (real - allowed) * Math.min(1f, v / (float) total);
		inFlight = Math.max(0, inFlight - v);
	}

	/** Каждый кадр: подтянуть показанное значение. */
	public static void frame(LocalPlayer p) {
		long now = System.nanoTime();
		float dt = lastFrameNs == 0 ? 0f : Math.min(0.1f, (now - lastFrameNs) / 1e9f);
		lastFrameNs = now;
		float real = real(p);

		if (p != lastPlayer) {
			lastPlayer = p;
			graceUntil = now + 1_500_000_000L;
		}

		if (now < graceUntil && !lost) {
			shown = real;
			allowed = real;
			inFlight = 0;
			lastLevel = (int) Math.floor(real);
			return;
		}

		// Опыт потратили или умерли: полоска плавно убывает, а в столе и наковальне опыт ещё и улетает в предмет
		if (shown >= 0 && real < allowed - 1e-4f) {
			int levels = Math.max(1, Math.round(allowed - real));
			allowed = real;
			inFlight = 0;
			ScreenOverlay.spent(levels);
		}

		if (shown < 0 || !active()) {
			shown = real;
			allowed = real;
			inFlight = 0;
			lastLevel = (int) Math.floor(real);
			return;
		}

		if (inFlight <= 0 || now - lastLaunchNs > STALE_NS) {
			inFlight = 0;
			allowed = real;
		}

		// Вниз - медленнее, чтобы было видно, как опыт уходит
		float rate = allowed < shown ? 3.2f : 9f;
		shown += (allowed - shown) * (1f - (float) Math.exp(-dt * rate));

		if (Math.abs(allowed - shown) < 0.0005f) {
			shown = allowed;
		}

		int level = (int) Math.floor(shown);

		if (lastLevel >= 0 && level > lastLevel) {
			HudComets.levelUp();
		}

		lastLevel = level;
	}

	/** Для полоски: доля 0..1. */
	public static float progress(LocalPlayer p) {
		if (shown < 0 || (!active() && testLevels <= 0 && !lost)) {
			return p.experienceProgress;
		}

		return Math.max(0f, Math.min(1f, shown - (float) Math.floor(shown)));
	}

	/** Для цифры уровня. */
	public static int level(int real) {
		if (shown < 0) {
			return real;
		}

		if (testLevels > 0 || lost) {
			return (int) Math.floor(shown);
		}

		if (!active()) {
			return real;
		}

		return (int) Math.floor(shown);
	}

	/** Куда сейчас целиться кометам: доля полоски. */
	public static float target(LocalPlayer p) {
		return progress(p);
	}

	private static float real(LocalPlayer p) {
		if (lost) {
			return 0f;
		}

		return p.experienceLevel + Math.max(0f, Math.min(0.9999f, p.experienceProgress)) + testLevels;
	}
}
