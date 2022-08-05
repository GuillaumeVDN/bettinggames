package com.guillaumevdn.bettinggames.lib.game.types.solo.upgrade;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.element.ElementWinLoseBehavior;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.gui.ViewItemsGUI;
import com.guillaumevdn.bettinggames.lib.log.LogUtils;
import com.guillaumevdn.bettinggames.lib.statistic.StatisticsBG;
import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.economy.Currency;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Quadruple;

/**
 * @author GuillaumeVDN
 */
public class GameUpgradeHubGUI extends ActiveExtraElementGUI {

	public GameUpgradeHubGUI(GameUpgradeHubGUIElement element, ElementGame game, Replacer replacer) {
		super(element, replacer, Option.DONT_UNREGISTER_ON_CLOSE);

		final ElementWinLoseBehavior onWin = game.getElementAs("on_win");
		final ElementWinLoseBehavior onLose = game.getElementAs("on_lose");

		for (ElementUpgrade upgrade : game.getElementAs("upgrades", ElementUpgradeList.class).values()) {

			List<Quadruple<Double, Double, ItemStack, Boolean>> parsed = new ArrayList<>();
			double lastMin = 0d;
			for (ElementUpgradeResultItem elem : upgrade.getResultItems().values()) {
				double chance = elem.getChance().parseGeneric().orElse(0d);
				ItemStack item = elem.getItem().parseGeneric().orNull();
				boolean isWin = elem.getIsWin().parseGeneric().orElse(false);
				parsed.add(Quadruple.of(lastMin, lastMin + chance, item, isWin));
				lastMin = lastMin + chance;
			}

			if (lastMin < 100d) {  // complete up to 100, so that they don't have to fill a blank item with the remaining total
				parsed.add(Quadruple.of(lastMin, 100d, null, false));
				lastMin = 100d;
			}

			final double lastMinF = lastMin;
			final List<ItemStack> itemsPreview = upgrade.getResultItems().values().stream().map(result -> result.getItem().directParseOrNull(Replacer.GENERIC)).filter(it -> it != null).collect(Collectors.toList());

			addItem(new ItemHolder("upgrade_" + upgrade.getId()) {
				public ActiveItemHolder newActive(ActiveGUI instance) {
					return new ActiveItemHolder(instance, this) {
						@Override
						protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {

							ItemStack icon = upgrade.getIcon().directParseOrNull(Replacer.GENERIC);
							Set<String> placeholders = StringUtils.getPlaceholders(icon);
							icon = getReplacer().parse(icon);

							callback.accept(CollectionUtils.asList(new GUIItem("upgrade_" + upgrade.getId(), icon, call -> {

								Player player = call.getClicker();

								// right-click, preview items
								if (call.getType().equals(ClickType.RIGHT)) {
									new ViewItemsGUI(itemsPreview).openFor(player, call);
									return;
								}

								// max concurrent, cooldown, ...
								if (!game.getHub().ensureCanParticipate(player, true)) {
									return;
								}

								// find chance
								double chance = NumberUtils.random(0d, lastMinF);
								Quadruple<Double, Double, ItemStack, Boolean> found = parsed.stream().filter(qu -> chance >= qu.getA() && chance < qu.getB()).findFirst().orElse(null);
								if (found == null) {
									BettingGames.inst().getMainLogger().error("Couldn't find upgrade chance for upgrade " + upgrade.getId() + " in UPGRADE game " + game.getId());
									return;
								}

								// ensure has required cost, and take it
								Map<Currency, Double> costCurrencies = upgrade.getCostCurrencies().parseGeneric().orEmptyMap();
								List<ItemStack> costItems = upgrade.getCostItems().parseGeneric().orEmptyList();

								if (!costCurrencies.isEmpty() || !costItems.isEmpty()) {
									for (Currency currency : costCurrencies.keySet()) {
										double cost = costCurrencies.get(currency);
										double balance = currency.get(player);
										if (balance < cost) {
											TextGeneric.messageMustHaveCurrency.replace("{money}", () -> currency.format(cost)).replace("{balance}", () -> currency.format(balance)).send(player);
											return;
										}
									}
									for (ItemStack costItem : costItems) {
										if (!ItemUtils.has(player, costItem, ItemCheck.ExactSame)) {
											TextGeneric.messageMustHaveItemNoDetail.send(player);
											return;
										}
									}
									costCurrencies.forEach((currency, amount) -> currency.take(player, amount));
									costItems.forEach(costItem -> ItemUtils.take(player, costItem, ItemCheck.ExactSame, true));
								}

								// give result item
								if (found.getC() != null) {
									ItemUtils.give(player, found.getC(), true);
								}

								// notify win/lost
								Bet betDescription = new Bet();
								if (found.getD()) {
									betDescription.addItem(found.getC(), found.getC().getAmount());
								} else {
									costCurrencies.forEach((currency, amount) -> betDescription.setCurrency(currency, amount));
									costItems.forEach(costItem -> betDescription.addItem(costItem, costItem.getAmount()));
								}
								(found.getD() ? onWin : onLose).perform(player, betDescription.describeSingleLine());

								// increment statistics
								StatisticsBG.incrementStarted(player, game);
								if (found.getD()) {
									StatisticsBG.incrementWon(player, game);
								}

								// log
								if (found.getD()) {
									LogUtils.logPlayer(player, game, () -> "Played game, upgrade " + upgrade.getId() + ", won, result " + betDescription.describeSingleLine());
								} else {
									LogUtils.logPlayer(player, game, () -> "Played game, upgrade " + upgrade.getId() + ", lost " + betDescription.describeSingleLine());
								}

							})), placeholders, -1);
						}
					};
				}
			});
		}
	}

}
