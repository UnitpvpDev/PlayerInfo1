package dev.playermanager.data;

import dev.playermanager.util.JsonStore;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Favorite players, stored by UUID string so they survive username changes. */
public final class FavoritesManager {
    private static final Path FILE = JsonStore.configFile("favorites.json");
    private static final Set<String> UUIDS = new LinkedHashSet<>();

    private FavoritesManager() {}

    public static void load() {
        Data data = JsonStore.load(FILE, Data.class, Data::new);
        UUIDS.clear();
        if (data.uuids != null) {
            UUIDS.addAll(data.uuids);
        }
    }

    public static boolean isFavorite(String uuid) {
        return UUIDS.contains(uuid);
    }

    public static void add(String uuid) {
        if (UUIDS.add(uuid)) {
            save();
        }
    }

    public static void remove(String uuid) {
        if (UUIDS.remove(uuid)) {
            save();
        }
    }

    public static void toggle(String uuid) {
        if (isFavorite(uuid)) {
            remove(uuid);
        } else {
            add(uuid);
        }
    }

    public static List<String> all() {
        return List.copyOf(UUIDS);
    }

    private static void save() {
        Data data = new Data();
        data.uuids = new ArrayList<>(UUIDS);
        JsonStore.save(FILE, data);
    }

    public static final class Data {
        public List<String> uuids = new ArrayList<>();
    }
}
