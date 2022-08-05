package com.guillaumevdn.bettinggames.lib.statistic;

import java.util.Collection;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.GameTypes;
import com.guillaumevdn.gcore.data.BoardStatistics;
import com.guillaumevdn.gcore.lib.statistic.Statistic;

/**
 * @author GuillaumeVDN
 */
public final class StatisticsBG {

	public static void registerAll() {
		ConfigBG.games.values().forEach(game -> {
			String gameId = gameId(game);
			Statistic.register("bettinggames_" + gameId + "_started_" + game.getId());  // same as BG <2.0
			Statistic.register("bettinggames_" + gameId + "_won_" + game.getId());  // same as BG <2.0
		});
	}

	public static Statistic statisticGamesStarted(ElementGame game) {
		return Statistic.valueOf("bettinggames_" + gameId(game) + "_started_" + game.getId());
	}

	public static Statistic statisticGamesWon(ElementGame game) {
		return Statistic.valueOf("bettinggames_" + gameId(game) + "_won_" + game.getId());
	}

	private static String gameId(ElementGame game) {
		return !game.getType().equals(GameTypes.inst().ROULETTE) ? game.getType().getId().toLowerCase() : "wheel";  // roulette was "wheel" in BG <2.0
	}

	public static void incrementStarted(Collection<OfflinePlayer> players, ElementGame game) {
		Statistic stat = statisticGamesStarted(game);
		players.forEach(player -> {
			BoardStatistics.inst().alterValue(stat, player.getUniqueId(), 1d, null, true, true);
		});
	}

	public static void incrementStarted(OfflinePlayer player, ElementGame game) {
		Statistic stat = statisticGamesStarted(game);
		BoardStatistics.inst().alterValue(stat, player.getUniqueId(), 1d, null, true, true);
	}

	public static void incrementWon(OfflinePlayer player, ElementGame game) {
		Statistic stat = statisticGamesWon(game);
		BoardStatistics.inst().alterValue(stat, player.getUniqueId(), 1d, null, true, true);
	}

}
