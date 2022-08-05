package com.guillaumevdn.bettinggames.lib.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class ViewItemsGUI extends ActiveExtraElementGUI {

	private List<ItemStack> items;

	public ViewItemsGUI(List<ItemStack> items) {
		super(ConfigBG.guiViewItems, Replacer.GENERIC);
		this.items = items;
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();

		for (final ItemStack item : items) {
			final String itemId = "item_" + StringUtils.generateRandomAlphanumericString(10);

			more.add(new ItemHolder(itemId) {
				@Override
				public ActiveItemHolder newActive(ActiveGUI instance) {
					return new ActiveItemHolder(instance, this) {
						@Override
						protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
							callback.accept(CollectionUtils.asList(new GUIItem(itemId, item)), new HashSet<>(0), -1);
						}
					};
				}
			});
		}

		return more;
	}

}
