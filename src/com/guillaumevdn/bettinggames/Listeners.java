package com.guillaumevdn.bettinggames;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.bettinggames.game.Game;
import com.guillaumevdn.bettinggames.game.GameType;
import com.guillaumevdn.bettinggames.game.type.GameBargamble;
import com.guillaumevdn.bettinggames.game.type.GameBargamble.BargambleChance;
import com.guillaumevdn.bettinggames.game.type.GameBargamble.BargambleItem;
import com.guillaumevdn.bettinggames.game.type.GameWheel;
import com.guillaumevdn.bettinggames.game.type.GameWheel.Choice;
import com.guillaumevdn.bettinggames.util.BettingUtils;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.util.Utils;

public class Listeners implements Listener {

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void event(PlayerCommandPreprocessEvent event) {
		String command = event.getMessage().toLowerCase();
		for (Game game : BettingGames.inst().getGameManager().getGames().values()) {
			for (String cmd : game.getCustomCommands()) {// lower cased
				if (command.startsWith(cmd)) {
					event.setCancelled(true);
					Player player = event.getPlayer();
					// no permission
					if (game.getPermission() != null ? !game.getPermission().has(player) : false) {
						GLocale.MSG_GENERIC_NOPERMISSION.send(player, "{plugin}", BettingGames.inst().getName());
						return;
					}
					// args
					String remaining = command.substring(cmd.length());
					String[] args = !remaining.isEmpty() ? remaining.substring(1).split(" ") : new String[0];
					if (game.allowCommandQuickBet() && game.isBetMoney() && args.length > 0) {// has number argument, so bet money
						try {
							// game wheel, so need the choice name
							if (game.getType().equals(GameType.WHEEL)) {
								for (Choice choice : ((GameWheel) game).getChoices().values()) {
									if (Utils.unformat(choice.getName()).equalsIgnoreCase(args[1])) {
										BettingUtils.betMoney(player, game.getBet(player, choice.getName()), game, new BigDecimal(args[0]), null, -1);
										return;
									}
								}
							}
							// regular game
							else {
								BettingUtils.betMoney(player, game.getBet(player), game, new BigDecimal(args[0]), null, -1);
							}
						} catch (Throwable ignored) {}
					}
					// open GUI if no bet
					game.getMainGUI().open(player);
					return;
				}
			}
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
	public void event(final AsyncPlayerChatEvent event) {
		// chat input
		if (BettingGames.inst().getChatInputs().containsKey(event.getPlayer())) {
			event.setCancelled(true);
			event.getRecipients().clear();
			event.setMessage("");
			event.setFormat("");
			// sync to continue
			new BukkitRunnable() {
				@Override
				public void run() {
					BettingGames.inst().getChatInputs().remove(event.getPlayer()).onChat(event.getPlayer(), Utils.format(event.getMessage()));
				}
			}.runTask(BettingGames.inst());
			return;
		}
	}

	@EventHandler
	public void event(PlayerItemConsumeEvent event) {
		ItemStack item = event.getItem();
		Player player = event.getPlayer();
		if (item != null && item.getItemMeta().hasLore()) {
			String lore = item.getItemMeta().getLore().get(item.getItemMeta().getLore().size() - 1);
			// it's a bargamble item
			if (lore.startsWith("§7§oBargamble : ")) {
				event.setCancelled(true);
				// unknown game
				String[] split = lore.substring(16).split("/");
				if (!Utils.instanceOf(BettingGames.inst().getGameManager().getGames().get(split[0]), GameBargamble.class)) {
					BGLocale.MSG_BETTINGGAMES_UNKNOWNBARGAMBLE.send(player, "{game}", split[0], "{item}", split[1]);
					return;
				}
				// unknown item
				GameBargamble game = (GameBargamble) BettingGames.inst().getGameManager().getGames().get(split[0]);
				BargambleItem bargambleItem = game.getBargambleItem(split[1]);
				if (bargambleItem == null) {
					BGLocale.MSG_BETTINGGAMES_UNKNOWNBARGAMBLE.send(player, "{game}", split[0], "{item}", split[1]);
					return;
				}
				// calculate chances
				List<BargambleChance> chances = new ArrayList<BargambleChance>();
				for (BargambleChance chance : bargambleItem.getChances()) {
					for (int i = 0; i < chance.getChance(); i++) {
						chances.add(chance);
					}
				}
				// get random chance and percentage
				BargambleChance chance = Utils.random(chances);
				double backPercentage = Utils.randomDouble(chance.getMinPercentage(), chance.getMaxPercentage());
				// apply to player
				ItemStack newItem = item.clone();
				newItem.setAmount(item.getAmount() - 1);
				player.setItemInHand(newItem.getAmount() > 0 ? newItem : null);
				player.updateInventory();
				double newAmount = bargambleItem.getMoneyCost() / 100D * backPercentage;
				if (GCore.inst().getVaultIntegration() != null) GCore.inst().getVaultIntegration().add(player, newAmount);
				GCore.inst().getData().getStatistics().add("bettinggames_bargamble_started_" + split[0], player.getUniqueId(), 1);
				if (backPercentage >= 100D) GCore.inst().getData().getStatistics().add("bettinggames_bargamble_won_" + split[0], player.getUniqueId(), 1);
				(backPercentage >= 100D ? BGLocale.MSG_BETTINGGAMES_BARGAMBLEWON : BGLocale.MSG_BETTINGGAMES_BARGAMBLELOST).send(player, "{amount}", Utils.round(newAmount), "{percentage}", Utils.round(backPercentage), "{name}", bargambleItem.getItemName());
			}
		}
	}

	@EventHandler
	public void event(PlayerQuitEvent event) {
		Player player = event.getPlayer();
		for (Game game : BettingGames.inst().getGameManager().getGames().values()) {
			game.cancel(player);
		}
		BettingGames.inst().getLastGUIs().remove(player);
	}

}
