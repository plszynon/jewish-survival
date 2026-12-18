package dev.plszynon.jewishsurvival.client;

import com.google.gson.Gson;
import dev.plszynon.jewishsurvival.Journal;
import dev.plszynon.jewishsurvival.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class JournalScreen extends Screen {
    private static final Gson GSON = new Gson();
    private static final int W = 300, H = 210;
    private Journal.Snapshot data;
    private int tab = 0;

    public JournalScreen(String json) {
        super(Component.literal("Observance Journal"));
        this.data = GSON.fromJson(json, Journal.Snapshot.class);
    }

    public void update(String json) {
        this.data = GSON.fromJson(json, Journal.Snapshot.class);
        rebuildWidgets();
    }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }

    @Override
    protected void init() {
        int x = left(), y = top();
        String[] names = {"Today", "Settings", "Progress"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Button b = Button.builder(Component.literal((tab == i ? "> " : "") + names[i]), btn -> { tab = idx; rebuildWidgets(); })
                    .bounds(x + 5 + i * 98, y + 5, 94, 20).build();
            addRenderableWidget(b);
        }
        if (tab == 1) {
            addRenderableWidget(Button.builder(Component.literal("Difficulty: " + data.difficulty), b -> send("difficulty:next"))
                    .bounds(x + 10, y + 32, 135, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Kosher: " + data.kosher), b -> send("kosher:next"))
                    .bounds(x + 155, y + 32, 135, 20).build());
            for (int i = 0; i < data.restrictions.size(); i++) {
                final String key = dev.plszynon.jewishsurvival.Restriction.values()[i].name();
                String label = data.restrictions.get(i) + ": " + (data.restrictionOn.get(i) ? "ON" : "off");
                int col = i % 2, row = i / 2;
                addRenderableWidget(Button.builder(Component.literal(label), b -> send("toggle:" + key))
                        .bounds(x + 10 + col * 145, y + 75 + row * 22, 135, 20).build());
            }
        }
    }

    private void send(String action) {
        if (!data.allowSettings) return;
        ClientPlayNetworking.send(new Net.ActionPayload(action));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = left(), y = top();
        g.fill(x, y, x + W, y + H, 0xE0201810);
        g.fill(x + 2, y + 2, x + W - 2, y + H - 2, 0xE0382A1A);
        super.render(g, mouseX, mouseY, delta);
        int tx = x + 12, ty = y + 34;
        if (tab == 0) {
            line(g, "Date: " + data.hebrewDate, tx, ty, 0xFFFFD27F);
            line(g, "Today: " + data.status, tx, ty + 14, 0xFFFFFFFF);
            line(g, "Next: " + data.upcoming, tx, ty + 28, 0xFFFFFFFF);
            line(g, "Level: " + data.rank + " (" + data.points + " pts"
                    + (data.nextRankAt > 0 ? ", next at " + data.nextRankAt : "") + ")", tx, ty + 48, 0xFF9FE59F);
            line(g, "Recent:", tx, ty + 68, 0xFFFFD27F);
            for (int i = 0; i < data.log.size() && i < 6; i++) line(g, data.log.get(i), tx + 6, ty + 82 + i * 12, 0xFFCCCCCC);
        } else if (tab == 1) {
            line(g, "Choose how closely you observe. Toggling a rule makes it Custom.", tx, y + 58, 0xFFCCCCCC);
            if (!data.allowSettings) line(g, "The server has fixed these settings.", tx, y + H - 18, 0xFFFF8888);
        } else {
            for (int i = 0; i < data.achievements.size(); i++) {
                boolean done = data.achievementDone.get(i);
                int col = i % 2, row = i / 2;
                line(g, (done ? "[x] " : "[ ] ") + data.achievements.get(i), tx + col * 145, ty + row * 16,
                        done ? 0xFF9FE59F : 0xFF888888);
            }
        }
    }

    private void line(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(this.font, s, x, y, color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
