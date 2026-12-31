package me.polar.hitbox;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.ArrowGizmo;
import net.minecraft.gizmos.CuboidGizmo;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.LineGizmo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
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

    private static void box(AABB box, HitboxConfig.Line line, double distance, boolean onTop) {
        double thickness = line.width * 0.006;

        if (thickness * 700 / Math.max(distance, 0.1) < 1.2) {
            draw(new CuboidGizmo(box, GizmoStyle.stroke(line.argb(0.5), 1.5f), false), onTop);
            return;
        }

        for (Bar bar : Bar.edges(box, thickness, line.effect().flows())) {
            draw(new CuboidGizmo(bar.box(), GizmoStyle.fill(line.argb(bar.height())), false), onTop);
        }
    }

    private static void draw(Gizmo gizmo, boolean onTop) {
        GizmoProperties properties = Gizmos.addGizmo(gizmo);
        if (onTop) {
            properties.setAlwaysOnTop();
        }
    }

    private static boolean clearView(Minecraft client, AABB box, float partialTick) {
        Entity viewer = client.getCameraEntity();
        Vec3 from = viewer.getEyePosition(partialTick);
        AABB inner = box.deflate(0.05);

        for (int corner = 0; corner < 8; corner++) {
            Vec3 to = new Vec3(
                    (corner & 1) == 0 ? inner.minX : inner.maxX,
                    (corner & 2) == 0 ? inner.minY : inner.maxY,
                    (corner & 4) == 0 ? inner.minZ : inner.maxZ);
            ClipContext ray = new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, viewer);
            if (client.level.clip(ray).getType() != HitResult.Type.MISS) {
                return false;
            }
        }
        return true;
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
            AABB bounds = player.getBoundingBox().move(offset);
            boolean onTop = distance < 64 && clearView(client, bounds, partialTick);
            box(bounds, config.box, distance, onTop);

            if (config.showDirection) {
                Vec3 start = player.getEyePosition(partialTick);
                Vec3 end = start.add(player.getViewVector(partialTick).scale(config.directionLength));
                if (config.arrowHead) {
                    draw(new ArrowGizmo(start, end, config.direction.argb(0.6), scaled(config.direction.width, distance)), onTop);
                } else {
                    draw(new LineGizmo(start, end, config.direction.argb(0.6), scaled(config.direction.width, distance)), onTop);
                }
            }
        }
    }
}
