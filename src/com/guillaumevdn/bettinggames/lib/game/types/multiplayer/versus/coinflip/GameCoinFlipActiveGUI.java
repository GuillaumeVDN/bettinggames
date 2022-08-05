package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.versus.coinflip;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.IntegerPair;

/**
 * @author GuillaumeVDN
 */
public class GameCoinFlipActiveGUI extends ActiveExtraElementGUI {

	private final GameCoinFlipActive game;
	private final List<Integer> playerSlots;
	private final int activePlayerSlot;
	private final ElementGUIItem guiItemPlayer;

	public GameCoinFlipActiveGUI(GameCoinFlipActiveGUIElement element, GameCoinFlipActive game, Replacer replacer) {
		super(element, replacer, Option.DONT_UNREGISTER_ON_CLOSE);

		this.game = game;
		this.playerSlots = element.getPlayerSlots().parseGeneric().orEmptyList();
		this.activePlayerSlot = element.getActivePlayerSlot().directParseOrElse(Replacer.GENERIC, playerSlots.isEmpty() ? -1 : playerSlots.get(0));
		this.guiItemPlayer = element.getItemPlayer();

		if (playerSlots.isEmpty()) {
			game.cancel();
			return;
		}
	}

	public OfflinePlayer getCurrentWinner() {
		GUIItem item = getPersistentItem(activePlayerSlot);
		if (item != null && item.getId().startsWith("player_")) {
			return Bukkit.getOfflinePlayer(item.getId().substring("player_".length(), item.getId().lastIndexOf('_')));
		}
		return null;
	}

	public void updatePlayers() {
		// shift existing players
		for (int i = 0; i < playerSlots.size(); ++i) {
			if (i + 1 < playerSlots.size()) {
				int slot = playerSlots.get(i);
				GUIItem next = getPersistentItem(playerSlots.get(i + 1));
				if (next != null && next.getId().startsWith("player_")) {
					next.setPreferredLocations(CollectionUtils.asList(IntegerPair.of(-1, slot)));
					removePersistentItem(next);
					removePersistentItem(slot);
					setPersistentItem(next);
				}
			}
		}

		// generate new player at end
		OfflinePlayer newCurrent = CollectionUtils.random(game.getPlayers());
		setPlayerHead(newCurrent, playerSlots.get(playerSlots.size() - 1));
	}

	private void setPlayerHead(OfflinePlayer player, int slot) {
		final Replacer rep = Replacer
				.of("{player}", () -> player.getName())
				.with("{bet}", () -> game.getBetDefault(player).describe());
		setPersistentItem(new GUIItem("player_" + player.getName() + "_" + StringUtils.generateRandomAlphanumericString(5), slot, guiItemPlayer.directParseOrNull("icon", rep)));
	}

}
