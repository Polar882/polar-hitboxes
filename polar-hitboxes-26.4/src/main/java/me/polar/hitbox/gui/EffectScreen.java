package me.polar.hitbox.gui;

import me.polar.hitbox.Effect;
import me.polar.hitbox.HitboxConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

class EffectScreen extends BaseScreen {
    private final HitboxConfig.Line line;
    private final boolean direction;
    private final PlayerPreview preview = new PlayerPreview();

    EffectScreen(Screen parent, HitboxConfig.Line line, boolean direction) {
        super(parent, "Choose Effect");
        this.line = line;
        this.direction = direction;
    }

    @Override
    protected void init() {
        addTitle(8);

        for (Effect effect : Effect.values()) {
            Component label = effect == line.effect()
                    ? Component.literal("> " + effect.label + " <").withStyle(ChatFormatting.GREEN)
                    : Component.literal(effect.label);
            addRenderableWidget(Button.builder(label, button -> {
                line.effect = effect;
                rebuildWidgets();
            }).bounds(buttonX(effect), buttonY(effect), 98, 20).build());
        }

        addButton("Done", width / 2 - 150, 178, 200, this::onClose);
    }

    private int buttonX(Effect effect) {
        return width / 2 - 150 + (effect.ordinal() % 2) * 102;
    }

    private int buttonY(Effect effect) {
        return 24 + (effect.ordinal() / 2) * 25;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        for (Effect effect : Effect.values()) {
            drawSwatch(graphics, effect, line, buttonX(effect) + 4, buttonY(effect) + 16, 90);
        }
        preview.draw(graphics, width / 2 + 100, 164, !direction, direction);
    }
}
