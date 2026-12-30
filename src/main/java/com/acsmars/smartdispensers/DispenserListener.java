package com.acsmars.smartdispensers;

import com.acsmars.smartdispensers.interactions.InteractionType;
import com.acsmars.smartdispensers.link.Links;
import io.papermc.paper.event.block.BlockPreDispenseEvent;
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
        DispenseContext ctx = DispenseContext.of(settings, event.getBlock());
        if (ctx == null) return;
        Inventory inventory = ctx.inventory;

        // 1. Any configured item anywhere in the dispenser, slot by slot, interactions in config order.
        if (run(ctx)) {
            event.setCancelled(true);
            return;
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

    /**
     * The smart part of a dispense, shared by redstone pulses and Automatic Dispensers: the first
     * configured interaction that works, slot by slot. A linked dispenser refills from its network
     * first (anything that ran out) and after acting (stacks that got low). True if something was done.
     */
    public static boolean run(DispenseContext ctx) {
        if (ctx.network != null) Links.refillWanted(ctx);
        Inventory inventory = ctx.inventory;
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item == null || item.isEmpty()) continue;
            for (InteractionType type : ctx.settings.interactionsFor(item.getType())) {
                if (type.interaction().apply(ctx, slot, item, type)) {
                    if (ctx.network != null) Links.topUp(ctx);
                    return true;
                }
            }
        }
        return false;
    }
}
