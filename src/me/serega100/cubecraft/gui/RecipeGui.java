package me.serega100.cubecraft.gui;

import fr.minuskube.inv.ClickableItem;
import fr.minuskube.inv.SmartInventory;
import fr.minuskube.inv.content.InventoryContents;
import fr.minuskube.inv.content.InventoryProvider;
import fr.minuskube.inv.content.SlotIterator;
import me.serega100.cubecraft.CubeCraft;
import me.serega100.cubecraft.entity.CubePlayer;
import me.serega100.cubecraft.recipe.CubeRecipe;
import me.serega100.cubecraft.recipe.RecipeWrapper;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

public class RecipeGui implements InventoryProvider {
	private final SmartInventory inventory;
	private final RecipeWrapper wrapper;

	public RecipeGui(RecipeWrapper wrapper) {
		this.inventory = SmartInventory.builder().id("cubeCraftRecipe").provider(this)
				.manager(CubeCraft.getInstance().getInventoryManager()).size(6, 9).title("Меню предмета").build();
		this.wrapper = wrapper;
	}

	@Override
	public void init(Player player, InventoryContents contents) {
		for (int iRow = 1; iRow <= 3; iRow++) {
			for (int iColumn = 2; iColumn <= 4; iColumn++) {
				int num = (iRow - 1) * 3 + (iColumn - 2);
				ItemStack ing = wrapper.getRecipe().getIngredient(num);
				contents.set(iRow, iColumn, ClickableItem.empty(ing));
			}
		}

		contents.set(2, 6, ClickableItem.empty(wrapper.getRecipe().getResult()));
		contents.set(5, 1, ClickableItem.of(CubeCraft.getInstance().getConfiguration().getBackButton(), e -> {
			CubeCraft.getInstance().getRecipeListGui().open(player);
		}));

		if (new CubePlayer(player).hasAdminPermission()) {
			contents.set(5, 3, ClickableItem.of(CubeCraft.getInstance().getConfiguration().getEditButton(), e -> {
				new RecipeEditGui(wrapper).open(player);
			}));
			contents.set(5, 5, ClickableItem.of(CubeCraft.getInstance().getConfiguration().getCopyButton(), e -> {
				CubeRecipe recipe = wrapper.getRecipe();
				new RecipeEditGui(recipe.getIngredients(), recipe.getResult(), recipe.isShaped()).open(player);
			}));
			contents.set(5, 7, ClickableItem.of(CubeCraft.getInstance().getConfiguration().getRemoveButton(), e -> {
				CubeCraft.getInstance().removeRecipe(wrapper);
				CubeCraft.getInstance().getRecipeListGui().open(player);
				player.sendMessage(CubeCraft.getInstance().getConfiguration().getRemoveMessage());
			}));
		}

		SlotIterator iterator = contents.newIterator(SlotIterator.Type.HORIZONTAL, 0, 0);
		while (!iterator.ended()) {
			iterator.next();
			Optional<ClickableItem> item = iterator.get();
			if (!item.isPresent()) {
				contents.set(iterator.row(), iterator.column(),
						ClickableItem.empty(new ItemStack(Material.GRAY_STAINED_GLASS_PANE)));
			}
		}
	}

	@Override
	public void update(Player player, InventoryContents contents) {
		// ignored
	}

	public void open(Player player) {
		inventory.open(player);
	}

	public RecipeWrapper getWrapper() {
		return wrapper;
	}
}
