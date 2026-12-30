package com.acsmars.smartdispensers;

import org.bukkit.NamespacedKey;

/** Persistent-data keys, on items and on dispenser block entities. */
public final class Keys {
    /** Byte 1 on the Automatic Dispenser item and on placed Automatic Dispensers. */
    public static final NamespacedKey AUTOMATIC = new NamespacedKey("smartdispensers", "automatic");
    /** String UUID of the EchoVault network a dispenser is linked to. */
    public static final NamespacedKey NETWORK = new NamespacedKey("smartdispensers", "network");
    /** Item keys (e.g. minecraft:wheat_seeds) a linked dispenser ran out of and refills when it can. */
    public static final NamespacedKey REFILL = new NamespacedKey("smartdispensers", "refill");
    /** The Automatic Dispenser recipe. */
    public static final NamespacedKey RECIPE = new NamespacedKey("smartdispensers", "automatic_dispenser");

    private Keys() {
    }
}
