package dev.wrench.telly;

/** Rotation that is sent to the server but never applied to the camera. Null = inactive. */
public final class SilentRotation {
    private static volatile Float yaw;
    private static volatile Float pitch;

    private SilentRotation() {}

    public static void set(float y, float p) { yaw = y; pitch = p; }
    public static void clear() { yaw = null; pitch = null; }
    public static boolean active() { return yaw != null && pitch != null; }
    public static float yaw() { return yaw; }
    public static float pitch() { return pitch; }
}
