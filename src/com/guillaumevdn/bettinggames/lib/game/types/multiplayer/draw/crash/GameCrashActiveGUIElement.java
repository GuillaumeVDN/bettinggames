package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.crash;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameActiveGUIElement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameCrashActiveGUIElement extends GameActiveGUIElement<GameCrashActive> {

	private ElementGUIItem itemValue = add(new ElementGUIItem(this, "item_value", Need.required(), TextEditorBG.descriptionGameCrashActiveGUIItemValue));
	private ElementGUIItem itemPlayerActive = add(new ElementGUIItem(this, "item_player_active", Need.required(), TextEditorBG.descriptionGameCrashActiveGUIItemPlayerActive));
	private ElementGUIItem itemPlayerStopped = add(new ElementGUIItem(this, "item_player_stopped", Need.required(), TextEditorBG.descriptionGameCrashActiveGUIItemPlayerStopped));

	public GameCrashActiveGUIElement(ElementGame game) {
		super(game);
	}

	public ElementGUIItem getItemValue() {
		return itemValue;
	}

	public ElementGUIItem getItemPlayerActive() {
		return itemPlayerActive;
	}

	public ElementGUIItem getItemPlayerStopped() {
		return itemPlayerStopped;
	}

	@Override
	public GameCrashActiveGUI build(GameCrashActive game, Replacer rep) {
		return new GameCrashActiveGUI(this, game, rep);
	}

}
