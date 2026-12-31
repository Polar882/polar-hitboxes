package me.polar.hitbox.gui;

import me.polar.hitbox.Colors;
import me.polar.hitbox.Effect;
import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class StyleScreen extends BaseScreen {
    private static final int PICKER_TOP = 44;
    private static final int PICKER_HEIGHT = 70;
    private static final int SQUARE_WIDTH = 180;

    private enum Drag {
        NONE, SQUARE, HUE
    }

    private final boolean direction;
    private final PlayerPreview preview = new PlayerPreview();
    private HitboxConfig.Line line;
    private EditBox hex;
    private float[] hsv;
    private Drag drag = Drag.NONE;
    private boolean syncing;
    private int left;

    StyleScreen(Screen parent, boolean direction) {
        super(parent, direction ? "Look Direction Style" : "Hitbox Style");
        this.direction = direction;
    }

    @Override
    protected void init() {
        HitboxConfig config = HitboxConfig.get();
        line = direction ? config.direction : config.box;
        hsv = Colors.toHsv(line.color);
        left = width / 2 - 150;
        addTitle(6);

        addButton("Effect: " + line.effect().label, left, 20, 200, () -> {
            minecraft.gui.setScreen(new EffectScreen(this, line, direction));
        });

        if (customColor()) {
            hex = new EditBox(font, left, 118, 200, 20, Component.literal("Hex color"));
            hex.setMaxLength(7);
            hex.setValue(hexText());
            hex.setResponder(this::applyHex);
            addRenderableWidget(hex);
        } else {
            addRenderableWidget(new ValueSlider(left, PICKER_TOP, "Speed", "x", 0.1, 3, 0.1, line.speed,
                    v -> line.speed = v.floatValue()));
            addCentered(Component.literal("Colors are set by the effect"), left + 100, 76);
        }

        addRenderableWidget(new ValueSlider(left, 142, "Opacity", "%", 5, 100, 1, Math.round(line.opacity / 2.55f),
                v -> line.opacity = (int) Math.round(v * 2.55)));
        addRenderableWidget(new ValueSlider(left, 164, "Line width", "", 0.5, 10, 0.5, line.width,
                v -> line.width = v.floatValue()));

        if (direction) {
            addRenderableWidget(new ValueSlider(left, 186, "Length", "", 0.5, 6, 0.5, config.directionLength,
                    v -> config.directionLength = v.floatValue()));
            addToggle("Arrow head", left, 208, 98, () -> config.arrowHead, () -> config.arrowHead = !config.arrowHead);
            addButton("Done", left + 102, 208, 98, this::onClose);
        } else {
            addButton("Done", left, 190, 200, this::onClose);
        }
    }

    private boolean customColor() {
        return line.effect() == Effect.STATIC;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (customColor()) {
            drawPicker(graphics);
        }
        drawSwatch(graphics, line.effect(), line, left + 4, 36, 192);
        preview.draw(graphics, width / 2 + 100, 164, !direction, direction);
    }

    private void drawPicker(GuiGraphicsExtractor graphics) {
        int bottom = PICKER_TOP + PICKER_HEIGHT;
        for (int i = 0; i < SQUARE_WIDTH; i++) {
            int top = 0xFF000000 | Colors.hsv(hsv[0], i / (SQUARE_WIDTH - 1f), 1);
            graphics.fillGradient(left + i, PICKER_TOP, left + i + 1, bottom, top, 0xFF000000);
        }
        for (int i = 0; i < PICKER_HEIGHT; i++) {
            int color = 0xFF000000 | Colors.hsv(i / (float) PICKER_HEIGHT, 1, 1);
            graphics.fill(left + 186, PICKER_TOP + i, left + 200, PICKER_TOP + i + 1, color);
        }

        int x = left + Math.round(hsv[1] * (SQUARE_WIDTH - 1));
        int y = PICKER_TOP + Math.round((1 - hsv[2]) * (PICKER_HEIGHT - 1));
        graphics.fill(x - 3, y - 3, x + 4, y + 4, 0xFF000000);
        graphics.fill(x - 2, y - 2, x + 3, y + 3, 0xFFFFFFFF);
        graphics.fill(x - 1, y - 1, x + 2, y + 2, 0xFF000000 | line.color);

        int hueY = PICKER_TOP + Math.min(PICKER_HEIGHT - 1, Math.round(hsv[0] * PICKER_HEIGHT));
        graphics.fill(left + 184, hueY - 1, left + 202, hueY + 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x() - left;
        double y = event.y() - PICKER_TOP;
        if (customColor() && y >= 0 && y < PICKER_HEIGHT && x >= 0 && x < 200) {
            drag = x < SQUARE_WIDTH ? Drag.SQUARE : Drag.HUE;
            pick(event.x(), event.y());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (drag != Drag.NONE) {
            pick(event.x(), event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        drag = Drag.NONE;
        return super.mouseReleased(event);
    }

    private void pick(double mouseX, double mouseY) {
        float down = (float) Math.clamp((mouseY - PICKER_TOP) / (PICKER_HEIGHT - 1), 0.0, 1.0);
        if (drag == Drag.SQUARE) {
            hsv[1] = (float) Math.clamp((mouseX - left) / (SQUARE_WIDTH - 1), 0.0, 1.0);
            hsv[2] = 1 - down;
        } else {
            hsv[0] = Math.min(down, 0.999f);
        }
        line.color = Colors.hsv(hsv[0], hsv[1], hsv[2]);

        syncing = true;
        hex.setValue(hexText());
        syncing = false;
    }

    private String hexText() {
        return String.format(Locale.ROOT, "#%06X", line.color & 0xFFFFFF);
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
        hsv = Colors.toHsv(line.color);
    }
}
