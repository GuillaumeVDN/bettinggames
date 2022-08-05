package com.guillaumevdn.bettinggames.command;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.PermissionBG;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.command.ArgumentGUIBG;
import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPlayer;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

public class BettinggamesMenu extends Subcommand {

	private ArgumentPlayer argumentTarget = addArgumentPlayer(NeedType.OPTIONAL, false, PermissionBG.inst().bettinggamesCommandMenuOthers, TextGeneric.commandParameterUsageTarget, true);
	private ArgumentGUIBG argumentGUI = addArgument(new ArgumentGUIBG(NeedType.REQUIRED, false, null, TextBG.commandParameterUsageGUI));

	public BettinggamesMenu() {
		super(false, PermissionBG.inst().bettinggamesCommandMenu, TextBG.commandDescriptionBettinggamesMenu, ConfigBG.commandsAliasesMenu);
	}

	@Override
	public void perform(CommandCall call) {
		Player target = argumentTarget.get(call);
		if (target == null) {
			return;
		}

		ElementGUIBG gui = argumentGUI.get(call);

		gui.build(Replacer.of(target)).openFor(target, null);
	}

}
