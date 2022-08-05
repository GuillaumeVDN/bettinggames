package com.guillaumevdn.bettinggames;

import java.io.File;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.command.BettinggamesEdit;
import com.guillaumevdn.bettinggames.command.BettinggamesGameMenu;
import com.guillaumevdn.bettinggames.command.BettinggamesMenu;
import com.guillaumevdn.bettinggames.command.BettinggamesTop;
import com.guillaumevdn.bettinggames.data.user.BoardUsersBG;
import com.guillaumevdn.bettinggames.data.user.UserBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.GameTypes;
import com.guillaumevdn.bettinggames.lib.gui.RankingGUI;
import com.guillaumevdn.bettinggames.lib.gui.element.item.type.GUIItemTypesBG;
import com.guillaumevdn.bettinggames.lib.serialization.SerializerBG;
import com.guillaumevdn.bettinggames.lib.serialization.adapter.AdapterUserBG;
import com.guillaumevdn.bettinggames.lib.statistic.StatisticsBG;
import com.guillaumevdn.bettinggames.listeners.ChatEvents;
import com.guillaumevdn.bettinggames.listeners.ConnectionEvents;
import com.guillaumevdn.bettinggames.listeners.ConsumptionEvents;
import com.guillaumevdn.bettinggames.migration.v2_0.config.MigrationV2Config;
import com.guillaumevdn.bettinggames.migration.v2_0.data.MigrationV2Data;
import com.guillaumevdn.bettinggames.task.RankingGUIRefresh;
import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.gui.element.ElementGUI;
import com.guillaumevdn.gcore.lib.string.TextFile;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.libs.com.google.gson.GsonBuilder;

/**

TODO : improve roulette (?)
TODO : crash values history
TODO : tickets

 */

/**
 * @author GuillaumeVDN
 */
public final class BettingGames extends GPlugin<ConfigBG, PermissionBG> {

	private static BettingGames instance;
	public static BettingGames inst() { return instance; }

	public BettingGames() {
		super(63503, "bettinggames", "bg", ConfigBG.class, PermissionBG.class, "data_v2",
				MigrationV2Config.class, MigrationV2Data.class
				);
		instance = this;
	}

	@Override
	public GsonBuilder createGsonBuilder() {
		return super.createGsonBuilder().registerTypeAdapter(UserBG.class, AdapterUserBG.INSTANCE.getGsonAdapter());
	}

	// ----- data

	private GameTypes gameTypes;

	public GameTypes getGameTypes() {
		return gameTypes;
	}

	// ----- plugin

	@Override
	protected List<String> extractDefaultConfigIgnoreStartingPaths() {
		File file = getDataFile("games");
		return file.exists() ? CollectionUtils.asList("games/") : null;
	}

	@Override
	protected void registerTypes() {
		SerializerBG.init();
		GUIItemTypesBG.init();
		gameTypes = new GameTypes();
	}

	@Override
	protected void registerTexts() {
		registerTextFile(new TextFile<>(BettingGames.inst(), "bettinggames.yml", TextBG.class));
		registerTextFile(new TextFile<>(BettingGames.inst(), "bettinggames_editor.yml", TextEditorBG.class));
	}

	@Override
	protected void registerData() {
		registerDataBoard(new BoardUsersBG());
	}

	@Override
	protected Subcommand buildMainCommandBase() {
		return new Subcommand(true, PermissionBG.inst().bettinggamesCommandDirectmenu, TextBG.commandDescriptionBettinggames, CollectionUtils.asList("base")) {
			@Override
			public void perform(CommandCall call) {
				ElementGUI gui = ConfigBG.guis.getElement(ConfigBG.mainGUI).orNull();
				if (gui != null) {
					Player player = call.getSenderPlayer();
					gui.build(Replacer.of(player)).openFor(player, null);
				} else {
					getMainCommand().showHelp(call.getSender());
				}
			}
		};
	}

	@Override
	protected void enable() throws Throwable {
		StatisticsBG.registerAll();

		getMainCommand().setSubcommand(new BettinggamesTop());
		getMainCommand().setSubcommand(new BettinggamesMenu());
		getMainCommand().setSubcommand(new BettinggamesGameMenu());
		getMainCommand().setSubcommand(new BettinggamesEdit());

		registerTask("ranking_gui_refresh", true, ConfigBG.rankingGUIRefreshTicks, new RankingGUIRefresh());

		registerListener("connection", new ConnectionEvents());
		registerListener("chat", new ChatEvents());
		registerListener("consumption", new ConsumptionEvents());
	}

	@Override
	protected void disable() throws Throwable {
		if (ConfigBG.games != null) {  // null if failed to load
			ConfigBG.games.values().forEach(ElementGame::stopHub);
		}
		RankingGUI.refreshAll();  // clears all caches
	}

}
