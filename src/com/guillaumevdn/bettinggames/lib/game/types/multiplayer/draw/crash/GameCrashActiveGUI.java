package com.guillaumevdn.bettinggames.lib.game.types.multiplayer.draw.crash;

import java.util.Set;
import java.util.function.Consumer;

import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.ExtraElementGUIItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class GameCrashActiveGUI extends ActiveExtraElementGUI {

	private final GameCrashActive game;
	private final ItemStack guiItemPlayerActive, guiItemPlayerStopped;

	public GameCrashActiveGUI(GameCrashActiveGUIElement element, GameCrashActive game, Replacer replacer) {
		super(element, replacer, Option.DONT_UNREGISTER_ON_CLOSE);

		this.game = game;
		this.guiItemPlayerActive = element.getItemPlayerActive().directParseOrNull("icon", Replacer.GENERIC);
		this.guiItemPlayerStopped = element.getItemPlayerStopped().directParseOrNull("icon", Replacer.GENERIC);

		addItem(new ExtraElementGUIItemHolder(element.getItemValue()) {
			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
				itemIcon = getReplacer().cloneReplacer().with("{value}", () -> game.getValue()).parse(itemIcon);

				callback.accept(itemIcon, placeholders, 1, call -> {
					game.onPlayerClickStop(call.getClicker());
				});
			}
		});
	}

	public void updatePlayerHead(OfflinePlayer player) {
		final String itemId = "player_" + player.getName();
		final Replacer rep = Replacer.of("{player}", () -> player.getName());
		final Double stoppedAt = game.getStopped().get(player);

		if (stoppedAt != null) {
			if (guiItemPlayerStopped != null) {
				setRegularItem(new GUIItem(itemId, rep.with("{value}", () -> stoppedAt).parse(guiItemPlayerStopped)));
			}
		} else {
			if (guiItemPlayerActive != null) {
				setRegularItem(new GUIItem(itemId, rep.parse(guiItemPlayerActive)));
			}
		}
	}

}
