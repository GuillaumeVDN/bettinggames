package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.rockpaperscissors;

import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public enum RockPaperScissorsChoice {

	ROCK(TextBG.nameGameRockPaperScissorsChoiceRock),
	PAPER(TextBG.nameGameRockPaperScissorsChoicePaper),
	SCISSORS(TextBG.nameGameRockPaperScissorsChoiceScissors);

	private Text name;

	RockPaperScissorsChoice(Text name) {
		this.name = name;
	}

	public String getName() {
		return name.parseLine();
	}

	public boolean winsAgainst(RockPaperScissorsChoice other) {
		if (equals(ROCK)) {
			return other.equals(SCISSORS);
		}
		if (equals(PAPER)) {
			return other.equals(ROCK);
		}
		if (equals(SCISSORS)) {
			return other.equals(PAPER);
		}
		return false;
	}

}
