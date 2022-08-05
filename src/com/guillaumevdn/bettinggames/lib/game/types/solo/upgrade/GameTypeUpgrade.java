package com.guillaumevdn.bettinggames.lib.game.types.solo.upgrade;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.solo.GameSoloActive;
import com.guillaumevdn.bettinggames.lib.game.types.solo.GameSoloHub;
import com.guillaumevdn.bettinggames.lib.game.types.solo.GameTypeSolo;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;

/**
 * @author GuillaumeVDN
 */
public final class GameTypeUpgrade extends GameTypeSolo {

	public GameTypeUpgrade(String id) {
		super(id, CommonMats.DIAMOND_SWORD);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);
		element.add(new ElementUpgradeList(element, "upgrades", Need.required(), TextEditorBG.descriptionGameUpgradeUpgrades));
		element.add(new GameUpgradeHubGUIElement(element));
	}

	@Override
	public GameSoloHub<GameSoloActive> newHub(ElementGame element) {
		return new GameUpgradeHub(element);
	}

}
