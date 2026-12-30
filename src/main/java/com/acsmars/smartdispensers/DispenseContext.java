package com.acsmars.smartdispensers;

import com.acsmars.smartdispensers.interactions.InteractionType;
import com.acsmars.smartdispensers.link.Links;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.block.Dispenser;
import org.bukkit.block.data.Directional;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

/** Everything an interaction needs about one dispenser firing, plus the shared helpers. */
public final class DispenseContext {

    public final Settings settings;
    public final Block dispenser;
    public final Inventory inventory;
    public final BlockFace facing;
    public final Block target;
    /** The block entity (live, not a snapshot): persistent data such as the network link. */
    public final Dispenser state;
    /** The EchoVault network this dispenser is linked to, or null (also null without EchoVault). */
    public final UUID network;

    private DispenseContext(Settings settings, Block dispenser, Dispenser state, BlockFace facing) {
        this.settings = settings;
        this.dispenser = dispenser;
        this.state = state;
        this.inventory = state.getInventory();
        this.facing = facing;
        this.target = dispenser.getRelative(facing);
        this.network = Links.active() ? Links.networkOf(state) : null;
    }

    /** A context for the dispenser at this block, or null if it isn't one. */
    public static DispenseContext of(Settings settings, Block block) {
        if (block.getType() != org.bukkit.Material.DISPENSER) return null;
        if (!(block.getState(false) instanceof Dispenser state)) return null;
        if (!(block.getBlockData() instanceof Directional directional)) return null;
        return new DispenseContext(settings, block, state, directional.getFacing());
    }

    public World world() {
        return dispenser.getWorld();
    }

    public Location targetCenter() {
        return target.getLocation().add(0.5, 0.5, 0.5);
    }

    /**
     * Entities whose hitbox overlaps the block in front of the dispenser, grown by {@code grow}
     * blocks on every side. (The old search was centred on the block's corner, so its reach
     * depended on which way the dispenser faced.)
     */
    public List<Entity> entitiesInFront(double grow, Predicate<Entity> filter) {
        BoundingBox box = BoundingBox.of(target);
        if (grow > 0) box.expand(grow);
        return entitiesIn(box, filter);
    }

    /** Entities whose hitbox overlaps {@code box}, nearest the block in front first. */
    public List<Entity> entitiesIn(BoundingBox box, Predicate<Entity> filter) {
        List<Entity> found = new ArrayList<>(world().getNearbyEntities(box, filter));
        Location center = targetCenter();
        found.sort(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(center)));
        return found;
    }

    /** Takes one item out of a slot. A linked dispenser remembers what ran out, to refill it later. */
    public void consumeOne(int slot) {
        ItemStack stack = inventory.getItem(slot);
        if (stack == null) return;
        int left = stack.getAmount() - 1;
        if (left <= 0) {
            if (network != null) Links.wantRefill(this, stack);
            inventory.setItem(slot, null);
        } else {
            stack.setAmount(left);
            inventory.setItem(slot, stack);
        }
    }

    /**
     * Wears the tool in a slot like vanilla: each point of damage is skipped with chance
     * level/(level+1) for Unbreaking, unbreakable items never wear, and the tool breaks when its
     * damage reaches its maximum. Does nothing if durability is off for this interaction, or for
     * Mending tools when durability.mending-never-wears is on.
     */
    public void wear(int slot, int amount, InteractionType type) {
        if (amount <= 0 || !settings.wears(type)) return;
        ItemStack stack = inventory.getItem(slot);
        if (stack == null || stack.hasData(DataComponentTypes.UNBREAKABLE)) return;
        if (settings.mendingNeverWears() && stack.getEnchantmentLevel(Enchantment.MENDING) > 0) return;
        Integer max = stack.getData(DataComponentTypes.MAX_DAMAGE);
        if (max == null || max <= 0) return;

        int unbreaking = stack.getEnchantmentLevel(Enchantment.UNBREAKING);
        int taken = 0;
        for (int i = 0; i < amount; i++) {
            if (unbreaking <= 0 || ThreadLocalRandom.current().nextInt(unbreaking + 1) == 0) taken++;
        }
        if (taken == 0) return;

        int damage = stack.getDataOrDefault(DataComponentTypes.DAMAGE, 0) + taken;
        if (damage >= max) {
            inventory.setItem(slot, null);
            world().playSound(dispenser.getLocation().add(0.5, 0.5, 0.5), Sound.ENTITY_ITEM_BREAK, SoundCategory.BLOCKS, 0.8f, 1.0f);
        } else {
            stack.setData(DataComponentTypes.DAMAGE, damage);
            inventory.setItem(slot, stack);
        }
    }

    /**
     * Puts output somewhere: the linked EchoVault network first, then a container below the
     * dispenser, then a container below the block in front, then on the ground in front of the
     * dispenser. Nothing is ever lost.
     */
    public void deliver(Collection<ItemStack> items) {
        List<ItemStack> left = new ArrayList<>();
        for (ItemStack item : items) {
            if (item != null && !item.isEmpty()) left.add(item);
        }
        // Linked to an EchoVault network: it gets everything it can take, the rest goes on as usual.
        if (network != null && !left.isEmpty()) left = Links.store(this, left);
        for (Block block : List.of(dispenser.getRelative(BlockFace.DOWN), target.getRelative(BlockFace.DOWN))) {
            if (left.isEmpty()) break;
            if (block.equals(dispenser)) continue;
            if (block.getState(false) instanceof Container container) {
                left = new ArrayList<>(container.getInventory().addItem(left.toArray(new ItemStack[0])).values());
            }
        }
        Location drop = targetCenter();
        for (ItemStack item : left) {
            world().dropItemNaturally(drop, item);
        }
    }

    public void deliver(ItemStack item) {
        deliver(List.of(item));
    }
}
