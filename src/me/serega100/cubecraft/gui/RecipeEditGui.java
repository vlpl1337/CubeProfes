package me.serega100.cubecraft.gui;

import com.google.common.collect.Lists;
import me.serega100.cubecraft.CubeCraft;
import me.serega100.cubecraft.recipe.CubeCraftRecipe;
import me.serega100.cubecraft.recipe.CubeRecipe;
import me.serega100.cubecraft.recipe.RecipeWrapper;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class RecipeEditGui implements InventoryHolder {
    private static final int INVENTORY_SIZE = 6 * 9;
    private final Inventory inventory;
    private  RecipeWrapper wrapper;
    private boolean shaped;

    public RecipeEditGui() {
        this.inventory = Bukkit.createInventory(this, INVENTORY_SIZE, "Редактирование крафта");
        this.wrapper = null;
        this.shaped = true;
        inventory.setItem(47, CubeCraft.getInstance().getConfiguration().getCancelButton());
        inventory.setItem(51, CubeCraft.getInstance().getConfiguration().getCompleteEditButton());
        //inventory.setItem(53, CubeCraft.getInstance().getConfiguration().getSetPermButton());
        updateShapedStatus();
        fillBorders();
    }

    public RecipeEditGui(RecipeWrapper wrapper) {
        this();
        if (wrapper != null) {
            this.wrapper = wrapper;
            CubeRecipe recipe = wrapper.getRecipe();
            this.shaped = recipe.isShaped();
            updateShapedStatus();

            int slot = 11;
            for (int iRow = 0; iRow < 3; iRow++) {
                for (int iColumn = 0; iColumn < 3; iColumn++) {
                    int num = 3 * iRow + iColumn;
                    ItemStack ing = recipe.getIngredient(num);
                    inventory.setItem(slot, ing);
                    slot += 1;
                }
                slot += 6;
            }
            inventory.setItem(24, recipe.getResult());
        }
    }

    public RecipeEditGui(List<ItemStack> ingredients, ItemStack result, boolean shaped) {
        this();
        this.shaped = shaped;
        updateShapedStatus();
        int slot = 11;
        for (int iRow = 0; iRow < 3; iRow++) {
            for (int iColumn = 0; iColumn < 3; iColumn++) {
                int num = 3 * iRow + iColumn;
                inventory.setItem(slot, ingredients.get(num));
                slot += 1;
            }
            slot += 6;
        }
        inventory.setItem(24, result);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    public boolean isShaped() {
        return shaped;
    }

    public void switchShaped() {
        this.shaped = !shaped;
        updateShapedStatus();
    }

    public void complete(Player player, boolean confirmed) {
        player.closeInventory();

        List<ItemStack> ingredients = Lists.newArrayListWithCapacity(9);
        int slot = 11;
        for (int iRow = 0; iRow < 3; iRow++) {
            for (int iColumn = 0; iColumn < 3; iColumn++) {
                ingredients.add(inventory.getItem(slot));
                slot += 1;
            }
            slot += 6;
        }

        if (ingredients.stream().noneMatch(p -> p != null && p.getType() != Material.AIR)) {
            player.sendMessage(ChatColor.RED + "Ошибка");
            this.open(player);
            return;
        }

        ItemStack result = inventory.getItem(24);
        if (result == null) {
            player.sendMessage(ChatColor.RED + "Установите результат");
            this.open(player);
            return;
        }

        String id;
        if (wrapper != null) {
            id = wrapper.getRecipe().getId();
        } else {
            id = RecipeWrapper.generateId();
        }

        CubeRecipe newRecipe = new CubeCraftRecipe(id, ingredients, result, shaped);
        if (wrapper != null) {
            wrapper.setRecipe(newRecipe);
        } else {
            wrapper = RecipeWrapper.createWrapper(newRecipe);
        }
        CubeCraft.getInstance().results.put(newRecipe.getResult(), newRecipe);
        player.sendMessage(CubeCraft.getInstance().getConfiguration().getSuccessEditMessage());
        CubeCraft.getInstance().getRecipeListGui().open(player);
    }

    public void complete(Player player) {
        complete(player, false);
    }

    public void cancel(Player editor) {
        editor.closeInventory();
        if (wrapper != null) {
            wrapper.getGui().open(editor);
        } else {
            CubeCraft.getInstance().getRecipeListGui().open(editor);
        }
    }

    public boolean isBorder(int slot) {
        if (slot >= 54 || slot == 24 || slot == 47 || slot == 49 || slot == 51 || slot == 53) return false;
        int x = slot % 9;
        int y = slot / 9;
        return (x <= 1 || x >= 5 || y == 0 || y >= 4);
    }

    private void fillBorders() {
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            if (isBorder(i)) {
                inventory.setItem(i, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));
            }
        }
    }

    private void updateShapedStatus() {
        if (shaped) {
            inventory.setItem(49, CubeCraft.getInstance().getConfiguration().getShapedButton());
        } else {
            inventory.setItem(49, CubeCraft.getInstance().getConfiguration().getShapelessButton());
        }
    }

}
