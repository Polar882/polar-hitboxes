package me.polar.hitbox.gui;

import me.polar.hitbox.Effect;
import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

import java.util.Arrays;
import java.util.List;

class EffectScreen extends BaseScreen {
    static final int MAX_CUSTOM = 14;

    private final Target target;
    private static final int ROWS = 6;

    private boolean customTab;
    private int scroll;
    private HitboxConfig.Gradient deleting;

    EffectScreen(Screen parent, Target target) {
        super(parent, "Choose Effect");
        this.target = target;
        this.customTab = target.line().effect() == Effect.CUSTOM;
    }

    void showCustom() {
        customTab = true;
    }

    @Override
    protected void build() {
        HitboxConfig.Line line = target.line();
        int left = left();

        if (deleting != null) {
            addFilledButton("Yes, delete", left, 110, 98, 0xFF9E2B2B, this::delete);
            addFilledButton("Cancel", left + 102, 110, 98, 0xFF2E7D4A, () -> {
                deleting = null;
                rebuildWidgets();
            });
            return;
        }

        addTab("Built-in", left, 16, 98, !customTab, () -> tab(false));
        addTab("Custom", left + 102, 16, 98, customTab, () -> tab(true));

        if (customTab) {
            buildCustom(line);
        } else {
            addEffect(Effect.STATIC.label, Effect.STATIC, null, line, left, 38, 200,
                    () -> line.effect() == Effect.STATIC, () -> choose(line, Effect.STATIC));

            List<Effect> effects = animated();
            for (int i = scroll * 3; i < Math.min(effects.size(), (scroll + ROWS) * 3); i++) {
                Effect effect = effects.get(i);
                addEffect(effect.label, effect, null, line, column(i), 62 + (i / 3 - scroll) * 19, 64,
                        () -> line.effect() == effect, () -> choose(line, effect));
            }
        }

        if (line.effect() == Effect.STATIC && !customTab) {
            addPicker(left, 178, 31, () -> line.color, color -> line.color = color);
            addHex(left, 212, 120, () -> line.color, color -> line.color = color);
            addButton("Done", left + 124, 212, 76, this::onClose);
        } else {
            if (line.effect() != Effect.STATIC) {
                addSlider("Speed", "x", left, customTab ? 166 : 182, 0.1, 3, 0.1, line.speed, v -> line.speed = (float) v);
            }
            addButton("Done", left, customTab ? 214 : 212, 200, this::onClose);
        }
    }

    private void choose(HitboxConfig.Line line, Effect effect) {
        line.effect = effect;
        rebuildWidgets();
    }

    private static List<Effect> animated() {
        return Arrays.stream(Effect.values())
                .filter(effect -> effect != Effect.STATIC && effect != Effect.CUSTOM)
                .toList();
    }

    private static int rows() {
        return (animated().size() + 2) / 3;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (customTab || deleting != null) {
            return false;
        }
        int next = Math.clamp(scroll - (int) Math.signum(scrollY), 0, rows() - ROWS);
        if (next != scroll) {
            scroll = next;
            rebuildWidgets();
        }
        return true;
    }

    private void buildCustom(HitboxConfig.Line line) {
        List<HitboxConfig.Gradient> saved = HitboxConfig.get().gradients;

        for (int i = 0; i < saved.size() && i < MAX_CUSTOM; i++) {
            HitboxConfig.Gradient gradient = saved.get(i);
            addEffect(gradient.name, Effect.CUSTOM, gradient.colors, line, column(i), row(i), 66,
                    () -> isSelected(line, gradient), () -> {
                        line.effect = Effect.CUSTOM;
                        line.palette = gradient.colors.clone();
                        line.paletteName = gradient.name;
                        rebuildWidgets();
                    });
        }

        if (saved.size() < MAX_CUSTOM) {
            int slot = saved.size();
            addButton("+ New", column(slot), row(slot), 66,
                    () -> minecraft.gui.setScreen(new GradientScreen(this, target, null)));
        }

        for (HitboxConfig.Gradient gradient : saved) {
            if (isSelected(line, gradient)) {
                addButton("Edit", left(), 190, 98,
                        () -> minecraft.gui.setScreen(new GradientScreen(this, target, gradient)));
                addButton("Delete", left() + 102, 190, 98, () -> {
                    deleting = gradient;
                    rebuildWidgets();
                });
                break;
            }
        }
    }

    private void delete() {
        HitboxConfig config = HitboxConfig.get();
        config.gradients.remove(deleting);
        for (Target each : Target.values()) {
            HitboxConfig.Line line = each.line();
            if (line.effect() == Effect.CUSTOM && deleting.name.equals(line.paletteName)) {
                line.effect = Effect.STATIC;
            }
        }
        deleting = null;
        rebuildWidgets();
    }

    @Override
    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
        if (!customTab && deleting == null) {
            scrollbar(graphics, left() + 196, 62, ROWS * 19 - 1, scroll, ROWS, rows());
        }
        if (deleting != null) {
            graphics.centeredText(font, "Delete " + deleting.name + "?", left() + 100, 74, TEXT);
            graphics.centeredText(font, "This can't be undone.", left() + 100, 90, MUTED);
        }
    }

    private static boolean isSelected(HitboxConfig.Line line, HitboxConfig.Gradient gradient) {
        return line.effect() == Effect.CUSTOM
                && gradient.name.equals(line.paletteName)
                && Arrays.equals(gradient.colors, line.palette);
    }

    private void tab(boolean custom) {
        customTab = custom;
        rebuildWidgets();
    }

    private int column(int index) {
        return left() + (index % 3) * 65;
    }

    private int row(int index) {
        return 40 + (index / 3) * 22;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        drawPreview(graphics, target, target.line());
    }
}
