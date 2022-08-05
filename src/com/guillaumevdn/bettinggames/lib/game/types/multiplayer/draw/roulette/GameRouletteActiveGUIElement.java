package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameActiveGUIElement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementIntegerList;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameRouletteActiveGUIElement extends GameActiveGUIElement<GameRouletteActive> {

	private ElementIntegerList choiceSlots = addIntegerList("choice_slots", Need.required(), TextEditorBG.descriptionGameRouletteActiveGUIChoiceSlots);
	private ElementInteger activeChoiceSlot = addInteger("active_choice_slot", Need.required(), TextEditorBG.descriptionGameRouletteActiveGUIActiveChoiceSlot);

	public GameRouletteActiveGUIElement(ElementGame game) {
		super(game);
	}

	public ElementIntegerList getChoiceSlots() {
		return choiceSlots;
	}

	public ElementInteger getActiveChoiceSlot() {
		return activeChoiceSlot;
	}

	@Override
	public GameRouletteActiveGUI build(GameRouletteActive game, Replacer rep) {
		return new GameRouletteActiveGUI(this, game, rep);
	}

}
