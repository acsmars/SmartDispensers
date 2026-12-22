package com.acsmars.smartdispensers;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects the item drops that vanilla code spawns while an action runs, so they can be routed to
 * the output container instead of the ground. Used around Paper's {@code Shearable#shear()}, which
 * shears exactly like vanilla (readiness, babies, mooshroom-to-cow conversion) but drops its items
 * in the world. Main thread only. If the server doesn't fire the event, items simply drop as usual.
 */
public final class DropCapture implements Listener {

    private static List<ItemStack> active;

    public static List<ItemStack> capture(Runnable action) {
        List<ItemStack> previous = active;
        List<ItemStack> captured = new ArrayList<>();
        active = captured;
        try {
            action.run();
        } finally {
            active = previous;
        }
        return captured;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        if (active == null) return;
        active.add(event.getEntity().getItemStack().clone());
        event.setCancelled(true);
    }
}
