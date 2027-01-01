package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import me.polar.hitbox.MobFilter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.Locale;
import java.util.Set;

class MobFilterScreen extends BaseScreen {
    private static final int ROWS = 6;

    private final List<EntityType<?>> mobs = MobList.all();
    private List<EntityType<?>> shown = mobs;
    private String search = "";
    private int scroll;

    MobFilterScreen(Screen parent) {
        super(parent, "Mob Filter");
    }

    @Override
    protected void build() {
        HitboxConfig config = HitboxConfig.get();
        int left = left();

        addButton("Mode: " + config.mobFilter.label, left, 16, 200, () -> {
            config.mobFilter = config.mobFilter.next();
            rebuildWidgets();
        });
        addTextBox(left, 40, 200, search, 30, this::filter);

        for (int i = 0; i < ROWS; i++) {
            int row = i;
            addListRow(left, 64 + i * 21, 194,
                    () -> mob(row) == null ? null : mob(row).getDescription().getString(),
                    () -> mob(row) != null && config.allowsMob(MobList.id(mob(row))),
                    () -> config.mobFilter != MobFilter.ALL,
                    () -> flip(mob(row)));
        }

        addButton("Clear list", left, 212, 98, () -> {
            Set<String> list = config.filterList();
            if (list != null) {
                list.clear();
            }
        });
        addButton(Icon.CHECK, "Done", left + 102, 212, 98, this::onClose);
    }

    private EntityType<?> mob(int row) {
        int index = scroll + row;
        return index < shown.size() ? shown.get(index) : null;
    }

    private void filter(String text) {
        search = text;
        String wanted = text.toLowerCase(Locale.ROOT);
        shown = mobs.stream()
                .filter(type -> type.getDescription().getString().toLowerCase(Locale.ROOT).contains(wanted))
                .toList();
        scroll = 0;
    }

    private void flip(EntityType<?> type) {
        Set<String> list = HitboxConfig.get().filterList();
        if (type != null && list != null && !list.remove(MobList.id(type))) {
            list.add(MobList.id(type));
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, shown.size() - ROWS));
        return true;
    }

    @Override
    protected void drawBackdrop(GuiGraphicsExtractor graphics) {
        scrollbar(graphics, left() + 197, 64, ROWS * 21 - 1, scroll, ROWS, shown.size());
        if (search.isEmpty()) {
            graphics.text(font, "Type to search", left() + 60, 46, MUTED, false);
        }
        graphics.centeredText(font, "ON = shows a hitbox", left() + 100, 196, MUTED);
    }
}
