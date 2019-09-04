package com.guillaumevdn.bettinggames.game.type;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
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
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.util.Utils;

public class GameRPS extends VersusGame {

	// constructor
	public GameRPS(String id) {
		super(GameType.ROCK_PAPER_SCISSORS, id);
	}

	// settings
	private int rounds, maxAnswerDelay;
	private Mat bgNeutral, bgLosing, bgWinning;
	private List<RunningRPS> running = new ArrayList<RunningRPS>();

	@Override
	public String loadSettings(YMLConfiguration config, String path) {
		String error = super.loadSettings(config, path);
		// rounds
		this.rounds = config.getInt(path + ".rounds", 1);
		if (rounds < 1) error = "rounds must be at least 1";
		if (rounds % 2 == 0) if (error == null) error = "rounds cannot be a multiple of 2";
		// max answer delay
		this.maxAnswerDelay = config.getInt(path + ".max_answer_delay", 20);
		if (maxAnswerDelay < 5) if (error == null) error = "max answer delay must be at least 5";
		// background neutral
		if (config.contains(path + ".background_item_neutral")) {
			bgNeutral = config.getMat(path + ".background_item_neutral", 0, Mat.BEDROCK);
			if (bgNeutral == null) if (error == null) error = "couldn't find item type '" + config.getString(path + ".background_item_neutral", null) + "'";
		} else {
			if (error == null) error = "missing setting 'background_item_neutral'";
		}
		// background losing
		if (config.contains(path + ".background_item_losing")) {
			bgLosing = config.getMat(path + ".background_item_losing", 0, Mat.BEDROCK);
			if (bgLosing == null) if (error == null) error = "couldn't find item type '" + config.getString(path + ".background_item_losing", null) + "'";
		} else {
			if (error == null) error = "missing setting 'background_item_losing'";
		}
		// background winning
		if (config.contains(path + ".background_item_winning")) {
			bgWinning = config.getMat(path + ".background_item_winning", 0, Mat.BEDROCK);
			if (bgWinning == null) if (error == null) error = "couldn't find item type '" + config.getString(path + ".background_item_winning", null) + "'";
		} else {
			if (error == null) error = "missing setting 'background_item_winning'";
		}
		return error;
	}

	// methods
	@Override
	public List<RunningRPS> getRunning() {
		return running;
	}

	@Override
	public RunningRPS createGame(OfflinePlayer player1, OfflinePlayer player2, Bet bet) {
		return new RunningRPS(this, player1, player2, bet);
	}

	// running
	public static class RunningRPS extends RunningVersusGame {

		// fields and constructor
		private GameRPS game;
		private int remainingAnswerTime;
		private int round;
		private PlayerStatus status1, status2;
		private BukkitTask runningTask = null;
		private List<GUI> guis = new ArrayList<GUI>();

		public RunningRPS(GameRPS game, OfflinePlayer player1, OfflinePlayer player2, Bet bet) {
			super(game, player1, player2, bet);
			this.game = (GameRPS) getGame();
		}

		// methods
		public PlayerStatus getStatus(OfflinePlayer player) {
			return player.equals(getPlayer1()) ? status1 : (player.equals(getPlayer2()) ? status2 : null);
		}

		@Override
		public void start() {
			// already started
			if (isRunning()) {
				return;
			}
			game.running.add(this);
			running = true;
			// reset
			remainingAnswerTime = game.maxAnswerDelay;
			round = 1;
			status1 = new PlayerStatus(getPlayer1());
			status2 = new PlayerStatus(getPlayer2());
			// stats
			GCore.inst().getData().getStatistics().add("bettinggames_rockpaperscissors_started_" + game.getId(), getPlayer1().getUniqueId(), 1);
			GCore.inst().getData().getStatistics().add("bettinggames_rockpaperscissors_started_" + game.getId(), getPlayer2().getUniqueId(), 1);
			// create GUI and open it
			GUI gameGUI = getGameGUI(game.bgNeutral);
			gameGUI.open(getPlayer1().getPlayer());
			gameGUI.open(getPlayer2().getPlayer());
			// notify round start
			//BGLocale.MSG_BETTINGGAMES_RPSNEWROUND.send(Utils.asList(getPlayer1(), getPlayer2()), "{round}", round);
			// start task
			this.runningTask = new BukkitRunnable() {
				@Override
				public void run() {
					// cancel time
					if (--remainingAnswerTime == 0) {
						// eventually add a win to the player who didn't click
						BGLocale.MSG_BETTINGGAMES_RPSCANCELTIME.send(Utils.asList(getPlayer1(), getPlayer2()));
						if (status1.awaiting && !status2.awaiting) {
							++status2.wins;
						} else if (status2.awaiting && !status1.awaiting) {
							++status1.wins;
						}
						// end game
						end();
						return;
					}
				}
			}.runTaskTimer(BettingGames.inst(), 0L, 20L);
		}

		public GUI getGameGUI(Mat bgMat) {
			GUI gameGUI = new GUI(BettingGames.inst(), game.getGuiName(), 27, GUI.SLOTS_0_TO_26, true) {
				@Override
				protected boolean onClose(List<Player> players, int pageIndex) {
					for (Player player : players) {
						PlayerStatus status = getStatus(player);
						if (status != null && status.isAwaiting()) {
							return true;
						}
					}
					return false;
				}
				@Override
				protected void onUnregister() {
					guis.remove(this);
				}
			};
			guis.add(gameGUI);
			final List<Integer> choicesSlots = new ArrayList<Integer>();
			for (final Choice choice : Choice.values()) {
				choicesSlots.add(choice.getItem().getSlot());
				gameGUI.setRegularItem(new ClickeableItem(choice.getItem()) {
					@Override
					public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
						PlayerStatus playerStatus = getStatus(player);
						if (playerStatus != null && playerStatus.isAwaiting()) {
							playerStatus.getChoices().add(choice);
							playerStatus.setAwaiting(false);
							BGLocale.MSG_BETTINGGAMES_RPSCHOOSE.send(player, "{choice}", choice.getName());
							// close inv
							player.closeInventory();
							// return if everyone isn't over
							if (status1.isAwaiting() || status2.isAwaiting()) {
								return;
							}
							// equals
							if (status1.getLastChoice().equals(status2.getLastChoice())) {
								BGLocale.MSG_BETTINGGAMES_RPSDEUCE.send(Utils.asList(getPlayer1(), getPlayer2()), "{choice}", choice.getName());
								status1.getChoices().remove(status1.getChoices().size() - 1);
								status2.getChoices().remove(status2.getChoices().size() - 1);
								getGameGUI(status1.wins > status2.wins ? game.bgWinning : (status1.wins < status2.wins ? game.bgLosing : game.bgNeutral)).open(status1.getPlayer().getPlayer());
								getGameGUI(status2.wins > status1.wins ? game.bgWinning : (status2.wins < status1.wins ? game.bgLosing : game.bgNeutral)).open(status2.getPlayer().getPlayer());
								remainingAnswerTime = game.maxAnswerDelay;
								status1.setAwaiting(true);
								status2.setAwaiting(true);
								return;
							}
							// get winner and looser
							PlayerStatus winner = status1.getLastChoice().beats(status2.getLastChoice()) ? status1 : status2;
							PlayerStatus looser = winner.equals(status1) ? status2 : status1;
							winner.addWin();
							// stop the game if somebodu obviously won
							if (status1.wins != status2.wins && ((double) status1.wins) / ((double) game.rounds) > 0.5D || ((double) status2.wins) / ((double) game.rounds) > 0.5D) {
								end();
								return;
							}
							// winner round
							BGLocale.MSG_BETTINGGAMES_RPSROUNDWON.send(winner.getPlayer(), "{player}", looser.getPlayer().getName(), "{round}", round, "{winnerchoice}", winner.getLastChoice().getName(), "{looserchoice}", looser.getLastChoice().getName());
							if (winner.getPlayer().isOnline()) game.getWinSound().play(winner.getPlayer().getPlayer());
							// looser round
							BGLocale.MSG_BETTINGGAMES_RPSROUNDLOST.send(looser.getPlayer(), "{player}", winner.getPlayer().getName(), "{round}", round, "{winnerchoice}", winner.getLastChoice().getName(), "{looserchoice}", looser.getLastChoice().getName());
							if (looser.getPlayer().isOnline()) game.getLoseSound().play(looser.getPlayer().getPlayer());
							// new round
							if (round + 1 <= game.rounds) {
								++round;
								//BGLocale.MSG_BETTINGGAMES_RPSNEWROUND.send(Utils.asList(getPlayer1(), getPlayer2()), "{round}", round);
								getGameGUI(status1.wins > status2.wins ? game.bgWinning : (status1.wins < status2.wins ? game.bgLosing : game.bgNeutral)).open(status1.getPlayer().getPlayer());
								getGameGUI(status2.wins > status1.wins ? game.bgWinning : (status2.wins < status1.wins ? game.bgLosing : game.bgNeutral)).open(status2.getPlayer().getPlayer());
								remainingAnswerTime = game.maxAnswerDelay;
								status1.setAwaiting(true);
								status2.setAwaiting(true);
							}
							// game end
							else {
								end();
							}
						}
					}
				});
			}
			BettingUtils.changeBorders(gameGUI, bgMat, choicesSlots);
			return gameGUI;
		}

		private void end() {
			// get winner and looser
			int count1 = 0, count2 = 0;
			for (int i = 0; i < status1.getChoices().size(); i++) {
				if (i >= status1.getChoices().size() && i < status2.getChoices().size()) count2++;
				else if (i >= status2.getChoices().size() && i < status1.getChoices().size()) count1++;
				else if (status1.getChoices().get(i).beats(status2.getChoices().get(i))) count1++;
				else count2++;
			}
			PlayerStatus winner = count1 > count2 ? status1 : status2;
			PlayerStatus looser = winner.equals(status1) ? status2 : status1;
			int winnerCount = count1 > count2 ? count1 : count2, looserCount = count1 < count2 ? count1 : count2;
			// winner
			Bet bet = getBet().multiply(2D);
			bet.give(winner.getPlayer());
			GCore.inst().getData().getStatistics().add("bettinggames_rockpaperscissors_won_" + game.getId(), winner.getPlayer().getUniqueId(), 1);
			BGLocale.MSG_BETTINGGAMES_RPSWON.send(winner.getPlayer(), "{won}", bet.describe(game.isBetMoney(), game.isBetItems()), "{player}", looser.getPlayer().getName(), "{round}", round, "{score}", winnerCount + "/" + looserCount);
			if (winner.getPlayer().isOnline()) {
				game.getWinSound().play(winner.getPlayer().getPlayer());
				BettingGames.inst().getData().getUsers().getElement(winner.getPlayer()).notifyWithdrawal();
			}
			if (game.winBroadcastMessage != null) {
				game.winBroadcastMessage.broadcast("{player}", winner.getPlayer().getName(), "{won}", getBet().describe(game.isBetMoney(), game.isBetItems()));
			}
			if (game.winCommands != null) {
				for (String command : game.winCommands) {
					Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", winner.getPlayer().getName()));
				}
			}
			// looser
			BGLocale.MSG_BETTINGGAMES_RPSLOST.send(looser.getPlayer(), "{lost}", getBet().describe(game.isBetMoney(), game.isBetItems()), "{player}", winner.getPlayer().getName(), "{round}", round, "{score}", winnerCount + "/" + looserCount);
			if (looser.getPlayer().isOnline()) game.getLoseSound().play(looser.getPlayer().getPlayer());
			if (game.getLoseCommands() != null) {
				for (String command : game.getLoseCommands()) {
					Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", looser.getPlayer().getName()));
				}
			}
			// update cooldowns
			List<BGUser> push = new ArrayList<>();
			Utils.asList(winner, looser).forEach(pl -> {
				BGUser user = BGUser.get(pl);
				if (user != null) {
					user.setLastParticipation(game.getId(), System.currentTimeMillis(), false);
				}
			});
			if (!push.isEmpty()) BettingGames.inst().getData().getUsers().pushAsync(push);
			// stop
			stop();
		}

		@Override
		public void stop() {
			// not started
			if (!isRunning()) {
				return;
			}
			// unregister game
			for (GUI gui : Utils.asList(guis)) {
				gui.unregister();
			}
			game.running.remove(this);
			runningTask.cancel();
		}

		// player status
		public static class PlayerStatus {

			// fields and constructor
			private OfflinePlayer player;
			private List<Choice> choices = new ArrayList<Choice>();
			private int wins = 0;
			private boolean awaiting = true;

			public PlayerStatus(OfflinePlayer player) {
				this.player = player;
			}

			// getters
			public OfflinePlayer getPlayer() {
				return player;
			}

			public List<Choice> getChoices() {
				return choices;
			}

			public Choice getLastChoice() {
				return choices.isEmpty() ? null : choices.get(choices.size() - 1);
			}

			public int getWins() {
				return wins;
			}

			public void addWin() {
				wins++;
			}

			public boolean isAwaiting() {
				return awaiting;
			}

			public void setAwaiting(boolean awaiting) {
				this.awaiting = awaiting;
			}

		}
	}

	// choice
	public static enum Choice {

		// values
		ROCK("rock", 11, Mat.COBBLESTONE),
		PAPER("paper", 13, Mat.PAPER),
		SCISSORS("scissors", 15, Mat.SHEARS);

		// fields and constructor
		private String id;
		private String name;
		private ItemData item;

		private Choice(String id, int slot, Mat type) {
			this.id = id;
			Text text = Text.valueOf("MISC_BETTINGGAMES_RPS" + id);
			this.name = text == null ? id : text.getLine();
			this.item = new ItemData("choice_" + id, slot, type, 1, "§6" + Utils.capitalizeFirstLetter(name), null);
		}

		// getters
		public String getId() {
			return id;
		}

		public ItemData getItem() {
			return item;
		}

		public String getName() {
			return name;
		}

		// methods
		public boolean beats(Choice other) {
			return beats.get(this).equals(other);
		}

		// static fields and constructor
		private static Map<Choice, Choice> beats = new HashMap<Choice, Choice>();

		static {
			beats.put(ROCK, SCISSORS);
			beats.put(SCISSORS, PAPER);
			beats.put(PAPER, ROCK);
		}

	}

}
