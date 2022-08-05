package com.guillaumevdn.bettinggames.lib.game.types;

import java.util.Set;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * @author GuillaumeVDN
 */
public abstract class GameActive {

	private final UUID uuid = UUID.randomUUID();
	private final GameHub hub;

	public GameActive(GameHub hub) {
		this.hub = hub;
	}

	// ----- 

	public UUID getUniqueId() {
		return uuid;
	}

	public final GameHub getHub() {
		return hub;
	}

	public abstract void refocusPlayer(Player player);
	public abstract Set<OfflinePlayer> getPlayers();

	// ----- control

	public abstract void start();
	public abstract void cancel();

	// ----- player control

	public void onPlayerDisconnect(Player player) {
	}

}
