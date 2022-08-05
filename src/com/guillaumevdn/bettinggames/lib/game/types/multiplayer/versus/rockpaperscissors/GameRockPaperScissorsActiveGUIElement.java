package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.rockpaperscissors;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameActiveGUIElement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameRockPaperScissorsActiveGUIElement extends GameActiveGUIElement<GameRockPaperScissorsActive> {

	private ElementInteger slotRock = addInteger("slot_rock", Need.required(), TextEditorBG.descriptionGameRockPaperScissorsActiveGUISlotRock);
	private ElementInteger slotPaper = addInteger("slot_paper", Need.required(), TextEditorBG.descriptionGameRockPaperScissorsActiveGUISlotPaper);
	private ElementInteger slotScissors = addInteger("slot_scissors", Need.required(), TextEditorBG.descriptionGameRockPaperScissorsActiveGUISlotScissors);

	public GameRockPaperScissorsActiveGUIElement(ElementGame game) {
		super(game);
	}

	public ElementInteger getSlotRock() {
		return slotRock;
	}

	public ElementInteger getSlotPaper() {
		return slotPaper;
	}

	public ElementInteger getSlotScissors() {
		return slotScissors;
	}

	@Override
	public GameRockPaperScissorsActiveGUI build(GameRockPaperScissorsActive game, Replacer rep) {
		return new GameRockPaperScissorsActiveGUI(this, game, rep);
	}

}
