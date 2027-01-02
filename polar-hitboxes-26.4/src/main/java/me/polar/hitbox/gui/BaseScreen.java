package me.polar.hitbox.gui;

import me.polar.hitbox.Animation;
import me.polar.hitbox.Colors;
import me.polar.hitbox.Effect;
import me.polar.hitbox.HitboxConfig;
import me.polar.hitbox.PolarHitbox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

abstract class BaseScreen extends Screen {
    protected static final int SURFACE = 0xFF1F1F23;
    protected static final int HOVER = 0xFF2B2B31;
    protected static final int BORDER = 0xFF37373F;
    protected static final int ACCENT = 0xFF7AA2FF;
    protected static final int TEXT = 0xFFE8E8EC;
    protected static final int MUTED = 0xFF8C8C96;
    private static final int ON = 0xFF5CE08A;
    private static final int OFF = 0xFFFF6B6B;

    private EditBox hex;
    private String shownHelp;
    private long helpSince;
    private float helpAlpha;
    private long lastFrame;
    private EditBox nameBox;
    private IntSupplier hexColor;
    private int hexX;
    private int hexY;
    private int hexWidth;
    private boolean syncing;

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
        hex = null;
        nameBox = null;
        build();
    }

    protected int left() {
        return width / 2 - 158;
    }

    protected int previewX() {
        return left() + 250;
    }

    protected int contentBottom() {
        return 232;
    }

    protected int top() {
        return Math.max(0, (height - contentBottom() - 5) / 2);
    }

    protected void addButton(String text, int x, int y, int w, Runnable action) {
        addButton(null, text, x, y, w, action);
    }

    protected void addButton(Icon icon, String text, int x, int y, int w, Runnable action) {
        button(icon, text, x, y, w, TEXT, ACCENT, 0, () -> true, action);
    }

    protected void addTileButton(Icon icon, String text, int x, int y, int w, Runnable action) {
        button(icon, text, x, y, w, TEXT, ACCENT, 0, () -> true, action);
        Control added = controls.remove(controls.size() - 1);
        added.h = 18;
        controls.add(added);
    }

    protected void addStyleButton(String text, int x, int y, int w, BooleanSupplier usable, Runnable action) {
        button(Icon.STYLE, text, x, y, w, TEXT, ACCENT, 0, usable, action);
    }

    protected void addWarningButton(Icon icon, String text, int x, int y, int w, Runnable action) {
        button(icon, text, x, y, w, OFF, OFF, 0, () -> true, action);
    }

    protected void addFilledButton(Icon icon, String text, int x, int y, int w, int fill, Runnable action) {
        button(icon, text, x, y, w, 0xFFFFFFFF, 0xFFFFFFFF, fill, () -> true, action);
    }

    private void button(Icon icon, String text, int x, int y, int w, int textColor, int iconColor, int fill,
                        BooleanSupplier usable, Runnable action) {
        controls.add(new Control(x, y, w) {
            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                boolean active = usable.getAsBoolean();
                frame(graphics, this, hovered && active, false);
                if (fill != 0) {
                    graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
                    if (hovered) {
                        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0x30FFFFFF);
                    }
                }
                if (icon != null) {
                    icon.draw(graphics, x + 7, y + (h - 12) / 2, active ? iconColor : BORDER);
                }
                graphics.centeredText(font, text, x + w / 2 + (icon != null && w < 150 ? 7 : 0), y + (h - 8) / 2,
                        active ? textColor : 0xFF5A5A62);
            }

            @Override
            void press(double mx) {
                if (usable.getAsBoolean()) {
                    action.run();
                }
            }

            @Override
            boolean clicks() {
                return usable.getAsBoolean();
            }
        });
    }

    protected void addToggle(String name, int x, int y, int w, BooleanSupplier value, Runnable flip) {
        addToggle(null, name, x, y, w, value, flip);
    }

    protected void addToggle(Icon icon, String name, int x, int y, int w, BooleanSupplier value, Runnable flip) {
        controls.add(new Control(x, y, w) {
            private float shade = value.getAsBoolean() ? 1 : 0;

            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                frame(graphics, this, hovered, false);
                boolean on = value.getAsBoolean();
                shade += ((on ? 1 : 0) - shade) * step;
                String state = on ? "ON" : "OFF";
                if (icon != null) {
                    icon.draw(graphics, x + 7, y + 4, blend(MUTED, ACCENT, shade));
                }
                graphics.text(font, name, x + (icon != null ? 24 : 8), y + 6, TEXT, false);
                graphics.text(font, state, x + w - 8 - font.width(state), y + 6, blend(OFF, ON, shade), false);
            }

            @Override
            void press(double mx) {
                flip.run();
            }
        });
    }

    protected void addTab(String label, int x, int y, int w, boolean selected, Runnable action) {
        controls.add(new Control(x, y, w) {
            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                if (selected) {
                    graphics.fill(x, y, x + w, y + 20, ACCENT);
                    graphics.text(font, label, x + (w - font.width(label)) / 2, y + 6, 0xFF101014, false);
                } else {
                    frame(graphics, this, hovered, false);
                    graphics.centeredText(font, label, x + w / 2, y + 6, MUTED);
                }
            }

            @Override
            void press(double mx) {
                action.run();
            }
        });
    }

    protected void addSlider(String name, String unit, int x, int y, double min, double max, double step,
                             double current, DoubleConsumer setter) {
        addSlider(name, unit, null, x, y, min, max, step, current, setter);
    }

    protected void addRange(HitboxConfig.Line line, int x, int y) {
        int max = minecraft.options.getEffectiveRenderDistance() * 16;
        addSlider("Render distance", " blocks", "Max", x, y, 8, max, 1, line.range(max),
                v -> line.range = v >= max ? 0 : (int) v);
    }

    private void addSlider(String name, String unit, String maxText, int x, int y, double min, double max,
                           double step, double current, DoubleConsumer setter) {
        controls.add(new Control(x, y, 200) {
            private double value = Math.clamp(current, min, max);

            @Override
            boolean clicks() {
                return false;
            }

            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                frame(graphics, this, hovered, false);
                int knob = x + 1 + (int) Math.round((value - min) / (max - min) * (w - 4));
                graphics.fill(x + 1, y + 1, knob, y + 19, 0xFF2D3550);
                graphics.fill(knob, y + 1, knob + 2, y + 19, ACCENT);
                String number = step < 1 ? String.format(Locale.ROOT, "%.1f", value) : String.valueOf(Math.round(value));
                Icon icon = Icon.forSlider(name);
                if (icon != null) {
                    icon.draw(graphics, x + 7, y + 4, ACCENT);
                }
                graphics.text(font, name, x + (icon != null ? 24 : 8), y + 6, TEXT, false);
                String shown = maxText != null && value >= max ? maxText : number + unit;
                graphics.text(font, shown, x + w - 8 - font.width(shown), y + 6, TEXT, false);
            }

            @Override
            void press(double mx) {
                double amount = Math.clamp((mx - x) / w, 0.0, 1.0);
                value = Math.clamp(Math.round((min + amount * (max - min)) / step) * step, min, max);
                setter.accept(value);
            }

            @Override
            void drag(double mx) {
                press(mx);
            }
        });
    }

    protected void addEffect(String label, Effect effect, int[] palette, HitboxConfig.Line line,
                             int x, int y, int w, Animation animation, float speed, BooleanSupplier selected, Runnable action) {
        controls.add(new Control(x, y, w, 18) {
            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                boolean chosen = selected.getAsBoolean();
                frame(graphics, this, hovered, chosen);
                graphics.centeredText(font, label, x + w / 2, y + 3, chosen ? ACCENT : TEXT);
                swatch(graphics, effect, line.color, palette, animation, speed, x + 6, y + 13, w - 12, 2);
            }

            @Override
            void press(double mx) {
                action.run();
            }
        });
    }

    protected void scrollbar(GuiGraphicsExtractor graphics, int x, int y, int height, int scroll,
                             int visible, int total) {
        if (total <= visible) {
            return;
        }
        int thumb = Math.max(8, height * visible / total);
        int offset = (height - thumb) * scroll / (total - visible);
        graphics.fill(x, y, x + 3, y + height, SURFACE);
        graphics.fill(x, y + offset, x + 3, y + offset + thumb, ACCENT);
    }

    protected void addColorSlot(int x, int y, int w, IntSupplier color, BooleanSupplier selected, Runnable action) {
        controls.add(new Control(x, y, w) {
            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                frame(graphics, this, hovered, selected.getAsBoolean());
                graphics.fill(x + 3, y + 3, x + w - 3, y + 17, 0xFF000000 | color.getAsInt());
            }

            @Override
            void press(double mx) {
                action.run();
            }
        });
    }

    protected void swatch(GuiGraphicsExtractor graphics, Effect effect, int base, int[] palette, Animation animation, float speed,
                          int x, int y, int w, int h) {
        double time = Effect.clock(speed);
        for (int i = 0; i < w; i++) {
            int color = effect.rgb(base, palette, animation, time, i / (double) w);
            graphics.fill(x + i, y, x + i + 1, y + h, 0xFF000000 | color);
        }
    }

    protected void addPicker(int x, int y, int h, IntSupplier get, IntConsumer set) {
        controls.add(new Control(x, y, 200, h) {
            private float[] hsv = Colors.toHsv(get.getAsInt());
            private boolean onHue;

            @Override
            boolean clicks() {
                return false;
            }

            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                int color = get.getAsInt() & 0xFFFFFF;
                if (Colors.hsv(hsv[0], hsv[1], hsv[2]) != color) {
                    hsv = Colors.toHsv(color);
                }
                for (int i = 0; i < 180; i++) {
                    int top = 0xFF000000 | Colors.hsv(hsv[0], i / 179f, 1);
                    graphics.fillGradient(x + i, y, x + i + 1, y + h, top, 0xFF000000);
                }
                for (int i = 0; i < h; i++) {
                    graphics.fill(x + 186, y + i, x + 200, y + i + 1, 0xFF000000 | Colors.hsv(i / (float) h, 1, 1));
                }
                int cx = x + Math.round(hsv[1] * 179);
                int cy = y + Math.round((1 - hsv[2]) * (h - 1));
                graphics.fill(cx - 3, cy - 3, cx + 4, cy + 4, 0xFF000000);
                graphics.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFFFFFFFF);
                graphics.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFF000000 | color);
                int hueY = y + Math.min(h - 1, Math.round(hsv[0] * h));
                graphics.fill(x + 184, hueY - 1, x + 202, hueY + 2, 0xFFFFFFFF);
            }

            @Override
            void press(double mx) {
                onHue = mx >= x + 183;
                drag(mx);
            }

            @Override
            void drag(double mx) {
                float down = (float) Math.clamp((mouseY - y) / (h - 1), 0.0, 1.0);
                if (onHue) {
                    hsv[0] = Math.min(down, 0.999f);
                } else {
                    hsv[1] = (float) Math.clamp((mx - x) / 179, 0.0, 1.0);
                    hsv[2] = 1 - down;
                }
                set.accept(Colors.hsv(hsv[0], hsv[1], hsv[2]));
                refreshHex();
            }
        });
    }

    protected void addTextBox(int x, int y, int w, String value, int maxLength, Consumer<String> setter) {
        nameBox = new EditBox(font, x + 8, y + 6 + top(), w - 16, 10, Component.literal("Name"));
        nameBox.setBordered(false);
        nameBox.setMaxLength(maxLength);
        nameBox.setValue(value);
        nameBox.setResponder(setter);
        addRenderableWidget(nameBox);
    }

    protected void addHex(int x, int y, int w, IntSupplier get, IntConsumer set) {
        hexColor = get;
        hexX = x;
        hexY = y;
        hexWidth = w;
        hex = new EditBox(font, x + 8, y + 6 + top(), w - 16, 10, Component.literal("Hex color"));
        hex.setBordered(false);
        hex.setMaxLength(7);
        refreshHex();
        hex.setResponder(text -> {
            String digits = text.startsWith("#") ? text.substring(1) : text;
            if (!syncing && digits.matches("[0-9a-fA-F]{6}")) {
                set.accept(Integer.parseInt(digits, 16));
            }
        });
        addRenderableWidget(hex);
    }

    private void refreshHex() {
        if (hex != null) {
            syncing = true;
            hex.setValue(String.format(Locale.ROOT, "#%06X", hexColor.getAsInt() & 0xFFFFFF));
            syncing = false;
        }
    }

    protected void drawPreview(GuiGraphicsExtractor graphics, Target target, HitboxConfig.Line line) {
        HitboxConfig config = HitboxConfig.get();
        preview.draw(graphics, previewX(), PlayerPreview.of(target),
                target == Target.BOX ? line : config.box,
                target == Target.LOOK ? line : config.direction,
                target == Target.ITEM ? line : config.items);
    }

    private static int blend(int from, int to, float amount) {
        int result = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = from >>> shift & 0xFF;
            int b = to >>> shift & 0xFF;
            result |= Math.round(a + (b - a) * amount) << shift;
        }
        return result;
    }

    private void frame(GuiGraphicsExtractor graphics, Control control, boolean hovered, boolean selected) {
        int x = control.x;
        int y = control.y;
        graphics.fill(x, y, x + control.w, y + control.h, selected ? ACCENT : BORDER);
        graphics.fill(x + 1, y + 1, x + control.w - 1, y + control.h - 1, blend(SURFACE, HOVER, hovered ? control.hover : 0));
    }

    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        long now = System.nanoTime();
        float step = lastFrame == 0 ? 1 : (float) (1 - Math.exp(-(now - lastFrame) / 1.0e9 * 14));
        lastFrame = now;

        int top = top();
        graphics.pose().pushMatrix();
        graphics.pose().translate(0, top);
        graphics.centeredText(font, title.getString(), left() + 100, 5, TEXT);
        drawBackdrop(graphics);
        String help = null;
        for (Control control : controls) {
            boolean hovered = control.contains(mouseX, mouseY);
            control.step = step;
            control.hover += ((hovered ? 1 : 0) - control.hover) * step;
            control.draw(graphics, hovered);
            if (hovered) {
                help = control.help;
            }
        }
        graphics.pose().popMatrix();
        if (hex != null) {
            graphics.fill(hexX, hexY + top, hexX + hexWidth, hexY + top + 20, BORDER);
            graphics.fill(hexX + 1, hexY + top + 1, hexX + hexWidth - 1, hexY + top + 19, SURFACE);
        }
        if (nameBox != null) {
            int x = nameBox.getX() - 8;
            int y = nameBox.getY() - 6;
            graphics.fill(x, y, x + nameBox.getWidth() + 16, y + 20, BORDER);
            graphics.fill(x + 1, y + 1, x + nameBox.getWidth() + 15, y + 19, SURFACE);
        }
        super.extractRenderState(graphics);
        graphics.pose().pushMatrix();
        graphics.pose().translate(0, top);
        drawForeground(graphics);
        graphics.pose().popMatrix();
        drawHelp(graphics, help, step);
    }

    protected void drawForeground(GuiGraphicsExtractor graphics) {
    }

    protected void help(String text) {
        controls.get(controls.size() - 1).help = text;
    }

    private void drawHelp(GuiGraphicsExtractor graphics, String help, float step) {
        long now = System.nanoTime();
        if (help != null && !help.equals(shownHelp)) {
            shownHelp = help;
            helpSince = now;
            helpAlpha = 0;
        }
        boolean wanted = help != null && now - helpSince > 300_000_000L;
        helpAlpha += ((wanted ? 1 : 0) - helpAlpha) * step * 0.7f;
        if (help == null && helpAlpha < 0.05f) {
            shownHelp = null;
        }
        if (shownHelp == null || helpAlpha < 0.05f) {
            return;
        }

        List<String> lines = new ArrayList<>();
        String current = "";
        for (String word : shownHelp.split(" ")) {
            String longer = current.isEmpty() ? word : current + " " + word;
            if (font.width(longer) > 170 && !current.isEmpty()) {
                lines.add(current);
                longer = word;
            }
            current = longer;
        }
        lines.add(current);

        int boxWidth = lines.stream().mapToInt(font::width).max().orElse(0) + 16;
        int boxHeight = lines.size() * 11 + 11;
        int mouse = (int) mouseY + top();
        int x = Math.max(2, Math.min((int) mouseX + 10, width - boxWidth - 2));
        int y = mouse + 14;
        if (y + boxHeight > height - 2) {
            y = mouse - boxHeight - 6;
        }
        y += Math.round((1 - helpAlpha) * 5);

        pane(graphics, x, y, boxWidth, boxHeight, 0x8C12141C);
        pane(graphics, x, y, boxWidth, boxHeight, 0x24DCE6FF);
        graphics.fill(x + 2, y, x + boxWidth - 2, y + 1, alpha(0x50FFFFFF));
        graphics.fill(x + 2, y + boxHeight - 1, x + boxWidth - 2, y + boxHeight, alpha(0x28FFFFFF));
        if (helpAlpha > 0.1f) {
            for (int i = 0; i < lines.size(); i++) {
                graphics.text(font, lines.get(i), x + 8, y + 7 + i * 11, alpha(0xFFFFFFFF), false);
            }
        }
    }

    private void pane(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x + 2, y, x + w - 2, y + 1, alpha(color));
        graphics.fill(x + 1, y + 1, x + w - 1, y + 2, alpha(color));
        graphics.fill(x, y + 2, x + w, y + h - 2, alpha(color));
        graphics.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, alpha(color));
        graphics.fill(x + 2, y + h - 1, x + w - 2, y + h, alpha(color));
    }

    private int alpha(int argb) {
        return Math.round((argb >>> 24) * helpAlpha) << 24 | argb & 0xFFFFFF;
    }

    protected void addLinkButton(String name, Icon fallback, Identifier logo, int x, int y, Runnable action) {
        boolean hasLogo = minecraft.getResourceManager().getResource(logo).isPresent();
        controls.add(new Control(x, y, 20) {
            @Override
            void draw(GuiGraphicsExtractor graphics, boolean hovered) {
                frame(graphics, this, hovered, false);
                if (hasLogo) {
                    graphics.blit(GuiPipeline.TEXTURED, logo, x + 3, y + 3, 0, 0, 14, 14, 14, 14);
                } else {
                    fallback.draw(graphics, x + 5, y + 4, TEXT);
                }
            }

            @Override
            void press(double mx) {
                action.run();
            }
        });
        help(name);
    }

    @Override
    public void mouseMoved(double x, double y) {
        mouseX = x;
        mouseY = y - top();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!(getFocused() instanceof EditBox) && PolarHitbox.pressedInMenu(event)) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Control control : controls) {
            if (control.contains(event.x(), event.y() - top())) {
                mouseX = event.x();
                mouseY = event.y() - top();
                active = control;
                setFocused(null);
                if (control.clicks()) {
                    AbstractWidget.playButtonClickSound(minecraft.getSoundManager());
                }
                control.press(event.x());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (active != null) {
            mouseX = event.x();
            mouseY = event.y() - top();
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

        int h;
        float step;
        float hover;
        String help;

        Control(int x, int y, int w) {
            this(x, y, w, 20);
        }

        Control(int x, int y, int w, int h) {
            this.h = h;
            this.x = x;
            this.y = y;
            this.w = w;
        }

        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }

        abstract void draw(GuiGraphicsExtractor graphics, boolean hovered);

        abstract void press(double mx);

        void drag(double mx) {
        }

        boolean clicks() {
            return true;
        }
    }
}
