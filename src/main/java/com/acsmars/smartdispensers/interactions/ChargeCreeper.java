package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Creeper;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/** A Channeling trident turns nearby creepers into charged creepers, with a lightning effect. */
public class ChargeCreeper implements Interaction {

    private static final double RANGE = 1.0;

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        if (item.getType() != Material.TRIDENT || item.getEnchantmentLevel(Enchantment.CHANNELING) <= 0) return false;

        List<Creeper> creepers = ctx.entitiesInFront(RANGE, e -> e instanceof Creeper c && !c.isPowered()).stream()
                .map(e -> (Creeper) e).limit(16).toList();
        if (creepers.isEmpty()) return false;

        for (Creeper creeper : creepers) {
            creeper.getWorld().strikeLightningEffect(creeper.getLocation());
            creeper.setPowered(true);
        }
        ctx.wear(slot, 1, type);
        return true;
    }
}
