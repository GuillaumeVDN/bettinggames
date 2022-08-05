package com.guillaumevdn.bettinggames.lib.gui.element;

import java.util.List;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.lib.serialization.SerializerBG;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementGUIBGReference extends ElementAbstractEnum<ElementGUIBG> {

	public ElementGUIBGReference(Element parent, String id, Need need, Text editorDescription) {
		super(SerializerBG.GUI, false, parent, id, need, editorDescription);
	}

	@Override
	public List<ElementGUIBG> getValues() {
		return CollectionUtils.asList(ConfigBG.guis.values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.CHEST;
	}

}
