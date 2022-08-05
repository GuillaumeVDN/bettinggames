package com.guillaumevdn.bettinggames.lib.gui;

import java.io.File;

import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.map.ElementIntegerIntegerMap;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;

/**
 * @author GuillaumeVDN
 */
public class BetEditCurrencyGUIElement extends ElementGUIBG {

	private ElementIntegerIntegerMap selectors = add(new ElementIntegerIntegerMap(this, "selectors", Need.required(), null));
	private ElementGUIItem itemSelectorAdd = add(new ElementGUIItem(this, "item_selector_add", Need.required(), null));
	private ElementGUIItem itemSelectorWithdraw = add(new ElementGUIItem(this, "item_selector_withdraw", Need.required(), null));
	private ElementGUIItem itemEnterChat = add(new ElementGUIItem(this, "item_enter_chat", Need.required(), null));

	public BetEditCurrencyGUIElement(File file, String id) {
		super(file, id);
	}

	public ElementIntegerIntegerMap getSelectors() {
		return selectors;
	}

	public ElementGUIItem getItemSelectorAdd() {
		return itemSelectorAdd;
	}

	public ElementGUIItem getItemSelectorWithdraw() {
		return itemSelectorWithdraw;
	}

	public ElementGUIItem getItemEnterChat() {
		return itemEnterChat;
	}

}
