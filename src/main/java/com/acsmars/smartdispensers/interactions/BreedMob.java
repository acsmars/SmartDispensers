package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Tameable;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Feeds adult animals around the space in front their breeding food and puts them in love mode.
 * Up to two animals of the same kind are fed per activation, one item each, so a single pulse is
 * enough to breed a pair. Animals already in love are skipped, so an animal that is waiting for a
 * partner only needs the partner fed.
 */
public class BreedMob implements Interaction {

    private static final int LOVE_TICKS = 600;
    private static final int PER_ACTIVATION = 2;

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        List<Animals> fed = new ArrayList<>();
        for (Entity entity : ctx.entitiesInFront(1, e -> e instanceof Animals)) {
            Animals animal = (Animals) entity;
            if (!animal.canBreed() || animal.getLoveModeTicks() > 0 || !animal.isBreedItem(item)) continue;
            // Wolves, cats and the like only breed once tamed (vanilla rule).
            if (animal instanceof Tameable tameable && !tameable.isTamed()) continue;
            if (!fed.isEmpty() && animal.getType() != fed.getFirst().getType()) continue;

            ItemStack left = ctx.inventory.getItem(slot);
            if (left == null || left.isEmpty()) break;
            animal.setLoveModeTicks(LOVE_TICKS);
            ctx.consumeOne(slot);
            fed.add(animal);
            if (fed.size() == PER_ACTIVATION) break;
        }
        return !fed.isEmpty();
    }
}
