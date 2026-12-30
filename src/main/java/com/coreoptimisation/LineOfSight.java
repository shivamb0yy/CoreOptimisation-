package com.coreoptimisation;

/** Camera se target box tak ray bhejta hai. Minecraft par depend nahi karta. */
public final class LineOfSight {
    @FunctionalInterface
    public interface Solid {
        boolean at(int x, int y, int z);
    }

    private static final double INSET = 0.02;

    /** true agar box ke 15 points me se koi ek bhi camera ko dikh sakta hai. */
    public static boolean canSee(Solid solid, double cx, double cy, double cz,
                                 double minX, double minY, double minZ,
                                 double maxX, double maxY, double maxZ) {
        double[] xs = {(minX + maxX) / 2, minX + INSET, maxX - INSET};
        double[] ys = {(minY + maxY) / 2, minY + INSET, maxY - INSET};
        double[] zs = {(minZ + maxZ) / 2, minZ + INSET, maxZ - INSET};

        // Target ke apne blocks usko chhupa nahi sakte
        int x0 = floor(minX + INSET), x1 = floor(maxX - INSET);
        int y0 = floor(minY + INSET), y1 = floor(maxY - INSET);
        int z0 = floor(minZ + INSET), z1 = floor(maxZ - INSET);
        Solid blockers = (x, y, z) ->
                !(x >= x0 && x <= x1 && y >= y0 && y <= y1 && z >= z0 && z <= z1) && solid.at(x, y, z);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 3; k++) {
                    int offCentre = (i > 0 ? 1 : 0) + (j > 0 ? 1 : 0) + (k > 0 ? 1 : 0);
                    if (offCentre == 2) continue; // centre, 6 faces, 8 corners
                    if (clear(blockers, cx, cy, cz, xs[i], ys[j], zs[k])) return true;
                }
            }
        }
        return false;
    }

    /** Voxel traversal (DDA): raaste ka har block check karta hai. */
    static boolean clear(Solid solid, double sx, double sy, double sz, double ex, double ey, double ez) {
        int x = floor(sx), y = floor(sy), z = floor(sz);
        int endX = floor(ex), endY = floor(ey), endZ = floor(ez);
        double dx = ex - sx, dy = ey - sy, dz = ez - sz;
        int stepX = (int) Math.signum(dx), stepY = (int) Math.signum(dy), stepZ = (int) Math.signum(dz);
        double deltaX = stepX == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dx);
        double deltaY = stepY == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dy);
        double deltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dz);
        double nextX = stepX == 0 ? Double.POSITIVE_INFINITY : (stepX > 0 ? x + 1 - sx : sx - x) * deltaX;
        double nextY = stepY == 0 ? Double.POSITIVE_INFINITY : (stepY > 0 ? y + 1 - sy : sy - y) * deltaY;
        double nextZ = stepZ == 0 ? Double.POSITIVE_INFINITY : (stepZ > 0 ? z + 1 - sz : sz - z) * deltaZ;

        int steps = Math.abs(endX - x) + Math.abs(endY - y) + Math.abs(endZ - z);
        for (int i = 0; i < steps; i++) {
            if (nextX <= nextY && nextX <= nextZ) { x += stepX; nextX += deltaX; }
            else if (nextY <= nextZ) { y += stepY; nextY += deltaY; }
            else { z += stepZ; nextZ += deltaZ; }
            if (solid.at(x, y, z)) return false;
        }
        return true;
    }

    private static int floor(double v) {
        return (int) Math.floor(v);
    }
}
