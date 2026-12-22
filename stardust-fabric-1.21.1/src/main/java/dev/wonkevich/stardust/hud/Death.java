package dev.wonkevich.stardust.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;

import dev.wonkevich.stardust.StardustConfig;

/**
 * Смерть. Клиент не знает, включено ли на сервере сохранение инвентаря, поэтому ждём: если рядом с телом
 * сразу появились шарики опыта - опыт выпал, и полоска рассыпается. Иначе ничего не делаем.
 */
public final class Death {
	/** Сколько тиков после смерти ждём выпавшие шарики. */
	private static final int WAIT_TICKS = 60;

	private static LocalPlayer dead;
	private static Vec3 where;
	private static int ticks;
	private static boolean burst;

	private Death() {
	}

	public static void tick(Minecraft mc) {
		LocalPlayer p = mc.player;

		if (p == null) {
			dead = null;
			return;
		}

		if (p.isDeadOrDying()) {
			if (dead != p) {
				dead = p;
				where = p.position();
				ticks = 0;
				burst = false;
			} else {
				ticks++;
			}
		} else if (dead != null) {
			// Возродились (это уже новый игрок) или смерть отменилась
			dead = null;
			XpBar.respawned();
		}
	}

	/** В мире появился новый шарик опыта. */
	public static void orbAppeared(ExperienceOrb orb) {
		if (dead == null || burst || ticks > WAIT_TICKS || where == null || orb.distanceToSqr(where) > 9) {
			return;
		}

		burst = true;

		if (!StardustConfig.enabled || !StardustConfig.screens || dead.isCreative() || dead.isSpectator()) {
			return;
		}

		float levels = XpBar.shownLevels();

		if (levels <= 0.01f) {
			return;
		}

		XpBar.loseAll();

		if (StardustConfig.hudComets) {
			HudComets.deathBurst(levels);
		}
	}
}
