package com.advancedhomes.listeners;

import com.advancedhomes.AdvancedHomes;
import com.advancedhomes.managers.TeleportManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class DamageListener implements Listener {
    
    private final AdvancedHomes plugin;
    
    public DamageListener(AdvancedHomes plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getEntity();
        boolean cancelOnDamage = plugin.getConfig().getBoolean("teleport.cancel-on-damage", true);
        
        if (!cancelOnDamage) {
            return;
        }
        
        TeleportManager teleportManager = plugin.getTeleportManager();
        
        if (teleportManager.isTeleporting(player)) {
            teleportManager.cancelTeleport(player);
        }
    }
}
