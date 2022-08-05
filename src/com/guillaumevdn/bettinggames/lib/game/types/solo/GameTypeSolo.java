package com.guillaumevdn.bettinggames.lib.game.types.solo;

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
public abstract class GameTypeSolo extends GameType {

	public GameTypeSolo(String id, Mat icon) {
		super(id, icon);
	}

	// elements
	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);
		element.add(new ElementWinLoseBehavior(element, "on_win", Need.optional(), TextEditorBG.descriptionGameOnWinBehavior));
		element.add(new ElementWinLoseBehavior(element, "on_lose", Need.optional(), TextEditorBG.descriptionGameOnLoseBehavior));
	}

	// hub
	@Override
	public abstract GameHub newHub(ElementGame element);

}
