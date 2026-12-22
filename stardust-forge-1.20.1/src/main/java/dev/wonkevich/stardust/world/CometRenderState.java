package dev.wonkevich.stardust.world;

/** Данные кометы на один кадр. Точки - относительно позиции шарика, первая - голова. */
public class CometRenderState {
	/** x, y, z подряд. */
	public final float[] points = new float[Comets.MAX_HISTORY * 3];
	public int count;
	public int color;
	public float scale;
	public float time;
	/** 0..1: комета только появилась и разгорается. */
	public float fadeIn;
	/** Приглушение в толпе, 1 - обычная яркость. */
	public float dim = 1f;
	public double distanceToCameraSq;
}
