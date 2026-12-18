package de.rehleiin.flashbacktrueview;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class TrueViewConfig {
    private static boolean loaded;
    private static boolean zoom = true;
    private static boolean perspective = true;
    private static boolean hideMinimap = true;
    private static boolean handAnimations = true;

    private TrueViewConfig() {}

    public static boolean zoom() { ensure(); return zoom; }
    public static boolean perspective() { ensure(); return perspective; }
    public static boolean hideMinimap() { ensure(); return hideMinimap; }
    public static boolean handAnimations() { ensure(); return handAnimations; }

    public static void setZoom(boolean v) { ensure(); zoom = v; save(); }
    public static void setPerspective(boolean v) { ensure(); perspective = v; save(); }
    public static void setHideMinimap(boolean v) { ensure(); hideMinimap = v; save(); }
    public static void setHandAnimations(boolean v) { ensure(); handAnimations = v; save(); }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("zoom", Boolean.toString(zoom));
        p.setProperty("perspective", Boolean.toString(perspective));
        p.setProperty("hide_minimap_on_export", Boolean.toString(hideMinimap));
        p.setProperty("hand_animations", Boolean.toString(handAnimations));
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Flashback True View");
        } catch (IOException ignored) {}
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("flashback-true-view.properties");
    }

    private static boolean read(Properties p, String key) {
        return !"false".equalsIgnoreCase(p.getProperty(key, "true").trim());
    }

    private static synchronized void ensure() {
        if (loaded) return;
        loaded = true;
        Path f = file();
        if (!Files.exists(f)) { save(); return; }
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(f)) { p.load(r); } catch (IOException ignored) {}
        zoom = read(p, "zoom");
        perspective = read(p, "perspective");
        hideMinimap = read(p, "hide_minimap_on_export");
        handAnimations = read(p, "hand_animations");
        save();
    }
}
