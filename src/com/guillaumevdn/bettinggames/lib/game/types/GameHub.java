package com.guillaumevdn.bettinggames.lib.game.types;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.data.user.UserBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.gui.struct.GUI;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public abstract class GameHub<G extends GameActive> {

	private final ElementGame game;
	private final int taskTicks;
	private final RWArrayList<G> games = new RWArrayList<>(5);

	public GameHub(ElementGame element, int taskTicks) {
		this.game = element;
		this.taskTicks = taskTicks;
	}

	public final ElementGame getGameElement() {
		return game;
	}

	public final RWArrayList<G> getActiveGames() {
		return games;
	}

	public abstract GUI getGUI();

	// ----- active games

	public abstract boolean hasActiveGameOrBet(Player player);
	public abstract G getActiveGame(Player player);

	public final void removeActiveGame(G game) {
		games.remove(game);
	}

	public boolean ensureCanParticipate(Player player, boolean notify) {
		UserBG user = UserBG.cachedOrNull(player);
		if (user == null) {
			return false;  // not yet loaded
		}

		// player already has a game here (don't count bet)
		if (getActiveGame(player) != null) {
			if (notify) {
				TextBG.messageGameAlreadyPlaying.send(player);
			}
			return false;
		}

		// max concurrent games (this game)
		

		// max concurrent games (all games)
		if (!ConfigBG.canHaveOneMoreConcurrentGame(player, notify, getGameElement())) {
			return false;
		}

		// participation cooldown
		Long last = user.getLastParticipation(getGameElement().getId());
		if (last != null) {
			long cooldown = getGameElement().getParticipationCooldown().parseGeneric().orElse(0L);
			if (System.currentTimeMillis() - last < cooldown) {
				if (notify) {
					TextBG.messageGameCooldownMustWait.replace("{time}", () -> StringUtils.formatDurationMillis(cooldown - (System.currentTimeMillis() - last))).send(player);
				}
				return false;
			}
		}

		return true;
	}

	// ----- replacer

	private final Replacer replacer = buildDisplayReplacer();

	public final Replacer getDisplayReplacer() {
		return replacer;
	}

	protected Replacer buildDisplayReplacer() {
		return Replacer
				.of("{name}", () -> game.getName().parseGeneric())
				.with("{game}", () -> game.getName().parseGeneric());
	}

	// ----- active

	protected void task() {
	}

	public final void start() {
		if (taskTicks != -1) {
			BettingGames.inst().registerTask("game_tick_" + getGameElement().getId(), true, taskTicks, () -> task());
		}
		onStart();
	}

	public void stop() {
		games.copy().forEach(GameActive::cancel);
		BettingGames.inst().stopTask("game_tick_" + getGameElement().getId());
		resetGUI();
		onStop();
	}

	public abstract void resetGUI();

	public void onStart() {
	}

	public void onStop() {
	}

}
