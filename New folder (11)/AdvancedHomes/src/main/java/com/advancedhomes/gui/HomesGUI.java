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
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HomesGUI {
    
    private final AdvancedHomes plugin;
    private final Player player;
    private final Inventory inventory;
    
    public HomesGUI(AdvancedHomes plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.inventory = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "Homes Menu"));
        
        setupGUI();
    }
    
    private void setupGUI() {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) head.getItemMeta();
        skullMeta.setOwningPlayer(player);
        
        String headName = plugin.getConfig().getString("gui.player-head-name", "&7{username}'s Homes");
        headName = headName.replace("{username}", player.getName());
        skullMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', headName));
        head.setItemMeta(skullMeta);
        inventory.setItem(10, head);
        
        HomeManager homeManager = plugin.getHomeManager();
        Map<String, Home> homes = homeManager.getPlayerHomes(player);
        int maxHomes = homeManager.getMaxHomes();
        
        int[] slots = {12, 13, 14, 15, 16};
        
        for (int i = 0; i < maxHomes && i < slots.length; i++) {
            int homeNumber = i + 1;
            String homeName = "home " + homeNumber;
            
            Home existingHome = homeManager.getHome(player, String.valueOf(homeNumber));
            
            if (existingHome != null) {
                ItemStack homeItem = createHomeItem(existingHome, true, homeNumber);
                inventory.setItem(slots[i], homeItem);
            } else {
                ItemStack homeItem = createHomeItem(null, false, homeNumber);
                inventory.setItem(slots[i], homeItem);
            }
        }
    }
    
    private ItemStack createHomeItem(Home home, boolean isSet, int homeNumber) {
        Material material;
        
        if (isSet) {
            String materialName = plugin.getConfig().getString("gui.home-set-material", "GREEN_STAINED_GLASS");
            material = Material.getMaterial(materialName);
            if (material == null) {
                material = Material.GREEN_STAINED_GLASS;
            }
        } else {
            String materialName = plugin.getConfig().getString("gui.home-unset-material", "RED_STAINED_GLASS");
            material = Material.getMaterial(materialName);
            if (material == null) {
                material = Material.RED_STAINED_GLASS;
            }
        }
        
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        
        String displayName;
        if (isSet && home != null) {
            displayName = plugin.getConfig().getString("gui.home-display-name", "&7{homename}");
            displayName = displayName.replace("{homename}", home.getName());
        } else {
            displayName = plugin.getConfig().getString("gui.home-display-name", "&7{homename}");
            displayName = displayName.replace("{homename}", "home " + homeNumber);
        }
        
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', displayName));
        
        List<String> lore = new ArrayList<>();
        if (isSet && home != null) {
            lore.add(ChatColor.GRAY + "Click to teleport");
            lore.add(ChatColor.RED + "Shift+Click to delete");
        } else {
            lore.add(ChatColor.GRAY + "Not set");
            lore.add(ChatColor.YELLOW + "Click to set this home");
        }
        meta.setLore(lore);
        
        item.setItemMeta(meta);
        return item;
    }
    
    public void open() {
        player.openInventory(inventory);
    }
    
    public Inventory getInventory() {
        return inventory;
    }
}
