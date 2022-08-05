package com.guillaumevdn.bettinggames.data.user;

import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.tuple.Pair;

/**
 * @author GuillaumeVDN
 */
public final class UserBG {

	private final UUID playerUUID;

	private RWLowerCaseHashMap<Long> lastGameParticipation;
	private boolean winNotificationsToggle;
	private boolean loseNotificationsToggle;

	private RWHashSet<Pair<ItemStack, Integer>> awaitingItems;

	UserBG(UUID playerUUID) {
		this(playerUUID, new RWLowerCaseHashMap<>(5, 1f), true, true, new RWHashSet<>(0));
	}

	public UserBG(UUID playerUUID, RWLowerCaseHashMap<Long> lastGameParticipation, boolean winNotificationsToggle, boolean loseNotificationsToggle, RWHashSet<Pair<ItemStack, Integer>> awaitingItems) {
		this.playerUUID = playerUUID;
		this.lastGameParticipation = lastGameParticipation;
		this.winNotificationsToggle = winNotificationsToggle;
		this.loseNotificationsToggle = loseNotificationsToggle;
		this.awaitingItems = awaitingItems;
	}

	public UUID getUniqueId() {
		return playerUUID;
	}

	public Player getPlayer() {
		return Bukkit.getPlayer(playerUUID);
	}

	// ----- games

	public RWLowerCaseHashMap<Long> getLastGameParticipation() {
		return lastGameParticipation;
	}

	public long getLastParticipation(String gameId) {
		return lastGameParticipation.getOrDefault(gameId, -1L);
	}

	public void setLastGameParticipation(String gameId) {
		lastGameParticipation.put(gameId, System.currentTimeMillis());
		setToSave();
	}

	// ----- settings

	public boolean isWinNotificationsToggle() {
		return winNotificationsToggle;
	}

	public boolean isLoseNotificationsToggle() {
		return loseNotificationsToggle;
	}

	public void setWinNotificationsToggle(boolean winNotificationsToggle) {
		this.winNotificationsToggle = winNotificationsToggle;
		setToSave();
	}

	public void setLoseNotificationsToggle(boolean loseNotificationsToggle) {
		this.loseNotificationsToggle = loseNotificationsToggle;
		setToSave();
	}

	// ----- items

	public RWHashSet<Pair<ItemStack, Integer>> getAwaitingItems() {
		return awaitingItems;
	}

	public void addAwaitingItem(ItemStack keyItem, int amount) {
		awaitingItems.add(Pair.of(keyItem, amount));
		setToSave();
	}

	public void clearAwaitingItems() {
		awaitingItems.clear();
		setToSave();
	}

	// ----- data

	public void setToSave() {
		BoardUsersBG.inst().addCachedToSave(playerUUID);
	}

	// ----- cached operations / process / fetch / etc

	public static void fetch(Player key, Consumer<UserBG> consumer) { BoardUsersBG.inst().fetchValue(key.getUniqueId(), consumer, null, false, true); }
	public static void process(UUID key, Consumer<UserBG> processor) { BoardUsersBG.inst().fetchValue(key, user -> { processor.accept(user); if (Bukkit.getPlayer(key) == null) { BoardUsersBG.inst().disposeCacheElement(BukkitThread.ASYNC, key, null); } }, null, false, true); }
	public static UserBG cachedOrNull(Player key) { return key == null ? null : cachedOrNull(key.getUniqueId()); }
	public static UserBG cachedOrNull(UUID key) { return BoardUsersBG.inst().getCachedValue(key); }
	public static void forCached(Player key, Consumer<UserBG> ifCached) { UserBG user = cachedOrNull(key); if (user != null) { ifCached.accept(user); } }
	public static void forCached(UUID key, Consumer<UserBG> ifCached) { UserBG user = cachedOrNull(key); if (user != null) { ifCached.accept(user); } }
	public static <T> T forCached(Player key, Function<UserBG, T> ifCached, T def) { UserBG user = cachedOrNull(key); return user == null ? def : ifCached.apply(user); }

}
