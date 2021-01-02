package me.serega100.cubecraft.recipe;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

import java.util.List;

public interface CubeRecipe extends Recipe {
    String getId();

    ItemStack getIngredient(int number);

    List<ItemStack> getIngredients();

    boolean isShaped();

    void setShaped(boolean shaped);
}
