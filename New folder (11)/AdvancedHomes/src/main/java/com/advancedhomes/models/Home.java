package com.advancedhomes.models;

import org.bukkit.Bukkit;
import org.bukkit.Location;

public class Home {
    
    private final String name;
    private final Location location;
    
    public Home(String name, Location location) {
        this.name = name;
        this.location = location;
    }
    
    public String getName() {
        return name;
    }
    
    public Location getLocation() {
        return location;
    }
    
    public String serialize() {
        return name + ";" +
                location.getWorld().getName() + ";" +
                location.getX() + ";" +
                location.getY() + ";" +
                location.getZ() + ";" +
                location.getYaw() + ";" +
                location.getPitch();
    }
    
    public static Home deserialize(String data) {
        String[] parts = data.split(";");
        if (parts.length != 7) {
            return null;
        }
        
        try {
            String name = parts[0];
            String worldName = parts[1];
            double x = Double.parseDouble(parts[2]);
            double y = Double.parseDouble(parts[3]);
            double z = Double.parseDouble(parts[4]);
            float yaw = Float.parseFloat(parts[5]);
            float pitch = Float.parseFloat(parts[6]);
            
            Location location = new Location(Bukkit.getWorld(worldName), x, y, z, yaw, pitch);
            return new Home(name, location);
        } catch (Exception e) {
            return null;
        }
    }
}
