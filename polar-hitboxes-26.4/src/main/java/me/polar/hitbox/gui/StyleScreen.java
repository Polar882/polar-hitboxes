package me.polar.hitbox.gui;

import me.polar.hitbox.Effect;
import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

class StyleScreen extends BaseScreen {
    private final Target target;

    StyleScreen(Screen parent, Target target) {
        super(parent, target.title);
        this.target = target;
    }

    @Override
    protected int contentBottom() {
        return target == Target.LOOK ? 230 : 212;
    }

    @Override
    protected void build() {
        HitboxConfig config = HitboxConfig.get();
        HitboxConfig.Line line = target.line();
        int left = left();
        String effect = line.effect() == Effect.CUSTOM ? line.paletteName : line.effect().label;

        addButton(Icon.STAR, "Effect: " + effect, left, 18, 200,
                () -> minecraft.gui.setScreen(new EffectScreen(this, target)));
        help("Pick a color style or animation.");

        if (line.effect() == Effect.STATIC) {
            addPicker(left, 42, 50, () -> line.color, color -> line.color = color);
            addHex(left, 96, 200, () -> line.color, color -> line.color = color);
        }

        addSlider("Opacity", "%", left, 120, 25, 100, 1, Math.round(line.opacity / 2.55f),
                v -> line.opacity = (int) Math.round(v * 2.55));
        help("How see-through the lines are. 100% is solid.");
        addSlider("Line width", "", left, 142, 0.5, 5, 0.5, line.width(),
                v -> line.width = (float) v);
        help("How thick the lines are. 2.5 is recommended.");

        addRange(line, left, 164);
        help("How far away hitboxes still show. Max follows your render distance.");

        if (target == Target.LOOK) {
            addSlider("Length", "", left, 186, 0.5, 6, 0.5, config.directionLength,
                    v -> config.directionLength = (float) v);
        help("How many blocks long the look line is.");
            addToggle(Icon.ARROW, "Arrow", left, 210, 98, () -> config.arrowHead, () -> config.arrowHead = !config.arrowHead);
        help("Arrow tip.");
            addButton(Icon.CHECK, "Done", left + 102, 210, 98, this::onClose);
        } else {
            addButton(Icon.CHECK, "Done", left, 190, 200, this::onClose);
        }
    }

    @Override
    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
        if (target.line().effect() != Effect.STATIC) {
            graphics.centeredText(font, "Colors are set by the effect", left() + 100, 66, MUTED);
        }
    }

    @Override
    protected void drawForeground(GuiGraphicsExtractor graphics) {
        drawPreview(graphics, target, target.line());
    }
}
