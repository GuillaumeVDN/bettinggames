package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementRouletteChoiceList extends ListElement<ElementRouletteChoice> {

	public ElementRouletteChoiceList(Element parent, String id, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
	}

	@Override
	protected ElementRouletteChoice createElement(String elementId) {
		return new ElementRouletteChoice(this, elementId, Need.optional(), null);
	}

	// ----- editor

	@Override
	public Mat editorIconType() {
		return CommonMats.GOLD_INGOT;
	}

}
