package me.serega100.cubecraft.listener;

import me.serega100.cubecraft.CubeCraft;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerListener implements Listener {
	public PlayerListener(CubeCraft plugin) {
		plugin.getServer().getPluginManager().registerEvents(this, plugin);
	}

	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		ItemStack item = event.getPlayer().getInventory().getItemInMainHand();
		if (item.equals(CubeCraft.getInstance().getRecipeBook())) {
			CubeCraft.getInstance().getRecipeListGui().open(event.getPlayer());
		}
		if (item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName()
				.equals(CubeCraft.getInstance().getProfesBook().getItemMeta().getDisplayName()))
			if (item.getType().equals(CubeCraft.getInstance().getProfesBook().getType()))
				CubeCraft.getInstance().getProfesGui.openProfesMenu(event.getPlayer());

	}
}
