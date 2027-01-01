package me.polar.hitbox.gui;

import me.polar.hitbox.Effect;
import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

class GradientScreen extends BaseScreen {
    private static final int MAX_COLORS = 4;

    private final EffectScreen effects;
    private final Target target;
    private final List<Integer> colors = new ArrayList<>(List.of(0xFF2A9D, 0x00E5FF));
    private final HitboxConfig.Line draft;
    private int selected;

    GradientScreen(EffectScreen effects, Target target) {
        super(effects, "Custom Gradient");
        this.effects = effects;
        this.target = target;

        HitboxConfig.Line line = target.line();
        draft = new HitboxConfig.Line(line.color, line.width);
        draft.opacity = line.opacity;
        draft.speed = line.speed;
        draft.effect = Effect.CUSTOM;
        update();
    }

    @Override
    protected void build() {
        int left = left();

        for (int i = 0; i < colors.size(); i++) {
            int index = i;
            addColorSlot(left + i * 41, 18, 37, () -> colors.get(index), () -> selected == index, () -> {
                selected = index;
                rebuildWidgets();
            });
        }
        if (colors.size() < MAX_COLORS) {
            addButton("+", left + colors.size() * 41, 18, 37, () -> {
                colors.add(0xFFFFFF);
                selected = colors.size() - 1;
                update();
                rebuildWidgets();
            });
        }

        addPicker(left, 44, 70, () -> colors.get(selected), this::setColor);
        addHex(left, 120, 200, () -> colors.get(selected), this::setColor);

        if (colors.size() > 2) {
            addButton("Remove this color", left, 154, 200, () -> {
                colors.remove(selected);
                selected = Math.min(selected, colors.size() - 1);
                update();
                rebuildWidgets();
            });
        }

        addButton("Save", left, 180, 98, this::saveGradient);
        addButton("Cancel", left + 102, 180, 98, this::onClose);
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
        int number = 1;
        while (exists("Custom " + number)) {
            number++;
        }
        String name = "Custom " + number;
        config.gradients.add(new HitboxConfig.Gradient(name, draft.palette.clone()));

        HitboxConfig.Line line = target.line();
        line.effect = Effect.CUSTOM;
        line.palette = draft.palette.clone();
        line.paletteName = name;

        effects.showCustom();
        onClose();
    }

    private static boolean exists(String name) {
        return HitboxConfig.get().gradients.stream().anyMatch(gradient -> gradient.name.equals(name));
    }

    @Override
    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
        swatch(graphics, Effect.CUSTOM, draft.color, draft.palette, draft.speed, left(), 144, 200, 5);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        drawPreview(graphics, target, draft);
    }
}
