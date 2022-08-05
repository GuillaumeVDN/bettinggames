package com.guillaumevdn.bettinggames.lib.game.types.multiplayer;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.element.ElementWinLoseBehavior;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.GameType;
import com.guillaumevdn.bettinggames.lib.game.types.GameHub;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Need;

/**
 * @author GuillaumeVDN
 */
public abstract class GameTypeMultiplayer extends GameType {

	public GameTypeMultiplayer(String id, Mat icon) {
		super(id, icon);
	}

	// elements
	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);
		element.addCurrencyList("allow_bet_currencies", Need.optional(), TextEditorBG.descriptionGameAllowBetCurrencies);
		element.addBoolean("allow_bet_items", Need.optional(), TextEditorBG.descriptionGameAllowBetItems);
		element.addCurrencyDoubleMap("min_bet_currencies", Need.optional(), TextEditorBG.descriptionGameMinBetCurrencies);
		element.addCurrencyDoubleMap("max_bet_currencies", Need.optional(), TextEditorBG.descriptionGameMaxBetCurrencies);
		element.addInteger("min_bet_items", Need.optional(), TextEditorBG.descriptionGameMinBetItems);
		element.addInteger("max_bet_items", Need.optional(), TextEditorBG.descriptionGameMaxBetItems);
		element.add(new ElementWinLoseBehavior(element, "on_win", Need.optional(), TextEditorBG.descriptionGameOnWinBehavior));
		element.add(new ElementWinLoseBehavior(element, "on_lose", Need.optional(), TextEditorBG.descriptionGameOnLoseBehavior));
	}

	// hub
	@Override
	public abstract GameHub newHub(ElementGame element);

}
