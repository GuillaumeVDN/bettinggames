package com.guillaumevdn.bettinggames.lib.game;

import java.io.File;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;

/**
 * @author GuillaumeVDN
 */
public class GamesContainer extends ElementsContainer<ElementGame> {

	public GamesContainer() {
		super(BettingGames.inst(), "game", ElementGame.class, BettingGames.inst().getDataFile("games/"));
	}

	@Override
	protected ElementGame createElement(File file, String id) {
		return new ElementGame(file, id);
	}

}
