package com.guillaumevdn.bettinggames.data.user.setting;

import java.util.function.BiConsumer;
import java.util.function.Predicate;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.data.user.UserBG;

/**
 * @author GuillaumeVDN
 */
public enum ToggleSetting {

	// TODO : toggle settings ; add those by default in the main GUI ('setting' tab)

	WIN_NOTIFICATIONS(UserBG::isWinNotificationsToggle, (user, player) -> {
		user.setWinNotificationsToggle(!user.isWinNotificationsToggle());
	}),
	LOSE_NOTIFICATIONS(UserBG::isLoseNotificationsToggle, (user, player) -> {
		user.setLoseNotificationsToggle(!user.isLoseNotificationsToggle());
	}),
	;

	private Predicate<UserBG> isToggled;
	private BiConsumer<UserBG, Player> toggler;

	private ToggleSetting(Predicate<UserBG> isToggled, BiConsumer<UserBG, Player> toggler) {
		this.isToggled = isToggled;
		this.toggler = toggler;
	}

	// do
	public boolean isToggled(UserBG user) {
		return isToggled.test(user);
	}

	public void toggle(UserBG user) {
		toggler.accept(user, Bukkit.getPlayer(user.getUniqueId()));
	}

}
