package com.guillaumevdn.bettinggames.lib.gui.element.item.type;

import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItemType;
import com.guillaumevdn.gcore.lib.gui.element.item.type.GUIItemTypes;

/**
 * @author GuillaumeVDN
 */
public final class GUIItemTypesBG {

	public static TypeGame 				BG_GAME;
	public static TypeGUI 				BG_GUI;
	public static TypeGUIGamesRanking 	BG_GUI_GAMES_RANKING;
	public static TypeToggleSetting		BG_TOGGLE_SETTING;

	public static void init() {
		// reassign values here ; after a reload, this class will already have been initialized, so fields as well (and fields would have been registered in the old instance of GUIItemTypes.inst())
		BG_GAME 				= GUIItemTypes.inst().register(new TypeGame("BG_GAME"));
		BG_GUI 					= GUIItemTypes.inst().register(new TypeGUI("BG_GUI"));
		BG_GUI_GAMES_RANKING		= GUIItemTypes.inst().register(new TypeGUIGamesRanking("BG_GUI_GAMES_RANKING"));
		BG_TOGGLE_SETTING		= GUIItemTypes.inst().register(new TypeToggleSetting("BG_TOGGLE_SETTING"));

		// reset valuesCache of ElementGUIItemType ; an ElementGUIItem might already have been loaded, therefore its type as well, so all types would be cached
		ElementGUIItemType.valuesCache.clear();
	}

}
