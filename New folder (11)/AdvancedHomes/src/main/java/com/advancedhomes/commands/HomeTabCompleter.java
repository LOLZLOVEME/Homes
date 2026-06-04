package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomes;
import com.advancedhomes.managers.HomeManager;
import com.advancedhomes.models.Home;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HomeTabCompleter implements TabCompleter {
    
    private final AdvancedHomes plugin;
    
    public HomeTabCompleter(AdvancedHomes plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (!(sender instanceof Player)) {
            return completions;
        }
        
        Player player = (Player) sender;
        
        if (args.length == 1) {
            HomeManager homeManager = plugin.getHomeManager();
            Map<String, Home> homes = homeManager.getPlayerHomes(player);
            
            for (Home home : homes.values()) {
                completions.add(home.getName());
            }
            
            if (completions.isEmpty()) {
                completions.add("1");
                completions.add("2");
                completions.add("3");
                completions.add("4");
                completions.add("5");
            }
        }
        
        return completions;
    }
}
