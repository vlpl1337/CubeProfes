package me.serega100.cubecraft.recipe;

import org.bukkit.inventory.ItemStack;


import java.util.ArrayList;
import java.util.List;

public class CubeCraftRecipe implements CubeRecipe {
    private final String id;
    private List<ItemStack> ingredients;
    private ItemStack result;
    private boolean isShaped;

    public CubeCraftRecipe(String id, List<ItemStack> ingredients, ItemStack result, boolean isShaped) {
        this.id = id;
        this.ingredients = ingredients;
        this.result = result;
        this.isShaped = isShaped;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public  ItemStack getIngredient(int number) {
        return ingredients.get(number);
    }

    @Override
    public List<ItemStack> getIngredients() {
        return new ArrayList<>(ingredients);
    }

    @Override
    public boolean isShaped() {
        return this.isShaped;
    }

    @Override
    public void setShaped(boolean shaped) {
        isShaped = shaped;
    }

    @Override
    public  ItemStack getResult() {
        return this.result;
    }
}
