package com.guillaumevdn.bettinggames.lib.game.types;

import java.io.File;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public abstract class GameActiveGUIElement<G extends GameActive> extends ElementGUIBG {

	private final ElementGame game;

	public GameActiveGUIElement(ElementGame game) {
		super(game, null, "active_gui", TextEditorBG.descriptionGameActiveGUI);
		this.game = game;
	}

	public final ElementGame getGameElement() {
		return game;
	}

	// ----- build

	@Override
	public final ActiveExtraElementGUI build(Replacer rep) {
		throw new UnsupportedOperationException("need a game to build a new active GUI");
	}

	public abstract ActiveExtraElementGUI build(G game, Replacer rep);

	// ----- super element ; this is not actually a super element, but a wrapper to the game element

	@Override public GPlugin getPlugin() { return BettingGames.inst(); }
	@Override public File getOwnFile() { return null; }
	@Override public YMLConfiguration getConfiguration() { return game.getConfiguration(); }
	@Override public String getConfigurationPath() { return "active_gui"; }
	@Override public void reloadConfiguration() { game.reloadConfiguration(); }

}
