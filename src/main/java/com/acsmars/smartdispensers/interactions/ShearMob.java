package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import com.acsmars.smartdispensers.DropCapture;
import io.papermc.paper.entity.Shearable;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Shears a sheep or mooshroom in front using Paper's vanilla shearing, which skips babies and
 * already-sheared sheep, and turns a mooshroom into a cow keeping its name, health and leash.
 * The drops go to the output instead of the ground.
 */
public class ShearMob implements Interaction {

    private final EntityType entityType;

    public ShearMob(EntityType entityType) {
        this.entityType = entityType;
    }

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        if (item.getType() != Material.SHEARS) return false;

        for (Entity entity : ctx.entitiesInFront(0, e -> e.getType() == entityType)) {
            if (!(entity instanceof Shearable shearable) || !shearable.readyToBeSheared()) continue;
            List<ItemStack> drops = DropCapture.capture(shearable::shear);
            ctx.deliver(drops);
            ctx.wear(slot, 1, type);
            return true;
        }
        return false;
    }
}
