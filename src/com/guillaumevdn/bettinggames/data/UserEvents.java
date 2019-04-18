package com.guillaumevdn.bettinggames.data;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.guillaumevdn.bettinggames.BettingGames;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataManager.Callback;
import com.guillaumevdn.gcore.lib.event.UserDataProfileChangedEvent;

public class UserEvents implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST)
	public void event(PlayerJoinEvent event) {
		joinUser(event.getPlayer());
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void event(UserDataProfileChangedEvent event) {
		UserInfo user = event.getUser();
		Player player = user.toPlayer();
		if (player != null) {
			// unregister user
			quitUser(player);
			// register user
			joinUser(player);
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void event(PlayerQuitEvent event) {
		quitUser(event.getPlayer());
	}

	private void joinUser(final Player player) {
		final BGUser user = new BGUser(new UserInfo(player));
		BettingGames.inst().getData().getUsers().online.put(player.getUniqueId(), user);
		user.pullAsync(new Callback() {
			@Override
			public void callback() {
				user.notifyWithdrawal();
			}
		});
	}

	private void quitUser(final Player player) {
		if (BettingGames.inst().getData().getUsers().online.containsKey(player.getUniqueId())) {
			BettingGames.inst().getData().getUsers().online.remove(player.getUniqueId());
		}
	}

}
