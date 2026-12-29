package com.acsmars.smartdispensers.interactions;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Method;
import java.util.logging.Logger;

/**
 * Sets the item in a player's selected hotbar slot on the server only, without the slot packet
 * Bukkit's {@code setItemInMainHand} sends. Used for the brief Looting swap in
 * {@link AttackWithWeapon}: the weapon goes in and the player's own item comes back within the
 * same tick, so the end-of-tick inventory sync finds nothing changed and the client never sees it
 * (otherwise the held item visibly "bounces" twice per hit).
 *
 * <p>Uses the server's internal inventory by reflection (Paper runs with Mojang names). If that
 * isn't available, falls back to the Bukkit call: Looting still works, just with the bounce.
 */
final class SilentHand {
    private static final Logger LOG = Logger.getLogger("SmartDispensers");
    private static volatile boolean broken;
    private static Method getHandle, getInventory, setItem, asNmsCopy;

    private SilentHand() {
    }

    static void set(Player p, ItemStack item) {
        if (!broken) {
            try {
                Object handle = handle(p);
                Object inv = getInventory.invoke(handle);
                setItem.invoke(inv, p.getInventory().getHeldItemSlot(), asNmsCopy.invoke(null, item));
                return;
            } catch (ReflectiveOperationException | RuntimeException e) {
                broken = true;
                LOG.warning("SmartDispensers: can't swap the held item silently (" + e
                        + "); falling back to the Bukkit API, so held items will bounce during dispenser attacks.");
            }
        }
        p.getInventory().setItemInMainHand(item);
    }

    private static Object handle(Player p) throws ReflectiveOperationException {
        if (getHandle == null) {
            Method gh = p.getClass().getMethod("getHandle");
            Object h = gh.invoke(p);
            Method gi = h.getClass().getMethod("getInventory");
            Object inv = gi.invoke(h);
            Class<?> cis = Class.forName("org.bukkit.craftbukkit.inventory.CraftItemStack");
            Method copy = cis.getMethod("asNMSCopy", ItemStack.class);
            Class<?> nmsStack = copy.getReturnType();
            Method si = inv.getClass().getMethod("setItem", int.class, nmsStack);
            asNmsCopy = copy;
            setItem = si;
            getInventory = gi;
            getHandle = gh;
            return h;
        }
        return getHandle.invoke(p);
    }
}
