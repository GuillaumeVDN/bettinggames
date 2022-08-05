package com.guillaumevdn.bettinggames;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.GamesContainer;
import com.guillaumevdn.bettinggames.lib.gui.BetEditCurrencyGUIElement;
import com.guillaumevdn.bettinggames.lib.gui.BetEditItemsGUIElement;
import com.guillaumevdn.bettinggames.lib.gui.BetGUIElement;
import com.guillaumevdn.bettinggames.lib.gui.RankingGUIElement;
import com.guillaumevdn.bettinggames.lib.gui.ViewItemsGUIElement;
import com.guillaumevdn.bettinggames.lib.gui.element.GUIsContainer;
import com.guillaumevdn.bettinggames.lib.gui.element.item.GlobalGUIItems;
import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.GPluginConfig;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.collection.SortedHashMap;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.list.ElementItemMatchList;
import com.guillaumevdn.gcore.lib.element.type.list.ItemMatch;
import com.guillaumevdn.gcore.lib.exception.ConfigError;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;

/**
 * @author GuillaumeVDN
 */
public class ConfigBG extends GPluginConfig {

	public static YMLConfiguration baseConfig;

	// ----- commands aliases
	public static List<String> commandsAliasesMenu;
	public static List<String> commandsAliasesGameMenu;
	public static List<String> commandsAliasesTop;
	public static List<String> commandsAliasesEdit;

	// ----- delays
	public static int rankingGUIRefreshTicks;

	// ----- bet options
	public static boolean allowBetEditCurrencyGUI;

	public static boolean splitItemsEnchants;
	public static List<Enchantment> disallowEnchantsSplits;

	public static List<ItemMatch> itemsWhitelist;
	public static List<ItemMatch> itemsBlacklist;

	// ----- misc
	public static boolean individualPlayerLogger;
	public static String mainGUI;
	public static SortedHashMap<Integer, String> maxConcurrentGamesPerPlayer = SortedHashMap.keySorted();

	public static boolean canHaveMaxConcurrentGames(OfflinePlayer player, int count) {
		for (int key : maxConcurrentGamesPerPlayer.keySet()) {
			String permission = maxConcurrentGamesPerPlayer.get(key);
			if (permission != null && !PlayerUtils.hasPermission(player, permission)) {
				return false;
			}
			if (key >= count) {
				return true;
			}
		}
		return false;
	}

	public static boolean canHaveOneMoreConcurrentGame(Player player, boolean notify, ElementGame ignoreGame) {
		int current = (int) games.values().stream().filter(game -> !game.equals(ignoreGame) && game.getHub().hasActiveGameOrBet(player)).count();
		if (canHaveMaxConcurrentGames(player, current + 1)) {
			return true;
		}
		if (notify) {
			TextBG.messageGameMaxConcurrentReached.replace("{count}", () -> current + 1).replace("{plural}", () -> StringUtils.pluralize(current + 1)).send(player);
		}
		return false;
	}

	// ----- elements
	public static GlobalGUIItems globalGuiItems;
	public static GamesContainer games;
	public static GUIsContainer guis;

	public static BetGUIElement guiBet;
	public static BetEditCurrencyGUIElement guiBetEditCurrency;
	public static BetEditItemsGUIElement guiBetEditItems;
	public static ViewItemsGUIElement guiViewItems;
	public static RankingGUIElement guiRanking;

	// ----- load

	@Override
	protected YMLConfiguration doLoad() throws Throwable {
		baseConfig = BettingGames.inst().loadConfigurationFile("config.yml");

		// commands aliases
		commandsAliasesMenu = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.menu"));
		commandsAliasesGameMenu = CollectionUtils.asLowercaseList(baseConfig.readStringList("commands_aliases.gamemenu", CollectionUtils.asList("gamemenu", "gamegui")));
		commandsAliasesTop = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.top"));
		commandsAliasesEdit = CollectionUtils.asLowercaseList(baseConfig.readStringList("commands_aliases.edit", CollectionUtils.asList("edit", "e")));

		// delays
		rankingGUIRefreshTicks = baseConfig.readMandatoryInteger("ranking_gui_refresh_task_minutes") * 60 * 20;

		// bet options
		allowBetEditCurrencyGUI = baseConfig.readMandatoryBoolean("allow_bet_edit_currency_gui");

		splitItemsEnchants = baseConfig.readMandatoryBoolean("split_items_enchants");
		disallowEnchantsSplits = baseConfig.readMandatorySerializedList("disallowed_enchants_split", Enchantment.class);

		ElementItemMatchList whitelist = baseConfig.readElement("items_whitelist", (parent, id) -> new ElementItemMatchList(parent, id, Need.optional(), true, null));
		itemsWhitelist = whitelist.values().stream().map(it -> it.parseGeneric().orNull()).filter(it -> it != null).collect(Collectors.toList());
		ElementItemMatchList blacklist = baseConfig.readElement("items_blacklist", (parent, id) -> new ElementItemMatchList(parent, id, Need.optional(), true, null));
		itemsBlacklist = blacklist.values().stream().map(it -> it.parseGeneric().orNull()).filter(it -> it != null).collect(Collectors.toList());

		// misc
		individualPlayerLogger = baseConfig.readMandatoryBoolean("individual_player_logger");
		mainGUI = baseConfig.readMandatoryString("main_gui");
		for (String line : baseConfig.readMandatoryStringList("max_concurrent_games_per_player")) {
			String[] split = line.trim().split(",");
			Integer count = NumberUtils.integerOrNull(split[0]);
			if (count == null) throw new ConfigError("invalid line '" + line + "' for max_concurrent_games_per_player");
			String permission = split.length == 1 ? null : split[1];
			maxConcurrentGamesPerPlayer.put(count, permission);
		}

		// elements
		(globalGuiItems = new GlobalGUIItems()).load();
		(games = new GamesContainer()).load();
		(guis = new GUIsContainer()).load();

		guiBet = ConfigGCore.loadGUI(BettingGames.inst(), "guis/SYSTEM_bet.yml", (file, id) -> new BetGUIElement(file, id));
		guiBetEditCurrency = ConfigGCore.loadGUI(BettingGames.inst(), "guis/SYSTEM_bet_edit_currency.yml", (file, id) -> new BetEditCurrencyGUIElement(file, id));
		guiBetEditItems = ConfigGCore.loadGUI(BettingGames.inst(), "guis/SYSTEM_bet_edit_items.yml", (file, id) -> new BetEditItemsGUIElement(file, id));
		guiViewItems = ConfigGCore.loadGUI(BettingGames.inst(), "guis/SYSTEM_view_items.yml", (file, id) -> new ViewItemsGUIElement(file, id));
		guiRanking = ConfigGCore.loadGUI(BettingGames.inst(), "guis/SYSTEM_ranking.yml", (file, id) -> new RankingGUIElement(file, id));

		return baseConfig;
	}

}
