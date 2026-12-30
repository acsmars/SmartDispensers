package com.acsmars.smartdispensers.link;

import com.acsmars.smartdispensers.DispenseContext;
import com.acsmars.smartdispensers.Keys;
import org.bukkit.Material;
import org.bukkit.block.Dispenser;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Dispensers linked to an EchoVault network. The link is the network's UUID in the dispenser's
 * persistent data, so it lives and dies with the block. Output goes to the network first
 * ({@link #store}); plain stackable items the dispenser uses up (seeds, food, buckets) are refilled
 * from it: low stacks are topped up after each action, and the items it is meant to hold (those in it
 * when it was linked, plus any that ran out since; {@link Keys#REFILL}) are put back when they run
 * out completely, as soon as the network has some.
 * Without EchoVault (or with linking off) {@link #active()} is false and nothing here runs.
 */
public final class Links {
    private static NetworkBridge bridge;
    private static boolean refill = true;

    private Links() {
    }

    public static void install(NetworkBridge networkBridge, boolean refillFromNetwork) {
        bridge = networkBridge;
        refill = refillFromNetwork;
    }

    public static boolean active() {
        return bridge != null;
    }

    public static NetworkBridge bridge() {
        return bridge;
    }

    public static UUID networkOf(Dispenser state) {
        String s = state.getPersistentDataContainer().get(Keys.NETWORK, PersistentDataType.STRING);
        if (s == null) return null;
        try {
            return UUID.fromString(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Links (or, with null, unlinks) a dispenser. Linking remembers the plain stackable items in it
     * right now (seeds, food, buckets) as the ones to keep stocked, so they come back even if they run
     * out completely. Unlinking forgets them.
     */
    public static void setNetwork(Dispenser state, UUID network) {
        PersistentDataContainer pdc = state.getPersistentDataContainer();
        if (network == null) {
            pdc.remove(Keys.NETWORK);
            pdc.remove(Keys.REFILL);
            return;
        }
        pdc.set(Keys.NETWORK, PersistentDataType.STRING, network.toString());
        List<String> stock = new ArrayList<>();
        for (ItemStack stack : state.getInventory().getContents()) {
            if (!refillable(stack)) continue;
            String key = stack.getType().getKey().toString();
            if (!stock.contains(key)) stock.add(key);
        }
        if (stock.isEmpty()) pdc.remove(Keys.REFILL);
        else pdc.set(Keys.REFILL, PersistentDataType.LIST.strings(), stock);
    }

    public static List<ItemStack> store(DispenseContext ctx, List<ItemStack> items) {
        return bridge == null ? items : bridge.store(ctx.network, items, NetworkBridge.source(ctx.dispenser));
    }

    /** A plain stackable item (no custom data, names, enchantments...): the only kind refilled. */
    static boolean refillable(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getMaxStackSize() > 1 && stack.isSimilar(ItemStack.of(stack.getType()));
    }

    /** Called when the last item of a slot is used up: from now on it's kept stocked. */
    public static void wantRefill(DispenseContext ctx, ItemStack lastOne) {
        if (!refill || !refillable(lastOne)) return;
        List<String> stock = wants(ctx.state);
        String key = lastOne.getType().getKey().toString();
        if (stock.contains(key)) return;
        stock.add(key);
        save(ctx.state, stock);
    }

    private static void save(Dispenser state, List<String> stock) {
        if (stock.isEmpty()) state.getPersistentDataContainer().remove(Keys.REFILL);
        else state.getPersistentDataContainer().set(Keys.REFILL, PersistentDataType.LIST.strings(), stock);
    }

    /**
     * Puts back stocked items that ran out completely, into empty slots, as far as the network has
     * them. (Items still present are handled by {@link #topUp}.)
     */
    public static void refillWanted(DispenseContext ctx) {
        if (!refill || bridge == null) return;
        if (!ctx.state.getPersistentDataContainer().has(Keys.REFILL)) return;
        List<String> stock = wants(ctx.state);
        Inventory inv = ctx.inventory;
        boolean changed = false;
        for (var it = stock.iterator(); it.hasNext(); ) {
            Material material = material(it.next());
            if (material == null) {
                it.remove();
                changed = true;
                continue;
            }
            if (inv.contains(material)) continue;
            int empty = inv.firstEmpty();
            if (empty < 0) break;
            ItemStack got = bridge.take(ctx.network, ItemStack.of(material), material.getMaxStackSize(),
                    NetworkBridge.source(ctx.dispenser));
            if (got != null) inv.setItem(empty, got);
        }
        if (changed) save(ctx.state, stock);
    }

    /** Fills plain stacks that are at half or less back up to a full stack. */
    public static void topUp(DispenseContext ctx) {
        if (!refill || bridge == null) return;
        Inventory inv = ctx.inventory;
        for (int slot = 0; slot < inv.getSize(); slot++) {
            ItemStack stack = inv.getItem(slot);
            if (!refillable(stack)) continue;
            int max = stack.getMaxStackSize();
            if (stack.getAmount() > max / 2) continue;
            ItemStack got = bridge.take(ctx.network, ItemStack.of(stack.getType()), max - stack.getAmount(),
                    NetworkBridge.source(ctx.dispenser));
            if (got == null) continue;
            inv.setItem(slot, stack.asQuantity(stack.getAmount() + got.getAmount()));
        }
        refillWanted(ctx);
    }

    private static List<String> wants(Dispenser state) {
        List<String> list = state.getPersistentDataContainer().get(Keys.REFILL, PersistentDataType.LIST.strings());
        return list == null ? new ArrayList<>() : new ArrayList<>(list);
    }

    /** Stock-list keys are read on every run of a linked dispenser: parse each one once. */
    private static final java.util.Map<String, java.util.Optional<Material>> MATERIALS = new java.util.HashMap<>();

    private static Material material(String key) {
        return MATERIALS.computeIfAbsent(key, k -> {
            Material m = Material.matchMaterial(k);
            return java.util.Optional.ofNullable(m == null || !m.isItem() ? null : m);
        }).orElse(null);
    }
}
