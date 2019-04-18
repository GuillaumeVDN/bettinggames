package com.guillaumevdn.bettinggames.game;

import java.util.List;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.game.type.GameBargamble;
import com.guillaumevdn.bettinggames.game.type.GameCoinFlip;
import com.guillaumevdn.bettinggames.game.type.GameCrash;
import com.guillaumevdn.bettinggames.game.type.GameJackpot;
import com.guillaumevdn.bettinggames.game.type.GameRPS;
import com.guillaumevdn.bettinggames.game.type.GameUpgrade;
import com.guillaumevdn.bettinggames.game.type.GameWheel;

import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.util.Utils;

public class GameType {

	// values
	public static final GameType BARGAMBLE = registerType("BARGAMBLE", GameBargamble.class, BGLocale.MISC_BETTINGGAMES_BARGAMBLE);
	public static final GameType COIN_FLIP = registerType("COIN_FLIP", GameCoinFlip.class, BGLocale.MISC_BETTINGGAMES_COINFLIP);
	public static final GameType CRASH = registerType("CRASH", GameCrash.class, BGLocale.MISC_BETTINGGAMES_CRASH);
	public static final GameType JACKPOT = registerType("JACKPOT", GameJackpot.class, BGLocale.MISC_BETTINGGAMES_JACKPOT);
	public static final GameType ROCK_PAPER_SCISSORS = registerType("ROCK_PAPER_SCISSORS", GameRPS.class, BGLocale.MISC_BETTINGGAMES_ROCKPAPERSCISSORS);
	public static final GameType UPGRADE = registerType("UPGRADE", GameUpgrade.class, BGLocale.MISC_BETTINGGAMES_UPGRADE);
	public static final GameType WHEEL = registerType("WHEEL", GameWheel.class, BGLocale.MISC_BETTINGGAMES_WHEEL);

	// registration
	public static GameType registerType(String id, Class<? extends Game> objectClass, Text name) {
		id = id.toUpperCase();
		GameType type = new GameType(id, objectClass, name);
		BettingGames.inst().getGameManager().getGameTypes().put(id, type);
		return type;
	}

	public static GameType getType(String id) {
		return BettingGames.inst().getGameManager().getGameTypes().get(id.toUpperCase());
	}

	public static List<GameType> getTypes() {
		return Utils.asList(BettingGames.inst().getGameManager().getGameTypes().values());
	}

	// fields and constructor
	private String id;
	private Class<? extends Game> gameClass;
	private Text name;

	public GameType(String id, Class<? extends Game> gameClass, Text name) {
		this.id = id;
		this.gameClass = gameClass;
		this.name = name;
	}

	// getters
	public String getId() {
		return id;
	}

	public String getName() {
		return name.getLine();
	}

	public Class<? extends Game> getGameClass() {
		return gameClass;
	}

	@Override
	public String toString() {
		return getId();
	}

}
