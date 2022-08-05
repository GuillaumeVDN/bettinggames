package com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble;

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
public final class GameTypeBarGamble extends GameTypeSolo {

	public static final String NBT_BARGAMBLE_GAME_ID = "bettinggames_bargamble_gameid";  // same as for BG <2.0
	public static final String NBT_BARGAMBLE_ITEM_ID = "bettinggames_bargamble_itemid";  // same as for BG <2.0

	public GameTypeBarGamble(String id) {
		super(id, CommonMats.POTION);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);
		element.addNotify("notify_buy", Need.optional(), TextEditorBG.descriptionGameBarGambleNotifyBuy);
		element.add(new ElementBarGambleItemList(element, "bargamble_items", Need.required(), TextEditorBG.descriptionGameBarGambleItems));
		element.add(new GameBarGambleHubGUIElement(element));
	}

	@Override
	public GameSoloHub<GameSoloActive> newHub(ElementGame element) {
		return new GameBarGambleHub(element);
	}

}
