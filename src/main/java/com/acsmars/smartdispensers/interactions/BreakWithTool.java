package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import com.acsmars.smartdispensers.DropCapture;
import com.acsmars.smartdispensers.Protection;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Tool;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.util.TriState;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockType;
import org.bukkit.block.data.Ageable;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

/**
 * Mines the block in front with the tool. The tool must be the right kind for the block (its
 * {@code tool} component speeds up mining it), or the block must break instantly (crops, flowers).
 * Crops are only harvested when fully grown, stems never. Containers, EchoVault devices and the
 * configured never-break blocks are left alone.
 */
public class BreakWithTool implements Interaction {

    private static final Set<Material> NEVER = Set.of(
            Material.MELON_STEM, Material.PUMPKIN_STEM, Material.ATTACHED_MELON_STEM, Material.ATTACHED_PUMPKIN_STEM);

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        Block target = ctx.target;
        if (target.isEmpty() || target.isLiquid() || NEVER.contains(target.getType())) return false;

        Tool tool = item.getData(DataComponentTypes.TOOL);
        if (tool == null) return false;
        BlockType blockType = target.getType().asBlockType();
        if (blockType == null) return false;

        boolean instant = blockType.getHardness() == 0f;
        if (!instant && !speedsUp(tool, blockType)) return false;
        if (isUnripe(target)) return false;
        if (Protection.isProtected(ctx.settings, target)) return false;
        // Snow layers and chorus flowers only drop when an entity breaks them; work those out here.
        EntityGatedDrops.Drop gated = EntityGatedDrops.handles(target.getType())
                ? EntityGatedDrops.of(target.getType(),
                        target.getBlockData() instanceof org.bukkit.block.data.type.Snow snow ? snow.getLayers() : 1,
                        item.containsEnchantment(org.bukkit.enchantments.Enchantment.SILK_TOUCH))
                : null;
        if (gated == null && target.getDrops(item).isEmpty()) return false;

        // Drops go to the output container (below the dispenser, then below the block), else in front.
        java.util.List<ItemStack> drops = new java.util.ArrayList<>(
                DropCapture.capture(() -> target.breakNaturally(item, true, false)));
        if (gated != null) drops.add(ItemStack.of(gated.type(), gated.amount()));
        ctx.deliver(drops);
        if (!instant) ctx.wear(slot, tool.damagePerBlock(), type);
        return true;
    }

    /** Vanilla picks the speed from the first rule that matches the block and sets a speed. */
    static boolean speedsUp(Tool tool, BlockType blockType) {
        TypedKey<BlockType> key = TypedKey.create(RegistryKey.BLOCK, blockType.getKey());
        for (Tool.Rule rule : tool.rules()) {
            if (rule.speed() != null && rule.blocks().contains(key)) {
                return rule.speed() > 1f && rule.correctForDrops() != TriState.FALSE;
            }
        }
        return false;
    }

    private static boolean isUnripe(Block block) {
        Material type = block.getType();
        boolean crop = Tag.CROPS.isTagged(type) || type == Material.COCOA || type == Material.NETHER_WART
                || type == Material.SWEET_BERRY_BUSH;
        return crop && block.getBlockData() instanceof Ageable age && age.getAge() < age.getMaximumAge();
    }
}
