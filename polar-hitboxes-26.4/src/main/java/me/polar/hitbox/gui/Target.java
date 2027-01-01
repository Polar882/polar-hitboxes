package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;

enum Target {
    BOX("Hitbox Style"),
    LOOK("Look Direction Style"),
    ITEM("Item Hitbox Style"),
    MOB("Mob Hitbox Style");

    final String title;

    Target(String title) {
        this.title = title;
    }

    HitboxConfig.Line line() {
        HitboxConfig config = HitboxConfig.get();
        return switch (this) {
            case BOX -> config.box;
            case LOOK -> config.direction;
            case ITEM -> config.items;
            case MOB -> config.mobs;
        };
    }
}
