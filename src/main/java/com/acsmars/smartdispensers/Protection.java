package com.acsmars.smartdispensers;

import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.persistence.PersistentDataType;

/** Blocks that tools in dispensers must not break. */
public final class Protection {

    /**
     * EchoVault keeps the positions of its devices in each chunk's persistent data under this key,
     * packed as {@code y << 16 | kind << 8 | (x & 15) << 4 | (z & 15)} (see EchoVault's
     * ChunkEntries). Reading it directly avoids a hard dependency on EchoVault.
     */
    private static final NamespacedKey ECHOVAULT_DEVICES = new NamespacedKey("echovault", "devices");

    private Protection() {
    }

    public static boolean isProtected(Settings settings, Block block) {
        if (settings.neverBreaks(block.getType())) return true;
        if (!settings.breakContainers() && block.getState(false) instanceof Container) return true;
        return isEchoVaultDevice(block);
    }

    static boolean isEchoVaultDevice(Block block) {
        if (!block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)) return true;
        Chunk chunk = block.getChunk();
        long[] packed = chunk.getPersistentDataContainer().get(ECHOVAULT_DEVICES, PersistentDataType.LONG_ARRAY);
        if (packed == null) return false;
        int x = block.getX() & 15;
        int z = block.getZ() & 15;
        int y = block.getY();
        for (long v : packed) {
            if ((int) ((v >>> 4) & 0xF) == x && (int) (v & 0xF) == z && (int) (v >>> 16) == y) return true;
        }
        return false;
    }
}
