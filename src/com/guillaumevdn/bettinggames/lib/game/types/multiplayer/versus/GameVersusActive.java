package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.GameMultiplayerActive;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;

/**
 * @author GuillaumeVDN
 */
public abstract class GameVersusActive extends GameMultiplayerActive {

	private Bet bet;

	public GameVersusActive(GameVersusHub hub, Bet bet, List<Player> playerList) {
		super(hub, ObjectUtils.produce(() -> {
			RWHashMap<Player, RWLowerCaseHashMap<Bet>> bets = new RWHashMap<>(playerList.size(), 1f);
			playerList.forEach(player -> {
				RWLowerCaseHashMap<Bet> map = new RWLowerCaseHashMap<>(1, 1f);
				map.put(bet.getId(), bet.clone());
				bets.put(player, map);
			});
			return bets;
		}));

		this.bet = bet;

		if (playerList.size() != 2) {
			throw new IllegalArgumentException("exactly two players are required to play a versus game");
		}
	}

	public Bet getBet() {
		return bet;
	}

}
