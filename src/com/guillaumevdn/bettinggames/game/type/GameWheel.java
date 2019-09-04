package com.guillaumevdn.bettinggames.game.type;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.data.BGUser;
import com.guillaumevdn.bettinggames.game.DrawGame;
import com.guillaumevdn.bettinggames.game.GameType;
import com.guillaumevdn.bettinggames.util.Bet;
import com.guillaumevdn.bettinggames.util.BettingUtils;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Replacer;
import com.guillaumevdn.gcore.lib.util.Utils;

public class GameWheel extends DrawGame {

	// constructor
	public GameWheel(String id) {
		super(GameType.WHEEL, id);
	}

	// settings
	private Map<String, Choice> choices = new HashMap<String, Choice>();
	private int animationTicks = 2, animationTime = 7;
	private double animationAugmentationPercentage = 15;

	@Override
	public String loadSettings(YMLConfiguration config, String path) {
		String error = super.loadSettings(config, path);
		// choices
		for (String id : config.getKeysForSection(path + ".choices", false)) {
			// name
			String name = "";
			if (config.contains(path + ".choices." + id + ".name")) {
				name = config.getStringFormatted(path + ".choices." + id + ".name", "Game " + id);
			} else {
				if (error == null) error = "(choice " + id + ") missing setting 'name'";
			}
			// item type
			Mat type = Mat.BEDROCK;
			if (config.contains(path + ".choices." + id + ".item_type")) {
				type = config.getMat(path + ".choices." + id + ".item_type", 0, type);
				if (type == null) if (error == null) error = "(choice " + id + ") couldn't find item type '" + config.getString(path + ".choices." + id + ".item_type", null) + "'";
			} else {
				if (error == null) error = "(choice " + id + ") missing setting 'item_type'";
			}
			// item border type
			Mat borderType = Mat.BEDROCK;
			if (config.contains(path + ".choices." + id + ".item_border_type")) {
				borderType = config.getMat(path + ".choices." + id + ".item_border_type", 0, type);
				if (borderType == null) if (error == null) error = "(choice " + id + ") couldn't find item border type '" + config.getString(path + ".choices." + id + ".item_border_type", null) + "'";
			} else {
				if (borderType == null) error = "(choice " + id + ") missing setting 'item_border_ype'";
			}
			// chance
			int chance = config.getInt(path + ".choices." + id + ".chance", 1);
			if (chance < 1) if (error == null) error = "(choice " + id + ") chance must be at least 1";
			// multiplicator
			double multiplicator = config.getDouble(path + ".choices." + id + ".multiplicator", 1);
			if (chance < 1) if (error == null) error = "(choice " + id + ") multiplicator must be at least 1.0";
			// add choice
			choices.put(name, new Choice(name, type, borderType, chance, multiplicator));
		}
		// animation time
		this.animationTime = config.getInt(path + ".animation_time", 7);
		if (animationTime < 1) if (error == null) error = "animation time must be at least 1";
		// animation ticks
		this.animationTicks = config.getInt(path + ".animation_ticks", 2);
		if (animationTicks < 1) if (error == null) error = "animation ticks must be at least 2";
		// animation augmentation percentage
		this.animationAugmentationPercentage = config.getDouble(path + ".animation_augmentation_percentage", 15D);
		if (animationAugmentationPercentage < 0D) if (error == null) error = "animation augmentation percentage must be at least 0";
		return error;
	}
	
	public Map<String, Choice> getChoices() {
		return choices;
	}

	// methods
	@Override
	protected void takeBet(Player player) {
		GUI gui = new GUI(BettingGames.inst(), BGLocale.GUI_BETTINGGAMES_BETNAME.getLine(), Utils.getInventorySize(choices.size()), GUI.SLOTS_0_TO_53);
		for (final Choice choice : choices.values()) {
			gui.setRegularItem(new ClickeableItem(new ItemData("choice_" + choice.name, -1, choice.type, 1, "§6" + choice.name, null)) {
				@Override
				public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					BettingUtils.takeBet(player, GameWheel.this, choice.name);
				}
			});
		}
		gui.open(player);
	}

	@Override
	public void updateMainGUIPlayerItem(OfflinePlayer betPlayer) {
		// remove old item
		mainGUI.removeRegularItem("player_" + betPlayer.getName());
		// add new item
		Bet bet = new Bet();
		for (Bet b : getBets(betPlayer).values()) {
			bet.add(b);
		}
		if (!bet.isEmpty()) {
			mainGUI.setRegularItem(new ClickeableItem(GUI.getPlayerHead(-1, betPlayer.getName(), new Replacer("{bet}", bet.describe(isBetMoney(), isBetItems()), "{items_detail}", bet.describeItems()).apply(mainGUIPlayerItemLore))));
		}
	}

	@Override
	public boolean allowCommandQuickBet() {
		return true;
	}

	// running
	private GUI gameGUI;
	private int remainingTicks;
	private int animationRemainingTicks, lastAnimationTicks, animationRemainingChangeTicks;
	private Choice currentChoice = null;
	private List<Integer> borderForbiddenSlots = Utils.asList(4, 9, 10, 11, 12, 13, 14, 15, 16, 17, 22);
	private List<Choice> chances = new ArrayList<Choice>();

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
		currentChoice = null;
		// calculate chances
		chances.clear();
		for (Choice choice : choices.values()) {
			for (int i = 0; i < choice.chance; i++) {
				chances.add(choice);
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
					// winners
					for (UUID player : getRunningPlayers().keySet()) {
						Bet bet = getRunningBet(player, currentChoice.name);
						if (!bet.isEmpty()) {
							OfflinePlayer offlinePlayer = Utils.getOfflinePlayer(player);
							Bet newBet = bet.multiply(currentChoice.multiplicator);
							newBet.give(offlinePlayer);
							BGLocale.MSG_BETTINGGAMES_WHEELWON.send(player, "{won}", newBet.describe(isBetMoney(), isBetItems()), "{choice}", currentChoice.name);
							if (offlinePlayer.isOnline()) {
								getWinSound().play(offlinePlayer.getPlayer());
								BettingGames.inst().getData().getUsers().getElement(player).notifyWithdrawal();
							}
							if (winBroadcastMessage != null) {
								winBroadcastMessage.broadcast("{player}", offlinePlayer.getName(), "{won}", newBet.describe(isBetMoney(), isBetItems()));
							}
							if (winCommands != null) {
								for (String command : winCommands) {
									Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", offlinePlayer.getName()));
								}
							}
						}
					}
					// loosers
					for (UUID player : getRunningPlayers().keySet()) {
						for (Choice choice : choices.values()) {
							if (!choice.equals(currentChoice)) {
								Bet bet = getRunningBet(player, choice.name);
								if (!bet.isEmpty()) {
									BGLocale.MSG_BETTINGGAMES_WHEELLOST.send(player, "{lost}", bet.describe(isBetMoney(), isBetItems()), "{choice}", choice.name);
									OfflinePlayer offlinePlayer = Utils.getOfflinePlayer(player);
									if (offlinePlayer.isOnline()) getLoseSound().play(offlinePlayer.getPlayer());
									if (getLoseCommands() != null) {
										for (String command : getLoseCommands()) {
											Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", offlinePlayer.getName()));
										}
									}
								}
							}
						}
					}
					// update cooldowns
					List<BGUser> push = new ArrayList<>();
					getRunningPlayers().keySet().forEach(pl -> {
						BGUser user = BGUser.get(pl);
						if (user != null) {
							user.setLastParticipation(GameWheel.this.getId(), System.currentTimeMillis(), false);
						}
					});
					if (!push.isEmpty()) BettingGames.inst().getData().getUsers().pushAsync(push);
					// change borders
					BettingUtils.changeBorders(gameGUI, currentChoice.borderType, Utils.asList(4, 13, 22));
					// stop
					stop(false);
					return;
				}
				// animate
				if (animationRemainingTicks <= 0) {
					// move players
					for (int slot = 9; slot <= 17; slot++) {
						// generate new color
						if (slot == 17) {
							Choice value = Utils.random(chances);
							double chance = Utils.countElement(chances, value) / (chances.size() / 100D);
							gameGUI.removeRegularItem(slot, true);
							gameGUI.setRegularItem(new ClickeableItem(new ItemData(UUID.randomUUID().toString().substring(0, 5) + "_" + value.name, slot, value.type, 1, "§6" + Utils.capitalizeFirstLetter(value.name), BGLocale.GUI_BETTINGGAMES_WHEELPLAYERITEMLORE.getLines("{chance}", Utils.round(chance)))));
						}
						// move color if exists
						else {
							ClickeableItem next = gameGUI.getItemInSlot(0, slot + 1);
							if (next != null && !next.getItemData().getType().isAir()) {
								ItemData current = next.getItemData().clone();
								current.setSlot(slot);
								gameGUI.removeRegularItem(slot, true);
								gameGUI.setRegularItem(new ClickeableItem(current));
								if (slot == 13) {
									currentChoice = choices.get(current.getId().substring(6));
								}
							}

						}
					}
					// sound
					if (getAnimationSound() != null) {
						getAnimationSound().play(Utils.getOnlinePlayersOfUUID(getRunningPlayers().keySet()), 0.5F, 1F);
					}
					// change borders
					if (currentChoice == null) {
						BettingUtils.changeBorders(gameGUI, borderForbiddenSlots);
					} else {
						BettingUtils.changeBorders(gameGUI, currentChoice.borderType, borderForbiddenSlots);
					}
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

	// choice
	public static class Choice {

		private String name;
		private Mat type, borderType;
		private int chance;
		private double multiplicator;

		private Choice(String name, Mat type, Mat borderType, int chance, double multiplicator) {
			this.name = name;
			this.type = type;
			this.borderType = borderType;
			this.chance = chance;
			this.multiplicator = multiplicator;
		}
		
		public String getName() {
			return name;
		}

	}

}
