package me.serega100.cubecraft.listener;

import me.serega100.cubecraft.CubeCraft;
import me.serega100.cubecraft.gui.RecipeEditGui;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class RecipeEditListener implements Listener {
    public RecipeEditListener(CubeCraft plugin) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

//    @EventHandler
//    public void onInventoryDrag(InventoryDragEvent event) {
//        if (event.getInventory().getHolder() != null && event.getInventory().getHolder() instanceof RecipeEditGui) {
//            event.setCancelled(true);
//        }
//    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory().getHolder() == null || !(event.getInventory().getHolder() instanceof RecipeEditGui)) {
            return;
        }

        RecipeEditGui gui = (RecipeEditGui) event.getInventory().getHolder();
        Player player = (Player) event.getWhoClicked();
        if (gui.isBorder(event.getRawSlot())) {
            event.setCancelled(true);
        } else if (event.getRawSlot() == 49) {
            gui.switchShaped();
            if (gui.isShaped()) {
                player.sendMessage(ChatColor.GREEN + "Shaped form craft.");
            } else {
                player.sendMessage(ChatColor.GOLD + "Shapeless form craft");
            }
            event.setCancelled(true);
            player.updateInventory();
        } else if (event.getRawSlot() == 47) {
            event.setCancelled(true);
            gui.cancel(player);
        } else if (event.getRawSlot() == 51) {
            event.setCancelled(true);
            gui.complete(player);
        }
    }
}
