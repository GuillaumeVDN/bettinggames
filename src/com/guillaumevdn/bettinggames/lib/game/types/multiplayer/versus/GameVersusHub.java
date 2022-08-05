package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameHubGUIElement;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.GameMultiplayerHub;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public abstract class GameVersusHub<G extends GameVersusActive> extends GameMultiplayerHub<G> {

	private ActiveGUI gui = null;
	private RWHashSet<Player> playersInGUI = new RWHashSet<>(10);

	public GameVersusHub(ElementGame element) {
		super(element, 20);
	}

	public RWHashSet<Player> getPlayersInGUI() {
		return playersInGUI;
	}

	// ----- bets/active

	public abstract G newGame(Bet bet, List<Player> players);

	// ----- replacer / GUI

	@Override
	protected Replacer buildDisplayReplacer() {
		return super.buildDisplayReplacer()
				.with("{players_playing}", () -> getActiveGames().streamResult(str -> str.mapToInt(g -> g.getPlayers().size()).sum()))
				.with("{players_waiting}", () -> playersInGUI.size());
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
