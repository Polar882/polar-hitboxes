package me.polar.hitbox.mixin;

import me.polar.hitbox.HitboxConfig;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
public class EntityHitboxDebugRendererMixin {
    @Inject(method = "showHitboxes(Lnet/minecraft/world/entity/Entity;FZ)V", at = @At("HEAD"), cancellable = true)
    private void polarhitbox$hideVanillaPlayerBox(Entity entity, float partialTick, boolean serverEntity, CallbackInfo ci) {
        if (HitboxConfig.get().enabled && entity instanceof Player) {
            ci.cancel();
        }
    }
}
