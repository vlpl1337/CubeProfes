package ua.darkphantom1337.cubeprofes;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import me.serega100.cubecraft.CubeCraft;

public class CategoriesFile {

	private FileConfiguration filecfg;
	private CubeCraft plugin;
	private File file;

	public CategoriesFile(CubeCraft plugin) {
		this.plugin = plugin;
		setupFile();
		if (getFile().isSet("CubeCraft"))
			saveFile();
		else
			firstFill();
	}

	private void setupFile() {
		if (!plugin.getDataFolder().exists()) {
			plugin.getDataFolder().mkdir();
		}
		file = new File(plugin.getDataFolder(), "categories.yml");
		if (!file.exists()) {
			try {
				file.createNewFile();
			} catch (IOException localIOException) {
			}
		}
		new YamlConfiguration();
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private FileConfiguration getFile() {
		return filecfg;
	}

	public void saveFile() {
		try {
			filecfg.save(file);
		} catch (IOException localIOException) {
		}
	}

	public void reloadFile() {
		new YamlConfiguration();
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private void firstFill() {
		getFile().set("CubeCraft", " File: categories.yml || Author: DarkPhantom1337");
		getFile().set("EnabledCategories", new ArrayList<String>());
		getFile().set("DisabledCrafts", Arrays.asList("diamond_chestplate"));
		saveFile();
	}

	public Boolean isSet(String cid) {
		return getFile().isSet(cid + ".Name");
	}
	
	public List<String> getDisabledCrafts(){
		return getFile().getStringList("DisabledCrafts");
	}

	public Boolean isAllowDefault(String cid) {
		return !getFile().isSet(cid + ".Permission");
	}

	public void saveCategory(String cid, String name, String material, Boolean allow_default, String perm) {
		getFile().set(cid + ".Name", name);
		getFile().set(cid + ".Lore", new ArrayList<String>());
		getFile().set(cid + ".Material", material);
		if (!allow_default)
			getFile().set(cid + ".Permission", perm);
		getFile().set(cid + ".CraftsMenuName", "§eКрафты профессии " + name);
		getFile().set(cid + ".CraftsMenuSlot", 9);
		getFile().set(cid + ".Crafts", new ArrayList<Integer>());
		saveFile();
		enableCategory(cid);
	}

	public List<String> getEnabledCategories() {
		return getFile().getStringList("EnabledCategories");
	}

	public String getCategoryName(String cid) {
		return getFile().getString(cid + ".Name");
	}

	public Material getCategoryMaterial(String cid) {
		return Material.valueOf(getFile().getString(cid + ".Material"));
	}

	public List<Integer> getCategoryCrafts(String cid) {
		return getFile().getIntegerList(cid + ".Crafts");
	}
	
	public String getCraftsMenuName(String cid) {
		return getFile().getString(cid + ".CraftsMenuName");
	}
	public Integer getCraftsMenuSlot(String cid) {
		return getFile().getInt(cid + ".CraftsMenuSlot");
	}

	public String getCategoryPermission(String cid) {
		return getFile().getString(cid + ".Permission");
	}

	public void enableCategory(String cid) {
		List<String> en = getEnabledCategories();
		en.add(cid);
		getFile().set("EnabledCategories", en);
		saveFile();
	}
	
	public void addCraftToCategory(String cid, Integer craftid) {
		List<Integer> cr = getCategoryCrafts(cid);
		if (!cr.contains(craftid))
		cr.add(craftid);
		getFile().set(cid + ".Crafts", cr);
		saveFile();
	}
	
	public void removeCraftToCategory(String cid, Integer craftid) {
		List<Integer> cr = getCategoryCrafts(cid);
		cr.remove(craftid);
		getFile().set(cid + ".Crafts", cr);
		saveFile();
	}

	public ItemStack getCategoryItem(String cid) {
		ItemStack item = new ItemStack(getCategoryMaterial(cid));
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(getCategoryName(cid));
		item.setItemMeta(meta);
		return item;
	}

	public void deleteCategory(String cid) {
		getFile().set(cid, null);
		saveFile();
	}

	public void disableCategory(String cid) {
		List<String> en = getEnabledCategories();
		en.remove(cid);
		getFile().set("EnabledCategories", en);
		saveFile();
	}
}
