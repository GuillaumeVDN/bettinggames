package com.guillaumevdn.bettinggames.lib.element;

import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class ElementWinLoseBehavior extends ContainerElement {

	private ElementStringList commands = addStringList("commands", Need.optional(), TextEditorBG.descriptionWinLoseBehaviorCommands);
	private ElementNotify notifyPlayer = addNotify("notify_player", Need.optional(), TextEditorBG.descriptionWinLoseBehaviorNotifyPlayer);
	private ElementNotify notifyBroadcast = addNotify("notify_broadcast", Need.optional(), TextEditorBG.descriptionWinLoseBehaviorNotifyBroadcast);

	public ElementWinLoseBehavior(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- 

	public ElementStringList getCommands() {
		return commands;
	}

	public ElementNotify getNotifyPlayer() {
		return notifyPlayer;
	}

	public ElementNotify getNotifyBroadcast() {
		return notifyBroadcast;
	}

	// ----- perform

	public void perform(OfflinePlayer player, String what) {
		perform(player, what, null);
	}

	public void perform(OfflinePlayer player, String what, Replacer replacerExtra) {
		Replacer replacer = Replacer.of("{player}", () -> player.getName()).with("{what}", () -> what);
		if (replacerExtra != null) {
			replacer = replacer.with(replacerExtra);
		}
		commands.parse(replacer).ifPresentForEach((String cmd) -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd));
		if (player.isOnline()) {
			notifyPlayer.sendAll(player.getPlayer(), replacer);
		}
		notifyBroadcast.sendAll(PlayerUtils.getOnlineStream().filter(pl -> !pl.equals(player)).collect(Collectors.toList()), replacer);
	}

	// ----- editor

	@Override
	public Mat editorIconType() {
		return CommonMats.COMMAND_BLOCK;
	}

}
