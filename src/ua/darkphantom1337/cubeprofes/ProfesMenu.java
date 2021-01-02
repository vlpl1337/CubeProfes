package ua.darkphantom1337.cubeprofes;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import me.serega100.cubecraft.CubeCraft;

public class ProfesMenu implements Listener {

	private CubeCraft plugin;

	public ProfesMenu(CubeCraft plugin) {
		this.plugin = plugin;
		plugin.getServer().getPluginManager().registerEvents(this, plugin);
	}

	public void openProfesMenu(Player p) {
		Inventory inv = Bukkit.createInventory(null, plugin.getConfiguration().getProfesMenuSlot(),
				plugin.getConfiguration().getProfesMenuName());
		List<String> enabled_categories = plugin.catfile.getEnabledCategories();
		int slot = 0;
		for (String s : enabled_categories) {
			if (plugin.catfile.isAllowDefault(s) || (plugin.catfile.isAllowDefault(s) == false
					&& p.hasPermission(plugin.catfile.getCategoryPermission(s)))) {
				inv.setItem(slot, plugin.catfile.getCategoryItem(s));
				slot++;
			}
		}
		p.openInventory(inv);
	}

	@EventHandler
	public void onMenuClick(InventoryClickEvent e) {
		if (e.getClickedInventory() != null) {
			if (e.getClickedInventory().getSize() == plugin.getConfiguration().getProfesMenuSlot()) {
				if (e.getView().getTitle().equals(plugin.getConfiguration().getProfesMenuName())) {
					if (e.getCurrentItem() != null) {
						for (String s : plugin.catfile.getEnabledCategories()) {
							if (e.getCurrentItem().isSimilar(plugin.catfile.getCategoryItem(s))) {
								e.getWhoClicked().closeInventory();
								plugin.last_cid.put(e.getWhoClicked().getUniqueId(),s);
								plugin.getCraftsGui.openCraftsMenu((Player) e.getWhoClicked(), s);
							}
						}
					}
					e.setCancelled(true);
				}
			}
		}
	}

}
