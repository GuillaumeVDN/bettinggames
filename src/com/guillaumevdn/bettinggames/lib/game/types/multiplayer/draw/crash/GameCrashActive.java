package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.crash;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.element.ElementWinLoseBehavior;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.GameDrawActive;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.GameDrawHub;
import com.guillaumevdn.bettinggames.lib.log.LogUtils;
import com.guillaumevdn.bettinggames.lib.statistic.StatisticsBG;
import com.guillaumevdn.gcore.lib.Task;
import com.guillaumevdn.gcore.lib.compatibility.sound.Sound;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.gui.element.item.type.types.border.ActiveItemHolderBorderLinear;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Quadruple;

/**
 * @author GuillaumeVDN
 */
public class GameCrashActive extends GameDrawActive {

	private Task task;

	private double value, crashValue;
	private String valueFormulaStep;
	private RWHashMap<OfflinePlayer, Double> stopped = new RWHashMap<>(getPlayers().size(), 1f);

	private GameCrashActiveGUI gui;
	private long activeGUIStopCloseDelayTicks;

	private int animationTicks;
	private int animationTicksMin;
	private int animationTicksMax;
	private double animationTicksPrevious;  // keep last non-rounded value for computation, otherwise it's too quick when getting low
	private String animationTicksFormulaStep;
	private Sound animationSound;

	public GameCrashActive(GameDrawHub<GameCrashActive> hub, RWHashMap<Player, RWLowerCaseHashMap<Bet>> bets) {
		super(hub, bets);
	}

	public double getValue() {
		return value;
	}

	public double getCrashValue() {
		return crashValue;
	}

	public boolean hasCrashed() {
		return value >= crashValue;
	}

	public RWHashMap<OfflinePlayer, Double> getStopped() {
		return stopped;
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
		// calculate crash value
		final ElementCrashChanceList chances = getHub().getGameElement().getElementAs("crash_chances", ElementCrashChanceList.class);
		if (chances.isEmpty()) {
			cancel();
			return;
		}

		try {
			// parse config
			List<Quadruple<Double, Double, Double, Double>> parsed = new ArrayList<>();
			double lastMin = 0d;
			for (ElementCrashChance elem : chances.values()) {
				double chance = elem.getChance().parseGeneric().orElse(0d);
				double min = elem.getMin().parseGeneric().orElse(0d);
				double max = elem.getMax().parseGeneric().orElse(1d);
				parsed.add(Quadruple.of(lastMin, lastMin + chance, min, max));
				lastMin = lastMin + chance;
			}

			// find random
			double chance = NumberUtils.random(0d, lastMin);
			Quadruple<Double, Double, Double, Double> found = parsed.stream().filter(qu -> chance >= qu.getA() && chance < qu.getB()).findFirst().orElse(null);
			if (found != null) {
				crashValue = NumberUtils.random(found.getC(), found.getD());
			} else {
				throw new Error();
			}
		} catch (Throwable ignored) {
			cancel();
			return;
		}

		// parse stuff
		value = getHub().getGameElement().directParseOrElse("value_start", Replacer.GENERIC, 0.5d);
		valueFormulaStep = getHub().getGameElement().directParseOrElse("value_formula_step", Replacer.GENERIC, "{value} * 1.01");

		animationTicks = getHub().getGameElement().directParseOrElse("animation_ticks_start", Replacer.GENERIC, 10);
		animationTicksPrevious = (double) animationTicks;
		animationTicksMin = getHub().getGameElement().directParseOrElse("animation_ticks_min", Replacer.GENERIC, 3);
		animationTicksMax = getHub().getGameElement().directParseOrElse("animation_ticks_max", Replacer.GENERIC, 20);
		animationTicksFormulaStep = getHub().getGameElement().directParseOrElse("animation_ticks_formula_step", Replacer.GENERIC, "round({previous_ticks} * 0.9)");
		animationSound = getHub().getGameElement().directParseOrNull("animation_sound", Replacer.GENERIC);

		activeGUIStopCloseDelayTicks = getHub().getGameElement().directParseOrElse("active_gui_stop_close_delay", Replacer.GENERIC, 2500L) / 50L;

		// build GUI and open for players (they can close it if they want to, but this notifies them that the game has started)
		gui = getHub().getGameElement().getElementAs("active_gui", GameCrashActiveGUIElement.class).build(this, Replacer.GENERIC);
		getOnlinePlayers().forEach(pl -> gui.openFor(pl, getHub().getGUI().getFromCall(pl)));  // this fills the GUI
		getPlayers().forEach(pl -> gui.updatePlayerHead(pl));

		// borders will be manually synchronized with animation
		gui.getActiveHolders().forEach((__, active) -> {
			if (active instanceof ActiveItemHolderBorderLinear) {
				active.doRefresh();
				active.setRefreshDelayTicks(-1);
			}
		});

		// start task
		task = BettingGames.inst().registerTask("game_" + getUniqueId(), false, 1, () -> {
			// update value
			value = NumberUtils.calculateExpression(valueFormulaStep.replace("{value}", "" + value));

			// crash ?
			if (value >= crashValue) {
				value = crashValue;
				gui.getActiveHolders().forEach((__, active) -> active.setRefreshDelayTicks(-1));
				stopNormally();
				return;
			}

			// update animation
			if (animationTicksPrevious > 0 && --animationTicks <= 0) {
				animationTicksPrevious = NumberUtils.calculateExpression(animationTicksFormulaStep.replace("{previous_ticks}", "" + animationTicksPrevious));
				animationTicks = (int) animationTicksPrevious;
				if (animationTicks > animationTicksMax) animationTicks = animationTicksMax;
				if (animationTicks < animationTicksMin) animationTicks = animationTicksMin;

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

		for (OfflinePlayer player : getPlayers()) {
			Double stoppedAt = stopped.get(player);
			Bet bet = getBetDefault(player);

			// stopped
			if (stoppedAt != null) {
				Bet resultBet = bet.cloneMultiplied(stoppedAt);
				resultBet.giveAll(player);
				(stoppedAt >= 1d ? onWin : onLose).perform(player, TextBG.descriptionGameCrashBetMultiply.replace("{multiplier}", () -> stoppedAt).replace("{description}", () -> resultBet.describeSingleLine()).parseLine());

				if (stoppedAt >= 1d) {
					StatisticsBG.incrementWon(player, getHub().getGameElement());
				}

				LogUtils.logPlayer(player, this, () -> "Ended game, crashed at " + StringUtils.formatNumber(crashValue) + ", stopped at " + StringUtils.formatNumber(stoppedAt) + ", result bet " + resultBet.describeSingleLine());
			}
			// didn't stop, lost everything
			else {
				onLose.perform(player, bet.describeSingleLine());
				LogUtils.logPlayer(player, this, () -> "Ended game, crashed at " + StringUtils.formatNumber(crashValue) + ", didn't stop");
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

	// ----- player control

	@Override
	public void onPlayerDisconnect(Player player) {
		onPlayerClickStop(player);  // consider disconnecting as stopping
	}

	public void onPlayerClickStop(Player player) {
		if (!isStopped() && stopped.putIfAbsent(player, value) == null) {
			gui.removeRegularItem("player_" + player.getName());
			gui.updatePlayerHead(player);
			TextBG.messageGameCrashStopped.replace(player).replace("{value}", () -> stopped.get(player));
		}
	}

}
