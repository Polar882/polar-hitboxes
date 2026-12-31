package me.polar.hitbox.gui;

import me.polar.hitbox.Effect;
import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

class EffectScreen extends BaseScreen {
    private final HitboxConfig.Line line;
    private final boolean direction;

    EffectScreen(Screen parent, HitboxConfig.Line line, boolean direction) {
        super(parent, "Choose Effect");
        this.line = line;
        this.direction = direction;
    }

    @Override
    protected void build() {
        for (Effect effect : Effect.values()) {
            int x = left() + (effect.ordinal() % 2) * 102;
            int y = 22 + (effect.ordinal() / 2) * 23;
            addEffect(effect, line, x, y, 98, () -> {
                line.effect = effect;
                rebuildWidgets();
            });
        }

        if (line.effect() != Effect.STATIC) {
            addSlider("Speed", "x", left(), 166, 0.1, 3, 0.1, line.speed, v -> line.speed = (float) v);
        }
        addButton("Done", left(), 196, 200, this::onClose);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        preview.draw(graphics, width / 2 + 100, 164, !direction, direction);
    }
}
