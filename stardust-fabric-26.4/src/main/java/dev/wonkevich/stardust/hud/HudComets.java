package dev.wonkevich.stardust.hud;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import dev.wonkevich.stardust.Palette;
import dev.wonkevich.stardust.Stardust;
import dev.wonkevich.stardust.StardustConfig;
import dev.wonkevich.stardust.compat.Compat;
import dev.wonkevich.stardust.compat.Gfx;
import dev.wonkevich.stardust.mixin.ContainerScreenAccessor;
import dev.wonkevich.stardust.world.Comets;

/**
 * Кометы на экране. Подобранный опыт «отрывается» от мира в той точке экрана, где был шарик, летит по дуге
 * и влетает в полоску опыта точно туда, где кончается заливка. Полоска в месте удара вспыхивает.
 * Ещё опыт может лететь из полоски в предмет (зачарование, наковальня), в чинящийся предмет (починка)
 * или разлетаться и гаснуть (смерть).
 */
public final class HudComets {
	private static final Identifier GLOW = Stardust.id("textures/gui/glow.png");
	private static final Identifier STAR = Stardust.id("textures/gui/star.png");
	static final int BAR_WIDTH = 182;
	private static final int TRAIL_POINTS = 48;
	/** Больше комет на экране одновременно не запускаем - остальной опыт просто звучит. */
	private static final int MAX_FLIGHTS = 48;
	private static final float FLASH_S = 0.45f;
	private static final float RING_S = 0.9f;
	/** Доля полёта, после которой комета уже не меняет цель. */
	private static final float LATE = 0.55f;
	/** К этой доле полёта комета из мира уменьшается до обычного размера. */
	private static final float SETTLE = 0.65f;
	private static final int TAKEOVER_TICKS = 12;
	private static final float GLOW_SIZE = 20f;
	private static final float STAR_SIZE = 16f;
	/** Поперечник свечения и размах лучей кометы в мире, в блоках (см. CometGeometry). */
	private static final float WORLD_GLOW = 0.6f;
	private static final float WORLD_STAR = 1.1f;
	/** Сколько ждём, не ушёл ли подобранный опыт на починку предмета. */
	private static final long MENDING_WAIT_NS = 700_000_000L;
	private static final EquipmentSlot[] EQUIPMENT = {
			EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final Random RANDOM = new Random();

	/** Куда летит: в полоску, в точку экрана (предмет) или разлетается и гаснет. */
	private enum Kind {
		BAR, POINT, FADE
	}

	private static final class Flight {
		Kind kind = Kind.BAR;
		float sx;
		float sy;
		float cx;
		float cy;
		/** Цель для POINT и FADE. */
		float ex;
		float ey;
		/** Старт берётся с края заливки полоски в момент вылета (трата опыта). */
		boolean fromBar;
		boolean aimed;
		long start;
		float duration;
		int value;
		boolean test;
		/** Опыт подобран из мира: полоске нужно отдать его долю, куда бы он ни прилетел. */
		boolean pickup;
		int color;
		float scale;
		float spin;
		boolean classic;
		int icon;
		float phase;
		/** Починка: что было надето в момент подбора. */
		Item[] items;
		int[] damage;
		long mendingUntil;
		final float[] tx = new float[TRAIL_POINTS];
		final float[] ty = new float[TRAIL_POINTS];
		final long[] tt = new long[TRAIL_POINTS];
		int tn;
		/** Уровень на полоске в прошлом кадре, -1 - ещё не смотрели. */
		int level = -1;
		float lastTx;
		/** Полоска перескочила на новый уровень: на сколько сместилась цель и в какой момент полёта. */
		float shift;
		float shiftAt;
		boolean locked;
		/** Продолжает комету из мира (см. takeOver). */
		boolean fromWorld;
		/** Во сколько раз свечение и лучи в начале полёта крупнее обычного. */
		float nearGlow = 1f;
		float nearStar = 1f;
	}

	private record Flash(float x, float y, int color, long start, float scale, boolean bar) {
	}

	private static final List<Flight> FLIGHTS = new ArrayList<>();
	private static final List<Flash> FLASHES = new ArrayList<>();
	private static long ringStart = -1;
	/** Результат {@link #position}. */
	private static float posX;
	private static float posY;

	private HudComets() {
	}

	public static void tick(Minecraft mc) {
		if (mc.level == null && (!FLIGHTS.isEmpty() || !FLASHES.isEmpty())) {
			FLIGHTS.clear();
			FLASHES.clear();
			XpBar.reset();
		}
	}

	/**
	 * Мы подобрали опыт: летит в полоску (или просто звук, если полёт выключен).
	 *
	 * @param test шарик от /stardust test: сервер о нём не знает, настоящего опыта нет - полоска заполняется
	 *             только на экране, чтобы было видно, как это работает
	 * @param age  возраст шарика в тиках - чтобы цвет кометы продолжил переливаться с того же места
	 * @param trail хвост кометы в мире: на экране она летит дальше с ним же; может быть null
	 */
	public static void pickedUp(Vec3 world, int value, boolean test, float age, Comets.Trail trail) {
		Minecraft mc = Minecraft.getInstance();
		// В творческом полоски опыта нет, а при «дожде» из сотен шариков (ферма) не перегружаем экран
		boolean noBar = mc.player == null || mc.player.isCreative() || mc.player.isSpectator();

		if (StardustConfig.hudComets && !noBar && FLIGHTS.size() < MAX_FLIGHTS) {
			launch(world, value, test, age, trail);
		} else {
			Melody.play();

			if (test) {
				XpBar.testExperience(value);
			}
		}
	}

	/** Точка закрыта окном контейнера (с небольшим запасом по краям). */
	private static boolean underWindow(Minecraft mc, float x, float y) {
		if (!(Compat.screen(mc) instanceof AbstractContainerScreen<?> screen)) {
			return false;
		}

		ContainerScreenAccessor a = (ContainerScreenAccessor) screen;
		int pad = 8;
		return x >= a.stardust$leftPos() - pad && x <= a.stardust$leftPos() + a.stardust$imageWidth() + pad
				&& y >= a.stardust$topPos() - pad && y <= a.stardust$topPos() + a.stardust$imageHeight() + pad;
	}

	/** Запустить комету из точки мира в полоску опыта. */
	private static void launch(Vec3 world, int value, boolean test, float age, Comets.Trail trail) {
		Minecraft mc = Minecraft.getInstance();
		int w = mc.getWindow().getGuiScaledWidth();
		int h = mc.getWindow().getGuiScaledHeight();
		float[] s = Comets.visiblePoint(world, w, h);

		Flight f = create(value);
		boolean seen = false;

		if (s == null || underWindow(mc, s[0], s[1])) {
			// Шарик не видно (за спиной, за краем экрана, за стеной или за окном точила, печки, сундука) -
			// опыт выныривает снизу из-под полоски
			f.sx = barLeft(w) - 40 + RANDOM.nextFloat() * (BAR_WIDTH + 80);
			f.sy = h + 10;
		} else {
			f.sx = clamp(s[0], 6, w - 6);
			f.sy = clamp(s[1], 6, h - 6);
			seen = true;
		}

		float tx = barLeft(w) + BAR_WIDTH * (mc.player != null ? XpBar.target(mc.player) : 0.5f);
		aim(f, tx, barY(h));
		f.start = System.nanoTime();
		f.phase = age - nowTicks(f.start);

		if (seen && !f.classic) {
			takeOver(f, world, trail, w, h);
		}

		f.test = test;
		f.pickup = true;

		if (!test && mc.player != null) {
			snapshotEquipment(f, mc.player);
		}

		FLIGHTS.add(f);
		XpBar.launch(value);
	}

	/** Комета на экране начинает того же размера и с тем же хвостом, какой была в мире: перехода не видно. */
	private static void takeOver(Flight f, Vec3 world, Comets.Trail trail, int w, int h) {
		f.fromWorld = true;
		float block = Comets.pixelsPerBlock(world, h) * Palette.scale(f.value);
		f.nearGlow = clamp(block * WORLD_GLOW / (GLOW_SIZE * f.scale), 1f, 3f);
		f.nearStar = clamp(block * WORLD_STAR / (STAR_SIZE * f.scale), 1f, 5f);

		if (trail == null) {
			return;
		}

		for (int i = Math.min(trail.count() - 1, Math.min(Comets.trailTicks(), TAKEOVER_TICKS)); i >= 1; i--) {
			float[] p = Comets.project(trail.point(i), w, h);

			if (p == null) {
				f.tn = 0;
			} else {
				addTrail(f, p[0], p[1], f.start - i * 50_000_000L);
			}
		}
	}

	/**
	 * Потратили уровни (зачарование, наковальня): опыт вылетает из полоски, пока она убывает,
	 * и влетает в предмет в точке (x, y).
	 */
	public static void spend(int levels, float x, float y) {
		int n = Math.max(3, Math.min(20, 2 + levels * 2));
		long now = System.nanoTime();
		// Вылеты растянуты на время, пока убывает полоска
		float spread = Math.min(0.9f, 0.25f + levels * 0.12f);

		for (int i = 0; i < n && FLIGHTS.size() < MAX_FLIGHTS * 2; i++) {
			Flight f = create(3 + levels * 4 + RANDOM.nextInt(6));
			f.kind = Kind.POINT;
			f.fromBar = true;
			f.ex = x + (RANDOM.nextFloat() - 0.5f) * 6;
			f.ey = y + (RANDOM.nextFloat() - 0.5f) * 6;
			f.start = now + (long) (spread * 1e9 * i / n);
			f.scale *= 0.85f;
			FLIGHTS.add(f);
		}
	}

	/** Смерть: опыт вылетает из полоски к телу (в центр экрана) и гаснет. */
	public static void deathBurst(float levels) {
		Minecraft mc = Minecraft.getInstance();
		int w = mc.getWindow().getGuiScaledWidth();
		int h = mc.getWindow().getGuiScaledHeight();
		int n = Math.max(6, Math.min(28, 4 + Math.round(levels)));
		long now = System.nanoTime();
		float fill = levels >= 1 ? 1f : Math.max(0.1f, levels);

		for (int i = 0; i < n && FLIGHTS.size() < MAX_FLIGHTS * 2; i++) {
			Flight f = create(1 + RANDOM.nextInt(Math.max(2, Math.round(levels * 3))));
			f.kind = Kind.FADE;
			f.sx = barLeft(w) + BAR_WIDTH * fill * RANDOM.nextFloat();
			f.sy = barY(h);
			float ex = w / 2f + (RANDOM.nextFloat() - 0.5f) * 140;
			float ey = h * 0.42f + (RANDOM.nextFloat() - 0.5f) * 70;
			f.ex = ex;
			f.ey = ey;
			aim(f, ex, ey);
			f.start = now + (long) (1.0e9 * i / n);
			f.duration *= 1.6f;
			FLIGHTS.add(f);
		}
	}

	private static Flight create(int value) {
		Flight f = new Flight();
		f.value = value;
		f.color = Palette.of(value);
		f.classic = StardustConfig.classic;
		f.scale = f.classic ? StardustConfig.size / 100f
				: Math.min(1.6f, 0.8f + 0.12f * (float) (Math.log(value + 1) / Math.log(2))) * StardustConfig.size / 100f;
		f.spin = RANDOM.nextFloat() * 6.28f;
		f.icon = icon(value);
		f.phase = RANDOM.nextFloat() * 20f;
		f.duration = 0.5f;
		return f;
	}

	/** Дуга от старта к цели: точка изгиба сбоку от прямой и выше. */
	private static void aim(Flight f, float tx, float ty) {
		float dx = tx - f.sx;
		float dy = ty - f.sy;
		float len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		// Классический шарик летит более пологой дугой
		float bend = f.classic ? 0.1f + RANDOM.nextFloat() * 0.15f : 0.22f + RANDOM.nextFloat() * 0.3f;
		float side = (RANDOM.nextBoolean() ? 1 : -1) * bend * len;
		f.cx = (f.sx + tx) / 2f + (-dy / len) * side;
		f.cy = (f.sy + ty) / 2f + (dx / len) * side - len * 0.28f;
		f.duration = 0.42f + Math.min(0.35f, len / 1000f) + RANDOM.nextFloat() * 0.12f;
		f.aimed = true;
	}

	/** Запоминаем, насколько поношены надетые предметы: если опыт уйдёт на починку, увидим по прочности. */
	private static void snapshotEquipment(Flight f, LocalPlayer p) {
		Item[] items = new Item[EQUIPMENT.length];
		int[] damage = new int[EQUIPMENT.length];
		boolean any = false;

		for (int i = 0; i < EQUIPMENT.length; i++) {
			ItemStack st = p.getItemBySlot(EQUIPMENT[i]);
			items[i] = st.getItem();
			damage[i] = st.isEmpty() ? 0 : st.getDamageValue();
			any |= !st.isEmpty() && st.isDamaged();
		}

		if (any) {
			f.items = items;
			f.damage = damage;
			f.mendingUntil = System.nanoTime() + MENDING_WAIT_NS;
		}
	}

	/** Какой предмет починился с момента подбора: индекс в EQUIPMENT или -1. */
	private static int mended(Flight f, LocalPlayer p) {
		for (int i = 0; i < EQUIPMENT.length; i++) {
			ItemStack st = p.getItemBySlot(EQUIPMENT[i]);

			if (!st.isEmpty() && st.getItem() == f.items[i] && st.getDamageValue() < f.damage[i]) {
				return i;
			}
		}

		return -1;
	}

	/** Где на экране этот предмет: слот хотбара, слот второй руки или полоска брони. */
	private static float[] equipmentPos(int i, LocalPlayer p, int w, int h) {
		return switch (i) {
			case 0 -> new float[] {w / 2f - 80 + Compat.selectedSlot(p) * 20, h - 11};
			case 1 -> new float[] {p.getMainArm() == HumanoidArm.RIGHT ? w / 2f - 109 : w / 2f + 109, h - 11};
			default -> new float[] {w / 2f - 91 + 40, h - 45};
		};
	}

	/** Новый уровень: кольцо из искр вокруг цифры уровня. */
	public static void levelUp() {
		if (StardustConfig.enabled && !StardustConfig.classic) {
			ringStart = System.nanoTime();
		}
	}

	/** Слой интерфейса над полоской опыта: летящие кометы, вспышки, кольцо нового уровня. */
	public static void hudLayer(GuiGraphicsExtractor g) {
		LocalPlayer p = Minecraft.getInstance().player;

		if (p != null) {
			XpBar.frame(p);
			render(g);
		}
	}

	/** Если открыт экран с опытом, кометы рисуются поверх него (см. ScreenOverlay). */
	private static void render(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();

		if (mc.player != null && !ScreenOverlay.active()) {
			draw(g);
		}
	}

	/** Нарисовать и продвинуть все полёты и вспышки. Вызывается один раз за кадр - из интерфейса или поверх экрана. */
	public static void draw(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;

		if (p == null) {
			return;
		}

		long now = System.nanoTime();
		int w = g.guiWidth();
		int h = g.guiHeight();
		float bright = StardustConfig.brightness / 100f;
		float barLeft = barLeft(w);
		float barTx = barLeft + BAR_WIDTH * XpBar.target(p);
		float barTy = barY(h);

		Iterator<Flight> it = FLIGHTS.iterator();

		while (it.hasNext()) {
			Flight f = it.next();

			if (now < f.start) {
				continue;
			}

			f.color = Palette.color(f.value, nowTicks(now) + f.phase);

			// Вылет из полоски: стартуем с края заливки в этот момент
			if (f.fromBar && !f.aimed) {
				f.sx = barLeft + BAR_WIDTH * XpBar.progress(p) + (RANDOM.nextFloat() - 0.5f) * 4;
				f.sy = barTy;
				aim(f, f.ex, f.ey);
			}

			float t = (now - f.start) / 1e9f / f.duration;

			// Починка: прочность предмета выросла - значит опыт ушёл в него, разворачиваем комету
			if (f.items != null && f.kind == Kind.BAR) {
				int slot = mended(f, p);

				if (slot >= 0) {
					position(f, Math.min(t, 0.999f), barTarget(f, barTx, t), barTy);
					float[] to = equipmentPos(slot, p, w, h);
					f.kind = Kind.POINT;
					f.items = null;
					f.sx = posX;
					f.sy = posY;
					f.ex = to[0];
					f.ey = to[1];
					aim(f, to[0], to[1]);
					f.duration *= 0.8f;
					f.start = now;
					t = 0;
				} else if (now > f.mendingUntil) {
					f.items = null;
				}
			}

			float tx = f.kind == Kind.BAR ? barTarget(f, barTx, t) : f.ex;
			float ty = f.kind == Kind.BAR ? barTy : f.ey;

			if (t >= 1f) {
				it.remove();
				arrive(f, tx, ty, now);
				continue;
			}

			position(f, t, tx, ty);
			float x = posX;
			float y = posY;
			// Смерть: комета гаснет на подлёте
			float fade = f.kind == Kind.FADE && t > 0.45f ? 1f - (t - 0.45f) / 0.55f : 1f;

			if (f.classic) {
				drawOrb(g, f, x, y, t, fade);
				continue;
			}

			addTrail(f, x, y, now);
			drawComet(g, f, x, y, t, now, bright * fade);
		}

		// Вспышки: в полоске - с волной света, на предмете - просто вспышка
		Iterator<Flash> fl = FLASHES.iterator();

		while (fl.hasNext()) {
			Flash f = fl.next();
			float t = (now - f.start()) / 1e9f / FLASH_S;

			if (t >= 1f) {
				fl.remove();
				continue;
			}

			float fade = (1 - t) * (1 - t);
			sprite(g, GLOW, f.x(), f.y(), (12 + 24 * t) * f.scale(), 0, f.color(), fade * 0.7f * bright);
			sprite(g, STAR, f.x(), f.y(), (14 + 16 * t) * f.scale(), t * 2f, Palette.towardWhite(f.color(), 0.6f), fade * 0.65f * bright);

			if (!f.bar()) {
				continue;
			}

			// Волна света по полоске в обе стороны
			for (int k = -6; k <= 6; k++) {
				if (k == 0) {
					continue;
				}

				float px = f.x() + k * 7 * (0.6f + t);

				if (px < barLeft || px > barLeft + BAR_WIDTH) {
					continue;
				}

				float a = fade * (1 - Math.abs(k) / 7f) * 0.45f;
				sprite(g, GLOW, px, f.y(), 9, 0, f.color(), a * bright);
			}
		}

		// Кольцо нового уровня вокруг цифры
		if (ringStart >= 0) {
			float t = (now - ringStart) / 1e9f / RING_S;

			if (t >= 1f) {
				ringStart = -1;
			} else {
				float cx = w / 2f;
				float cy = h - 35;
				float fade = (1 - t);
				float radius = 6 + 46 * (1 - (1 - t) * (1 - t));
				int gold = 0xFFD54A;
				sprite(g, GLOW, cx, cy, 30 + 30 * t, 0, gold, fade * 0.55f * bright);

				for (int i = 0; i < 14; i++) {
					double a = i * Math.PI * 2 / 14 + t * 1.2;
					float px = cx + (float) Math.cos(a) * radius * 1.6f;
					float py = cy + (float) Math.sin(a) * radius * 0.7f;
					sprite(g, STAR, px, py, 10 * (1 - t * 0.5f), (float) a + t * 4, i % 2 == 0 ? gold : 0x9CFF4A, fade * 0.75f * bright);
				}
			}
		}
	}

	/** Комета долетела. */
	private static void arrive(Flight f, float x, float y, long now) {
		switch (f.kind) {
			case BAR -> {
				if (f.test) {
					XpBar.testExperience(f.value);
				}

				XpBar.hit(f.value);
				Melody.play();

				if (!f.classic) {
					FLASHES.add(new Flash(x, y, f.color, now, f.scale, true));
				}
			}
			case POINT -> {
				// Подобранный опыт ушёл на починку - полоске всё равно отдаём его долю
				if (f.pickup) {
					XpBar.hit(f.value);
					Melody.play();
				}

				if (!f.classic) {
					FLASHES.add(new Flash(x, y, f.color, now, f.scale * 0.8f, false));
				}
			}
			case FADE -> {
			}
		}
	}

	/**
	 * Куда по горизонтали летит комета. С новым уровнем заливка прыгает из конца полоски в начало: цель переводим
	 * плавно, а комета, которая уже почти долетела, садится туда, куда летела. Иначе она прыгнула бы через весь экран.
	 */
	private static float barTarget(Flight f, float barTx, float t) {
		int level = (int) XpBar.shownLevels();

		if (f.level >= 0 && level != f.level) {
			if (t > LATE) {
				f.locked = true;
			} else {
				f.shift = f.lastTx - barTx;
				f.shiftAt = t;
			}
		}

		f.level = level;

		if (!f.locked) {
			float left = Math.max(0f, 1f - (t - f.shiftAt) / (1f - f.shiftAt));
			f.lastTx = barTx + f.shift * left * left * (3 - 2 * left);
		}

		return f.lastTx;
	}

	/** Точка на дуге с плавным разгоном и торможением - в {@link #posX}, {@link #posY}. */
	private static void position(Flight f, float t, float tx, float ty) {
		// Разгон не слишком плавный: иначе комета в начале заметно висит на месте
		float k = -2 * t + 2;
		float e = t < 0.5f ? 2 * t * t : 1 - k * k / 2;
		float u = 1 - e;
		posX = u * u * f.sx + 2 * u * e * f.cx + e * e * tx;
		posY = u * u * f.sy + 2 * u * e * f.cy + e * e * ty;
	}

	private static void addTrail(Flight f, float x, float y, long now) {
		if (f.tn > 0) {
			int last = f.tn - 1;
			float dx = x - f.tx[last];
			float dy = y - f.ty[last];

			if (dx * dx + dy * dy < 0.25f) {
				return;
			}
		}

		if (f.tn == TRAIL_POINTS) {
			System.arraycopy(f.tx, 1, f.tx, 0, TRAIL_POINTS - 1);
			System.arraycopy(f.ty, 1, f.ty, 0, TRAIL_POINTS - 1);
			System.arraycopy(f.tt, 1, f.tt, 0, TRAIL_POINTS - 1);
			f.tn--;
		}

		f.tx[f.tn] = x;
		f.ty[f.tn] = y;
		f.tt[f.tn] = now;
		f.tn++;
	}

	private static void drawComet(GuiGraphicsExtractor g, Flight f, float x, float y, float t, long now, float bright) {
		float k = f.fromWorld ? Math.max(0f, 1f - t / SETTLE) : 0f;
		float near = k * k * (3 - 2 * k);
		float glow = f.scale * (1 + (f.nearGlow - 1) * near);
		float star = f.scale * (1 + (f.nearStar - 1) * near);
		drawTrail(g, f, now, glow, near, bright);

		int hot = Palette.towardWhite(f.color, 0.7f);
		sprite(g, GLOW, x, y, GLOW_SIZE * glow, 0, f.color, 0.55f * bright);
		sprite(g, GLOW, x, y, 10 * glow, 0, 0xFFFFFF, 0.85f * bright);
		sprite(g, STAR, x, y, STAR_SIZE * star, f.spin + t * 5f, hot, 0.65f * bright);
	}

	/** Хвост - цепочка мягких пятен: широкое цветное свечение и светлая сердцевина, как у комет в мире. */
	private static void drawTrail(GuiGraphicsExtractor g, Flight f, long now, float size, float near, float bright) {
		// Сразу после подбора хвост ещё длинный, как в мире, и укорачивается в полёте
		float life = (0.2f + 0.4f * near) * StardustConfig.trailLength / 100f;
		boolean crowd = FLIGHTS.size() > 16;
		int hot = Palette.towardWhite(f.color, 0.75f);

		for (int i = f.tn - 2; i >= 0; i--) {
			float age0 = (now - f.tt[i]) / 1e9f / life;
			float age1 = (now - f.tt[i + 1]) / 1e9f / life;

			if (age1 >= 1f) {
				break;
			}

			float dx = f.tx[i + 1] - f.tx[i];
			float dy = f.ty[i + 1] - f.ty[i];
			float width = (3 + 9 * (1 - Math.max(0f, age1))) * size;
			// Пятна ложатся внахлёст, иначе тонкий конец хвоста распадается на точки. Когда комет много - реже
			float spacing = crowd ? 4.5f : Math.max(1f, width * 0.2f);
			float len = (float) Math.sqrt(dx * dx + dy * dy);
			int steps = Math.max(1, (int) Math.ceil(len / spacing));
			// Чем чаще пятна, тем прозрачнее каждое: яркость хвоста не зависит от частоты кадров
			float dense = Math.min(1f, len / steps / (width * 0.35f));

			for (int j = 0; j < steps; j++) {
				float m = j / (float) steps;
				float age = age0 + (age1 - age0) * m;

				if (age >= 1f) {
					continue;
				}

				float fade = 1 - Math.max(0f, age);
				float x = f.tx[i] + dx * m;
				float y = f.ty[i] + dy * m;
				float a = fade * fade * dense * bright;
				sprite(g, GLOW, x, y, (3 + 9 * fade) * size, 0, f.color, 0.4f * a);

				if (!crowd) {
					sprite(g, GLOW, x, y, (1.5f + 3.5f * fade) * size, 0, hot, 0.55f * a);
				}
			}
		}
	}

	/** Классический шарик: ванильная иконка по ценности, цвет как у шарика в мире. */
	private static void drawOrb(GuiGraphicsExtractor g, Flight f, float x, float y, float t, float fade) {
		int alpha = Math.round(235 * Math.max(0f, Math.min(1f, fade)));

		if (alpha <= 1) {
			return;
		}

		int color = (alpha << 24) | f.color;
		// Под конец шарик «ныряет» в цель и уменьшается
		float shrink = t > 0.8f ? 1f - (t - 0.8f) / 0.2f * 0.45f : 1f;
		float s = f.scale * shrink;

		Gfx.centered(g, Compat.ORB_TEXTURE, x, y, s, 0, (f.icon % 4) * 16, (f.icon / 4) * 16, 16, 16, 64, 64, color);
	}

	/** Номер иконки, как у ванильного шарика. */
	private static int icon(int value) {
		if (value >= 2477) return 10;
		if (value >= 1237) return 9;
		if (value >= 617) return 8;
		if (value >= 307) return 7;
		if (value >= 149) return 6;
		if (value >= 73) return 5;
		if (value >= 37) return 4;
		if (value >= 17) return 3;
		if (value >= 7) return 2;
		if (value >= 3) return 1;
		return 0;
	}

	private static void sprite(GuiGraphicsExtractor g, Identifier tex, float x, float y, float size, float rot, int rgb, float alpha) {
		if (alpha <= 0.004f || size <= 0.2f) {
			return;
		}

		float a = Math.min(1f, alpha);
		int color = (Math.round(a * 255) << 24) | (rgb & 0xFFFFFF);

		Gfx.centered(g, tex, x, y, size / 16f, rot, 0, 0, 16, 16, 16, 16, color);
	}

	/** Время в тиках для переливания цвета (обрезано, чтобы хватало точности float). */
	private static float nowTicks(long nanos) {
		return (nanos / 1_000_000L % 10_000_000L) / 50f;
	}

	static float barLeft(int guiWidth) {
		return (guiWidth - BAR_WIDTH) / 2f;
	}

	/** Середина полоски опыта по высоте. */
	static float barY(int guiHeight) {
		return guiHeight - 29 + 2.5f;
	}

	private static float clamp(float v, float min, float max) {
		return v < min ? min : (v > max ? max : v);
	}
}
