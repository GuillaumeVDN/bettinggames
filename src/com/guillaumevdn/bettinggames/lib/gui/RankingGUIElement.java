package com.guillaumevdn.bettinggames.lib.gui;

import java.io.File;

import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;

/**
 * @author GuillaumeVDN
 */
public class RankingGUIElement extends ElementGUIBG {

	private ElementString itemName = addString("item_name", Need.required(), null);
	private ElementStringList itemLore = addStringList("item_lore", Need.required(), null);
	private ElementStringList itemLoreGame = addStringList("item_lore_game", Need.required(), null);

	public RankingGUIElement(File file, String id) {
		super(file, id);
	}

	public ElementString getItemName() {
		return itemName;
	}

	public ElementStringList getItemLore() {
		return itemLore;
	}

	public ElementStringList getItemLoreGame() {
		return itemLoreGame;
	}

}
