package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette;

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
public final class GameTypeRoulette extends GameTypeDraw {

	public GameTypeRoulette(String id) {
		super(id, CommonMats.RED_WOOL);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGame element) {
		super.doFillTypeSpecificElements(element);
		element.add(new ElementRouletteChoiceList(element, "roulette_choices", Need.required(), TextEditorBG.descriptionGameRouletteChoices));
		element.addDuration("animation_duration", Need.optional(), 5, TimeUnit.SECOND, TextEditorBG.descriptionGameAnimationDuration);
		element.addInteger("animation_ticks_start", Need.optional(10), 1, TextEditorBG.descriptionGameAnimationTicksStart);
		element.addInteger("animation_ticks_min", Need.optional(3), 1, TextEditorBG.descriptionGameAnimationTicksMin);
		element.addInteger("animation_ticks_max", Need.optional(20), 1, TextEditorBG.descriptionGameAnimationTicksMax);
		element.addString("animation_ticks_formula_step", Need.optional("round({value} * 0.9)"), TextEditorBG.descriptionGameAnimationTicksFormulaStep);
		element.addSound("animation_sound", Need.optional(Sound.firstFromIdOrDataName("BLOCK_WOODEN_BUTTON_CLICK_ON").orNull()), TextEditorBG.descriptionGameAnimationSound);
		element.add(new GameRouletteActiveGUIElement(element));
		element.add(new GameRouletteBetChoiceGUIElement(element));
		element.addDuration("active_gui_stop_close_delay", Need.optional(), 50, TimeUnit.TICK, TextEditorBG.descriptionGameActiveGUIStopCloseDelay);
	}

	@Override
	public GameDrawHub<GameRouletteActive> newHub(ElementGame element) {
		return new GameRouletteHub(element);
	}

}
