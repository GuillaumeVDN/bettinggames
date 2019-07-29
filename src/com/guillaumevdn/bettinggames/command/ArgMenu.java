package com.guillaumevdn.bettinggames.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.BGPerm;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.game.Game;
import com.guillaumevdn.bettinggames.gui.BgGUI;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.messenger.Messenger;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ArgMenu extends CommandArgument {

	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", BGPerm.BETTINGGAMES_COMMAND_MENUOTHERS, true, false);
	private static final Param paramMenu = new Param(Utils.asList("menu", "m"), "name", null, true, false);
	private static final Param paramGame = new Param(Utils.asList("game", "g"), "name", null, true, false);

	public ArgMenu() {
		super(BettingGames.inst(), Utils.asList("menu", "see"), "open casino menu", BGPerm.BETTINGGAMES_COMMAND_MENU, false, paramPlayer, paramMenu, paramGame);
	}

	@Override
	public void perform(CommandCall call) {
		CommandSender sender = call.getSenderAsPlayer();
		Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			boolean self = sender.getName().equalsIgnoreCase(target.getName());
			// game
			if (paramGame.has(call)) {
				String gameId = paramGame.getString(call);
				if (gameId != null) {
					Game game = BettingGames.inst().getGameManager().getGames().get(gameId);
					if (game == null) {
						sender.sendMessage(Messenger.Level.SEVERE_ERROR.format(BettingGames.inst().getName(), "Could not find any game with id '" + gameId + "'."));
						BettingGames.inst().warning("Trying to open game GUI " + gameId + " but doesn't exist (from command, sender " + sender.getName() + " " + (!self ? ", target " + target.getName() : "") + ")");
					} else {
						if (game.getPermission() != null ? game.getPermission().has(target) : true) {
							game.getMainGUI().open(target);
						} else {
							GLocale.MSG_GENERIC_NOPERMISSION.send(target, "{plugin}", BettingGames.inst().getName());
						}
					}
				}
				return;
			}
			// menu
			String id = paramMenu.has(call) ? paramMenu.getString(call) : "main_gui";
			if (id != null) {
				// open
				BgGUI gui = BettingGames.inst().getGuiManager().getNewGUI(id);
				if (gui == null) {
					sender.sendMessage(Messenger.Level.SEVERE_ERROR.format(BettingGames.inst().getName(), "Could not find any gui with id '" + id + "'."));
					BettingGames.inst().warning("Trying to open GUI " + id + " but doesn't exist (from command, sender " + sender.getName() + " " + (!self ? ", target " + target.getName() : "") + ")");
				} else {
					gui.open(target);
				}
			}
		}
	}

}
