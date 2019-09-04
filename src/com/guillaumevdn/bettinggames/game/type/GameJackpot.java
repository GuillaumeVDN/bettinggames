package com.guillaumevdn.bettinggames.game.type;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.data.BGUser;
import com.guillaumevdn.bettinggames.game.DrawGame;
import com.guillaumevdn.bettinggames.game.GameType;
import com.guillaumevdn.bettinggames.util.Bet;
import com.guillaumevdn.bettinggames.util.BettingUtils;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;

public class GameJackpot extends DrawGame {

	// constructor
	public GameJackpot(String id) {
		super(GameType.JACKPOT, id);
	}

	// settings
	private int animationTicks = 2, animationTime = 7;
	private double animationAugmentationPercentage = 15;

	@Override
	public String loadSettings(YMLConfiguration config, String path) {
		String error = super.loadSettings(config, path);
		// animation time
		this.animationTime = config.getInt(path + ".animation_time", 7);
		if (animationTime < 1) if (error == null) error = "animation time must be at least 1";
		// animation ticks
		this.animationTicks = config.getInt(path + ".animation_ticks", 2);
		if (animationTicks < 1) if (error == null) error = "animation ticks must be at least 2";
		// animation augmentation percentage
		this.animationAugmentationPercentage = config.getDouble(path + ".animation_augmentation_percentage", 15D);
		if (animationAugmentationPercentage < 0D) if (error == null) error = "animation augmentation percentage must be at least 0";
		// min players to draw
		if (getMinPlayersToDraw() < 2) if (error == null) error = "min players to draw must be at least 2";
		return error;
	}

	// running
	private GUI gameGUI;
	private int remainingTicks;
	private int animationRemainingTicks, lastAnimationTicks, animationRemainingChangeTicks;
	private UUID currentPlayer = null;
	private List<Integer> borderForbiddenSlots = Utils.asList(4, 9, 10, 11, 12, 13, 14, 15, 16, 17, 22);
	private List<UUID> chances = new ArrayList<UUID>();

	@Override
	public void start() {
		// already started
		if (isRunning()) {
			return;
		}
		super.start();
		// reset
		remainingTicks = animationTime * 20;
		animationRemainingChangeTicks = 20;
		animationRemainingTicks = lastAnimationTicks = animationTicks;
		currentPlayer = null;
		// calculate chances
		chances.clear();
		BigDecimal minValue = BigDecimal.ONE;
		for (UUID player : getRunningPlayers().keySet()) {
			Bet bet = getRunningBet(player);
			if (bet.getValue().compareTo(minValue) < 0) minValue = bet.getValue();
		}
		if (minValue.equals(BigDecimal.ZERO)) {
			minValue = BigDecimal.ONE;
		}
		for (UUID player : getRunningPlayers().keySet()) {
			Bet bet = getRunningBet(player);
			BigDecimal divid = bet.getValue().divide(minValue, BigDecimal.ROUND_HALF_UP);
			for (BigDecimal i = BigDecimal.ZERO; i.compareTo(divid) < 0; i = i.add(BigDecimal.ONE)) {
				chances.add(player);
			}
		}
		Collections.shuffle(chances);
		// create GUI and open it
		this.gameGUI = new GUI(BettingGames.inst(), getGuiName(), 27, GUI.SLOTS_0_TO_26, false);
		gameGUI.createPage();
		gameGUI.setRegularItem(new ClickeableItem(new ItemData("item_" + 4, 4, Mat.NETHER_STAR, 1, " ", null)));
		gameGUI.setRegularItem(new ClickeableItem(new ItemData("item_" + 22, 22, Mat.NETHER_STAR, 1, " ", null)));
		for (UUID player : getRunningPlayers().keySet()) {
			Player onlinePlayer = Utils.getPlayer(player);
			if (onlinePlayer != null) gameGUI.open(onlinePlayer);
			GCore.inst().getData().getStatistics().add("bettinggames_jackpot_started_" + getId(), player, 1);
		}
		// start task
		this.runningTask = new BukkitRunnable() {
			@Override
			public void run() {
				// decrement
				--remainingTicks;
				--animationRemainingTicks;
				--animationRemainingChangeTicks;

				// stop
				if (remainingTicks == 0) {
					// get final jackpot :D
					Bet bet = new Bet();
					for (UUID player : getRunningPlayers().keySet()) {
						bet.add(getRunningBet(player));
					}
					// winner
					UUID winner = currentPlayer;
					OfflinePlayer offlineWinner = Utils.getOfflinePlayer(winner);
					bet.give(offlineWinner);
					BGLocale.MSG_BETTINGGAMES_JACKPOTWON.send(winner, "{won}", bet.describe(isBetMoney(), isBetItems()));
					if (offlineWinner.isOnline()) {
						getWinSound().play(offlineWinner.getPlayer());
						GCore.inst().getData().getStatistics().add("bettinggames_jackpot_won_" + getId(), offlineWinner.getPlayer().getUniqueId(), 1);
						BettingGames.inst().getData().getUsers().getElement(winner).notifyWithdrawal();
					}
					if (winBroadcastMessage != null) {
						winBroadcastMessage.broadcast("{player}", offlineWinner.getName(), "{won}", bet.describe(isBetMoney(), isBetItems()));
					}
					if (winCommands != null) {
						for (String command : winCommands) {
							Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", offlineWinner.getName()));
						}
					}
					// loosers
					for (UUID player : getRunningPlayers().keySet()) {
						if (!player.equals(currentPlayer)) {
							UUID looser = player;
							BGLocale.MSG_BETTINGGAMES_JACKPOTLOST.send(looser, "{lost}", getRunningBet(looser).describe(isBetMoney(), isBetItems()), "{winner}", offlineWinner.getName());
							Player onlineLooser = Utils.getPlayer(looser);
							if (onlineLooser != null) getLoseSound().play(onlineLooser);
							if (getLoseCommands() != null) {
								for (String command : getLoseCommands()) {
									Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", onlineLooser.getName()));
								}
							}
						}
					}
					// update cooldowns
					List<BGUser> push = new ArrayList<>();
					getRunningPlayers().keySet().forEach(pl -> {
						BGUser user = BGUser.get(pl);
						if (user != null) {
							user.setLastParticipation(GameJackpot.this.getId(), System.currentTimeMillis(), false);
						}
					});
					if (!push.isEmpty()) BettingGames.inst().getData().getUsers().pushAsync(push);
					// change borders
					BettingUtils.changeBorders(gameGUI, Utils.asList(4, 13, 22));
					// stop
					stop(false);
					return;
				}
				// animate
				if (animationRemainingTicks <= 0) {
					// move players
					for (int slot = 9; slot <= 17; slot++) {
						// generate new player
						if (slot == 17) {
							UUID player = Utils.random(chances);
							if (currentPlayer == null) currentPlayer = player;
							double chance = Utils.countElement(chances, player) / (chances.size() / 100D);
							gameGUI.removeRegularItem(slot, true);
							gameGUI
							.setRegularItem(new ClickeableItem(GUI
									.getPlayerHead(slot, UUID.randomUUID()
											.toString().split("-")[0], Utils.getOfflinePlayer(player)
											.getName(), BGLocale.GUI_BETTINGGAMES_JACKPOTPLAYERITEMLORE.getLines("{chance}", Utils.round(chance)))));
						}
						// move player if exists
						else {
							ClickeableItem neighbour = gameGUI.getItemInSlot(0, slot + 1);
							if (!Mat.fromItem(neighbour == null ? null : neighbour.getGUIStack()).isAir()) {
								ItemData neighbourItem = neighbour.getItemData();
								neighbourItem.setSlot(slot);
								gameGUI.removeRegularItem(slot + 1, true);
								gameGUI.removeRegularItem(slot, true);
								gameGUI.setRegularItem(new ClickeableItem(neighbourItem));
								if (slot == 13) {
									currentPlayer = Utils.getOfflinePlayer(Utils.unformat(neighbourItem.getName())).getUniqueId();
								}
							}
						}
					}
					// sound
					if (getAnimationSound() != null) {
						getAnimationSound().play(Utils.getOnlinePlayersOfUUID(getRunningPlayers().keySet()), 0.5F, 1F);
					}
					// change borders
					BettingUtils.changeBorders(gameGUI, borderForbiddenSlots);
					// delay
					if (animationRemainingChangeTicks <= 0) {
						animationRemainingChangeTicks = 20;
						animationRemainingTicks = (int) Math.ceil(((double) lastAnimationTicks) / 100D * (100D + animationAugmentationPercentage));
						if (animationRemainingTicks < 3) animationRemainingTicks = 3;
						lastAnimationTicks = animationRemainingTicks;
					} else {
						animationRemainingTicks = lastAnimationTicks;
					}
				}
			}
		}.runTaskTimer(BettingGames.inst(), 0L, 1L);
	}

	@Override
	public void stop(boolean onDisable) {
		// not started
		if (!isRunning()) {
			return;
		}
		// unregister GUI in 1.5 seconds
		if (onDisable) {
			gameGUI.unregister();
		} else {
			new BukkitRunnable() {
				@Override
				public void run() {
					gameGUI.unregister();
				}
			}.runTaskLater(BettingGames.inst(), 30L);
		}
		// unregister game
		clearRunningPlayers();
		runningTask.cancel();
		runningTask = null;
	}

}
