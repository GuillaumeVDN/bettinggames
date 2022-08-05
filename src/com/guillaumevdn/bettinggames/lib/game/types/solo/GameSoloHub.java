package com.guillaumevdn.bettinggames.lib.game.types.solo;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameHub;

/**
 * @author GuillaumeVDN
 */
public abstract class GameSoloHub<G extends GameSoloActive> extends GameHub<G> {

	public GameSoloHub(ElementGame element) {
		super(element, 20);
	}

	@Override
	public G getActiveGame(Player player) {
		return getActiveGames().streamResult(str -> str.filter(g -> g.getPlayer().equals(player)).findFirst().orElse(null));
	}

	@Override
	public boolean hasActiveGameOrBet(Player player) {
		return getActiveGame(player) != null;
	}

}
