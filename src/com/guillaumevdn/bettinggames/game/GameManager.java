package com.guillaumevdn.bettinggames.game;

import java.io.File;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import com.guillaumevdn.bettinggames.BettingGames;

import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;

public class GameManager {

	// fields
	private Map<String, GameType> gameTypes = new HashMap<String, GameType>();
	private Map<String, Game> games = new HashMap<String, Game>();

	/**
	 * Use {@link GameType#getTypes()} to get the types
	 * <br/>Use {@link GameType#registerType} to register new types
	 */
	@Deprecated
	public Map<String, GameType> getGameTypes() {
		return gameTypes;
	}

	public Map<String, Game> getGames() {
		return games;
	}

	// methods
	public void reloadConfig() {
		YMLConfiguration config = new YMLConfiguration(BettingGames.inst(), new File(BettingGames.inst().getDataFolder(), "games.yml"), "games.yml", true, true);
		for (String gameId : config.getKeysForSection("games", false)) {
			// type
			GameType type;
			if (config.contains("games." + gameId + ".type")) {
				type = GameType.getType(config.getString("games." + gameId + ".type", null));
				if (type == null) {
					BettingGames.inst().error("Couldn't load game '" + gameId + "' : unknown game type '" + config.getString("games." + gameId + ".type", null) + "'");
					continue;
				}
			} else {
				BettingGames.inst().error("Couldn't load game '" + gameId + "' : missing setting 'type'");
				continue;
			}

			// initialize game
			try {
				// create instance
				Constructor<? extends Game> constructor = type.getGameClass().getConstructor(String.class);
				Game game = constructor.newInstance(gameId);
				// load settings from config
				String error = game.loadSettings(config, "games." + gameId);
				if (error != null) {
					BettingGames.inst().error("Couldn't load game '" + gameId + "' : " + error);
				}
				// register if no error
				else {
					game.initializeMainGUI();
					games.put(gameId.toLowerCase(), game);
					BettingGames.inst().success("Loaded game " + gameId);
				}
			}
			// couldn't initialize
			catch (Throwable exception) {
				exception.printStackTrace();
				BettingGames.inst().error("Couldn't load game '" + gameId + "' : an unknown error occured while trying to instanciate game " + type.getGameClass().getSimpleName() + " (see above)");
			}
		}
	}

}
