package dev.wonkevich.stardust.world;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ExperienceOrbRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;

import dev.wonkevich.stardust.ColorMode;
import dev.wonkevich.stardust.Palette;
import dev.wonkevich.stardust.StardustConfig;
import dev.wonkevich.stardust.compat.Compat;

/** Шарик опыта в мире: комета или классический шарик своего цвета. Выключенный мод - ванильный шарик. */
public class CometRenderer extends EntityRenderer<ExperienceOrb> {
	/** Полный свет: небо 15 и блоки 15. */
	private static final int FULL_BRIGHT = 0xF000F0;
	private final ExperienceOrbRenderer vanilla;
	/** Рисуется только в потоке отрисовки, поэтому одно на всех. */
	private final CometRenderState state = new CometRenderState();

	public CometRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.vanilla = new ExperienceOrbRenderer(ctx);
		this.shadowRadius = 0f;
	}

	@Override
	public ResourceLocation getTextureLocation(ExperienceOrb orb) {
		return Compat.ORB_TEXTURE;
	}

	@Override
	public boolean shouldRender(ExperienceOrb orb, Frustum frustum, double x, double y, double z) {
		if (!StardustConfig.enabled || StardustConfig.classic) {
			return super.shouldRender(orb, frustum, x, y, z);
		}

		// Хвост кометы тянется далеко от шарика: не отсекаем, пока он виден
		return orb.shouldRender(x, y, z) && frustum.isVisible(orb.getBoundingBoxForCulling().inflate(2.5));
	}

	@Override
	public void render(ExperienceOrb orb, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
		if (!StardustConfig.enabled) {
			vanilla.render(orb, yaw, partial, pose, buffers, light);
			return;
		}

		Camera camera = this.entityRenderDispatcher.camera;
		// Камера нужна и классике: по ней считается, откуда на экране вылетает подобранный шарик
		Comets.captureCamera(camera.getPosition(), camera.rotation(), RenderSystem.getProjectionMatrix());
		int color = Palette.color(orb.getValue(), orb.tickCount + partial);

		if (StardustConfig.classic) {
			if (StardustConfig.colorMode == ColorMode.VANILLA && StardustConfig.colorSpeed == 100) {
				vanilla.render(orb, yaw, partial, pose, buffers, FULL_BRIGHT);
			} else {
				classicOrb(orb, color, pose, buffers);
			}

			return;
		}

		double ox = orb.xo + (orb.getX() - orb.xo) * partial;
		double oy = orb.yo + (orb.getY() - orb.yo) * partial;
		double oz = orb.zo + (orb.getZ() - orb.zo) * partial;
		CometRenderState s = state;
		s.color = color;
		s.scale = Palette.scale(orb.getValue());
		s.time = Comets.ticks() + partial;
		s.fadeIn = Math.min(1f, (orb.tickCount + partial) / 6f);
		s.distanceToCameraSq = this.entityRenderDispatcher.distanceToSqr(orb);
		Comets.Trail tr = Comets.trail(orb.getId());
		int max = 1;

		if (tr != null) {
			// [0] - конец текущего тика, голова до него ещё не долетела: хвост начинается с [1]
			int ticks = Comets.trailTicks();

			// Далеко или шариков очень много (ферма) - хвосты короче
			if (s.distanceToCameraSq > 40 * 40) {
				ticks = Math.min(ticks, 2);
			} else if (Comets.count() > 80) {
				ticks = Math.min(ticks, 5);
			}

			max = Math.min(tr.count, ticks + 1);
		}

		float[] p = s.points;
		Vec3 head = Comets.head(orb, partial);
		p[0] = (float) (head.x - ox);
		p[1] = (float) (head.y - oy);
		p[2] = (float) (head.z - oz);
		int n = 1;

		for (int i = 1; i < max; i++) {
			p[n * 3] = (float) (tr.xs[i] - ox);
			p[n * 3 + 1] = (float) (tr.ys[i] - oy);
			p[n * 3 + 2] = (float) (tr.zs[i] - oz);
			n++;
		}

		s.count = n;
		s.dim = tr != null ? tr.dim() : 1f;
		Vec3 cam = camera.getPosition();
		CometGeometry.draw(pose.last(), buffers.getBuffer(Compat.cometRenderType()), s,
				(float) (cam.x - ox), (float) (cam.y - oy), (float) (cam.z - oz), camera.rotation());
	}

	/** Классический шарик, как ванильный, только своего цвета. */
	private void classicOrb(ExperienceOrb orb, int color, PoseStack pose, MultiBufferSource buffers) {
		pose.pushPose();
		int icon = orb.getIcon();
		float u0 = (icon % 4 * 16) / 64f;
		float u1 = (icon % 4 * 16 + 16) / 64f;
		float v0 = (icon / 4 * 16) / 64f;
		float v1 = (icon / 4 * 16 + 16) / 64f;
		int r = (color >> 16) & 255;
		int g = (color >> 8) & 255;
		int b = color & 255;
		pose.translate(0f, 0.1f, 0f);
		pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
		pose.scale(0.3f, 0.3f, 0.3f);
		VertexConsumer vc = buffers.getBuffer(Compat.orbRenderType());
		PoseStack.Pose p = pose.last();
		Compat.orbVertex(vc, p, -0.5f, -0.25f, r, g, b, u0, v1, FULL_BRIGHT);
		Compat.orbVertex(vc, p, 0.5f, -0.25f, r, g, b, u1, v1, FULL_BRIGHT);
		Compat.orbVertex(vc, p, 0.5f, 0.75f, r, g, b, u1, v0, FULL_BRIGHT);
		Compat.orbVertex(vc, p, -0.5f, 0.75f, r, g, b, u0, v0, FULL_BRIGHT);
		pose.popPose();
	}
}
