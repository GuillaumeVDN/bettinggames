package com.guillaumevdn.bettinggames.gui;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.game.GameType;

import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;

public class GuiManager {

	// fields and constructor
	public ItemData ITEM_PAGE_PREVIOUS = new ItemData("page_previous", 45, Mat.ARROW, 1, "§7Previous page", null);
	public ItemData ITEM_PAGE_NEXT = new ItemData("page_next", 53, Mat.ARROW, 1, "§7Next page", null);
	private GUI mainGUI;
	private Map<String, BgGUISettings> guis = new HashMap<String, BgGUISettings>();

	public GuiManager() {
	}

	// getters
	public GUI getMainGUI() {
		return mainGUI;
	}

	// methods
	public void reloadConfig() {
		// config
		YMLConfiguration config = new YMLConfiguration(BettingGames.inst(), new File(BettingGames.inst().getDataFolder(), "guis.yml"), "guis.yml", true, true);

		// unregister all
		unregisterGUIs();

		// page items
		ITEM_PAGE_PREVIOUS = config.getItem("previous_page_item");
		ITEM_PAGE_NEXT = config.getItem("next_page_item");
		if (ITEM_PAGE_PREVIOUS.getSlot() == -1) {
			ITEM_PAGE_PREVIOUS.setSlot(45);
		}
		if (ITEM_PAGE_NEXT.getSlot() == -1) {
			ITEM_PAGE_NEXT.setSlot(53);
		}

		// load GUIs
		for (String guiId : config.getKeysForSection("guis", false)) {
			try {
				// settings
				String name = config.getString("guis." + guiId + ".name", "GUI " + guiId);
				int size = config.getInt("guis." + guiId + ".size", 54);
				List<BgGUIItem> content = new ArrayList<BgGUIItem>();
				// load content
				for (String itemId : config.getKeysForSection("guis." + guiId + ".content", false)) {
					try {
						ItemData item = config.getItem("guis." + guiId + ".content." + itemId);
						if (item == null) {
							item = new ItemData(itemId, config.getInt("guis." + guiId + ".content." + itemId + ".slot", -1), -1, null);
						}
						if (config.contains("guis." + guiId + ".content." + itemId + ".link")) {
							content.add(new BgGUIItem(itemId, item, config.getString("guis." + guiId + ".content." + itemId + ".link", null), null, null, null, null, -1));
						} else if (config.contains("guis." + guiId + ".content." + itemId + ".game")) {
							content.add(new BgGUIItem(itemId, item, null, config.getString("guis." + guiId + ".content." + itemId + ".game", null), null, null, null, -1));
						} else if (config.contains("guis." + guiId + ".content." + itemId + ".commands")) {
							content.add(new BgGUIItem(itemId, item, null, null, config.getList("guis." + guiId + ".content." + itemId + ".commands", null), null, null, -1));
						} else if (config.contains("guis." + guiId + ".content." + itemId + ".ranking_game_types")) {
							List<GameType> rankingGamesTypes = new ArrayList<GameType>();
							for (String id : config.getList("guis." + guiId + ".content." + itemId + ".ranking_game_types", null)) {
								GameType type = GameType.getType(id);
								if (type != null) {
									rankingGamesTypes.add(type);
								}
							}
							content.add(new BgGUIItem(itemId, item, null, null, config.getList("guis." + guiId + ".content." + itemId + ".commands", null),
									config.getStringFormatted("guis." + guiId + ".content." + itemId + ".ranking_name", itemId), rankingGamesTypes, config.getInt("guis." + guiId + ".content." + itemId + ".ranking_limit", -1)));
						} else {
							content.add(new BgGUIItem(itemId, item));
						}
					} catch (Throwable exception) {
						BettingGames.inst().error("Could not load item named " + itemId + " for GUI " + guiId + " :");
						exception.printStackTrace();
					}
				}
				registerGUI(guiId, name, size, content);
				BettingGames.inst().success("Loaded GUI " + guiId + " (size : " + size + ", items : " + content.size() + ")");
			} catch (Throwable exception) {
				BettingGames.inst().error("Could not load gui named " + guiId + " :");
				exception.printStackTrace();
			}
		}
	}

	public void registerGUI(String id, String name, int size, List<BgGUIItem> content) {
		guis.put(id, new BgGUISettings(id, name, size, content));
	}

	public BgGUI getNewGUI(String id) {
		if (!guis.containsKey(id)) {
			return null;
		}
		return new BgGUI(guis.get(id));
	}

	public void unregisterGUIs() {
		guis.clear();
	}

}
