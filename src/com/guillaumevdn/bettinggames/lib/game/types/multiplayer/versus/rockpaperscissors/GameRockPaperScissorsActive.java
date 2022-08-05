package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.rockpaperscissors;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.element.ElementWinLoseBehavior;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.GameVersusActive;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.GameVersusHub;
import com.guillaumevdn.bettinggames.lib.log.LogUtils;
import com.guillaumevdn.bettinggames.lib.statistic.StatisticsBG;
import com.guillaumevdn.gcore.lib.Task;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameRockPaperScissorsActive extends GameVersusActive {

	private Task task;
	private OfflinePlayer player1;
	private OfflinePlayer player2;

	private GameRockPaperScissorsActiveGUI gui;
	private int activeGUIRoundOpenDelayTicks;
	private int rounds;
	private int maxRounds;
	private ElementNotify notifyChoice;
	private ElementNotify notifyWon;
	private ElementNotify notifyDraw;
	private ElementNotify notifyLost;

	private int remainingRoundTicks;
	private int currentRound = 0;
	private Map<OfflinePlayer, RockPaperScissorsChoice> currentRoundChoices = new HashMap<>();
	private Map<OfflinePlayer, Integer> scores = new HashMap<>();

	public GameRockPaperScissorsActive(GameVersusHub<GameRockPaperScissorsActive> hub, Bet bet, List<Player> playerList) {
		super(hub, bet, playerList);

		player1 = playerList.get(0);
		player2 = playerList.get(1);
	}

	// ----- gui

	@Override
	public void refocusPlayer(Player player) {
		if (!currentRoundChoices.containsKey(player)) {
			gui.openFor(player, null);
		}
	}

	// ----- (g)round control (to major tom)

	private void endCurrentRoundAndContinue() {
		// one of them took too long to choose
		if (currentRoundChoices.size() == 1) {
			OfflinePlayer winning = currentRoundChoices.containsKey(player1) ? player1 : player2;
			incrementScore(winning);
			PlayerUtils.ifOnline(winning, pl -> notifyWon.sendAll(pl, replacerFor(winning)));
			PlayerUtils.ifOnline(getOther(winning), pl -> notifyLost.sendAll(pl, replacerFor(getOther(winning))));
		}
		// both took too long to choose, or made the same choice
		else if (currentRoundChoices.isEmpty() || currentRoundChoices.get(player1).equals(currentRoundChoices.get(player2))) {
			incrementScore(player1);
			incrementScore(player2);
			PlayerUtils.ifOnline(player1, pl -> notifyDraw.sendAll(pl, replacerFor(player1)));
			PlayerUtils.ifOnline(player2, pl -> notifyDraw.sendAll(pl, replacerFor(player2)));
		}
		// one player wins
		else {
			OfflinePlayer winning = currentRoundChoices.get(player1).winsAgainst(currentRoundChoices.get(player2)) ? player1 : player2;
			incrementScore(winning);
			PlayerUtils.ifOnline(winning, pl -> notifyWon.sendAll(pl, replacerFor(winning)));
			PlayerUtils.ifOnline(getOther(winning), pl -> notifyLost.sendAll(pl, replacerFor(getOther(winning))));
		}
		// continue game
		if (shouldStop()) {
			stopNormally();
		} else {
			startNextRound();
		}
	}

	private void startNextRound() {
		currentRoundChoices.clear();

		++currentRound;
		remainingRoundTicks = (int) (getHub().getGameElement().directParseOrElse("choice_delay", Replacer.GENERIC, 10000L) / 50L);

		BettingGames.inst().operateSyncLater(() -> {
			for (Player player : getOnlinePlayers()) {
				gui.openFor(player, null);
			}
		}, activeGUIRoundOpenDelayTicks);
	}

	public void onClickChoice(OfflinePlayer player, RockPaperScissorsChoice choice) {
		if (currentRoundChoices.containsKey(player)) {
			return;
		}
		currentRoundChoices.put(player, choice);

		if (currentRoundChoices.size() == 2) {
			endCurrentRoundAndContinue();
		} else {
			PlayerUtils.ifOnline(player, pl -> notifyChoice.sendAll(pl, replacerFor(player).with("{choice}", () -> choice.getName())));
		}
	}

	private boolean shouldStop() {
		return currentRound >= maxRounds || (scores.get(player1) != scores.get(player2) && scores.values().stream().anyMatch(score -> ((double) score) >= (((double) rounds) / 2d)));
	}

	private void incrementScore(OfflinePlayer player) {
		scores.compute(player, (__, curr) -> curr + 1);
	}

	private OfflinePlayer getOther(OfflinePlayer player) {
		return player.equals(player1) ? player2 : player1;
	}

	private Replacer replacerFor(OfflinePlayer player) {
		return Replacer
				.of("{score_self}", () -> scores.getOrDefault(player, 0))
				.with("{score_other}", () -> scores.getOrDefault(getOther(player), 0))
				;
	}

	// ----- game control

	@Override
	public void start() {
		// parse stuff
		activeGUIRoundOpenDelayTicks = (int) (getHub().getGameElement().directParseOrElse("active_gui_stop_close_delay", Replacer.GENERIC, 1000L) / 50L);
		rounds = getHub().getGameElement().directParseOrElse("rounds", Replacer.GENERIC, 3);
		maxRounds = getHub().getGameElement().directParseOrElse("rounds_max", Replacer.GENERIC, 10);
		notifyChoice = getHub().getGameElement().getElementAs("notify_choice");
		notifyWon = getHub().getGameElement().getElementAs("notify_round_won");
		notifyDraw = getHub().getGameElement().getElementAs("notify_round_draw");
		notifyLost = getHub().getGameElement().getElementAs("notify_round_lost");

		// create GUIs
		gui = getHub().getGameElement().getElementAs("active_gui", GameRockPaperScissorsActiveGUIElement.class).build(this, Replacer.GENERIC);

		// start first round
		getPlayers().forEach(pl -> scores.put(pl, 0));
		getOnlinePlayers().forEach(pl -> pl.closeInventory());
		startNextRound();

		// start task
		task = BettingGames.inst().registerTask("game_" + getUniqueId(), false, 1, () -> {
			if (--remainingRoundTicks <= 0) {
				endCurrentRoundAndContinue();
				return;
			}
		});

		// increment statistics for players
		StatisticsBG.incrementStarted(getPlayers(), getHub().getGameElement());
	}

	@Override
	public void stopNormally() {
		super.stopNormally();

		// draw
		if (scores.values().stream().distinct().count() == 1L) {
			final ElementWinLoseBehavior onDraw = getHub().getGameElement().getElementAs("on_draw");

			getPlayers().forEach(player -> {
				Bet bet = getBetDefault(player);
				bet.giveAll(player);
				onDraw.perform(player, bet.describeSingleLine(), replacerFor(player));
				LogUtils.logPlayer(player, this, () -> "Ended game, draw, result bet " + bet.describeSingleLine());
			});
		}
		// won/lost
		else {
			final ElementWinLoseBehavior onWin = getHub().getGameElement().getElementAs("on_win");
			final ElementWinLoseBehavior onLose = getHub().getGameElement().getElementAs("on_lose");

			OfflinePlayer winner = scores.get(player1) > scores.get(player2) ? player1 : player2;
			OfflinePlayer looser = getOther(winner);

			Bet won = getBet().cloneMultiplied(2d);
			won.giveAll(winner);
			onWin.perform(winner, won.describeSingleLine(), replacerFor(winner));
			StatisticsBG.incrementWon(winner, getHub().getGameElement());
			LogUtils.logPlayer(winner, this, () -> "Ended game, won " + (scores.get(winner) + " to " + scores.get(looser)) + ", result bet " + won.describeSingleLine());

			onLose.perform(looser, getBet().describeSingleLine(), replacerFor(looser));
			LogUtils.logPlayer(winner, this, () -> "Ended game, lost " + (scores.get(looser) + " to " + scores.get(winner)) + ", winner is " + winner.getName());
		}

		// stop stuff
		clean(true);
	}

	@Override
	public void cancel() {
		super.cancel();
		clean(false);
	}

	private void clean(boolean delayGUI) {
		getHub().removeActiveGame(this);
		if (task != null) {
			task.stop();
		}
		if (gui != null) {
			gui.deactivate(true);
		}
	}

}
