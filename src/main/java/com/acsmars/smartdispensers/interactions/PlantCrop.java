package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Cocoa;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

import static java.util.Map.entry;

/**
 * Plants a seed, sapling or similar in front of the dispenser: either into the empty space in front
 * (on the block below it) or on top of the block in front. Vanilla's own placement rules decide
 * what may grow where (saplings on dirt, moss or mud; seeds on farmland; nether wart on soul sand).
 * Cocoa beans go on the side of any jungle log or wood, stripped ones included.
 */
public class PlantCrop implements Interaction {

    private static final Map<Material, Material> PLANTS = Map.ofEntries(
            entry(Material.WHEAT_SEEDS, Material.WHEAT),
            entry(Material.PUMPKIN_SEEDS, Material.PUMPKIN_STEM),
            entry(Material.MELON_SEEDS, Material.MELON_STEM),
            entry(Material.BEETROOT_SEEDS, Material.BEETROOTS),
            entry(Material.TORCHFLOWER_SEEDS, Material.TORCHFLOWER_CROP),
            entry(Material.PITCHER_POD, Material.PITCHER_CROP),
            entry(Material.POTATO, Material.POTATOES),
            entry(Material.CARROT, Material.CARROTS),
            entry(Material.NETHER_WART, Material.NETHER_WART),
            entry(Material.SWEET_BERRIES, Material.SWEET_BERRY_BUSH),
            entry(Material.MANGROVE_PROPAGULE, Material.MANGROVE_PROPAGULE),
            entry(Material.COCOA_BEANS, Material.COCOA));

    private static final List<BlockFace> SIDES = List.of(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST);

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        Material plant = plantFor(item.getType());
        if (plant == null) return false;
        boolean planted = plant == Material.COCOA ? plantCocoa(ctx) : plantOnGround(ctx, plant);
        if (planted) ctx.consumeOne(slot);
        return planted;
    }

    private static Material plantFor(Material item) {
        if (Tag.SAPLINGS.isTagged(item)) return item;
        return PLANTS.get(item);
    }

    private static boolean plantOnGround(DispenseContext ctx, Material plant) {
        for (Block space : List.of(ctx.target, ctx.target.getRelative(BlockFace.UP))) {
            if (space.equals(ctx.dispenser) || !space.isEmpty()) continue;
            BlockData data = plant.createBlockData();
            if (data.isSupported(space)) {
                space.setBlockData(data, true);
                return true;
            }
        }
        return false;
    }

    private static boolean plantCocoa(DispenseContext ctx) {
        Block space = ctx.target;
        if (!space.isEmpty()) return false;
        for (BlockFace side : SIDES) {
            if (!Tag.JUNGLE_LOGS.isTagged(space.getRelative(side).getType())) continue;
            Cocoa cocoa = (Cocoa) Material.COCOA.createBlockData();
            cocoa.setFacing(side); // cocoa faces the log it hangs on
            if (cocoa.isSupported(space)) {
                space.setBlockData(cocoa, true);
                return true;
            }
        }
        return false;
    }
}
