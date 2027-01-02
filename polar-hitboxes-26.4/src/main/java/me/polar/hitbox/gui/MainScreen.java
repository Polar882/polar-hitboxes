package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import me.polar.hitbox.PolarHitbox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

import java.net.URI;

public class MainScreen extends BaseScreen {
    private boolean confirmingReset;

    public MainScreen(Screen parent) {
        super(parent, "Polar Hitboxes");
        PlayerPreview.shuffleBlock();
    }

    @Override
    protected int contentBottom() {
        return 180;
    }

    @Override
    protected void build() {
        int x = left();

        if (confirmingReset) {
            addFilledButton(Icon.RESET, "Yes, reset", x, 110, 98, 0xFF9E2B2B, () -> {
                HitboxConfig.reset();
                confirm(false);
            });
            addFilledButton(Icon.CROSS, "Cancel", x + 102, 110, 98, 0xFF2E7D4A, () -> confirm(false));
            return;
        }

        addToggle(Icon.HITBOX, "Hitbox", x, 18, 132, () -> cfg().showPlayers, () -> cfg().showPlayers = !cfg().showPlayers);
        help("Hitboxes on other players. Your own is set separately.");
        addStyleButton("Style", x + 134, 18, 66, () -> cfg().showPlayers || cfg().showOwn, () -> open(Target.BOX));

        addToggle(Icon.PLAYER, "Own hitbox (F5)", x, 42, 200, () -> cfg().showOwn, () -> cfg().showOwn = !cfg().showOwn);
        help("Your own hitbox. Press F5 to see it in third person.");

        addToggle(Icon.LOOK, "Look direction", x, 68, 132, () -> cfg().showDirection, () -> cfg().showDirection = !cfg().showDirection);
        help("A line showing where other players are looking.");
        addStyleButton("Style", x + 134, 68, 66, () -> cfg().showDirection, () -> open(Target.LOOK));

        addToggle(Icon.ITEM, "Item hitbox", x, 94, 132, () -> cfg().showItems, () -> cfg().showItems = !cfg().showItems);
        help("Hitboxes on items lying on the ground.");
        addStyleButton("Style", x + 134, 94, 66, () -> cfg().showItems, () -> open(Target.ITEM));

        addWarningButton(Icon.RESET, "Reset all", x, 128, 98, () -> confirm(true));
        help("Puts every setting back to how it was at the start. Your custom effects are kept.");
        addButton(Icon.CHECK, "Done", x + 102, 128, 98, this::onClose);
        addLinks();
    }

    private void addLinks() {
        addLink("Discord", Icon.CHAT, "discord", 16, "https://discord.gg/hzSHzbr4bV");
        addLink("Modrinth", Icon.BOX_DOWN, "modrinth", 38, "https://modrinth.com/user/Polar");
        addLink("PayPal", Icon.CARD, "paypal", 60, "https://paypal.me/Polar8822");
        addLink("BuyMeACoffee", Icon.CUP, "buymeacoffee", 82, "https://buymeacoffee.com/polar882");
    }

    private void addLink(String name, Icon fallback, String file, int y, String url) {
        Identifier logo = Identifier.fromNamespaceAndPath("polarhitbox", "textures/gui/links/" + file + ".png");
        addLinkButton(name, fallback, logo, 4, y - top(), () -> ConfirmLinkScreen.confirmLinkNow(this, URI.create(url), true));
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
        if (!cfg().enabled) {
            String off = "All hitboxes are OFF - press " + PolarHitbox.toggleKeyName().getString();
            graphics.centeredText(font, off, left() + 100, 186, 0xFFFF6B6B);
        }
        if (left() >= 82) {
            graphics.text(font, "Made by Polar", 4, 4 - top(), 0xFFFFFFFF, false);
        } else {
            graphics.text(font, "By Polar", 4, 4 - top(), 0xFFFFFFFF, false);
        }
        String key = "Toggle hitboxes: " + PolarHitbox.toggleKeyName().getString();
        graphics.centeredText(font, key, left() + 100, 158, TEXT);
        graphics.centeredText(font, "Options > Controls > Key Binds", left() + 100, 170, MUTED);
    }

    @Override
    protected void drawForeground(GuiGraphicsExtractor graphics) {
        HitboxConfig config = cfg();
        preview.draw(graphics, previewX(), PlayerPreview.main(config), config.box, config.direction, config.items);
    }

    private static HitboxConfig cfg() {
        return HitboxConfig.get();
    }
}
