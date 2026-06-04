package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomes;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class AdvancedHomesCommand implements CommandExecutor {
    
    private final AdvancedHomes plugin;
    
    public AdvancedHomesCommand(AdvancedHomes plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GRAY + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
            sender.sendMessage(ChatColor.GOLD + "AdvancedHomes " + ChatColor.GRAY + "v" + plugin.getDescription().getVersion());
            sender.sendMessage(ChatColor.GRAY + "Advanced homes plugin with GUI support");
            sender.sendMessage("");
            sender.sendMessage(ChatColor.YELLOW + "Commands:");
            sender.sendMessage(ChatColor.GRAY + "  /sethome <number> [name] " + ChatColor.DARK_GRAY + "- Set a home");
            sender.sendMessage(ChatColor.GRAY + "  /home <number/name> " + ChatColor.DARK_GRAY + "- Teleport to home");
            sender.sendMessage(ChatColor.GRAY + "  /homes " + ChatColor.DARK_GRAY + "- Open homes GUI");
            sender.sendMessage(ChatColor.GRAY + "  /delhome <home> [player] " + ChatColor.DARK_GRAY + "- Delete a home");
            if (sender.hasPermission("advancedhomes.reload")) {
                sender.sendMessage(ChatColor.GRAY + "  /advancedhomes reload " + ChatColor.DARK_GRAY + "- Reload config");
            }
            sender.sendMessage(ChatColor.GRAY + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
            return true;
        }
        
        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("advancedhomes.reload")) {
                String message = plugin.getConfig().getString("messages.no-permission", "&cYou don't have permission to use this command!");
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return true;
            }
            
            plugin.reloadConfig();
            plugin.getHomeManager().reloadHomes();
            
            String message = plugin.getConfig().getString("messages.config-reloaded", "&aConfiguration reloaded successfully!");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return true;
        }
        
        sender.sendMessage(ChatColor.RED + "Usage: /advancedhomes [reload]");
        return true;
    }
}
