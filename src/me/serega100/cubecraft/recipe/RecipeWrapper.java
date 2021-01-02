package me.serega100.cubecraft.recipe;

import com.google.common.collect.Lists;
import me.serega100.cubecraft.CubeCraft;
import me.serega100.cubecraft.gui.RecipeGui;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class RecipeWrapper {
    private CubeRecipe recipe;
    private RecipeGui gui;
    private File configFile;
    private FileConfiguration config;
    private Boolean allow_default = true;
    private String permission = null;
    private RecipeWrapper(String id) {
        this.gui = new RecipeGui(this);
        loadConfig(id);
        loadConfigRecipe(id);
    }

    private RecipeWrapper(CubeRecipe recipe) {
        this.gui = new RecipeGui(this);
        loadConfig(recipe.getId());
        setRecipe(recipe);
    }

    public void reload() {
        String id = recipe.getId();
        loadConfig(id);
        loadConfigRecipe(id);
    }

    public void onRemove() {
        configFile.delete();
    }

    public CubeRecipe getRecipe() {
        return recipe;
    }
    
    public Boolean isAllowDefault() {
    	return this.allow_default;
    }
    
    public String getPermission() {
    	return permission;
    }

    public void setRecipe(CubeRecipe recipe) {
        this.recipe = recipe;
        saveConfig();
    }

    public RecipeGui getGui() {
        return gui;
    }
    
    public void setPermission(String perm) {
    	this.allow_default = false;
    	this.permission = perm;
    	config.set("recipe.permission", perm);
    	saveConfig();
    }

    private void loadConfig(String id) {
        String folderName = CubeCraft.getInstance().getDataFolder() + File.separator + "recipes";
        String fileName = "recipe_" + id + ".yml";
        this.configFile = new File(folderName, fileName);
        if (!configFile.exists()) {
            configFile.getParentFile().mkdirs();
            try {
                configFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        this.config = new YamlConfiguration();
        
        try {
            this.config.load(configFile);
        } catch (IOException | InvalidConfigurationException e) {
            e.printStackTrace();
        }
        if (config.isSet("recipe.permission")) {
        	this.allow_default = false;
        	this.permission = config.getString("recipe.permission");
        }
    }

    private void loadConfigRecipe(String id) {
        boolean shaped = config.getBoolean("recipe.shaped");
        List<ItemStack> ingredients = Lists.newArrayListWithCapacity(9);
        for (int i = 0; i < 9; i++) {
            ingredients.add(config.getItemStack("recipe.ingredient" + i));
        }
        ItemStack result = config.getItemStack("recipe.result");
        Objects.requireNonNull(result);
        this.recipe = new CubeCraftRecipe(id, ingredients, result, shaped);
    }

    private void saveConfig() {
        config.set("recipe.shaped", recipe.isShaped());
        for (int i = 0; i < 9; i++) {
            config.set("recipe.ingredient" + i, recipe.getIngredient(i));
        }
        config.set("recipe.result", recipe.getResult());
        if (this.allow_default == false && this.permission != null) {
        	config.set("recipe.permission", this.permission);
        }
        try {
            config.save(configFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RecipeWrapper wrapper = (RecipeWrapper) o;
        return recipe.getId().equals(wrapper.recipe.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(recipe.getId());
    }

    public static RecipeWrapper loadRecipe(String id) {
        return new RecipeWrapper(id);
    }

    public static RecipeWrapper createWrapper(CubeRecipe recipe) {
        RecipeWrapper wrapper = new RecipeWrapper(recipe);
        CubeCraft.getInstance().getRecipes().add(wrapper);
        return wrapper;
    }

    public static synchronized String generateId() {
        int newId = 1;
        while (true){
            String folderName = CubeCraft.getInstance().getDataFolder() + File.separator + "recipes";
            String fileName = "recipe_" + newId + ".yml";
            File configFile = new File(folderName, fileName);
            if (!configFile.exists()) {
                break;
            } else {
                newId++;
            }
        }
        return String.valueOf(newId);
    }
}
