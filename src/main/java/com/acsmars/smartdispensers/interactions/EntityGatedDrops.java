package com.acsmars.smartdispensers.interactions;

import org.bukkit.Material;

/**
 * Drops for the vanilla blocks whose loot table only pays out when an entity breaks them (an
 * {@code entity_properties} condition on "this"): snow layers and chorus flowers. A dispenser isn't
 * an entity, so {@code getDrops} is empty for these; this mirrors their 26.3 loot tables instead.
 * Pure, so it is unit tested.
 */
final class EntityGatedDrops {
    record Drop(Material type, int amount) {
    }

    private EntityGatedDrops() {
    }

    static boolean handles(Material block) {
        return block == Material.SNOW || block == Material.CHORUS_FLOWER;
    }

    /**
     * @param layers snow layers (1–8), ignored for other blocks
     * @return the drop, or null if this block isn't one of them
     */
    static Drop of(Material block, int layers, boolean silkTouch) {
        if (block == Material.CHORUS_FLOWER) return new Drop(Material.CHORUS_FLOWER, 1);
        if (block != Material.SNOW) return null;
        int n = Math.clamp(layers, 1, 8);
        if (!silkTouch) return new Drop(Material.SNOWBALL, n);
        return n == 8 ? new Drop(Material.SNOW_BLOCK, 1) : new Drop(Material.SNOW, n);
    }
}
