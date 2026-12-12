package dev.playermanager.gui;

import dev.playermanager.data.HistoryManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

public final class PlayerListScreen extends Screen {
    private static final int COLOR_OVERLAY = 0xAA0B0C0E;
    private static final int COLOR_BORDER = 0xFF2A2E35;
    private static final int COLOR_PANEL = 0xFF15171B;
    private static final int COLOR_ROW_HOVER = 0xFF22262C;
    private static final int COLOR_TEXT = 0xFFE6E8EB;
    private static final int COLOR_MUTED = 0xFF8A919B;
    private static final int COLOR_GOOD = 0xFF55D98A;
    private static final int COLOR_WARN = 0xFFE0B341;
    private static final int COLOR_BAD = 0xFFE05A5A;

    private static final int ROW_HEIGHT = 24;
    private static final int PANEL_MARGIN_Y = 30;
    private static final int HEADER_HEIGHT = 40;

    private final List<OnlinePlayer> players = new ArrayList<>();

    public PlayerListScreen() {
        super(Component.literal("Player Manager"));
    }

    @Override
    protected void init() {
        players.clear();
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            for (PlayerInfo info : connection.getOnlinePlayers()) {
                String name = info.getProfile().getName();
                String uuid = info.getProfile().getId().toString();
                players.add(new OnlinePlayer(name, uuid, info.getLatency()));
                HistoryManager.record(uuid, name);
            }
        }
        players.sort(Comparator.comparing((OnlinePlayer p) -> p.name().toLowerCase()));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, COLOR_OVERLAY);

        int panelWidth = Math.min(340, this.width - 40);
        int panelLeft = (this.width - panelWidth) / 2;
        int panelRight = panelLeft + panelWidth;
        int panelTop = PANEL_MARGIN_Y;
        int panelBottom = this.height - PANEL_MARGIN_Y;

        graphics.fill(panelLeft - 1, panelTop - 1, panelRight + 1, panelBottom + 1, COLOR_BORDER);
        graphics.fill(panelLeft, panelTop, panelRight, panelBottom, COLOR_PANEL);

        int textLeft = panelLeft + 14;
        graphics.drawString(this.font, "Online Players", textLeft, panelTop + 12, COLOR_TEXT, false);

        String countText = players.size() + " online";
        graphics.drawString(this.font, countText,
                panelRight - 14 - this.font.width(countText), panelTop + 12, COLOR_MUTED, false);

        int rowTop = panelTop + HEADER_HEIGHT;
        int rowLimit = panelBottom - 24;

        if (players.isEmpty()) {
            graphics.drawString(this.font, "No players to show. Join a server first.",
                    textLeft, rowTop + 8, COLOR_MUTED, false);
        }

        int y = rowTop;
        for (OnlinePlayer player : players) {
            if (y + ROW_HEIGHT > rowLimit) {
                break;
            }

            boolean hovered = mouseX >= panelLeft && mouseX < panelRight
                    && mouseY >= y && mouseY < y + ROW_HEIGHT;
            if (hovered) {
                graphics.fill(panelLeft + 6, y, panelRight - 6, y + ROW_HEIGHT, COLOR_ROW_HOVER);
            }

            graphics.drawString(this.font, player.name(), textLeft, y + 8, COLOR_TEXT, false);

            String pingText = player.pingMs() < 0 ? "Unavailable" : player.pingMs() + " ms";
            graphics.drawString(this.font, pingText,
                    panelRight - 14 - this.font.width(pingText), y + 8, pingColor(player.pingMs()), false);

            y += ROW_HEIGHT;
        }

        graphics.drawString(this.font, "Esc to close", textLeft, panelBottom - 14, COLOR_MUTED, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static int pingColor(int ping) {
        if (ping < 0) {
            return COLOR_MUTED;
        }
        if (ping < 100) {
            return COLOR_GOOD;
        }
        if (ping < 200) {
            return COLOR_WARN;
        }
        return COLOR_BAD;
    }

    private record OnlinePlayer(String name, String uuid, int pingMs) {}
}
