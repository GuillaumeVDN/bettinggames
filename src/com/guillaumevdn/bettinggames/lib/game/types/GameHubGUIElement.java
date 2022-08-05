package com.guillaumevdn.bettinggames.lib.game.types;

import java.io.File;
import java.util.List;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.bettinggames.lib.gui.element.item.ElementGUIItemListBG;
import com.guillaumevdn.gcore.TextEditorGeneric;
import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public abstract class GameHubGUIElement extends ElementGUIBG {

	private ElementGame game;
	private ElementGUIItemListBG contents = add(new ElementGUIItemListBG(this, "contents", Need.optional(), TextEditorGeneric.descriptionGuiContents));

	public GameHubGUIElement(ElementGame game) {
		super(game, null, "hub_gui", TextEditorBG.descriptionGameHubGUI);
		this.game = game;
	}

	public final ElementGame getGameElement() {
		return game;
	}

	@Override
	public final List<ElementGUIItem> getContents() {
		return contents.getActualValues();
	}

	@Override
	public final Optional<ElementGUIItem> getContent(String id) {
		return contents.getActualValue(id);
	}

	@Override
	public abstract ActiveExtraElementGUI build(Replacer replacer);

	// ----- "super element" ; this is not actually a super element, but a wrapper to the game element

	@Override public GPlugin getPlugin() { return BettingGames.inst(); }
	@Override public File getOwnFile() { return null; }
	@Override public YMLConfiguration getConfiguration() { return game.getConfiguration(); }
	@Override public String getConfigurationPath() { return "hub_gui"; }
	@Override public void reloadConfiguration() { game.reloadConfiguration(); }
	@Override public List<String> getLoadErrors() { return game.getLoadErrors(); }
	@Override public void addLoadError(String error) { game.addLoadError(error); }

}
