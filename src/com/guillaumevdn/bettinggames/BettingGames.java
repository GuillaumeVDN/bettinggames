package com.guillaumevdn.bettinggames;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.bettinggames.command.ArgMenu;
import com.guillaumevdn.bettinggames.command.ArgRoot;
import com.guillaumevdn.bettinggames.command.ArgTop;
import com.guillaumevdn.bettinggames.command.ArgWithdraw;
import com.guillaumevdn.bettinggames.data.BGDataManager;
import com.guillaumevdn.bettinggames.game.DrawGame;
import com.guillaumevdn.bettinggames.game.Game;
import com.guillaumevdn.bettinggames.game.GameManager;
import com.guillaumevdn.bettinggames.gui.GuiManager;
import com.guillaumevdn.bettinggames.util.Bet;
import com.guillaumevdn.bettinggames.util.BetItemsManager;
import com.guillaumevdn.bettinggames.util.ChatInput;

import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.data.DataManager.BackEnd;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;

// TODO : add more commands, such as join game directly by ID or so
// TODO : force draw when a guy with permission clicks the draw item
public class BettingGames extends GPlugin implements Listener {

	// ------------------------------------------------------------
	// Instance
	// ------------------------------------------------------------

	private static BettingGames instance;

	public static BettingGames inst() {
		return instance;
	}

	public BettingGames() {
		instance = this;
	}

	// ------------------------------------------------------------
	// Fields
	// ------------------------------------------------------------

	// fields
	private GameManager gameManager;
	private BetItemsManager betItemsManager;
	private GuiManager guiManager;
	private Map<Player, ChatInput> chatInputs = new HashMap<Player, ChatInput>();
	private Map<Player, GUI> lastGUIs = new HashMap<Player, GUI>();

	// getters
	public GameManager getGameManager() {
		return gameManager;
	}

	public BetItemsManager getBetItemsManager() {
		return betItemsManager;
	}

	public GuiManager getGuiManager() {
		return guiManager;
	}

	public Map<Player, ChatInput> getChatInputs() {
		return chatInputs;
	}

	public Map<Player, GUI> getLastGUIs() {
		return lastGUIs;
	}

	// ------------------------------------------------------------
	// Data and configuration
	// ------------------------------------------------------------

	private BGDataManager dataManager = null;
	private YMLConfiguration configuration = null;
	private ClickeableItem backItem;
	private ItemData betItem, betItemDraw, betItemDrawing, betGuiItemMoney, betGuiItemItems, rankingSelfPageItem;
	private List<Integer> mainBorderSlots = new ArrayList<Integer>();
	private List<Mat> borderTypes = new ArrayList<Mat>();
	private Mat movingBorderType = null;

	public ClickeableItem getBackItem() {
		return backItem;
	}

	public ItemData getBetItem() {
		return betItem;
	}

	public ItemData getBetItemDraw() {
		return betItemDraw;
	}

	public ItemData getBetItemDrawing() {
		return betItemDrawing;
	}

	public ItemData getBetGuiItemMoney() {
		return betGuiItemMoney;
	}

	public ItemData getBetGuiItemItems() {
		return betGuiItemItems;
	}

	public ItemData getRankingSelfPageItem() {
		return rankingSelfPageItem;
	}

	public List<Integer> getMainBorderSlots() {
		return mainBorderSlots;
	}

	public List<Mat> getBorderTypes() {
		return borderTypes;
	}

	public Mat getMovingBorderType() {
		return movingBorderType;
	}

	@Override
	public YMLConfiguration getConfiguration() {
		return configuration;
	}

	public BGDataManager getData() {
		return dataManager;
	}

	@Override
	protected void unregisterData() {
		dataManager.disable();
	}

	@Override
	public void resetData() {
		dataManager.reset();
	}

	// ------------------------------------------------------------
	// Activation
	// ------------------------------------------------------------

	@Override
	protected boolean preEnable() {
		// spigot resource id
		spigotResourceId = 63503;
		// succes
		return true;
	}

	@Override
	protected boolean innerReload() {
		// configuration
		this.configuration = new YMLConfiguration(this, new File(getDataFolder() + "/config.yml"), "config.yml", false, true);
		success("Loaded config.yml");

		// load locale file
		reloadLocale(BGLocale.file);

		// settings
		ItemData backItem = getConfiguration().getItem("back_item");
		if (backItem != null) {
			this.backItem = new ClickeableItem(backItem) {
				@Override
				public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					if (lastGUIs.containsKey(player) && lastGUIs.get(player).isRegistered()) {
						lastGUIs.get(player).open(player);
					} else {
						GUI mainGUI = BettingGames.inst().getGuiManager().getNewGUI("main_gui");
						if (mainGUI == null) {
							BettingGames.instance.messageError(player, "Could not find any gui with id 'main_gui'.");
							BettingGames.inst().warning("Trying to open GUI main_gui but doesn't exist (from command)");
						} else {
							mainGUI.open(player);
						}
					}
					return true;
				}
			};
		}
		betItem = getConfiguration().getItem("bet_item");
		betItemDraw = getConfiguration().getItem("draw_item");
		betItemDrawing = getConfiguration().getItem("drawing_item");
		betGuiItemMoney = getConfiguration().getItem("bet_gui_item_money");
		betGuiItemItems = getConfiguration().getItem("bet_gui_item_items");
		rankingSelfPageItem = getConfiguration().getItem("ranking_self_page_item");

		for (String raw : Utils.split(",", getConfiguration().getString("main_border_slots", ""), false)) {
			try {
				mainBorderSlots.add(Integer.parseInt(raw));
			} catch (Throwable ignored) {}
		}

		for (String raw : getConfiguration().getList("border_types", Utils.emptyList())) {
			Mat mat = Mat.valueOf(raw);
			if (mat != null && !borderTypes.contains(mat)) {
				borderTypes.add(mat);
			}
		}

		movingBorderType = Mat.valueOf(getConfiguration().getString("moving_border_type", "WHITE_STAINED_GLASS_PANE"));

		// game manager
		if (gameManager == null) {
			gameManager = new GameManager();
		} else {
			cancelGames();
		}
		gameManager.reloadConfig();

		// bet items manager
		if (betItemsManager == null) {
			betItemsManager = new BetItemsManager();
		}
		betItemsManager.reloadConfig();

		// gui manager
		if (guiManager == null) {
			guiManager = new GuiManager();
		}
		guiManager.reloadConfig();

		// data manager
		if (dataManager == null) {
			BackEnd backend = getConfiguration().getEnumValue("data.backend", BackEnd.class, BackEnd.JSON);
			if (backend == null) {
				backend = BackEnd.JSON;
			}
			this.dataManager = new BGDataManager(backend);
			dataManager.enable();
		} else {
			dataManager.synchronize();
		}

		// success
		return true;
	}

	// ----------------------------------------------------------------------
	// Enable
	// ----------------------------------------------------------------------

	@Override
	protected boolean enable() {
		// call reload
		innerReload();

		// register events
		Bukkit.getPluginManager().registerEvents(new Listeners(), this);

		// register command
		ArgRoot root = new ArgRoot();
		registerCommand(root, BGPerm.BETTINGGAMES_ADMIN);
		root.addChild(new ArgWithdraw());
		root.addChild(new ArgTop());
		root.addChild(new ArgMenu());
		
		// return
		return true;
	}

	// ----------------------------------------------------------------------
	// Disable
	// ----------------------------------------------------------------------

	@Override
	protected void disable() {
		cancelGames();
	}

	private void cancelGames() {
		// cancel games, refund bets and stop tasks
		for (Game game : gameManager.getGames().values()) {
			game.cancelAll(true);
			for (OfflinePlayer bettor : game.getPlayers().keySet()) {
				for (Bet bet : game.getBets(bettor).values()) {
					bet.give(bettor);
				}
			}
			game.getPlayers().clear();
			if (game instanceof DrawGame) {
				((DrawGame) game).getDrawTask().cancel();
			}
			game.getMainGUI().unregister();
		}
		gameManager.getGames().clear();
	}

}
