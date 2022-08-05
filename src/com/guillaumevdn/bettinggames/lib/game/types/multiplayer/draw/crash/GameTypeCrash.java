package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.crash;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.GameDrawHub;
import com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.GameTypeDraw;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.sound.Sound;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.time.TimeUnit;

/**
 * @author GuillaumeVDN
 */
public final class GameTypeCrash extends GameTypeDraw {

	public GameTypeCrash(String id) {
		super(id, CommonMats.ANVIL);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);
		element.add(new ElementCrashChanceList(element, "crash_chances", Need.required(), TextEditorBG.descriptionGameCrashChances));
		element.addDouble("value_start", Need.optional(0.5d), 0d, TextEditorBG.descriptionGameCrashValueStart);
		element.addString("value_formula_step", Need.optional("{value} * 1.01"), TextEditorBG.descriptionGameCrashValueFormulaStep);
		element.addInteger("animation_ticks_start", Need.optional(10), 1, TextEditorBG.descriptionGameAnimationTicksStart);
		element.addInteger("animation_ticks_min", Need.optional(3), 1, TextEditorBG.descriptionGameAnimationTicksMin);
		element.addInteger("animation_ticks_max", Need.optional(20), 1, TextEditorBG.descriptionGameAnimationTicksMax);
		element.addString("animation_ticks_formula_step", Need.optional("round({value} * 0.9)"), TextEditorBG.descriptionGameAnimationTicksFormulaStep);
		element.addSound("animation_sound", Need.optional(Sound.firstFromIdOrDataName("BLOCK_WOODEN_BUTTON_CLICK_ON").orNull()), TextEditorBG.descriptionGameAnimationSound);
		element.add(new GameCrashActiveGUIElement(element));
		element.addDuration("active_gui_stop_close_delay", Need.optional(), 50, TimeUnit.TICK, TextEditorBG.descriptionGameActiveGUIStopCloseDelay);
	}

	@Override
	public GameDrawHub<GameCrashActive> newHub(ElementGame element) {
		return new GameDrawHub<GameCrashActive>(element) {
			@Override
			public GameCrashActive newGameWithCurrentBets() {
				return new GameCrashActive(this, consumeBets());
			}
		};
	}

}
