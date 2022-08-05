package com.guillaumevdn.bettinggames.listeners;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.element.ElementWinLoseBehavior;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble.ElementBarGambleChance;
import com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble.ElementBarGambleItem;
import com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble.ElementBarGambleItemList;
import com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble.GameTypeBarGamble;
import com.guillaumevdn.bettinggames.lib.log.LogUtils;
import com.guillaumevdn.bettinggames.lib.statistic.StatisticsBG;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTItem;
import com.guillaumevdn.gcore.lib.economy.Currency;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.tuple.Quintlet;

/**
 * @author GuillaumeVDN
 */
public class ConsumptionEvents implements Listener {

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void event(PlayerItemConsumeEvent event) {
		ItemStack item = event.getItem();
		Player player = event.getPlayer();
		if (!Mat.isVoid(item)) {
			try {
				// find game and item
				NBTItem nbtItem = new NBTItem(item);
				if (!nbtItem.hasKey(GameTypeBarGamble.NBT_BARGAMBLE_GAME_ID) || !nbtItem.hasKey(GameTypeBarGamble.NBT_BARGAMBLE_ITEM_ID)) {
					return;
				}
				String gameId = nbtItem.getString(GameTypeBarGamble.NBT_BARGAMBLE_GAME_ID);
				String itemId = nbtItem.getString(GameTypeBarGamble.NBT_BARGAMBLE_ITEM_ID);
				ElementGame game = ConfigBG.games.getElement(gameId).orNull();
				if (game == null) {
					player.sendMessage("§cUnknown Bar Gamble game " + gameId + "/" + itemId + " ; please contact staff members.");
					event.setCancelled(true);
					return;
				}
				ElementBarGambleItemList gameItems = game.getElementAs("bargamble_items", ElementBarGambleItemList.class);
				ElementBarGambleItem gameItem = gameItems != null ? gameItems.getElement(itemId).orNull() : null;
				if (gameItem == null) {
					player.sendMessage("§cUnknown Bar Gamble item " + gameId + "/" + itemId + " ; please contact staff members.");
					event.setCancelled(true);
					return;
				}

				// max concurrent, cooldown, ...
				if (!game.getHub().ensureCanParticipate(player, true)) {
					event.setCancelled(true);
					return;
				}

				// parse config
				List<Quintlet<Double, Double, Double, Double, List<PotionEffect>>> parsed = new ArrayList<>();
				double lastMin = 0d;
				for (ElementBarGambleChance elem : gameItem.getChances().values()) {
					double chance = elem.getChance().parseGeneric().orElse(0d);
					double min = elem.getMin().parseGeneric().orElse(0d);
					double max = elem.getMax().parseGeneric().orElse(1d);
					List<PotionEffect> effects = elem.getEffects().parseGeneric().orEmptyList();
					parsed.add(Quintlet.of(lastMin, lastMin + chance, min, max, effects));
					lastMin = lastMin + chance;
				}

				// find chance
				double chance = NumberUtils.random(0d, lastMin);
				Quintlet<Double, Double, Double, Double, List<PotionEffect>> found = parsed.stream().filter(qu -> chance >= qu.getA() && chance < qu.getB()).findFirst().orElse(null);
				if (found == null) {
					player.sendMessage("§cCouldn't find a Bar Gamble chance for " + gameId + "/" + itemId + " ; please contact staff members.");
					event.setCancelled(true);
					return;
				}

				// force remove item if in creative mode
				if (player.getGameMode().equals(GameMode.CREATIVE)) {
					event.setCancelled(true);
					ItemUtils.take(player, item, ItemCheck.ExactSame, true);
				}

				// calculate things and give back
				double multiplier = NumberUtils.random(found.getC(), found.getD());
				Bet finalBet;  // use a bet for the nice multiplication and description methods

				if (multiplier > 0) {
					Map<Currency, Double> costCurrencies = gameItem.getCostCurrencies().parseGeneric().orEmptyMap();
					List<ItemStack> costItems = gameItem.getCostItems().parseGeneric().orEmptyList();

					Bet bet = new Bet();
					costCurrencies.forEach((currency, amount) -> bet.setCurrency(currency, amount));
					costItems.forEach(costItem -> bet.addItem(costItem, costItem.getAmount()));

					finalBet = bet.cloneMultiplied(multiplier);
					finalBet.giveAll(player);
				} else {
					finalBet = new Bet();
				}

				game.getElementAs(multiplier < 1d ? "on_lose" : "on_win", ElementWinLoseBehavior.class).perform(player, TextBG.descriptionGameBarGambleBetMultiply.replace("{multiplier}", () -> multiplier).replace("{description}", () -> finalBet.describeSingleLine()).parseLine());

				// apply effects ; remember current effects, clear all, and readd
				List<PotionEffect> newEffects = CollectionUtils.asListMultiple(PotionEffect.class, player.getActivePotionEffects(), found.getE());
				BettingGames.inst().operateSyncLater(() -> {
					CollectionUtils.asList(player.getActivePotionEffects()).forEach(effect -> player.removePotionEffect(effect.getType()));
					player.addPotionEffects(newEffects);
				}, 1);

				// increment statistics
				StatisticsBG.incrementStarted(player, game);
				if (multiplier >= 1d) {
					StatisticsBG.incrementWon(player, game);
				}

				// log
				LogUtils.logPlayer(player, game, () -> "Played game, item " + gameItem.getId() + ", " + (multiplier >= 1d ? "won" : "lost") + " x" + StringUtils.formatNumber(multiplier) + ", result " + finalBet.describeSingleLine());

			} catch (Throwable exception) {
				event.setCancelled(true);
				BettingGames.inst().getMainLogger().error("Couldn't process Bar Gamble item consumption", exception);
			}
		}
	}

}
