package com.guillaumevdn.bettinggames.lib.gui.editor;

import java.util.function.Consumer;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.reflection.Reflection;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public enum Editor {

	GAMES(11, CommonMats.DIAMOND_PICKAXE, TextEditorBG.editorGamesIconName, TextEditorBG.editorGamesTitle, "games"),
	GUIS(13, CommonMats.CHEST, TextEditorBG.editorGUIsIconName, TextEditorBG.editorGUIsTitle, "guis"),
	GUI_ITEMS(15, CommonMats.APPLE, TextEditorBG.editorGlobalGUIItemsIconName, TextEditorBG.editorGlobalGUIItemsTitle, "globalGuiItems"),
	;

	private int slot;
	private ItemStack icon;
	private Consumer<ClickCall> opener;

	Editor(int slot, Mat icon, Text iconName, Text title, String containerFieldName) {
		this.slot = slot;
		this.icon = ItemUtils.addAllFlags(ItemUtils.createItem(icon, iconName.parseLine(), null));
		this.opener = call -> {
			try {
				ElementsContainer container = Reflection.getField("com.guillaumevdn.bettinggames.ConfigBG", containerFieldName).retrieve(null).get();
				EditorGUI gui = container.editorGUI(BettingGames.inst(), title.parseLine(), call);
				if (gui != null) {
					gui.openFor(call.getClicker(), call);
				}
			} catch (Throwable error) {
				BettingGames.inst().getMainLogger().error("Couldn't open editor " + name(), error);
			}
		};
	}

	// ----- get
	public int getSlot() {
		return slot;
	}

	public ItemStack getIcon() {
		return icon;
	}

	// ----- do
	public void open(ClickCall call) {
		opener.accept(call);
	}

}
