package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameHubGUIElement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameDrawHubGUIElement extends GameHubGUIElement {

	private ElementGUIItem itemBet = add(new ElementGUIItem(this, "item_bet", Need.required(), TextEditorBG.descriptionGameDrawHubGUIItemBet));
	private ElementGUIItem itemDraw = add(new ElementGUIItem(this, "item_draw", Need.required(), TextEditorBG.descriptionGameDrawHubGUIItemDraw));
	private ElementGUIItem itemDrawAwaitingGames = add(new ElementGUIItem(this, "item_draw_awaiting_games", Need.required(), TextEditorBG.descriptionGameDrawHubGUIItemDrawAwaitingGames));
	private ElementGUIItem itemDrawAwaitingPlayers = add(new ElementGUIItem(this, "item_draw_awaiting_players", Need.required(), TextEditorBG.descriptionGameDrawHubGUIItemDrawAwaitingPlayers));
	private ElementGUIItem itemDrawCountdown = add(new ElementGUIItem(this, "item_draw_countdown", Need.required(), TextEditorBG.descriptionGameDrawHubGUIItemDrawCountdown));
	private ElementGUIItem itemPlayer = add(new ElementGUIItem(this, "item_player", Need.required(), TextEditorBG.descriptionGameDrawHubGUIItemPlayer));

	public GameDrawHubGUIElement(ElementGame game) {
		super(game);
	}

	public ElementGUIItem getItemBet() {
		return itemBet;
	}

	public ElementGUIItem getItemDraw() {
		return itemDraw;
	}

	public ElementGUIItem getItemDrawAwaitingGames() {
		return itemDrawAwaitingGames;
	}

	public ElementGUIItem getItemDrawAwaitingPlayers() {
		return itemDrawAwaitingPlayers;
	}

	public ElementGUIItem getItemDrawCountdown() {
		return itemDrawCountdown;
	}

	public ElementGUIItem getItemPlayer() {
		return itemPlayer;
	}

	@Override
	public GameDrawHubGUI build(Replacer rep) {
		return new GameDrawHubGUI(this, rep);
	}

}
