package com.guillaumevdn.bettinggames.lib.gui;

import java.util.Collection;
import java.util.Set;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.bet.BetHub;
import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.WorkerGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.economy.Currency;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.element.type.map.ElementCurrencyDoubleMap;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.ExtraElementGUIItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class BetEditCurrencyGUI extends ActiveExtraElementGUI {

	public BetEditCurrencyGUI(BetHub hub, Player player, String betId, Currency currency) {
		super(ConfigBG.guiBetEditCurrency, buildReplacer(hub, player, betId, currency));

		ItemStack iconAdd = ConfigBG.guiBetEditCurrency.getItemSelectorAdd().directParseOrNull("icon", getReplacer());
		ItemStack iconWithdraw = ConfigBG.guiBetEditCurrency.getItemSelectorWithdraw().directParseOrNull("icon", getReplacer());

		for (Integer selectorSlot : ConfigBG.guiBetEditCurrency.getSelectors().keys()) {
			final int selectorDelta = ConfigBG.guiBetEditCurrency.getSelectors().getElement(selectorSlot).orNull().directParseOrElse(getReplacer(), 0);

			if (selectorDelta != 0) {
				addItem(new ItemHolder("selector_" + selectorDelta) {
					public ActiveItemHolder newActive(ActiveGUI instance) {
						return new ActiveItemHolder(instance, this) {
							@Override
							protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {

								ItemStack icon = Replacer.of("{amount}", () -> currency.format(selectorDelta < 0 ? -selectorDelta : selectorDelta)).parse(selectorDelta > 0 ? iconAdd : iconWithdraw);
								Set<String> placeholders = StringUtils.getPlaceholders(icon);  // don't count {amount} as an actual placeholders, it'll always be the same, don't refresh the GUI for that

								icon = getReplacer().parse(icon);

								Consumer<ClickCall> performer = call -> {
									attemptToAlterBet(hub, player, betId, currency, selectorDelta, BetEditCurrencyGUI.this);
								};

								callback.accept(CollectionUtils.asList(new GUIItem("selector_" + selectorDelta, selectorSlot, icon, performer)), placeholders, -1);
							}
						};
					}
				});
			}
		}

		addItem(new ExtraElementGUIItemHolder(ConfigBG.guiBetEditCurrency.getItemEnterChat()) {
			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
				itemIcon = getReplacer().parse(itemIcon);

				callback.accept(itemIcon, placeholders, -1, call -> {
					awaitChatBetInput(hub, player, betId, currency, call, BetEditCurrencyGUI.this);
				});
			}
		});

	}

	public static void awaitChatBetInput(BetHub hub, Player player, String betId, Currency currency, ClickCall fromCall, @Nullable BetEditCurrencyGUI fromEditGUI) {
		WorkerGCore.inst().awaitChat(player, TextBG.messageBetEditCurrencyEnterChat, value -> {

			Double nb = NumberUtils.doubleOrNull(value);
			if (nb == null || nb < 0d) {
				TextBG.messageBetEditCurrencyEnterChatInvalidValue.replace("{value}", () -> value).send(player);
				fromCall.reopenGUI();
				return;
			}

			Bet bet = hub.getBet(player, betId, new Bet(betId));
			Double current = bet.getCurrency(currency);
			double delta = current == null ? nb : nb - current;
			attemptToAlterBet(hub, player, betId, currency, delta, fromEditGUI);

			fromCall.reopenGUI();
		}, () -> fromCall.reopenGUI());
	}

	public static void attemptToAlterBet(BetHub hub, Player player, String betId, Currency currency, double delta, @Nullable BetEditCurrencyGUI fromEditGUI) {
		// too late
		if (!hub.ensureCanParticipate(player, true)) {
			return;
		}

		// calculate diff
		Bet bet = hub.getBet(player, betId, new Bet(betId));
		Double current = bet.getCurrency(currency);
		current = current != null ? current.doubleValue() : 0d;

		if (current == 0d && delta <= 0) {
			TextBG.messageBetEditNothingToWithdraw.replace(player).send(player);
			return;
		}

		double newAmount = current + delta;
		if (newAmount < 0d) {
			newAmount = 0d;
		}
		double diff = newAmount - current;

		final double minBet = hub.getGameElement().getElementAs("min_bet_currencies", ElementCurrencyDoubleMap.class).parseGeneric().orEmptyMap().getOrDefault(currency, 0d);
		final double maxBet = hub.getGameElement().getElementAs("max_bet_currencies", ElementCurrencyDoubleMap.class).parseGeneric().orEmptyMap().getOrDefault(currency, Double.MAX_VALUE);

		// add
		if (delta > 0) {
			if (newAmount > maxBet) {
				TextBG.messageBetEditTooMuchCurrency.replace("{max}", () -> currency.format(maxBet)).send(player);
				return;
			}
			double balance = currency.get(player);
			if (balance < delta || !currency.take(player, diff)) {
				TextGeneric.messageMustHaveCurrency.replace("{money}", () -> currency.format(diff)).replace("{balance}", () -> currency.format(balance)).send(player);
				return;
			}
			TextBG.messageBetEditCurrencyAdd.replace(player).replace("{amount}", () -> currency.format(diff)).replace(hub.getDisplayReplacer()).send(player);
		}
		// withdraw
		else {
			if (newAmount < minBet) {
				TextBG.messageBetEditNotEnoughCurrency.replace("{min}", () -> currency.format(minBet)).send(player);
				return;
			}
			if (!currency.give(player, -diff)) {
				player.sendMessage("§cAn unknown issue happened with the economy plugin (currency " + currency + "), couldn't give you the money back.");
				return;
			}
			TextBG.messageBetEditCurrencyWithdraw.replace(player).replace("{amount}", () -> currency.format(-diff)).replace(hub.getDisplayReplacer()).send(player);
		}

		// take and update bet
		bet.setCurrency(currency, newAmount);	
		hub.setBet(player, bet);

		// refill relevant items
		if (fromEditGUI != null) {
			fromEditGUI.refreshWithPlaceholders("{current}");
		}

	}

	private static Replacer buildReplacer(BetHub hub, Player player, String betId, Currency currency) {
		return hub.getDisplayReplacer().cloneReplacer()
				.with("{currency}", () -> currency.getName())
				.with("{current}", () -> {
					Bet bet = hub.getBet(player, betId);
					return currency.format(bet == null ? 0d : bet.getCurrency(currency));
				});
	}

}
