package com.advancedhomes.gui;

import com.advancedhomes.AdvancedHomes;
import com.advancedhomes.managers.HomeManager;
import com.advancedhomes.models.Home;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ConfirmDeleteGUI {
    
    private static final Map<UUID, String> pendingDeletes = new HashMap<>();
    
    private final AdvancedHomes plugin;
    private final Player player;
    private final Home home;
    private final Inventory inventory;
    
    public ConfirmDeleteGUI(AdvancedHomes plugin, Player player, Home home) {
        this.plugin = plugin;
        this.player = player;
        this.home = home;
        
        String message = plugin.getConfig().getString("messages.confirm-delete", "&cAre you sure you want to delete &e{homename}&c?");
        message = message.replace("{homename}", home.getName());
        String title = ChatColor.translateAlternateColorCodes('&', "&cAre You Sure");
        
        this.inventory = Bukkit.createInventory(null, 27, title);
        setupGUI();
    }
    
    private void setupGUI() {
        ItemStack confirmItem = new ItemStack(Material.GREEN_WOOL);
        ItemMeta confirmMeta = confirmItem.getItemMeta();
        confirmMeta.setDisplayName(ChatColor.GREEN + "Confirm");
        confirmItem.setItemMeta(confirmMeta);
        inventory.setItem(11, confirmItem);
        
        ItemStack cancelItem = new ItemStack(Material.RED_WOOL);
        ItemMeta cancelMeta = cancelItem.getItemMeta();
        cancelMeta.setDisplayName(ChatColor.RED + "Cancel");
        cancelItem.setItemMeta(cancelMeta);
        inventory.setItem(15, cancelItem);
        
        ItemStack infoItem = new ItemStack(Material.PAPER);
        ItemMeta infoMeta = infoItem.getItemMeta();
        String message = plugin.getConfig().getString("messages.confirm-delete", "&cAre you sure you want to delete &e{homename}&c?");
        message = message.replace("{homename}", home.getName());
        infoMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', message));
        infoItem.setItemMeta(infoMeta);
        inventory.setItem(13, infoItem);
    }
    
    public void open() {
        pendingDeletes.put(player.getUniqueId(), home.getName());
        player.openInventory(inventory);
    }
    
    public static void handleConfirm(AdvancedHomes plugin, Player player) {
        UUID uuid = player.getUniqueId();
        
        if (pendingDeletes.containsKey(uuid)) {
            String homeName = pendingDeletes.get(uuid);
            HomeManager homeManager = plugin.getHomeManager();
            homeManager.deleteHome(player, homeName);
            
            String message = plugin.getConfig().getString("messages.home-deleted", "&cHome &e{homename} &chas been deleted!");
            message = message.replace("{homename}", homeName);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            
            pendingDeletes.remove(uuid);
        }
    }
    
    public static void handleCancel(Player player) {
        pendingDeletes.remove(player.getUniqueId());
    }
    
    public static boolean hasPendingDelete(Player player) {
        return pendingDeletes.containsKey(player.getUniqueId());
    }
}
