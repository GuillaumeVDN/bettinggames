package com.guillaumevdn.bettinggames.lib.game.types.solo.upgrade;

import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameHubGUIElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameUpgradeHubGUIElement extends GameHubGUIElement {

	public GameUpgradeHubGUIElement(ElementGame game) {
		super(game);
	}

	@Override
	public GameUpgradeHubGUI build(Replacer rep) {
		return new GameUpgradeHubGUI(this, getGameElement(), rep);
	}

}
