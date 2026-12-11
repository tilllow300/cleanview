package de.cleanview;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class CleanViewScreen extends Screen {
    private record Toggle(String key, String label) {}

    private static final List<String> TITLES = List.of("Overlays & Kamera", "Partikel & Welt");
    private static final List<List<Toggle>> PAGES = List.of(
            List.of(
                    new Toggle("fire", "Feuer-Overlay aus"),
                    new Toggle("tilt", "Kamera-Kippen bei Schaden aus"),
                    new Toggle("distortion", "Portal-/Übelkeits-Verzerrung aus"),
                    new Toggle("fov", "FOV-Effekte (Sprint/Speed) aus"),
                    new Toggle("bob", "Kamerawackeln beim Laufen aus"),
                    new Toggle("lightning", "Blitz-Aufhellung aus"),
                    new Toggle("darkness", "Dunkelheits-Effekt aus"),
                    new Toggle("glint", "Verzauberungs-Glint aus")
            ),
            List.of(
                    new Toggle("explosion", "Explosions-Partikel aus (Crystals)"),
                    new Toggle("potion", "Trank-Wolken aus"),
                    new Toggle("smoke", "Rauch-Partikel aus"),
                    new Toggle("totem", "Totem-Partikel aus"),
                    new Toggle("blockbreak", "Block-Bruch-Partikel aus"),
                    new Toggle("shadows", "Entity-Schatten aus")
            )
    );

    private static int page = 0;

    public CleanViewScreen() {
        super(Component.literal("CleanView"));
    }

    private static Component label(Toggle t) {
        return Component.literal(t.label() + ": " + (Config.on(t.key()) ? "AN" : "AUS"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 40;
        for (Toggle t : PAGES.get(page)) {
            addRenderableWidget(Button.builder(label(t), b -> {
                Config.flip(t.key());
                b.setMessage(label(t));
                Config.applyOptions(this.minecraft.options, true);
                Config.save();
            }).bounds(cx - 110, y, 220, 20).build());
            y += 24;
        }
        int ny = this.height - 32;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            page = (page + PAGES.size() - 1) % PAGES.size();
            rebuildWidgets();
        }).bounds(cx - 110, ny, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(cx - 50, ny, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            page = (page + 1) % PAGES.size();
            rebuildWidgets();
        }).bounds(cx + 70, ny, 40, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, Component.literal("CleanView – " + TITLES.get(page)
                + " (" + (page + 1) + "/" + PAGES.size() + ")"), this.width / 2, 15, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }
}
