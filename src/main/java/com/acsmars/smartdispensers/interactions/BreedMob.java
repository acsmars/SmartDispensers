package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Tameable;
import org.bukkit.inventory.ItemStack;

/** Feeds an adult animal its breeding food and puts it in love mode. */
public class BreedMob implements Interaction {

    private static final int LOVE_TICKS = 600;

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        return ctx.entitiesInFront(0, e -> e instanceof Animals).stream()
                .map(e -> (Animals) e)
                .filter(a -> a.canBreed() && a.getLoveModeTicks() == 0 && a.isBreedItem(item))
                // Wolves, cats and the like only breed once tamed (vanilla rule).
                .filter(a -> !(a instanceof Tameable t) || t.isTamed())
                .findFirst()
                .map(animal -> {
                    animal.setLoveModeTicks(LOVE_TICKS);
                    ctx.consumeOne(slot);
                    return true;
                })
                .orElse(false);
    }
}
