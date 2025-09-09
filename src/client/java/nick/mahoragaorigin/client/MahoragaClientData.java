package nick.mahoragaorigin.client;

/** Small client state used by the renderer + hooks. */
public final class MahoragaClientData {
    private MahoragaClientData() {}

    public static float currentRotation = 0f;
    public static int glowTicks = 0;

    public static void rotateOnce() {
        currentRotation = (currentRotation + 45f) % 360f;
        glowTicks = Math.max(glowTicks, 6); // small pop
    }

    public static void triggerGlow() {
        glowTicks = 10;
    }
}
