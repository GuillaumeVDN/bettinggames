package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.coinflip;

import java.util.List;
import java.util.Set;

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
import com.guillaumevdn.gcore.lib.compatibility.sound.Sound;
import com.guillaumevdn.gcore.lib.gui.element.item.type.types.border.ActiveItemHolderBorderLinear;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameCoinFlipActive extends GameVersusActive {

	private Task task;

	private GameCoinFlipActiveGUI gui;
	private long activeGUIStopCloseDelayTicks;

	private int remainingTicks;
	private int animationTicks;
	private int animationTicksMin;
	private int animationTicksMax;
	private double animationTicksPrevious;  // keep last non-rounded value for computation, otherwise it's too quick when getting low
	private String animationTicksFormulaStep;
	private Sound animationSound;

	public GameCoinFlipActive(GameVersusHub<GameCoinFlipActive> hub, Bet bet, List<Player> playerList) {
		super(hub, bet, playerList);
	}

	// ----- gui

	public Set<Player> getGUIViewers() {
		return gui.getViewers().copyKeys();
	}

	@Override
	public void refocusPlayer(Player player) {
		gui.openFor(player, null);
	}

	// ----- game control

	@Override
	public void start() {
		// parse stuff
		remainingTicks = (int) (getHub().getGameElement().directParseOrElse("animation_duration", Replacer.GENERIC, 5000L) / 50L);
		animationTicks = getHub().getGameElement().directParseOrElse("animation_ticks_start", Replacer.GENERIC, 10);
		animationTicksPrevious = (double) animationTicks;
		animationTicksMin = getHub().getGameElement().directParseOrElse("animation_ticks_min", Replacer.GENERIC, 3);
		animationTicksMax = getHub().getGameElement().directParseOrElse("animation_ticks_max", Replacer.GENERIC, 20);
		animationTicksFormulaStep = getHub().getGameElement().directParseOrElse("animation_ticks_formula_step", Replacer.GENERIC, "round({previous_ticks} * 0.9)");
		animationSound = getHub().getGameElement().directParseOrNull("animation_sound", Replacer.GENERIC);

		activeGUIStopCloseDelayTicks = getHub().getGameElement().directParseOrElse("active_gui_stop_close_delay", Replacer.GENERIC, 2500L) / 50L;

		// build GUI and open for players (they can close it if they want to, but this notifies them that the game has started)
		gui = getHub().getGameElement().getElementAs("active_gui", GameCoinFlipActiveGUIElement.class).build(this, Replacer.GENERIC);
		getOnlinePlayers().forEach(pl -> gui.openFor(pl, getHub().getGUI().getFromCall(pl)));  // this fills the GUI

		// borders will be manually synchronized with animation
		gui.getActiveHolders().forEach((__, active) -> {
			if (active instanceof ActiveItemHolderBorderLinear) {
				active.doRefresh();
				active.setRefreshDelayTicks(-1);
			}
		});

		// start task
		task = BettingGames.inst().registerTask("game_" + getUniqueId(), false, 1, () -> {
			// stop
			if (--remainingTicks <= 0) {
				gui.getActiveHolders().forEach((__, active) -> active.setRefreshDelayTicks(-1));
				stopNormally();
				return;
			}

			// update animation (and update player)
			if (animationTicksPrevious > 0 && --animationTicks <= 0) {
				animationTicksPrevious = NumberUtils.calculateExpression(animationTicksFormulaStep.replace("{previous_ticks}", "" + animationTicksPrevious));
				animationTicks = (int) animationTicksPrevious;
				if (animationTicks > animationTicksMax) animationTicks = animationTicksMax;
				if (animationTicks < animationTicksMin) animationTicks = animationTicksMin;

				gui.updatePlayers();
				gui.getActiveHolders().forEach((__, active) -> {
					if (active instanceof ActiveItemHolderBorderLinear) {
						active.doRefresh();
					}
				});
				if (animationSound != null) {
					animationSound.play(getGUIViewers());
				}
			}
		});

		// increment statistics for players
		StatisticsBG.incrementStarted(getPlayers(), getHub().getGameElement());
	}

	@Override
	public void stopNormally() {
		super.stopNormally();

		// players wins/loses
		final ElementWinLoseBehavior onWin = getHub().getGameElement().getElementAs("on_win");
		final ElementWinLoseBehavior onLose = getHub().getGameElement().getElementAs("on_lose");

		OfflinePlayer winner = gui.getCurrentWinner();

		if (winner != null) {
			Bet won = new Bet();
			getPlayers().forEach(pl -> won.addAll(getBetDefault(pl)));
			won.giveAll(winner);
			onWin.perform(winner, won.describeSingleLine());
			StatisticsBG.incrementWon(winner, getHub().getGameElement());
			LogUtils.logPlayer(winner, this, () -> "Ended game, won, result bet " + won.describeSingleLine());
		}

		for (OfflinePlayer player : getPlayers()) {
			if (!player.equals(winner)) {
				onLose.perform(player, getBetDefault(player).describeSingleLine());
				LogUtils.logPlayer(winner, this, () -> "Ended game, lost, winner is " + (winner == null ? null : winner.getName()));
			}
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

		// take players from active GUI back to the hub and deactivate GUI
		BettingGames.inst().operateAsyncLater(() -> {
			getGUIViewers().forEach(pl -> getHub().getGUI().openFor(pl, getHub().getGUI().getFromCall(pl)));
			gui.deactivate(true);
		}, delayGUI ? activeGUIStopCloseDelayTicks : 0);
	}

}
