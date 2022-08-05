package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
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

/**
 * @author GuillaumeVDN
 */
public class GameRouletteBetChoiceGUI extends ActiveExtraElementGUI {

	private GameRouletteHub hub;
	private Player player;
	private List<ElementRouletteChoice> availableChoices;
	private List<Integer> choicesSlots;

	public GameRouletteBetChoiceGUI(GameRouletteHub hub, Player player, List<ElementRouletteChoice> availableChoices) {
		super(hub.getGameElement().getElementAs("bet_choice_gui", GameRouletteBetChoiceGUIElement.class), hub.getDisplayReplacer());
		this.hub = hub;
		this.player = player;
		this.availableChoices = availableChoices;
		this.choicesSlots = hub.getGameElement().getElementAs("bet_choice_gui", GameRouletteBetChoiceGUIElement.class).getChoicesSlots().parseGeneric().orEmptyList();
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();

		// add choices
		List<Integer> slots = CollectionUtils.asList(choicesSlots);
		for (ElementRouletteChoice choice : availableChoices) {
			if (slots.isEmpty()) break;
			final Integer slot = slots.remove(0);

			more.add(new ItemHolder("choice_" + choice.getId()) {
				@Override
				public ActiveItemHolder newActive(ActiveGUI instance) {
					return new ActiveItemHolder(instance, this) {
						@Override
						protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
							Bet bet = hub.getBet(player, choice.getId(), new Bet(choice.getId()));

							ItemStack icon = (bet.isEmpty() ? choice.getIconBetInactive() : choice.getIconBetActive()).directParseOrNull(Replacer.GENERIC);
							Replacer replacer = getReplacer().cloneReplacer()
									.with("{chance}", () -> choice.getChance().directParseOrElse(Replacer.GENERIC, 0d))
									.with("{current}", () -> bet == null ? ConfigGCore.unknownPlaceholderResult : bet.describe());
							Set<String> placeholders = StringUtils.getPlaceholders(icon);
							icon = replacer.parse(icon);

							Consumer<ClickCall> onClick = call -> {
								// withdraw all
								if (call.getType().equals(ClickType.RIGHT)) {

									// nothing to withdraw
									Bet b = hub.getBet(player, choice.getId(), new Bet(choice.getId()));
									if (b.isEmpty()) {
										TextBG.messageBetEditNothingToWithdraw.replace(player).send(player);
										return;
									}

									// notify
									b.getCurrencies().forEach((currency, amount) -> TextBG.messageBetEditCurrencyWithdraw.replace(player).replace("{amount}", () -> currency.format(amount)).replace(hub.getDisplayReplacer()).send(player));
									b.getItems().forEach((keyItem, amount) -> TextBG.messageBetEditItemWithdraw.replace(player).replace("{item}", () -> ItemUtils.describeSingleLine(keyItem, amount)).replace(hub.getDisplayReplacer()).send(player));

									// give and update bet
									b.giveAll(player);
									b.clear();
									hub.setBet(player, b);

									// refill relevant items and notify
									doRefresh();
									refreshWithPlaceholders("{current}");
								}
								// select bet
								else {
									hub.attemptToTakeBet(player, choice.getId(), call);
								}
							};
							callback.accept(CollectionUtils.asList(new GUIItem("bet_currency_" + choice.getId(), slot, icon, onClick)), placeholders, -1);
						}
					};
				}
			});
		}

		return more;
	}

}
