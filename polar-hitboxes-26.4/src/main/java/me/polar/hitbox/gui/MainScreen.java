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

        addToggle("Hitbox", x, 16, 200, () -> cfg().enabled, () -> cfg().enabled = !cfg().enabled);
        addButton("Hitbox style", x, 38, 200, () -> open(Target.BOX));

        addToggle("Own hitbox (F5)", x, 66, 200, () -> cfg().showOwn, () -> cfg().showOwn = !cfg().showOwn);

        addToggle("Look direction", x, 94, 200, () -> cfg().showDirection, () -> cfg().showDirection = !cfg().showDirection);
        addButton("Look direction style", x, 116, 200, () -> open(Target.LOOK));

        addToggle("Item hitbox", x, 144, 200, () -> cfg().showItems, () -> cfg().showItems = !cfg().showItems);
        addButton("Item hitbox style", x, 166, 200, () -> open(Target.ITEM));

        addButton("Reset all", x, 194, 98, () -> {
            HitboxConfig.reset();
            rebuildWidgets();
        });
        addButton("Done", x + 102, 194, 98, this::onClose);
    }

    private void open(Target target) {
        minecraft.gui.setScreen(new StyleScreen(this, target));
    }

    @Override
    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
        String key = "Toggle hitboxes: " + PolarHitbox.toggleKeyName().getString();
        graphics.centeredText(font, key, left() + 100, 218, TEXT);
        graphics.centeredText(font, "Options > Controls > Key Binds", left() + 100, 229, MUTED);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        preview.draw(graphics, width / 2 + 100, 164,
                cfg().enabled ? cfg().box : null,
                cfg().enabled && cfg().showDirection ? cfg().direction : null);
    }

    private static HitboxConfig cfg() {
        return HitboxConfig.get();
    }
}
