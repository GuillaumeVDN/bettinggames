package com.guillaumevdn.bettinggames.lib.command;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.bettinggames.lib.gui.element.GUIsContainer;
import com.guillaumevdn.gcore.lib.command.argument.SuperElementArgument;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ArgumentGUIBG extends SuperElementArgument<ElementGUIBG, GUIsContainer> {

	public ArgumentGUIBG(NeedType need, boolean playerOnly, Permission permission, Text usage) {
		super(ConfigBG.guis, need, playerOnly, permission, usage);
	}

}
