package dev.wonkevich.stardust.world;

import net.minecraft.client.renderer.entity.state.ExperienceOrbRenderState;

/** Данные кометы на один кадр. Точки - относительно позиции шарика, первая - голова. */
public class CometRenderState extends ExperienceOrbRenderState {
	/** x, y, z подряд; заполняется только в виде «кометы». */
	public float[] points;
	public int count;
	public int color;
	public float scale;
	public float time;
	/** 0..1: комета только появилась и разгорается. */
	public float fadeIn;
	/** Приглушение в толпе, 1 - обычная яркость. */
	public float dim = 1f;
}
