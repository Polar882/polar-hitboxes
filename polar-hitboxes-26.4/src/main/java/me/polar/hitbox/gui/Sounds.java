package me.polar.hitbox.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

final class Sounds {
    static final SoundEvent CLICK = event("click");
    static final SoundEvent RESET = event("reset");

    private static final float BUTTON_VOLUME = 0.25f;

    private Sounds() {
    }

    static void play(SoundEvent sound) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(sound), 1.0f, BUTTON_VOLUME));
    }

    private static SoundEvent event(String name) {
        return SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("polarhitbox", name));
    }
}
