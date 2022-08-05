package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementChancePercentage;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementRouletteChoice extends ContainerElement {

	private ElementString name = addString("name", Need.required(), TextEditorBG.descriptionGameRouletteChoiceName);
	private ElementChancePercentage chance = addChancePercentage("chance", Need.required(), TextEditorBG.descriptionGameRouletteChoiceChance);
	private ElementDouble multiplier = addDouble("multiplier", Need.required(), 0d, TextEditorBG.descriptionGameRouletteChoiceMultiplier);
	private ElementItem icon = addItem("icon", Need.required(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameRouletteChoiceIcon);
	private ElementItem iconBetInactive = addItem("icon_bet_inactive", Need.required(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameRouletteChoiceIconBetInactive);
	private ElementItem iconBetActive = addItem("icon_bet_active", Need.required(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameRouletteChoiceIconBetActive);

	public ElementRouletteChoice(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	public ElementString getName() {
		return name;
	}

	public ElementChancePercentage getChance() {
		return chance;
	}

	public ElementDouble getMultiplier() {
		return multiplier;
	}

	public ElementItem getIcon() {
		return icon;
	}

	public ElementItem getIconBetInactive() {
		return iconBetInactive;
	}

	public ElementItem getIconBetActive() {
		return iconBetActive;
	}

	// ----- editor

	@Override
	public Mat editorIconType() {
		return CommonMats.GOLD_INGOT;
	}

}
