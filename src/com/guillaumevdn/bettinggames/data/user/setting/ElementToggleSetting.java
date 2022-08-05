package com.guillaumevdn.bettinggames.data.user.setting;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementEnum;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementToggleSetting extends ElementEnum<ToggleSetting> {

	public ElementToggleSetting(Element parent, String id, Need need, Text editorDescription) {
		super(ToggleSetting.class, parent, id, need, editorDescription);
	}

	// editor
	@Override
	public Mat editorIconType() {
		return CommonMats.REDSTONE;
	}

}
