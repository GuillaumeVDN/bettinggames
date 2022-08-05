package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.roulette;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.IntegerPair;
import com.guillaumevdn.gcore.lib.tuple.Triple;

/**
 * @author GuillaumeVDN
 */
public class GameRouletteActiveGUI extends ActiveExtraElementGUI {

	private final GameRouletteActive game;
	private final List<Integer> choiceSlots;
	private final int activeChoiceSlot;

	public GameRouletteActiveGUI(GameRouletteActiveGUIElement element, GameRouletteActive game, Replacer replacer) {
		super(element, replacer, Option.DONT_UNREGISTER_ON_CLOSE);

		this.game = game;
		this.choiceSlots = element.getChoiceSlots().parseGeneric().orEmptyList();
		this.activeChoiceSlot = element.getActiveChoiceSlot().directParseOrElse(Replacer.GENERIC, choiceSlots.isEmpty() ? -1 : choiceSlots.get(0));

		if (choiceSlots.isEmpty()) {
			game.cancel();
			return;
		}
	}

	public ElementRouletteChoice getCurrentChoice() {
		GUIItem item = getPersistentItem(activeChoiceSlot);
		if (item != null && item.getId().startsWith("choice_")) {
			return game.choices.getElement(item.getId().substring("choice_".length(), item.getId().lastIndexOf('_'))).orNull();
		}
		return null;
	}

	public void updateChoices() {
		// shift existing players
		for (int i = 0; i < choiceSlots.size(); ++i) {
			if (i + 1 < choiceSlots.size()) {
				int slot = choiceSlots.get(i);
				GUIItem next = getPersistentItem(choiceSlots.get(i + 1));
				if (next != null && next.getId().startsWith("choice_")) {
					next.setPreferredLocations(CollectionUtils.asList(IntegerPair.of(-1, slot)));
					removePersistentItem(next);
					removePersistentItem(slot);
					setPersistentItem(next);
				}
			}
		}

		// generate new choice at end
		double ch = NumberUtils.random(0d, game.choiceChanceMax);
		String newCurrent = game.choiceChances.stream().filter(c -> ch >= c.getA() && ch <= c.getB()).findFirst().map(Triple::getC).orElse(null);
		ElementRouletteChoice newCurrentChoice = game.choices.getElement(newCurrent).orNull();
		if (newCurrentChoice != null) {
			int slot = choiceSlots.get(choiceSlots.size() - 1);
			Replacer rep = Replacer.of("{chance}", () -> game.choiceChancesPercentages.get(newCurrentChoice.getId()));
			setPersistentItem(new GUIItem("choice_" + newCurrentChoice.getId() + "_" + StringUtils.generateRandomAlphanumericString(5), slot, newCurrentChoice.getIcon().directParseOrNull(rep)));
		}
	}

}
