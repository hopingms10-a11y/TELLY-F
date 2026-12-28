package dev.wrench.telly;

/** Runtime settings. Tuning values are UNCALIBRATED defaults, adjust via /telly. */
public final class TellyConfig {
    public static boolean enabled = false;
    /** Max silent-rotation change per tick, degrees. Uncalibrated. */
    public static float rotationSpeed = 60.0f;
    /** Place only when the silent rotation is within this many degrees of the aim. Uncalibrated. */
    public static float tolerance = 4.0f;
    /** Ticks to stay airborne before the rotation/placement phase starts. Uncalibrated. */
    public static int airDelayTicks = 2;

    private TellyConfig() {}
}
