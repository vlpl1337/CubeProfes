package me.serega100.cubecraft.listener;

import com.google.common.collect.Sets;
import me.serega100.cubecraft.CubeCraft;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

public class CraftListener implements Listener {
	public CraftListener(CubeCraft plugin) {
		plugin.getServer().getPluginManager().registerEvents(this, plugin);
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onPrepareCraft(PrepareItemCraftEvent event) {
		CubeCraft.getInstance().getRecipes().parallelStream().filter(wrapper1 -> {
			List<ItemStack> ingredients = wrapper1.getRecipe().getIngredients(),
					matrix = Arrays.asList(event.getInventory().getMatrix());
			if (wrapper1.getRecipe().isShaped())
				return ingredients.equals(matrix);
			else {
				HashMap<ItemStack, Integer> ingredients_num = new HashMap<ItemStack, Integer>();
				HashMap<ItemStack, Integer> matrix_num = new HashMap<ItemStack, Integer>();
				ingredients.parallelStream().filter(item -> item == null ? false : true).forEach(item -> {
						ingredients_num.putIfAbsent(item, 0);
						ingredients_num.computeIfPresent(item, (key, value) -> value++);
				});
				matrix.parallelStream().filter(item -> item == null ? false : true).forEach(item -> {
					matrix_num.putIfAbsent(item, 0);
					matrix_num.computeIfPresent(item, (key, value) -> value++);
				});
				Boolean is_true = false;
				for (ItemStack item : ingredients_num.keySet()) {
					is_true = matrix_num.containsKey(item)
							? matrix_num.get(item)==ingredients_num.get(item)? true : false: false;
					if (!is_true)
						break;
				}
				return is_true;
			}
		}).findFirst().ifPresent(wrapper1 -> {
			String id = wrapper1.getRecipe().getId();
			if (id.equals("book") || id.equals("profes")) {
				event.getInventory().setResult(wrapper1.getRecipe().getResult());
				return;
			}
			if (wrapper1.isAllowDefault() || (wrapper1.isAllowDefault() == false
					&& event.getView().getPlayer().hasPermission(wrapper1.getPermission())))
				event.getInventory().setResult(wrapper1.getRecipe().getResult());
			else
				for (String s : CubeCraft.getInstance().catfile.getEnabledCategories())
					if (CubeCraft.getInstance().catfile.isAllowDefault(s)
							|| (CubeCraft.getInstance().catfile.getCategoryCrafts(s).contains(Integer.parseInt(id))))
						event.getInventory().setResult(wrapper1.getRecipe().getResult());
		});
	}
}
