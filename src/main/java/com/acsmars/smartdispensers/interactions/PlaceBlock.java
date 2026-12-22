package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Bed;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

/**
 * Places a plain block item in the empty or liquid space in front of the dispenser.
 * Never places:
 * - items with any data of their own (shulker box contents, banner patterns, head skins, bees,
 *   names...), which placing by block type would destroy;
 * - blocks that vanilla dispensers already handle (TNT is primed, shulker boxes are placed with
 *   their contents, pumpkins and heads are worn, chests and carpets go on donkeys and llamas);
 * - blocks that couldn't stand there (no floating saplings or torches);
 * - two-block blocks (beds, doors, tall plants), which would be placed as one half and break,
 *   in the case of beds without dropping anything;
 * - blocks listed under nonplaceable.
 */
public class PlaceBlock implements Interaction {

    private static final Set<Material> VANILLA_DISPENSED = Set.of(
            Material.TNT, Material.CARVED_PUMPKIN, Material.CHEST);

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        Material material = item.getType();
        if (!material.isBlock() || ctx.settings.isNonPlaceable(material)) return false;
        if (VANILLA_DISPENSED.contains(material) || Tag.SHULKER_BOXES.isTagged(material)
                || Tag.ITEMS_SKULLS.isTagged(material) || Tag.WOOL_CARPETS.isTagged(material)) return false;
        if (!item.isSimilar(new ItemStack(material))) return false;

        Block target = ctx.target;
        if (!target.isEmpty() && !target.isLiquid()) return false;

        BlockData data = material.createBlockData();
        if (isTwoBlock(data) || !data.isSupported(target)) return false;

        target.setBlockData(data, true);
        ctx.consumeOne(slot);
        return true;
    }

    private static boolean isTwoBlock(BlockData data) {
        if (data instanceof Bed) return true;
        // Stairs and trapdoors use Bisected for their top/bottom half but are single blocks.
        return data instanceof Bisected && !(data instanceof Stairs) && !(data instanceof TrapDoor);
    }
}
