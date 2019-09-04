package com.guillaumevdn.bettinggames.game.type;

import java.util.ArrayList;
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
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;

// TODO : display who stopped when they do stop (head icons popping when players stop, or like every player has a head item and it turns red wool when they stop)
// TODO : a "general history" tab where you can see the last 2 pages of games (win/loses)
public class GameCrash extends DrawGame {

	// constructor
	public GameCrash(String id) {
		super(GameType.CRASH, id);
	}

	// settings
	private List<CrashChance> crashChances = new ArrayList<CrashChance>();
	private double startValue, step;
	private int animationTicks = 10;
	private double animationReductionPercentage = 10D;

	@Override
	public String loadSettings(YMLConfiguration config, String path) {
		String error = super.loadSettings(config, path);
		// crash chances
		if (config.contains(path + ".crash_chances")) {
			for (String raw : config.getList(path + ".crash_chances", Utils.emptyList())) {
				try {
					String[] split = raw.split(",");
					crashChances.add(new CrashChance(Double.parseDouble(split[0]), Double.parseDouble(split[1]), Double.parseDouble(split[2])));
				} catch (Throwable exception) {
					if (error == null) error = "couldn't read crash chance '" + raw + "'";
				}
			}
			if (crashChances.isEmpty() && error == null) error = "crash chances can't be empty";
		} else {
			if (error == null) error = "missing setting 'crash_chances'";
		}
		// step
		this.step = config.getDouble(path + ".step", 0.001D);
		if (step < 0.001D && error == null) error = "step must be at least 0.001";
		// start value
		this.startValue = config.getDouble(path + ".start_value", 0.01D);
		if (startValue < 0.01D && error == null) error = "start value must be at least 0.01";
		// animation ticks
		this.animationTicks = config.getInt(path + ".animation_ticks", 10);
		if (animationTicks < 1) if (error == null) error = "animation ticks must be at least 2";
		// animation reduction percentage
		this.animationReductionPercentage = config.getDouble(path + ".animation_reduction_percentage", 10D);
		if (animationReductionPercentage < 0D) if (error == null) error = "animation reduction percentage must be at least 0";
		return error;
	}

	// running
	private GUI gameGUI;
	private double currentValue, crashValue;
	private int animationRemainingTicks, lastAnimationTicks, animationRemainingChangeTicks;
	private Map<UUID, Double> stopped = new HashMap<UUID, Double>();

	@Override
	public void start() {
		// already started
		if (isRunning()) {
			return;
		}
		super.start();
		// reset
		currentValue = startValue;
		List<CrashChance> chances = new ArrayList<CrashChance>();
		for (CrashChance chance : crashChances) {
			for (double i = 0D; i < chance.chance; i += 0.1D) {
				chances.add(chance);
			}
		}
		CrashChance chanceValue = Utils.random(chances);
		crashValue = Utils.round(Utils.randomDouble(chanceValue.min, chanceValue.max), 2);
		stopped.clear();
		animationRemainingChangeTicks = 20;
		animationRemainingTicks = lastAnimationTicks = animationTicks;
		// create GUI and open it
		this.gameGUI = new GUI(BettingGames.inst(), getGuiName(), 45, GUI.SLOTS_0_TO_44, false) {
			@Override
			protected boolean onClose(List<Player> players, int pageIndex) {
				return isRunning();
			}
		};
		gameGUI.createPage();
		gameGUI.setRegularItem(new ClickeableItem(new ItemData("item_21", 21, Mat.NETHER_STAR, 1, " ", null)));
		gameGUI.setRegularItem(new ClickeableItem(new ItemData("item_23", 23, Mat.NETHER_STAR, 1, " ", null)));
		gameGUI.setRegularItem(new ClickeableItem(new ItemData("item_stop", 31, Mat.ENDER_PEARL, 1, BGLocale.GUI_BETTINGGAMES_STOPITEM.getLines().get(0), null)) {
			@Override
			public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
				if (isRunning()) {
					if (stopped.containsKey(player.getUniqueId())) {
						BGLocale.MSG_BETTINGGAMES_CRASHALREADYSTOPPED.send(player, "{value}", Utils.round(stopped.get(player.getUniqueId())));
						/*} else if (currentValue < 1.0D) {
						BGLocale.MSG_BETTINGGAMES_CRASHCANTSTOPYET.send(player);*/
					} else {
						stopped.put(player.getUniqueId(), currentValue);
						BGLocale.MSG_BETTINGGAMES_CRASHSTOPPED.send(player, "{value}", Utils.round(stopped.get(player.getUniqueId())));
					}
				}
			}
		});
		for (UUID player : getRunningPlayers().keySet()) {
			Player onlinePlayer = Utils.getPlayer(player);
			if (onlinePlayer != null) gameGUI.open(onlinePlayer);
			GCore.inst().getData().getStatistics().add("bettinggames_crash_started_" + getId(), player, 1);
		}
		// start task
		this.runningTask = new BukkitRunnable() {
			private ClickeableItem crashItem = null;

			@Override
			public void run() {
				// decrement
				--animationRemainingTicks;
				--animationRemainingChangeTicks;

				// increment value
				currentValue += step;

				// update item
				if (crashItem != null) gameGUI.removeRegularItem(crashItem);
				gameGUI.setRegularItem(crashItem = new ClickeableItem(new ItemData("item_22", 22, Mat.DIAMOND, 1, "§b§l" + Utils.round(currentValue), null)));

				// crash
				if (currentValue >= crashValue) {
					// players
					for (UUID uuid : getRunningPlayers().keySet()) {
						OfflinePlayer player = Utils.getOfflinePlayer(uuid);
						// stopped
						if (stopped.containsKey(uuid)) {
							Bet bet = getRunningBet(player).multiply(stopped.get(uuid));
							bet.give(player);
							// win
							if (stopped.get(uuid) >= 1d) {
								GCore.inst().getData().getStatistics().add("bettinggames_crash_won_" + getId(), uuid, 1);
								BGLocale.MSG_BETTINGGAMES_CRASHSTOPPEDWON.send(player, "{won}", bet.describe(isBetMoney(), isBetItems()), "{value}", Utils.round(currentValue), "{stopped}", Utils.round(stopped.get(uuid)));
								if (player.isOnline()) {
									getWinSound().play(player.getPlayer());
									BettingGames.inst().getData().getUsers().getElement(player).notifyWithdrawal();
								}
								if (winBroadcastMessage != null) {
									winBroadcastMessage.broadcast("{player}", player.getName(), "{won}", bet.describe(isBetMoney(), isBetItems()));
								}
								if (winCommands != null) {
									for (String command : winCommands) {
										Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", player.getName()));
									}
								}
							}
							// lost
							else {
								BGLocale.MSG_BETTINGGAMES_CRASHSTOPPEDLOST.send(player, "{won}", bet.describe(isBetMoney(), isBetItems()), "{value}", Utils.round(currentValue), "{stopped}", Utils.round(stopped.get(uuid)));
								if (player.isOnline()) {
									getLoseSound().play(player.getPlayer());
									BettingGames.inst().getData().getUsers().getElement(player).notifyWithdrawal();
								}
								if (getLoseCommands() != null) {
									for (String command : getLoseCommands()) {
										Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", player.getName()));
									}
								}
							}
						}
						// lost
						else {
							BGLocale.MSG_BETTINGGAMES_CRASHLOST.send(player, "{value}", Utils.round(currentValue), "{lost}", getRunningBet(player).describe(isBetMoney(), isBetItems()));
							if (player.isOnline()) getLoseSound().play(player.getPlayer());
						}
					}
					// update cooldowns
					List<BGUser> push = new ArrayList<>();
					getRunningPlayers().keySet().forEach(pl -> {
						BGUser user = BGUser.get(pl);
						if (user != null) {
							user.setLastParticipation(GameCrash.this.getId(), System.currentTimeMillis(), false);
						}
					});
					if (!push.isEmpty()) BettingGames.inst().getData().getUsers().pushAsync(push);
					// stop
					stop(false);
					return;
				}

				// animate
				if (animationRemainingTicks <= 0) {
					// sound
					if (getAnimationSound() != null) {
						getAnimationSound().play(Utils.getOnlinePlayersOfUUID(getRunningPlayers().keySet()), 0.5F, 1F);
					}
					// change borders
					BettingUtils.changeBorders(gameGUI, Utils.asList(21, 22, 23, 31));
					// delay
					if (animationRemainingChangeTicks <= 0) {
						animationRemainingChangeTicks = 20;
						animationRemainingTicks = (int) Math.floor(((double) lastAnimationTicks) / 100D * (100D - animationReductionPercentage));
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

	// crash chance
	private static class CrashChance {

		private double chance, min, max;

		public CrashChance(double chance, double min, double max) {
			this.chance = chance;
			this.min = min;
			this.max = max;
		}

	}

}
