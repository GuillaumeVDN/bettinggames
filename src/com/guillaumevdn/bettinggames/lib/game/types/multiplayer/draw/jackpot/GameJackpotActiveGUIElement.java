package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.jackpot;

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
public class GameJackpotActiveGUIElement extends GameActiveGUIElement<GameJackpotActive> {

	private ElementIntegerList playerSlots = addIntegerList("player_slots", Need.required(), TextEditorBG.descriptionGameJackpotActiveGUIPlayerSlots);
	private ElementInteger activePlayerSlot = addInteger("active_player_slot", Need.required(), TextEditorBG.descriptionGameJackpotActiveGUIPlayerSlots);
	private ElementGUIItem itemPlayer = add(new ElementGUIItem(this, "item_player", Need.required(), TextEditorBG.descriptionGameJackpotActiveGUIItemPlayer));

	public GameJackpotActiveGUIElement(ElementGame game) {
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
	public GameJackpotActiveGUI build(GameJackpotActive game, Replacer rep) {
		return new GameJackpotActiveGUI(this, game, rep);
	}

}
