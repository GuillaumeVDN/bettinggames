package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.coinflip;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.bet.Bet;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.GameTypeVersus;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.GameVersusHub;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.sound.Sound;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.time.TimeUnit;

/**
 * @author GuillaumeVDN
 */
public final class GameTypeCoinFlip extends GameTypeVersus {

	public GameTypeCoinFlip(String id) {
		super(id, CommonMats.EMERALD);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);
		element.addDuration("animation_duration", Need.optional(), 5, TimeUnit.SECOND, TextEditorBG.descriptionGameAnimationDuration);
		element.addInteger("animation_ticks_start", Need.optional(10), 1, TextEditorBG.descriptionGameAnimationTicksStart);
		element.addInteger("animation_ticks_min", Need.optional(3), 1, TextEditorBG.descriptionGameAnimationTicksMin);
		element.addInteger("animation_ticks_max", Need.optional(20), 1, TextEditorBG.descriptionGameAnimationTicksMax);
		element.addString("animation_ticks_formula_step", Need.optional("round({value} * 0.9)"), TextEditorBG.descriptionGameAnimationTicksFormulaStep);
		element.addSound("animation_sound", Need.optional(Sound.firstFromIdOrDataName("BLOCK_WOODEN_BUTTON_CLICK_ON").orNull()), TextEditorBG.descriptionGameAnimationSound);
		element.add(new GameCoinFlipActiveGUIElement(element));
		element.addDuration("active_gui_stop_close_delay", Need.optional(), 50, TimeUnit.TICK, TextEditorBG.descriptionGameActiveGUIStopCloseDelay);
	}

	@Override
	public GameVersusHub<GameCoinFlipActive> newHub(ElementGame element) {
		return new GameVersusHub<GameCoinFlipActive>(element) {
			@Override
			public GameCoinFlipActive newGame(Bet bet, List<Player> players) {
				return new GameCoinFlipActive(this, bet, players);
			}
		};
	}

}
