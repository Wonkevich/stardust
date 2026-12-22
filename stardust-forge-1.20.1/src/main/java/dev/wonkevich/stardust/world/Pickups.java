package dev.wonkevich.stardust.world;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;

import dev.wonkevich.stardust.StardustConfig;
import dev.wonkevich.stardust.hud.HudComets;

/** Сервер сообщил «этот игрок подобрал этот шарик». Решаем, что показать вместо ванильного подбора. */
public final class Pickups {
	private Pickups() {
	}

	/** @return true - обработали сами, ванильный подбор не нужен */
	public static boolean handle(int itemId, int playerId) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;

		if (!StardustConfig.enabled || level == null) {
			return false;
		}

		Entity e = level.getEntity(itemId);

		if (!(e instanceof ExperienceOrb orb)) {
			return false;
		}

		Entity who = level.getEntity(playerId);

		if (who == null) {
			return false;
		}

		if (who == mc.player) {
			// Наш опыт: комета отрывается от мира и летит в полоску
			// Шарик не убираем: несколько одинаковых шариков игра склеивает в один, и сервер «высасывает» его
			// по частям - каждая часть приходит отдельным подбором. Когда он кончится, сервер уберёт его сам
			// (так же делает и ванильная игра).
			HudComets.pickedUp(Comets.pickupPoint(orb), orb.getValue(), false, orb.tickCount, Comets.trail(orb.getId()));
			return true;
		}

		if (StardustConfig.classic) {
			// Классический вид: чужой подбор как в ванили
			return false;
		}

		// Чужой: долетает до того игрока и гаснет, тихий звук на месте
		Comets.collectedByOther(orb, who);

		if (!orb.isSilent()) {
			level.playLocalSound(orb.getX(), orb.getY(), orb.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS,
					0.08f, 0.6f + level.getRandom().nextFloat() * 0.5f, false);
		}

		return true;
	}
}
