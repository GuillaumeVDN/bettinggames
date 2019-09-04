package com.guillaumevdn.bettinggames.game;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.data.BGUser;
import com.guillaumevdn.bettinggames.util.Bet;
import com.guillaumevdn.bettinggames.util.BettingUtils;
import com.guillaumevdn.bettinggames.util.MainAnimationTask;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.messenger.Replacer;
import com.guillaumevdn.gcore.lib.util.Utils;

public abstract class DrawGame extends Game implements Listener {

	// fields and constructor
	private BukkitTask drawTask = null;
	private int minPlayersToDraw = 2, remainingDrawTime = 30, drawDelay = 30;
	protected List<String> mainGUIPlayerItemLore = null;
	protected BukkitTask runningTask = null;
	private Map<UUID, Map<String, Bet>> runningPlayers = new HashMap<UUID, Map<String, Bet>>();

	public DrawGame(GameType type, String id) {
		super(type, id);
	}

	public BukkitTask getDrawTask() {
		return drawTask;
	}

	// settings
	@Override
	public String loadSettings(YMLConfiguration config, String path) {
		String error = super.loadSettings(config, path);
		// player item lore
		if (config.contains(path + ".player_item_lore")) {
			this.mainGUIPlayerItemLore = config.getListFormatted(path + ".player_item_lore", Utils.asList("&7Bet : {bet}"));
		}
		// draw delay
		this.drawDelay = config.getInt(path + ".draw_delay", 30);
		if (drawDelay < 10) { if (error == null) error = "draw delay must be at least 10"; }
		else this.remainingDrawTime = drawDelay;
		// min players to draw
		this.minPlayersToDraw = config.getInt(path + ".min_players_to_draw", 1);
		if (minPlayersToDraw < 1) if (error == null) error = "min players to draw must be at least 1";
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
		mainGUI.setPersistentItem(new ClickeableItem(BettingGames.inst().getBetItem()) {
			@Override
			public void onClick(final Player player, ClickType clickType, GUI gui, int pageIndex) {
				// cooldown
				BGUser user = BGUser.get(player);
				if (!user.ensureCanParticipate(DrawGame.this.getId(), getParticipationCooldown(), player)) {
					return;
				}
				// take bet
				takeBet(player);
			}
		});
		// add return item
		if (BettingGames.inst().getBackItem() != null) {
			mainGUI.setPersistentItem(BettingGames.inst().getBackItem());
		}
		// start animation task
		(this.animationTask = new MainAnimationTask(mainGUI, Utils.asList(BettingGames.inst().getBetItem().getSlot(), BettingGames.inst().getBackItem() != null ? BettingGames.inst().getBetItem().getSlot() : -1,
				BettingGames.inst().getBetItemDraw().getSlot())))
		.runTaskTimer(BettingGames.inst(), 4L, 4L);
		// start draw task
		this.drawTask = new BukkitRunnable() {
			private boolean drawingItem = false;
			@Override
			public void run() {
				// running
				if (isRunning()) return;
				// get ok players
				int ok = 0;
				for (UUID pl : getPlayers().keySet()) {
					Map<String, Bet> bets = getBets(pl);
					if (!bets.isEmpty()) {
						for (Bet bet : bets.values())  {
							if (!bet.isEmpty()) {
								ok++;
								break;
							}
						}
					}
				}
				// draw
				if (remainingDrawTime == 0) {
					if (ok >= DrawGame.this.minPlayersToDraw) {
						// start
						remainingDrawTime = drawDelay;
						start();
						// update gui
						Bet bet = new Bet();
						for (UUID player : getRunningPlayers().keySet()) {
							for (Bet playerBet : getRunningBets(player).values()) {
								bet.add(playerBet);
							}
						}
						mainGUI.removePersistentItem(BettingGames.inst().getBetItemDraw().getSlot());
						mainGUI.setPersistentItem(new ClickeableItem(new ItemData(BettingGames.inst().getBetItemDrawing().getId(), BettingGames.inst().getBetItemDrawing().getSlot(), BettingGames.inst().getBetItemDrawing().getItemStack("{players}", ok, "{bet}", bet.describe(isBetMoney(), isBetItems())))));
						drawingItem = true;
						return;
					}
				}
				// decrease draw time
				else {
					--remainingDrawTime;
				}
				// update draw item
				Bet bet = new Bet();
				for (UUID player : getPlayers().keySet()) {
					for (Bet playerBet : getBets(player).values()) {
						bet.add(playerBet);
					}
				}
				mainGUI.removePersistentItem(drawingItem ? BettingGames.inst().getBetItemDrawing().getSlot() : BettingGames.inst().getBetItemDraw().getSlot());
				mainGUI.setPersistentItem(new ClickeableItem(new ItemData(BettingGames.inst().getBetItemDraw().getId(), BettingGames.inst().getBetItemDraw().getSlot(), BettingGames.inst().getBetItemDraw().getItemStack("{players}", ok, "{min_players}", DrawGame.this.minPlayersToDraw, "{time}", Utils.formatDurationSeconds(remainingDrawTime), "{bet}", bet.describe(isBetMoney(), isBetItems())))));
				if (drawingItem) drawingItem = false;
			}
		}.runTaskTimer(BettingGames.inst(), 20L, 20L);
	}

	protected void takeBet(Player player) {
		BettingUtils.takeBet(player, DrawGame.this);
	}

	@Override
	public void updateMainGUIPlayerItem(OfflinePlayer betPlayer) {
		// remove old item
		mainGUI.removeRegularItem("player_" + betPlayer.getName());
		// add new item
		Bet bet = getBet(betPlayer);
		if (!bet.isEmpty()) {
			mainGUI.setRegularItem(new ClickeableItem(GUI.getPlayerHead(-1, betPlayer.getName(), new Replacer("{bet}", bet.describe(isBetMoney(), isBetItems()), "{items_detail}", bet.describeItems()).apply(mainGUIPlayerItemLore))));
		}
	}

	@Override
	public boolean allowCommandQuickBet() {
		return true;
	}

	// getters
	public int getMinPlayersToDraw() {
		return minPlayersToDraw;
	}

	public Map<UUID, Map<String, Bet>> getRunningPlayers() {
		return runningPlayers;
	}

	public Bet getRunningBet(OfflinePlayer player) {
		return getRunningBet(player, "bet");
	}

	public Bet getRunningBet(UUID player) {
		return getRunningBet(player, "bet");
	}

	public Bet getRunningBet(OfflinePlayer player, String betId) {
		return getRunningBet(player.getUniqueId(), betId);
	}

	public Bet getRunningBet(UUID player, String betId) {
		Map<String, Bet> bets = getRunningBets(player);
		if (!bets.containsKey(betId)) {
			bets.put(betId, new Bet());
		}
		return bets.get(betId);
	}

	public Map<String, Bet> getRunningBets(OfflinePlayer player) {
		return getRunningBets(player);
	}

	public Map<String, Bet> getRunningBets(UUID player) {
		if (!runningPlayers.containsKey(player)) {
			runningPlayers.put(player, new HashMap<String, Bet>());
		}
		return runningPlayers.get(player);
	}

	public void clearRunningPlayers() {
		runningPlayers.clear();
	}

	public boolean isRunning() {
		return runningTask != null;
	}

	// cancel all
	@Override
	public void cancelAll(boolean onDisable) {
		for (UUID player : getRunningPlayers().keySet()) {
			for (Bet bet : getRunningBets(player).values()) {
				bet.give(Utils.getOfflinePlayer(player));
			}
		}
		stop(onDisable);
	}

	@Override
	public void cancel(OfflinePlayer player) {
		Bet bet = getBet(player);
		if (!bet.isEmpty()) {
			bet.give(player);
			players.remove(player.getUniqueId());
			updateMainGUIPlayerItem(player);
		}
	}

	// abstract methods
	public void start() {
		// already running
		if (isRunning()) {
			return;
		}
		// players
		runningPlayers.clear();
		players.forEach((player, bets) -> {
			if (!bets.isEmpty()) {
				for (Bet bet : bets.values()) {
					if (!bet.isEmpty()) {
						runningPlayers.put(player, bets);
						return;
					}
				}
			}
		});
		List<UUID> pls = Utils.asList(players.keySet());
		players.clear();
		for (UUID pl : pls) {
			OfflinePlayer opl = Utils.getOfflinePlayer(pl);
			GCore.inst().getChatInputs().remove(opl);
			updateMainGUIPlayerItem(opl);
		}
		players.clear();// re-clear it another time because updateMainGUIPlayerItem fills it (getBets() create an empty bet in the list). TODO : change this because it's trash
	}

	public abstract void stop(boolean onDisable);

}
