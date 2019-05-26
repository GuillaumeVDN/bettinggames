package com.guillaumevdn.bettinggames.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;

public class Bet {

	// fields
	private BigDecimal money;
	private List<ItemStack> items;

	public Bet() {
		this(BigDecimal.ZERO, new ArrayList<ItemStack>());
	}

	public Bet(BigDecimal money, List<ItemStack> items) {
		this.money = money;
		this.items = items;
	}

	// getters
	public BigDecimal getMoney() {
		return money;
	}

	public void setMoney(BigDecimal money) {
		this.money = money;
	}

	public BigDecimal getValue() {
		BigDecimal value = money;
		for (ItemStack item : items) {
			value = value.add(BettingGames.inst().getBetItemsManager().getStackValue(item));
		}
		return value;
	}

	public List<ItemStack> getItems() {
		return items;
	}

	public boolean isEmpty() {
		return money.compareTo(BigDecimal.ZERO) <= 0 && items.isEmpty();
	}

	// methods
	public void add(Bet other) {
		money = money.add(other.money);
		for (ItemStack item : other.items) {
			items.add(item);
		}
	}

	public boolean hasItems(Player player) {
		for (ItemStack item : items) {
			if (!GUI.containsItem(player.getInventory(), item, item.getAmount())) {
				return false;
			}
		}
		return true;
	}

	public void takeItems(Player player) {
		if (items.size() > 0) {
			for (ItemStack item : items) {
				GUI.removeItem(player.getInventory(), item, item.getAmount());
			}
			player.updateInventory();
		}
	}

	public void give(OfflinePlayer player) {
		give(player, false);
	}

	public void give(OfflinePlayer player, boolean onDisable) {
		if (player != null) {
			giveMoney(player);
			giveItems(player, onDisable);
		}
	}

	public void giveMoney(OfflinePlayer player) {
		if (GCore.inst().getVaultIntegration() != null) {
			GCore.inst().getVaultIntegration().add(player, money);
		}
	}

	public void giveItems(OfflinePlayer player, boolean onDisable) {
		if (!items.isEmpty()) {
			for (ItemStack item : items) {
				BettingUtils.giveItem(player, item, false);
			}
			BettingGames.inst().getData().getUsers().getElement(player).push(!onDisable);
		}
	}

	public Bet multiply(double multiplicator) {
		// invalid multiplicator
		if (multiplicator <= 0) {
			return new Bet();
		}
		// money
		BigDecimal newMoney = money.multiply(new BigDecimal(multiplicator));
		// items
		boolean allowSplit = BettingGames.inst().getConfiguration().getBoolean("enable_item_multiplicator_split", false);
		List<ItemStack> newItems = new ArrayList<ItemStack>();
		for (ItemStack item : items) {
			// units
			int units = (int) Math.floor(item.getAmount() * multiplicator);
			if (units == 1) {
				newItems.add(item);
			} else if (units > 1) {
				while (units > 0) {
					ItemStack it = item.clone();
					it.setAmount(units >= item.getMaxStackSize() ? item.getMaxStackSize() : units);
					units -= it.getAmount();
					newItems.add(it);
				}
			}
			// split
			double split = multiplicator - units;
			if (allowSplit && split > 0D && item.getEnchantments().size() > 0) {
				Map<Enchantment, Integer> newEnchants = new HashMap<Enchantment, Integer>();
				for (Enchantment enchant : item.getEnchantments().keySet()) {
					int newLevel = (int) Math.floor(item.getEnchantments().get(enchant) * split);
					if (newLevel > 0) {
						newEnchants.put(enchant, newLevel);
					}
				}
				ItemStack clone = item.clone();
				for (Enchantment enchant : Utils.asList(clone.getEnchantments().keySet())) {
					clone.removeEnchantment(enchant);
				}
				clone.addEnchantments(newEnchants);
				newItems.add(clone);
			}
		}
		return new Bet(newMoney, newItems);
	}

	public String describe(boolean money, boolean items) {
		if (money && items) {
			return BGLocale.MISC_BETTINGGAMES_BETDESCRIPTION.getLine("{money}", Utils.round(getMoney()), "{items}", Utils.round(getValue().subtract(getMoney())));
		} else if (money) {
			return BGLocale.MISC_BETTINGGAMES_BETDESCRIPTIONMONEY.getLine("{money}", Utils.round(getMoney()));
		} else if (items) {
			return BGLocale.MISC_BETTINGGAMES_BETDESCRIPTIONITEMS.getLine("{items}", Utils.round(getValue().subtract(getMoney())));
		} else {
			return "/";
		}
	}

	public List<String> describeItems() {
		// get items and their amount
		Map<ItemStack, Integer> amounts = new HashMap<ItemStack, Integer>();
		for (ItemStack item : items) {
			ItemData itemData = new ItemData("bet_" + UUID.randomUUID().toString().split("-")[0], item);
			boolean foundMap = false;
			for (ItemStack mapItem : amounts.keySet()) {
				if (itemData.isSimilar(mapItem)) {
					amounts.put(mapItem, amounts.get(mapItem) + item.getAmount());
					foundMap = true;
					break;
				}
			}
			if (!foundMap) {
				amounts.put(item, item.getAmount());
			}
		}
		// describe
		List<String> description = Utils.emptyList();
		for (ItemStack item : amounts.keySet()) {
			description.add("§7- " + amounts.get(item) + "x " + Mat.from(item).getModernName().toLowerCase().replace("_", " "));
			if (item.getItemMeta().hasDisplayName()) {
				description.add("§7  " + item.getItemMeta().getDisplayName());
			}
			if (!item.getEnchantments().isEmpty()) {
				List<String> enchants = Utils.emptyList();
				for (Enchantment enchant : item.getEnchantments().keySet()) {
					enchants.add(enchant.getName() + " " + item.getEnchantments().get(enchant));
				}
				description.add("§7  " + Utils.asNiceString(enchants, true));
			}
		}
		return description;
	}

}
