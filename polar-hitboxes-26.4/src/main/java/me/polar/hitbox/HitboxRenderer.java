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
    private static final double BLOCKS_PER_WIDTH = 0.004;
    private static final double THINNEST = 1.3;

    private HitboxRenderer() {
    }

    public static void render() {
        HitboxConfig config = HitboxConfig.get();
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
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
            boolean lookShown = config.showDirection && !own;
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
                float width = (float) Math.clamp(
                        config.direction.width() * BLOCKS_PER_WIDTH / pixelSize(start), 1.0, 14.0);
                if (config.arrowHead) {
                    Gizmos.addGizmo(new ArrowGizmo(start, end, color, width));
                } else {
                    Gizmos.addGizmo(new LineGizmo(start, end, color, width));
                }
            }
        }
    }

    private static void box(AABB box, HitboxConfig.Line line) {
        double thickness = Math.min(line.width() * BLOCKS_PER_WIDTH, box.getXsize() / 6);
        double pixel = pixelSize(box.getCenter());
        boolean flows = line.effect().flows();
        int segments = flows ? (int) Math.clamp(160 / Math.max(pixel * 400, 1), 24, 96) : 1;
        boolean solid = thickness / pixel >= THINNEST;

        if (!solid && !flows) {
            Gizmos.addGizmo(new CuboidGizmo(box, GizmoStyle.stroke(line.argb(0.5), (float) THINNEST), false));
            return;
        }

        double half = solid ? thickness / 2 : 0;
        for (int a = 0; a < 8; a++) {
            if (solid) {
                cube(corner(box, a), corner(box, a), half, line.argb((a & 2) >> 1));
            }

            for (int bit = 1; bit < 8; bit <<= 1) {
                if ((a & bit) != 0) {
                    continue;
                }
                Vec3 from = corner(box, a);
                Vec3 to = corner(box, a | bit);
                Vec3 direction = to.subtract(from).normalize();
                from = from.add(direction.scale(half));
                to = to.subtract(direction.scale(half));

                boolean vertical = bit == 2;
                int parts = vertical ? segments : 1;
                Vec3 step = to.subtract(from).scale(1.0 / parts);
                for (int i = 0; i < parts; i++) {
                    int color = line.argb(vertical ? (i + 0.5) / parts : (a & 2) >> 1);
                    Vec3 start = from.add(step.scale(i));
                    Vec3 end = from.add(step.scale(i + 1));

                    if (!solid) {
                        Gizmos.addGizmo(new LineGizmo(start, end, color, (float) THINNEST));
                    } else if (bit == 1) {
                        solid(new AABB(start.x, start.y - half, start.z - half, end.x, end.y + half, end.z + half),
                                color);
                    } else if (bit == 2) {
                        solid(new AABB(start.x - half, start.y, start.z - half, end.x + half, end.y, end.z + half),
                                color);
                    } else {
                        solid(new AABB(start.x - half, start.y - half, start.z, end.x + half, end.y + half, end.z),
                                color);
                    }
                }
            }
        }
    }

    private static void cube(Vec3 from, Vec3 to, double half, int color) {
        solid(new AABB(from.x - half, from.y - half, from.z - half, to.x + half, to.y + half, to.z + half), color);
    }

    private static void solid(AABB part, int color) {
        Gizmos.addGizmo(new CuboidGizmo(part, GizmoStyle.fill(color), false));
    }

    private static Vec3 corner(AABB box, int index) {
        return new Vec3(
                (index & 1) == 0 ? box.minX : box.maxX,
                (index & 2) == 0 ? box.minY : box.maxY,
                (index & 4) == 0 ? box.minZ : box.maxZ);
    }

    private static double pixelSize(Vec3 point) {
        Minecraft client = Minecraft.getInstance();
        float partialTick = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 camera = client.getCameraEntity().getEyePosition(partialTick);
        if (!client.options.getCameraType().isFirstPerson()) {
            camera = camera.subtract(client.getCameraEntity().getViewVector(partialTick).scale(4));
        }
        double distance = Math.max(0.5, camera.distanceTo(point));
        return 2 * Math.tan(Math.toRadians(client.options.fov().get()) / 2) * distance
                / client.getWindow().getHeight();
    }
}
