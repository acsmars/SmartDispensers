package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.Material;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Llama;
import org.bukkit.entity.Steerable;
import org.bukkit.inventory.ItemStack;

/**
 * Saddles an adult horse, donkey, mule, camel, skeleton or zombie horse, pig or strider.
 * (The old version cast every candidate to Horse, so a skeleton horse crashed it, and pigs and
 * striders were never saddled.)
 */
public class EquipSaddle implements Interaction {

    private static final double RANGE = 1.0;

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        if (item.getType() != Material.SADDLE) return false;

        for (Entity entity : ctx.entitiesInFront(RANGE, EquipSaddle::canBeSaddled)) {
            if (entity instanceof AbstractHorse horse) {
                horse.getInventory().setSaddle(item.asOne());
            } else if (entity instanceof Steerable steerable) {
                steerable.setSaddle(true);
            } else {
                continue;
            }
            ctx.consumeOne(slot);
            return true;
        }
        return false;
    }

    private static boolean canBeSaddled(Entity entity) {
        if (entity instanceof Ageable ageable && !ageable.isAdult()) return false;
        if (entity instanceof Llama) return false; // llamas take carpets, not saddles
        if (entity instanceof AbstractHorse horse) return horse.getInventory().getSaddle() == null;
        return entity instanceof Steerable steerable && !steerable.hasSaddle();
    }
}
