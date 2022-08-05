package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.log.LogUtils;
import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.economy.Currency;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.ExtraElementGUIItemHolder;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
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
public class GameVersusHubGUI extends ActiveExtraElementGUI {

	private final GameVersusHub hub;
	private final ElementGUIItem itemPlayer;

	public GameVersusHubGUI(GameVersusHubGUIElement element, Replacer replacer) {
		super(element, replacer, Option.DONT_UNREGISTER_ON_CLOSE);
		hub = (GameVersusHub) element.getGameElement().getHub();
		itemPlayer = element.getItemPlayer();

		addItem(new ExtraElementGUIItemHolder(element.getItemBet()) {
			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
				itemIcon = getReplacer().parse(itemIcon);

				callback.accept(itemIcon, placeholders, -1, call -> {
					hub.attemptToTakeBet(call.getClicker(), call);
				});
			}
		});
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();

		((GameVersusHub<?>) hub).getPlayersInGUI().streamResult(str -> str.sorted((a, b) -> StringUtils.compareAlphabeticallyWithNumbersIgnoreCase(a.getName(), b.getName())).collect(Collectors.toList())).forEach(player -> {
			more.add(buildPlayerHolder(player));
		});

		return more;
	}

	public ItemHolder buildPlayerHolder(Player player) {
		return new ItemHolder("player_" + player.getName()) {
			@Override
			public ActiveItemHolder newActive(ActiveGUI gui) {
				return new ActiveItemHolder(gui, this) {
					@Override
					protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
						if (itemPlayer == null) {
							return;
						}

						Set<String> placeholders = StringUtils.getPlaceholders((ItemStack) itemPlayer.directParseOrNull("icon", Replacer.GENERIC));
						ItemStack icon = itemPlayer.directParseOrNull("icon", Replacer.of(player)
								.with("{player}", () -> player.getName())
								.with("{bet}", () -> hub.getTotalBet(player, new Bet()).describe()));

						callback.accept(CollectionUtils.asList(new GUIItem("player_" + player.getName(), icon, call -> {
							// no bet somehow
							Bet bet = hub.getBetDefault(player);
							if (bet == null || bet.isEmpty()) {
								return;
							}

							// right click : preview items
							if (call.getType().equals(ClickType.RIGHT)) {
								bet.viewItems(call.getClicker(), call);
								return;
							}

							// challenge himself
							if (player.equals(call.getClicker())) {
								TextBG.messageGameVersusChallengeSelf.send(call.getClicker());
								return;
							}

							// max concurrent games, cooldown, ...
							if (!hub.ensureCanParticipate(player, true)) {
								return;
							}

							// don't have same bet
							for (Currency currency : bet.getCurrencies().copyKeys()) {
								double balance = currency.get(call.getClicker());
								if (balance < bet.getCurrency(currency)) {
									TextGeneric.messageMustHaveCurrency.replace("{money}", () -> currency.format(bet.getCurrency(currency))).replace("{balance}", () -> currency.format(balance)).send(call.getClicker());
									return;
								}
							}
							for (ItemStack keyItem : bet.getItems().copyKeys()) {
								if (!ItemUtils.has(call.getClicker(), keyItem, bet.getItemAmount(keyItem), ItemCheck.ExactSame)) {
									TextGeneric.messageMustHaveItem.replace("{item}", () -> ItemUtils.describeSingleLine(keyItem, 1)).send(call.getClicker());
									return;
								}
							}

							// take bet
							bet.getCurrencies().forEach((currency, amount) -> currency.take(call.getClicker(), amount));
							bet.getItems().forEach((keyItem, amount) -> ItemUtils.take(call.getClicker(), keyItem, amount, ItemCheck.ExactSame, true));

							// refund previous game if had created one, to avoid having multiple ones running at the same time
							Bet clickerBet = hub.getBetDefault(call.getClicker());
							if (clickerBet != null && !clickerBet.isEmpty()) {
								clickerBet.giveAll(call.getClicker());
								hub.setBet(call.getClicker(), null);
							}

							// remove initial bet
							hub.setBet(player, null);

							// notify acceptance
							TextBG.messageGameVersusChallengeAccepted.replace("{game}", () -> hub.getGameElement().getName().parseGeneric().orElse(hub.getGameElement().getId())).replace("{player}", () -> call.getClicker().getName()).send(player);

							// start game
							GameVersusActive game = hub.newGame(bet, CollectionUtils.asList(player, call.getClicker()));
							hub.getActiveGames().add(game);
							game.start();
							game.getPlayers().forEach(pl -> LogUtils.logPlayer(pl, game, () -> "Starting game with bet " + game.getBets(pl).toString()));

						})), placeholders, -1);
					}
				};
			}
		};
	}

}
