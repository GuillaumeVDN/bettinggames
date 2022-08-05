package com.guillaumevdn.bettinggames.migration.v2_0.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.YMLMigrationWriting;
import com.guillaumevdn.gcore.migration.v8_0.config.MigrationV8Config;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV2GUIs {

	static void migrateGUI(Migration migration, YMLMigrationReading src, String o, File targetFile) throws Throwable {
		YMLMigrationWriting target = new YMLMigrationWriting(migration.getPlugin(), targetFile);

		// name/type
		target.write("name", src.readString(o + ".name", null));
		int size = src.readInteger(o + ".size", 54);
		if (size < 9 || size > 54 || size % 9 != 0) size = 54;
		target.write("type", "CHEST_" + ((int) (size / 9)) + "_ROW");

		// content
		for (String key : src.readKeysForSection(o + ".content")) {
			String oContent = o + ".content." + key;
			String n = "contents." + key;
			iconSlot(migration, src, oContent, target, n, size);

			// type : game
			String game = src.readString(oContent + ".game", null);
			if (game != null) {
				target.write(n + ".type", "BG_GAME");
				target.write(n + ".game", game);
			}

			// type : commands
			List<String> commands = src.readStringList(oContent + ".commands", null);
			if (commands != null) {
				target.write(n + ".override_clicks.DEFAULT", "COMMANDS_AS_SERVER " + StringUtils.toTextString(",", commands));
			}

			// type : gui
			String link = src.readString(oContent + ".link", null);
			if (link != null) {
				target.write(n + ".type", "BG_GUI");
				target.write(n + ".gui", link);
			}

			// type : ranking
			List<String> rankingGamesTypes = src.readStringList(oContent + ".ranking_game_types", null);
			if (rankingGamesTypes != null) {
				List<String> games = new ArrayList<>();
				for (String gameType : rankingGamesTypes) {
					for (File file : new File(migration.getPluginFolder(), "games").listFiles()) {  // games will have been converted at this point
						YMLMigrationReading fileConfig = new YMLMigrationReading(migration.getPlugin(), file);
						if (fileConfig.readString("type", "").equals(gameType)) {
							games.add(FileUtils.getSimpleName(file));
						}
					}
				}
				target.write(n + ".type", "BG_GUI_GAMES_RANKING");
				target.write(n + ".games", games);
			}
		}

		// done, save
		migration.log("> Migrated GUI " + FileUtils.getSimpleName(target.getFile()));
		migration.countMod();
		target.save();
	}

	private static void iconSlot(Migration migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n, int size) {
		MigrationV8Config.migrateItem(migration, src, o, target, n + ".icon", true);
		int slot = src.readInteger(o + ".slot", -1);
		if (slot >= 0 && slot < size) {
			target.write(n + ".locations", CollectionUtils.asList("" + slot));
		}
	}

}
