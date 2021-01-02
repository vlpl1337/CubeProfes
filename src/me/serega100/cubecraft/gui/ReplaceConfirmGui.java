package me.serega100.cubecraft.gui;

import fr.minuskube.inv.ClickableItem;
import fr.minuskube.inv.SmartInventory;
import fr.minuskube.inv.content.InventoryContents;
import fr.minuskube.inv.content.InventoryProvider;
import me.serega100.cubecraft.CubeCraft;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class ReplaceConfirmGui implements InventoryProvider {
    private final SmartInventory inventory = SmartInventory.builder()
            .id("cubeCraftConfirm")
            .provider(this)
            .manager(CubeCraft.getInstance().getInventoryManager())
            .size(1, 9)
            .title(ChatColor.GREEN + "Подтверждение замены")
            .build();
    private RecipeEditGui lastGui;

    public ReplaceConfirmGui(RecipeEditGui gui) {
        this.lastGui = gui;
    }
    @Override
    public void init(Player player, InventoryContents contents) {
        contents.set(0, 2, ClickableItem.of(CubeCraft.getInstance().getConfiguration().getDenyButton(), e -> {
            lastGui.open(player);
        }));
        contents.set(0, 4, ClickableItem.empty(CubeCraft.getInstance().getConfiguration().getInfoItem()));
        contents.set(0, 6, ClickableItem.of(CubeCraft.getInstance().getConfiguration().getAgreeButton(), e -> {
            lastGui.complete(player, true);
        }));
    }

    @Override
    public void update(Player player, InventoryContents contents) {

    }

    public void open(Player player) {
        this.inventory.open(player);
    }
}
