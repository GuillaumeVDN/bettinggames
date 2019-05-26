package com.guillaumevdn.bettinggames.gui;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.game.Game;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.gui.ClickTolerance;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;

// TODO : personalized GUI like in QC (so 'offlineplayer target' param in constructor) with like stats and some placeholders whatever
public class BgGUI extends GUI {

	// fields and constructors
	private BgGUISettings settings;

	public BgGUIItem getContent(String id) {
		for (BgGUIItem item : settings.getContent()) {
			if (item.getId().equals(id)) {
				return item;
			}
		}
		return null;
	}

	public BgGUI(final BgGUISettings settings) {
		super(BettingGames.inst(), settings.getName(), settings.getSize(), GUI.SLOTS_0_TO_53, true, ClickTolerance.ONLY_TOP, BettingGames.inst().getGuiManager().ITEM_PAGE_PREVIOUS, null/*TODO : add item page previous empty*/, BettingGames.inst().getGuiManager().ITEM_PAGE_NEXT, null);
		this.settings = settings;

		// add content
		for (final BgGUIItem guiItem : settings.getContent()) {

			// link
			if (guiItem.getLink() != null) {
				setRegularItem(new ClickeableItem(guiItem.getItemData().cloneWithId(UUID.randomUUID().toString().split("-")[0] + "_link_" + guiItem.getLink())) {
					@Override
					public boolean onClick(final Player player, final ClickType clickType, final GUI gui, final int pageIndex) {
						BgGUI linkGUI = BettingGames.inst().getGuiManager().getNewGUI(guiItem.getLink());
						if (linkGUI == null) {
							BettingGames.inst().warning("Trying to open GUI " + guiItem.getLink() + " but doesn't exist (from gui " + settings.getId() + ")");
						} else {
							linkGUI.open(player);
						}
						return true;
					}
				});
			}

			// game
			else if (guiItem.getGame() != null) {
				setRegularItem(new ClickeableItem(guiItem.getItemData().cloneWithId(UUID.randomUUID().toString().split("-")[0] + "_game_" + guiItem.getGame())) {
					@Override
					public boolean onClick(final Player player, final ClickType clickType, final GUI gui, final int pageIndex) {
						String id = guiItem.getGame().toLowerCase();
						Game game = BettingGames.inst().getGameManager().getGames().get(id);
						if (game == null) {
							BettingGames.inst().warning("Trying to open game GUI " + id + " but doesn't exist (from gui " + settings.getId() + ")");
						} else {
							if (game.getPermission() != null ? game.getPermission().has(player) : true) {
								game.getMainGUI().open(player);
							} else {
								GLocale.MSG_GENERIC_NOPERMISSION.send(player, "{plugin}", BettingGames.inst().getName());
							}
						}
						return true;
					}
				});
			}

			// commands
			else if (guiItem.getCommands() != null) {
				setRegularItem(new ClickeableItem(guiItem.getItemData().cloneWithId(UUID.randomUUID().toString().split("-")[0] + "_commands_" + guiItem.getId())) {
					@Override
					public boolean onClick(final Player player, final ClickType clickType, final GUI gui, final int pageIndex) {
						for (String command : guiItem.getCommands()) {
							Bukkit.dispatchCommand(player, command);
						}
						player.closeInventory();
						return true;
					}
				});
			}

			// ranking GUI
			else if (guiItem.getRankingGamesTypes() != null) {
				setRegularItem(new ClickeableItem(guiItem.getItemData().cloneWithId(UUID.randomUUID().toString().split("-")[0] + "_commands_" + guiItem.getId())) {
					@Override
					public boolean onClick(final Player player, final ClickType clickType, final GUI gui, final int pageIndex) {
						RankingGUI rankingGUI = new RankingGUI(player, guiItem.getRankingGamesTypes(), guiItem.getRankingLimit(), guiItem.getRankingName());
						rankingGUI.open(player);
						return true;
					}
				});
			}

			// regular item
			else {
				setRegularItem(new ClickeableItem(guiItem.getItemData()));
			}
		}

		// update
		if (getPages().isEmpty()) createPage();
	}

	@Override
	public void open(Player player) {
		super.open(player);
		BettingGames.inst().getLastGUIs().put(player, this);
	}

	@Override
	public void open(Player player, int pageIndex) {
		super.open(player, pageIndex);
		BettingGames.inst().getLastGUIs().put(player, this);
	}

}
