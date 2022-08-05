package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.coinflip;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameActiveGUIElement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementIntegerList;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameCoinFlipActiveGUIElement extends GameActiveGUIElement<GameCoinFlipActive> {

	private ElementIntegerList playerSlots = addIntegerList("player_slots", Need.required(), TextEditorBG.descriptionGameCoinFlipActiveGUIPlayerSlots);
	private ElementInteger activePlayerSlot = addInteger("active_player_slot", Need.required(), TextEditorBG.descriptionGameCoinFlipActiveGUIPlayerSlots);
	private ElementGUIItem itemPlayer = add(new ElementGUIItem(this, "item_player", Need.required(), TextEditorBG.descriptionGameCoinFlipActiveGUIItemPlayer));

	public GameCoinFlipActiveGUIElement(ElementGame game) {
		super(game);
	}

	public ElementIntegerList getPlayerSlots() {
		return playerSlots;
	}
	
	public ElementInteger getActivePlayerSlot() {
		return activePlayerSlot;
	}

	public ElementGUIItem getItemPlayer() {
		return itemPlayer;
	}

	@Override
	public GameCoinFlipActiveGUI build(GameCoinFlipActive game, Replacer rep) {
		return new GameCoinFlipActiveGUI(this, game, rep);
	}

}
