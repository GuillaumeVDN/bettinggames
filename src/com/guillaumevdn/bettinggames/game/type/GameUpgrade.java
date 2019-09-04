package com.guillaumevdn.bettinggames.game.type;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.data.BGUser;
import com.guillaumevdn.bettinggames.game.Game;
import com.guillaumevdn.bettinggames.game.GameType;
import com.guillaumevdn.bettinggames.util.Bet;
import com.guillaumevdn.bettinggames.util.MainAnimationTask;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.util.Utils;

public class GameUpgrade extends Game implements Listener {

	// fields and constructor
	private GUI mainGUI;
	private List<Object> items = new ArrayList<Object>();
	private List<RunningUpgrade> running = new ArrayList<RunningUpgrade>();

	public GameUpgrade(String id) {
		super(GameType.UPGRADE, id);
	}

	// settings
	@Override
	public String loadSettings(YMLConfiguration config, String path) {
		String error = super.loadSettings(config, path);
		// load items
		for (String key : config.getKeysForSection(path + ".gui_items", false)) {
			// upgrade item
			if (config.getBoolean(path + ".gui_items." + key + ".upgrade_item", false)) {
				// item
				ItemData item = null;
				if (config.contains(path + ".gui_items." + key + ".main_item")) {
					item = config.getItem(path + ".gui_items." + key + ".main_item");
				} else {
					if (error == null) error = "(gui item '" + key + "') missing setting 'main_item'";
				}
				// results
				List<UpgradeItemResult> results = new ArrayList<UpgradeItemResult>();
				for (String resultId : config.getKeysForSection(path + ".gui_items." + key + ".results", false)) {
					// cost
					double cost = config.getDouble(path + ".gui_items." + key + ".results." + resultId + ".cost", 1D);
					if (cost < 1) if (error == null) error = "(gui item '" + key + "', result item '" + resultId + "') cost must be at least 1.0";
					// chance
					int chance = config.getInt(path + ".gui_items." + key + ".results." + resultId + ".chance", 1);
					if (chance < 1 || chance > 100) if (error == null) error = "(gui item '" + key + "', result item '" + resultId + "') chance must be between 1 and 100 (inclusive)";
					// item
					ItemData resultItem = null;
					if (config.contains(path + ".gui_items." + key + ".results." + resultId + ".item")) {
						resultItem = config.getItem(path + ".gui_items." + key + ".results." + resultId + ".item");
					} else {
						if (error == null) error = "(gui item '" + key + "', result item '" + resultId + "') missing setting 'item'";
					}
					// add if valid
					if (cost >= 1 && chance >= 1 && chance <= 100 && resultItem != null) {
						results.add(new UpgradeItemResult(resultId, cost, chance, resultItem));
					}
				}
				if (results.isEmpty()) if (error == null) error = "(gui item '" + key + "') results cannot be empty";
				// add if valid
				if (item != null && !results.isEmpty()) {
					items.add(new UpgradeItem(key, item, results));
				}
			}
			// regular item
			else {
				items.add(config.getItem(path + ".gui_items." + key));
			}
		}
		return error;
	}

	// main GUI
	private MainAnimationTask animationTask;

	@Override
	public void initializeMainGUI() {
		// init main GUI
		this.mainGUI = new GUI(BettingGames.inst(), mainGUIName, 54, GUI.SLOTS_0_TO_44, false) {
			@Override
			protected void onUnregister() {
				if (animationTask != null) {
					animationTask.cancel();
				}
			}
		};
		// add items
		for (Object obj : items) {
			// regular item
			if (obj instanceof ItemData) {
				mainGUI.setRegularItem(new ClickeableItem((ItemData) obj));
			}
			// upgrade item
			else if (obj instanceof UpgradeItem) {
				final UpgradeItem upgradeItem = (UpgradeItem) obj;
				// add clickeable item
				mainGUI.setRegularItem(new ClickeableItem(upgradeItem.item) {
					@Override
					public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
						new RunningUpgrade(GameUpgrade.this, upgradeItem, player).start();
						BGLocale.MSG_BETTINGGAMES_UPGRADESTART.send(player);
					}
				});
			}
		}
		// add return item
		if (BettingGames.inst().getBackItem() != null) {
			mainGUI.setPersistentItem(BettingGames.inst().getBackItem());
		}
		// start animation task
		(this.animationTask = new MainAnimationTask(mainGUI, Utils.asList(BettingGames.inst().getBackItem() != null ? BettingGames.inst().getBetItem().getSlot() : -1))).runTaskTimer(BettingGames.inst(), 4L, 4L);
	}

	@Override
	public void updateMainGUIPlayerItem(OfflinePlayer player) {
	}

	// getters
	public GUI getMainGUI() {
		return mainGUI;
	}

	public List<RunningUpgrade> getRunning() {
		return running;
	}

	@Override
	public void cancelAll(boolean onDisable) {
		for (RunningUpgrade game : running) {
			game.upgradeItem.item.give(game.player);
			game.gui.unregister();
		}
		running.clear();
	}

	@Override
	public void cancel(OfflinePlayer player) {
		for (RunningUpgrade game : Utils.asList(running)) {
			if (player.equals(game.player)) {
				game.upgradeItem.item.give(game.player);
				game.gui.unregister();
				running.remove(game);
			}
		}
	}

	@Override
	public boolean allowCommandQuickBet() {
		return false;
	}

	// running upgrade
	public static class RunningUpgrade {

		// fields and constructor
		private GameUpgrade game;
		private UpgradeItem upgradeItem;
		private Player player;
		private GUI gui = null;
		private boolean running = false;

		public RunningUpgrade(GameUpgrade game, UpgradeItem upgradeItem, Player player) {
			this.game = game;
			this.upgradeItem = upgradeItem;
			this.player = player;
		}

		// getters
		public GameUpgrade getGame() {
			return game;
		}

		public UpgradeItem getUpgradeItem() {
			return upgradeItem;
		}

		public Player getPlayer() {
			return player;
		}

		public GUI getGUI() {
			return gui;
		}

		public boolean isRunning() {
			return running;
		}

		// methods
		public void start() {
			if (isRunning()) {
				return;
			}
			game.running.add(this);
			// stat
			GCore.inst().getData().getStatistics().add("bettinggames_upgrade_started_" + game.getId(), player.getUniqueId(), 1);
			// init GUI
			this.gui = new GUI(BettingGames.inst(), game.getGuiName(), Utils.getInventorySize(upgradeItem.results.size()), GUI.SLOTS_0_TO_53) {
				@Override
				protected boolean onClose(List<Player> players, int pageIndex) {
					if (running) {
						game.cancel(player);
					}
					return false;
				}
			};
			// add result items
			int i = -1;
			for (final UpgradeItemResult result : upgradeItem.getResults()) {
				ItemData it = result.getResult().cloneWithId("item_" + UUID.randomUUID().toString().split("-")[0]);
				it.setSlot(++i);
				it.setLore(BGLocale.GUI_BETTINGGAMES_UPGRADEITEMLORE.getLines("{cost}", Utils.round(result.getMoneyCost()), "{chance}", result.getChance()));
				gui.setRegularItem(new ClickeableItem(it) {
					@Override
					public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
						// no money
						double balance = GCore.inst().getEconomyHandler().get(player);
						if (balance < result.getMoneyCost()) {
							GLocale.MSG_GENERIC_NOMONEY.send(player, "{plugin}", BettingGames.inst().getName(), "{balance}", Utils.round(balance), "{money}", Utils.round(result.getMoneyCost()));
							return;
						}
						// no space
						if (player.getInventory().firstEmpty() == -1) {
							BGLocale.MSG_BETTINGGAMES_UPGRADENOSPACE.send(player);
							return;
						}
						// no item
						if (!upgradeItem.item.contains(player.getInventory())) {
							BGLocale.MSG_BETTINGGAMES_UPGRADENOITEM.send(player);
							return;
						}
						// buy
						GCore.inst().getEconomyHandler().take(player, result.getMoneyCost());
						// take item
						upgradeItem.item.remove(player.getInventory());
						player.updateInventory();
						// won
						if (Utils.RANDOM.nextInt(100) <= result.getChance()) {
							result.getResult().give(player);
							GCore.inst().getData().getStatistics().add("bettinggames_upgrade_won_" + game.getId(), player.getUniqueId(), 1);
							BGLocale.MSG_BETTINGGAMES_UPGRADEWON.send(player);
							BettingGames.inst().getData().getUsers().getElement(player).notifyWithdrawal();
							if (game.winBroadcastMessage != null) {
								game.winBroadcastMessage.broadcast("{player}", player.getName(), "{won}", new Bet(BigDecimal.ZERO, Utils.asList(result.getResult().getItemStack())).describe(false, true));
							}
							if (game.winCommands != null) {
								for (String command : game.winCommands) {
									Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", player.getName()));
								}
							}
						}
						// lost
						else {
							BGLocale.MSG_BETTINGGAMES_UPGRADELOST.send(player);
							if (game.getLoseCommands() != null) {
								for (String command : game.getLoseCommands()) {
									Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", player.getPlayer().getName()));
								}
							}
						}
						// update cooldown
						BGUser user = BGUser.get(player);
						if (user != null) {
							user.setLastParticipation(game.getId(), System.currentTimeMillis(), true);
						}
						// stop
						stop();
					}
				});
			}
			gui.open(player);
		}

		public void stop() {
			running = false;
			// unregister GUI
			gui.unregister();
			// stop
			game.running.remove(this);
		}

	}

	// upgrade item
	public static class UpgradeItem {

		// fields and constructor
		private String id;
		private ItemData item;
		private List<UpgradeItemResult> results = new ArrayList<UpgradeItemResult>();

		private UpgradeItem(String id, ItemData item, List<UpgradeItemResult> results) {
			this.id = id;
			this.item = item;
			this.results.addAll(results);
		}

		// getters
		public String getId() {
			return id;
		}

		public ItemData getItem() {
			return item;
		}

		public List<UpgradeItemResult> getResults() {
			return results;
		}

	}

	// upgrade item result
	public static class UpgradeItemResult {

		// fields and constructor
		private String id;
		private double moneyCost;
		private int chance;
		private ItemData result;

		private UpgradeItemResult(String id, double moneyCost, int chance, ItemData result) {
			this.id = id;
			this.moneyCost = moneyCost;
			this.chance = chance;
			this.result = result;
		}

		// getters
		public String getId() {
			return id;
		}

		public double getMoneyCost() {
			return moneyCost;
		}

		public int getChance() {
			return chance;
		}

		public ItemData getResult() {
			return result;
		}

	}

}
