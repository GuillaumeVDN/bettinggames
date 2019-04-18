package com.guillaumevdn.bettinggames.gui;

import java.util.List;

import com.guillaumevdn.bettinggames.game.GameType;

import com.guillaumevdn.gcore.lib.gui.ItemData;

public class BgGUIItem {

	// fields and constructors
	private String id;
	private ItemData item;
	private String link, game;
	private List<String> commands;
	private String rankingName;
	private List<GameType> rankingGamesTypes;
	private int rankingLimit;

	public BgGUIItem(String id, ItemData item) {
		this(id, item, null, null, null, null, null, -1);
	}

	public BgGUIItem(String id, ItemData item, String link, String game, List<String> commands, String rankingName, List<GameType> rankingGamesTypes, int rankingLimit) {
		this.id = id;
		this.item = item;
		this.link = link;
		this.game = game;
		this.commands = commands;
		this.rankingName = rankingName;
		this.rankingGamesTypes = rankingGamesTypes;
		this.rankingLimit = rankingLimit;
	}

	// getters
	public String getId() {
		return id;
	}

	public ItemData getItemData() {
		return item;
	}

	public String getLink() {
		return link;
	}

	public String getGame() {
		return game;
	}

	public List<String> getCommands() {
		return commands;
	}

	public String getRankingName() {
		return rankingName;
	}

	public List<GameType> getRankingGamesTypes() {
		return rankingGamesTypes;
	}

	public int getRankingLimit() {
		return rankingLimit;
	}

}
