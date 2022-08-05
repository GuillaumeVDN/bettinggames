package com.guillaumevdn.bettinggames.lib.command;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.GamesContainer;
import com.guillaumevdn.gcore.lib.command.argument.SuperElementArgument;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ArgumentGame extends SuperElementArgument<ElementGame, GamesContainer> {

	public ArgumentGame(NeedType need, boolean playerOnly, Permission permission, Text usage) {
		super(ConfigBG.games, need, playerOnly, permission, usage);
	}

}
