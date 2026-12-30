package com.acsmars.smartdispensers;

import com.acsmars.smartdispensers.interactions.InteractionType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;

import java.util.*;
import java.util.logging.Logger;

/** Parsed, immutable view of config.yml. */
public final class Settings {

    private final Map<Material, List<InteractionType>> interactions;
    private final Set<Material> nonPlaceable;
    private final boolean toolsWearOut;
    private final boolean mendingNeverWears;
    private final Map<InteractionType, Boolean> wearOverrides;
    private final Set<EntityType> neverAttack;
    private final boolean skipTamed;
    private final boolean skipNameTagged;
    private final boolean creditNearestPlayer;
    private final double creditRadius;
    private final boolean lootingFromDispenser;
    private final boolean breakContainers;
    private final Set<Material> neverBreak;
    private final Auto auto;
    private final boolean linkEnabled;
    private final boolean linkRefill;

    /** Automatic Dispenser settings. */
    private record Auto(boolean recipe, int minTicks, int maxTicks, int maxRuns, long budgetMicros) {
    }

    private Settings(Map<Material, List<InteractionType>> interactions, Set<Material> nonPlaceable,
                     boolean toolsWearOut, boolean mendingNeverWears, Map<InteractionType, Boolean> wearOverrides,
                     Set<EntityType> neverAttack, boolean skipTamed, boolean skipNameTagged,
                     boolean creditNearestPlayer, double creditRadius, boolean lootingFromDispenser,
                     boolean breakContainers, Set<Material> neverBreak, Auto auto, boolean linkEnabled,
                     boolean linkRefill) {
        this.interactions = interactions;
        this.nonPlaceable = nonPlaceable;
        this.toolsWearOut = toolsWearOut;
        this.mendingNeverWears = mendingNeverWears;
        this.wearOverrides = wearOverrides;
        this.neverAttack = neverAttack;
        this.skipTamed = skipTamed;
        this.skipNameTagged = skipNameTagged;
        this.creditNearestPlayer = creditNearestPlayer;
        this.creditRadius = creditRadius;
        this.lootingFromDispenser = lootingFromDispenser;
        this.breakContainers = breakContainers;
        this.neverBreak = neverBreak;
        this.auto = auto;
        this.linkEnabled = linkEnabled;
        this.linkRefill = linkRefill;
    }

    /** Whether the Automatic Dispenser recipe (dispenser + clock) is registered. */
    public boolean autoRecipe() {
        return auto.recipe();
    }

    /** Ticks between runs of an Automatic Dispenser that just did something. */
    public int autoMinTicks() {
        return auto.minTicks();
    }

    /** Ticks between runs of an idle Automatic Dispenser (the interval doubles up to this). */
    public int autoMaxTicks() {
        return auto.maxTicks();
    }

    public int autoMaxRuns() {
        return auto.maxRuns();
    }

    public long autoBudgetMicros() {
        return auto.budgetMicros();
    }

    /** Whether dispensers can be linked to EchoVault networks (needs EchoVault). */
    public boolean linkEnabled() {
        return linkEnabled;
    }

    /** Whether linked dispensers refill their consumables from the network. */
    public boolean linkRefill() {
        return linkRefill;
    }

    /** The interactions configured for an item, in order; empty if none. Never modify the result. */
    public List<InteractionType> interactionsFor(Material material) {
        return interactions.getOrDefault(material, List.of());
    }

    public boolean isNonPlaceable(Material material) {
        return nonPlaceable.contains(material);
    }

    /** Whether tools used by this interaction lose durability. */
    public boolean wears(InteractionType type) {
        return wearOverrides.getOrDefault(type, toolsWearOut);
    }

    /** Whether dispenser tools wear out at all (before per-interaction overrides). */
    public boolean toolsWearOut() {
        return toolsWearOut;
    }

    /** Whether tools with Mending are exempt from wear (Mending can't repair inside a dispenser). */
    public boolean mendingNeverWears() {
        return mendingNeverWears;
    }

    public boolean neverAttacks(EntityType type) {
        return neverAttack.contains(type);
    }

    public boolean skipTamed() {
        return skipTamed;
    }

    public boolean skipNameTagged() {
        return skipNameTagged;
    }

    public boolean creditNearestPlayer() {
        return creditNearestPlayer;
    }

    public double creditRadius() {
        return creditRadius;
    }

    /** Whether kills use the dispenser weapon's Looting rather than the credited player's held item. */
    public boolean lootingFromDispenser() {
        return lootingFromDispenser;
    }

    public boolean breakContainers() {
        return breakContainers;
    }

    public boolean neverBreaks(Material material) {
        return neverBreak.contains(material);
    }

    public int itemCount() {
        return interactions.size();
    }

    public static Settings load(FileConfiguration config, Logger log) {
        // Interactions: a list of single-entry maps. Repeated items are merged in order
        // (a plain map.put used to make the last entry win).
        Map<Material, List<InteractionType>> interactions = new LinkedHashMap<>();
        for (Map<?, ?> entry : config.getMapList("interactions")) {
            for (Map.Entry<?, ?> e : entry.entrySet()) {
                Material material = Material.matchMaterial(String.valueOf(e.getKey()));
                if (material == null || !material.isItem()) {
                    log.warning("Unknown item in interactions: " + e.getKey());
                    continue;
                }
                List<InteractionType> list = interactions.computeIfAbsent(material, m -> new ArrayList<>());
                for (Object name : asList(e.getValue())) {
                    Optional<InteractionType> type = InteractionType.fromName(String.valueOf(name));
                    if (type.isEmpty()) {
                        log.warning("Unknown interaction '" + name + "' for " + e.getKey());
                    } else if (!list.contains(type.get())) {
                        list.add(type.get());
                    }
                }
            }
        }
        Map<Material, List<InteractionType>> frozen = new LinkedHashMap<>();
        interactions.forEach((m, l) -> frozen.put(m, List.copyOf(l)));

        Set<Material> nonPlaceable = materials(config.getStringList("nonplaceable"), "nonplaceable", log);

        boolean toolsWearOut = config.getBoolean("durability.tools-wear-out", true);
        Map<InteractionType, Boolean> overrides = new EnumMap<>(InteractionType.class);
        ConfigurationSection section = config.getConfigurationSection("durability.overrides");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                Optional<InteractionType> type = InteractionType.fromName(key);
                if (type.isEmpty()) log.warning("Unknown interaction in durability.overrides: " + key);
                else overrides.put(type.get(), section.getBoolean(key));
            }
        }

        Set<EntityType> neverAttack = new HashSet<>();
        for (String name : config.getStringList("attack.never-attack")) {
            NamespacedKey key = NamespacedKey.fromString(name.trim().toLowerCase(Locale.ROOT));
            EntityType type = key == null ? null : Registry.ENTITY_TYPE.get(key);
            if (type == null) log.warning("Unknown entity type in attack.never-attack: " + name);
            else neverAttack.add(type);
        }

        Set<Material> neverBreak = materials(config.getStringList("break.never-break"), "break.never-break", log);

        boolean mendingNeverWears = config.getBoolean("durability.mending-never-wears", true);

        return new Settings(Collections.unmodifiableMap(frozen), nonPlaceable, toolsWearOut, mendingNeverWears, overrides,
                Set.copyOf(neverAttack),
                config.getBoolean("attack.skip-tamed", true),
                config.getBoolean("attack.skip-name-tagged", true),
                config.getBoolean("attack.credit-nearest-player", true),
                Math.max(0, config.getDouble("attack.credit-radius", 20)),
                config.getBoolean("attack.looting-from-dispenser", true),
                config.getBoolean("break.allow-containers", false),
                neverBreak,
                autoSettings(config),
                config.getBoolean("echovault.link", true),
                config.getBoolean("echovault.refill", true));
    }

    private static Auto autoSettings(FileConfiguration config) {
        int min = Math.max(1, config.getInt("automatic.min-interval-ticks", 20));
        int max = Math.max(min, config.getInt("automatic.max-interval-ticks", 600));
        return new Auto(config.getBoolean("automatic.recipe", true), min, max,
                Math.max(1, config.getInt("automatic.max-runs-per-tick", 64)),
                Math.max(0, config.getLong("automatic.budget-micros", 300)));
    }

    private static List<?> asList(Object value) {
        return value instanceof List<?> list ? list : List.of(value);
    }

    private static Set<Material> materials(List<String> names, String path, Logger log) {
        Set<Material> set = EnumSet.noneOf(Material.class);
        for (String name : names) {
            Material material = Material.matchMaterial(name);
            if (material == null) log.warning("Unknown material in " + path + ": " + name);
            else set.add(material);
        }
        return Collections.unmodifiableSet(set);
    }
}
