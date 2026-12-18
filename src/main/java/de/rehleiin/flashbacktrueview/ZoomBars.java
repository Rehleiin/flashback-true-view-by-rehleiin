package de.rehleiin.flashbacktrueview;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Reads the current letterbox amount of Cinematic Zoom, if it is installed. */
public final class ZoomBars {
    private static boolean tried;
    private static Object controller;
    private static Method percent;

    private ZoomBars() {}

    public static float current() {
        if (!tried) {
            tried = true;
            try {
                Class<?> manager = Class.forName("mix.cinematiczoom.ZoomManager");
                Field f = manager.getDeclaredField("ZOOM");
                f.setAccessible(true);
                controller = f.get(null);
                percent = controller.getClass().getDeclaredMethod("currentBarsPercent");
                percent.setAccessible(true);
            } catch (Throwable t) {
                controller = null;
            }
        }
        if (controller == null) return 0f;
        try {
            return (Float) percent.invoke(controller);
        } catch (Throwable t) {
            return 0f;
        }
    }
}
