package com.guillaumevdn.bettinggames.lib.game;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.TextEditorBG;
import com.guillaumevdn.bettinggames.lib.game.types.GameActive;
import com.guillaumevdn.bettinggames.lib.game.types.GameHub;
import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.SuperElement;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.ElementTypableElementType;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementPermission;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.time.duration.ElementDuration;

/**
 * @author GuillaumeVDN
 */
public final class ElementGame extends TypableContainerElement<GameType> implements SuperElement {

	private ElementString name = addString("name", Need.required(), TextEditorBG.descriptionGameName);
	private ElementPermission participationPermission = addPermission("participation_permission", Need.optional(), TextEditorBG.descriptionGameParticipationPermission);
	private ElementDuration participationCooldown = addDuration("participation_cooldown", Need.optional(), null, null, TextEditorBG.descriptionGameParticipationCooldown);
	private ElementStringList hubGUICommands = addStringList("hub_gui_commands", Need.optional(), TextEditorBG.descriptionGameHubGUICommands);

	public ElementGame(File file, String id) {
		super(GameTypes.inst(), null, id, Need.optional(), null);
		this.file = file;
	}

	@Override
	protected final ElementTypableElementType<GameType> addType() {
		return add(new ElementGameType(this, "type", TextEditorBG.descriptionGameType));
	}

	public ElementString getName() {
		return name;
	}

	public ElementPermission getParticipationPermission() {
		return participationPermission;
	}

	public ElementDuration getParticipationCooldown() {
		return participationCooldown;
	}

	public ElementStringList getHubGUICommands() {
		return hubGUICommands;
	}

	public boolean canPlay(Player player, boolean notify) {
		Permission permission = participationPermission.parseGeneric().orNull();
		if (permission != null && !permission.has(player)) {
			if (notify) {
				TextGeneric.messageNoPermission.send(player);
			}
			return false;
		}
		return true;
	}

	/** @return true if had active game */
	public boolean refocusPlayerOnActive(Player player) {
		GameActive active = getHub().getActiveGame(player);
		if (active != null) {
			active.refocusPlayer(player);
			return true;
		}
		return false;
	}

	public void refocusActivOnActiveOrOpenHubGUI(Player player, ClickCall fromCall) {
		if (!refocusPlayerOnActive(player)) {
			getHub().getGUI().openFor(player, fromCall);
		}
	}

	// ----- hub

	private transient GameHub hub = null;

	public GameHub<?> getHub() {
		if (hub == null) {
			hub = getType().newHub(this);
			hub.start();
		}
		return hub;
	}

	public void stopHub() {
		if (hub != null) {
			hub.stop();
			hub = null;
		}
	}

	@Override
	public void onTypeChange(GameType oldType, GameType newType) {
		stopHub();
	}

	// ----- super

	private File file;
	private List<String> loadErrors = new ArrayList<>();
	protected YMLConfiguration config = null;

	@Override public GPlugin getPlugin() { return BettingGames.inst(); }
	@Override public File getOwnFile() { return file; }
	@Override public List<String> getLoadErrors() { return Collections.unmodifiableList(loadErrors); }
	@Override public YMLConfiguration getConfiguration() { if (config == null) { reloadConfiguration(); } return config; }
	@Override public String getConfigurationPath() { return ""; }
	@Override public void addLoadError(String error) { loadErrors.add(error); }
	@Override public void reloadConfiguration() { this.config = new YMLConfiguration(getPlugin(), file); }

}
