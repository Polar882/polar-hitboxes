package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.gui.screens.Screen;

public class MainScreen extends BaseScreen {
    public MainScreen(Screen parent) {
        super(parent, "Polar Hitboxes");
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = 36;
        addTitle(14);

        addToggle("Mod", x, y, 200, () -> cfg().enabled, () -> cfg().enabled = !cfg().enabled);
        addToggle("Hitbox", x, y + 24, 200, () -> cfg().showBox, () -> cfg().showBox = !cfg().showBox);
        addToggle("Look direction", x, y + 48, 200, () -> cfg().showDirection, () -> cfg().showDirection = !cfg().showDirection);
        addToggle("Own hitbox (F5)", x, y + 72, 200, () -> cfg().showOwn, () -> cfg().showOwn = !cfg().showOwn);
        addButton("Hitbox style...", x, y + 96, 200, () -> minecraft.gui.setScreen(new StyleScreen(this, false)));
        addButton("Look direction style...", x, y + 120, 200, () -> minecraft.gui.setScreen(new StyleScreen(this, true)));
        addButton("Reset all", x, y + 152, 98, () -> {
            HitboxConfig.reset();
            rebuildWidgets();
        });
        addButton("Done", x + 102, y + 152, 98, this::onClose);
    }

    private static HitboxConfig cfg() {
        return HitboxConfig.get();
    }
}
