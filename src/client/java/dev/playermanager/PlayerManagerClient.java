package dev.playermanager;

import com.mojang.blaze3d.platform.InputConstants;
import dev.playermanager.config.PlayerManagerConfig;
import dev.playermanager.data.FavoritesManager;
import dev.playermanager.data.HistoryManager;
import dev.playermanager.data.NotesManager;
import dev.playermanager.gui.PlayerListScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PlayerManagerClient implements ClientModInitializer {
    public static final String MOD_ID = "playermanager";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        PlayerManagerConfig.load();
        FavoritesManager.load();
        NotesManager.load();
        HistoryManager.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.playermanager.open",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_N,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.setScreen(new PlayerListScreen());
                }
            }
        });

        LOGGER.info("Player Manager loaded. Press N in-game to open it.");
    }
                        }
