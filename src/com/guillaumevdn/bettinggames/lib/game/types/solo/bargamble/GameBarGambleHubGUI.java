package com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTItem;
import com.guillaumevdn.gcore.lib.economy.Currency;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameBarGambleHubGUI extends ActiveExtraElementGUI {

	public GameBarGambleHubGUI(GameBarGambleHubGUIElement element, ElementGame game, Replacer replacer) {
		super(element, replacer, Option.DONT_UNREGISTER_ON_CLOSE);

		final ElementNotify notifyBuy = game.getElementAs("notify_buy");

		for (ElementBarGambleItem item : game.getElementAs("bargamble_items", ElementBarGambleItemList.class).values()) {

			final ItemStack resultItem;
			try {
				NBTItem nbt = new NBTItem(item.getItem().parseGeneric().orNull());
				nbt.setString(GameTypeBarGamble.NBT_BARGAMBLE_GAME_ID, game.getId());
				nbt.setString(GameTypeBarGamble.NBT_BARGAMBLE_ITEM_ID, item.getId());
				resultItem = nbt.getModifiedItem();
			} catch (Throwable exception) {
				BettingGames.inst().getMainLogger().error("Couldn't build item " + item.getId() + " in BARGAMBLE game " + game.getId(), exception);
				continue;
			}

			addItem(new ItemHolder("item_" + item.getId()) {
				public ActiveItemHolder newActive(ActiveGUI instance) {
					return new ActiveItemHolder(instance, this) {
						@Override
						protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {

							ItemStack icon = item.getItem().directParseOrNull(Replacer.GENERIC);
							Set<String> placeholders = StringUtils.getPlaceholders(icon);
							icon = getReplacer().parse(icon);

							callback.accept(CollectionUtils.asList(new GUIItem("item_" + item.getId(), item.parseItemLocations(instance.getReplacer()), icon, call -> {

								// ensure has required cost, and take it
								Map<Currency, Double> costCurrencies = item.getCostCurrencies().parseGeneric().orEmptyMap();
								List<ItemStack> costItems = item.getCostItems().parseGeneric().orEmptyList();

								if (!costCurrencies.isEmpty() || !costItems.isEmpty()) {
									for (Currency currency : costCurrencies.keySet()) {
										double cost = costCurrencies.get(currency);
										double balance = currency.get(call.getClicker());
										if (balance < cost) {
											TextGeneric.messageMustHaveCurrency.replace("{money}", () -> currency.format(cost)).replace("{balance}", () -> currency.format(balance)).send(call.getClicker());
											return;
										}
									}
									for (ItemStack costItem : costItems) {
										if (!ItemUtils.has(call.getClicker(), costItem, ItemCheck.ExactSame)) {
											TextGeneric.messageMustHaveItemNoDetail.send(call.getClicker());
											return;
										}
									}
									costCurrencies.forEach((currency, amount) -> currency.take(call.getClicker(), amount));
									costItems.forEach(costItem -> ItemUtils.take(call.getClicker(), costItem, ItemCheck.ExactSame, true));
								}

								// give item
								ItemUtils.give(call.getClicker(), resultItem, true);
								notifyBuy.sendAll(call.getClicker(), Replacer.of("{name}", () -> item.getName().parseGeneric().orElse(item.getId())));

							})), placeholders, -1);
						}
					};
				}
			});
		}
	}

}
