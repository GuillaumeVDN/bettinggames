package com.guillaumevdn.bettinggames.game.type;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionType;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.game.Game;
import com.guillaumevdn.bettinggames.game.GameType;
import com.guillaumevdn.bettinggames.util.MainAnimationTask;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.libs.de.tr7zw.itemnbtapi.NBTItem;

public class GameBargamble extends Game implements Listener {

	// fields and constructor
	private GUI mainGUI;
	private List<Object> items = new ArrayList<Object>();

	public GameBargamble(String id) {
		super(GameType.BARGAMBLE, id);
	}

	// settings
	@Override
	public String loadSettings(YMLConfiguration config, String path) {
		String error = super.loadSettings(config, path);
		// load items
		for (String key : config.getKeysForSection(path + ".gui_items", false)) {
			// bargamble item
			if (config.getBoolean(path + ".gui_items." + key + ".bargamble_item", false)) {
				// potion type
				PotionType potionType = null;
				if (config.contains(path + ".gui_items." + key + ".potion_type")) {
					potionType = config.getEnumValue(path + ".gui_items." + key + ".potion_type", PotionType.class, (String) null);
					if (potionType == null) if (error == null) error = "(gui item '" + key + "') unknown potion type '" + config.getString(path + ".gui_items." + key + ".potion_type", (String) null) + "'";
				} else {
					if (error == null) error = "(gui item '" + key + "') missing setting 'potion_type'";
				}
				// cost
				double cost = config.getDouble(path + ".gui_items." + key + ".cost", 0D);
				if (cost < 1D) if (error == null) error = "(gui item '" + key + "') cost must be at least 1.0";
				// chances
				List<BargambleChance> chances = new ArrayList<BargambleChance>();
				if (config.contains(path + ".gui_items." + key + ".chances")) {
					for (String raw : config.getList(path + ".gui_items." + key + ".chances", Utils.emptyList())) {
						try {
							String[] split = raw.split(",");
							chances.add(new BargambleChance(Double.parseDouble(split[0]), Double.parseDouble(split[1]), Double.parseDouble(split[2])));
						} catch (Throwable exception) {
							if (error == null) error = "(gui item '" + key + "') couldn't read chance '" + raw + "'";
						}
					}
					if (chances.isEmpty() && error == null) error = "(gui item '" + key + "') chances can't be empty";
				} else {
					if (error == null) error = "(gui item '" + key + "') missing setting 'chances'";
				}
				// item slot
				int itemSlot = config.getInt(path + ".gui_items." + key + ".slot", -1);
				// item name
				String itemName = null;
				if (config.contains(path + ".gui_items." + key + ".name")) {
					itemName = config.getStringFormatted(path + ".gui_items." + key + ".name", "Item " + key);
				} else {
					if (error == null) error = "(gui item '" + key + "') missing setting 'name'";
				}
				// item lore
				List<String> itemLore = Utils.emptyList();
				if (config.contains(path + ".gui_items." + key + ".lore")) {
					itemLore.addAll(config.getListFormatted(path + ".gui_items." + key + ".lore", null));
				}
				//itemLore.add("§7§oBargamble : " + getId() + "/" + key + "/" + Utils.round(cost));
				// add item if valid
				if (potionType != null && cost > 1 && !chances.isEmpty() && itemName != null) {
					items.add(new BargambleItem(key, potionType, itemSlot, itemName, itemLore, cost, chances));
				}
			}
			// regular item
			else {
				items.add(config.getItem(path + ".gui_items." + key));
			}
		}
		return error;
	}

	// getters
	public GUI getMainGUI() {
		return mainGUI;
	}

	public BargambleItem getBargambleItem(String id) {
		// check items
		for (Object obj : items) {
			if (obj instanceof BargambleItem) {
				BargambleItem bargambleItem = (BargambleItem) obj;
				// found matching item
				if (bargambleItem.id.equals(id)) {
					return bargambleItem;
				}
			}
		}
		// didn't find any item with that id
		return null;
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
			// bargamble item
			else if (obj instanceof BargambleItem) {
				final BargambleItem bargambleItem = (BargambleItem) obj;
				// create item
				Potion potion = new Potion(bargambleItem.potionType);
				ItemStack item = potion.toItemStack(1);
				ItemMeta meta = item.getItemMeta();
				meta.setDisplayName(bargambleItem.itemName);
				meta.setLore(bargambleItem.itemLore);
				item.setItemMeta(meta);
				// set nbt
				NBTItem nbtItem = new NBTItem(item);
				nbtItem.setString("bettinggames_bargamble_gameid", getId());
				nbtItem.setString("bettinggames_bargamble_itemid", bargambleItem.getId());
				item = nbtItem.getItem();
				// add clickeable item
				final ItemStack finalItem = item;
				mainGUI.setRegularItem(new ClickeableItem(new ItemData("bargamble_item_" + bargambleItem.id, bargambleItem.itemSlot, item)) {
					@Override
					public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
						// no money
						double balance = GCore.inst().getEconomyHandler().get(player);
						if (balance < bargambleItem.moneyCost) {
							GLocale.MSG_GENERIC_NOMONEY.send(player, "{plugin}", BettingGames.inst().getName(), "{balance}", Utils.round(balance), "{money}", Utils.round(bargambleItem.moneyCost));
							return;
						}
						// no space
						if (player.getInventory().firstEmpty() == -1) {
							BGLocale.MSG_BETTINGGAMES_BARGAMBLENOSPACE.send(player);
							return;
						}
						// buy
						GCore.inst().getEconomyHandler().take(player, bargambleItem.moneyCost);
						player.getInventory().addItem(finalItem);
						player.updateInventory();
						BGLocale.MSG_BETTINGGAMES_BARGAMBLEBUY.send(player, "{name}", bargambleItem.itemName);
					}
				});
				// add return item
				if (BettingGames.inst().getBackItem() != null) {
					mainGUI.setPersistentItem(BettingGames.inst().getBackItem());
				}
			}
		}
		// start animation task
		(this.animationTask = new MainAnimationTask(mainGUI, Utils.emptyList(Integer.class))).runTaskTimer(BettingGames.inst(), 4L, 4L);
	}

	@Override
	public void updateMainGUIPlayerItem(OfflinePlayer player) {
	}

	@Override
	public void cancelAll(boolean onDisable) {
	}

	@Override
	public void cancel(OfflinePlayer player) {
	}

	@Override
	public boolean allowCommandQuickBet() {
		return false;
	}

	// bargamble item
	// TODO : allow item cost ? or item bet, or reward ? (cuz we have bet.multiply + the items value now)
	public static class BargambleItem {

		// fields and constructor
		private String id;
		private PotionType potionType;
		private int itemSlot;
		private String itemName;
		private List<String> itemLore;
		private double moneyCost;
		private List<BargambleChance> chances = new ArrayList<BargambleChance>();

		public BargambleItem(String id, PotionType potionType, int itemSlot, String itemName, List<String> itemLore, double moneyCost, List<BargambleChance> chances) {
			this.id = id;
			this.potionType = potionType;
			this.itemSlot = itemSlot;
			this.itemName = itemName;
			this.itemLore = itemLore;
			this.moneyCost = moneyCost;
			this.chances.addAll(chances);
		}

		// getters
		public String getId() {
			return id;
		}

		public PotionType getPotionType() {
			return potionType;
		}

		public int getItemSlot() {
			return itemSlot;
		}

		public String getItemName() {
			return itemName;
		}

		public List<String> getItemLore() {
			return itemLore;
		}

		public double getMoneyCost() {
			return moneyCost;
		}

		public List<BargambleChance> getChances() {
			return chances;
		}

	}

	// crash chance
	public static class BargambleChance {

		// fields and constructor
		private double chance, minPercentage, maxPercentage;

		public BargambleChance(double chance, double minPercentage, double maxPercentage) {
			this.chance = chance;
			this.minPercentage = minPercentage;
			this.maxPercentage = maxPercentage;
		}

		// getters
		public double getChance() {
			return chance;
		}

		public double getMinPercentage() {
			return minPercentage;
		}

		public double getMaxPercentage() {
			return maxPercentage;
		}

	}

}
