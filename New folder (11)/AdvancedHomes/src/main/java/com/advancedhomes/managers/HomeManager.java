package com.advancedhomes.managers;

import com.advancedhomes.AdvancedHomes;
import com.advancedhomes.models.Home;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class HomeManager {
    
    private final AdvancedHomes plugin;
    private final Map<UUID, Map<String, Home>> playerHomes;
    private final File homesFolder;
    
    public HomeManager(AdvancedHomes plugin) {
        this.plugin = plugin;
        this.playerHomes = new HashMap<>();
        this.homesFolder = new File(plugin.getDataFolder(), "homes");
        
        if (!homesFolder.exists()) {
            homesFolder.mkdirs();
        }
        
        loadAllHomes();
    }
    
    public void setHome(Player player, int number, String name) {
        UUID uuid = player.getUniqueId();
        
        if (!playerHomes.containsKey(uuid)) {
            playerHomes.put(uuid, new HashMap<>());
        }
        
        Home existingHome = getHome(player, String.valueOf(number));
        String homeName;
        
        if (name != null && !name.isEmpty()) {
            homeName = name;
        } else if (existingHome != null) {
            homeName = existingHome.getName();
        } else {
            homeName = "home " + number;
        }
        
        if (existingHome != null && !existingHome.getName().equalsIgnoreCase(homeName)) {
            playerHomes.get(uuid).remove(existingHome.getName().toLowerCase());
        }
        
        Home home = new Home(homeName, player.getLocation());
        
        playerHomes.get(uuid).put(homeName.toLowerCase(), home);
        savePlayerHomes(uuid);
    }
    
    public Home getHome(Player player, String identifier) {
        UUID uuid = player.getUniqueId();
        
        if (!playerHomes.containsKey(uuid)) {
            return null;
        }
        
        Map<String, Home> homes = playerHomes.get(uuid);
        
        Home home = homes.get(identifier.toLowerCase());
        if (home != null) {
            return home;
        }
        
        try {
            int number = Integer.parseInt(identifier);
            String homeName = "home " + number;
            return homes.get(homeName.toLowerCase());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    public void deleteHome(Player player, String homeName) {
        UUID uuid = player.getUniqueId();
        
        if (playerHomes.containsKey(uuid)) {
            playerHomes.get(uuid).remove(homeName.toLowerCase());
            savePlayerHomes(uuid);
        }
    }
    
    public Home getOfflineHome(UUID uuid, String identifier) {
        if (!playerHomes.containsKey(uuid)) {
            loadPlayerHomes(uuid);
        }
        
        if (!playerHomes.containsKey(uuid)) {
            return null;
        }
        
        Map<String, Home> homes = playerHomes.get(uuid);
        
        Home home = homes.get(identifier.toLowerCase());
        if (home != null) {
            return home;
        }
        
        try {
            int number = Integer.parseInt(identifier);
            String homeName = "home " + number;
            return homes.get(homeName.toLowerCase());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    public void deleteOfflineHome(UUID uuid, String homeName) {
        if (playerHomes.containsKey(uuid)) {
            playerHomes.get(uuid).remove(homeName.toLowerCase());
            savePlayerHomes(uuid);
        }
    }
    
    public Map<String, Home> getPlayerHomes(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (!playerHomes.containsKey(uuid)) {
            playerHomes.put(uuid, new HashMap<>());
        }
        
        return new HashMap<>(playerHomes.get(uuid));
    }
    
    public int getHomeCount(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (!playerHomes.containsKey(uuid)) {
            return 0;
        }
        
        return playerHomes.get(uuid).size();
    }
    
    public int getMaxHomes() {
        return plugin.getConfig().getInt("max-homes", 5);
    }
    
    public boolean hasHome(Player player, int number) {
        return getHome(player, String.valueOf(number)) != null;
    }
    
    private void loadAllHomes() {
        File[] files = homesFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        
        if (files == null) {
            return;
        }
        
        for (File file : files) {
            String fileName = file.getName().replace(".yml", "");
            
            try {
                UUID uuid = UUID.fromString(fileName);
                loadPlayerHomes(uuid);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in homes folder: " + fileName);
            }
        }
    }
    
    private void loadPlayerHomes(UUID uuid) {
        File file = new File(homesFolder, uuid.toString() + ".yml");
        
        if (!file.exists()) {
            return;
        }
        
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        Map<String, Home> homes = new HashMap<>();
        
        for (String key : config.getKeys(false)) {
            String data = config.getString(key);
            Home home = Home.deserialize(data);
            
            if (home != null) {
                homes.put(home.getName().toLowerCase(), home);
            }
        }
        
        playerHomes.put(uuid, homes);
    }
    
    private void savePlayerHomes(UUID uuid) {
        File file = new File(homesFolder, uuid.toString() + ".yml");
        FileConfiguration config = new YamlConfiguration();
        
        if (playerHomes.containsKey(uuid)) {
            Map<String, Home> homes = playerHomes.get(uuid);
            
            for (Map.Entry<String, Home> entry : homes.entrySet()) {
                config.set(entry.getKey(), entry.getValue().serialize());
            }
        }
        
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save homes for " + uuid + ": " + e.getMessage());
        }
    }
    
    public void saveAllHomes() {
        for (UUID uuid : playerHomes.keySet()) {
            savePlayerHomes(uuid);
        }
    }
    
    public void reloadHomes() {
        playerHomes.clear();
        loadAllHomes();
    }
}
