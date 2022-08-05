package com.guillaumevdn.bettinggames.lib.gui.element.item.type;

import java.util.Set;
import java.util.function.Consumer;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.data.user.UserBG;
import com.guillaumevdn.bettinggames.data.user.setting.ElementToggleSetting;
import com.guillaumevdn.bettinggames.data.user.setting.ToggleSetting;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.gui.element.item.type.GUIItemType;
import com.guillaumevdn.gcore.lib.gui.element.item.type.IconNeed;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolderElementGUIItemCommon;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class TypeToggleSetting extends GUIItemType {

	public TypeToggleSetting(String id) {
		super(id, IconNeed.USELESS, CommonMats.GREEN_WOOL);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGUIItem item) {
		super.doFillTypeSpecificElements(item);
		item.add(new ElementToggleSetting(item, "setting", Need.required(), TextEditorBG.descriptionGuiItemToggleSettingSetting));
		item.addItem("icon_on", Need.optional(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGuiItemToggleSettingIconOn);
		item.addItem("icon_off", Need.optional(), ElementItemMode.BUILDABLE, TextEditorBG.descriptionGuiItemToggleSettingIconOff);
	}

	@Override
	public ActiveItemHolder newActive(ActiveGUI instance, ItemHolder holder, ElementGUIItem element) {
		return new ActiveItemHolderElementGUIItemCommon(instance, holder, element) {
			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {

				UserBG user = UserBG.cachedOrNull(instance.getReplacer().getReplacerData().getPlayer());
				if (user == null) {
					return;
				}

				ToggleSetting setting = element.directParseNoCatchOrThrowParsingNull("setting", getInstance().getReplacer());

				ItemStack icon = element.directParseNoCatchOrThrowParsingNull(setting.isToggled(user) ? "icon_on" : "icon_off", Replacer.GENERIC);
				Set<String> placeholders = StringUtils.getPlaceholders(icon);
				icon = getInstance().getReplacer().parse(icon);

				callback.accept(icon, placeholders, -1, call -> {
					setting.toggle(user);
					doRefresh();
				});

			}
		};
	}

}
