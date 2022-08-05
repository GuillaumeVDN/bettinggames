package com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.element.type.list.ElementItemList;
import com.guillaumevdn.gcore.lib.element.type.map.ElementCurrencyDoubleMap;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.IntegerPair;

/**
 * @author GuillaumeVDN
 */
public class ElementBarGambleItem extends ContainerElement {

	private ElementString name = addString("name", Need.required(), TextEditorBG.descriptionGameBarGambleItemName);
	private ElementCurrencyDoubleMap costCurrencies = addCurrencyDoubleMap("cost_currencies", Need.optional(), TextEditorBG.descriptionGameBarGambleItemCostCurrencies);
	private ElementItemList costItems = addItemList("cost_items", Need.optional(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameBarGambleItemCostCurrencies);
	private ElementBarGambleChanceList chances = add(new ElementBarGambleChanceList(this, "chances", Need.required(), TextEditorBG.descriptionGameBarGambleItemChances));
	private ElementItem item = addItem("item", Need.required(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameBarGambleItemItem);
	private ElementStringList itemLocations = addStringList("item_locations", Need.optional(), null, TextEditorBG.descriptionGameBarGambleItemItemLocations);

	public ElementBarGambleItem(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	public ElementString getName() {
		return name;
	}

	public ElementCurrencyDoubleMap getCostCurrencies() {
		return costCurrencies;
	}

	public ElementItemList getCostItems() {
		return costItems;
	}

	public ElementBarGambleChanceList getChances() {
		return chances;
	}

	public ElementItem getItem() {
		return item;
	}

	public ElementStringList getItemLocations() {
		return itemLocations;
	}

	public List<IntegerPair> parseItemLocations(Replacer replacer) {
		List<IntegerPair> result = new ArrayList<>();
		for (String location : itemLocations.parse(replacer).orEmptyList()) {
			try {
				String[] split = location.split(",");
				if (split.length == 1) {
					result.add(IntegerPair.of(-1, Integer.parseInt(split[0])));
				} else if (split.length == 2) {
					result.add(IntegerPair.of(Integer.parseInt(split[0]), Integer.parseInt(split[1])));
				}
			} catch (Throwable ignored) {}
		}
		return result;
	}

	// ----- editor

	@Override
	public Mat editorIconType() {
		return CommonMats.GOLD_INGOT;
	}

}
