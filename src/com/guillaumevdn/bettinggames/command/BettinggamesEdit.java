package com.guillaumevdn.bettinggames.command;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.PermissionBG;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.gui.editor.Editor;
import com.guillaumevdn.bettinggames.lib.gui.editor.EditorMainGUI;
import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentEnum;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.object.NeedType;

public class BettinggamesEdit extends Subcommand {

	private ArgumentEnum<Editor> specific = addArgumentEnum(NeedType.OPTIONAL, false, null, TextGeneric.commandParameterUsageSpecificEditor, Editor.class);

	public BettinggamesEdit() {
		super(true, PermissionBG.inst().bettinggamesCommandEdit, TextBG.commandDescriptionBettinggamesEdit, ConfigBG.commandsAliasesEdit);
	}

	@Override
	public void perform(CommandCall call) {
		Editor spec = specific.get(call);
		if (spec != null) {
			spec.open(new ClickCall(call.getSenderPlayer(), ClickType.LEFT, null, -1, -1));
		} else {
			new EditorMainGUI().openFor(call.getSenderPlayer(), null);
		}
	}

}
