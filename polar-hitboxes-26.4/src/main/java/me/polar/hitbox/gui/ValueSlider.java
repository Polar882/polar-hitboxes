package me.polar.hitbox.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;

class ValueSlider extends AbstractSliderButton {
    private final String name;
    private final String unit;
    private final double min;
    private final double max;
    private final double step;
    private final Consumer<Double> setter;

    ValueSlider(int x, int y, String name, String unit, double min, double max, double step, double current, Consumer<Double> setter) {
        super(x, y, 200, 20, Component.empty(), (Math.clamp(current, min, max) - min) / (max - min));
        this.name = name;
        this.unit = unit;
        this.min = min;
        this.max = max;
        this.step = step;
        this.setter = setter;
        updateMessage();
    }

    private double current() {
        return Math.round((min + value * (max - min)) / step) * step;
    }

    @Override
    protected void updateMessage() {
        String text = step < 1
                ? String.format(Locale.ROOT, "%.1f", current())
                : String.valueOf((int) current());
        setMessage(Component.literal(name + ": " + text + unit));
    }

    @Override
    protected void applyValue() {
        setter.accept(current());
    }
}
