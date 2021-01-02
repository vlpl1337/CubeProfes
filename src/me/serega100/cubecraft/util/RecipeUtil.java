package me.serega100.cubecraft.util;

import com.google.common.collect.Lists;
import me.serega100.cubecraft.CubeCraft;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class RecipeUtil {
    public static ExistFlag isExists(List<ItemStack> items) {
        if (items.size() != 9) {
            throw new RuntimeException("Items size should be 9, not" + items.size());
        }

        List<Material> materials = items.stream().map(item -> {
            if (item != null) {
                return item.getType();
            } else {
                return null;
            }
        }).collect(Collectors.toList());

        boolean isExists = false;
        boolean isCustom = false;
        for (Iterator<Recipe> it = Bukkit.recipeIterator(); it.hasNext(); ) {
            Recipe recipe = it.next();
            List<Material> ingredients;
            if (recipe instanceof ShapedRecipe) {
                ShapedRecipe shapedRecipe = (ShapedRecipe) recipe;
                ingredients = Lists.newArrayListWithCapacity(9);
                for (String str : shapedRecipe.getShape()) {
                    for (char ch : str.toCharArray()) {
                        ItemStack stack = shapedRecipe.getIngredientMap().get(ch);
                        if (ch == ' ' || stack == null) {
                            ingredients.add(null);
                        } else {
                            ingredients.add(stack.getType());
                        }
                    }
                }
                if (materials.equals(ingredients)) {
                    isExists = true;
                    if (isCubeRecipe(shapedRecipe)) {
                        isCustom = true;
                    }
                }
            } else if (recipe instanceof ShapelessRecipe) {
                ShapelessRecipe shapelessRecipe = (ShapelessRecipe) recipe;
                ingredients = shapelessRecipe.getIngredientList().stream().map(ItemStack::getType)
                        .collect(Collectors.toList());
                List<Material> materials1 = Lists.newArrayList(materials);
                materials1.sort(new MaterialComparator());
                ingredients.sort(new MaterialComparator());
                if (materials1.equals(ingredients)) {
                    isExists = true;
                    if (isCubeRecipe(shapelessRecipe)) {
                        isCustom = true;
                    }
                }
            }
        }

        if (isExists) {
            if (isCustom) {
                return ExistFlag.EXISTS_CUBE;
            } else {
                return ExistFlag.EXISTS;
            }
        } else {
            return ExistFlag.NONE;
        }
    }

    public enum ExistFlag {
        NONE,
        EXISTS,
        EXISTS_CUBE;
    }

    public static boolean isCubeRecipe(ShapelessRecipe recipe) {
        String pluginNamespace = CubeCraft.getInstance().getName().toLowerCase(Locale.ROOT);
        return recipe.getKey().getNamespace().equals(pluginNamespace);
    }

    public static boolean isCubeRecipe(ShapedRecipe recipe) {
        String pluginNamespace = CubeCraft.getInstance().getName().toLowerCase(Locale.ROOT);
        return recipe.getKey().getNamespace().equals(pluginNamespace);
    }

    private static class MaterialComparator implements Comparator<Material> {
        public int compare(Material m1, Material m2) {
            if (m1 != null && m2 != null)
                return m1.compareTo(m2);
            return (m1 == null) ? 1 : -1;
        }
    }

}
