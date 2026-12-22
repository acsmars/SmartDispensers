package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Set;

/**
 * Milks an adult cow, mooshroom or goat into an empty bucket and sends the milk to the output.
 * Each animal can be milked by dispensers once every 15 seconds.
 */
public class MilkCow implements Interaction {

    private static final Set<EntityType> MILKABLE = Set.of(EntityType.COW, EntityType.MOOSHROOM, EntityType.GOAT);
    private static final long COOLDOWN_MILLIS = 15_000L;
    private static final NamespacedKey LAST_MILKED = new NamespacedKey("smartdispensers", "last_milked");

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        if (item.getType() != Material.BUCKET) return false;
        long now = System.currentTimeMillis();

        for (Entity entity : ctx.entitiesInFront(0, e -> MILKABLE.contains(e.getType()))) {
            if (entity instanceof Ageable ageable && !ageable.isAdult()) continue;
            Long last = entity.getPersistentDataContainer().get(LAST_MILKED, PersistentDataType.LONG);
            if (last != null && now < last + COOLDOWN_MILLIS) continue;

            entity.getPersistentDataContainer().set(LAST_MILKED, PersistentDataType.LONG, now);
            ctx.consumeOne(slot);
            ctx.deliver(new ItemStack(Material.MILK_BUCKET));
            return true;
        }
        return false;
    }
}
