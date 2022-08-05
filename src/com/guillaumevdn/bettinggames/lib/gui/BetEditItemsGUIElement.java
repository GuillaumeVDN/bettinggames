package com.guillaumevdn.bettinggames.lib.gui;

import java.io.File;

import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;

/**
 * @author GuillaumeVDN
 */
public class BetEditItemsGUIElement extends ElementGUIBG {

	private ElementStringList betItemAddLore = addStringList("bet_item_add_lore", Need.optional(), null);

	public BetEditItemsGUIElement(File file, String id) {
		super(file, id);
	}

	public ElementStringList getBetItemAddLore() {
		return betItemAddLore;
	}

}
