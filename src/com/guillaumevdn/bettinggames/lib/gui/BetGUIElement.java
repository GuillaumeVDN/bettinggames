package com.guillaumevdn.bettinggames.lib.gui;

import java.io.File;
import java.util.ArrayList;

import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementIntegerList;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;

/**
 * @author GuillaumeVDN
 */
public class BetGUIElement extends ElementGUIBG {

	private ElementIntegerList currenciesSlots = addIntegerList("currencies_slots", Need.optional(new ArrayList<>(0)), null);
	private ElementGUIItem itemBetCurrencyInactive = add(new ElementGUIItem(this, "item_bet_currency_inactive", Need.required(), null));
	private ElementGUIItem itemBetCurrencyActive = add(new ElementGUIItem(this, "item_bet_currency_active", Need.required(), null));
	private ElementGUIItem itemBetItemsInactive = add(new ElementGUIItem(this, "item_bet_items_inactive", Need.required(), null));
	private ElementGUIItem itemBetItemsActive = add(new ElementGUIItem(this, "item_bet_items_active", Need.required(), null));

	public BetGUIElement(File file, String id) {
		super(file, id);
	}

	public ElementIntegerList getCurrenciesSlots() {
		return currenciesSlots;
	}

	public ElementGUIItem getItemBetCurrencyInactive() {
		return itemBetCurrencyInactive;
	}

	public ElementGUIItem getItemBetCurrencyActive() {
		return itemBetCurrencyActive;
	}

	public ElementGUIItem getItemBetItemsActive() {
		return itemBetItemsActive;
	}

	public ElementGUIItem getItemBetItemsInactive() {
		return itemBetItemsInactive;
	}

}
