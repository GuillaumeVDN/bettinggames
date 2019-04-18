package com.guillaumevdn.bettinggames.command;

import org.bukkit.Bukkit;

import com.guillaumevdn.bettinggames.BGPerm;
import com.guillaumevdn.bettinggames.BettingGames;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.CommandRoot;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ArgRoot extends CommandRoot {

	// constructor
	public ArgRoot() {
		super(BettingGames.inst(), Utils.asList("bettinggames", "betgames", "betting", "bet", "bg", "casino"), null, null, false);
	}

	// methods
	@Override
	public void perform(CommandCall call) {
		if (call.senderIsPlayer() && BGPerm.BETTINGGAMES_COMMAND_MENU.has(call.getSender())) {
			Bukkit.dispatchCommand(call.getSender(), "bettinggames menu");
		} else {
			showHelp(call.getSender());
		}
	}

}
