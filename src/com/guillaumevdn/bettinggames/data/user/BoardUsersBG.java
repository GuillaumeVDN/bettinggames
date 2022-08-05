package com.guillaumevdn.bettinggames.data.user;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyed;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyedJson;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyedSQL;
import com.guillaumevdn.gcore.lib.data.board.keyed.KeyedBoardRemote;
import com.guillaumevdn.gcore.lib.data.sql.SQLHandler;
import com.guillaumevdn.gcore.lib.data.sql.SQLiteHandler;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;

/**
 * @author GuillaumeVDN
 */
public class BoardUsersBG extends KeyedBoardRemote<UUID, UserBG> {

	private static BoardUsersBG instance = null;
	public static BoardUsersBG inst() { return instance; }

	public BoardUsersBG() {
		super(BettingGames.inst(), "bettinggames_users_v2", UserBG.class, 20 * 60);
		instance = this;
	}

	// ----------------------------------------------------------------------------------------------------
	// data
	// ----------------------------------------------------------------------------------------------------

	@Override
	protected void onInitialized() {
		pullOnline();
	}

	public void pullOnline() {
		Set<UUID> keys = new HashSet<>();
		for (Player player : PlayerUtils.getOnline()) {
			keys.add(player.getUniqueId());
		}
		pullElements(BukkitThread.ASYNC, keys, null);
	}

	@Override
	protected void pulledElement(BukkitThread thread, UUID reference, UserBG value) {
		// no value ; create it
		UserBG user = getCachedValue(reference);
		if (user == null) {
			putValue(reference, user = new UserBG(reference), null, true);
		}

		// give awaiting items if online
		Player player = Bukkit.getPlayer(user.getUniqueId());
		if (player != null) {
			user.getAwaitingItems().forEach((pair) -> ItemUtils.give(player, pair.getA(), pair.getB(), true));
			user.clearAwaitingItems();
		}
	}

	@Override
	protected void beforeDisposeCacheElement(BukkitThread thread, UUID reference, UserBG value) {
		// not loaded
		UserBG user = getCachedValue(reference);
		if (user == null) {
			return;
		}
	}

	// ----------------------------------------------------------------------------------------------------
	// json
	// ----------------------------------------------------------------------------------------------------

	@Override
	protected ConnectorKeyed<UUID, UserBG> createConnectorJson() {
		return new ConnectorKeyedJson<UUID, UserBG>(this) {
			@Override
			public File getRoot() {
				return BettingGames.inst().getDataFile("data_v2/users/");
			}

			@Override
			public File getFile(UUID key) {
				return BettingGames.inst().getDataFile("data_v2/users/" + key + ".json");
			}

			@Override
			public UUID getKey(File file) {
				return ObjectUtils.uuidOrNull(FileUtils.getSimpleName(file));
			}
		};
	}

	// ----------------------------------------------------------------------------------------------------
	// mysql
	// ----------------------------------------------------------------------------------------------------

	private ConnectorKeyedSQL<UUID, UserBG> createConnectorSQL(SQLHandler handler) {
		return new ConnectorKeyedSQL<UUID, UserBG>(this, handler) {
			@Override
			public String keyName() {
				return "user_uuid";
			}

			@Override
			protected UUID decodeKey(String raw) {
				return UUID.fromString(raw);  // row can't contain an invalid UUID, since the query was built from a valid UUID object
			}

			@Override
			protected UserBG decodeValue(String jsonData) {
				return BettingGames.inst().getGson().fromJson(jsonData, UserBG.class);
			}

			@Override
			protected String encodeValue(UserBG value) {
				return BettingGames.inst().getGson().toJson(value);
			}
		};
	}

	@Override
	protected ConnectorKeyed<UUID, UserBG> createConnectorMySQL() {
		return createConnectorSQL(GCore.inst().getMySQLHandler());
	}

	@Override
	protected ConnectorKeyed<UUID, UserBG> createConnectorSQLite() {
		return createConnectorSQL(new SQLiteHandler(BettingGames.inst().getDataFile("data_v2/users.sqlite.db")));
	}

}
