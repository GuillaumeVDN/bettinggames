package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw;

import javax.annotation.Nullable;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameHubGUIElement;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.GameMultiplayerHub;
import com.guillaumevdn.bettinggames.lib.log.LogUtils;
import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public abstract class GameDrawHub<G extends GameDrawActive> extends GameMultiplayerHub<G> {

	private GameDrawState state = GameDrawState.AWAITING_PLAYERS;
	private Integer countdown = null;
	private ActiveGUI gui = null;
	private RWHashSet<Player> playersInGUI = new RWHashSet<>(10);

	public GameDrawHub(ElementGame element) {
		super(element, 20);
	}

	public Integer getCountdown() {
		return countdown;
	}

	public GameDrawState getState() {
		return state;
	}

	public RWHashSet<Player> getPlayersInGUI() {
		return playersInGUI;
	}

	// ----- bet

	@Override
	protected void onUpdatedBet(Player player, @Nullable RWLowerCaseHashMap<Bet> bets) {
		recalculateState();
		super.onUpdatedBet(player, bets);
	}

	@Override
	public boolean ensureCanParticipate(Player player, boolean notify) {
		if (!super.ensureCanParticipate(player, notify)) {
			return false;
		}

		// bets are locked now
		if (countdown != null) {
			int delaySeconds = (int) (getGameElement().directParseOrElse("lock_bets_on_draw_delay", Replacer.GENERIC, 0L) / 1000L);
			if (delaySeconds > 0 && countdown <= delaySeconds) {
				if (notify) {
					TextBG.messageGameLockBetsOnDrawDelayCantBet.send(player);
				}
				return false;
			}
		}

		return true;
	}

	// ----- active

	@Override
	protected void task() {  // every second
		if (countdown != null && --countdown <= 0) {
			// start new game
			G game = newGameWithCurrentBets();
			getActiveGames().add(game);
			game.start();
			game.getPlayers().forEach(pl -> LogUtils.logPlayer(pl, game, () -> "Starting game with bet " + game.getBets(pl).toString()));

			// recalculate state
			countdown = null;
			recalculateState();
		}
	}

	private void recalculateState() {
		int drawPlayers = getGameElement().directParseOrElse("draw_players", Replacer.GENERIC, 1);
		int drawCountdown = (int) (getGameElement().directParseOrElse("draw_delay", Replacer.GENERIC, 30_000L) / 1000L);
		int maxConcurrentGames = getGameElement().directParseOrElse("max_concurrent_games", Replacer.GENERIC, -1);

		if (getBets().size() >= drawPlayers) {
			if (maxConcurrentGames > 0 && getActiveGames().size() >= maxConcurrentGames) {
				state = GameDrawState.AWAITING_GAMES;
			} else if (countdown == null) {
				state = GameDrawState.COUNTDOWN;
				countdown = drawCountdown;
			}
		} else {
			countdown = null;
			state = GameDrawState.AWAITING_PLAYERS;
		}
	}

	public abstract G newGameWithCurrentBets();

	// ----- replacer / GUI

	@Override
	protected Replacer buildDisplayReplacer() {
		return super.buildDisplayReplacer()
				.with("{players_playing}", () -> getActiveGames().streamResult(str -> str.mapToInt(g -> g.getPlayers().size()).sum()))
				.with("{players_waiting}", () -> playersInGUI.size())
				.with("{starts_in}", () -> countdown == null ? ConfigGCore.unknownPlaceholderResult : StringUtils.formatDurationSeconds(countdown));
	}

	@Override
	public final ActiveGUI getGUI() {
		return gui != null ? gui : (gui = getGameElement().getElementAs("hub_gui", GameHubGUIElement.class).build(getDisplayReplacer()));
	}

	@Override
	public final void resetGUI() {
		if (gui != null) {
			gui.deactivate(true);
			gui = null;
		}
	}

	@Override
	public final void updateGUIPlayer(Player player, boolean remove) {
		getGUI();  // initialize GUI ; when using quick commands, GUI might never have been opened before
		if (remove) {
			if (playersInGUI.remove(player)) {
				ActiveItemHolder active = gui.getActiveHolders().get("player_" + player.getName());
				if (active != null) {
					gui.directRemove(active.getHolder());
					gui.refreshIf(act -> act.getHolder().getId().startsWith("player_"));
				}
			}
		} else {
			if (playersInGUI.add(player)) {
				gui.refill();  // because we have to sort them alphabetically
			} else {
				ActiveItemHolder active = gui.getActiveHolders().get("player_" + player.getName());
				if (active != null) {
					active.doRefresh();
				}
			}
		}
	}

}
