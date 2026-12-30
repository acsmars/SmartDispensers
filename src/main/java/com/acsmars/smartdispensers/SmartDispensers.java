package com.acsmars.smartdispensers;

import com.acsmars.smartdispensers.auto.AutoDispensers;
import com.acsmars.smartdispensers.auto.AutomaticItem;
import com.acsmars.smartdispensers.link.Links;
import com.acsmars.smartdispensers.link.NetworkBridge;
import org.bukkit.Material;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.java.JavaPlugin;

public class SmartDispensers extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Settings settings = Settings.load(getConfig(), getLogger());
        getLogger().info("Loaded interactions for " + settings.itemCount() + " items");

        getServer().getPluginManager().registerEvents(new DispenserListener(settings), this);
        getServer().getPluginManager().registerEvents(new DropCapture(), this);

        AutoDispensers autos = new AutoDispensers(settings, getLogger());
        getServer().getPluginManager().registerEvents(autos, this);
        getServer().getScheduler().runTaskTimer(this, autos::tick, 1, 1);
        autos.scanLoaded();
        if (settings.autoRecipe()) {
            ShapelessRecipe recipe = new ShapelessRecipe(Keys.RECIPE, AutomaticItem.create());
            recipe.addIngredient(Material.DISPENSER);
            recipe.addIngredient(Material.CLOCK);
            getServer().addRecipe(recipe, true);
        }
        getLogger().info("Automatic Dispensers: " + autos.scheduler().size() + " in loaded chunks");

        if (settings.linkEnabled() && getServer().getPluginManager().isPluginEnabled("EchoVault")) {
            try {
                NetworkBridge bridge = com.acsmars.smartdispensers.link.EchoVaultLink.install(autos::wake);
                if (bridge != null) {
                    Links.install(bridge, settings.linkRefill());
                    getLogger().info("Linked to EchoVault: dispensers can be linked to networks");
                } else {
                    getLogger().warning("EchoVault is running but doesn't offer its API (needs EchoVault 1.2.0+)");
                }
            } catch (LinkageError e) {
                getLogger().warning("EchoVault is too old for dispenser links (needs 1.2.0+): " + e);
            }
        }

        getCommand("sdstatus").setExecutor((sender, command, label, args) -> {
            autos.status().forEach(sender::sendMessage);
            return true;
        });

        try (var guideText = getResource("guide.txt")) {
            GuideBook guide = GuideBook.load(guideText, settings);
            getCommand("sdguide").setExecutor(guide);
            getLogger().info("Guide book: " + guide.pageCount() + " pages");
        } catch (java.io.IOException | RuntimeException e) {
            getLogger().warning("Could not load the guide book: " + e);
        }
    }

    @Override
    public void onDisable() {
        getServer().removeRecipe(Keys.RECIPE);
    }
}
