package me.polar.hitbox;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class PolarHitbox implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HitboxConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("polarhitbox", "main"));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.polarhitbox.toggle", InputConstants.KEY_O, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                HitboxConfig config = HitboxConfig.get();
                config.enabled = !config.enabled;
                HitboxConfig.save();

                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal("Hitboxes: " + (config.enabled ? "ON" : "OFF")));
                }
            }
        });
    }
}
