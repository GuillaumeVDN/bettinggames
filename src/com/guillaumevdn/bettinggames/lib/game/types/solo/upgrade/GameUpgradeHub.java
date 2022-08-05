package com.guillaumevdn.bettinggames.lib.game.types.solo.upgrade;

import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.solo.GameSoloActive;
import com.guillaumevdn.bettinggames.lib.game.types.solo.GameSoloHub;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;

/**
 * @author GuillaumeVDN
 */
public class GameUpgradeHub extends GameSoloHub<GameSoloActive> /* no actual active game for this one */ {

	public GameUpgradeHub(ElementGame element) {
		super(element);
	}

	private GameUpgradeHubGUI gui = null;

	@Override
	public final ActiveGUI getGUI() {
		return gui != null ? gui : (gui = getGameElement().getElementAs("hub_gui", GameUpgradeHubGUIElement.class).build(getDisplayReplacer()));
	}

	@Override
	public final void resetGUI() {
		if (gui != null) {
			gui.deactivate(true);
			gui = null;
		}
	}

}
