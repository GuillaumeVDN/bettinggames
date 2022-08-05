package com.guillaumevdn.bettinggames.lib.game.types.solo.upgrade;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.element.type.list.ElementItemList;
import com.guillaumevdn.gcore.lib.element.type.map.ElementCurrencyDoubleMap;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementUpgrade extends ContainerElement {

	private ElementString name = addString("name", Need.required(), TextEditorBG.descriptionGameUpgradeUpgradeName);
	private ElementCurrencyDoubleMap costCurrencies = addCurrencyDoubleMap("cost_currencies", Need.optional(), TextEditorBG.descriptionGameUpgradeUpgradeCostCurrencies);
	private ElementItemList costItems = addItemList("cost_items", Need.optional(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameUpgradeUpgradeCostItems);
	private ElementUpgradeResultItemList resultItems = add(new ElementUpgradeResultItemList(this, "result_items", Need.required(), TextEditorBG.descriptionGameUpgradeUpgradeResultItems));
	private ElementItem icon = addItem("icon", Need.required(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameUpgradeUpgradeIcon);

	public ElementUpgrade(Element parent, String id, Need need, Text editorDescription) {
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

	public ElementUpgradeResultItemList getResultItems() {
		return resultItems;
	}

	public ElementItem getIcon() {
		return icon;
	}

	// ----- editor

	@Override
	public Mat editorIconType() {
		return CommonMats.GOLD_INGOT;
	}

}
