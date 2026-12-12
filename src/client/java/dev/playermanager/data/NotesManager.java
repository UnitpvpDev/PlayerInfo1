package dev.playermanager.data;

import dev.playermanager.util.JsonStore;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Private notes keyed by player UUID. Stored only on this machine. */
public final class NotesManager {
    private static final Path FILE = JsonStore.configFile("notes.json");
    private static final Map<String, String> NOTES = new LinkedHashMap<>();

    private NotesManager() {}

    public static void load() {
        Data data = JsonStore.load(FILE, Data.class, Data::new);
        NOTES.clear();
        if (data.notes != null) {
            NOTES.putAll(data.notes);
        }
    }

    public static String get(String uuid) {
        return NOTES.getOrDefault(uuid, "");
    }

    public static boolean hasNote(String uuid) {
        return NOTES.containsKey(uuid);
    }

    /** Sets the note. A blank note deletes it. */
    public static void set(String uuid, String text) {
        if (text == null || text.isBlank()) {
            delete(uuid);
            return;
        }
        NOTES.put(uuid, text.strip());
        save();
    }

    public static void delete(String uuid) {
        if (NOTES.remove(uuid) != null) {
            save();
        }
    }

    private static void save() {
        Data data = new Data();
        data.notes = new LinkedHashMap<>(NOTES);
        JsonStore.save(FILE, data);
    }

    public static final class Data {
        public Map<String, String> notes = new LinkedHashMap<>();
    }
}
