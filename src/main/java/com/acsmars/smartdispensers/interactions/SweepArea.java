package com.acsmars.smartdispensers.interactions;

/**
 * The blocks a Sweeping Edge sword in a dispenser hits: a horizontal 3×3 at the dispenser's height.
 * Facing sideways it runs from the block in front to three blocks out (centred two in front);
 * facing up or down it is centred on the block directly above or below. Pure, so it is unit tested.
 *
 * @return {minX, minY, minZ, maxX, maxY, maxZ}, inclusive block coordinates
 */
final class SweepArea {
    private SweepArea() {
    }

    static int[] of(int x, int y, int z, int fx, int fy, int fz) {
        if (fy != 0) {
            int cy = y + fy;
            return new int[]{x - 1, cy, z - 1, x + 1, cy, z + 1};
        }
        int cx = x + 2 * fx, cz = z + 2 * fz;
        return new int[]{cx - 1, y, cz - 1, cx + 1, y, cz + 1};
    }

    /** Vanilla sweep damage: 1 + level/(level+1) of the weapon's base damage (enchantment bonuses added per victim). */
    static double sweepDamage(double base, int level) {
        return 1.0 + base * level / (level + 1.0);
    }
}
