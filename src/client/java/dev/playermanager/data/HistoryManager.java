package dev.playermanager.data;

import dev.playermanager.util.JsonStore;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Players previously seen online. Call record() on join or when a player is first
 * detected, not every tick, because each call writes the file.
 */
public final class HistoryManager {
    private static final Path FILE = JsonStore.configFile("history.json");
    private static final List<Entry> ENTRIES = new ArrayList<>();

    private HistoryManager() {}

    public static void load() {
        Data data = JsonStore.load(FILE, Data.class, Data::new);
        ENTRIES.clear();
        if (data.entries != null) {
            ENTRIES.addAll(data.entries);
        }
    }

    public static void record(String uuid, String name) {
        long now = System.currentTimeMillis();
        for (Entry entry : ENTRIES) {
            if (entry.uuid.equals(uuid)) {
                entry.name = name;
                entry.lastSeen = now;
                save();
                return;
            }
        }
        ENTRIES.add(new Entry(uuid, name, now));
        save();
    }

    /** Most recently seen first. Returns a copy. */
    public static List<Entry> sorted() {
        List<Entry> copy = new ArrayList<>(ENTRIES);
        copy.sort(Comparator.comparingLong((Entry e) -> e.lastSeen).reversed());
        return copy;
    }

    public static void clear() {
        ENTRIES.clear();
        save();
    }

    private static void save() {
        Data data = new Data();
        data.entries = new ArrayList<>(ENTRIES);
        JsonStore.save(FILE, data);
    }

    public static final class Data {
        public List<Entry> entries = new ArrayList<>();
    }

    public static final class Entry {
        public String uuid;
        public String name;
        public long lastSeen;

        public Entry() {}

        public Entry(String uuid, String name, long lastSeen) {
            this.uuid = uuid;
            this.name = name;
            this.lastSeen = lastSeen;
        }
    }
}
