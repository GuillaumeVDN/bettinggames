package com.guillaumevdn.bettinggames.data;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.BGLocale;
import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataElement;
import com.guillaumevdn.gcore.lib.data.mysql.Query;
import com.guillaumevdn.gcore.lib.util.Utils;

public class BGUser extends DataElement {
	
	// get
	public static BGUser get(Object param) {
		return BettingGames.inst().getData().getUsers().getElement(param);
	}

	// fields and constructor
	private UserInfo user;
	private List<ItemStack> itemWithdrawal = new ArrayList<>();
	private Map<String, Long> lastParticipation = new HashMap<>();

	BGUser(UserInfo user) {
		this.user = user;
	}

	// getters
	public UserInfo getUser() {
		return user;
	}

	public List<ItemStack> getItemWithdrawal() {
		return Collections.unmodifiableList(itemWithdrawal);
	}

	public void addItemWithdrawal(ItemStack item, boolean save) {
		itemWithdrawal.add(item);
		if (save) pushAsync();
	}

	/**
	 * This method doesn't push the data to disk/database
	 */
	public void removeItemWithdrawal(ItemStack item) {
		if (itemWithdrawal.contains(item)) {
			itemWithdrawal.remove(item);
			// don't push here, we do it in the withdrawal method
		}
	}

	public void notifyWithdrawal() {
		Player player = user.toPlayer();
		if (player != null && !itemWithdrawal.isEmpty()) {
			BGLocale.MSG_BETTINGGAMES_WITHDRAWALREMINDER.send(player, "{items}", itemWithdrawal.size(), "{plural}", Utils.getPlural(itemWithdrawal.size()));
		}
	}

	public Map<String, Long> getLastParticipation() {
		return lastParticipation;
	}

	public boolean ensureCanParticipate(String gameId, int cooldown, Player notify) {
		if (cooldown <= 0) {
			return true;
		}
		Long last = lastParticipation.get(gameId.toLowerCase());
		if (last == null) {
			return true;
		}
		long millis = Utils.getSecondsInMillis(cooldown), diff = System.currentTimeMillis() - last;
		if (diff < millis) {
			if (notify != null) {
				GLocale.MSG_GENERIC_COOLDOWN.send(notify, "{time}", Utils.formatDurationMillis(millis - diff));
			}
			return false;
		}
		return true;
	}
	
	public void setLastParticipation(String gameId, long last, boolean push) {
		lastParticipation.put(gameId.toLowerCase(), last);
		if (push) pushAsync();
	}

	// data
	@Override
	protected final BGUserBoard getBoard() {
		return BettingGames.inst().getData().getUsers();
	}

	@Override
	protected final String getDataId() {
		return user.toString();
	}

	private static final class JsonData {
		private final List<ItemStack> itemWithdrawal;
		private JsonData(BGUser user) {
			this.itemWithdrawal = user.itemWithdrawal;
		}
	}

	@Override
	protected final void jsonPull() {
		File file = getBoard().getJsonFile(this);
		JsonData data = Utils.loadFromGson(JsonData.class, file, true);
		if (data != null) {
			// reset cache and replace
			itemWithdrawal.clear();
			itemWithdrawal.addAll(data.itemWithdrawal);
		}
	}

	@Override
	protected final void jsonPush() {
		File file = getBoard().getJsonFile(this);
		Utils.saveToGson(new JsonData(this), file);
	}

	@Override
	protected final void jsonDelete() {
		File file = getBoard().getJsonFile(this);
		if (file.exists()) {
			file.delete();
		}
	}

	// MySQL
	@Override
	protected final void mysqlPull(ResultSet set) throws SQLException {
		// reset cache
		itemWithdrawal.clear();
		// replace
		for (String raw : Utils.split(",,,", set.getString("item_withdrawal"), false)) {
			itemWithdrawal.add(Utils.unserializeItem(raw));
		}
	}

	@Override
	protected Query getMySQLPullQuery() {
		return new Query("SELECT * FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

	@Override
	protected final Query getMySQLPushQuery() {
		String rawItems = "";
		for (ItemStack item : itemWithdrawal) {
			rawItems += Utils.serializeItem(item) + ",,,";
		}
		if (!rawItems.isEmpty()) rawItems = rawItems.substring(0, rawItems.length() - 3);
		return new Query("REPLACE INTO `" + getBoard().getMySQLTable() + "`(`id`,`item_withdrawal``) VALUES(?,?);", getDataId(), rawItems);
	}

	@Override
	protected final Query getMySQLDeleteQuery() {
		return new Query("DELETE FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

}
