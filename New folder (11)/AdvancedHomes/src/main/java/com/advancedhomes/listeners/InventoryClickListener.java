package com.advancedhomes.listeners;

import com.advancedhomes.AdvancedHomes;
import com.advancedhomes.gui.ConfirmDeleteGUI;
import com.advancedhomes.managers.HomeManager;
import com.advancedhomes.managers.TeleportManager;
import com.advancedhomes.models.Home;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class InventoryClickListener implements Listener {
    
    private final AdvancedHomes plugin;
    
    public InventoryClickListener(AdvancedHomes plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        
        if (title.equals(ChatColor.translateAlternateColorCodes('&', "Homes Menu"))) {
            event.setCancelled(true);
            handleHomesMenuClick(event, player);
        } else if (title.startsWith(ChatColor.translateAlternateColorCodes('&', "&cAre You Sure"))) {
            event.setCancelled(true);
            handleConfirmDeleteClick(event, player);
        }
    }
    
    private void handleHomesMenuClick(InventoryClickEvent event, Player player) {
        ItemStack clickedItem = event.getCurrentItem();
        
        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return;
        }
        
        int slot = event.getSlot();
        int[] homeSlots = {12, 13, 14, 15, 16};
        
        int homeNumber = -1;
        for (int i = 0; i < homeSlots.length; i++) {
            if (slot == homeSlots[i]) {
                homeNumber = i + 1;
                break;
            }
        }
        
        if (homeNumber == -1) {
            return;
        }
        
        HomeManager homeManager = plugin.getHomeManager();
        Home home = homeManager.getHome(player, String.valueOf(homeNumber));
        
        if (home != null) {
            if (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT) {
                player.closeInventory();
                ConfirmDeleteGUI confirmGUI = new ConfirmDeleteGUI(plugin, player, home);
                confirmGUI.open();
            } else {
                player.closeInventory();
                TeleportManager teleportManager = plugin.getTeleportManager();
                teleportManager.teleport(player, home.getLocation(), home.getName());
            }
        } else {
            player.closeInventory();
            
            if (!player.hasPermission("advancedhomes.sethome." + homeNumber)) {
                String message = plugin.getConfig().getString("messages.no-permission", "&cYou don't have permission to set this home!");
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return;
            }
            
            if (homeManager.getHomeCount(player) >= homeManager.getMaxHomes()) {
                String message = plugin.getConfig().getString("messages.max-homes-reached", "&cYou have reached the maximum number of homes!");
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return;
            }
            
            homeManager.setHome(player, homeNumber, null);
            String homeName = "home " + homeNumber;
            String message = plugin.getConfig().getString("messages.home-set", "&aHome &e{homename} &ahas been set!");
            message = message.replace("{homename}", homeName);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        }
    }
    
    private void handleConfirmDeleteClick(InventoryClickEvent event, Player player) {
        ItemStack clickedItem = event.getCurrentItem();
        
        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return;
        }
        
        String displayName = ChatColor.stripColor(clickedItem.getItemMeta().getDisplayName());
        
        if (displayName.equals("Confirm")) {
            player.closeInventory();
            ConfirmDeleteGUI.handleConfirm(plugin, player);
        } else if (displayName.equals("Cancel")) {
            player.closeInventory();
            ConfirmDeleteGUI.handleCancel(player);
        }
    }
}
