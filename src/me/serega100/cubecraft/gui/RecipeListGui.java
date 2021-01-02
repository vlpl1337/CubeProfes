package me.serega100.cubecraft.gui;

import fr.minuskube.inv.ClickableItem;
import fr.minuskube.inv.SmartInventory;
import fr.minuskube.inv.content.InventoryContents;
import fr.minuskube.inv.content.InventoryProvider;
import fr.minuskube.inv.content.Pagination;
import fr.minuskube.inv.content.SlotIterator;
import me.serega100.cubecraft.CubeCraft;
import me.serega100.cubecraft.entity.CubePlayer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class RecipeListGui implements InventoryProvider {
    private final SmartInventory inventory = SmartInventory.builder()
            .id("cubeCraftList")
            .provider(this)
            .manager(CubeCraft.getInstance().getInventoryManager())
            .size(4, 9)
            .title(ChatColor.GREEN + "Список крафтов")
            .build();

    @Override
    public void init(Player player, InventoryContents contents) {
        ClickableItem[] items = CubeCraft.getInstance().getRecipes().stream().map(wrapper ->
                ClickableItem.of(wrapper.getRecipe().getResult(), event ->
                        wrapper.getGui().open(player)
        )).toArray(ClickableItem[]::new);

        Pagination pagination = contents.pagination();
        pagination.setItems(items);
        pagination.setItemsPerPage(3 * 7);
        pagination.addToIterator(contents.newIterator(SlotIterator.Type.HORIZONTAL, 0, 0));

        if (!pagination.isFirst()) {
            contents.set(3, 3,
                    ClickableItem.of(CubeCraft.getInstance().getConfiguration().getPrevPageButton(),
                    e -> inventory.open(player, pagination.previous().getPage())));
        }

        if (new CubePlayer(player).hasAdminPermission()) {
            contents.set(3, 4, ClickableItem.of(
                    CubeCraft.getInstance().getConfiguration().getNewButton(),
                    e -> newRecipe(player)));
        }

        if (!pagination.isLast()) {
            contents.set(3, 5,
                    ClickableItem.of(CubeCraft.getInstance().getConfiguration().getNextPageButton(),
                            e -> inventory.open(player, pagination.next().getPage())));
        }
    }

    @Override
    public void update(Player player, InventoryContents contents) {
        // do nothing
    }

    public void open(Player player) {
        inventory.open(player);
    }

    private void newRecipe(Player player) {
        new RecipeEditGui().open(player);
    }
}
