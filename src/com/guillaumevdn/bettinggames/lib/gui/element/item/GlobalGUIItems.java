package com.guillaumevdn.bettinggames.lib.gui.element.item;

import java.io.File;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;

/**
 * @author GuillaumeVDN
 */
public class GlobalGUIItems extends ElementsContainer<ElementGlobalGUIItem> {

	public GlobalGUIItems() {
		super(BettingGames.inst(), "global GUI item", ElementGlobalGUIItem.class, BettingGames.inst().getDataFile("global_gui_items/"));
	}

	@Override
	protected ElementGlobalGUIItem createElement(File file, String id) {
		return new ElementGlobalGUIItem(file, id);
	}

}
