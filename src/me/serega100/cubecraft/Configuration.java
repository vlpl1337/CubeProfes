package me.serega100.cubecraft;

import me.serega100.cubecraft.util.MessageUtil;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Configuration {
    private ItemStack backButton;
    private ItemStack editButton;
    private ItemStack completeEditButton;
    private ItemStack cancelButton;
    private ItemStack shapedButton;
    private ItemStack shapelessButton;
    private ItemStack prevPageButton;
    private ItemStack nextPageButton;
    private ItemStack newButton;
    private ItemStack removeButton;
    private ItemStack copyButton;
    private ItemStack infoItem;
    private ItemStack agreeButton;
    private ItemStack denyButton;

    private String successEditMessage;
    private String removeMessage;
    private String profesMenuName;
    private Integer profesMenuSlot;

    Configuration() {
        loadParams(CubeCraft.getInstance().getConfig());
    }

    public void reload() {
        CubeCraft.getInstance().reloadConfig();
        loadParams(CubeCraft.getInstance().getConfig());
    }

    private void loadParams(FileConfiguration config) {
        backButton = getItemStack(config.getString("material.back"));
        editButton = getItemStack(config.getString("material.edit"));
        completeEditButton = getItemStack(config.getString("material.complete-edit"));
        cancelButton= getItemStack(config.getString("material.cancel"));
        shapedButton = getItemStack(config.getString("material.shaped"));
        shapelessButton = getItemStack(config.getString("material.shapeless"));
        prevPageButton = getItemStack(config.getString("material.prev-page"));
        nextPageButton = getItemStack(config.getString("material.next-page"));
        newButton = getItemStack(config.getString("material.new"));
        removeButton = getItemStack(config.getString("material.remove"));
        copyButton = getItemStack(config.getString("material.copy"));
        infoItem = getItemStack(config.getString("material.replace-info"));
        agreeButton = getItemStack(config.getString("material.agree"));
        denyButton = getItemStack(config.getString("material.deny"));

        setDisplayName(backButton, config.getString("text.back"));
        setDisplayName(editButton, config.getString("text.edit"));
        setDisplayName(completeEditButton, config.getString("text.complete-edit"));
        setDisplayName(cancelButton, config.getString("text.cancel"));
        setDisplayName(shapedButton, config.getString("text.shaped"));
        setDisplayName(shapelessButton, config.getString("text.shapeless"));
        setLore(shapedButton, Collections.singletonList(config.getString("text.click-to-switch")));
        setLore(shapelessButton, Collections.singletonList(config.getString("text.click-to-switch")));
        setDisplayName(prevPageButton, config.getString("text.prev-page"));
        setDisplayName(nextPageButton, config.getString("text.next-page"));
        setDisplayName(newButton, config.getString("text.new"));
        setDisplayName(removeButton, config.getString("text.remove"));
        setDisplayName(copyButton, config.getString("text.copy"));
        setDisplayName(agreeButton, config.getString("text.agree"));
        setDisplayName(denyButton, config.getString("text.deny"));

        setDisplayName(infoItem, config.getString("text.replace_info_name"));
        setLore(infoItem, config.getStringList("text.replace_info_lore"));

        successEditMessage = handleMessage(config.getString("message.success-edit"));
        removeMessage = handleMessage(config.getString("message.remove"));
        profesMenuName = handleMessage(config.getString("ProfesMenu.Name"));
        profesMenuSlot = config.getInt("ProfesMenu.Slot");
    }

    private ItemStack getItemStack(String strMaterial) {
        Objects.requireNonNull(strMaterial);
        Material material;
        try {
            material = Material.valueOf(strMaterial.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new RuntimeException("Material '" + strMaterial + "' doesn't exists", e);
        }
        return new ItemStack(material);
    }

    private String handleMessage(String str) {
        return MessageUtil.handleColors(str);
    }
    public String getProfesMenuName() {
    	return profesMenuName;
    }
    
    public Integer getProfesMenuSlot() {
    	return profesMenuSlot;
    }

    private void setDisplayName(ItemStack stack, String displayName) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            CubeCraft.getInstance().getLogger().info("Material '" + stack.getType() + "' can't have a display name.");
            return;
        }
        meta.setDisplayName(MessageUtil.handleColors(displayName));
        stack.setItemMeta(meta);
    }

    private void setLore(ItemStack stack, List<String> lore) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            CubeCraft.getInstance().getLogger().info("Material '" + stack.getType() + "' can't have a display name.");
            return;
        }
        lore.forEach(MessageUtil::handleColors);
        meta.setLore(lore);
        stack.setItemMeta(meta);
    }


    public ItemStack getBackButton() {
        return backButton;
    }

    public ItemStack getEditButton() {
        return editButton;
    }

    public ItemStack getCompleteEditButton() {
        return completeEditButton;
    }

    public ItemStack getCancelButton() {
        return cancelButton;
    }

    public ItemStack getShapedButton() {
        return shapedButton;
    }

    public ItemStack getShapelessButton() {
        return shapelessButton;
    }

    public ItemStack getPrevPageButton() {
        return prevPageButton;
    }

    public ItemStack getNextPageButton() {
        return nextPageButton;
    }

    public ItemStack getNewButton() {
        return newButton;
    }

    public ItemStack getRemoveButton() {
        return removeButton;
    }

    public ItemStack getCopyButton() {
        return copyButton;
    }

    public String getSuccessEditMessage() {
        return successEditMessage;
    }

    public String getRemoveMessage() {
        return removeMessage;
    }

    public ItemStack getAgreeButton() {
        return agreeButton;
    }

    public ItemStack getDenyButton() {
        return denyButton;
    }

    public ItemStack getInfoItem() {
        return infoItem;
    }
}
