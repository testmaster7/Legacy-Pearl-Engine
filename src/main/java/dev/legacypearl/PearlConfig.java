package dev.legacypearl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

final class PearlConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("legacy-pearl-engine-1.21.json");
    boolean enabled = true, circle = true, includeUnknown = true;
    int radius = 32, arrowSize = 6, maxPearls = 3;
    double seconds = 2.5;
    int active = 0xB98AFF, landed = 0xFFD54A, ring = 0xA0A0A0;
    static PearlConfig load() {
        try {
            if (Files.exists(FILE)) {
                PearlConfig c = GSON.fromJson(Files.readString(FILE), PearlConfig.class);
                if (c != null) { c.normalize(); return c; }
            }
        } catch (Exception e) { System.err.println("Legacy Pearl Engine: could not load settings: " + e); }
        return new PearlConfig();
    }
    void normalize() {
        radius = Math.clamp(radius, 12, 64); arrowSize = Math.clamp(arrowSize, 3, 12);
        maxPearls = Math.clamp(maxPearls, 1, 3);
        seconds = Double.isFinite(seconds) ? Math.clamp(seconds, 0.5, 5.0) : 2.5;
        active &= 0xffffff; landed &= 0xffffff; ring &= 0xffffff;
    }
    void save() {
        normalize();
        try { Files.createDirectories(FILE.getParent()); Files.writeString(FILE, GSON.toJson(this)); }
        catch (Exception e) { System.err.println("Legacy Pearl Engine: could not save settings: " + e); }
    }
}
