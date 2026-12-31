package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import me.polar.hitbox.PolarHitbox;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

abstract class BaseScreen extends Screen {
    protected final Screen parent;

    BaseScreen(Screen parent, String title) {
        super(Component.literal(title));
        this.parent = parent;
    }

    protected void addTitle(int y) {
        StringWidget label = new StringWidget(title, font);
        label.setPosition((width - font.width(title)) / 2, y);
        addRenderableWidget(label);
    }

    protected void addCentered(Component text, int centerX, int y) {
        StringWidget label = new StringWidget(text, font);
        label.setPosition(centerX - font.width(text) / 2, y);
        addRenderableWidget(label);
    }

    protected void addButton(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), button -> action.run())
                .bounds(x, y, w, 20)
                .build());
    }

    protected void addToggle(String name, int x, int y, int w, BooleanSupplier value, Runnable flip) {
        addRenderableWidget(Button.builder(PolarHitbox.state(name, value.getAsBoolean()), button -> {
            flip.run();
            button.setMessage(PolarHitbox.state(name, value.getAsBoolean()));
        }).bounds(x, y, w, 20).build());
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        HitboxConfig.save();
    }
}
