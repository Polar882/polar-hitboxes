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
        PlayerPreview.shuffleMob();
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

        addToggle(Icon.HITBOX, "Hitbox", x, 18, 132, () -> cfg().enabled, () -> cfg().enabled = !cfg().enabled);
        addStyleButton("Style", x + 134, 18, 66, () -> cfg().enabled, () -> open(Target.BOX));

        addToggle(Icon.PLAYER, "Own hitbox (F5)", x, 42, 200, () -> cfg().showOwn, () -> cfg().showOwn = !cfg().showOwn);

        addToggle(Icon.LOOK, "Look direction", x, 68, 132, () -> cfg().showDirection, () -> cfg().showDirection = !cfg().showDirection);
        addStyleButton("Style", x + 134, 68, 66, () -> cfg().showDirection, () -> open(Target.LOOK));

        addToggle(Icon.ITEM, "Item hitbox", x, 94, 132, () -> cfg().showItems, () -> cfg().showItems = !cfg().showItems);
        addStyleButton("Style", x + 134, 94, 66, () -> cfg().showItems, () -> open(Target.ITEM));

        addToggle(Icon.MOB, "Mob hitbox", x, 120, 132, () -> cfg().showMobs, () -> cfg().showMobs = !cfg().showMobs);
        addStyleButton("Style", x + 134, 120, 66, () -> cfg().showMobs, () -> open(Target.MOB));
        addButton(Icon.MOB, "Mob filter: " + cfg().mobFilter.label, x, 142, 200,
                () -> minecraft.gui.setScreen(new MobFilterScreen(this)));

        addWarningButton(Icon.RESET, "Reset all", x, 170, 98, () -> confirm(true));
        addButton(Icon.CHECK, "Done", x + 102, 170, 98, this::onClose);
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
        graphics.centeredText(font, key, left() + 100, 198, TEXT);
        graphics.centeredText(font, "Options > Controls > Key Binds", left() + 100, 210, MUTED);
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
        if (cfg().enabled && cfg().showMobs) {
            preview.drawMob(graphics, width / 2 + 100, 202, 60, cfg().mobs);
        }
    }

    private static HitboxConfig cfg() {
        return HitboxConfig.get();
    }
}
