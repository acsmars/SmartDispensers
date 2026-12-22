package com.acsmars.smartdispensers;

import com.acsmars.smartdispensers.interactions.InteractionType;
import io.papermc.paper.event.block.BlockPreDispenseEvent;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Dispenser;
import org.bukkit.block.data.Directional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Handles dispensers through Paper's {@link BlockPreDispenseEvent}, which fires before vanilla takes
 * the item out of its slot. Interactions change the dispenser's slots directly and the event is
 * cancelled, so there is no delayed clean-up (the old BlockDispenseEvent version removed used items
 * two ticks later, which was fragile).
 */
public final class DispenserListener implements Listener {

    private final Settings settings;

    DispenserListener(Settings settings) {
        this.settings = settings;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPreDispense(BlockPreDispenseEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.DISPENSER) return;
        if (!(block.getState(false) instanceof Dispenser dispenser)) return;
        if (!(block.getBlockData() instanceof Directional directional)) return;

        Inventory inventory = dispenser.getInventory();
        DispenseContext ctx = new DispenseContext(settings, block, inventory, directional.getFacing());

        // 1. Any configured item anywhere in the dispenser, slot by slot, interactions in config order.
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item == null || item.isEmpty()) continue;
            for (InteractionType type : settings.interactionsFor(item.getType())) {
                if (type.interaction().apply(ctx, slot, item, type)) {
                    event.setCancelled(true);
                    return;
                }
            }
        }

        // 2. Nothing applied: decide what happens to the item vanilla picked.
        int slot = event.getSlot();
        ItemStack selected = inventory.getItem(slot);
        if (selected == null || selected.isEmpty()) return;
        List<InteractionType> types = settings.interactionsFor(selected.getType());

        if (types.isEmpty()) {
            // Unlisted plain block items are placed in front (vanilla-dispensed blocks are excluded).
            if (InteractionType.PLACE_BLOCK.interaction().apply(ctx, slot, selected, InteractionType.PLACE_BLOCK)) {
                event.setCancelled(true);
            }
            return;
        }

        // Listed items stay in the dispenser, unless one of their interactions has a vanilla
        // dispenser use to fall back to (shears, flint and steel, tridents).
        if (types.stream().allMatch(InteractionType::keepsItem)) {
            event.setCancelled(true);
        }
    }
}
