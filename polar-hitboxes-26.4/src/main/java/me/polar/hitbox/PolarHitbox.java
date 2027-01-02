package me.polar.hitbox;

import com.mojang.blaze3d.platform.InputConstants;
import me.polar.hitbox.gui.PauseButton;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class PolarHitbox implements ClientModInitializer {
    private static KeyMapping toggle;

    public static boolean pressedInMenu(KeyEvent event) {
        if (!toggle.matches(event)) {
            return false;
        }
        flip();
        return true;
    }

    private static void flip() {
        HitboxConfig config = HitboxConfig.get();
        config.enabled = !config.enabled;
        HitboxConfig.save();
    }

    public static Component toggleKeyName() {
        return toggle.getTranslatedKeyMessage();
    }

    public static Component state(String name, boolean on) {
        return Component.literal(name + ": ")
                .append(Component.literal(on ? "ON" : "OFF").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    @Override
    public void onInitializeClient() {
        HitboxConfig.load();
        PauseButton.register();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("polarhitbox", "main"));
        toggle = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.polarhitbox.toggle", InputConstants.KEY_I, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                flip();
                if (client.player != null) {
                    client.player.sendOverlayMessage(state("Hitboxes", HitboxConfig.get().enabled));
                }
            }
        });
    }
}
