package com.guillaumevdn.bettinggames.lib.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.bet.BetHub;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.economy.Currency;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.IntegerPair;

/**
 * @author GuillaumeVDN
 */
public class BetGUI extends ActiveExtraElementGUI {

	private BetHub hub;
	private Player player;
	private String betId;

	public BetGUI(BetHub hub, Player player, String betId) {
		super(ConfigBG.guiBet, hub.getDisplayReplacer());
		this.hub = hub;
		this.player = player;
		this.betId = betId;
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();

		// add currencies
		List<Currency> currencies = hub.getGameElement().parseElementAsList("allow_bet_currencies", Currency.class, getReplacer()).orEmptyList();
		if (!currencies.isEmpty()) {
			final ItemStack iconBetCurrencyInactive = ConfigBG.guiBet.getItemBetCurrencyInactive().directParseOrNull("icon", getReplacer());
			final ItemStack iconBetCurrencyActive = ConfigBG.guiBet.getItemBetCurrencyActive().directParseOrNull("icon", getReplacer());

			List<Integer> slots = CollectionUtils.asList(ConfigBG.guiBet.getCurrenciesSlots().parse(getReplacer()).orEmptyList());
			for (Currency currency : currencies) {
				if (slots.isEmpty()) break;
				final Integer slot = slots.remove(0);

				more.add(new ItemHolder("bet_currency_" + currency.getId()) {
					@Override
					public ActiveItemHolder newActive(ActiveGUI instance) {
						return new ActiveItemHolder(instance, this) {
							@Override
							protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
								Bet bet = hub.getBet(player, betId, new Bet(betId));
								Double current = bet.getCurrency(currency);

								ItemStack icon = current != null ? iconBetCurrencyActive : iconBetCurrencyInactive;
								Replacer replacer = getReplacer().cloneReplacer().with("{currency}", () -> currency.getName());
								if (current != null) {
									replacer.with("{current}", () -> currency.format(current));
								}
								Set<String> placeholders = StringUtils.getPlaceholders(icon);
								icon = replacer.parse(icon);

								Consumer<ClickCall> onClick = call -> {
									// too late
									if (!hub.ensureCanParticipate(player, true)) {
										return;
									}

									// withdraw all
									if (call.getType().equals(ClickType.RIGHT)) {
										// nothing to withdraw
										Bet b = hub.getBet(player, betId, new Bet(betId));
										Double c = b.getCurrency(currency);
										if (c == null) {
											TextBG.messageBetEditNothingToWithdraw.replace(player).send(player);
											return;
										}
										// take and update bet
										if (!currency.give(player, c)) {
											call.getClicker().sendMessage("§cAn unknown issue happened with the economy plugin (currency " + currency + "), couldn't give you the money back.");
											return;
										}

										b.setCurrency(currency, 0d);
										hub.setBet(player, b);

										// refill relevant items and notify
										doRefresh();
										refreshWithPlaceholders("{current}");
										TextBG.messageBetEditCurrencyWithdraw.replace(player).replace("{amount}", () -> currency.format(c)).replace(hub.getDisplayReplacer()).send(player);
									}
									// edit bet
									else {
										if (ConfigBG.allowBetEditCurrencyGUI) {
											BetEditCurrencyGUI gui = new BetEditCurrencyGUI(hub, player, betId, currency);
											gui.openFor(call.getClicker(), call);
										} else {
											BetEditCurrencyGUI.awaitChatBetInput(hub, player, betId, currency, call, null);
										}
									}
								};
								callback.accept(CollectionUtils.asList(new GUIItem("bet_currency_" + currency.getId(), slot, icon, onClick)), placeholders, -1);
							}
						};
					}
				});
			}
		}

		// add items
		if (hub.getGameElement().directParseOrElse("allow_bet_items", getReplacer(), false)) {
			more.add(new ItemHolder("bet_items") {
				@Override
				public ActiveItemHolder newActive(ActiveGUI instance) {
					return new ActiveItemHolder(instance, this) {
						@Override
						protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
							Bet bet = hub.getBet(player, betId, new Bet(betId));
							List<IntegerPair> locations;

							ItemStack icon;
							Replacer replacer = getReplacer().cloneReplacer();
							if (!bet.getItems().isEmpty()) {
								icon = ConfigBG.guiBet.getItemBetItemsActive().directParseOrNull("icon", getReplacer());
								replacer.with("{current}", () -> bet.describeItems());
								locations = ConfigBG.guiBet.getItemBetItemsActive().parseLocations(instance.getReplacer());
							} else {
								icon = ConfigBG.guiBet.getItemBetItemsInactive().directParseOrNull("icon", getReplacer());
								locations = ConfigBG.guiBet.getItemBetItemsInactive().parseLocations(instance.getReplacer());
							}
							Set<String> placeholders = StringUtils.getPlaceholders(icon);
							icon = replacer.parse(icon);

							Consumer<ClickCall> onClick = call -> {
								// withdraw all
								if (call.getType().equals(ClickType.RIGHT)) {
									// nothing to withdraw
									Bet b = hub.getBet(player, betId, new Bet(betId));
									if (b.getItems().isEmpty()) {
										TextBG.messageBetEditNothingToWithdraw.replace(player).send(player);
										return;
									}

									// take and update bet
									b.getItems().forEach((item, amount) -> {
										ItemUtils.give(player, item, amount, true);
										TextBG.messageBetEditItemWithdraw.replace(player).replace("{item}", () -> ItemUtils.describeSingleLine(item, amount)).replace(hub.getDisplayReplacer()).send(player);
									});
									bet.getItems().clear();
									hub.setBet(player, bet);

									// refill relevant items and notify
									doRefresh();
									refreshWithPlaceholders("{current}");
								}
								// edit bet
								else {
									BetEditItemsGUI gui = new BetEditItemsGUI(hub, player, betId);
									gui.openFor(call.getClicker(), call);
								}
							};

							callback.accept(CollectionUtils.asList(new GUIItem("bet_items", locations, icon, onClick)), placeholders, -1);
						}
					};
				}
			});

		}

		return more;
	}

}
