package dev.wonkevich.stardust.world;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ExperienceOrbRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import dev.wonkevich.stardust.ColorMode;
import dev.wonkevich.stardust.Palette;
import dev.wonkevich.stardust.StardustConfig;
import dev.wonkevich.stardust.compat.Compat;

/** Шарик опыта в мире: комета или классический шарик своего цвета. Выключенный мод - ванильный шарик. */
public class CometRenderer extends EntityRenderer<ExperienceOrb, CometRenderState> {
	/** Полный свет: небо 15 и блоки 15. */
	private static final int FULL_BRIGHT = 0xF000F0;
	private final ExperienceOrbRenderer vanilla;

	public CometRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.vanilla = new ExperienceOrbRenderer(ctx);
		this.shadowRadius = 0f;
	}

	@Override
	public CometRenderState createRenderState() {
		return new CometRenderState();
	}

	@Override
	public void extractRenderState(ExperienceOrb orb, CometRenderState state, float partial) {
		vanilla.extractRenderState(orb, state, partial);

		if (!StardustConfig.enabled) {
			return;
		}

		state.color = Palette.color(orb.getValue(), state.ageInTicks);

		if (StardustConfig.classic) {
			// Ванильный шарик берёт свет с места, где лежит, и ночью тусклый. Наш светится всегда
			state.lightCoords = FULL_BRIGHT;
			return;
		}

		state.scale = Palette.scale(orb.getValue());
		state.time = Comets.ticks() + partial;
		state.fadeIn = Math.min(1f, (orb.tickCount + partial) / 6f);
		Comets.Trail tr = Comets.trail(orb.getId());
		int max = 1;

		if (tr != null) {
			// [0] - конец текущего тика, голова до него ещё не долетела: хвост начинается с [1]
			int ticks = Comets.trailTicks();

			// Далеко или шариков очень много (ферма) - хвосты короче
			if (state.distanceToCameraSq > 40 * 40) {
				ticks = Math.min(ticks, 2);
			} else if (Comets.count() > 80) {
				ticks = Math.min(ticks, 5);
			}

			max = Math.min(tr.count, ticks + 1);
		}

		float[] p = new float[Math.max(1, max) * 3];
		Vec3 head = Comets.head(orb, partial);
		p[0] = (float) (head.x - state.x);
		p[1] = (float) (head.y - state.y);
		p[2] = (float) (head.z - state.z);
		int n = 1;

		for (int i = 1; i < max; i++) {
			p[n * 3] = (float) (tr.xs[i] - state.x);
			p[n * 3 + 1] = (float) (tr.ys[i] - state.y);
			p[n * 3 + 2] = (float) (tr.zs[i] - state.z);
			n++;
		}

		state.points = p;
		state.count = n;
		state.dim = tr != null ? tr.dim() : 1f;
	}

	@Override
	public void submit(CometRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!StardustConfig.enabled) {
			vanilla.submit(state, pose, collector, camera);
			return;
		}

		// Камера нужна и классике: по ней считается, откуда на экране вылетает подобранный шарик
		Comets.captureCamera(camera.pos, camera.orientation, camera.projectionMatrix);

		if (StardustConfig.classic) {
			if (StardustConfig.colorMode == ColorMode.VANILLA && StardustConfig.colorSpeed == 100) {
				vanilla.submit(state, pose, collector, camera);
			} else {
				classicOrb(state, pose, collector, camera);
			}

			return;
		}

		if (state.points == null) {
			return;
		}

		float cx = (float) (camera.pos.x - state.x);
		float cy = (float) (camera.pos.y - state.y);
		float cz = (float) (camera.pos.z - state.z);
		Quaternionf rot = new Quaternionf(camera.orientation);
		collector.submitCustomGeometry(pose, Compat.cometRenderType(), (p, vc) -> CometGeometry.draw(p, vc, state, cx, cy, cz, rot));
	}

	/** Классический шарик, как ванильный, только своего цвета. */
	private void classicOrb(CometRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		pose.pushPose();
		int icon = state.icon;
		float u0 = (icon % 4 * 16) / 64f;
		float u1 = (icon % 4 * 16 + 16) / 64f;
		float v0 = (icon / 4 * 16) / 64f;
		float v1 = (icon / 4 * 16 + 16) / 64f;
		int r = (state.color >> 16) & 255;
		int g = (state.color >> 8) & 255;
		int b = state.color & 255;
		int light = state.lightCoords;
		pose.translate(0f, 0.1f, 0f);
		pose.rotate(camera.orientation);
		pose.scale(0.3f, 0.3f, 0.3f);
		collector.submitCustomGeometry(pose, Compat.orbRenderType(), (p, vc) -> {
			orbVertex(vc, p, -0.5f, -0.25f, r, g, b, u0, v1, light);
			orbVertex(vc, p, 0.5f, -0.25f, r, g, b, u1, v1, light);
			orbVertex(vc, p, 0.5f, 0.75f, r, g, b, u1, v0, light);
			orbVertex(vc, p, -0.5f, 0.75f, r, g, b, u0, v0, light);
		});
		pose.popPose();
	}

	private static void orbVertex(VertexConsumer vc, PoseStack.Pose p, float x, float y, int r, int g, int b, float u, float v, int light) {
		vc.addVertex(p, x, y, 0f).setColor(r, g, b, 128).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
				.setNormal(p, 0f, 1f, 0f);
	}

	@Override
	protected AABB getBoundingBoxForCulling(ExperienceOrb orb, float partial) {
		AABB box = super.getBoundingBoxForCulling(orb, partial);
		// Хвост кометы тянется далеко от шарика: не отсекаем, пока он виден
		return StardustConfig.enabled && !StardustConfig.classic ? box.inflate(2.5) : box;
	}
}
