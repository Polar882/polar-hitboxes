package me.polar.hitbox;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class HitboxConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("polarhitbox.json");
    private static HitboxConfig instance = new HitboxConfig();

    public boolean enabled = true;
    public boolean showOwn = false;

    public Line box = new Line(0xFFFFFF, 2.5f);

    public boolean showDirection = false;
    public boolean arrowHead = true;
    public Line direction = new Line(0x0000FF, 2.5f);
    public float directionLength = 2.0f;

    public boolean showItems = false;
    public Line items = new Line(0xFFD200, 2.5f);

    public boolean showMobs = false;
    public Line mobs = new Line(0xFF5555, 2.5f);
    public MobFilter mobFilter = MobFilter.ALL;
    public Set<String> mobBlacklist = new LinkedHashSet<>();
    public Set<String> mobWhitelist = new LinkedHashSet<>();

    public Set<String> filterList() {
        if (mobFilter == MobFilter.BLACKLIST) {
            return mobBlacklist;
        }
        return mobFilter == MobFilter.WHITELIST ? mobWhitelist : null;
    }

    public boolean allowsMob(String id) {
        if (mobFilter == MobFilter.BLACKLIST) {
            return !mobBlacklist.contains(id);
        }
        return mobFilter != MobFilter.WHITELIST || mobWhitelist.contains(id);
    }

    public List<Gradient> gradients = new ArrayList<>();

    public static class Gradient {
        public String name;
        public int[] colors;

        public Gradient(String name, int[] colors) {
            this.name = name;
            this.colors = colors;
        }
    }

    public static class Line {
        public int color;
        public int opacity = 255;
        public float width;

        public Effect effect = Effect.STATIC;
        public float speed = 1.0f;
        public int[] palette;
        public String paletteName;
        public int range;

        public int range(int max) {
            return range <= 0 ? max : Math.min(range, max);
        }

        private Line() {
        }

        public Line(int color, float width) {
            this.color = color;
            this.width = width;
        }

        public float width() {
            return Math.min(width, 5.0f);
        }

        public Effect effect() {
            return effect == null ? Effect.STATIC : effect;
        }

        public int argb(double height) {
            double time = Effect.clock(speed);
            return (opacity << 24) | (effect().rgb(color, palette, time, height) & 0xFFFFFF);
        }
    }

    public static HitboxConfig get() {
        return instance;
    }

    public static void reset() {
        boolean enabled = instance.enabled;
        List<Gradient> saved = instance.gradients;
        instance = new HitboxConfig();
        instance.gradients = saved;
        instance.enabled = enabled;
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            return;
        }
        try {
            HitboxConfig loaded = GSON.fromJson(Files.readString(FILE), HitboxConfig.class);
            if (loaded != null && loaded.box != null && loaded.direction != null && loaded.items != null && loaded.gradients != null && loaded.mobs != null && loaded.mobFilter != null) {
                instance = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[Polar Hitboxes] Could not read config: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[Polar Hitboxes] Could not save config: " + e.getMessage());
        }
    }
}
