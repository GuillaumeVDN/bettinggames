package com.guillaumevdn.bettinggames.lib.gui.element;

import java.io.File;
import java.util.List;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.lib.gui.element.item.ElementGUIItemListBG;
import com.guillaumevdn.gcore.TextEditorGeneric;
import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.gui.element.ElementGUI;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementGUIBG extends ElementGUI {

	private ElementGUIItemListBG contents = add(new ElementGUIItemListBG(this, "contents", Need.optional(), TextEditorGeneric.descriptionGuiContents));

	public ElementGUIBG(File file, String id) {
		super(file, id, false);
	}

	protected ElementGUIBG(Element parent, File file, String id, Text editorDescription) {
		super(parent, file, id, false, editorDescription);
	}

	@Override
	public List<ElementGUIItem> getContents() {
		return contents.getActualValues();
	}

	@Override
	public Optional<ElementGUIItem> getContent(String id) {
		return contents.getActualValue(id);
	}

	// ----- super element

	@Override public GPlugin getPlugin() { return BettingGames.inst(); }

}
