package com.acsmars.smartdispensers.interactions;

import com.acsmars.smartdispensers.Settings;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Tameable;

/** Which mobs attackwithweapon and ignitemob may touch. */
final class Targets {

    private Targets() {
    }

    static boolean mayHarm(Settings settings, Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.isDead()) return false;
        if (settings.neverAttacks(entity.getType())) return false;
        if (settings.skipTamed() && entity instanceof Tameable tameable && tameable.isTamed()) return false;
        if (settings.skipNameTagged() && entity.customName() != null) return false;
        // Baby animals are spared (breeding pens); baby hostile mobs such as baby zombies are not.
        return !(entity instanceof Animals animal) || animal.isAdult();
    }
}
