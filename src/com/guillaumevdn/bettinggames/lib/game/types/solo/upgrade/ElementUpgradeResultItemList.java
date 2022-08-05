package com.guillaumevdn.bettinggames.lib.game.types.solo.upgrade;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementUpgradeResultItemList extends ListElement<ElementUpgradeResultItem> {

	public ElementUpgradeResultItemList(Element parent, String id, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
	}

	@Override
	protected ElementUpgradeResultItem createElement(String elementId) {
		return new ElementUpgradeResultItem(this, elementId, Need.optional(), null);
	}

	// ----- editor

	@Override
	public Mat editorIconType() {
		return CommonMats.GOLD_INGOT;
	}

}
