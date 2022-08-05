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
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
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
public class BetEditItemsGUI extends ActiveExtraElementGUI {

	private final BetHub hub;
	private final Player player;
	private final String betId;

	public BetEditItemsGUI(BetHub game, Player player, String betId) {
		super(ConfigBG.guiBetEditItems, buildReplacer(game, player, betId));
		this.hub = game;
		this.player = player;
		this.betId = betId;
	}

	private static Replacer buildReplacer(BetHub hub, Player player, String betId) {
		return hub.getDisplayReplacer().cloneReplacer()
				.with("{current}", () -> hub.getBet(player, betId, new Bet(betId)).describeItems());
	}

	// ----- content

	private ItemHolder buildItemHolderFromKeyItem(ItemStack keyItem) {
		final String itemId = "bet_item_" + keyItem.hashCode();
		return new ItemHolder(itemId) {
			public ActiveItemHolder newActive(ActiveGUI instance) {
				return new ActiveItemHolder(instance, this) {
					@Override
					protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {

						List<String> addToLore = ConfigBG.guiBetEditItems.getBetItemAddLore().directParseOrNull(Replacer.of("{amount}", () -> hub.getBet(player, betId, new Bet(betId)).getItemAmount(keyItem)));
						ItemStack icon = ItemUtils.addToLore(keyItem, addToLore, true);
						Set<String> placeholders = StringUtils.getPlaceholders(icon);  // don't count {amount} as an actual placeholder, it'll always be the same for the same lifecycle, don't refresh the GUI for that
						icon = getReplacer().parse(icon);

						Consumer<ClickCall> performer = call -> {
							// too late
							if (!hub.ensureCanParticipate(player, true)) {
								return;
							}

							Bet bet = hub.getBet(player, betId, new Bet(betId));
							Integer amount = bet.getItemAmount(keyItem);

							// nothing to withdraw (GUI update issue ?)
							if (amount == null) {
								TextBG.messageBetEditNothingToWithdraw.replace(player).send(player);
								return;
							}

							// give and update bet
							bet.removeItem(keyItem, amount);
							ItemUtils.give(player, keyItem, amount, true);
							hub.setBet(player, bet);

							// refill items (only relevant ones, so border aren't updated)
							directRemove(getHolder());
							getActiveHolders().copyValues().forEach(active -> {
								if (active.getHolder().getId().startsWith("bet_item_")) {
									active.doRefresh();
								}
							});
							refreshWithPlaceholders("{current}");

							TextBG.messageBetEditItemWithdraw.replace(player).replace("{item}", () -> ItemUtils.describeSingleLine(keyItem, amount)).replace(hub.getDisplayReplacer()).send(player);
						};

						callback.accept(CollectionUtils.asList(new GUIItem(itemId, icon, performer)), placeholders, -1);
					}
				};
			}
		};
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();

		// add items
		Bet bet = hub.getBet(player, betId, new Bet(betId));
		bet.getItems().forEach((item, amount) -> {
			more.add(buildItemHolderFromKeyItem(Bet.itemKey(item)));
		});

		return more;
	}

	@Override
	public void onPlayerInventoryClick(ClickCall call, ItemStack item) {
		super.onPlayerInventoryClick(call, item);

		// add item to bet
		if (item != null) {

			// too late
			if (!hub.ensureCanParticipate(player, true)) {
				return;
			}

			// disallowed item
			if (!ConfigBG.itemsWhitelist.isEmpty() ? !ConfigBG.itemsWhitelist.stream().anyMatch(it -> it.match(item)) : ConfigBG.itemsBlacklist.stream().anyMatch(it -> it.match(item))) {
				TextBG.messageBetEditDisallowedItem.replace(player).send(player);
				return;
			}

			Bet bet = hub.getBet(player, betId, new Bet(betId));
			Integer current = bet.getItemAmount(item);
			if (current == null) current = 0;
			int newAmount = current + item.getAmount();

			// too much
			int maxAmount = hub.getGameElement().directParseOrElse("max_bet_items", getReplacer(), -1);
			if (maxAmount >= 0 && newAmount > maxAmount) {
				TextBG.messageBetEditTooMuchCurrency.replace("{max}", () -> maxAmount).replace("{plural}", () -> StringUtils.pluralize(maxAmount)).send(call);
				return;
			}

			// take and update bet
			ItemUtils.take(player, item, item.getAmount(), ItemCheck.ExactSame, true);
			bet.addItem(item, item.getAmount());
			hub.setBet(player, bet);

			// refill items (only relevant ones)
			final ItemStack keyItem = Bet.itemKey(item);
			final String itemId = "bet_item_" + keyItem.hashCode();
			ActiveItemHolder active = getActiveHolders().get(itemId);
			if (active != null) {
				active.doRefresh();
			} else {
				directAdd(buildItemHolderFromKeyItem(keyItem));
			}
			refreshWithPlaceholders("{current}");

			TextBG.messageBetEditItemAdd.replace(player).replace("{item}", () -> ItemUtils.describeSingleLine(item, item.getAmount())).replace(hub.getDisplayReplacer()).send(player);

		}
	}

}
