package io.github.keisereniessi.noctelia.client;

/** Small flags toggled by keys. */
public final class ClientState {
    private ClientState() {}

    public static boolean zooming;
    public static float zoomLevel = 4.0F;
    /** Animated zoom factor actually applied to the camera. */
    public static float zoomNow = 1.0F;
    public static boolean veinMiner;
    public static boolean vanillaMenu;
}
