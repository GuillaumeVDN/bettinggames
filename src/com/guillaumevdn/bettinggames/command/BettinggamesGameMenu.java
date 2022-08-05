package com.guillaumevdn.bettinggames.command;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.PermissionBG;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.command.ArgumentGame;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPlayer;
import com.guillaumevdn.gcore.lib.object.NeedType;

public class BettinggamesGameMenu extends Subcommand {

	private ArgumentPlayer argumentTarget = addArgumentPlayer(NeedType.OPTIONAL, false, PermissionBG.inst().bettinggamesCommandGameMenuOthers, TextGeneric.commandParameterUsageTarget, true);
	private ArgumentGame argumentGame = addArgument(new ArgumentGame(NeedType.REQUIRED, false, null, TextBG.commandParameterUsageGame));

	public BettinggamesGameMenu() {
		super(false, PermissionBG.inst().bettinggamesCommandGameMenu, TextBG.commandDescriptionBettinggamesGameMenu, ConfigBG.commandsAliasesGameMenu);
	}

	@Override
	public void perform(CommandCall call) {
		Player target = argumentTarget.get(call);
		if (target == null) {
			return;
		}

		ElementGame game = argumentGame.get(call);
		game.refocusActivOnActiveOrOpenHubGUI(target, null);
	}

}
