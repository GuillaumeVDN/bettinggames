package com.guillaumevdn.bettinggames.lib.bet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.data.user.UserBG;
import com.guillaumevdn.bettinggames.lib.gui.ViewItemsGUI;
import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.economy.Currency;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public final class Bet implements Cloneable {

	private final String id;
	private final RWHashMap<Currency, Double> currencies = new RWHashMap<>(1, 1f);
	private final RWHashMap<ItemStack, Integer> items = new RWHashMap<>(0, 1f);

	public Bet() {
		this("default");
	}

	public Bet(String id) {
		this.id = id;
	}

	public String getId() {
		return id;
	}

	public RWHashMap<Currency, Double> getCurrencies() {
		return currencies;
	}

	@Nullable
	public Double getCurrency(Currency currency) {
		return currencies.get(currency);
	}

	public RWHashMap<ItemStack, Integer> getItems() {
		return items;
	}

	@Nullable
	public Integer getItemAmount(ItemStack item) {
		return items.get(itemKey(item));
	}

	public boolean isEmpty() {
		return currencies.isEmpty() && items.isEmpty();
	}

	public void alterCurrency(Currency currency, double delta) {
		setCurrency(currency, currencies.getOrDefault(currency, 0d) + delta);
	}

	public void setCurrency(Currency currency, double amount) {
		if (amount <= 0d) {
			currencies.remove(currency);
		} else {
			currencies.put(currency, amount);
		}
		clearDescriptionCaches();
	}

	public void addItem(ItemStack item, int amount) {
		items.compute(itemKey(item), (__, existing) -> existing != null ? existing + amount : amount);
		clearDescriptionCaches();
	}

	public void removeItem(ItemStack item, int amount) {
		items.compute(itemKey(item), (__, current) -> {
			current -= amount;
			return current > 0 ? current : null;
		});
		clearDescriptionCaches();
	}

	public void addAll(Bet bet) {
		bet.currencies.forEach((currency, amount) -> currencies.compute(currency, (__, curr) -> curr != null ? curr + amount : amount));
		bet.items.forEach((key, amount) -> items.compute(key, (__, curr) -> curr != null ? curr + amount : amount));
		clearDescriptionCaches();
	}

	public void clear() {
		currencies.clear();
		items.clear();
	}

	public void viewItems(Player player, ClickCall fromCall) {
		if (previewItemsCache == null) {
			previewItemsCache = new ArrayList<>();
			items.forEach((keyItem, amount) -> {
				List<String> addToLore = ConfigBG.guiViewItems.getBetItemAddLore().directParseOrNull(Replacer.of("{amount}", () -> amount));
				ItemStack icon = ItemUtils.addToLore(keyItem, addToLore, true);
				previewItemsCache.add(icon);
			});
		}
		new ViewItemsGUI(previewItemsCache).openFor(player, fromCall);
	}

	public static ItemStack itemKey(ItemStack item) {
		if (item.getAmount() == 1) {
			return item;
		}
		ItemStack key = item.clone();
		key.setAmount(1);
		return key;
	}

	// ----- give/refund

	public void giveAll(OfflinePlayer player) {
		giveCurrencies(player);
		giveItems(player);
	}

	public void giveCurrencies(OfflinePlayer player) {
		currencies.forEach((currency, amount) -> currency.give(player, amount));
	}

	public void giveItems(OfflinePlayer player) {
		Player online = PlayerUtils.getOnline(player);
		if (online != null) {
			items.forEach((keyItem, amount) -> ItemUtils.give(online, keyItem, amount, true));
		} else {
			UserBG.process(player.getUniqueId(), user -> {
				items.forEach((keyItem, amount) -> user.addAwaitingItem(keyItem, amount));
			});
		}
	}

	// ----- misc

	private transient List<String> descriptionCache = null;
	private transient List<String> descriptionCacheItems = null;
	private transient String descriptionSingleLineCache = null;
	private transient List<ItemStack> previewItemsCache = null;

	private void clearDescriptionCaches() {
		descriptionCache = null;
		descriptionCacheItems = null;
		descriptionSingleLineCache = null;
		previewItemsCache = null;
	}

	public List<String> describe() {
		if (descriptionCache == null) {
			List<String> elements = describeElements(false);
			if (elements.isEmpty()) {
				descriptionCache = CollectionUtils.asList(ConfigGCore.unknownPlaceholderResult);
			} else {
				descriptionCache = elements;
			}
		}
		return descriptionCache;
	}

	public String describeSingleLine() {
		if (descriptionSingleLineCache == null) {
			List<String> elements = describeElements(true);
			if (elements.isEmpty()) {
				descriptionSingleLineCache = ConfigGCore.unknownPlaceholderResult;
			} else {
				descriptionSingleLineCache = StringUtils.toTextString(", ", elements);
			}
		}
		return descriptionSingleLineCache;
	}

	private List<String> describeElements(boolean singleLine) {
		List<String> elements = new ArrayList<>();
		currencies.forEach((currency, amount) -> elements.add(currency.format(amount)));
		items.forEach((item, amount) -> {
			if (singleLine) elements.add(ItemUtils.describeSingleLine(item, amount));
			else elements.addAll(ItemUtils.describe(item, amount));
		});
		return elements;
	}

	public List<String> describeItems() {
		if (descriptionCacheItems == null) {
			descriptionCacheItems = items.streamResult(str -> str.flatMap(entry -> ItemUtils.describe(entry.getKey(), entry.getValue()).stream()).collect(Collectors.toList()));
			if (descriptionCacheItems.isEmpty()) {
				descriptionCacheItems = CollectionUtils.asList(ConfigGCore.unknownPlaceholderResult);
			}
		}
		return descriptionCacheItems;
	}

	// ----- object

	@Override
	public Bet clone() {
		Bet result = new Bet();
		currencies.forEach((currency, amount) -> result.currencies.put(currency, amount));
		items.forEach((keyItem, amount) -> result.items.put(keyItem, amount));
		return result;
	}

	public Bet cloneMultiplied(double factor) {
		Bet result = new Bet();
		currencies.forEach((currency, amount) -> result.currencies.put(currency, amount * factor));
		items.forEach((keyItem, amount) -> {
			final double newAmount = amount * factor;
			final int units = (int) Math.floor(newAmount);
			if (units > 0) {
				result.items.put(keyItem, units);
			}
			final double split = newAmount - units;
			if (ConfigBG.splitItemsEnchants && split > 0D && keyItem.getEnchantments().size() > 0) {
				Map<Enchantment, Integer> newEnchants = new HashMap<Enchantment, Integer>();
				for (Enchantment enchant : keyItem.getEnchantments().keySet()) {
					int newLevel = (int) Math.floor(keyItem.getEnchantments().get(enchant) * split);
					if (newLevel > 0) {
						newEnchants.put(enchant, newLevel);
					}
				}
				ItemStack clone = keyItem.clone();
				for (Enchantment enchant : CollectionUtils.asList(clone.getEnchantments().keySet())) {
					clone.removeEnchantment(enchant);
				}
				clone.addUnsafeEnchantments(newEnchants);
				result.items.put(itemKey(clone), 1);
			}
		});
		return result;
	}

	@Override
	public String toString() {
		return describeSingleLine();
	}

	@Override
	public int hashCode() {
		return Objects.hash(currencies, id, items);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null) return false;
		if (getClass() != obj.getClass()) return false;
		Bet other = (Bet) obj;
		return Objects.equals(currencies, other.currencies) && Objects.equals(id, other.id) && Objects.equals(items, other.items);
	}

}
