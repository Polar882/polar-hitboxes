package me.polar.hitbox;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.ArrowGizmo;
import net.minecraft.gizmos.CuboidGizmo;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.LineGizmo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class HitboxRenderer {
    private HitboxRenderer() {
    }

    public static void render() {
        HitboxConfig config = HitboxConfig.get();
        Minecraft client = Minecraft.getInstance();
        if (!config.enabled || client.level == null) {
            return;
        }

        float partialTick = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);

        int maxRange = client.options.getEffectiveRenderDistance() * 16;
        Vec3 viewer = client.getCameraEntity().position();

        if (config.showItems) {
            int itemRange = config.items.range(maxRange);

            for (Entity entity : client.level.entitiesForRendering()) {
                if (entity instanceof ItemEntity && !entity.isInvisible()
                        && entity.position().distanceTo(viewer) <= itemRange) {
                    Vec3 offset = entity.getPosition(partialTick).subtract(entity.position());
                    box(entity.getBoundingBox().move(offset), config.items);
                }
            }
        }

        for (Player player : client.level.players()) {
            if (player.isInvisible() || player.isSpectator()) {
                continue;
            }
            boolean own = player == client.player;
            boolean boxShown = own ? config.showOwn : config.showPlayers;
            boolean lookShown = config.showDirection && (!own || config.showOwn);
            if (player == client.getCameraEntity() && client.options.getCameraType().isFirstPerson()) {
                continue;
            }

            Vec3 offset = player.getPosition(partialTick).subtract(player.position());
            double distance = player.position().distanceTo(viewer);
            if (boxShown && distance <= config.box.range(maxRange)) {
                box(player.getBoundingBox().move(offset), config.box);
            }

            if (lookShown && distance <= config.direction.range(maxRange)) {
                Vec3 start = player.getEyePosition(partialTick);
                Vec3 end = start.add(player.getViewVector(partialTick).scale(config.directionLength));
                int color = config.direction.argb(0.6);
                if (config.arrowHead) {
                    Gizmos.addGizmo(new ArrowGizmo(start, end, color, config.direction.width()));
                } else {
                    Gizmos.addGizmo(new LineGizmo(start, end, color, config.direction.width()));
                }
            }
        }
    }

    private static void box(AABB box, HitboxConfig.Line line) {
        float width = line.width();

        if (line.effect().flows()) {
            double distance = Minecraft.getInstance().getCameraEntity().position().distanceTo(box.getCenter());
            int segments = (int) Math.clamp(480 / Math.max(distance, 1), 24, 128);
            flowingEdges(box, line, width, segments);
        } else {
            Gizmos.addGizmo(new CuboidGizmo(box, GizmoStyle.stroke(line.argb(0.5), width), false));
        }

        if (width > 1.5f) {
            for (int corner = 0; corner < 8; corner++) {
                Vec3 position = new Vec3(
                        (corner & 1) == 0 ? box.minX : box.maxX,
                        (corner & 2) == 0 ? box.minY : box.maxY,
                        (corner & 4) == 0 ? box.minZ : box.maxZ);
                Gizmos.point(position, line.argb((corner & 2) == 0 ? 0 : 1), width);
            }
        }
    }

    private static void flowingEdges(AABB box, HitboxConfig.Line line, float width, int segments) {
        double[] xs = {box.minX, box.maxX};
        double[] zs = {box.minZ, box.maxZ};
        double step = box.getYsize() / segments;

        for (double x : xs) {
            for (double z : zs) {
                for (int i = 0; i < segments; i++) {
                    double y = box.minY + i * step;
                    edge(new Vec3(x, y, z), new Vec3(x, y + step, z), line.argb((i + 0.5) / segments), width);
                }
            }
        }

        for (int level = 0; level < 2; level++) {
            double y = level == 0 ? box.minY : box.maxY;
            int color = line.argb(level);
            for (double z : zs) {
                edge(new Vec3(box.minX, y, z), new Vec3(box.maxX, y, z), color, width);
            }
            for (double x : xs) {
                edge(new Vec3(x, y, box.minZ), new Vec3(x, y, box.maxZ), color, width);
            }
        }
    }

    private static void edge(Vec3 from, Vec3 to, int color, float width) {
        Gizmos.addGizmo(new LineGizmo(from, to, color, width));
    }
}
