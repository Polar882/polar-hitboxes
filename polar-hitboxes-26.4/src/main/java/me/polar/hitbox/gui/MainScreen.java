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

        addToggle(Icon.HITBOX, "Hitbox", x, 16, 200, () -> cfg().enabled, () -> cfg().enabled = !cfg().enabled);
        addButton(Icon.STYLE, "Hitbox style", x, 38, 200, () -> open(Target.BOX));

        addToggle(Icon.PLAYER, "Own hitbox (F5)", x, 66, 200, () -> cfg().showOwn, () -> cfg().showOwn = !cfg().showOwn);

        addToggle(Icon.LOOK, "Look direction", x, 94, 200, () -> cfg().showDirection, () -> cfg().showDirection = !cfg().showDirection);
        addButton(Icon.STYLE, "Look direction style", x, 116, 200, () -> open(Target.LOOK));

        addToggle(Icon.ITEM, "Item hitbox", x, 144, 200, () -> cfg().showItems, () -> cfg().showItems = !cfg().showItems);
        addButton(Icon.STYLE, "Item hitbox style", x, 166, 200, () -> open(Target.ITEM));

        addButton(Icon.RESET, "Reset all", x, 194, 98, () -> {
            HitboxConfig.reset();
            rebuildWidgets();
        });
        addButton(Icon.CHECK, "Done", x + 102, 194, 98, this::onClose);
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
        preview.drawItem(graphics, width / 2 + 146, 164,
                cfg().enabled && cfg().showItems ? cfg().items : null, 1);
    }

    private static HitboxConfig cfg() {
        return HitboxConfig.get();
    }
}
