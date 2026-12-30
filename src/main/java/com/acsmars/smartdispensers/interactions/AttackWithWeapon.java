package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.DispenseContext;
import com.acsmars.smartdispensers.DropCapture;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.Weapon;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Tag;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.BoundingBox;

import java.util.Comparator;
import java.util.List;

/**
 * Hits mobs in front with the weapon. Damage comes from the item's own attack-damage attribute
 * (so copper, spears and the mace work) plus Sharpness, Smite, Bane of Arthropods and Impaling;
 * Fire Aspect sets the target on fire. Up to 16 mobs are hit per activation. Item drops of mobs
 * killed go to the output container (XP still drops as orbs).
 * With attack.looting-from-dispenser, Looting comes from the dispenser's weapon: vanilla reads
 * Looting from the killer's main hand when it rolls the drops, so the credited player holds a copy
 * of the weapon for the length of the hits and gets their own item back in the same tick. The swap
 * is server-side only ({@link SilentHand}), so their client never sees it.
 * Otherwise Looting comes from whatever the credited player is holding.
 */
public class AttackWithWeapon implements Interaction {

    private static final int MAX_VICTIMS = 16;

    @Override
    public boolean apply(DispenseContext ctx, int slot, ItemStack item, InteractionType type) {
        double base = baseDamage(item);
        if (base <= 1.0) return false;

        // Sweeping Edge on a sword: a horizontal 3x3 (see SweepArea). The mob nearest the dispenser
        // takes the full hit, the rest vanilla sweep damage.
        int sweep = Tag.ITEMS_SWORDS.isTagged(item.getType()) ? item.getEnchantmentLevel(Enchantment.SWEEPING_EDGE) : 0;
        List<Entity> found;
        if (sweep > 0) {
            Block d = ctx.dispenser;
            int[] a = SweepArea.of(d.getX(), d.getY(), d.getZ(), ctx.facing.getModX(), ctx.facing.getModY(), ctx.facing.getModZ());
            found = ctx.entitiesIn(new BoundingBox(a[0], a[1], a[2], a[3] + 1, a[4] + 1, a[5] + 1),
                    e -> Targets.mayHarm(ctx.settings, e));
        } else {
            found = ctx.entitiesInFront(0, e -> Targets.mayHarm(ctx.settings, e));
        }
        List<LivingEntity> victims = found.stream().map(e -> (LivingEntity) e).limit(MAX_VICTIMS).toList();
        if (victims.isEmpty()) return false;

        Player credit = ctx.settings.creditNearestPlayer() ? nearestPlayer(ctx) : null;
        int fireAspect = item.getEnchantmentLevel(Enchantment.FIRE_ASPECT);
        PlayerInventory hands = credit != null && ctx.settings.lootingFromDispenser() ? credit.getInventory() : null;
        ItemStack held = hands != null ? hands.getItemInMainHand().clone() : null;
        if (hands != null) SilentHand.set(credit, item.clone());
        // Drops of mobs killed by these hits go to the output container, like every other output.
        List<ItemStack> drops;
        try {
            drops = DropCapture.capture(() -> {
                for (int i = 0; i < victims.size(); i++) {
                    LivingEntity victim = victims.get(i);
                    double hit = i == 0 || sweep == 0 ? base : SweepArea.sweepDamage(base, sweep);
                    double damage = hit + enchantmentBonus(item, victim);
                    if (credit != null) victim.damage(damage, credit);
                    else victim.damage(damage);
                    if (fireAspect > 0) victim.setFireTicks(Math.max(victim.getFireTicks(), 80 * fireAspect));
                }
            });
        } finally {
            if (hands != null) SilentHand.set(credit, held);
        }
        ctx.deliver(drops);

        Weapon weapon = item.getData(DataComponentTypes.WEAPON);
        ctx.wear(slot, weapon != null ? weapon.itemDamagePerAttack() : 1, type);
        return true;
    }

    /** 1 (bare hand) plus the item's main-hand attack-damage modifiers. */
    static double baseDamage(ItemStack item) {
        ItemAttributeModifiers modifiers = item.getData(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        if (modifiers == null) return 1.0;
        double damage = 1.0;
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            AttributeModifier modifier = entry.modifier();
            if (entry.attribute() == Attribute.ATTACK_DAMAGE
                    && modifier.getOperation() == AttributeModifier.Operation.ADD_NUMBER
                    && entry.getGroup().test(EquipmentSlot.HAND)) {
                damage += modifier.getAmount();
            }
        }
        return damage;
    }

    static double enchantmentBonus(ItemStack item, LivingEntity victim) {
        double bonus = 0;
        int sharpness = item.getEnchantmentLevel(Enchantment.SHARPNESS);
        if (sharpness > 0) bonus += 0.5 * sharpness + 0.5;
        int smite = item.getEnchantmentLevel(Enchantment.SMITE);
        if (smite > 0 && Tag.ENTITY_TYPES_SENSITIVE_TO_SMITE.isTagged(victim.getType())) bonus += 2.5 * smite;
        int bane = item.getEnchantmentLevel(Enchantment.BANE_OF_ARTHROPODS);
        if (bane > 0 && Tag.ENTITY_TYPES_SENSITIVE_TO_BANE_OF_ARTHROPODS.isTagged(victim.getType())) bonus += 2.5 * bane;
        int impaling = item.getEnchantmentLevel(Enchantment.IMPALING);
        if (impaling > 0 && Tag.ENTITY_TYPES_SENSITIVE_TO_IMPALING.isTagged(victim.getType())) bonus += 2.5 * impaling;
        return bonus;
    }

    private static Player nearestPlayer(DispenseContext ctx) {
        double radius = ctx.settings.creditRadius();
        if (radius <= 0) return null;
        Location center = ctx.targetCenter();
        return ctx.world().getNearbyPlayers(center, radius).stream()
                .filter(p -> p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE)
                .min(Comparator.comparingDouble((Entity p) -> p.getLocation().distanceSquared(center)))
                .orElse(null);
    }
}
