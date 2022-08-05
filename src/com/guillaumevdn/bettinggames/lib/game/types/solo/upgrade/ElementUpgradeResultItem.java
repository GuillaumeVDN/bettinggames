package com.guillaumevdn.bettinggames.lib.game.types.solo.upgrade;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementChancePercentage;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementUpgradeResultItem extends ContainerElement {

	private ElementBoolean isWin = addBoolean("is_win", Need.optional(false), TextEditorBG.descriptionGameUpgradeUpgradeResultItemIsWin);
	private ElementChancePercentage chance = addChancePercentage("chance", Need.required(), TextEditorBG.descriptionGameUpgradeUpgradeResultItemChance);
	private ElementItem item = addItem("item", Need.optional(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameUpgradeUpgradeResultItemItem);

	public ElementUpgradeResultItem(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	public ElementBoolean getIsWin() {
		return isWin;
	}

	public ElementChancePercentage getChance() {
		return chance;
	}

	public ElementItem getItem() {
		return item;
	}

	// ----- editor

	@Override
	public Mat editorIconType() {
		return CommonMats.GOLD_INGOT;
	}

}
