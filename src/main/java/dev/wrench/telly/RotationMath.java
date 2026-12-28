package dev.wrench.telly;

/** Pure rotation helpers. Minecraft convention: yaw 0 = +Z, yaw 90 = -X, pitch +90 = straight down. Degrees. */
public final class RotationMath {
    private RotationMath() {}

    public static float wrapDegrees(float a) {
        float r = a % 360.0f;
        if (r >= 180.0f) r -= 360.0f;
        if (r < -180.0f) r += 360.0f;
        return r;
    }

    /** Moves current toward target along the shortest arc by at most maxStep degrees. */
    public static float approach(float current, float target, float maxStep) {
        float delta = wrapDegrees(target - current);
        if (Math.abs(delta) <= maxStep) return current + delta;
        return current + Math.copySign(maxStep, delta);
    }

    public static float yawTo(double dx, double dz) {
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }

    public static float pitchTo(double dx, double dy, double dz) {
        return (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
    }

    public static boolean isFinite(double... v) {
        for (double d : v) if (Double.isNaN(d) || Double.isInfinite(d)) return false;
        return true;
    }
}
