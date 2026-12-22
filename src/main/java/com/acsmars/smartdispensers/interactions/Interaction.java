package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.inventory.ItemStack;

public interface Interaction {
    /**
     * Tries to act with the item in {@code slot}. Returns true if something was done; the
     * dispenser then doesn't fire. Implementations change the dispenser's slots through
     * {@link DispenseContext#consumeOne} and {@link DispenseContext#wear}.
     */
    boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type);
}
