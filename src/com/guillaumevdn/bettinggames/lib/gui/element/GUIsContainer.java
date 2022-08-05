package com.guillaumevdn.bettinggames.lib.gui.element;

import java.io.File;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;

/**
 * @author GuillaumeVDN
 */
public class GUIsContainer extends ElementsContainer<ElementGUIBG> {

	public GUIsContainer() {
		super(BettingGames.inst(), "GUI", ElementGUIBG.class, BettingGames.inst().getDataFile("guis/"));
	}

	@Override
	protected ElementGUIBG createElement(File file, String id) {
		return new ElementGUIBG(file, id);
	}

}
