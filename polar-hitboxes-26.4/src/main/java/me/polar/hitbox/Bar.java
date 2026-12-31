package me.polar.hitbox;

import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public record Bar(AABB box, double height, boolean back) {
    private static final int SEGMENTS = 10;

    public static List<Bar> edges(AABB outer, double t, boolean segmented) {
        List<Bar> bars = new ArrayList<>();
        int segments = segmented ? SEGMENTS : 1;
        double step = outer.getYsize() / segments;

        for (boolean right : new boolean[]{false, true}) {
            for (boolean far : new boolean[]{false, true}) {
                double x = right ? outer.maxX - t : outer.minX;
                double z = far ? outer.minZ : outer.maxZ - t;
                for (int i = 0; i < segments; i++) {
                    double y = outer.minY + i * step;
                    bars.add(new Bar(new AABB(x, y, z, x + t, y + step, z + t),
                            (i + 0.5) / segments, right && far));
                }
            }
        }

        for (boolean top : new boolean[]{false, true}) {
            double y = top ? outer.maxY - t : outer.minY;
            double height = top ? 1 : 0;
            for (boolean far : new boolean[]{false, true}) {
                double z = far ? outer.minZ : outer.maxZ - t;
                bars.add(new Bar(new AABB(outer.minX + t, y, z, outer.maxX - t, y + t, z + t),
                        height, far && !top));
            }
            for (boolean right : new boolean[]{false, true}) {
                double x = right ? outer.maxX - t : outer.minX;
                bars.add(new Bar(new AABB(x, y, outer.minZ + t, x + t, y + t, outer.maxZ - t),
                        height, right && !top));
            }
        }
        return bars;
    }
}
