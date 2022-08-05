package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.BettingGames;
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
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Triple;

/**
 * @author GuillaumeVDN
 */
public class GameRouletteActive extends GameDrawActive {

	private Task task;

	ElementRouletteChoiceList choices;
	double choiceChanceMax;
	Map<String, Double> choiceChancesPercentages = new HashMap<>();
	List<Triple<Double, Double, String>> choiceChances = new ArrayList<>();

	private GameRouletteActiveGUI gui;
	private long activeGUIStopCloseDelayTicks;

	private int remainingTicks;
	private int animationTicks;
	private int animationTicksMin;
	private int animationTicksMax;
	private double animationTicksPrevious;  // keep last non-rounded value for computation, otherwise it's too quick when getting low
	private String animationTicksFormulaStep;
	private Sound animationSound;

	public GameRouletteActive(GameDrawHub<GameRouletteActive> hub, RWHashMap<Player, RWLowerCaseHashMap<Bet>> bets) {
		super(hub, bets);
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
		// calculate chances (the more a player bets, the more chances he has to win)
		choices = getHub().getGameElement().getElementAs("roulette_choices", ElementRouletteChoiceList.class);
		double lastMin = 0d;
		for (ElementRouletteChoice choice : choices.values()) {
			double chance = choice.getChance().directParseOrElse(Replacer.GENERIC, 0d);
			choiceChances.add(Triple.of(lastMin, lastMin + chance, choice.getId()));
			lastMin = lastMin + chance;
		}
		choiceChanceMax = lastMin;
		for (ElementRouletteChoice choice : choices.values()) {
			double chance = choice.getChance().directParseOrElse(Replacer.GENERIC, 0d);
			choiceChancesPercentages.put(choice.getId(), chance / choiceChanceMax * 100d);
		}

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
		gui = getHub().getGameElement().getElementAs("active_gui", GameRouletteActiveGUIElement.class).build(this, Replacer.GENERIC);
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

				gui.updateChoices();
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

		ElementRouletteChoice winningChoice = gui.getCurrentChoice();

		for (OfflinePlayer player : getPlayers()) {

			Bet winningBet = getBet(player, winningChoice.getId());
			if (winningBet != null ) {
				Bet won = winningBet.cloneMultiplied(winningChoice.getMultiplier().directParseOrElse(Replacer.GENERIC, 1d));
				won.giveAll(player);
				onWin.perform(player, won.describeSingleLine());
				StatisticsBG.incrementWon(player, getHub().getGameElement());
				LogUtils.logPlayer(player, this, () -> "Ended game, won on " + winningChoice.getId() + ", result bet " + won.describeSingleLine());
			}

			getBets(player).forEach((id, bet) -> {
				if (!id.equals(winningChoice.getId())) {
					onLose.perform(player, bet.describeSingleLine());
					LogUtils.logPlayer(player, this, () -> "Ended game, lost on " + id);
				}
			});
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
