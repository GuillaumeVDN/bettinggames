package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameHubGUIElement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameVersusHubGUIElement extends GameHubGUIElement {

	private ElementGUIItem itemBet = add(new ElementGUIItem(this, "item_bet", Need.required(), TextEditorBG.descriptionGameVersusHubGUIItemBet));
	private ElementGUIItem itemPlayer = add(new ElementGUIItem(this, "item_player", Need.required(), TextEditorBG.descriptionGameVersusHubGUIItemPlayer));

	public GameVersusHubGUIElement(ElementGame game) {
		super(game);
	}

	public ElementGUIItem getItemBet() {
		return itemBet;
	}

	public ElementGUIItem getItemPlayer() {
		return itemPlayer;
	}

	@Override
	public GameVersusHubGUI build(Replacer rep) {
		return new GameVersusHubGUI(this, rep);
	}

}
