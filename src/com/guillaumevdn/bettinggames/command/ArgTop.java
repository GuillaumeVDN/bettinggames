package com.guillaumevdn.bettinggames.command;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BGPerm;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.game.GameType;
import com.guillaumevdn.bettinggames.gui.RankingGUI;
import com.guillaumevdn.bettinggames.gui.RankingGUI.PlayerData;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ArgTop extends CommandArgument {

	// constructor
	private static final Param paramLimit = new Param(Utils.asList("limit", "l"), "count", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", null, false, false);

	public ArgTop() {
		super(BettingGames.inst(), Utils.asList("top", "ranking", "rank"), "see the players ranking", BGPerm.BETTINGGAMES_COMMAND_TOP, true, paramLimit, paramPlayer);
	}

	// methods
	@Override
	public void perform(final CommandCall call) {
		// specific player
		if (paramPlayer.has(call)) {
			final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
			if (target != null) {
				new BukkitRunnable() {
					@Override
					public void run() {
						Player sender = call.getSenderAsPlayer();
						// get stats
						final Map<UUID, PlayerData> players = new HashMap<UUID, PlayerData>();
						final Set<String> allStats = GCore.inst().getData().getStatistics().getAll();
						for (GameType gameType : GameType.getTypes()) {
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
						if (!players.containsKey(sender.getUniqueId())) {
							for (GameType gameType : GameType.getTypes()) {
								String statPrefix = "bettinggames_" + gameType.toString().replace("_", "").toLowerCase();
								for (String stat : allStats) {
									// stat type (won / started)
									String type = stat.startsWith(statPrefix + "_won") ? "WON" : (stat.startsWith(statPrefix + "_started") ? "STARTED" : null);
									if (type != null) {
										// has value
										int value = GCore.inst().getData().getStatistics().get(stat, sender.getUniqueId());
										if (value > 0) {
											// add
											PlayerData playerData = players.get(sender.getUniqueId());
											if (playerData == null) {
												players.put(sender.getUniqueId(), playerData = new PlayerData());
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

						// doesn't contain
						if (!players.containsKey(target.getUniqueId())) {
							GLocale.MSG_GENERIC_NOTHING.send(sender, "{plugin}", BettingGames.inst().getName());
							return;
						}

						// calculate rankings
						List<UUID> top = Utils.asSortedList(players.keySet(), new Comparator<UUID>() {
							@Override
							public int compare(UUID o1, UUID o2) {
								return -Integer.compare(players.get(o1).getTotalWon(), players.get(o2).getTotalWon());
							}
						});

						final Map<UUID, Integer> rankings = new HashMap<UUID, Integer>();
						int i = 0;
						for (UUID uuid : top) {
							rankings.put(uuid, ++i);
						}

						// get points
						PlayerData targetData = players.get(target.getUniqueId());
						final List<String> pointsDetail = new ArrayList<String>(), lorePointsDetail = new ArrayList<String>();
						for (GameType gameType : Utils.asSortedList(GameType.getTypes(), RankingGUI.gameTypeComparator)) {
							int won = targetData.getWon(gameType), started = targetData.getStarted(gameType);
							if (started > 0) {
								String winRate = Utils.round(((double) won) / ((double) started) * 100D);
								pointsDetail.add(BGLocale.MISC_BETTINGGAMES_PLAYERPROFILEDETAIL.getLine("{name}", gameType.getName(), "{ranking}", rankings.get(target.getUniqueId()),
										"{won}", won, "{started}", started, "{won_plural}", Utils.getPlural(won), "{started_plural}", Utils.getPlural(started), "{win_rate}", winRate));
								lorePointsDetail.add(BGLocale.GUI_BETTINGGAMES_RANKINGPLAYERLOREDETAIL.getLine("{name}", gameType.getName(), "{ranking}", rankings.get(target.getUniqueId()),
										"{won}", won, "{started}", started, "{won_plural}", Utils.getPlural(won), "{started_plural}", Utils.getPlural(started), "{win_rate}", winRate));
							}
						}

						// send message
						BGLocale.MISC_BETTINGGAMES_PLAYERPROFILE.send(sender, "{player}", target.getName(), "{ranking}", rankings.get(target.getUniqueId()), "{total_points}", targetData.getTotalWon(), "{detailed_points}", pointsDetail);
					}
				}.runTaskAsynchronously(BettingGames.inst());
			}
		}
		// GUI
		else {
			Player player = call.getSenderAsPlayer();
			new RankingGUI(player, GameType.getTypes(), paramLimit.has(call) ? paramLimit.getInt(call) : Integer.MAX_VALUE, BGLocale.GUI_BETTINGGAMES_RANKINGGLOBALNAME.getLine()).open(player);
		}
	}

}
