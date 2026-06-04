package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomes;
import com.advancedhomes.managers.HomeManager;
import com.advancedhomes.models.Home;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DelHomeCommand implements CommandExecutor {
    
    private final AdvancedHomes plugin;
    
    public DelHomeCommand(AdvancedHomes plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("advancedhomes.delhome")) {
            String message = plugin.getConfig().getString("messages.no-permission", "&cYou don't have permission to use this command!");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return true;
        }
        
        HomeManager homeManager = plugin.getHomeManager();
        
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage: /delhome <home name/number> [player]");
            sender.sendMessage(ChatColor.GRAY + "Examples:");
            sender.sendMessage(ChatColor.GRAY + "  /delhome 1 - Delete your home 1");
            sender.sendMessage(ChatColor.GRAY + "  /delhome MyBase - Delete your home named MyBase");
            sender.sendMessage(ChatColor.GRAY + "  /delhome 1 Notch - Delete Notch's home 1");
            return true;
        }
        
        Player targetPlayer;
        String homeIdentifier;
        
        if (args.length >= 2) {
            if (!sender.hasPermission("advancedhomes.delhome.others")) {
                String message = plugin.getConfig().getString("messages.no-permission", "&cYou don't have permission to delete other players' homes!");
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return true;
            }
            
            StringBuilder identifierBuilder = new StringBuilder();
            for (int i = 0; i < args.length - 1; i++) {
                if (i > 0) {
                    identifierBuilder.append(" ");
                }
                identifierBuilder.append(args[i]);
            }
            homeIdentifier = identifierBuilder.toString();
            
            String playerName = args[args.length - 1];
            targetPlayer = Bukkit.getPlayer(playerName);
            
            if (targetPlayer == null) {
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
                if (!offlinePlayer.hasPlayedBefore()) {
                    sender.sendMessage(ChatColor.RED + "Player '" + playerName + "' not found!");
                    return true;
                }
                
                Home home = homeManager.getOfflineHome(offlinePlayer.getUniqueId(), homeIdentifier);
                
                if (home == null) {
                    sender.sendMessage(ChatColor.RED + "Home '" + homeIdentifier + "' not found for player " + playerName + "!");
                    return true;
                }
                
                homeManager.deleteOfflineHome(offlinePlayer.getUniqueId(), home.getName());
                
                String message = plugin.getConfig().getString("messages.home-deleted-admin", "&cDeleted home &e{homename} &cfor player &e{player}&c!");
                message = message.replace("{homename}", home.getName()).replace("{player}", playerName);
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return true;
            }
        } else {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "Console must specify a player: /delhome <home> <player>");
                return true;
            }
            
            targetPlayer = (Player) sender;
            homeIdentifier = args[0];
        }
        
        Home home = homeManager.getHome(targetPlayer, homeIdentifier);
        
        if (home == null) {
            String message = plugin.getConfig().getString("messages.home-not-found", "&cHome not found!");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return true;
        }
        
        homeManager.deleteHome(targetPlayer, home.getName());
        
        if (sender.equals(targetPlayer)) {
            String message = plugin.getConfig().getString("messages.home-deleted", "&cHome &e{homename} &chas been deleted!");
            message = message.replace("{homename}", home.getName());
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        } else {
            String message = plugin.getConfig().getString("messages.home-deleted-admin", "&cDeleted home &e{homename} &cfor player &e{player}&c!");
            message = message.replace("{homename}", home.getName()).replace("{player}", targetPlayer.getName());
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            
            String notifyMessage = plugin.getConfig().getString("messages.home-deleted-by-admin", "&cYour home &e{homename} &cwas deleted by an admin!");
            notifyMessage = notifyMessage.replace("{homename}", home.getName());
            targetPlayer.sendMessage(ChatColor.translateAlternateColorCodes('&', notifyMessage));
        }
        
        return true;
    }
}
