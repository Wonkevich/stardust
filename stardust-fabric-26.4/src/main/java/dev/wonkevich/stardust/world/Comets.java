package dev.wonkevich.stardust.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import dev.wonkevich.stardust.StardustConfig;
import dev.wonkevich.stardust.compat.Compat;
import dev.wonkevich.stardust.hud.Death;
import dev.wonkevich.stardust.hud.HudComets;

/**
 * Кометы в мире. Шарик опыта двигается как обычно (его ведёт сервер), а комета рисуется рядом с ним:
 * голова кружит вокруг настоящей позиции, поэтому хвост закручивается дугами. Чем ближе игрок, тем меньше
 * круги - комета «садится» точно в игрока.
 */
public final class Comets {
	/** Сколько точек хвоста храним (тиков). */
	public static final int MAX_HISTORY = 40;
	/** Высота центра кометы над точкой шарика. */
	private static final double LIFT = 0.22;
	/** Ванильный шарик нарисован чуть выше своей позиции. */
	private static final double CLASSIC_LIFT = 0.175;
	/** Сколько тиков чужой подобранный опыт долетает до игрока. */
	private static final int COLLECT_TICKS = 6;

	/** Хвост одной кометы: позиции головы на концах тиков, новая - первая. */
	public static final class Trail {
		public int count() {
			return count;
		}

		/** Где была голова i тиков назад. */
		public Vec3 point(int i) {
			return new Vec3(xs[i], ys[i], zs[i]);
		}

		final double[] xs = new double[MAX_HISTORY];
		final double[] ys = new double[MAX_HISTORY];
		final double[] zs = new double[MAX_HISTORY];
		int count;
		final float phase;
		final float speed;
		final float tilt;
		/** 1 - обычная яркость; меньше - комета в толпе или у самого игрока и приглушена. */
		float dim = 1f;
		/** Размах кружения в прошлом и текущем тике: между ними плавно переходим. */
		double ampPrev;
		double amp;
		int seenTick;

		public float dim() {
			return dim;
		}

		Trail(int id) {
			Random r = new Random(id * 9781L + 13);
			phase = r.nextFloat() * 6.2831855f;
			speed = 0.16f + r.nextFloat() * 0.12f;
			tilt = (r.nextFloat() - 0.5f) * 1.2f;
		}

		void push(Vec3 p) {
			System.arraycopy(xs, 0, xs, 1, MAX_HISTORY - 1);
			System.arraycopy(ys, 0, ys, 1, MAX_HISTORY - 1);
			System.arraycopy(zs, 0, zs, 1, MAX_HISTORY - 1);
			xs[0] = p.x;
			ys[0] = p.y;
			zs[0] = p.z;
			count = Math.min(MAX_HISTORY, count + 1);
		}
	}

	private record Collected(int collectorId, int startTick) {
	}

	private static final Map<Integer, Trail> TRAILS = new HashMap<>();
	private static final Map<Integer, Collected> COLLECTED = new HashMap<>();
	/** Тестовые шарики команды /stardust test: живут только у нас, двигаем их сами. */
	private static final Map<Integer, Vec3> FAKE = new HashMap<>();
	private static final Random RANDOM = new Random();
	private static int fakeIds = -900_000;
	private static int ticks;
	private static ClientLevel lastLevel;

	// Камера последнего кадра - чтобы пересчитать точку мира в точку на экране
	private static final Quaternionf CAM_ROT = new Quaternionf();
	private static final Matrix4f PROJECTION = new Matrix4f();
	private static double camX;
	private static double camY;
	private static double camZ;
	private static boolean cameraValid;

	private Comets() {
	}

	public static int ticks() {
		return ticks;
	}

	public static void tick(Minecraft mc) {
		ClientLevel level = mc.level;

		if (level != lastLevel) {
			TRAILS.clear();
			COLLECTED.clear();
			FAKE.clear();
			cameraValid = false;
			lastLevel = level;
		}

		// /tick freeze: шарики стоят - кометы тоже замирают (не крутятся, хвост не сжимается).
		// /tick step и /tick rate работают как в ванили: время комет идёт вместе с тиками мира
		if (level == null || !Compat.ticking(level)) {
			return;
		}

		ticks++;
		moveFakes(mc, level);

		for (Entity e : level.entitiesForRendering()) {
			if (e instanceof ExperienceOrb orb) {
				Trail trail = TRAILS.get(orb.getId());
				double amp = amplitude(orb);

				if (trail == null) {
					trail = new Trail(orb.getId());
					trail.amp = amp;
					TRAILS.put(orb.getId(), trail);
					Death.orbAppeared(orb);
				}

				trail.ampPrev = trail.amp;
				trail.amp = amp;
				trail.seenTick = ticks;
				trail.push(head(orb, 1f));
			}
		}

		TRAILS.values().removeIf(t -> t.seenTick != ticks);

		if (!StardustConfig.classic) {
			dimCrowds(mc.player);
		}

		// Чужой подобранный опыт долетел. Сам шарик уберёт сервер: склеенный шарик подбирается по частям
		COLLECTED.values().removeIf(c -> ticks - c.startTick() >= COLLECT_TICKS);
	}

	/**
	 * Кометы светятся «добавочно»: десяток в одной точке складывается в белое пятно. Поэтому комета в толпе
	 * приглушается (чем больше соседей ближе блока, тем сильнее), а у самого игрока - ещё и потому,
	 * что там шарики ждут очереди на подбор и кружат на месте.
	 */
	private static void dimCrowds(LocalPlayer me) {
		Trail[] all = TRAILS.values().toArray(new Trail[0]);
		int n = all.length;
		int[] near = new int[n];

		if (n <= 200) {
			for (int i = 0; i < n; i++) {
				Trail a = all[i];

				for (int j = i + 1; j < n; j++) {
					Trail b = all[j];
					double dx = a.xs[0] - b.xs[0];
					double dy = a.ys[0] - b.ys[0];
					double dz = a.zs[0] - b.zs[0];

					if (dx * dx + dy * dy + dz * dz < 1.0) {
						near[i]++;
						near[j]++;
					}
				}
			}
		} else {
			// Ферма на сотни шариков: считать дорого, просто приглушаем все
			Arrays.fill(near, 6);
		}

		for (int i = 0; i < n; i++) {
			Trail a = all[i];
			float target = 1f / (float) Math.sqrt(1 + near[i] * 0.8f);

			if (me != null) {
				double dx = a.xs[0] - me.getX();
				double dy = a.ys[0] - (me.getY() + me.getBbHeight() * 0.5);
				double dz = a.zs[0] - me.getZ();
				double d = Math.sqrt(dx * dx + dy * dy + dz * dz);

				if (d < 1.6) {
					target *= 0.4f + 0.6f * (float) (d / 1.6);
				}
			}

			a.dim += (target - a.dim) * 0.35f;
		}
	}

	public static int count() {
		return TRAILS.size();
	}

	public static Trail trail(int id) {
		return TRAILS.get(id);
	}

	/** Откуда вылетает подобранный опыт: голова кометы или центр обычного шарика. */
	public static Vec3 pickupPoint(ExperienceOrb orb) {
		if (!StardustConfig.classic) {
			return head(orb, 1f);
		}

		// Классика: в момент подбора шарик уже у ног, под краем экрана - и все вылетали бы из одной точки.
		// Берём последнее место за пару тиков, где шарик ещё был виден на экране.
		Minecraft mc = Minecraft.getInstance();
		int w = mc.getWindow().getGuiScaledWidth();
		int h = mc.getWindow().getGuiScaledHeight();
		Vec3 now = orb.position().add(0, CLASSIC_LIFT, 0);
		Trail tr = TRAILS.get(orb.getId());

		if (visible(now, w, h) || tr == null) {
			return now;
		}

		for (int i = 0; i < Math.min(tr.count, 10); i++) {
			Vec3 p = new Vec3(tr.xs[i], tr.ys[i], tr.zs[i]);

			if (visible(p, w, h)) {
				return p;
			}
		}

		return now;
	}

	/** Точка на экране и выше полоски опыта. */
	private static boolean visible(Vec3 p, int w, int h) {
		float[] s = project(p, w, h);
		return s != null && s[0] >= 4 && s[0] <= w - 4 && s[1] >= 4 && s[1] <= h - 40;
	}

	/**
	 * Насколько широко кружит комета: далеко от игрока - лениво парит, рядом - широкие дуги,
	 * у самого игрока - летит ровно в цель. Считается раз в тик.
	 */
	private static double amplitude(ExperienceOrb orb) {
		Player near = orb.level().getNearestPlayer(orb, 8.0);

		if (near == null) {
			return 0.14;
		}

		return 0.38 * clamp((Math.sqrt(near.distanceToSqr(orb)) - 0.7) / 2.6);
	}

	/** Где голова кометы. partial - доля тика (1 - конец текущего тика). */
	public static Vec3 head(ExperienceOrb orb, float partial) {
		double x = orb.xo + (orb.getX() - orb.xo) * partial;
		double y = orb.yo + (orb.getY() - orb.yo) * partial + LIFT;
		double z = orb.zo + (orb.getZ() - orb.zo) * partial;

		if (StardustConfig.classic) {
			// Классика: без кружения, ровно там, где ванильная игра рисует шарик
			return new Vec3(x, y - LIFT + CLASSIC_LIFT, z);
		}

		Trail tr = TRAILS.get(orb.getId());
		float phase = tr != null ? tr.phase : 0f;
		float speed = tr != null ? tr.speed : 0.2f;
		float tilt = tr != null ? tr.tilt : 0f;
		double amp = tr != null ? tr.ampPrev + (tr.amp - tr.ampPrev) * partial : 0.14;
		// Время головы отстаёт на тик: при partial = 1 голова как раз в точке последнего тика
		float t = ticks - 1 + partial;

		Collected c = COLLECTED.get(orb.getId());

		if (c != null) {
			Entity who = orb.level().getEntity(c.collectorId());
			float k = (float) clamp((t - c.startTick() + 1) / COLLECT_TICKS);
			float e = k * k * (3 - 2 * k);
			amp *= 1 - e;

			if (who != null) {
				double tx = who.xo + (who.getX() - who.xo) * partial;
				double ty = who.yo + (who.getY() - who.yo) * partial + who.getBbHeight() * 0.55;
				double tz = who.zo + (who.getZ() - who.zo) * partial;
				x += (tx - x) * e;
				y += (ty - y) * e;
				z += (tz - z) * e;
			}
		}

		double a = t * speed + phase;
		double ox = Math.sin(a) * amp;
		double oz = Math.cos(a) * amp;
		double oy = Math.sin(a * 1.31 + phase) * amp * (0.45 + tilt * 0.3) + Math.sin(t * 0.09 + phase) * 0.05;
		return new Vec3(x + ox, y + oy, z + oz);
	}

	/** Опыт подобрал кто-то другой: шарик ещё несколько тиков летит к нему, потом исчезает. */
	public static void collectedByOther(ExperienceOrb orb, Entity collector) {
		COLLECTED.put(orb.getId(), new Collected(collector.getId(), ticks));
	}

	public static void forget(int id) {
		TRAILS.remove(id);
		COLLECTED.remove(id);
		FAKE.remove(id);
	}

	/** Запомнить камеру кадра (вызывается при отрисовке кометы). */
	public static void captureCamera(Vec3 pos, Quaternionf orientation, Matrix4f projection) {
		if (pos == null || orientation == null || projection == null) {
			return;
		}

		camX = pos.x;
		camY = pos.y;
		camZ = pos.z;
		CAM_ROT.set(orientation);
		PROJECTION.set(projection);
		cameraValid = true;
	}

	/**
	 * Где на экране видна точка мира, или null: за спиной, за краем экрана или за блоками.
	 * Опыт, который не видно, прилетает в полоску снизу - иначе комета появлялась бы посреди стены.
	 */
	public static float[] visiblePoint(Vec3 p, int guiWidth, int guiHeight) {
		float[] s = project(p, guiWidth, guiHeight);

		if (s == null || s[0] < 0 || s[0] > guiWidth || s[1] < 0 || s[1] > guiHeight) {
			return null;
		}

		Minecraft mc = Minecraft.getInstance();

		if (mc.level != null && mc.player != null) {
			Vec3 cam = new Vec3(camX, camY, camZ);
			BlockHitResult hit = mc.level.clip(new ClipContext(cam, p, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));

			if (hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceToSqr(cam) < p.distanceToSqr(cam) - 0.25) {
				return null;
			}
		}

		return s;
	}

	/** Точка мира в координатах интерфейса. null - камера неизвестна или точка за спиной. */
	public static float[] project(Vec3 p, int guiWidth, int guiHeight) {
		if (!cameraValid) {
			return null;
		}

		Vector3f rel = new Vector3f((float) (p.x - camX), (float) (p.y - camY), (float) (p.z - camZ));
		CAM_ROT.transformInverse(rel);
		Vector4f clip = new Vector4f(rel, 1f);
		PROJECTION.transform(clip);

		if (clip.w <= 0.05f) {
			return null;
		}

		float nx = clip.x / clip.w;
		float ny = clip.y / clip.w;
		return new float[] {(nx * 0.5f + 0.5f) * guiWidth, (1f - (ny * 0.5f + 0.5f)) * guiHeight};
	}

	/** Сколько точек интерфейса занимает один блок на таком расстоянии. 0 - камера неизвестна или точка за спиной. */
	public static float pixelsPerBlock(Vec3 p, int guiHeight) {
		if (!cameraValid) {
			return 0f;
		}

		Vector3f rel = new Vector3f((float) (p.x - camX), (float) (p.y - camY), (float) (p.z - camZ));
		CAM_ROT.transformInverse(rel);
		float w = PROJECTION.transform(new Vector4f(rel, 1f)).w;
		return w <= 0.05f ? 0f : Math.abs(PROJECTION.m11()) * 0.5f * guiHeight / w;
	}

	/** Насыпать вокруг игрока шариков опыта (только у себя): посмотреть, как это выглядит, без мобов. */
	public static int spawnTest(Minecraft mc, int count) {
		LocalPlayer p = mc.player;
		ClientLevel level = mc.level;

		if (p == null || level == null) {
			return 0;
		}

		int[] values = {1, 1, 2, 3, 3, 5, 7, 11, 17, 25, 37, 73};

		for (int i = 0; i < count; i++) {
			double ang = i * (Math.PI * 2 / count) + RANDOM.nextDouble() * 0.4;
			double dist = 3.5 + RANDOM.nextDouble() * 3;
			double x = p.getX() + Math.cos(ang) * dist;
			double z = p.getZ() + Math.sin(ang) * dist;
			double y = p.getY() + 0.3 + RANDOM.nextDouble() * 1.2;
			ExperienceOrb orb = new ExperienceOrb(level, x, y, z, values[RANDOM.nextInt(values.length)]);
			orb.setId(fakeIds--);
			Compat.addClientEntity(level, orb);
			FAKE.put(orb.getId(), Vec3.ZERO);
		}

		return count;
	}

	/** Тестовые шарики: секунду парят, потом летят в игрока и «подбираются». */
	private static void moveFakes(Minecraft mc, ClientLevel level) {
		if (FAKE.isEmpty()) {
			return;
		}

		LocalPlayer p = mc.player;
		List<Integer> picked = new ArrayList<>();

		for (Map.Entry<Integer, Vec3> f : FAKE.entrySet()) {
			Entity e = level.getEntity(f.getKey());

			if (!(e instanceof ExperienceOrb orb) || p == null) {
				picked.add(f.getKey());
				continue;
			}

			Vec3 v = f.getValue();
			Vec3 target = p.position().add(0, p.getBbHeight() * 0.5, 0);
			Vec3 to = target.subtract(orb.position());
			double d = to.length();

			if (orb.tickCount > 15) {
				v = v.add(to.normalize().scale(0.05)).scale(0.93);
			} else {
				v = v.add(0, 0.004, 0).scale(0.9);
			}

			f.setValue(v);
			orb.setNoGravity(true);
			orb.setDeltaMovement(Vec3.ZERO);
			orb.setPos(orb.position().add(v));

			if (orb.tickCount > 15 && d < 0.9) {
				picked.add(f.getKey());
				HudComets.pickedUp(pickupPoint(orb), orb.getValue(), true, orb.tickCount, trail(orb.getId()));
			}
		}

		for (int id : picked) {
			level.removeEntity(id, Entity.RemovalReason.DISCARDED);
			forget(id);
		}
	}

	private static double clamp(double v) {
		return v < 0 ? 0 : (v > 1 ? 1 : v);
	}

	/** Длина хвоста в тиках с учётом настроек. */
	public static int trailTicks() {
		return Math.max(3, Math.min(MAX_HISTORY - 1, Math.round(14 * StardustConfig.trailLength / 100f)));
	}
}
