package com.acsmars.smartdispensers.interactions;

import org.bukkit.entity.EntityType;

import java.util.Optional;

public enum InteractionType {
    ATTACK_WITH_WEAPON("attackwithweapon", true, new AttackWithWeapon()),
    BREAK_WITH_TOOL("breakwithtool", true, new BreakWithTool()),
    BREED_MOB("breedmob", true, new BreedMob()),
    CHARGE_CREEPER("chargecreeper", false, new ChargeCreeper()),
    COLLECT_FLUID("collectfluid", true, new CollectFluid()),
    EQUIP_SADDLE("equipsaddle", true, new EquipSaddle()),
    IGNITE_MOB("ignitemob", false, new IgniteMob()),
    MILK_COW("milkcow", true, new MilkCow()),
    PLACE_BLOCK("placeblock", false, new PlaceBlock()),
    PLANT_CROP("plantcrop", true, new PlantCrop()),
    SHEAR_SHEEP("shearsheep", false, new ShearMob(EntityType.SHEEP)),
    SHEAR_MOOSHROOM("shearmooshroom", false, new ShearMob(EntityType.MOOSHROOM)),
    TILL_SOIL("tillsoil", true, new TillSoil());

    private final String configName;
    private final boolean keepsItem;
    private final Interaction interaction;

    InteractionType(String configName, boolean keepsItem, Interaction interaction) {
        this.configName = configName;
        this.keepsItem = keepsItem;
        this.interaction = interaction;
    }

    public String configName() {
        return configName;
    }

    /**
     * True if an item using this interaction should stay in the dispenser when nothing applies.
     * False if the item has a vanilla dispenser behaviour worth falling back to.
     */
    public boolean keepsItem() {
        return keepsItem;
    }

    public Interaction interaction() {
        return interaction;
    }

    public static Optional<InteractionType> fromName(String name) {
        for (InteractionType type : values()) {
            if (type.configName.equalsIgnoreCase(name.trim())) return Optional.of(type);
        }
        return Optional.empty();
    }
}
