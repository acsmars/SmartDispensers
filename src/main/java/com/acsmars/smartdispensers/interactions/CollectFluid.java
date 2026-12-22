package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;
import org.bukkit.inventory.ItemStack;

/**
 * Fills an empty bucket from a fluid source block or a full cauldron and sends it to the output.
 * Only source blocks count (flowing lava used to give unlimited lava buckets), and cauldrons must
 * be full, as in vanilla.
 */
public class CollectFluid implements Interaction {

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        if (item.getType() != Material.BUCKET) return false;
        Block target = ctx.target;

        Material filled;
        Material leaves;
        switch (target.getType()) {
            case WATER -> { filled = Material.WATER_BUCKET; leaves = Material.AIR; }
            case LAVA -> { filled = Material.LAVA_BUCKET; leaves = Material.AIR; }
            case POWDER_SNOW -> { filled = Material.POWDER_SNOW_BUCKET; leaves = Material.AIR; }
            case WATER_CAULDRON -> { filled = Material.WATER_BUCKET; leaves = Material.CAULDRON; }
            case POWDER_SNOW_CAULDRON -> { filled = Material.POWDER_SNOW_BUCKET; leaves = Material.CAULDRON; }
            case LAVA_CAULDRON -> { filled = Material.LAVA_BUCKET; leaves = Material.CAULDRON; }
            default -> { return false; }
        }

        if (target.getBlockData() instanceof Levelled levelled) {
            boolean source = target.getType() == Material.WATER || target.getType() == Material.LAVA;
            boolean full = source ? levelled.getLevel() == 0 : levelled.getLevel() == levelled.getMaximumLevel();
            if (!full) return false;
        }

        target.setType(leaves);
        ctx.consumeOne(slot);
        ctx.deliver(new ItemStack(filled));
        Sound sound = filled == Material.LAVA_BUCKET ? Sound.ITEM_BUCKET_FILL_LAVA
                : filled == Material.POWDER_SNOW_BUCKET ? Sound.ITEM_BUCKET_FILL_POWDER_SNOW : Sound.ITEM_BUCKET_FILL;
        ctx.world().playSound(ctx.targetCenter(), sound, SoundCategory.BLOCKS, 1f, 1f);
        return true;
    }
}
