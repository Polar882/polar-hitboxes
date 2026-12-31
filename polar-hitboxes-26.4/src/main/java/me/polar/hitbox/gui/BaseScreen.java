package me.polar.hitbox.gui;

import me.polar.hitbox.Effect;
import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;

abstract class BaseScreen extends Screen {
    protected static final int PANEL = 0xEE121214;
    protected static final int SURFACE = 0xFF1F1F23;
    protected static final int HOVER = 0xFF2B2B31;
    protected static final int BORDER = 0xFF37373F;
    protected static final int ACCENT = 0xFF7AA2FF;
    protected static final int TEXT = 0xFFE8E8EC;
    protected static final int MUTED = 0xFF8C8C96;
    private static final int ON = 0xFF5CE08A;
    private static final int OFF = 0xFFFF6B6B;

    protected final Screen parent;
    protected final PlayerPreview preview = new PlayerPreview();
    private final List<Control> controls = new ArrayList<>();
    private Control active;
    private double mouseX;
    private double mouseY;

    BaseScreen(Screen parent, String title) {
        super(Component.literal(title));
        this.parent = parent;
    }

    protected abstract void build();

    @Override
    protected void init() {
        controls.clear();
        active = null;
        build();
    }

    protected int left() {
        return width / 2 - 150;
    }

    protected void addButton(String text, int x, int y, int w, Runnable action) {
        controls.add(new Control(x, y, w) {
            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                frame(graphics, this, hovered, false);
                graphics.centeredText(font, text, x + w / 2, y + 6, TEXT);
            }

            @Override
            void press(double mx) {
                action.run();
            }
        });
    }

    protected void addToggle(String name, int x, int y, int w, BooleanSupplier value, Runnable flip) {
        controls.add(new Control(x, y, w) {
            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                frame(graphics, this, hovered, false);
                boolean on = value.getAsBoolean();
                String state = on ? "ON" : "OFF";
                graphics.text(font, name, x + 8, y + 6, TEXT, false);
                graphics.text(font, state, x + w - 8 - font.width(state), y + 6, on ? ON : OFF, false);
            }

            @Override
            void press(double mx) {
                flip.run();
            }
        });
    }

    protected void addSlider(String name, String unit, int x, int y, double min, double max, double step,
                             double current, DoubleConsumer setter) {
        controls.add(new Control(x, y, 200) {
            private double value = Math.clamp(current, min, max);

            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                frame(graphics, this, hovered, false);
                int knob = x + 1 + (int) Math.round((value - min) / (max - min) * (w - 4));
                graphics.fill(x + 1, y + 1, knob, y + 19, 0xFF2D3550);
                graphics.fill(knob, y + 1, knob + 2, y + 19, ACCENT);
                String number = step < 1 ? String.format(Locale.ROOT, "%.1f", value) : String.valueOf((int) value);
                graphics.text(font, name, x + 8, y + 6, TEXT, false);
                graphics.text(font, number + unit, x + w - 8 - font.width(number + unit), y + 6, TEXT, false);
            }

            @Override
            void press(double mx) {
                double amount = Math.clamp((mx - x) / w, 0.0, 1.0);
                value = Math.round((min + amount * (max - min)) / step) * step;
                setter.accept(value);
            }

            @Override
            void drag(double mx) {
                press(mx);
            }
        });
    }

    protected void addEffect(Effect effect, HitboxConfig.Line line, int x, int y, int w, Runnable action) {
        controls.add(new Control(x, y, w) {
            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                boolean selected = line.effect() == effect;
                frame(graphics, this, hovered, selected);
                graphics.centeredText(font, effect.label, x + w / 2, y + 4, selected ? ACCENT : TEXT);

                double time = Effect.clock(line.speed);
                for (int i = 0; i < w - 16; i++) {
                    int color = effect.rgb(line.color, time, i / (double) (w - 16));
                    graphics.fill(x + 8 + i, y + 15, x + 9 + i, y + 17, 0xFF000000 | color);
                }
            }

            @Override
            void press(double mx) {
                action.run();
            }
        });
    }

    protected void panel(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2) {
        graphics.fill(x1, y1, x2, y2, BORDER);
        graphics.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, PANEL);
    }

    private void frame(GuiGraphicsExtractor graphics, Control control, boolean hovered, boolean selected) {
        int x = control.x;
        int y = control.y;
        graphics.fill(x, y, x + control.w, y + 20, selected ? ACCENT : BORDER);
        graphics.fill(x + 1, y + 1, x + control.w - 1, y + 19, hovered ? HOVER : SURFACE);
    }

    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        panel(graphics, left() - 8, 2, left() + 208, 232);
        panel(graphics, width / 2 + 62, 20, width / 2 + 158, 186);
        graphics.centeredText(font, title.getString(), left() + 100, 8, TEXT);
        drawBackdrop(graphics);
        for (Control control : controls) {
            control.draw(graphics, control.contains(mouseX, mouseY));
        }
        super.extractRenderState(graphics);
    }

    @Override
    public void mouseMoved(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Control control : controls) {
            if (control.contains(event.x(), event.y())) {
                active = control;
                control.press(event.x());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (active != null) {
            active.drag(event.x());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        active = null;
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        HitboxConfig.save();
    }

    private abstract static class Control {
        final int x;
        final int y;
        final int w;

        Control(int x, int y, int w) {
            this.x = x;
            this.y = y;
            this.w = w;
        }

        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + 20;
        }

        abstract void draw(GuiGraphicsExtractor graphics, boolean hovered);

        abstract void press(double mx);

        void drag(double mx) {
        }
    }
}
