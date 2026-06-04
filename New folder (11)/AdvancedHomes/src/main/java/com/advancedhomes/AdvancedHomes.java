package com.advancedhomes;

import com.advancedhomes.commands.AdvancedHomesCommand;
import com.advancedhomes.commands.DelHomeCommand;
import com.advancedhomes.commands.HomeCommand;
import com.advancedhomes.commands.HomeTabCompleter;
import com.advancedhomes.commands.HomesCommand;
import com.advancedhomes.commands.SetHomeCommand;
import com.advancedhomes.commands.SetHomeTabCompleter;
import com.advancedhomes.listeners.DamageListener;
import com.advancedhomes.listeners.InventoryClickListener;
import com.advancedhomes.managers.HomeManager;
import com.advancedhomes.managers.TeleportManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class AdvancedHomes extends JavaPlugin {
    
    private HomeManager homeManager;
    private TeleportManager teleportManager;
    
    @Override
    public void onEnable() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        
        saveDefaultConfig();
        
        homeManager = new HomeManager(this);
        teleportManager = new TeleportManager(this);
        
        getCommand("sethome").setExecutor(new SetHomeCommand(this));
        getCommand("sethome").setTabCompleter(new SetHomeTabCompleter());
        getCommand("home").setExecutor(new HomeCommand(this));
        getCommand("home").setTabCompleter(new HomeTabCompleter(this));
        getCommand("homes").setExecutor(new HomesCommand(this));
        getCommand("delhome").setExecutor(new DelHomeCommand(this));
        getCommand("advancedhomes").setExecutor(new AdvancedHomesCommand(this));
        
        getServer().getPluginManager().registerEvents(new DamageListener(this), this);
        getServer().getPluginManager().registerEvents(new InventoryClickListener(this), this);
        
        getLogger().info("AdvancedHomes has been enabled!");
    }
    
    @Override
    public void onDisable() {
        if (homeManager != null) {
            homeManager.saveAllHomes();
        }
        
        if (teleportManager != null) {
            teleportManager.cancelAllTeleports();
        }
        
        getLogger().info("AdvancedHomes has been disabled!");
    }
    
    public HomeManager getHomeManager() {
        return homeManager;
    }
    
    public TeleportManager getTeleportManager() {
        return teleportManager;
    }
}
