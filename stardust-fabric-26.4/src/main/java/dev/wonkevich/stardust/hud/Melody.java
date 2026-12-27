package dev.wonkevich.stardust.hud;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import dev.wonkevich.stardust.StardustConfig;

/** Звук подбора: каждая следующая комета подряд звучит на ноту выше (пентатоника), пауза - снова с начала. */
public final class Melody {
	private static final int[] STEPS = {0, 2, 4, 7, 9, 12, 14, 16, 19};
	private static final long RESET_NS = 1_200_000_000L;
	private static final Random RANDOM = new Random();
	private static int step;
	private static long lastNs;

	private Melody() {
	}

	public static void play() {
		float volume = StardustConfig.volume / 100f * 0.25f;

		if (volume <= 0.001f) {
			return;
		}

		float pitch;

		if (StardustConfig.melody) {
			long now = System.nanoTime();

			if (now - lastNs > RESET_NS) {
				step = 0;
			}

			lastNs = now;
			int i = step < STEPS.length ? step : STEPS.length - 2 + (step % 2);
			pitch = 0.6f * (float) Math.pow(2, STEPS[i] / 12.0);
			step++;
		} else {
			// Как в ванили: случайная высота
			pitch = 0.55f + RANDOM.nextFloat() * 0.6f;
		}

		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(SoundEvents.EXPERIENCE_ORB_PICKUP), Math.min(2f, pitch), volume));
	}
}
