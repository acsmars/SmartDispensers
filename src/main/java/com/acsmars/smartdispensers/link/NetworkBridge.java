package com.acsmars.smartdispensers.link;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;

/** What SmartDispensers needs from EchoVault. Only {@link EchoVaultLink} knows EchoVault's types. */
public interface NetworkBridge {
    /** Stores items; returns what wasn't stored. */
    List<ItemStack> store(UUID network, List<ItemStack> items, String source);

    /** Takes up to {@code amount} items exactly like {@code like}; null if none. */
    ItemStack take(UUID network, ItemStack like, int amount, String source);

    /** Pick block from the player's networks; true if something was picked. */
    boolean pick(Player player, ItemStack wanted, int targetSlot);

    /** A short description of where a dispenser is, for EchoVault's journal. */
    static String source(Block block) {
        return "smartdispensers@" + block.getWorld().getName() + "," + block.getX() + "," + block.getY() + "," + block.getZ();
    }
}
