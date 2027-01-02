package me.polar.hitbox.gui;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class PauseButton {
    private static final Identifier ICON = Identifier.fromNamespaceAndPath("polarhitbox", "menu_icon");

    private PauseButton() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof PauseScreen || screen instanceof TitleScreen) {
                add(screen);
            }
        });
    }

    private static void add(Screen screen) {
        List<AbstractWidget> widgets = Screens.getWidgets(screen);
        Map<Integer, List<AbstractWidget>> rows = widgets.stream()
                .filter(widget -> widget.getWidth() == 20 && widget.getHeight() == 20)
                .collect(Collectors.groupingBy(AbstractWidget::getY));

        List<AbstractWidget> row = new ArrayList<>(rows.values().stream()
                .max(Comparator.comparingInt(List::size))
                .orElse(List.of()));
        if (row.isEmpty() && !(screen instanceof TitleScreen)) {
            return;
        }
        row.sort(Comparator.comparingInt(AbstractWidget::getX));

        boolean together = true;
        for (int i = 1; i < row.size(); i++) {
            together &= row.get(i).getX() - row.get(i - 1).getX() <= 30;
        }

        int x = screen.width / 2 + 104;
        int y = screen.height / 4 + 48;
        if (!row.isEmpty()) {
            AbstractWidget last = row.get(row.size() - 1);
            int spacing = together && row.size() > 1 ? row.get(1).getX() - row.get(0).getX() : 24;
            if (together) {
                for (AbstractWidget widget : row) {
                    widget.setX(widget.getX() - spacing / 2);
                }
            }
            x = last.getX() + spacing;
            y = last.getY();
        }

        Component name = Component.literal("Polar Hitboxes");
        SpriteIconButton button = SpriteIconButton
                .builder(name, pressed -> Minecraft.getInstance().gui.setScreen(new MainScreen(screen)), true)
                .size(20, 20)
                .tooltip(name)
                .sprite(new WidgetSprites(ICON, ICON, ICON), 13, 16)
                .build();
        button.setPosition(x, y);
        widgets.add(button);
    }
}
