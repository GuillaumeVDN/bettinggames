package com.guillaumevdn.bettinggames.data;

import java.io.File;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.BettingGames;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataBoard;
import com.guillaumevdn.gcore.lib.data.mysql.Query;
import com.guillaumevdn.gcore.lib.util.Utils;

public class BGUserBoard extends DataBoard<BGUser> {

	// fields
	Map<UUID, BGUser> online = new HashMap<UUID, BGUser>();

	// methods
	public Map<UUID, BGUser> getAll() {
		return Collections.unmodifiableMap(online);
	}

	@Override
	public BGUser getElement(Object param) {
		if (param instanceof OfflinePlayer) {
			return online.get(((OfflinePlayer) param).getUniqueId());
		} else if (param instanceof UUID) {
			return online.get((UUID) param);
		} else if (param instanceof UserInfo) {
			UserInfo user = (UserInfo) param;
			return user.isCurrentProfile() ? online.get(user.getUniqueId()) : null;
		}
		throw new IllegalArgumentException("param type " + param.getClass() + " isn't allowed");
	}

	public void pullOnline() {
		for (Player pl : Utils.getOnlinePlayers()) {
			UUID uuid = pl.getUniqueId();
			if (!online.containsKey(uuid)) {
				online.put(uuid, new BGUser(new UserInfo(pl.getUniqueId())));
			}
		}
		pullAsync(online.values(), null);
	}

	// data
	@Override
	public BGDataManager getDataManager() {
		return BettingGames.inst().getData();
	}

	@Override
	protected final File getJsonFile(BGUser element) {
		return new File(GCore.inst().getUserDataRootFolder() + "/" + element.getDataId() + "/bettinggames_user.json");
	}

	@Override
	protected final void jsonPull() {
		throw new UnsupportedOperationException();// can't pull the whole user board
	}

	@Override
	protected final void jsonDelete() {
		File root = GCore.inst().getUserDataRootFolder();
		if (root.exists() && root.isDirectory()) {
			for (File userRoot : root.listFiles()) {
				if (userRoot.exists() && userRoot.isDirectory()) {
					File user = new File(userRoot.getPath() + "/bettinggames_user.json");
					if (user.exists()) {
						user.delete();
					}
				}
			}
		}
	}

	// MySQL
	@Override
	protected final String getMySQLTable() {
		return "bettinggames_users";
	}

	@Override
	protected final Query getMySQLInitQuery() {
		return new Query("CREATE TABLE IF NOT EXISTS `" + getMySQLTable() + "`("
				+ "id VARCHAR(100) NOT NULL,"
				+ "item_withdrawal LONGTEXT NOT NULL,"
				+ "PRIMARY KEY(id)"
				+ ") ENGINE=InnoDB DEFAULT CHARSET=?;", "utf8");
	}

	@Override
	protected final void mysqlPull() throws SQLException {
		throw new UnsupportedOperationException();// can't pull the whole user board
	}

	@Override
	protected final void mysqlDelete() {
		getDataManager().performMySQLUpdateQuery(new Query("DELETE FROM `" + getMySQLTable() + "`;"));
	}

}
