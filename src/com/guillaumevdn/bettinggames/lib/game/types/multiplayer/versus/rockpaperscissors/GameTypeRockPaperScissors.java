package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.rockpaperscissors;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.element.ElementWinLoseBehavior;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.GameTypeVersus;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.GameVersusHub;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.time.TimeUnit;

/**
 * @author GuillaumeVDN
 */
public final class GameTypeRockPaperScissors extends GameTypeVersus {

	public GameTypeRockPaperScissors(String id) {
		super(id, CommonMats.COBBLESTONE);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);
		element.addInteger("rounds", Need.optional(3), 1, TextEditorBG.descriptionGameRockPaperScissorsRounds);
		element.addInteger("rounds_max", Need.optional(10), 1, TextEditorBG.descriptionGameRockPaperScissorsRoundsMax);
		element.addDuration("choice_delay", Need.optional(), 10, TimeUnit.SECOND, TextEditorBG.descriptionGameRockPaperScissorsChoiceDelay);
		element.addItem("item_rock", Need.required(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameRockPaperScissorsItemRock);
		element.addItem("item_paper", Need.required(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameRockPaperScissorsItemPaper);
		element.addItem("item_scissors", Need.required(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGameRockPaperScissorsItemScissors);
		element.addNotify("notify_choice", Need.optional(), TextEditorBG.descriptionGameRockPaperScissorsNotifyChoice);
		element.addNotify("notify_round_won", Need.optional(), TextEditorBG.descriptionGameRockPaperScissorsNotifyRoundWon);
		element.addNotify("notify_round_draw", Need.optional(), TextEditorBG.descriptionGameRockPaperScissorsNotifyRoundDraw);
		element.addNotify("notify_round_lost", Need.optional(), TextEditorBG.descriptionGameRockPaperScissorsNotifyRoundLost);
		element.add(new GameRockPaperScissorsActiveGUIElement(element));
		element.addDuration("active_gui_round_open_delay", Need.optional(), 1, TimeUnit.SECOND, TextEditorBG.descriptionGameRockPaperScissorsActiveGUIRoundOpenDelay);
		element.add(new ElementWinLoseBehavior(element, "on_draw", Need.optional(), TextEditorBG.descriptionGameOnDrawBehavior));
	}

	@Override
	public GameVersusHub<GameRockPaperScissorsActive> newHub(ElementGame element) {
		return new GameVersusHub<GameRockPaperScissorsActive>(element) {
			@Override
			public GameRockPaperScissorsActive newGame(Bet bet, List<Player> players) {
				return new GameRockPaperScissorsActive(this, bet, players);
			}
		};
	}

}
