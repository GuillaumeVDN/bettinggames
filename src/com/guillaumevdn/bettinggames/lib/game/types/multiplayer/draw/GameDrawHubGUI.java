package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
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
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameDrawHubGUI extends ActiveExtraElementGUI {

	private final GameDrawHub<?> hub;
	private final ElementGUIItem itemPlayer;

	public GameDrawHubGUI(GameDrawHubGUIElement element, Replacer replacer) {
		super(element, replacer, Option.DONT_UNREGISTER_ON_CLOSE);
		hub = (GameDrawHub) element.getGameElement().getHub();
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

		addItem(new ExtraElementGUIItemHolder(element.getItemDraw()) {
			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {

				Replacer replacer = getReplacer().cloneReplacer().with(hub.getDisplayReplacer());

				if (hub.getState().equals(GameDrawState.AWAITING_GAMES)) {
					itemIcon = element.getItemDrawAwaitingGames().directParseOrNull("icon", Replacer.GENERIC);
				} else if (hub.getState().equals(GameDrawState.AWAITING_PLAYERS)) {
					itemIcon = element.getItemDrawAwaitingPlayers().directParseOrNull("icon", Replacer.GENERIC);
				} else if (hub.getState().equals(GameDrawState.COUNTDOWN)) {
					replacer.with("{time}", () -> hub.getCountdown() == null ? ConfigGCore.unknownPlaceholderResult : StringUtils.formatDurationSeconds(hub.getCountdown()));
					itemIcon = element.getItemDrawCountdown().directParseOrNull("icon", Replacer.GENERIC);
				}
				if (itemIcon == null) {
					return;
				}

				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
				itemIcon = replacer.parse(itemIcon);

				callback.accept(itemIcon, placeholders, 10, call -> {
					if (call.getType().equals(ClickType.RIGHT)) {
						hub.getTotalBet().viewItems(call.getClicker(), call);
					}
				});
			}
		});
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();

		hub.getPlayersInGUI().streamResult(str -> str.sorted((a, b) -> StringUtils.compareAlphabeticallyWithNumbersIgnoreCase(a.getName(), b.getName())).collect(Collectors.toList())).forEach(player -> {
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
							if (call.getType().equals(ClickType.RIGHT)) {
								Bet bet = hub.getTotalBet(player);
								if (bet != null) {
									bet.viewItems(call.getClicker(), call);
								}
							}
						})), placeholders, -1);
					}
				};
			}
		};
	}

}
