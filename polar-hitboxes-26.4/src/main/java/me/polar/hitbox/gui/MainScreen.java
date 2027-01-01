package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import me.polar.hitbox.PolarHitbox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public class MainScreen extends BaseScreen {
    private boolean confirmingReset;

    public MainScreen(Screen parent) {
        super(parent, "Polar Hitboxes");
        PlayerPreview.shuffleBlock();
    }

    @Override
    protected void build() {
        int x = left();

        if (confirmingReset) {
            addFilledButton("Yes, reset", x, 110, 98, 0xFF9E2B2B, () -> {
                HitboxConfig.reset();
                confirm(false);
            });
            addFilledButton("Cancel", x + 102, 110, 98, 0xFF2E7D4A, () -> confirm(false));
            return;
        }

        addToggle(Icon.HITBOX, "Hitbox", x, 16, 200, () -> cfg().enabled, () -> cfg().enabled = !cfg().enabled);
        addStyleButton("Hitbox style", x, 38, () -> cfg().enabled, () -> open(Target.BOX));

        addToggle(Icon.PLAYER, "Own hitbox (F5)", x, 66, 200, () -> cfg().showOwn, () -> cfg().showOwn = !cfg().showOwn);

        addToggle(Icon.LOOK, "Look direction", x, 94, 200, () -> cfg().showDirection, () -> cfg().showDirection = !cfg().showDirection);
        addStyleButton("Look direction style", x, 116, () -> cfg().showDirection, () -> open(Target.LOOK));

        addToggle(Icon.ITEM, "Item hitbox", x, 144, 200, () -> cfg().showItems, () -> cfg().showItems = !cfg().showItems);
        addStyleButton("Item hitbox style", x, 166, () -> cfg().showItems, () -> open(Target.ITEM));

        addWarningButton(Icon.RESET, "Reset all", x, 194, 98, () -> confirm(true));
        addButton(Icon.CHECK, "Done", x + 102, 194, 98, this::onClose);
    }

    private void confirm(boolean asking) {
        confirmingReset = asking;
        rebuildWidgets();
    }

    private void open(Target target) {
        minecraft.gui.setScreen(new StyleScreen(this, target));
    }

    @Override
    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
        if (confirmingReset) {
            graphics.centeredText(font, "Reset all settings?", left() + 100, 74, TEXT);
            graphics.centeredText(font, "Your custom effects are kept.", left() + 100, 90, MUTED);
            return;
        }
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
        if (cfg().enabled && cfg().showItems) {
            preview.drawItem(graphics, width / 2 + 146, 164, cfg().items, 1);
        }
    }

    private static HitboxConfig cfg() {
        return HitboxConfig.get();
    }
}
