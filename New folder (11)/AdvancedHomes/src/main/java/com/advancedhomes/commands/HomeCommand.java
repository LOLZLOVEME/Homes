package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomes;
import com.advancedhomes.managers.HomeManager;
import com.advancedhomes.managers.TeleportManager;
import com.advancedhomes.models.Home;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HomeCommand implements CommandExecutor {
    
    private final AdvancedHomes plugin;
    
    public HomeCommand(AdvancedHomes plugin) {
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
            player.sendMessage(ChatColor.RED + "Usage: /home <number or name>");
            return true;
        }
        
        StringBuilder identifierBuilder = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                identifierBuilder.append(" ");
            }
            identifierBuilder.append(args[i]);
        }
        String identifier = identifierBuilder.toString();
        
        HomeManager homeManager = plugin.getHomeManager();
        Home home = homeManager.getHome(player, identifier);
        
        if (home == null) {
            String message = plugin.getConfig().getString("messages.home-not-found", "&cHome not found!");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return true;
        }
        
        TeleportManager teleportManager = plugin.getTeleportManager();
        teleportManager.teleport(player, home.getLocation(), home.getName());
        
        return true;
    }
}
