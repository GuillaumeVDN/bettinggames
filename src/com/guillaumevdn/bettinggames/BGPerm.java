package com.guillaumevdn.bettinggames;

import com.guillaumevdn.gcore.lib.Perm;

public class BGPerm {

	public static final Perm BETTINGGAMES_ROOT = new Perm(null, "bettinggames.*");
	public static final Perm BETTINGGAMES_ADMIN = new Perm(BETTINGGAMES_ROOT, "bettinggames.admin");

	public static final Perm BETTINGGAMES_COMMAND_ROOT = new Perm(BETTINGGAMES_ROOT, "bettinggames.command.*");

	public static final Perm BETTINGGAMES_COMMAND_MENU = new Perm(BETTINGGAMES_COMMAND_ROOT, "bettinggames.command.menu");
	public static final Perm BETTINGGAMES_COMMAND_MENUOTHERS = new Perm(BETTINGGAMES_COMMAND_ROOT, "bettinggames.command.menu.others");
	public static final Perm BETTINGGAMES_COMMAND_TOP = new Perm(BETTINGGAMES_COMMAND_ROOT, "bettinggames.command.top");
	public static final Perm BETTINGGAMES_COMMAND_WITHDRAW = new Perm(BETTINGGAMES_COMMAND_ROOT, "bettinggames.command.withdraw");

}
