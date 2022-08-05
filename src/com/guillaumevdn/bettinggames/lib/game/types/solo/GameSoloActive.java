package com.guillaumevdn.bettinggames.lib.game.types.solo;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.bettinggames.data.user.UserBG;
import com.guillaumevdn.bettinggames.lib.game.types.GameActive;
import com.guillaumevdn.bettinggames.lib.game.types.GameHub;

/**
 * @author GuillaumeVDN
 */
public abstract class GameSoloActive extends GameActive {

	private boolean stopped = false;
	private final OfflinePlayer player;

	public GameSoloActive(GameHub hub, OfflinePlayer player) {
		super(hub);
		this.player = player;
	}

	public final boolean isStopped() {
		return stopped;
	}

	public OfflinePlayer getPlayer() {
		return player;
	}

	// ----- game control

	@Override
	public void cancel() {
		stopped = true;
	}

	public void stopNormally() {
		stopped = true;

		// set last participation
		UserBG.process(player.getUniqueId(), user -> user.setLastGameParticipation(getHub().getGameElement().getId()));
	}

}
