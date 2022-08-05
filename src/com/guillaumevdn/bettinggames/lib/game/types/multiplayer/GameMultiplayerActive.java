package com.guillaumevdn.bettinggames.lib.game.types.multiplayer;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.data.user.UserBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.game.types.GameActive;
import com.guillaumevdn.bettinggames.lib.game.types.GameHub;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;

/**
 * @author GuillaumeVDN
 */
public abstract class GameMultiplayerActive extends GameActive {

	private boolean stopped = false;
	private final Map<OfflinePlayer, RWLowerCaseHashMap<Bet>> bets;

	public GameMultiplayerActive(GameHub hub, RWHashMap<Player, RWLowerCaseHashMap<Bet>> consumedBets) {
		super(hub);

		Map<OfflinePlayer, RWLowerCaseHashMap<Bet>> bets = new HashMap<>();
		consumedBets.forEach((player, playerBets) -> bets.put(Bukkit.getOfflinePlayer(player.getUniqueId()), playerBets));
		this.bets = Collections.unmodifiableMap(bets);
	}

	public final boolean isStopped() {
		return stopped;
	}

	public final Set<OfflinePlayer> getPlayers() {
		return bets.keySet();
	}

	public final Set<Player> getOnlinePlayers() {
		return bets.keySet().stream().map(pl -> PlayerUtils.getOnline(pl)).filter(pl -> pl != null).collect(Collectors.toSet());
	}

	@Nullable
	public final RWLowerCaseHashMap<Bet> getBets(OfflinePlayer player) {
		return bets.get(player);
	}

	@Nullable
	public final Bet getBetDefault(OfflinePlayer player) {
		return getBet(player, "default");
	}

	@Nullable
	public final Bet getBet(OfflinePlayer player, String betId) {
		RWLowerCaseHashMap<Bet> bets = getBets(player);
		return bets != null ? bets.get(betId) : null;
	}

	// ----- game control

	@Override
	public void cancel() {
		stopped = true;
		bets.forEach((pl, bets) -> bets.forEach((__, bet) -> bet.giveAll(pl)));
	}

	public void stopNormally() {
		stopped = true;
		// set last participation
		getPlayers().forEach(pl -> UserBG.process(pl.getUniqueId(), user -> user.setLastGameParticipation(getHub().getGameElement().getId())));
	}

}
