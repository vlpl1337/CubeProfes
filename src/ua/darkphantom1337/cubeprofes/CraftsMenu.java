package ua.darkphantom1337.cubeprofes;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import me.serega100.cubecraft.CubeCraft;
import me.serega100.cubecraft.recipe.RecipeWrapper;

public class CraftsMenu implements Listener {

	private CubeCraft plugin;

	public CraftsMenu(CubeCraft plugin) {
		this.plugin = plugin;
		plugin.getServer().getPluginManager().registerEvents(this, plugin);
	}

	public void openCraftsMenu(Player p, String cid) {
		Inventory inv = Bukkit.createInventory(null, plugin.catfile.getCraftsMenuSlot(cid),
				plugin.catfile.getCraftsMenuName(cid));
		List<Integer> crafts = plugin.catfile.getCategoryCrafts(cid);
		int slot = 0;
		for (Integer id : crafts) {
			inv.setItem(slot, RecipeWrapper.loadRecipe(id.toString()).getRecipe().getResult());
			slot++;
		}
		p.openInventory(inv);
	}

	@EventHandler
	public void onMenuClick(InventoryClickEvent e) {
		if (e.getClickedInventory() != null) {
			if (e.getClickedInventory().getSize() ==  plugin.catfile.getCraftsMenuSlot(plugin.last_cid.get(e.getWhoClicked().getUniqueId()))) {
				if (e.getView().getTitle().equals(plugin.catfile.getCraftsMenuName(plugin.last_cid.get(e.getWhoClicked().getUniqueId())))) {
					if (e.getCurrentItem() != null) {
						for (ItemStack item : plugin.results.keySet()) {
							if (e.getCurrentItem().isSimilar(item)) {
								e.getWhoClicked().closeInventory();
								RecipeWrapper.loadRecipe(plugin.results.get(item).getId()).getGui().open((Player) e.getWhoClicked());
								break;
							}
						}
					}
					e.setCancelled(true);
				}
			}
		}
	}

}
