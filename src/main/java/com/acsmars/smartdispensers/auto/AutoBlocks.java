package com.acsmars.smartdispensers.auto;

import com.acsmars.smartdispensers.Keys;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Dispenser;
import org.bukkit.persistence.PersistentDataType;

/** The marker on a placed Automatic Dispenser (in its block entity, so it goes with the block). */
public final class AutoBlocks {
    private AutoBlocks() {
    }

    public static boolean isAutomatic(Dispenser state) {
        return state.getPersistentDataContainer().has(Keys.AUTOMATIC, PersistentDataType.BYTE);
    }

    public static boolean isAutomatic(Block block) {
        return block.getType() == Material.DISPENSER && block.getState(false) instanceof Dispenser d && isAutomatic(d);
    }

    /**
     * Marks a dispenser as automatic and names it (unless a player already named it), so its window
     * says what it is. Its contents are untouched.
     */
    public static void mark(Dispenser state) {
        state.getPersistentDataContainer().set(Keys.AUTOMATIC, PersistentDataType.BYTE, (byte) 1);
        if (state.customName() == null) state.customName(AutomaticItem.NAME);
        state.update(true, false);
    }
}
