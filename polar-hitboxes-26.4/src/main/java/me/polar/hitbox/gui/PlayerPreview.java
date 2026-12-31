package me.polar.hitbox.gui;

import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

class PlayerPreview {
    private static final int SCALE = 4;

    private CompletableFuture<Optional<PlayerSkin>> lookup;

    private PlayerSkin skin() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            return client.player.getSkin();
        }
        if (lookup == null) {
            lookup = client.getSkinManager().get(client.getGameProfile());
        }
        return lookup.getNow(Optional.empty())
                .orElseGet(() -> DefaultPlayerSkin.get(client.getGameProfile().id()));
    }

    void draw(GuiGraphicsExtractor graphics, int centerX, int feetY, boolean showBox, boolean showDirection) {
        PlayerSkin skin = skin();
        Identifier texture = skin.body().texturePath();
        int arm = skin.model().name().equals("SLIM") ? 3 : 4;
        int left = centerX - 8 * SCALE;
        int top = feetY - 32 * SCALE;

        part(graphics, texture, left, top, 4, 0, 8, 8, 8, 8);
        part(graphics, texture, left, top, 4, 0, 40, 8, 8, 8);
        part(graphics, texture, left, top, 4, 8, 20, 20, 8, 12);
        part(graphics, texture, left, top, 4, 8, 20, 36, 8, 12);
        part(graphics, texture, left, top, 4 - arm, 8, 44, 20, arm, 12);
        part(graphics, texture, left, top, 4 - arm, 8, 44, 36, arm, 12);
        part(graphics, texture, left, top, 12, 8, 36, 52, arm, 12);
        part(graphics, texture, left, top, 12, 8, 52, 52, arm, 12);
        part(graphics, texture, left, top, 4, 20, 4, 20, 4, 12);
        part(graphics, texture, left, top, 4, 20, 4, 36, 4, 12);
        part(graphics, texture, left, top, 8, 20, 20, 52, 4, 12);
        part(graphics, texture, left, top, 8, 20, 4, 52, 4, 12);

        HitboxConfig config = HitboxConfig.get();

        if (showBox) {
            int thick = thickness(config.box.width);
            int color = config.box.argb();
            int x1 = centerX - 21;
            int x2 = centerX + 21;
            int y1 = feetY - 123;
            graphics.fill(x1, y1, x2, y1 + thick, color);
            graphics.fill(x1, feetY - thick, x2, feetY, color);
            graphics.fill(x1, y1 + thick, x1 + thick, feetY - thick, color);
            graphics.fill(x2 - thick, y1 + thick, x2, feetY - thick, color);
        }

        if (showDirection) {
            int thick = thickness(config.direction.width);
            int color = config.direction.argb();
            int eyeY = feetY - 111;
            int end = centerX + Math.round(config.directionLength * 10);
            graphics.fill(centerX, eyeY - thick / 2, end, eyeY - thick / 2 + thick, color);
            if (config.arrowHead) {
                for (int i = 0; i < 6; i++) {
                    graphics.fill(end - i - 1, eyeY - i - 1, end - i, eyeY + i + 1, color);
                }
            }
        }
    }

    private static int thickness(float width) {
        return Math.max(1, Math.round(width / 2));
    }

    private static void part(GuiGraphicsExtractor graphics, Identifier texture, int left, int top,
                             int x, int y, int u, int v, int w, int h) {
        graphics.blit(GuiPipeline.TEXTURED, texture, left + x * SCALE, top + y * SCALE,
                u * SCALE, v * SCALE, w * SCALE, h * SCALE, 64 * SCALE, 64 * SCALE);
    }
}
