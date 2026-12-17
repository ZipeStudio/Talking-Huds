package me.zipestudio.talkinghuds.client.render;

import net.minecraft.util.Mth;

public final class Anim {

	private static long clockOverride = -1;

	private Anim() {
	}

	public static long millis() {
		return clockOverride >= 0 ? clockOverride : System.currentTimeMillis();
	}

	public static void useClock(long millis) {
		clockOverride = millis;
	}

	public static void realClock() {
		clockOverride = -1;
	}

	public static float clamp01(float value) {
		return Math.clamp(value, 0f, 1f);
	}

	public static float approach(float current, float target, float dtSeconds, float tau) {
		if (tau <= 0f) {
			return target;
		}
		float k = 1f - (float) Math.exp(-dtSeconds / tau);
		return current + (target - current) * k;
	}
}
