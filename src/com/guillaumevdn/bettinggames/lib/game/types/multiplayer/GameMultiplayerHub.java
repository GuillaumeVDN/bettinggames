package com.guillaumevdn.bettinggames.lib.game.types.multiplayer;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.bet.BetHub;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameHub;
import com.guillaumevdn.bettinggames.lib.gui.BetGUI;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public abstract class GameMultiplayerHub<G extends GameMultiplayerActive> extends GameHub<G> implements BetHub {

	private RWHashMap<Player, RWLowerCaseHashMap<Bet>> bets = new RWHashMap<>(5, 1f);

	public GameMultiplayerHub(ElementGame element, int taskTicks) {
		super(element, taskTicks);
	}

	// ----- bets

	@Override
	@Nonnull
	public RWHashMap<Player, RWLowerCaseHashMap<Bet>> getBets() {
		return bets;
	}

	@Override
	@Nullable
	public final RWLowerCaseHashMap<Bet> getBets(Player player) {
		return bets.get(player);
	}

	@Override
	@Nullable
	public final Bet getBet(Player player, String betId) {
		RWLowerCaseHashMap<Bet> bets = getBets(player);
		return bets == null ? null : bets.get(betId);
	}

	@Override
	public final void removeBet(Player player) {
		bets.remove(player);
		onUpdatedBet(player, null);
	}

	@Override
	public final void setBet(Player player, Bet bet) {
		if (bet == null) {
			removeBet(player);
		} else {
			RWLowerCaseHashMap<Bet> playerBets = bets.computeIfAbsent(player, __ -> new RWLowerCaseHashMap<>(1, 1f));
			if (bet.isEmpty()) {
				playerBets.remove(bet.getId());
				if (playerBets.isEmpty()) {
					removeBet(player);
					return;
				}
			} else {
				playerBets.put(bet.getId(), bet);
			}
			onUpdatedBet(player, playerBets);
		}
	}

	public void attemptToTakeBet(Player player, ClickCall fromCall) {
		attemptToTakeBet(player, "default", fromCall);
	}

	public void attemptToTakeBet(Player player, String betId, ClickCall fromCall) {
		if (ensureCanParticipate(player, true)) {
			new BetGUI(this, player, betId).openFor(player, fromCall);
		}
	}

	@Override
	@Nonnull
	public final RWHashMap<Player, RWLowerCaseHashMap<Bet>> consumeBets() {
		RWHashMap<Player, RWLowerCaseHashMap<Bet>> consumed = bets;
		bets = new RWHashMap<>(10, 1f);
		consumed.forEach((player, __) -> onUpdatedBet(player, null));
		return consumed;
	}

	protected void onUpdatedBet(Player player, @Nullable RWLowerCaseHashMap<Bet> bets) {
		updateGUIPlayer(player, bets == null);
	}

	// ----- replacer

	@Override
	protected Replacer buildDisplayReplacer() {
		return super.buildDisplayReplacer().with("{bet}", () -> getTotalBet().describe());
	}

	// ----- active

	@Override
	public void stop() {
		super.stop();
		bets.forEach((player, bets) -> bets.forEach((__, bet) -> bet.giveAll(player)));
	}

	public abstract void updateGUIPlayer(Player player, boolean remove);

	@Override
	public G getActiveGame(Player player) {
		return getActiveGames().streamResult(str -> str.filter(g -> g.getPlayers().contains(player)).findFirst().orElse(null));
	}

	@Override
	public boolean hasActiveGameOrBet(Player player) {
		if (getActiveGame(player) != null) {
			return true;
		}
		RWLowerCaseHashMap<Bet> bets = getBets(player);
		return bets != null && !bets.isEmpty();
	}

}
