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
                    box(entity.getBoundingBox().move(offset), config.items, false);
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
                box(player.getBoundingBox().move(offset), config.box, true);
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

    private static void box(AABB box, HitboxConfig.Line line, boolean dots) {
        float width = line.width();
        boolean flows = line.effect().flows();
        boolean trim = dots && line.opacity < 255 && width > 1.5f;

        if (flows || trim) {
            double distance = Minecraft.getInstance().getCameraEntity().position().distanceTo(box.getCenter());
            int segments = flows ? (int) Math.clamp(480 / Math.max(distance, 1), 24, 128) : 1;
            edges(box, line, width, segments, trim);
        } else {
            Gizmos.addGizmo(new CuboidGizmo(box, GizmoStyle.stroke(line.argb(0.5), width), false));
        }

        if (dots && width > 1.5f) {
            for (int corner = 0; corner < 8; corner++) {
                Gizmos.point(corner(box, corner), line.argb((corner & 2) == 0 ? 0 : 1), width);
            }
        }
    }

    private static Vec3 corner(AABB box, int index) {
        return new Vec3(
                (index & 1) == 0 ? box.minX : box.maxX,
                (index & 2) == 0 ? box.minY : box.maxY,
                (index & 4) == 0 ? box.minZ : box.maxZ);
    }

    private static void edges(AABB box, HitboxConfig.Line line, float width, int segments, boolean trim) {
        for (int a = 0; a < 8; a++) {
            for (int bit = 1; bit < 8; bit <<= 1) {
                if ((a & bit) != 0) {
                    continue;
                }
                Vec3 from = corner(box, a);
                Vec3 to = corner(box, a | bit);

                if (trim) {
                    Vec3 along = to.subtract(from);
                    double length = along.length();
                    Vec3 direction = along.scale(1 / length);
                    Vec3 start = from.add(direction.scale(Math.min(gap(from, direction, width), length / 3)));
                    to = to.subtract(direction.scale(Math.min(gap(to, direction, width), length / 3)));
                    from = start;
                }

                boolean vertical = bit == 2;
                int parts = vertical ? segments : 1;
                Vec3 step = to.subtract(from).scale(1.0 / parts);
                for (int i = 0; i < parts; i++) {
                    double height = vertical ? (i + 0.5) / parts : (a & 2) >> 1;
                    edge(from.add(step.scale(i)), from.add(step.scale(i + 1)), line.argb(height), width);
                }
            }
        }
    }

    private static double gap(Vec3 corner, Vec3 direction, float width) {
        Minecraft client = Minecraft.getInstance();
        float partialTick = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 camera = client.getCameraEntity().getEyePosition(partialTick);
        if (!client.options.getCameraType().isFirstPerson()) {
            camera = camera.subtract(client.getCameraEntity().getViewVector(partialTick).scale(4));
        }

        Vec3 towards = camera.subtract(corner);
        double distance = towards.length();
        double pixel = 2 * Math.tan(Math.toRadians(client.options.fov().get()) / 2) * distance
                / client.getWindow().getHeight();
        double angle = Math.max(0.25, direction.cross(towards.normalize()).length());
        return width / 2 * pixel / angle;
    }

    private static void edge(Vec3 from, Vec3 to, int color, float width) {
        Gizmos.addGizmo(new LineGizmo(from, to, color, width));
    }
}
