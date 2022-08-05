package com.guillaumevdn.bettinggames.lib.log;

import java.io.File;
import java.time.ZonedDateTime;
import java.util.UUID;
import java.util.function.Supplier;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.GameActive;
import com.guillaumevdn.gcore.lib.logging.Logger;
import com.guillaumevdn.gcore.lib.string.StringUtils;

/**
 * @author GuillaumeVDN
 */
public class LogUtils {

	public static void logPlayer(OfflinePlayer player, Supplier<String> messageBuilder) {
		logPlayer(player, null, null, messageBuilder);
	}

	public static void logPlayer(OfflinePlayer player, ElementGame game, Supplier<String> messageBuilder) {
		logPlayer(player, game, null, messageBuilder);
	}

	public static void logPlayer(OfflinePlayer player, GameActive active, Supplier<String> messageBuilder) {
		logPlayer(player, active.getHub().getGameElement(), active, messageBuilder);
	}

	private static void logPlayer(OfflinePlayer player, ElementGame game, GameActive active, Supplier<String> messageBuilder) {
		if (ConfigBG.individualPlayerLogger) {
			String text = "[" + player.getName() + "] ";
			if (game != null) {
				text += game.getId() + " : ";
			}
			text += messageBuilder.get();
			if (active != null) {
				text += " (players in game : " + StringUtils.toTextString(", ", active.getPlayers().stream().map(OfflinePlayer::getName)) + ")";
			}
			getPlayerLogger(player.getUniqueId()).info(text, true);
		}
	}

	private static Logger getPlayerLogger(UUID player) {
		String id = "player_" + player;
		Logger logger = BettingGames.inst().getLogger(id);
		if (logger == null) {
			BettingGames.inst().registerLogger(logger = new Logger(BettingGames.inst(), id, false, true) {
				@Override
				public File getFile() {
					return new File(BettingGames.inst().getDataFolder() + "/logs/players/" + id.substring("player_".length()) + ".log");
				}
				@Override
				public File getArchiveFile(ZonedDateTime date) {
					return new File(BettingGames.inst().getDataFolder() + "/logs/archived/players/" + id.substring("player_".length()) + "-" + date.format(LOCALDATETIME_FORMAT) + ".log");
				}
			});
		}
		return logger;
	}

}
