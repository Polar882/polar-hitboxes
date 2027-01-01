package me.polar.hitbox.gui;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

final class MobList {
    private static final Set<String> NOT_MOBS = Set.of("player", "armor_stand", "mannequin");

    private MobList() {
    }

    static String id(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
    }

    static List<EntityType<?>> all() {
        List<EntityType<?>> mobs = new ArrayList<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (DefaultAttributes.hasSupplier(type)
                    && !NOT_MOBS.contains(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath())) {
                mobs.add(type);
            }
        }
        mobs.sort(Comparator.comparing((EntityType<?> type) -> type.getDescription().getString()));
        return mobs;
    }
}
