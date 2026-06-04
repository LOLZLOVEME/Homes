package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomes;
import com.advancedhomes.managers.HomeManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetHomeCommand implements CommandExecutor {
    
    private final AdvancedHomes plugin;
    
    public SetHomeCommand(AdvancedHomes plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length < 1) {
            player.sendMessage(ChatColor.RED + "Usage: /sethome <number> [name]");
            return true;
        }
        
        int homeNumber;
        try {
            homeNumber = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Invalid home number!");
            return true;
        }
        
        HomeManager homeManager = plugin.getHomeManager();
        int maxHomes = homeManager.getMaxHomes();
        
        if (homeNumber < 1 || homeNumber > maxHomes) {
            player.sendMessage(ChatColor.RED + "Home number must be between 1 and " + maxHomes + "!");
            return true;
        }
        
        if (!player.hasPermission("advancedhomes.sethome." + homeNumber)) {
            String message = plugin.getConfig().getString("messages.no-permission", "&cYou don't have permission to set this home!");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return true;
        }
        
        String homeName = null;
        if (args.length > 1) {
            StringBuilder nameBuilder = new StringBuilder();
            for (int i = 1; i < args.length; i++) {
                if (i > 1) {
                    nameBuilder.append(" ");
                }
                nameBuilder.append(args[i]);
            }
            homeName = nameBuilder.toString();
        }
        
        if (!homeManager.hasHome(player, homeNumber)) {
            if (homeManager.getHomeCount(player) >= maxHomes) {
                String message = plugin.getConfig().getString("messages.max-homes-reached", "&cYou have reached the maximum number of homes!");
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return true;
            }
        }
        
        homeManager.setHome(player, homeNumber, homeName);
        
        String finalHomeName = (homeName == null || homeName.isEmpty()) ? "home " + homeNumber : homeName;
        String message = plugin.getConfig().getString("messages.home-set", "&aHome &e{homename} &ahas been set!");
        message = message.replace("{homename}", finalHomeName);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        
        return true;
    }
}
