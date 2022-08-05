package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.GameDrawHub;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;

/**
 * @author GuillaumeVDN
 */
public class GameRouletteHub extends GameDrawHub<GameRouletteActive> {

	public GameRouletteHub(ElementGame element) {
		super(element);
	}

	@Override
	public void attemptToTakeBet(Player player, ClickCall fromCall) {
		if (ensureCanParticipate(player, true) && ensureCanParticipate(player, true)) {
			new GameRouletteBetChoiceGUI(this, player, getGameElement().getElementAs("roulette_choices", ElementRouletteChoiceList.class).values()).openFor(player, fromCall);
		}
	}

	@Override
	public GameRouletteActive newGameWithCurrentBets() {
		return new GameRouletteActive(this, consumeBets());
	}

}
