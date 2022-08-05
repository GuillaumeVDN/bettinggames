package com.guillaumevdn.bettinggames.lib.bet;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public interface BetHub {

	Replacer getDisplayReplacer();

	ElementGame getGameElement();

	@Nonnull
	RWHashMap<Player, RWLowerCaseHashMap<Bet>> getBets();

	@Nullable
	RWLowerCaseHashMap<Bet> getBets(Player player);

	@Nullable
	Bet getBet(Player player, String betId);

	@Nonnull
	default Bet getBet(Player player, String betId, Bet def) {
		Bet bet = getBet(player, betId);
		return bet != null ? bet : def;
	}

	@Nullable
	default Bet getBetDefault(Player player) {
		return getBet(player, "default");
	}

	void removeBet(Player player);

	void setBet(Player player, Bet bet);

	@Nonnull
	default Bet getTotalBet() {
		Bet total = new Bet();
		getBets().forEach((__, bets) -> {
			bets.forEach((___, bet) -> {
				total.addAll(bet);
			});
		});
		return total;
	}

	@Nullable
	default Bet getTotalBet(Player player) {
		RWLowerCaseHashMap<Bet> bets = getBets(player);
		if (bets == null) {
			return null;
		}
		Bet total = new Bet();
		bets.forEach((___, bet) -> {
			total.addAll(bet);
		});
		return total;
	}

	@Nonnull
	default Bet getTotalBet(Player player, Bet def) {
		Bet bet = getTotalBet(player);
		return bet != null ? bet : def;
	}

	@Nonnull
	RWHashMap<Player, RWLowerCaseHashMap<Bet>> consumeBets();

	boolean ensureCanParticipate(Player player, boolean notify);

}
