package com.acsmars.smartdispensers.interactions;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityGatedDropsTest {
    @Test
    void snowLayersGiveOneSnowballEach() {
        assertEquals(new EntityGatedDrops.Drop(Material.SNOWBALL, 1), EntityGatedDrops.of(Material.SNOW, 1, false));
        assertEquals(new EntityGatedDrops.Drop(Material.SNOWBALL, 8), EntityGatedDrops.of(Material.SNOW, 8, false));
    }

    @Test
    void silkTouchKeepsTheLayers() {
        assertEquals(new EntityGatedDrops.Drop(Material.SNOW, 3), EntityGatedDrops.of(Material.SNOW, 3, true));
        assertEquals(new EntityGatedDrops.Drop(Material.SNOW_BLOCK, 1), EntityGatedDrops.of(Material.SNOW, 8, true));
    }

    @Test
    void chorusFlowerAndOthers() {
        assertEquals(new EntityGatedDrops.Drop(Material.CHORUS_FLOWER, 1), EntityGatedDrops.of(Material.CHORUS_FLOWER, 0, false));
        assertNull(EntityGatedDrops.of(Material.STONE, 0, false));
        assertTrue(EntityGatedDrops.handles(Material.SNOW));
        assertFalse(EntityGatedDrops.handles(Material.SNOW_BLOCK));
    }
}
