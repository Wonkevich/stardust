package dev.wonkevich.stardust.world;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.wonkevich.stardust.Palette;
import dev.wonkevich.stardust.StardustConfig;
import dev.wonkevich.stardust.compat.Compat;

/**
 * Геометрия кометы: лента-хвост (мягкое свечение и яркая сердцевина) и голова с ореолом и четырьмя лучами.
 * Смешивание добавочное, поэтому порядок слоёв не важен и всё рисуется за один проход.
 * Рисуется только в потоке отрисовки, поэтому рабочие массивы общие и не создаются каждый кадр.
 */
public final class CometGeometry {
	private static final int DISK_SEGMENTS = 12;
	/** Половина круга. */
	private static final int CAP_SEGMENTS = DISK_SEGMENTS / 2;
	/** Синус угла между хвостом и взглядом, ниже которого лента гаснет: сбоку от неё видна одна кромка. */
	private static final float EDGE_ON = 0.35f;
	/** На сколько точек в обе стороны смотрим, когда ищем сгиб хвоста. */
	private static final int BEND_SPAN = 3;
	private static final float[] COS = new float[DISK_SEGMENTS + 1];
	private static final float[] SIN = new float[DISK_SEGMENTS + 1];
	private static final int MAX_POINTS = (Comets.MAX_HISTORY - 1) * 3 + 1;

	private static final float[] pts = new float[MAX_POINTS * 3];
	private static final float[] pulled = new float[MAX_POINTS * 3];
	private static final float[] side = new float[MAX_POINTS * 3];
	private static final float[] alpha = new float[MAX_POINTS];
	/** Как сужается и гаснет хвост к концу: для каждого числа точек считается один раз. */
	private static final float[][] WIDTH_FALLOFF = new float[MAX_POINTS + 1][];
	private static final float[][] ALPHA_FALLOFF = new float[MAX_POINTS + 1][];
	private static final Vector3f right = new Vector3f();
	private static final Vector3f up = new Vector3f();

	/** Камера относительно шарика. */
	private static float camX;
	private static float camY;
	private static float camZ;
	/** Результат {@link #toCamera}. */
	private static float qx;
	private static float qy;
	private static float qz;

	static {
		for (int i = 0; i <= DISK_SEGMENTS; i++) {
			double a = i * Math.PI * 2 / DISK_SEGMENTS;
			COS[i] = (float) Math.cos(a);
			SIN[i] = (float) Math.sin(a);
		}
	}

	private CometGeometry() {
	}

	public static void draw(PoseStack.Pose pose, VertexConsumer vc, CometRenderState s, float cx, float cy, float cz, Quaternionf cam) {
		float bright = StardustConfig.brightness / 100f * s.fadeIn * s.dim;
		camX = cx;
		camY = cy;
		camZ = cz;
		float scale = s.scale;
		int col = s.color;
		int hot = Palette.towardWhite(col, 0.75f);
		double distSq = s.distanceToCameraSq;

		// Вдали плавность кривой не видна: меньше промежуточных точек
		int sub = distSq < 16 * 16 ? 3 : (distSq < 40 * 40 ? 2 : 1);
		int n = smooth(s.points, s.count, sub);

		if (n >= 2) {
			ribbon(pose, vc, n, 0.22f * scale, col, 0.3f * bright);
			ribbon(pose, vc, n, 0.065f * scale, hot, 0.7f * bright);
		}

		cam.transform(right.set(1, 0, 0));
		cam.transform(up.set(0, 1, 0));
		float hx = s.points[0];
		float hy = s.points[1];
		float hz = s.points[2];
		float r = 0.13f * scale;
		float twinkle = 0.85f + 0.15f * (float) Math.sin(s.time * 0.9 + hx * 7);

		disk(pose, vc, hx, hy, hz, r * 3.2f, col, 0.17f * bright * twinkle);
		disk(pose, vc, hx, hy, hz, r * 1.4f, Palette.towardWhite(col, 0.4f), 0.5f * bright);
		disk(pose, vc, hx, hy, hz, r * 0.6f, 0xFFFFFF, 0.75f * bright);

		// Лучи вдали меньше пикселя
		if (distSq > 48 * 48) {
			return;
		}

		float a = s.time * 0.05f;
		// В толпе лучи короче и тусклее, иначе сливаются в одно белое пятно
		float len = r * 4.2f * twinkle * (0.45f + 0.55f * s.dim);

		for (int i = 0; i < 4; i++) {
			double ang = a + i * Math.PI / 2;
			float dx = (float) Math.cos(ang);
			float dy = (float) Math.sin(ang);
			spike(pose, vc, hx, hy, hz, dx, dy, len * (i % 2 == 0 ? 1f : 0.65f), r * 0.22f, hot, 0.5f * bright * s.dim);
		}
	}

	/** Сгладить ломаную кривой Катмулла-Рома в {@link #pts}. Возвращает число точек. */
	private static int smooth(float[] p, int count, int sub) {
		if (count < 3 || sub == 1) {
			System.arraycopy(p, 0, pts, 0, count * 3);
			return count;
		}

		int o = 0;

		for (int i = 0; i < count - 1; i++) {
			int i0 = Math.max(0, i - 1);
			int i2 = i + 1;
			int i3 = Math.min(count - 1, i + 2);

			for (int k = 0; k < sub; k++) {
				float t = k / (float) sub;

				for (int c = 0; c < 3; c++) {
					pts[o++] = catmull(p[i0 * 3 + c], p[i * 3 + c], p[i2 * 3 + c], p[i3 * 3 + c], t);
				}
			}
		}

		System.arraycopy(p, (count - 1) * 3, pts, o, 3);
		return (count - 1) * sub + 1;
	}

	private static float catmull(float p0, float p1, float p2, float p3, float t) {
		float t2 = t * t;
		float t3 = t2 * t;
		return 0.5f * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2 + (-p0 + 3 * p1 - 3 * p2 + p3) * t3);
	}

	/**
	 * Сдвиг точки к камере на d, но не больше трети расстояния до неё. Свечение плоское: пересекая землю или
	 * игрока, оно обрезалось бы резким краем. Сдвинутое к камере, оно оказывается перед ними, а на экране не смещается.
	 */
	private static void toCamera(float x, float y, float z, float d) {
		float vx = camX - x;
		float vy = camY - y;
		float vz = camZ - z;
		float len = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);

		if (len < 1e-4f) {
			qx = x;
			qy = y;
			qz = z;
			return;
		}

		float k = Math.min(d, len / 3f) / len;
		qx = x + vx * k;
		qy = y + vy * k;
		qz = z + vz * k;
	}

	private static float[] falloff(float[][] cache, int n, double power) {
		float[] f = cache[n];

		if (f == null) {
			f = new float[n];

			for (int i = 0; i < n; i++) {
				f[i] = (float) Math.pow(1 - i / (double) (n - 1), power);
			}

			cache[n] = f;
		}

		return f;
	}

	/** Лента, развёрнутая к камере. Ширина и яркость тают к концу хвоста. */
	private static void ribbon(PoseStack.Pose pose, VertexConsumer vc, int n, float width, int rgb, float alphaMul) {
		float[] wf = falloff(WIDTH_FALLOFF, n, 0.7);
		float[] af = falloff(ALPHA_FALLOFF, n, 1.5);

		for (int i = 0; i < n; i++) {
			toCamera(pts[i * 3], pts[i * 3 + 1], pts[i * 3 + 2], width * 1.3f);
			pulled[i * 3] = qx;
			pulled[i * 3 + 1] = qy;
			pulled[i * 3 + 2] = qz;
		}

		float[] p = pulled;
		float lastX = 0;
		float lastY = 0;
		float lastZ = 0;

		for (int i = 0; i < n; i++) {
			int a = Math.max(0, i - 1);
			int b = Math.min(n - 1, i + 1);

			// Голова только что вышла из прошлой точки: по двум слипшимся точкам направления не узнать
			while (b < n - 1 && distSq(p, a, b) < 1e-4f) {
				b++;
			}

			float dx = p[b * 3] - p[a * 3];
			float dy = p[b * 3 + 1] - p[a * 3 + 1];
			float dz = p[b * 3 + 2] - p[a * 3 + 2];
			float vx = camX - p[i * 3];
			float vy = camY - p[i * 3 + 1];
			float vz = camZ - p[i * 3 + 2];
			// Перпендикуляр к хвосту и к взгляду
			float sx = dy * vz - dz * vy;
			float sy = dz * vx - dx * vz;
			float sz = dx * vy - dy * vx;
			float len = (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
			// Сужаем плавно, по соседям: один узкий узел среди широких сам дал бы два острых угла
			float bend = 0;

			for (int k = -BEND_SPAN; k <= BEND_SPAN; k++) {
				bend += bend(p, Math.max(0, Math.min(n - 1, i + k)), n);
			}

			bend /= BEND_SPAN * 2 + 1;
			bend *= bend;
			float w = (width * wf[i] + width * 0.05f) * bend;
			float full = (float) Math.sqrt((dx * dx + dy * dy + dz * dz) * (vx * vx + vy * vy + vz * vz));
			float sin = full < 1e-9f ? 0f : len / full;

			if (len < 1e-6f) {
				sx = lastX;
				sy = lastY;
				sz = lastZ;
			} else {
				// На крутом повороте бок не перекидываем на другую сторону, иначе лента перекрутится
				float k = (sx * lastX + sy * lastY + sz * lastZ < 0 ? -1f : 1f) / len;
				sx *= k;
				sy *= k;
				sz *= k;
				lastX = sx;
				lastY = sy;
				lastZ = sz;
			}

			side[i * 3] = sx * w;
			side[i * 3 + 1] = sy * w;
			side[i * 3 + 2] = sz * w;
			alpha[i] = alphaMul * af[i] * bend * Math.min(1f, sin / EDGE_ON);
		}

		int r = (rgb >> 16) & 255;
		int g = (rgb >> 8) & 255;
		int b = rgb & 255;
		cap(pose, vc, n, r, g, b, alpha255(alpha[0]));

		for (int i = 0; i < n - 1; i++) {
			int a0 = alpha255(alpha[i]);
			int a1 = alpha255(alpha[i + 1]);

			if (a0 == 0 && a1 == 0) {
				continue;
			}

			int i3 = i * 3;
			int j3 = i3 + 3;
			// Две полосы: от прозрачного края к яркой середине и обратно - мягкие края без текстуры
			quad(vc, pose, r, g, b,
					p[i3] - side[i3], p[i3 + 1] - side[i3 + 1], p[i3 + 2] - side[i3 + 2], 0,
					p[i3], p[i3 + 1], p[i3 + 2], a0,
					p[j3], p[j3 + 1], p[j3 + 2], a1,
					p[j3] - side[j3], p[j3 + 1] - side[j3 + 1], p[j3 + 2] - side[j3 + 2], 0);
			quad(vc, pose, r, g, b,
					p[i3], p[i3 + 1], p[i3 + 2], a0,
					p[i3] + side[i3], p[i3 + 1] + side[i3 + 1], p[i3 + 2] + side[i3 + 2], 0,
					p[j3] + side[j3], p[j3 + 1] + side[j3 + 1], p[j3 + 2] + side[j3 + 2], 0,
					p[j3], p[j3 + 1], p[j3 + 2], a1);
		}
	}

	/** 1 на ровном хвосте; меньше там, где он резко сложился пополам: широкая лента торчала бы на сгибе углами. */
	private static float bend(float[] p, int i, int n) {
		int a = Math.max(0, i - BEND_SPAN) * 3;
		int b = Math.min(n - 1, i + BEND_SPAN) * 3;
		int c = i * 3;
		float ax = p[c] - p[a];
		float ay = p[c + 1] - p[a + 1];
		float az = p[c + 2] - p[a + 2];
		float bx = p[b] - p[c];
		float by = p[b + 1] - p[c + 1];
		float bz = p[b + 2] - p[c + 2];
		float len = (float) Math.sqrt((ax * ax + ay * ay + az * az) * (bx * bx + by * by + bz * bz));

		if (len < 1e-6f) {
			return 1f;
		}

		float cos = (ax * bx + ay * by + az * bz) / len;
		return Math.min(1f, Math.max(0f, 1f + 1.4f * cos));
	}

	/** Полукруг спереди ленты: без него она начиналась бы у головы ровным срезом. */
	private static void cap(PoseStack.Pose pose, VertexConsumer vc, int n, int r, int g, int b, int a) {
		if (a == 0) {
			return;
		}

		float x = pulled[0];
		float y = pulled[1];
		float z = pulled[2];
		float vx = camX - x;
		float vy = camY - y;
		float vz = camZ - z;
		float len = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);

		if (len < 1e-4f) {
			return;
		}

		float sx = side[0];
		float sy = side[1];
		float sz = side[2];
		// Вперёд по ходу кометы, поперёк бока и взгляда; длина та же, что у бока
		float fx = (sy * vz - sz * vy) / len;
		float fy = (sz * vx - sx * vz) / len;
		float fz = (sx * vy - sy * vx) / len;
		int far = 1;

		while (far < n - 1 && distSq(pulled, 0, far) < 1e-4f) {
			far++;
		}

		if (fx * (x - pulled[far * 3]) + fy * (y - pulled[far * 3 + 1]) + fz * (z - pulled[far * 3 + 2]) < 0) {
			fx = -fx;
			fy = -fy;
			fz = -fz;
		}

		float px = x + sx;
		float py = y + sy;
		float pz = z + sz;

		for (int i = 1; i <= CAP_SEGMENTS; i++) {
			float c = COS[i];
			float s = SIN[i];
			float nx = x + sx * c + fx * s;
			float ny = y + sy * c + fy * s;
			float nz = z + sz * c + fz * s;
			quad(vc, pose, r, g, b, x, y, z, a, px, py, pz, 0, nx, ny, nz, 0, x, y, z, a);
			px = nx;
			py = ny;
			pz = nz;
		}
	}

	private static float distSq(float[] p, int a, int b) {
		float dx = p[b * 3] - p[a * 3];
		float dy = p[b * 3 + 1] - p[a * 3 + 1];
		float dz = p[b * 3 + 2] - p[a * 3 + 2];
		return dx * dx + dy * dy + dz * dz;
	}

	/** Круг, яркий в центре и прозрачный по краю. */
	private static void disk(PoseStack.Pose pose, VertexConsumer vc, float x, float y, float z, float radius, int rgb, float alphaMul) {
		int a = alpha255(alphaMul);

		if (a == 0) {
			return;
		}

		int r = (rgb >> 16) & 255;
		int g = (rgb >> 8) & 255;
		int b = rgb & 255;
		toCamera(x, y, z, radius);
		x = qx;
		y = qy;
		z = qz;
		float rx = right.x * radius;
		float ry = right.y * radius;
		float rz = right.z * radius;
		float ux = up.x * radius;
		float uy = up.y * radius;
		float uz = up.z * radius;

		for (int i = 0; i < DISK_SEGMENTS; i++) {
			float c0 = COS[i];
			float s0 = SIN[i];
			float c1 = COS[i + 1];
			float s1 = SIN[i + 1];
			quad(vc, pose, r, g, b,
					x, y, z, a,
					x + rx * c0 + ux * s0, y + ry * c0 + uy * s0, z + rz * c0 + uz * s0, 0,
					x + rx * c1 + ux * s1, y + ry * c1 + uy * s1, z + rz * c1 + uz * s1, 0,
					x, y, z, a);
		}
	}

	/** Луч-искра: ромб, яркий у центра, острый на конце. (dx, dy) - направление в плоскости экрана. */
	private static void spike(PoseStack.Pose pose, VertexConsumer vc, float x, float y, float z, float dx, float dy,
			float length, float width, int rgb, float alphaMul) {
		int a = alpha255(alphaMul);

		if (a == 0) {
			return;
		}

		int r = (rgb >> 16) & 255;
		int g = (rgb >> 8) & 255;
		int b = rgb & 255;
		float dirX = right.x * dx + up.x * dy;
		float dirY = right.y * dx + up.y * dy;
		float dirZ = right.z * dx + up.z * dy;
		float sideX = (up.x * dx - right.x * dy) * width;
		float sideY = (up.y * dx - right.y * dy) * width;
		float sideZ = (up.z * dx - right.z * dy) * width;
		toCamera(x, y, z, length * 0.8f);
		x = qx;
		y = qy;
		z = qz;
		quad(vc, pose, r, g, b,
				x + sideX, y + sideY, z + sideZ, a,
				x + dirX * length, y + dirY * length, z + dirZ * length, 0,
				x - sideX, y - sideY, z - sideZ, a,
				x - dirX * length * 0.15f, y - dirY * length * 0.15f, z - dirZ * length * 0.15f, a);
	}

	/** Четырёхугольник. Отсечение изнанки у комет выключено, поэтому он виден с любой стороны. */
	private static void quad(VertexConsumer vc, PoseStack.Pose pose, int r, int g, int b,
			float x0, float y0, float z0, int a0, float x1, float y1, float z1, int a1,
			float x2, float y2, float z2, int a2, float x3, float y3, float z3, int a3) {
		Compat.vertex(vc, pose, x0, y0, z0, r, g, b, a0);
		Compat.vertex(vc, pose, x1, y1, z1, r, g, b, a1);
		Compat.vertex(vc, pose, x2, y2, z2, r, g, b, a2);
		Compat.vertex(vc, pose, x3, y3, z3, r, g, b, a3);
	}

	private static int alpha255(float a) {
		return Math.max(0, Math.min(255, Math.round(a * 255)));
	}
}
