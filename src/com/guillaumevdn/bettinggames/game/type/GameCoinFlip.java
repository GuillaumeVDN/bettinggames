package com.guillaumevdn.bettinggames.game.type;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.data.BGUser;
import com.guillaumevdn.bettinggames.game.GameType;
import com.guillaumevdn.bettinggames.game.VersusGame;
import com.guillaumevdn.bettinggames.util.Bet;
import com.guillaumevdn.bettinggames.util.BettingUtils;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;

public class GameCoinFlip extends VersusGame {

	// fields and constructor
	private List<RunningCoinFlip> running = new ArrayList<RunningCoinFlip>();

	public GameCoinFlip(String id) {
		super(GameType.COIN_FLIP, id);
	}

	// settings
	private ItemData item1, item2;
	private ItemData borderItem1, borderItem2;
	private int animationTicks = 2, animationTime = 7;
	private double animationAugmentationPercentage = 15;

	@Override
	public String loadSettings(YMLConfiguration config, String path) {
		String error = super.loadSettings(config, path);
		// item 1
		if (config.contains(path + ".animation_item_1")) {
			this.item1 = config.getItem(path + ".animation_item_1");
			item1.setSlot(22);
		} else {
			if (error == null) error = "missing setting 'animation_item_1'";
		}
		// item 2
		if (config.contains(path + ".animation_item_2")) {
			this.item2 = config.getItem(path + ".animation_item_2");
			item2.setSlot(22);
		} else {
			if (error == null) error = "missing setting 'animation_item_2'";
		}
		// border item 1
		if (config.contains(path + ".animation_border_item_1")) {
			this.borderItem1 = config.getItem(path + ".animation_border_item_1");
			borderItem1.setSlot(-1);
		} else {
			if (error == null) error = "missing setting 'animation_border_item_1'";
		}
		// border item 2
		if (config.contains(path + ".animation_border_item_2")) {
			this.borderItem2 = config.getItem(path + ".animation_border_item_2");
			borderItem2.setSlot(-1);
		} else {
			if (error == null) error = "missing setting 'animation_border_item_2'";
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

	// methods
	@Override
	public List<RunningCoinFlip> getRunning() {
		return running;
	}

	@Override
	public RunningCoinFlip createGame(OfflinePlayer player1, OfflinePlayer player2, Bet bet) {
		return new RunningCoinFlip(this, player1, player2, bet);
	}

	// running
	public static class RunningCoinFlip extends RunningVersusGame {
		// TODO : non-static classes for games

		// fields and constructor
		private GameCoinFlip game;
		private GUI gameGUI;
		private int remainingTicks;
		private int animationRemainingTicks, lastAnimationTicks, animationRemainingChangeTicks;
		private boolean toggle = false;
		private BukkitTask runningTask = null;

		public RunningCoinFlip(GameCoinFlip game, OfflinePlayer player1, OfflinePlayer player2, Bet bet) {
			super(game, player1, player2, bet);
			this.game = (GameCoinFlip) getGame();
		}

		// methods
		@Override
		public void start() {
			// already started
			if (isRunning()) {
				return;
			}
			game.running.add(this);
			running = true;
			// reset
			remainingTicks = game.animationTicks * 20;
			animationRemainingChangeTicks = 20;
			animationRemainingTicks = lastAnimationTicks = game.animationTicks;
			animationRemainingTicks = 0;
			// stats
			GCore.inst().getData().getStatistics().add("bettinggames_coinflip_started_" + game.getId(), getPlayer1().getUniqueId(), 1);
			GCore.inst().getData().getStatistics().add("bettinggames_coinflip_started_" + game.getId(), getPlayer2().getUniqueId(), 1);
			// create GUI and open it
			this.gameGUI = new GUI(BettingGames.inst(), game.getGuiName(), 45, GUI.SLOTS_0_TO_44, false);
			gameGUI.createPage();
			gameGUI.setRegularItem(new ClickeableItem(new ItemData("item_21", 21, Mat.NETHER_STAR, 1, " ", null)));
			gameGUI.setRegularItem(new ClickeableItem(new ItemData("item_23", 23, Mat.NETHER_STAR, 1, " ", null)));
			gameGUI.open(getPlayer1().getPlayer());
			gameGUI.open(getPlayer2().getPlayer());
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
						// get winner and looser
						OfflinePlayer winner = Utils.RANDOM.nextBoolean() ? getPlayer1() : getPlayer2();
						OfflinePlayer looser = winner.equals(getPlayer1()) ? getPlayer2() : getPlayer1();
						// winner
						Bet bet = getBet().multiply(2D);
						bet.give(winner);
						BGLocale.MSG_BETTINGGAMES_COINFLIPWON.send(winner, "{won}", getBet().describe(game.isBetMoney(), game.isBetItems()), "{player}", looser.getName());
						if (winner.isOnline()) {
							game.getWinSound().play(winner.getPlayer());
							BettingGames.inst().getData().getUsers().getElement(winner).notifyWithdrawal();
							GCore.inst().getData().getStatistics().add("bettinggames_coinflip_won_" + game.getId(), winner.getUniqueId(), 1);
						}
						if (game.winBroadcastMessage != null) {
							game.winBroadcastMessage.broadcast("{player}", winner.getName(), "{won}", getBet().describe(game.isBetMoney(), game.isBetItems()));
						}
						if (game.winCommands != null) {
							for (String command : game.winCommands) {
								Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", winner.getName()));
							}
						}
						// looser
						BGLocale.MSG_BETTINGGAMES_COINFLIPLOST.send(looser, "{lost}", getBet().describe(game.isBetMoney(), game.isBetItems()), "{player}", winner.getName());
						if (looser.isOnline()) game.getLoseSound().play(looser.getPlayer());
						if (game.getLoseCommands() != null) {
							for (String command : game.getLoseCommands()) {
								Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", looser.getName()));
							}
						}
						// update cooldowns
						List<BGUser> push = new ArrayList<>();
						for (OfflinePlayer pl : Utils.asList(winner, looser)) {
							BGUser user = BGUser.get(pl);
							if (user != null) {
								user.setLastParticipation(game.getId(), System.currentTimeMillis(), false);
							}
						}
						if (!push.isEmpty()) BettingGames.inst().getData().getUsers().pushAsync(push);
						// change item and borders
						gameGUI.removeRegularItem(22, true);
						gameGUI.setRegularItem(new ClickeableItem(GUI.getPlayerHead(22, winner.getName(), null)));
						BettingUtils.changeBorders(gameGUI, new ItemData("player", (toggle ? game.borderItem1 : game.borderItem2).getItemStack("{player}", (toggle ? getPlayer1() : getPlayer2()).getName())), Utils.asList(21, 22, 23));
						// stop
						stop();
						return;
					}

					// animate
					if (animationRemainingTicks <= 0) {
						// toggle
						toggle = !toggle;
						// sound
						if (game.getAnimationSound() != null) {
							game.getAnimationSound().play(getPlayer1().getPlayer());
							game.getAnimationSound().play(getPlayer2().getPlayer());
						}
						// change item and borders
						gameGUI.removeRegularItem(22, true);
						gameGUI.setRegularItem(new ClickeableItem(new ItemData("player", 22, (toggle ? game.item1 : game.item2).getItemStack("{player}", (toggle ? getPlayer1() : getPlayer2()).getName()))));
						BettingUtils.changeBorders(gameGUI, new ItemData("player", (toggle ? game.borderItem1 : game.borderItem2).getItemStack("{player}", (toggle ? getPlayer1() : getPlayer2()).getName())), Utils.asList(21, 22, 23));
						// delay
						if (animationRemainingChangeTicks <= 0) {
							animationRemainingChangeTicks = 20;
							animationRemainingTicks = (int) Math.ceil(((double) lastAnimationTicks) / 100D * (100D + game.animationAugmentationPercentage));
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
		public void stop() {
			// not started
			if (!isRunning()) {
				return;
			}
			// unregister GUI in 1.5 seconds
			new BukkitRunnable() {
				@Override
				public void run() {
					gameGUI.unregister();
				}
			}.runTaskLater(BettingGames.inst(), 30L);
			// unregister game
			game.running.remove(this);
			runningTask.cancel();
		}
	}

}
