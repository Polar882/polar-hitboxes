package me.polar.hitbox;

public enum MobFilter {
    ALL("All mobs"),
    BLACKLIST("Blacklist"),
    WHITELIST("Whitelist");

    public final String label;

    MobFilter(String label) {
        this.label = label;
    }

    public MobFilter next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
