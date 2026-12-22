package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.Material;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Flint and steel lights the fuse of a creeper in front, or else sets the nearest other mob on
 * fire. If no mob is there, vanilla takes over (fires, TNT, portals, candles, campfires).
 */
public class IgniteMob implements Interaction {

    private static final int FIRE_TICKS = 80;

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        if (item.getType() != Material.FLINT_AND_STEEL) return false;

        List<Entity> mobs = ctx.entitiesInFront(0, e -> Targets.mayHarm(ctx.settings, e));
        Entity chosen = mobs.stream().filter(e -> e instanceof Creeper c && !c.isIgnited()).findFirst()
                .orElse(mobs.stream().filter(e -> !(e instanceof Creeper)).findFirst().orElse(null));
        if (chosen == null) return false;

        if (chosen instanceof Creeper creeper) {
            creeper.ignite();
        } else {
            chosen.setFireTicks(Math.max(chosen.getFireTicks(), 0) + FIRE_TICKS);
        }
        ctx.wear(slot, 1, type);
        return true;
    }
}
