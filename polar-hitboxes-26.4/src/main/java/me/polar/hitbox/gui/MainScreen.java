package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import me.polar.hitbox.PolarHitbox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public class MainScreen extends BaseScreen {
    public MainScreen(Screen parent) {
        super(parent, "Polar Hitboxes");
    }

    @Override
    protected void build() {
        int x = left();
        int y = 28;

        addToggle("Hitbox", x, y, 200, () -> cfg().enabled, () -> cfg().enabled = !cfg().enabled);
        addButton("Hitbox style", x, y + 24, 200, () -> minecraft.gui.setScreen(new StyleScreen(this, false)));
        addToggle("Own hitbox (F5)", x, y + 48, 200, () -> cfg().showOwn, () -> cfg().showOwn = !cfg().showOwn);
        addToggle("Look direction", x, y + 72, 200, () -> cfg().showDirection, () -> cfg().showDirection = !cfg().showDirection);
        addButton("Look direction style", x, y + 96, 200, () -> minecraft.gui.setScreen(new StyleScreen(this, true)));
        addButton("Reset all", x, y + 132, 98, () -> {
            HitboxConfig.reset();
            rebuildWidgets();
        });
        addButton("Done", x + 102, y + 132, 98, this::onClose);
    }

    @Override
    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
        String key = "Toggle hitboxes: " + PolarHitbox.toggleKeyName().getString();
        graphics.centeredText(font, key, left() + 100, 192, TEXT);
        graphics.centeredText(font, "Options > Controls > Key Binds", left() + 100, 206, MUTED);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        preview.draw(graphics, width / 2 + 100, 164, cfg().enabled, cfg().enabled && cfg().showDirection);
    }

    private static HitboxConfig cfg() {
        return HitboxConfig.get();
    }
}
