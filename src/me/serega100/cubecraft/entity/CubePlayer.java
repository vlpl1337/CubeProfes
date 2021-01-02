package me.serega100.cubecraft.entity;

import org.bukkit.entity.Player;

public class CubePlayer {
    private final Player player;

    public CubePlayer(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean hasAdminPermission() {
        return player.hasPermission("cubecraft.admin");
    }
}
