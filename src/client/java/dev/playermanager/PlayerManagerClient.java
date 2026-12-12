package dev.playermanager;

import dev.playermanager.config.PlayerManagerConfig;
import dev.playermanager.data.FavoritesManager;
import dev.playermanager.data.HistoryManager;
import dev.playermanager.data.NotesManager;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PlayerManagerClient implements ClientModInitializer {
    public static final String MOD_ID = "playermanager";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        PlayerManagerConfig.load();
        FavoritesManager.load();
        NotesManager.load();
        HistoryManager.load();
        LOGGER.info("Player Manager data loaded");

        // Next steps: keybind registration, player join/leave events, GUI screens.
    }
}
