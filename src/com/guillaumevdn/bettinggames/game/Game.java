package com.guillaumevdn.bettinggames.game;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.bettinggames.util.Bet;
import com.guillaumevdn.gcore.lib.Perm;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.versioncompat.sound.Sound;

public abstract class Game {

	// fields and constructor
	protected String id;
	protected GameType type;
	protected String guiName = "gui";
	protected GUI mainGUI;
	protected String mainGUIName = "gui";
	protected Sound animationSound = null, winSound = Sound.ENTITY_PLAYER_LEVELUP, loseSound = Sound.BLOCK_ANVIL_BREAK;
	protected BigDecimal betLimit, betMinMoney;
	protected List<String> customCommands = new ArrayList<String>();
	protected int participationCooldown = -1;
	protected Perm permission = null;
	protected Text winBroadcastMessage = null;
	protected List<String> winCommands = null;
	protected List<String> loseCommands = null;
	private boolean betMoney, betItems;
	protected Map<UUID, Map<String, Bet>> players = new HashMap<UUID, Map<String, Bet>>();

	public Game(GameType type, String id) {
		this.id = id;
		this.type = type;
	}

	// settings
	public String loadSettings(YMLConfiguration config, String path) {
		String error = null;
		// main gui name
		if (config.contains(path + ".main_gui_name")) {
			this.mainGUIName = config.getStringFormatted(path + ".main_gui_name", "Game " + path);
		} else {
			if (error == null) error = "missing setting 'main_gui_namr'";
		}
		// gui name
		if (config.contains(path + ".gui_name")) {
			this.guiName = config.getStringFormatted(path + ".gui_name", "Game " + path);
		} else {
			if (error == null) error = "missing setting 'gui_name'";
		}
		// animation sound
		if (config.contains(path + ".animation_sound")) {
			this.animationSound = config.getEnumValue(path + ".animation_sound", Sound.class, (String) null);
			if (animationSound == null) if (error == null) error = "unknown animation sound '" + config.getString(path + ".animation_sound", null) + "'";
		}
		// win sound
		if (config.contains(path + ".win_sound")) {
			this.winSound = config.getEnumValue(path + ".win_sound", Sound.class, (String) null);
			if (winSound == null) if (error == null) error = "unknown win sound '" + config.getString(path + ".win_sound", null) + "'";
		}
		// lose sound
		if (config.contains(path + ".lose_sound")) {
			this.loseSound = config.getEnumValue(path + ".lose_sound", Sound.class, (String) null);
			if (loseSound == null) if (error == null) error = "unknown lose sound '" + config.getString(path + ".lose_sound", null) + "'";
		}
		// bet limit
		this.betLimit = new BigDecimal(config.getString(path + ".bet_limit", "1"));
		if (betLimit.compareTo(BigDecimal.ONE) < 0) if (error == null) error = "bet limit must be at least 1.0";
		// bet min money
		this.betMinMoney = new BigDecimal(config.getString(path + ".bet_min_money", "1"));
		if (betMinMoney.compareTo(BigDecimal.ZERO) < 0) if (error == null) error = "bet min money must be at least 0.0";
		// commands
		if (config.contains(path + ".open_commands")) {
			for (String command : config.getListFormatted(path + ".open_commands", Utils.emptyList())) {
				customCommands.add(command.toLowerCase());
			}
		}
		// cooldown
		this.participationCooldown = config.getInt(path + ".participation_cooldown", -1);
		// permission
		if (config.contains(path + ".permission")) {
			permission = new Perm(null, config.getString(path + ".permission", null));
		}
		// win broadcast message
		if (config.contains(path + ".win_broadcast_message")) {
			winBroadcastMessage = new Text("en_US", config.getListFormatted(path + ".win_broadcast_message", null));
		}
		// win commands
		if (config.contains(path + ".win_commands")) {
			winCommands = config.getListFormatted(path + ".win_commands", null);
		}
		// lose commands
		if (config.contains(path + ".lose_commands")) {
			winCommands = config.getListFormatted(path + ".win_commands", null);
		}
		// bet money
		betMoney = config.getBoolean(path + ".bet_money", true);
		// bet items
		betItems = config.getBoolean(path + ".bet_items", true);
		return error;
	}

	// getters
	public String getId() {
		return id;
	}

	public GameType getType() {
		return type;
	}

	public String getGuiName() {
		return guiName;
	}

	public GUI getMainGUI() {
		return mainGUI;
	}

	public Sound getAnimationSound() {
		return animationSound;
	}

	public Sound getWinSound() {
		return winSound;
	}

	public Sound getLoseSound() {
		return loseSound;
	}

	public BigDecimal getBetLimit() {
		return betLimit;
	}

	public BigDecimal getBetMinMoney() {
		return betMinMoney;
	}

	public List<String> getCustomCommands() {
		return customCommands;
	}
	
	public int getParticipationCooldown() {
		return participationCooldown;
	}

	public Perm getPermission() {
		return permission;
	}
	
	public Text getWinBroadcastMessage() {
		return winBroadcastMessage;
	}
	
	public List<String> getWinCommands() {
		return winCommands;
	}
	
	public List<String> getLoseCommands() {
		return loseCommands;
	}

	public boolean isBetItems() {
		return betItems;
	}

	public boolean isBetMoney() {
		return betMoney;
	}

	public Map<UUID, Map<String, Bet>> getPlayers() {
		return players;
	}

	public Bet getBet(UUID player) {
		return getBet(player, "bet");
	}

	public Bet getBet(OfflinePlayer player) {
		return getBet(player, "bet");
	}

	public Bet getBet(OfflinePlayer player, String betId) {
		return getBet(player.getUniqueId(), betId);
	}

	public Bet getBet(UUID player, String betId) {
		Map<String, Bet> bets = getBets(player);
		if (!bets.containsKey(betId)) {
			bets.put(betId, new Bet());
		}
		return bets.get(betId);
	}

	public Map<String, Bet> getBets(OfflinePlayer player) {
		return getBets(player.getUniqueId());
	}

	public Map<String, Bet> getBets(UUID player) {
		if (!players.containsKey(player)) {
			players.put(player, new HashMap<String, Bet>());
		}
		return players.get(player);
	}

	// abstract methods
	public abstract void initializeMainGUI();
	public abstract void updateMainGUIPlayerItem(OfflinePlayer player);
	public abstract void cancel(OfflinePlayer player);
	public abstract void cancelAll(boolean onDisable);
	public abstract boolean allowCommandQuickBet();

}
