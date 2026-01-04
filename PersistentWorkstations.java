package com.example.persistentworkstations;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class PersistentWorkstations extends JavaPlugin implements Listener {

    private final Map<Location, ItemStack[]> workstationContents = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("PersistentWorkstations enabled!");
    }

    @Override
    public void onDisable() {
        // In a real production plugin, you should save workstationContents to config.yml or a database here
        // so items persist across server restarts.
        getLogger().info("PersistentWorkstations disabled!");
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Inventory inventory = event.getInventory();
        InventoryType type = inventory.getType();

        if (type == InventoryType.ENCHANTING || type == InventoryType.WORKBENCH || type == InventoryType.ANVIL) {
            // Get the location of the block (Enchanting Table, Workbench, or Anvil)
            Location location = event.getInventory().getLocation();

            if (location != null) {
                // Save contents to map
                workstationContents.put(location, inventory.getContents());
                
                // Clear inventory so items don't drop on ground (default behavior)
                inventory.clear();
            }
        }
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        Inventory inventory = event.getInventory();
        InventoryType type = inventory.getType();

        if (type == InventoryType.ENCHANTING || type == InventoryType.WORKBENCH || type == InventoryType.ANVIL) {
            Location location = event.getInventory().getLocation();

            if (location != null && workstationContents.containsKey(location)) {
                // Restore items
                inventory.setContents(workstationContents.get(location));
            }
        }
    }
}
