package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.GameTypeMultiplayer;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Need;

/**
 * @author GuillaumeVDN
 */
public abstract class GameTypeVersus extends GameTypeMultiplayer {

	public GameTypeVersus(String id, Mat icon) {
		super(id, icon);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);

		element.addInteger("max_concurrent_games", Need.optional(99999), TextEditorBG.descriptionGameDrawMaxConcurrentGames);

		element.add(new GameVersusHubGUIElement(element));
	}

	@Override
	public abstract GameVersusHub newHub(ElementGame element);

}
