package com.guillaumevdn.bettinggames.lib.game;

import java.util.List;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.lib.serialization.SerializerBG;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnumList;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementGameReferenceList extends ElementAbstractEnumList<ElementGame> {

	public ElementGameReferenceList(Element parent, String id, Need need, Text editorDescription) {
		super(SerializerBG.GAME, false, parent, id, need, editorDescription);
	}

	@Override
	public List<ElementGame> getValues() {
		return CollectionUtils.asList(ConfigBG.games.values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.CHEST;
	}

}
