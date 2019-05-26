package com.guillaumevdn.bettinggames.command;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BGPerm;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.data.BGUser;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ArgWithdraw extends CommandArgument {

	// constructor
	public ArgWithdraw() {
		super(BettingGames.inst(), Utils.asList("withdraw", "takeitems", "items", "loot"), "withdraw your won items", BGPerm.BETTINGGAMES_COMMAND_WITHDRAW, true);
	}

	// methods
	@Override
	public void perform(CommandCall call) {
		// create GUI
		GUI gui = new GUI(BettingGames.inst(), BGLocale.GUI_BETTINGGAMES_WITHDRAWALNAME.getLine(), 54, GUI.SLOTS_0_TO_53) {
			@Override
			protected boolean onClose(List<Player> players, int pageIndex) {
				for (Player pl : players) {
					BGUser user = BettingGames.inst().getData().getUsers().getElement(pl);
					if (user != null) {
						user.pushAsync();
					}
				}
				return false;
			}
		};
		// add items
		Player player = call.getSenderAsPlayer();
		final BGUser user = BettingGames.inst().getData().getUsers().getElement(player);
		for (final ItemStack item : user.getItemWithdrawal()) {
			final String id = "item_" + UUID.randomUUID().toString().split("-")[0];
			final ItemData itemData = new ItemData(id, item);
			gui.setRegularItem(new ClickeableItem(itemData) {
				@Override
				public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					// withdraw item
					user.removeItemWithdrawal(item);
					gui.removeRegularItem(id);
					// give item
					itemData.give(player);
					// return
					return true;
				}
			});
		}
		// open GUI
		gui.open(call.getSenderAsPlayer());
	}

}
