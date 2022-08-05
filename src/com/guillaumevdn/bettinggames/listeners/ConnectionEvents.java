package com.guillaumevdn.bettinggames.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.guillaumevdn.bettinggames.data.user.BoardUsersBG;
import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;

/**
 * @author GuillaumeVDN
 */
public class ConnectionEvents implements Listener {

	@EventHandler(priority = EventPriority.LOWEST)
	public void event(PlayerJoinEvent event) {
		Player player = event.getPlayer();

		// init board
		BoardUsersBG.inst().pullElements(BukkitThread.ASYNC, CollectionUtils.asSet(player.getUniqueId()), null);
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void event(PlayerQuitEvent event) {
		Player player = event.getPlayer();
		BoardUsersBG.inst().disposeCacheElement(BukkitThread.ASYNC, player.getUniqueId(), null);  // this also sets bungeecord quests to be disposed later if leader reconnects somewhere else
	}

}
