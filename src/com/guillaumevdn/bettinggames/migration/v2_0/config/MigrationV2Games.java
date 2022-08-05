package com.guillaumevdn.bettinggames.migration.v2_0.config;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.file.ResourceExtractor;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.v8_0.config.MigrationV8Config;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV2Games {

	private static final Map<String, File> DEFAULT_GAMES = new HashMap<>();

	static void prepareGamesMigration(Migration migration) throws Throwable {
		File gamesFolder = new File(migration.getPluginFolder(), "games");
		File tempGamesFolder = new File(migration.getPluginFolder(), "data_v2/temp/default_games");
		tempGamesFolder.mkdirs();
		new ResourceExtractor(migration.getPlugin(), tempGamesFolder, "resources/games/").extract(false, true);
		FileUtils.delete(gamesFolder);  // will have been extracted by default, but we don't want that
		for (File file : tempGamesFolder.listFiles()) {
			YMLConfiguration config = new YMLConfiguration(migration.getPlugin(), file);
			DEFAULT_GAMES.put(config.readString("type", "NONE"), file);
		}
	}

	static void migrateGame(Migration migration, YMLMigrationReading src, String o, File targetFile) throws Throwable {
		// type
		String type = src.readString(o + ".type", null);
		if (type == null) {
			migration.error("Game at path " + o + " has no type");
			return;
		}
		type = type.equalsIgnoreCase("WHEEL") ? "ROULETTE" : type.replace("_", "").toUpperCase();

		// copy default file for this game
		File def = DEFAULT_GAMES.get(type);
		if (def == null) {
			migration.error("Game at path " + o + " has type " + type + " which is not valid");
			return;
		}
		FileUtils.copy(def, targetFile);
		YMLConfiguration target = new YMLConfiguration(migration.getPlugin(), targetFile);

		// win/lose behavior
		if (target.contains("on_win")) {
			winLoseBehavior("win", src, o, target);
		}
		if (target.contains("on_lose")) {
			winLoseBehavior("lose", src, o, target);
		}

		// animation
		if (target.contains("animation_sound")) {
			target.write("animation_sound", src.readString(o + ".animation_sound", "BLOCK_WOODEN_BUTTON_CLICK_ON"));
		}

		// draw game
		if (target.contains("draw_players")) {
			target.write("draw_players", src.readInteger(o + ".min_players_to_draw", target.readMandatoryInteger("draw_players")));
		}
		if (target.contains("draw_delay")) {
			target.write("draw_delay", src.readInteger(o + ".draw_delay", 30) + " SECOND");
		}
		if (target.contains("lock_bets_on_draw_delay")) {
			target.write("lock_bets_on_draw_delay", src.readInteger(o + ".cant_bet_under_delay", 5) + " SECOND");
		}

		// permission and cooldown
		target.write("participation_permission", src.readString(o + ".permission", null));
		int cooldown = src.readInteger(o + ".participation_cooldown", 0);
		if (cooldown > 0) {
			target.write("participation_cooldown", cooldown + " SECOND");
		}

		// bet settings
		if (!src.readBoolean(o + ".bet_money", true)) {
			target.write("allow_bet_currencies", new ArrayList<>(0));
		} else {
			double betMin = src.readDouble(o + ".bet_min_money", 0d);
			if (betMin > 0d) {
				target.write("min_bet_currencies.VAULT", betMin);
			}
			double betMax = src.readDouble(o + ".bet_limit", 0d);
			if (betMax > 0d) {
				target.write("max_bet_currencies.VAULT", betMax);
			}
		}
		target.write("allow_bet_items", src.readBoolean(o + ".bet_items", target.readBoolean("allow_bet_items", true)));

		// game-specific settings
		if (type.equalsIgnoreCase("CRASH")) {
			target.write("crash_chances", null);
			int i = 0;
			for (String raw : src.readStringList(o + ".crash_chances", new ArrayList<>())) {
				++i;
				String[] split = raw.split(",");
				target.write("crash_chances." + i + ".chance", split[0].trim());
				target.write("crash_chances." + i + ".min", split[1].trim());
				target.write("crash_chances." + i + ".max", split[2].trim());
			}
			target.write("value_start", src.readDouble(o + ".start_value", 0.5d));
			target.write("value_formula_step", "{value} + " + src.readDouble(o + ".step", 0.01d));
		}
		else if (type.equalsIgnoreCase("ROULETTE")) {
			target.write("roulette_choices", null);
			for (String choiceId : src.readKeysForSection(o + ".choices")) {
				target.write("roulette_choices." + choiceId + ".name", src.readString(o + ".choices." + choiceId + ".name", choiceId));
				target.write("roulette_choices." + choiceId + ".chance", src.readDouble(o + ".choices." + choiceId + ".chance", 1d));
				target.write("roulette_choices." + choiceId + ".multiplier", src.readDouble(o + ".choices." + choiceId + ".multiplicator", 1d));

				MigrationV8Config.migrateItem(migration, src, o + ".choices." + choiceId + ".icon", target, "roulette_choices." + choiceId + ".icon", true);
				target.write("roulette_choices." + choiceId + ".icon.lore", CollectionUtils.asList("&7Chance: &e{chance}%"));

				MigrationV8Config.migrateItem(migration, src, o + ".choices." + choiceId + ".icon_take_bet", target, "roulette_choices." + choiceId + ".icon_bet_inactive", true);
				target.write("roulette_choices." + choiceId + ".icon_bet_inactive.lore", CollectionUtils.asList("&7Chance: &e{chance}%", "&r", "&dLeft-click to add"));

				MigrationV8Config.migrateItem(migration, src, o + ".choices." + choiceId + ".icon_take_bet", target, "roulette_choices." + choiceId + ".icon_bet_active", true);
				target.write("roulette_choices." + choiceId + ".icon_bet_active.lore", CollectionUtils.asList("&7Chance: &e{chance}%", "&7Currently bet : &e{current}", "&r", "&dLeft-click to edit", "&dRight-click to withdraw all"));
			}
		}
		else if (type.equalsIgnoreCase("ROCK_PAPER_SCISSORS")) {
			target.write("rounds", src.readString(o + ".rounds", "3"));
			target.write("choice_delay", src.readString(o + ".max_answer_delay", "15") + " SECOND");
		}
		else if (type.equalsIgnoreCase("BARGAMBLE")) {
			target.write("bargamble_items", null);
			for (String itemId : src.readKeysForSection(o + ".gui_items")) {
				if (src.readBoolean(o + ".gui_items." + itemId + ".bargamble_item", false)) {
					target.write("bargamble_items." + itemId + ".name", itemId);
					MigrationV8Config.migrateItem(migration, src, o + ".gui_items." + itemId, target, "bargamble_items." + itemId + ".item", true);
					target.write("bargamble_items." + itemId + ".item.type", "POTION");
					target.write("bargamble_items." + itemId + ".cost_currencies.VAULT", src.readDouble(o + ".gui_items." + itemId + ".cost", 100d));
					int i = 0;
					for (String raw : src.readStringList(o + ".gui_items." + itemId + ".chances", new ArrayList<>())) {
						++i;
						String[] split = raw.split(",");
						target.write("bargamble_items." + itemId + ".chances." + i + ".chance", split[0].trim());
						target.write("bargamble_items." + itemId + ".chances." + i + ".min", split[1].trim());
						target.write("bargamble_items." + itemId + ".chances." + i + ".max", split[2].trim());
						for (int j = 3; j < split.length; ++j) {
							String[] potionSplit = split[j].split(" ");
							target.write("bargamble_items." + itemId + ".chances." + i + ".effects." + (j - 2) + ".type", potionSplit[0].trim());
							if (potionSplit.length == 2) {
								target.write("bargamble_items." + itemId + ".chances." + i + ".effects." + (j - 2) + ".duration", potionSplit[1] + " TICK");
							} else {
								if (!potionSplit[1].equals("0")) {
									target.write("bargamble_items." + itemId + ".chances." + i + ".effects." + (j - 2) + ".amplifier", potionSplit[1]);
								}
								target.write("bargamble_items." + itemId + ".chances." + i + ".effects." + (j - 2) + ".duration", potionSplit[2] + " TICK");
							}
						}
					}
				}
			}
		}
		else if (type.equalsIgnoreCase("UPGRADE")) {
			target.write("upgrades", null);
			int i = 0;
			for (String key : src.readKeysForSection(o + ".gui_items")) {
				if (src.readBoolean(o + ".gui_items." + key + ".upgrade_item", false)) {

					for (String resultKey : src.readKeysForSection(o + ".gui_items." + key + ".results")) {
						++i;

						target.write("upgrades." + i + ".name", "Upgrade");
						
						MigrationV8Config.migrateItem(migration, src, o + ".gui_items." + key + ".main_item", target, "upgrades." + i + ".cost_items.a", true);

						double cost = src.readDouble(o + ".gui_items." + key + ".results." + resultKey + ".cost", 100d);
						target.write("upgrades." + i + ".cost_currencies.VAULT", cost);
						target.write("upgrades." + i + ".result_items.a.is_win", true);
						double chance = src.readDouble(o + ".gui_items." + key + ".results." + resultKey + ".chance", 50d);
						target.write("upgrades." + i + ".result_items.a.chance", chance);
						MigrationV8Config.migrateItem(migration, src, o + ".gui_items." + key + ".results." + resultKey + ".item", target, "upgrades." + i + ".result_items.a.item", true);
						target.write("upgrades." + i + ".result_items.a.chance", 100d - chance);

						MigrationV8Config.migrateItem(migration, src, o + ".gui_items." + key + ".results." + resultKey + ".item", target, "upgrades." + i + ".icon", true);
						target.write("upgrades." + i + ".icon.name", "&aUpgrade");
						target.write("upgrades." + i + ".icon.lore", CollectionUtils.asList("&r", "&7Result chances :", "&7- &a" + chance + "% upgraded item", "&7- " + (100d - chance) + "% nothing", "&r", "&7Cost :", "&7- &einitial item", "&7- &e" + cost + "$", "&r", "&dClick to upgrade", "&dRight-click to view items"));
					}
				}
			}
		}

		// hub GUI
		target.write("hub_gui_commands", src.readStringList(o + ".open_commands", null));
		String mainGUIName = src.readString(o + ".main_gui_name", null);
		if (mainGUIName != null) {
			target.write("hub_gui.name", mainGUIName);
		}

		// active GUI
		if (target.contains("active_gui")) {
			String guiName = src.readString(o + ".gui_name", null);
			if (guiName != null) {
				target.write("active_gui.name", guiName);
			}
		}

		// done, save
		migration.log("> Migrated game " + FileUtils.getSimpleName(targetFile));
		migration.countMod();
		target.save();
	}

	private static void winLoseBehavior(String winLose, YMLMigrationReading src, String o, YMLConfiguration target) {
		target.write("on_" + winLose, null);

		String sound = src.readString(o + "." + winLose + "_sound", null);
		if (sound != null) {
			target.write("on_" + winLose + ".notify_player.sound", sound);
		}

		String broadcastMessage = src.readString(o + "." + winLose + "_broadcast_message", null);
		if (broadcastMessage != null) {
			target.write("on_" + winLose + ".notify_broadcast.message", broadcastMessage.replace("{won}", "{what}").replace("{lost}", "{what}"));
		}

		List<String> commands = src.readStringList(o + "." + winLose + "_commands", null);
		if (commands != null) {
			target.write("on_" + winLose + ".commands", commands.stream().map(cmd -> cmd.replace("{won}", "{what}").replace("{lost}", "{what}")));
		}
	}

}
