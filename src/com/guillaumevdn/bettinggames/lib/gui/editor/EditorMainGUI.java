package com.guillaumevdn.bettinggames.lib.gui.editor;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.gcore.lib.element.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.GUIType;

/**
 * @author GuillaumeVDN
 */
public class EditorMainGUI extends EditorGUI {

	public EditorMainGUI() {
		super(BettingGames.inst(), TextEditorBG.editorMainTitle.parseLine(), null, GUIType.CHEST_3_ROW);
	}

	// ----- fill
	@Override
	protected boolean doFill() {
		for (Editor editor : Editor.values()) {
			setPersistentItem(new GUIItem("editor_" + editor.name(), editor.getSlot(), editor.getIcon(), call -> editor.open(call)));
		}
		return true;
	}

}
