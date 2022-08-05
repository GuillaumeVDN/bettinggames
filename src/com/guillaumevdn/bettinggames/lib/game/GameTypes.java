package com.guillaumevdn.bettinggames.lib.game;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.crash.GameTypeCrash;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.jackpot.GameTypeJackpot;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette.GameTypeRoulette;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.coinflip.GameTypeCoinFlip;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.rockpaperscissors.GameTypeRockPaperScissors;
import com.guillaumevdn.bettinggames.lib.game.types.solo.bargamble.GameTypeBarGamble;
import com.guillaumevdn.bettinggames.lib.game.types.solo.upgrade.GameTypeUpgrade;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableElementTypes;

/**
 * @author GuillaumeVDN
 */
public final class GameTypes extends TypableElementTypes<GameType> {

	public GameTypes() {
		super(GameType.class);
	}

	// types
	public final GameTypeCrash					CRASH 					= register(new GameTypeCrash("CRASH"));
	public final GameTypeJackpot				JACKPOT 				= register(new GameTypeJackpot("JACKPOT"));
	public final GameTypeRoulette				ROULETTE 				= register(new GameTypeRoulette("ROULETTE"));

	public final GameTypeCoinFlip				COINFLIP 				= register(new GameTypeCoinFlip("COINFLIP"));
	public final GameTypeRockPaperScissors		ROCKPAPERSCISSORS		= register(new GameTypeRockPaperScissors("ROCKPAPERSCISSORS"));

	public final GameTypeBarGamble				BARGAMBLE				= register(new GameTypeBarGamble("BARGAMBLE"));
	public final GameTypeUpgrade				UPGRADE					= register(new GameTypeUpgrade("UPGRADE"));

	// values
	public static GameTypes inst() {
		return BettingGames.inst().getGameTypes();
	}

	@Override
	public GameType defaultValue() {
		return CRASH;
	}

}
