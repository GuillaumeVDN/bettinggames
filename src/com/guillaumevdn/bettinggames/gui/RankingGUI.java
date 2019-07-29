package com.guillaumevdn.bettinggames.gui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.game.GameType;
import com.guillaumevdn.bettinggames.util.MainAnimationTask;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.util.Utils;

public class RankingGUI extends GUI {

	// fields and constructor
	private MainAnimationTask animationTask;
	private int whoPageIndex = -1;

	public RankingGUI(final Player who, final List<GameType> gameTypes, int limit, String nameReplacer) {
		super(BettingGames.inst(), Utils.capitalizeFirstLetter(BGLocale.GUI_BETTINGGAMES_RANKINGNAME.getLine("{name}", nameReplacer)), 54, GUI.SLOTS_0_TO_53);

		// animation task, and initialize it once
		(this.animationTask = new MainAnimationTask(this, BettingGames.inst().getBackItem() == null ? Utils.asList(BettingGames.inst().getRankingSelfPageItem().getSlot())
				: Utils.asList(BettingGames.inst().getRankingSelfPageItem().getSlot(), BettingGames.inst().getBackItem() != null ? BettingGames.inst().getBetItem().getSlot() : -1))).runTaskTimer(BettingGames.inst(), 4L, 4L);
		animationTask.run();

		// get stats
		final Map<UUID, PlayerData> players = new HashMap<UUID, PlayerData>();
		final Set<String> allStats = GCore.inst().getData().getStatistics().getAll();
		for (GameType gameType : gameTypes) {
			String statPrefix = "bettinggames_" + gameType.toString().replace("_", "").toLowerCase();
			for (String stat : allStats) {
				// stat type (won / started)
				String type = stat.startsWith(statPrefix + "_won") ? "WON" : (stat.startsWith(statPrefix + "_started") ? "STARTED" : null);
				if (type != null) {
					// get users and add
					Map<String, Integer> stats = GCore.inst().getData().getStatistics().getAll(stat);
					for (String pcUserRaw : stats.keySet()) {
						UserInfo pcUser = UserInfo.fromString(pcUserRaw);
						if (pcUser.isCurrentProfile()) {
							PlayerData playerData = players.get(pcUser.getUniqueId());
							if (playerData == null) {
								players.put(pcUser.getUniqueId(), playerData = new PlayerData());
							}
							if (type.equals("WON")) {
								playerData.addWon(gameType, stats.get(pcUserRaw));
							} else if (type.equals("STARTED")) {
								playerData.addStarted(gameType, stats.get(pcUserRaw));
							}
						}
					}
				}
			}
		}

		// add self
		if (!players.containsKey(who.getUniqueId())) {
			for (GameType gameType : gameTypes) {
				String statPrefix = "bettinggames_" + gameType.toString().replace("_", "").toLowerCase();
				for (String stat : allStats) {
					// stat type (won / started)
					String type = stat.startsWith(statPrefix + "_won") ? "WON" : (stat.startsWith(statPrefix + "_started") ? "STARTED" : null);
					if (type != null) {
						// has value
						int value = GCore.inst().getData().getStatistics().get(stat, who.getUniqueId());
						if (value > 0) {
							// add
							PlayerData playerData = players.get(who.getUniqueId());
							if (playerData == null) {
								players.put(who.getUniqueId(), playerData = new PlayerData());
							}
							if (type.equals("WON")) {
								playerData.addWon(gameType, value);
							} else if (type.equals("STARTEd")) {
								playerData.addStarted(gameType, value);
							}
						}
					}
				}
			}
		}

		// calculate rankings
		List<UUID> top = Utils.asSortedList(players.keySet(), new Comparator<UUID>() {
			@Override
			public int compare(UUID o1, UUID o2) {
				return -Integer.compare(players.get(o1).getTotalWon(), players.get(o2).getTotalWon());
			}
		});

		final Map<UUID, Integer> rankings = new HashMap<UUID, Integer>();
		int whoRanking = -1;
		int i = 0;
		for (UUID uuid : top) {
			rankings.put(uuid, ++i);
			if (uuid.equals(who.getUniqueId())) {
				whoRanking = i;
			}
		}

		// add return item
		if (BettingGames.inst().getBackItem() != null) {
			setPersistentItem(BettingGames.inst().getBackItem());
		}

		// add who page item
		if (BettingGames.inst().getRankingSelfPageItem() != null) {
			setPersistentItem(new ClickeableItem(new ItemData(BettingGames.inst().getRankingSelfPageItem().getId(), BettingGames.inst().getRankingSelfPageItem().getSlot(),
					BettingGames.inst().getRankingSelfPageItem().getItemStack("{ranking}", whoRanking == -1 ? "/" : whoRanking))) {
				@Override
				public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					if (whoPageIndex != -1 && pageIndex != whoPageIndex) {
						open(player, whoPageIndex);
					}
					return true;
				}
			});
		}

		// add icons
		if (limit < 0) limit = Integer.MAX_VALUE;
		i = 0;
		for (final UUID playerUUID : top) {
			if (++i > limit) break;
			final OfflinePlayer player = Utils.getOfflinePlayer(playerUUID);
			if (player == null || player.getName() == null || player.getName().equals("null")) continue;
			PlayerData playerData = players.get(playerUUID);
			final List<String> pointsDetail = new ArrayList<String>(), lorePointsDetail = new ArrayList<String>();
			for (GameType gameType : Utils.asSortedList(gameTypes, gameTypeComparator)) {
				int won = playerData.getWon(gameType), started = playerData.getStarted(gameType);
				if (started > 0) {
					String winRate = Utils.round(((double) won) / ((double) started) * 100D);
					pointsDetail.add(BGLocale.MISC_BETTINGGAMES_PLAYERPROFILEDETAIL.getLine("{name}", gameType.getName(), "{ranking}", rankings.get(playerUUID),
							"{won}", won, "{started}", started, "{won_plural}", Utils.getPlural(won), "{started_plural}", Utils.getPlural(started), "{win_rate}", winRate));
					lorePointsDetail.add(BGLocale.GUI_BETTINGGAMES_RANKINGPLAYERLOREDETAIL.getLine("{name}", gameType.getName(), "{ranking}", rankings.get(playerUUID),
							"{won}", won, "{started}", started, "{won_plural}", Utils.getPlural(won), "{started_plural}", Utils.getPlural(started), "{win_rate}", winRate));
				}
			}
			ClickeableItem item = new ClickeableItem(GUI.getPlayerHead(-1, "player_" + player.getName(), playerUUID.equals(who.getUniqueId()) ? "§6§l" : "§6", player.getName(), BGLocale.GUI_BETTINGGAMES_RANKINGPLAYERLORE.getLines("{ranking}", rankings.get(playerUUID), "{points}", players.get(playerUUID).getTotalWon(), "{detailed_points}", lorePointsDetail))) {
				@Override
				public boolean onClick(Player clicker, ClickType clickType, GUI gui, int pageIndex) {
					BGLocale.MISC_BETTINGGAMES_PLAYERPROFILE.send(clicker, "{player}", player.getName(), "{ranking}", rankings.get(playerUUID), "{total_points}", players.get(playerUUID).getTotalWon(), "{detailed_points}", pointsDetail);
					clicker.closeInventory();
					return true;
				}
			};
			setRegularItem(item);
			if (playerUUID.equals(who.getUniqueId())) {
				whoPageIndex = item.getPageIndex();
			}
		}
	}

	@Override
	protected void onUnregister() {
		animationTask.cancel();
	}

	public static final Comparator<GameType> gameTypeComparator = new Comparator<GameType>() {
		@Override
		public int compare(GameType o1, GameType o2) {
			return String.CASE_INSENSITIVE_ORDER.compare(o1.getId(), o2.getId());
		}
	};

	public static class PlayerData {

		private Map<GameType, Integer> started = new HashMap<GameType, Integer>();
		private Map<GameType, Integer> won = new HashMap<GameType, Integer>();

		public PlayerData() {
		}

		public int getStarted(GameType gameType) {
			return started.containsKey(gameType) ? started.get(gameType) : 0;
		}

		public int getWon(GameType gameType) {
			return won.containsKey(gameType) ? won.get(gameType) : 0;
		}

		public int getTotalWon() {
			int total = 0;
			for (int i : won.values()) total += i;
			return total;
		}

		public void addStarted(GameType type, int delta) {
			started.put(type, (started.containsKey(type) ? started.get(type) : 0) + delta);
		}

		public void addWon(GameType type, int delta) {
			won.put(type, (won.containsKey(type) ? won.get(type) : 0) + delta);
		}

	}

}
