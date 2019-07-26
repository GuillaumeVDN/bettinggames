package com.guillaumevdn.bettinggames.util;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.game.Game;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.util.input.ChatInput;

public class BettingUtils {

	public static void changeBorders(GUI gui, List<Integer> forbiddenSlots) {
		Mat mat = Utils.random(BettingGames.inst().getBorderTypes());
		if (mat != null) {
			for (int slot = 0; slot < gui.getSize(); slot++) {
				if (!forbiddenSlots.contains(slot)) {
					gui.removePersistentItem(slot);
					gui.setPersistentItem(new ClickeableItem(new ItemData("border_" + slot, slot, mat, 1, " ", null)));
				}
			}
		}
	}

	public static void changeBorders(GUI gui, Mat type, List<Integer> forbiddenSlots) {
		changeBorders(gui, new ItemData(null, type.getNewCurrentStack()), forbiddenSlots);
	}

	public static void changeBorders(GUI gui, ItemData item, List<Integer> forbiddenSlots) {
		for (int slot = 0; slot < gui.getSize(); slot++) {
			if (!forbiddenSlots.contains(slot)) {
				gui.removePersistentItem(slot);
				gui.setPersistentItem(new ClickeableItem(new ItemData("border_" + slot, slot, item.getItemStack())));
			}
		}
	}

	// bets
	public static void takeBet(Player player, Game game) {
		takeBet(player, game, "bet");
	}

	public static void takeBet(final Player player, final Game game, String betId) {
		// get bet
		final Bet bet = game.getBet(player, betId);
		// create GUI
		final GUI betGUI = new GUI(BettingGames.inst(), BGLocale.GUI_BETTINGGAMES_BETNAME.getLine(), 9, GUI.SLOTS_0_TO_8, false) {
			private GUI thisBetGUI = this;
			@Override
			protected boolean onBottomInventoryClick(Player player, ItemStack item, int slot) {
				// can't bet items
				if (!game.isBetItems()) {
					return true;
				}
				// null item
				if (Mat.from(item).isAir()) {
					return true;
				}
				// can't bet
				if (!BettingGames.inst().getBetItemsManager().canBet(item)) {
					BGLocale.MSG_BETTINGGAMES_CANTBETITEM.send(player);
					return true;
				}
				// bet limit
				BigDecimal betValue = bet.getValue();
				BigDecimal itemValue = BettingGames.inst().getBetItemsManager().getStackValue(item);
				if (betValue.add(itemValue).compareTo(game.getBetLimit()) > 0) {
					BGLocale.MSG_BETTINGGAMES_ERRORMAXBETVALUE.send(player, "{current}", Utils.round(betValue), "{max}", Utils.round(game.getBetLimit()));
					return true;
				}
				// add bet
				GUI.removeItem(player.getInventory(), item, item.getAmount());
				bet.getItems().add(item);
				game.updateMainGUIPlayerItem(player);
				setItemsBetItem(player, game, bet, thisBetGUI, game.isBetMoney() ? 5 : 4);
				BGLocale.MSG_BETTINGGAMES_ITEMADD.send(player, "{amount}", item.getAmount(), "{plural}", Utils.getPlural(item.getAmount()), "{value}", Utils.round(itemValue), "{current}", betValue.add(itemValue), "{max}", game.getBetLimit());
				return true;
			}
			@Override
			protected boolean onClose(List<Player> players, int pageIndex) {
				if (players.contains(player) && !GCore.inst().getChatInputs().containsKey(player) && game.getPlayers().containsKey(player.getUniqueId())) {
					new BukkitRunnable() {
						@Override
						public void run() {
							GUI last = BettingGames.inst().getLastGUIs().get(player);
							if (last == null || !last.isRegistered()) last = game.getMainGUI();
							last.open(player);
							thisBetGUI.unregister();
						}
					}.runTaskLater(BettingGames.inst(), 0L);
					return false;
				}
				return false;
			}
		};
		// add items
		if (game.isBetMoney()) setMoneyBetItem(player, game, bet, betGUI, game.isBetItems() ? 3 : 4);
		if (game.isBetItems()) setItemsBetItem(player, game, bet, betGUI, game.isBetMoney() ? 5 : 4);
		// open gui
		betGUI.open(player);
	}

	private static void setMoneyBetItem(final Player player, final Game game, final Bet bet, final GUI betGUI, final int slot) {
		betGUI.removeRegularItem(BettingGames.inst().getBetGuiItemMoney().getId());
		betGUI.setRegularItem(new ClickeableItem(new ItemData(BettingGames.inst().getBetGuiItemMoney().getId(), slot, BettingGames.inst().getBetGuiItemMoney().getItemStack("{current}", Utils.round(bet.getMoney()), "{max}", Utils.round(game.getBetLimit())))) {
			@Override
			public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
				// right-click : take money back
				if (clickType.toString().contains("RIGHT")) {
					BigDecimal money = bet.getMoney();
					if (money.compareTo(BigDecimal.ZERO) > 0) {
						bet.giveMoney(player);
						bet.setMoney(BigDecimal.ZERO);
						game.updateMainGUIPlayerItem(player);
						setMoneyBetItem(player, game, bet, betGUI, slot);
						BGLocale.MSG_BETTINGGAMES_MONEYRESET.send(player, "{money}", Utils.round(money), "{current}", 0D, "{max}", game.getBetLimit().toBigInteger());
					}
				}
				// left-click : add money
				else if (clickType.toString().contains("LEFT")) {
					// ask amount
					BGLocale.MSG_BETTINGGAMES_MONEYASK.send(player, "{current}", Utils.round(bet.getMoney()), "{max}", Utils.round(game.getBetLimit()));
					GCore.inst().getChatInputs().put(player, new ChatInput() {
						@Override
						public void onChat(Player player, String value) {
							// open the GUI again
							betGUI.open(player);
							// parse amount
							BigDecimal amount = parseAmount(value, 0);
							if (amount == null) {
								GLocale.MSG_GENERIC_INVALIDDOUBLE.send(player, "{plugin}", BettingGames.inst().getName(), "{error}", value);
								return;
							}
							// bet
							betMoney(player, bet, game, amount, betGUI, slot);
						}
					});
					player.closeInventory();
				}
				// return
				return true;
			}
		});
	}

	private static BigDecimal parseAmount(String value, int method) {
		// trim/lower case of value
		value = value.trim().toLowerCase();
		// directly big decimal
		try {
			return new BigDecimal(value);
		} catch (NumberFormatException ignored) {
		}
		// double then big decimal
		try {
			return new BigDecimal(Double.parseDouble(value));
		} catch (NumberFormatException ignored) {
		}
		// force utf-8
		if (method < 1) {
			return parseAmount(new String(value.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8), 1);
		}
		// get only number chars
		if (method < 2) {
			StringBuilder builder = new StringBuilder();
			for (char c : value.toCharArray()) {
				if ((c >= '0' && c <= '9') || c == '.') {
					builder.append(c);
				}
			}
			return parseAmount(builder.toString(), 2);
		}
		// how the fook
		return null;
	}

	public static void betMoney(Player player, Bet bet, Game game, BigDecimal money, GUI betGUI, int betGUISlot) {
		// bet limit
		if (bet.getMoney().add(money).compareTo(game.getBetLimit()) > 0) {
			money = game.getBetLimit().subtract(bet.getMoney());
		}
		if (money.compareTo(BigDecimal.ZERO) <= 0) {
			BGLocale.MSG_BETTINGGAMES_ERRORMAXBETVALUE.send(player, "{current}", Utils.round(bet.getMoney()), "{max}", Utils.round(game.getBetLimit()));
			return;
		}
		// not enough money
		if (bet.getMoney().add(money).compareTo(game.getBetMinMoney()) < 0) {
			BGLocale.MSG_BETTINGGAMES_ERRORMINMONEYBETVALUE.send(player, "{money}", Utils.round(game.getBetMinMoney()));
			return;
		}
		// don't have enough money
		double balance = GCore.inst().getEconomyHandler().get(player);
		if (new BigDecimal(balance).compareTo(money) < 0) {
			GLocale.MSG_GENERIC_NOMONEY.send(player, "{plugin}", BettingGames.inst().getName(), "{money}", Utils.round(money), "{balance}", Utils.round(balance));
			return;
		}
		// add bet
		GCore.inst().getEconomyHandler().take(player, money);
		bet.setMoney(bet.getMoney().add(money));
		game.updateMainGUIPlayerItem(player);
		if (betGUI != null) setMoneyBetItem(player, game, bet, betGUI, betGUISlot);
		BGLocale.MSG_BETTINGGAMES_MONEYADD.send(player, "{money}", Utils.round(money), "{current}", Utils.round(bet.getMoney()), "{max}", Utils.round(game.getBetLimit()));
	}

	private static void setItemsBetItem(final Player player, final Game game, final Bet bet, final GUI betGUI, final int slot) {
		betGUI.removeRegularItem(BettingGames.inst().getBetGuiItemItems().getId());
		betGUI.setRegularItem(new ClickeableItem(new ItemData(BettingGames.inst().getBetGuiItemItems().getId(), slot, BettingGames.inst().getBetGuiItemItems().getItemStack("{current}", Utils.round(bet.getValue().subtract(bet.getMoney())), "{max}", Utils.round(game.getBetLimit()), "{items_detail}", bet.describeItems()))) {
			@Override
			public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
				// right-click : take items back
				if (clickType.toString().contains("RIGHT")) {
					if (!bet.getItems().isEmpty()) {
						int count = bet.getItems().size();
						for (ItemStack item : bet.getItems()) {
							giveItem(player, item, false);
						}
						BettingGames.inst().getData().getUsers().getElement(player).pushAsync();
						bet.getItems().clear();
						game.updateMainGUIPlayerItem(player);
						setItemsBetItem(player, game, bet, betGUI, slot);
						BGLocale.MSG_BETTINGGAMES_ITEMSRESET.send(player, "{items}", count, "{plural}", Utils.getPlural(count), "{current}", 0, "{max}", Utils.round(game.getBetLimit()));
					}
				}
				// return
				return true;
			}
		});
	}

	// give item
	public static void giveItem(OfflinePlayer player, ItemStack item, boolean saveData) {
		// give if he's online
		if (player.isOnline()) {
			Player pl = player.getPlayer();
			if (pl.getInventory().firstEmpty() != -1) {
				pl.getInventory().addItem(item);
				pl.updateInventory();
				return;
			}
		}
		// else add to withdrawal
		BettingGames.inst().getData().getUsers().getElement(player).addItemWithdrawal(item, saveData);
	}

}
