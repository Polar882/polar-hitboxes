package me.polar.hitbox.mixin;

import me.polar.hitbox.HitboxConfig;
import me.polar.hitbox.HitboxRenderer;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
public class EntityHitboxDebugRendererMixin {
    @Inject(method = "showHitboxes(Lnet/minecraft/world/entity/Entity;FZ)V", at = @At("HEAD"), cancellable = true)
    private void polarhitbox$hideVanillaPlayerBox(Entity entity, float partialTick, boolean serverEntity, CallbackInfo ci) {
        HitboxConfig config = HitboxConfig.get();
        boolean replaced = entity instanceof Player
                || config.showItems && entity instanceof ItemEntity
                || config.showMobs && entity instanceof Mob && config.allowsMob(HitboxRenderer.mobId(entity));
        if (config.enabled && replaced) {
            ci.cancel();
        }
    }
}
