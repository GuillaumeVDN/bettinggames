package com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementChancePercentage;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.element.type.list.ElementPotionEffectList;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementBarGambleChance extends ContainerElement {

	private ElementChancePercentage chance = addChancePercentage("chance", Need.required(), TextEditorBG.descriptionGameBarGambleItemChanceChance);
	private ElementDouble min = addDouble("min", Need.optional(), TextEditorBG.descriptionGameBarGambleItemChanceMin);
	private ElementDouble max = addDouble("max", Need.optional(), TextEditorBG.descriptionGameBarGambleItemChanceMax);
	private ElementPotionEffectList effects = addPotionEffectList("effects", Need.optional(), TextEditorBG.descriptionGameBarGambleItemChanceEffects);

	public ElementBarGambleChance(Element parent, String id, Need need, Text editorDescription) {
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

	public ElementPotionEffectList getEffects() {
		return effects;
	}

	// ----- editor

	@Override
	public Mat editorIconType() {
		return CommonMats.GOLD_INGOT;
	}

}
