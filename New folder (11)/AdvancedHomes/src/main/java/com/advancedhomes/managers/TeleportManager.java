package com.advancedhomes.managers;

import com.advancedhomes.AdvancedHomes;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeleportManager {
    
    private final AdvancedHomes plugin;
    private final Map<UUID, BukkitTask> pendingTeleports;
    private final Map<UUID, Location> teleportLocations;
    
    public TeleportManager(AdvancedHomes plugin) {
        this.plugin = plugin;
        this.pendingTeleports = new HashMap<>();
        this.teleportLocations = new HashMap<>();
    }
    
    public void teleport(Player player, Location location, String homeName) {
        UUID uuid = player.getUniqueId();
        
        if (pendingTeleports.containsKey(uuid)) {
            String message = plugin.getConfig().getString("messages.already-teleporting", "&cYou are already teleporting!");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return;
        }
        
        boolean delayEnabled = plugin.getConfig().getBoolean("teleport.enabled", true);
        int delay = plugin.getConfig().getInt("teleport.delay", 3);
        
        if (!delayEnabled || delay <= 0) {
            player.teleport(location);
            String message = plugin.getConfig().getString("messages.teleport-success", "&aTeleported to &e{homename}&a!");
            message = message.replace("{homename}", homeName);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        } else {
            teleportLocations.put(uuid, player.getLocation().clone());
            
            String message = plugin.getConfig().getString("messages.teleporting", "&aTeleporting to &e{homename} &ain &e{delay} &aseconds...");
            message = message.replace("{homename}", homeName).replace("{delay}", String.valueOf(delay));
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            
            BukkitTask task = new BukkitRunnable() {
                @Override
                public void run() {
                    pendingTeleports.remove(uuid);
                    teleportLocations.remove(uuid);
                    
                    player.teleport(location);
                    String successMessage = plugin.getConfig().getString("messages.teleport-success", "&aTeleported to &e{homename}&a!");
                    successMessage = successMessage.replace("{homename}", homeName);
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', successMessage));
                }
            }.runTaskLater(plugin, delay * 20L);
            
            pendingTeleports.put(uuid, task);
        }
    }
    
    public void cancelTeleport(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (pendingTeleports.containsKey(uuid)) {
            pendingTeleports.get(uuid).cancel();
            pendingTeleports.remove(uuid);
            teleportLocations.remove(uuid);
            
            String message = plugin.getConfig().getString("messages.teleport-cancelled", "&cTeleport cancelled!");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        }
    }
    
    public boolean isTeleporting(Player player) {
        return pendingTeleports.containsKey(player.getUniqueId());
    }
    
    public boolean hasMoved(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (!teleportLocations.containsKey(uuid)) {
            return false;
        }
        
        Location oldLocation = teleportLocations.get(uuid);
        Location newLocation = player.getLocation();
        
        return oldLocation.getWorld() != newLocation.getWorld() ||
                oldLocation.getX() != newLocation.getX() ||
                oldLocation.getY() != newLocation.getY() ||
                oldLocation.getZ() != newLocation.getZ();
    }
    
    public void cancelAllTeleports() {
        for (BukkitTask task : pendingTeleports.values()) {
            task.cancel();
        }
        
        pendingTeleports.clear();
        teleportLocations.clear();
    }
}
