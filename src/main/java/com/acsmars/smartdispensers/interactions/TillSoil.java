package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Tills the block in front, or the block below the empty space in front, like a hoe: grass, dirt
 * and paths become farmland, coarse dirt becomes dirt, and rooted dirt becomes dirt and drops
 * hanging roots. As in vanilla, the space above must be empty (the dispenser itself counts as
 * empty, so a dispenser facing down onto dirt works).
 */
public class TillSoil implements Interaction {

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        if (!Tag.ITEMS_HOES.isTagged(item.getType())) return false;

        for (Block block : List.of(ctx.target, ctx.target.getRelative(BlockFace.DOWN))) {
            if (block.equals(ctx.dispenser)) continue;
            Block above = block.getRelative(BlockFace.UP);
            if (!above.isEmpty() && !above.equals(ctx.dispenser)) continue;

            Material result = switch (block.getType()) {
                case GRASS_BLOCK, DIRT, DIRT_PATH -> Material.FARMLAND;
                case COARSE_DIRT, ROOTED_DIRT -> Material.DIRT;
                default -> null;
            };
            if (result == null) continue;

            boolean rooted = block.getType() == Material.ROOTED_DIRT;
            block.setType(result);
            if (rooted) ctx.deliver(new ItemStack(Material.HANGING_ROOTS));
            ctx.world().playSound(block.getLocation().add(0.5, 1, 0.5), Sound.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1f, 1f);
            ctx.wear(slot, 1, type);
            return true;
        }
        return false;
    }
}
