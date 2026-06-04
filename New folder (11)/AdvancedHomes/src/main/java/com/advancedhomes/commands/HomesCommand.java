package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomes;
import com.advancedhomes.gui.HomesGUI;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HomesCommand implements CommandExecutor {
    
    private final AdvancedHomes plugin;
    
    public HomesCommand(AdvancedHomes plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }
        
        Player player = (Player) sender;
        HomesGUI gui = new HomesGUI(plugin, player);
        gui.open();
        
        return true;
    }
}
