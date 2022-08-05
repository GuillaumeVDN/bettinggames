package com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble;

import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameHubGUIElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameBarGambleHubGUIElement extends GameHubGUIElement {

	public GameBarGambleHubGUIElement(ElementGame game) {
		super(game);
	}

	@Override
	public GameBarGambleHubGUI build(Replacer rep) {
		return new GameBarGambleHubGUI(this, getGameElement(), rep);
	}

}
