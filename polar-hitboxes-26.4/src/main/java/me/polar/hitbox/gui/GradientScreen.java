package me.polar.hitbox.gui;

import me.polar.hitbox.Animation;
import me.polar.hitbox.Effect;
import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

class GradientScreen extends BaseScreen {
    private static final int MAX_COLORS = 4;

    private final EffectScreen effects;
    private final Target target;
    private final List<Integer> colors = new ArrayList<>();
    private final HitboxConfig.Gradient editing;
    private String name;
    private final HitboxConfig.Line draft;
    private int selected;

    GradientScreen(EffectScreen effects, Target target, HitboxConfig.Gradient editing) {
        super(effects, editing == null ? "New Gradient" : "Edit Gradient");
        this.editing = editing;
        if (editing == null) {
            this.name = freeName();
            colors.add(0xFF2A9D);
            colors.add(0x00E5FF);
        } else {
            this.name = editing.name;
            for (int color : editing.colors) {
                colors.add(color);
            }
        }
        this.effects = effects;
        this.target = target;

        HitboxConfig.Line line = target.line();
        draft = new HitboxConfig.Line(line.color, line.width);
        draft.opacity = line.opacity;
        draft.speed = line.speed;
        draft.effect = Effect.CUSTOM;
        draft.animation = editing == null || editing.animation == null ? Animation.FLOW : editing.animation;
        update();
    }

    @Override
    protected void build() {
        int left = left();
        addTextBox(left, 16, 200, name, 10, value -> name = value);

        for (int i = 0; i < colors.size(); i++) {
            int index = i;
            addColorSlot(left + i * 41, 40, 37, () -> colors.get(index), () -> selected == index, () -> {
                selected = index;
                rebuildWidgets();
            });
        }
        if (colors.size() < MAX_COLORS) {
            addButton("+", left + colors.size() * 41, 40, 37, () -> {
                colors.add(0xFFFFFF);
                selected = colors.size() - 1;
                update();
                rebuildWidgets();
            });
        }

        addButton(Icon.STAR, "Animation: " + draft.animation.label, left, 150, 200, () -> {
            draft.animation = draft.animation.next();
            rebuildWidgets();
        });

        addPicker(left, 64, 50, () -> colors.get(selected), this::setColor);
        addHex(left, 118, 200, () -> colors.get(selected), this::setColor);

        if (colors.size() > 2) {
            addButton("Remove this color", left, 174, 200, () -> {
                colors.remove(selected);
                selected = Math.min(selected, colors.size() - 1);
                update();
                rebuildWidgets();
            });
        }

        addButton(Icon.CHECK, "Save", left, 198, 98, this::saveGradient);
        addButton("Cancel", left + 102, 198, 98, this::onClose);
    }

    private void setColor(int color) {
        colors.set(selected, color);
        update();
    }

    private void update() {
        draft.palette = colors.stream().mapToInt(Integer::intValue).toArray();
    }

    private void saveGradient() {
        HitboxConfig config = HitboxConfig.get();
        String wanted = name.trim();
        if (wanted.isEmpty()) {
            wanted = editing == null ? freeName() : editing.name;
        }
        String unique = wanted;
        for (int number = 2; taken(unique); number++) {
            unique = wanted + " " + number;
        }

        if (editing == null) {
            config.gradients.add(new HitboxConfig.Gradient(unique, draft.palette.clone(), draft.animation));
            apply(target.line(), unique);
        } else {
            for (Target each : Target.values()) {
                HitboxConfig.Line line = each.line();
                if (line.effect() == Effect.CUSTOM && editing.name.equals(line.paletteName)) {
                    apply(line, unique);
                }
            }
            editing.name = unique;
            editing.colors = draft.palette.clone();
            editing.animation = draft.animation;
        }

        effects.showCustom();
        onClose();
    }

    private void apply(HitboxConfig.Line line, String paletteName) {
        line.effect = Effect.CUSTOM;
        line.palette = draft.palette.clone();
        line.paletteName = paletteName;
        line.animation = draft.animation;
    }

    private boolean taken(String candidate) {
        return HitboxConfig.get().gradients.stream()
                .anyMatch(gradient -> gradient != editing && gradient.name.equals(candidate));
    }

    private String freeName() {
        int number = 1;
        while (taken("Custom " + number)) {
            number++;
        }
        return "Custom " + number;
    }

    @Override
    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
        swatch(graphics, Effect.CUSTOM, draft.color, draft.palette, draft.animation, draft.speed, left(), 144, 200, 5);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        drawPreview(graphics, target, draft);
    }
}
