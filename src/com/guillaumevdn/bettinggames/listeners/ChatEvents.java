package com.guillaumevdn.bettinggames.listeners;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.GameMultiplayerHub;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.GameTypeMultiplayer;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette.ElementRouletteChoice;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette.ElementRouletteChoiceList;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette.GameTypeRoulette;
import com.guillaumevdn.gcore.lib.economy.Currency;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class ChatEvents implements Listener {

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void event(PlayerCommandPreprocessEvent event) {
		String command = event.getMessage().toLowerCase();

		for (ElementGame game : ConfigBG.games.values()) {
			List<String> commands = game.getHubGUICommands().parseGeneric().orEmptyList();
			for (String cmd : commands) {
				if (command.startsWith(cmd.toLowerCase())) {
					event.setCancelled(true);

					// no permission
					Player player = event.getPlayer();
					if (!game.canPlay(player, true)) {
						return;
					}

					// has active game, refocus
					if (game.refocusPlayerOnActive(player)) {
						return;
					}

					// quick bet
					String remaining = command.substring(cmd.length()).trim();
					String[] args = !remaining.isEmpty() ? remaining.split(" ") : new String[0];
					Double betAmount = args.length == 0 ? null : NumberUtils.doubleOrNull(args[0]);

					if (betAmount != null && betAmount > 0d && game.getType() instanceof GameTypeMultiplayer) {
						String betId = "default";
						if (game.getType() instanceof GameTypeRoulette) {
							if (args.length == 1) {
								return;
							}
							ElementRouletteChoice choice = game.getElementAs("roulette_choices", ElementRouletteChoiceList.class).getElement(args[1]).orNull();
							if (choice == null) {
								return;
							}
							betId = choice.getId();
						}
						Currency currency = game.parseElementAsList("allow_bet_currencies", Currency.class, Replacer.GENERIC).orEmptyList().stream().findFirst().orElse(null);
						if (currency != null) {
							Bet bet = new Bet(betId);
							bet.alterCurrency(currency, betAmount);
							((GameMultiplayerHub) game.getHub()).setBet(player, bet);
							TextBG.messageBetEditCurrencyAdd.replace(player).replace("{amount}", () -> currency.format(betAmount)).replace(game.getHub().getDisplayReplacer()).send(player);
						} else {
							return;
						}
					}

					// open GUI
					game.getHub().getGUI().openFor(player, null);
					return;
				}
			}
		}
	}

}
