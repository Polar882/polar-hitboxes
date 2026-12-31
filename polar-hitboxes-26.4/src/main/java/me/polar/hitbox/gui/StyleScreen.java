package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class StyleScreen extends BaseScreen {
    private final boolean direction;
    private final ValueSlider[] rgb = new ValueSlider[3];
    private HitboxConfig.Line line;
    private EditBox hex;
    private StringWidget preview;
    private boolean syncing;

    StyleScreen(Screen parent, boolean direction) {
        super(parent, direction ? "Look Direction Style" : "Hitbox Style");
        this.direction = direction;
    }

    @Override
    protected void init() {
        HitboxConfig config = HitboxConfig.get();
        line = direction ? config.direction : config.box;
        int x = width / 2 - 100;
        addTitle(6);

        hex = new EditBox(font, x, 20, 96, 20, Component.literal("Hex color"));
        hex.setMaxLength(7);
        hex.setValue(hexText());
        hex.setResponder(this::applyHex);
        addRenderableWidget(hex);

        preview = new StringWidget(previewText(), font);
        preview.setPosition(x + 112, 26);
        addRenderableWidget(preview);

        String[] names = {"Red", "Green", "Blue"};
        for (int i = 0; i < 3; i++) {
            int shift = 16 - i * 8;
            rgb[i] = addRenderableWidget(new ValueSlider(x, 44 + i * 22, names[i], 0, 255, 1,
                    (line.color >> shift) & 0xFF, v -> {
                line.color = (line.color & ~(0xFF << shift)) | (v.intValue() << shift);
                syncHex();
            }));
        }

        addRenderableWidget(new ValueSlider(x, 110, "Opacity", 10, 255, 1, line.opacity,
                v -> line.opacity = v.intValue()));
        addRenderableWidget(new ValueSlider(x, 132, "Line width", 0.5, 10, 0.5, line.width,
                v -> line.width = v.floatValue()));

        int y = 154;
        if (direction) {
            addRenderableWidget(new ValueSlider(x, y, "Length", 0.5, 6, 0.5, config.directionLength,
                    v -> config.directionLength = v.floatValue()));
            addToggle("Arrow head", x, y + 22, 200, () -> config.arrowHead, () -> config.arrowHead = !config.arrowHead);
            y += 44;
        }
        addButton("Done", x, y + 4, 200, this::onClose);
    }

    private String hexText() {
        return String.format(Locale.ROOT, "#%06X", line.color & 0xFFFFFF);
    }

    private Component previewText() {
        return Component.literal("■■■■ Preview").withStyle(style -> style.withColor(line.color));
    }

    private void syncHex() {
        syncing = true;
        hex.setValue(hexText());
        syncing = false;
        preview.setMessage(previewText());
    }

    private void applyHex(String text) {
        if (syncing) {
            return;
        }
        String digits = text.startsWith("#") ? text.substring(1) : text;
        if (!digits.matches("[0-9a-fA-F]{6}")) {
            return;
        }
        line.color = Integer.parseInt(digits, 16);
        for (int i = 0; i < 3; i++) {
            rgb[i].show((line.color >> (16 - i * 8)) & 0xFF);
        }
        preview.setMessage(previewText());
    }
}
