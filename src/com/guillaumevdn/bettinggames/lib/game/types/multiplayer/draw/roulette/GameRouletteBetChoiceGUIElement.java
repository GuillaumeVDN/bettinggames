package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette;

import java.io.File;
import java.util.ArrayList;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementIntegerList;

/**
 * @author GuillaumeVDN
 */
public class GameRouletteBetChoiceGUIElement extends ElementGUIBG {

	private final ElementGame game;
	private ElementIntegerList choicesSlots = addIntegerList("choices_slots", Need.optional(new ArrayList<>()), null);

	public GameRouletteBetChoiceGUIElement(ElementGame game) {
		super(game, null, "bet_choice_gui", TextEditorBG.descriptionGameRouletteBetChoiceGUI);
		this.game = game;
	}

	public final ElementGame getGameElement() {
		return game;
	}
	
	public ElementIntegerList getChoicesSlots() {
		return choicesSlots;
	}

	// ----- super element ; this is not actually a super element, but a wrapper to the game element

	@Override public GPlugin getPlugin() { return BettingGames.inst(); }
	@Override public File getOwnFile() { return null; }
	@Override public YMLConfiguration getConfiguration() { return game.getConfiguration(); }
	@Override public String getConfigurationPath() { return "bet_choice_gui"; }
	@Override public void reloadConfiguration() { game.reloadConfiguration(); }

}
