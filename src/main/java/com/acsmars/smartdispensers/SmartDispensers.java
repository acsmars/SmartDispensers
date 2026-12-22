package com.acsmars.smartdispensers;

import org.bukkit.plugin.java.JavaPlugin;

public class SmartDispensers extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Settings settings = Settings.load(getConfig(), getLogger());
        getLogger().info("Loaded interactions for " + settings.itemCount() + " items");

        getServer().getPluginManager().registerEvents(new DispenserListener(settings), this);
        getServer().getPluginManager().registerEvents(new DropCapture(), this);
    }
}
