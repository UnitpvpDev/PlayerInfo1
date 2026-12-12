package dev.playermanager.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Reads and writes small JSON files under config/playermanager/. */
public final class JsonStore {
    private static final Logger LOGGER = LoggerFactory.getLogger("playermanager/JsonStore");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private JsonStore() {}

    public static Path configFile(String name) {
        return FabricLoader.getInstance().getConfigDir().resolve("playermanager").resolve(name);
    }

    /** Loads the file, or returns defaults if it is missing or unreadable. Never throws. */
    public static <T> T load(Path path, Class<T> type, Supplier<T> defaults) {
        if (!Files.exists(path)) {
            return defaults.get();
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            T value = GSON.fromJson(reader, type);
            return value != null ? value : defaults.get();
        } catch (IOException | JsonParseException e) {
            LOGGER.error("Could not read {}, using defaults", path, e);
            return defaults.get();
        }
    }

    /** Writes via a temp file so a crash mid-write does not corrupt the existing file. */
    public static void save(Path path, Object value) {
        try {
            Files.createDirectories(path.getParent());
            Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(value, writer);
            }
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.error("Could not save {}", path, e);
        }
    }
}
