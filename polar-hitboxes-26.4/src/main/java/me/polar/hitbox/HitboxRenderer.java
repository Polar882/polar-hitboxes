package me.polar.hitbox;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.ArrowGizmo;
import net.minecraft.gizmos.CuboidGizmo;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.LineGizmo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class HitboxRenderer {
    private HitboxRenderer() {
    }

    private static float scaled(float width, double distance) {
        if (width <= 1.0f || distance <= 5.0) {
            return width;
        }
        return (float) Math.max(1.0, width * 5.0 / distance);
    }

    private static void box(AABB box, HitboxConfig.Line line, double distance) {
        double thickness = line.width * 0.006;

        if (thickness * 700 / Math.max(distance, 0.1) < 1.2) {
            Gizmos.addGizmo(new CuboidGizmo(box, GizmoStyle.stroke(line.argb(0.5), 1.5f), false));
            return;
        }

        for (Bar bar : Bar.edges(box, thickness, line.effect() == Effect.FIRE)) {
            Gizmos.addGizmo(new CuboidGizmo(bar.box(), GizmoStyle.fill(line.argb(bar.height())), false));
        }
    }

    public static void render() {
        HitboxConfig config = HitboxConfig.get();
        Minecraft client = Minecraft.getInstance();
        if (!config.enabled || client.level == null) {
            return;
        }

        float partialTick = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);

        for (Player player : client.level.players()) {
            if (player.isInvisible() || player.isSpectator()) {
                continue;
            }
            if (player == client.player && !config.showOwn) {
                continue;
            }
            if (player == client.getCameraEntity() && client.options.getCameraType().isFirstPerson()) {
                continue;
            }

            double distance = client.getCameraEntity().getEyePosition(partialTick)
                    .distanceTo(player.getEyePosition(partialTick));

            Vec3 offset = player.getPosition(partialTick).subtract(player.position());
            box(player.getBoundingBox().move(offset), config.box, distance);

            if (config.showDirection) {
                Vec3 start = player.getEyePosition(partialTick);
                Vec3 end = start.add(player.getViewVector(partialTick).scale(config.directionLength));
                if (config.arrowHead) {
                    Gizmos.addGizmo(new ArrowGizmo(start, end, config.direction.argb(0.6), scaled(config.direction.width, distance)));
                } else {
                    Gizmos.addGizmo(new LineGizmo(start, end, config.direction.argb(0.6), scaled(config.direction.width, distance)));
                }
            }
        }
    }
}
