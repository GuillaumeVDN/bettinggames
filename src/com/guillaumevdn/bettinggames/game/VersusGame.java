package com.guillaumevdn.bettinggames.game;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.data.BGUser;
import com.guillaumevdn.bettinggames.util.Bet;
import com.guillaumevdn.bettinggames.util.BettingUtils;
import com.guillaumevdn.bettinggames.util.MainAnimationTask;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.messenger.Replacer;
import com.guillaumevdn.gcore.lib.util.Utils;

public abstract class VersusGame extends Game implements Listener {

	// fields and constructor
	private List<String> mainGUIPlayerItemLore = null;

	public VersusGame(GameType type, String id) {
		super(type, id);
	}

	// settings
	@Override
	public String loadSettings(YMLConfiguration config, String path) {
		String error = super.loadSettings(config, path);
		// player item lore
		if (config.contains(path + ".player_item_lore")) {
			this.mainGUIPlayerItemLore = config.getListFormatted(path + ".player_item_lore", Utils.asList("&7Bet : {bet}", "&7Click this player to challenge him"));
		}
		return error;
	}

	// main GUI
	private MainAnimationTask animationTask;

	@Override
	public void initializeMainGUI() {
		// init main GUI
		this.mainGUI = new GUI(BettingGames.inst(), mainGUIName, 54, GUI.SLOTS_0_TO_44, false) {
			@Override
			protected void onUnregister() {
				if (animationTask != null) {
					animationTask.cancel();
				}
			}
		};
		// bet item
		mainGUI.setPersistentItem(new ClickeableItem(BettingGames.inst().getBetItem()) {
			@Override
			public void onClick(final Player bettor, ClickType clickType, GUI gui, int pageIndex) {
				// cooldown
				BGUser user = BGUser.get(bettor);
				if (!user.ensureCanParticipate(VersusGame.this.getId(), getParticipationCooldown(), bettor)) {
					return;
				}
				// take bet
				BettingUtils.takeBet(bettor, VersusGame.this);
			}
		});
		// add return item
		if (BettingGames.inst().getBackItem() != null) {
			mainGUI.setPersistentItem(BettingGames.inst().getBackItem());
		}
		// start animation task
		(this.animationTask = new MainAnimationTask(mainGUI, Utils.asList(BettingGames.inst().getBetItem().getSlot(), BettingGames.inst().getBackItem() != null ? BettingGames.inst().getBetItem().getSlot() : -1)))
		.runTaskTimer(BettingGames.inst(), 4L, 4L);
		animationTask.run();
	}

	@Override
	public void updateMainGUIPlayerItem(final OfflinePlayer betPlayer) {
		// remove old item
		mainGUI.removeRegularItem("player_" + betPlayer.getName());
		// add new item
		final Bet bet = getBet(betPlayer);
		if (!bet.isEmpty()) {
			mainGUI.setRegularItem(new ClickeableItem(GUI.getPlayerHead(-1, betPlayer.getName(), new Replacer("{bet}", bet.describe(isBetMoney(), isBetItems()), "{items_detail}", bet.describeItems()).apply(mainGUIPlayerItemLore))) {
				@Override
				public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					// challenge himself
					if (player.equals(betPlayer)) {
						BGLocale.MSG_BETTINGGAMES_CANTCHALLENGESELF.send(player);
						return;
					}
					// cooldown
					BGUser user = BGUser.get(player);
					if (!user.ensureCanParticipate(VersusGame.this.getId(), getParticipationCooldown(), player)) {
						return;
					}
					// money to take
					BigDecimal moneyToTake = bet.getMoney();
					if (!bet.hasItems(player)) {
						moneyToTake = bet.getValue();
					}
					// don't have enough money
					double balance = GCore.inst().getEconomyHandler().get(player);
					if (new BigDecimal(balance).compareTo(moneyToTake) < 0) {
						GLocale.MSG_GENERIC_NOMONEY.send(player, "{plugin}", BettingGames.inst().getName(), "{balance}", Utils.round(balance), "{money}", Utils.round(bet.getValue()));
						return;
					}
					// take money
					GCore.inst().getEconomyHandler().take(player, moneyToTake);
					// take items
					bet.takeItems(player);
					// refund previous game if had created one
					Bet playerBet = getBet(player);
					if (!playerBet.isEmpty()) {
						playerBet.give(player);
					}
					players.remove(player.getUniqueId());
					updateMainGUIPlayerItem(player);
					players.remove(player.getUniqueId());
					// start game
					start(betPlayer, player);
				}
			});
		}
	}

	// getters
	public GUI getMainGUI() {
		return mainGUI;
	}

	// methods
	public void start(OfflinePlayer offlinePlayer1, OfflinePlayer offlinePlayer2) {
		UUID player1 = offlinePlayer1.getUniqueId(), player2 = offlinePlayer2.getUniqueId();
		Bet bet = players.containsKey(player1) ? getBet(player1) : (players.containsKey(player2) ? getBet(player2) : null);
		if (bet != null) {
			// start game
			GCore.inst().getChatInputs().remove(offlinePlayer1);
			GCore.inst().getChatInputs().remove(offlinePlayer2);
			players.remove(player1);
			players.remove(player2);
			updateMainGUIPlayerItem(offlinePlayer1);
			updateMainGUIPlayerItem(offlinePlayer2);
			players.remove(player1);// TODO : same problem, have to clear it twice because of the above method. do something about this
			players.remove(player2);
			RunningVersusGame running = createGame(offlinePlayer1, offlinePlayer2, bet);
			running.start();
		} else {
			BettingGames.inst().error("Couldn't start " + getType().getId() + " game, unknown player(s)");
		}
	}

	@Override
	public void cancelAll(boolean onDisable) {
		for (RunningVersusGame game : Utils.asList(getRunning())) {
			game.getBet().give(game.getPlayer1());
			game.getBet().give(game.getPlayer2());
			game.stop();
		}
	}

	@Override
	public void cancel(OfflinePlayer player) {
		for (RunningVersusGame game : Utils.asList(getRunning())) {
			if (player.equals(game.player1) || player.equals(game.player2)) {
				game.getBet().give(game.getPlayer1());
				game.getBet().give(game.getPlayer2());
				game.stop();
			}
		}
	}

	@Override
	public boolean allowCommandQuickBet() {
		return true;
	}

	// abstract methods
	public abstract List<? extends RunningVersusGame> getRunning();
	public abstract RunningVersusGame createGame(OfflinePlayer player1, OfflinePlayer player2, Bet bet);

	// running
	public static abstract class RunningVersusGame {

		// fields and constructor
		private VersusGame game;
		private OfflinePlayer player1, player2;
		private Bet bet;
		protected boolean running = false;

		public RunningVersusGame(VersusGame game, OfflinePlayer player1, OfflinePlayer player2, Bet bet) {
			this.game = game;
			this.player1 = player1;
			this.player2 = player2;
			this.bet = bet;
		}

		// getters
		public VersusGame getGame() {
			return game;
		}

		public OfflinePlayer getPlayer1() {
			return player1;
		}

		public OfflinePlayer getPlayer2() {
			return player2;
		}

		public Bet getBet() {
			return bet;
		}

		public boolean isRunning() {
			return running;
		}

		// abstract methods
		public abstract void start();
		public abstract void stop();
	}

}
