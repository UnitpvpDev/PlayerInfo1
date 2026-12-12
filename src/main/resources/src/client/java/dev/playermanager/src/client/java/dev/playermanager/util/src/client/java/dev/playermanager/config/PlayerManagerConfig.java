package dev.playermanager.config;

import dev.playermanager.util.JsonStore;
import java.nio.file.Path;

public final class PlayerManagerConfig {
    private static final Path FILE = JsonStore.configFile("config.json");
    private static Data data = new Data();

    private PlayerManagerConfig() {}

    public static void load() {
        data = JsonStore.load(FILE, Data.class, Data::new);
        sanitize();
    }

    public static void save() {
        sanitize();
        JsonStore.save(FILE, data);
    }

    public static Data get() {
        return data;
    }

    private static void sanitize() {
        if (data.openKey == null || data.openKey.isBlank()) {
            data.openKey = "key.keyboard.right.shift";
        }
        data.guiScalePercent = Math.max(50, Math.min(150, data.guiScalePercent));
        data.refreshIntervalSeconds = Math.max(1, Math.min(30, data.refreshIntervalSeconds));
    }

    public static final class Data {
        /** Minecraft key translation name, e.g. "key.keyboard.right.shift". */
        public String openKey = "key.keyboard.right.shift";
        public int guiScalePercent = 100;
        public boolean animations = true;
        public int refreshIntervalSeconds = 1;
        public boolean showPing = true;
        public boolean showHealth = true;
        public boolean showDistance = true;
        public boolean showCoordinates = true;
    }
}
