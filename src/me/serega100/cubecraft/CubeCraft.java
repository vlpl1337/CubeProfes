package me.serega100.cubecraft;

import fr.minuskube.inv.InventoryManager;
import me.serega100.cubecraft.gui.RecipeListGui;
import me.serega100.cubecraft.listener.CraftListener;
import me.serega100.cubecraft.listener.PlayerListener;
import me.serega100.cubecraft.listener.RecipeEditListener;
import me.serega100.cubecraft.recipe.CubeRecipe;
import me.serega100.cubecraft.recipe.RecipeWrapper;
import ua.darkphantom1337.cubeprofes.CategoriesFile;
import ua.darkphantom1337.cubeprofes.CraftsMenu;
import ua.darkphantom1337.cubeprofes.ProfesMenu;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class CubeCraft extends JavaPlugin {
	private static CubeCraft instance;
	private InventoryManager inventoryManager;
	private List<RecipeWrapper> recipes;
	private RecipeListGui recipeListGui;
	private Configuration configuration;
	private RecipeWrapper recipeBookWrapper;
	private RecipeWrapper ProfesBookWrapper;
	public CategoriesFile catfile;
	public ProfesMenu getProfesGui;
	public CraftsMenu getCraftsGui;
	public HashMap<UUID, String> last_cid = new HashMap<UUID, String>();

	public HashMap<ItemStack, CubeRecipe> results = new HashMap<ItemStack, CubeRecipe>();

	@Override
	public void onEnable() {
		instance = this;
		saveDefaultConfig();
		this.configuration = new Configuration();
		this.catfile = new CategoriesFile(this);
		this.getProfesGui = new ProfesMenu(this);
		this.getCraftsGui = new CraftsMenu(this);
		this.inventoryManager = new InventoryManager(this);
		this.inventoryManager.init();
		loadRecipes();
		loadRecipesResult();
		loadRecipeBook();
		loadProfesBook();
		new RecipeEditListener(this);
		new PlayerListener(this);
		new CraftListener(this);
		this.recipeListGui = new RecipeListGui();
		Iterator<Recipe> it = getServer().recipeIterator();
		Recipe recipe;

		while (it.hasNext()) {	
			recipe = it.next();
			for (String s : catfile.getDisabledCrafts()) {
				if (recipe != null && recipe.getResult().getType() == Material.valueOf(s.toUpperCase())) {
					it.remove();
					getServer().removeRecipe(new NamespacedKey(this, s.toLowerCase()));
					getLogger().info("->> Disabled craft: " + s);
				}
			}
		}

		Bukkit.getConsoleSender()
				.sendMessage("§a[§eCubeCraft§a] §f-> §aPlugin succesfully enabled! // by Darkphantom1337, 2021");
	}

	public void reload() {
		this.configuration.reload();
		this.catfile.reloadFile();
		recipes.forEach(RecipeWrapper::reload);
		loadRecipeBook();
		loadProfesBook();
		this.getLogger().info("Plugin reloaded!");
	}

	private void loadRecipes() {
		this.recipes = new ArrayList<>();

		// Recipe book loading
		File recipeFolder = new File(getDataFolder() + File.separator + "recipes");
		if (!recipeFolder.exists())
			recipeFolder.mkdir();
		File recipeBookFile = new File(recipeFolder, "recipe_book.yml");
		File recipeProfesBookFile = new File(recipeFolder, "recipe_profes.yml");

		if (!recipeBookFile.exists()) {
			saveResource("recipes" + File.separator + "recipe_book.yml", false);
		}
		if (!recipeProfesBookFile.exists()) {
			saveResource("recipes" + File.separator + "recipe_profes.yml", false);
		}

		// Load recipes from folder
		for (File fileEntry : recipeFolder.listFiles()) {
			if (fileEntry.getName().startsWith("recipe_") && fileEntry.getName().endsWith(".yml")) {
				String id = fileEntry.getName().replace("recipe_", "").replace(".yml", "");
				recipes.add(RecipeWrapper.loadRecipe(id));
			}
		}
	}

	private void loadRecipesResult() {
		for (RecipeWrapper rw : recipes) {
			CubeRecipe cr = rw.getRecipe();
			results.put(cr.getResult(), cr);
		}
	}

	private void loadRecipeBook() {
		this.recipeBookWrapper = recipes.stream().filter(wrapper -> wrapper.getRecipe().getId().equals("book"))
				.findFirst().get();
	}

	private void loadProfesBook() {
		this.ProfesBookWrapper = recipes.stream().filter(wrapper -> wrapper.getRecipe().getId().equals("profes"))
				.findFirst().get();
	}

	public InventoryManager getInventoryManager() {
		return inventoryManager;
	}

	public Configuration getConfiguration() {
		return configuration;
	}

	public List<RecipeWrapper> getRecipes() {
		return recipes;
	}

	public void removeRecipe(RecipeWrapper wrapper) {
		String id = wrapper.getRecipe().getId();
		if (!id.equals("book") && !id.equals("profes")) {
			results.remove(wrapper.getRecipe().getResult());
			for (String s : catfile.getEnabledCategories()) {
				if (catfile.getCategoryCrafts(s).contains(Integer.parseInt(id))) {
					catfile.removeCraftToCategory(s, Integer.parseInt(id));
				}
			}
		}
		wrapper.onRemove();
		recipes.removeIf(wrapper::equals);
	}

	public RecipeListGui getRecipeListGui() {
		return recipeListGui;
	}

	public ItemStack getRecipeBook() {
		return recipeBookWrapper.getRecipe().getResult();
	}

	public ItemStack getProfesBook() {
		return ProfesBookWrapper.getRecipe().getResult();
	}

	public static CubeCraft getInstance() {
		return instance;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (sender.hasPermission("cubecraft.admin")) {
			if (args.length == 0) {
				if (!(sender instanceof Player)) {
					sender.sendMessage(ChatColor.RED + "Только для игроков!!");
					return true;
				}
				Player player = (Player) sender;
				recipeListGui.open(player);
			}
			if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
				this.reload();
				sender.sendMessage("§aПлагин перезагружен!");
			}
		}
		if (args.length == 4 && args[0].equalsIgnoreCase("create") && sender.hasPermission("cubecraft.create")) {
			String id = args[1], name = args[2].replaceAll("&", "§").replaceAll("_", " "), mat = args[3].toUpperCase();
			if (!catfile.isSet(id)) {
				if (isCorrectMaterial(mat)) {
					catfile.saveCategory(id, name, mat, true, null);
					sender.sendMessage("§e[CubeCraft] §f-> §aКатегория " + id + "(" + name + "§a (" + mat
							+ ")) успешно создана и доступна всем по умолчанию!");
					return false;
				} else {
					sender.sendMessage(
							"§e[CubeCraft] §f-> §cМатериала " + mat + " не существует либо он указан с ошибками!");
					return false;
				}
			} else {
				sender.sendMessage(
						"§e[CubeCraft] §f-> §cID " + id + " уже занято :-( Придумайте другой и повторите попытку!");
				return false;
			}
		}
		if (args.length == 5 && args[0].equalsIgnoreCase("create") && sender.hasPermission("cubecraft.create")) {
			String id = args[1], name = args[2].replaceAll("&", "§").replaceAll("_", " "), mat = args[3].toUpperCase(),
					perm = args[4];
			if (!catfile.isSet(id)) {
				if (isCorrectMaterial(mat)) {
					catfile.saveCategory(id, name, mat, false, perm);
					sender.sendMessage("§e[CubeCraft] §f-> §aКатегория " + id + "(" + name + "§a (" + mat
							+ ")) успешно создана и доступна всем у кого есть право §e" + perm);
					return true;
				} else {
					sender.sendMessage(
							"§e[CubeCraft] §f-> §cМатериала " + mat + " не существует либо он указан с ошибками!");
					return false;
				}
			} else {
				sender.sendMessage(
						"§e[CubeCraft] §f-> §cID " + id + " уже занято :-( Придумайте другой и повторите попытку!");
				return false;
			}
		}
		if (args.length == 2) {
			if (args[0].equalsIgnoreCase("enable") && sender.hasPermission("cubecraft.enable")) {
				String id = args[1];
				if (catfile.isSet(id)) {
					catfile.enableCategory(id);
					sender.sendMessage(
							"§e[CubeCraft] §f-> §aКатегория " + id + " включена и теперь доступна в книгах!");
					return true;
				} else {
					sender.sendMessage("§e[CubeCraft] §f-> §cКатегории с ID " + id + "  не существует!");
					return false;
				}
			}
			if (args[0].equalsIgnoreCase("disable") && sender.hasPermission("cubecraft.disable")) {
				String id = args[1];
				if (catfile.isSet(id)) {
					catfile.disableCategory(id);
					sender.sendMessage("§e[CubeCraft] §f-> §aКатегория " + id + " выключена и НЕ доступна в книгах!");
					return true;
				} else {
					sender.sendMessage("§e[CubeCraft] §f-> §cКатегории с ID " + id + "  не существует!");
					return false;
				}
			}
			if (args[0].equalsIgnoreCase("delete") && sender.hasPermission("cubecraft.delete")) {
				String id = args[1];
				if (catfile.isSet(id)) {
					catfile.deleteCategory(id);
					sender.sendMessage("§e[CubeCraft] §f-> §aКатегория " + id + " удалена!");
					return true;
				} else {
					sender.sendMessage("§e[CubeCraft] §f-> §cКатегории с ID " + id + "  не существует!");
					return false;
				}
			}

			if (args[0].equalsIgnoreCase("add") && sender.hasPermission("cubecraft.add") && sender instanceof Player) {
				String id = args[1];
				if (catfile.isSet(id)) {
					Player p = (Player) sender;
					if (p.getInventory().getItemInMainHand() != null
							&& p.getInventory().getItemInMainHand().getType() != Material.AIR) {
						ItemStack item = p.getInventory().getItemInMainHand();
						for (ItemStack i : results.keySet()) {
							if (item.isSimilar(i)) {
								if (results.get(item) != null) {
									catfile.addCraftToCategory(id, Integer.parseInt(results.get(item).getId()));
									sender.sendMessage("§e[CubeCraft] §f-> §aКрафт "
											+ item.getItemMeta().getDisplayName() + " §aдобавлен в категорию " + id);
									return true;
								} else {
									sender.sendMessage("§e[CubeCraft] §f-> §cПредмет в вашей руке уже не крафтится.");
									return false;
								}
							}
						}
						sender.sendMessage(
								"§e[CubeCraft] §f-> §cПредмет в вашей руке не пренадлежит к крафтам из этого плагина!");
						return false;
					} else {
						sender.sendMessage("§e[CubeCraft] §f-> §cВ вашей руке нету предмета :-(");
						return false;
					}
				} else {
					sender.sendMessage("§e[CubeCraft] §f-> §cКатегории с ID " + id + "  не существует!");
					return false;
				}
			}
			if (args[0].equalsIgnoreCase("remove") && sender.hasPermission("cubecraft.remove")
					&& sender instanceof Player) {
				String id = args[1];
				if (catfile.isSet(id)) {
					Player p = (Player) sender;
					if (p.getInventory().getItemInMainHand() != null
							&& p.getInventory().getItemInMainHand().getType() != Material.AIR) {
						ItemStack item = p.getInventory().getItemInMainHand();
						if (results.containsKey(item)) {
							catfile.removeCraftToCategory(id, Integer.parseInt(results.get(item).getId()));
							sender.sendMessage("§e[CubeCraft] §f-> §aКрафт " + item.getItemMeta().getDisplayName()
									+ " §aдобавлен в категорию " + id);
							return true;
						} else {
							sender.sendMessage(
									"§e[CubeCraft] §f-> §cПредмет в вашей руке не пренадлежит к крафтам из этого плагина!");
							return false;
						}
					} else {
						sender.sendMessage("§e[CubeCraft] §f-> §cВ вашей руке нету предмета :-(");
						return false;
					}
				} else {
					sender.sendMessage("§e[CubeCraft] §f-> §cКатегории с ID " + id + "  не существует!");
					return false;
				}
			}
		}
		if (args.length == 3) {
			if (args[0].equalsIgnoreCase("add") && sender.hasPermission("cubecraft.add") && sender instanceof Player) {
				String id = args[1], perm = args[2];
				if (catfile.isSet(id)) {
					Player p = (Player) sender;
					if (p.getInventory().getItemInMainHand() != null
							&& p.getInventory().getItemInMainHand().getType() != Material.AIR) {
						ItemStack item = p.getInventory().getItemInMainHand();
						if (results.containsKey(item)) {
							if (results.get(item) != null) {
								RecipeWrapper.loadRecipe(results.get(item).getId()).setPermission(perm);
								catfile.addCraftToCategory(id, Integer.parseInt(results.get(item).getId()));
								sender.sendMessage("§e[CubeCraft] §f-> §aКрафт " + item.getItemMeta().getDisplayName()
										+ " §aдобавлен в категорию " + id + " и для него установлено право доступа "
										+ perm);
								return true;
							} else {
								sender.sendMessage("§e[CubeCraft] §f-> §cПредмет в вашей руке уже не крафтится.");
								return false;
							}
						} else {
							sender.sendMessage(
									"§e[CubeCraft] §f-> §cПредмет в вашей руке не пренадлежит к крафтам из этого плагина!");
							return false;
						}
					} else {
						sender.sendMessage("§e[CubeCraft] §f-> §cВ вашей руке нету предмета :-(");
						return false;
					}
				} else {
					sender.sendMessage("§e[CubeCraft] §f-> §cКатегории с ID " + id + "  не существует!");
					return false;
				}
			}
		}
		return true;
	}

	public Boolean isCorrectMaterial(String mat) {
		try {
			Material ma = Material.valueOf(mat);
			if (ma != null)
				return true;
			return false;
		} catch (Exception e) {
			return false;
		}
	}
}
