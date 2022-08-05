package com.guillaumevdn.bettinggames;

import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.permission.PermissionContainer;

/**
 * @author GuillaumeVDN
 */
public class PermissionBG extends PermissionContainer {

	private static PermissionBG instance = null;
	public static PermissionBG inst() { return instance; }

	public PermissionBG() {
		super(BettingGames.inst());
		instance = this;
	}

	public final Permission bettinggamesAdmin = setAdmin("bettinggames.admin");

	public final Permission bettinggamesCommandDirectmenu = set("bettinggames.command.directmenu");

	public final Permission bettinggamesCommandMenu = set("bettinggames.command.menu");
	public final Permission bettinggamesCommandMenuOthers = set("bettinggames.command.menu.others");

	public final Permission bettinggamesCommandGameMenu = set("bettinggames.command.gamemenu");
	public final Permission bettinggamesCommandGameMenuOthers = set("bettinggames.command.gamemenu.others");

	public final Permission bettinggamesCommandTop = set("bettinggames.command.top");
	public final Permission bettinggamesCommandTopGames = set("bettinggames.command.top.games");

	public final Permission bettinggamesCommandEdit = set("bettinggames.command.edit");

}
