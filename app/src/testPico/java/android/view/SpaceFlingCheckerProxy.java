package android.view;

/** In the headset's own framework (pico-ext-framework.jar); PICO's Compose reports scrolling to it. */
public final class SpaceFlingCheckerProxy {
    private SpaceFlingCheckerProxy() {}

    public static void setFlingFlag(int flag) {}

    public static void onFling() {}

    public static void requestFlingStatusReport(View view) {}
}
