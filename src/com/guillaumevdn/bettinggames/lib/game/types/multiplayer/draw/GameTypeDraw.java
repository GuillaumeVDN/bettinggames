package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.GameTypeMultiplayer;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.time.TimeUnit;

/**
 * @author GuillaumeVDN
 */
public abstract class GameTypeDraw extends GameTypeMultiplayer {

	public GameTypeDraw(String id, Mat icon) {
		super(id, icon);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);

		element.addInteger("draw_players", Need.optional(1), 1, TextEditorBG.descriptionGameDrawPlayers);
		element.addDuration("draw_delay", Need.optional(), 30, TimeUnit.SECOND, TextEditorBG.descriptionGameDrawDelay);
		element.addInteger("max_concurrent_games", Need.optional(99999), TextEditorBG.descriptionGameDrawMaxConcurrentGames);

		element.addDuration("lock_bets_on_draw_delay", Need.optional(), 5, TimeUnit.SECOND, TextEditorBG.descriptionGameLockBetsOnDrawDelay);

		element.add(new GameDrawHubGUIElement(element));
	}

	@Override
	public abstract GameDrawHub newHub(ElementGame element);

}
