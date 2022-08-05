package com.guillaumevdn.bettinggames.migration.v2_0.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.lib.serialization.SerializerBG;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.configuration.file.YMLError;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.file.ResourceExtractor;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.lib.migration.SilentFail;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV2Config extends Migration {

	public MigrationV2Config() {
		super(BettingGames.inst(), "v1", "v1 -> v2 (config)", "data_v2/migrated_v2.0.0_config.DONTREMOVE");
	}

	@Override
	public boolean mustMigrate() {
		return super.mustMigrate() && Stream.of("games.yml", "guis.yml", "texts.yml", "items.yml").anyMatch(path -> new File(getPluginFolder() + "/" + path).exists());
	}

	@Override
	protected void doMigrate() throws Throwable {
		// init QC serializers
		SerializerBG.init();

		// make sure all .yml files can be loaded with our new replacer
		List<String> errors = new ArrayList<>();
		attemptFilesOperation("making sure all files can be loaded by the new YAML parser", "file", BackupBehavior.RESTORE, getPluginFolder(), filterYMLIfNotOneOf("texts.yml"),
				file -> {
					try {
						new YMLConfiguration(getPlugin(), file);
					} catch (Throwable cause) {
						YMLError causeYML = ObjectUtils.findCauseOrNull(cause, YMLError.class);
						YMLError causeConfig = ObjectUtils.findCauseOrNull(cause, YMLError.class);
						List<String> errs = CollectionUtils.asList("This file can't be loaded with the new YAML parser : " + file.getPath());
						if (causeYML != null || causeConfig != null) {
							errs.add((causeYML != null ? causeYML : causeConfig).getMessage());
							errors.addAll(errs);
						} else {
							fail(errs, cause, BackupBehavior.RESTORE);
							throw new SilentFail();
						}
					}
				});

		attemptOperation("making sure all files can be loaded by the new YAML parser", BackupBehavior.RESTORE, () -> {
			if (!errors.isEmpty()) {
				fail(errors, null, BackupBehavior.RESTORE);
				throw new SilentFail();
			}
		});

		// extract new default configs
		attemptOperation("extracting default configs", BackupBehavior.RESTORE, () -> {
			if (!FileUtils.delete(getPluginFolder())) {
				fail("couldn't delete current folder", null, BackupBehavior.RESTORE);
				throw new SilentFail();
			}
			new ResourceExtractor(getPlugin(), getPluginFolder(), "resources/").extract(false, true);
		});

		// config
		attemptOperation("converting config.yml", BackupBehavior.RESTORE, () -> {
			File oldConfigFile = new File(getBackupFolder() + "/config.yml");
			if (oldConfigFile.exists()) {
				YMLConfiguration oldConfig = new YMLConfiguration(getPlugin(), oldConfigFile);
				YMLConfiguration config = new YMLConfiguration(getPlugin(), new File(getPluginFolder() + "/config.yml"));
				// data
				if (oldConfig.readString("data.backend", "").equalsIgnoreCase("MYSQL")) {
					config.write("data_backend.bettinggames_users_v2", "MYSQL");
				}
				// miscellaneous
				int maxConcurrentGames = oldConfig.readInteger("max_concurrent_games", 1);
				if (maxConcurrentGames != 1) {
					config.write("max_concurrent_games", CollectionUtils.asList("" + maxConcurrentGames));
				}
				if (!oldConfig.readBoolean("enable_item_multiplicator_split", true)) {
					config.write("enable_item_multiplicator_split", false);
				}
				String mainGUI = oldConfig.readString("main_gui", "main");
				if ("main_gui".equalsIgnoreCase("main_gui")) {
					mainGUI = "main";
				}
				config.write("main_gui", mainGUI);
				// bet options
				if (!oldConfig.readBoolean("enable_money_bet_selection_menu", true)) {
					config.write("allow_bet_edit_currency_gui", false);
				}
				if (!oldConfig.readBoolean("enable_item_multiplicator_split", true)) {
					config.write("enable_item_multiplicator_split", false);
				}
				// save file
				config.save();
			}
		});

		// games (before GUIs)
		attemptOperation("converting games", BackupBehavior.RESTORE, () -> {
			MigrationV2Games.prepareGamesMigration(this);
			YMLMigrationReading games = new YMLMigrationReading(getPlugin(), new File(getBackupFolder(), "games.yml"));
			for (String gameId : games.readKeysForSection("games")) {
				MigrationV2Games.migrateGame(this, games, "games." + gameId, new File(getPluginFolder(), "games/" + gameId + ".yml"));
			}
		});

		// guis
		attemptOperation("converting GUIs", BackupBehavior.RESTORE, () -> {
			YMLMigrationReading games = new YMLMigrationReading(getPlugin(), new File(getBackupFolder(), "guis.yml"));
			for (String guiId : games.readKeysForSection("guis")) {
				MigrationV2GUIs.migrateGUI(this, games, "guis." + guiId, new File(getPluginFolder(), "guis/" + (guiId.equalsIgnoreCase("main_gui") ? "main" : guiId) + ".yml"));
			}
		});

		// data is another migration, so we don't have to remigrate files if it fails
	}

}
