package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.GameMultiplayerActive;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;

/**
 * @author GuillaumeVDN
 */
public abstract class GameDrawActive extends GameMultiplayerActive {

	public GameDrawActive(GameDrawHub hub, RWHashMap<Player, RWLowerCaseHashMap<Bet>> bets) {
		super(hub, bets);
	}

}
