package com.acsmars.smartdispensers.auto;

import com.acsmars.smartdispensers.Keys;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

/** The Automatic Dispenser item: a dispenser with a marker, a name, a hint and a glint. */
public final class AutomaticItem {
    public static final Component NAME = Component.text("Automatic Dispenser", NamedTextColor.GOLD)
            .decoration(TextDecoration.ITALIC, false);

    private AutomaticItem() {
    }

    public static ItemStack create(int amount) {
        ItemStack item = ItemStack.of(Material.DISPENSER, amount);
        item.setData(DataComponentTypes.ITEM_NAME, NAME);
        item.setData(DataComponentTypes.LORE, ItemLore.lore(List.of(hint("Works on its own: no clock needed."),
                hint("A redstone signal pauses it."))));
        item.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        item.editPersistentDataContainer(pdc -> pdc.set(Keys.AUTOMATIC, PersistentDataType.BYTE, (byte) 1));
        return item;
    }

    public static ItemStack create() {
        return create(1);
    }

    public static boolean is(ItemStack item) {
        return item != null && item.getType() == Material.DISPENSER
                && item.getPersistentDataContainer().has(Keys.AUTOMATIC, PersistentDataType.BYTE);
    }

    private static Component hint(String text) {
        return Component.text(text, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false);
    }
}
