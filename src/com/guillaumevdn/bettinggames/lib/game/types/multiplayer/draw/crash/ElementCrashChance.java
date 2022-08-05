package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.crash;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementChancePercentage;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementCrashChance extends ContainerElement {

	private ElementChancePercentage chance = addChancePercentage("chance", Need.required(), TextEditorBG.descriptionGameCrashChanceChance);
	private ElementDouble min = addDouble("min", Need.optional(), TextEditorBG.descriptionGameCrashChanceMin);
	private ElementDouble max = addDouble("max", Need.optional(), TextEditorBG.descriptionGameCrashChanceMax);

	public ElementCrashChance(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	public ElementChancePercentage getChance() {
		return chance;
	}

	public ElementDouble getMin() {
		return min;
	}

	public ElementDouble getMax() {
		return max;
	}

	// ----- editor

	@Override
	public Mat editorIconType() {
		return CommonMats.GOLD_INGOT;
	}

}
