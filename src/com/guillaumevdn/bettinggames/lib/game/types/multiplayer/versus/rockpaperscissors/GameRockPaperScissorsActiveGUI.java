package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.rockpaperscissors;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Triple;

/**
 * @author GuillaumeVDN
 */
public class GameRockPaperScissorsActiveGUI extends ActiveExtraElementGUI {

	public GameRockPaperScissorsActiveGUI(GameRockPaperScissorsActiveGUIElement element, GameRockPaperScissorsActive game, Replacer replacer) {
		super(element, replacer, Option.DONT_UNREGISTER_ON_CLOSE);

		List<Triple<String, RockPaperScissorsChoice, Integer>> choices = CollectionUtils.asList(
				Triple.of("rock", RockPaperScissorsChoice.ROCK, element.getSlotRock().parseGeneric().orElse(1)),
				Triple.of("paper", RockPaperScissorsChoice.PAPER, element.getSlotPaper().parseGeneric().orElse(2)),
				Triple.of("scissors", RockPaperScissorsChoice.SCISSORS, element.getSlotScissors().parseGeneric().orElse(3))
				);

		for (Triple<String, RockPaperScissorsChoice, Integer> choice : choices) {
			addItem(new ItemHolder("choice_" + choice.getA()) {
				public ActiveItemHolder newActive(ActiveGUI instance) {
					return new ActiveItemHolder(instance, this) {
						@Override
						protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {

							ItemStack icon = element.getGameElement().directParseOrNull("item_" + choice.getA(), Replacer.GENERIC);
							Set<String> placeholders = StringUtils.getPlaceholders(icon);
							icon = getReplacer().parse(icon);

							Consumer<ClickCall> performer = call -> {
								game.onClickChoice(call.getClicker(), choice.getB());
								call.getClicker().closeInventory();
							};

							callback.accept(CollectionUtils.asList(new GUIItem("choice_" + choice.getA(), choice.getC(), icon, performer)), placeholders, -1);
						}
					};
				}
			});
		}

	}

}
