package com.guillaumevdn.bettinggames.lib.serialization.adapter;

import java.util.UUID;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.data.user.UserBG;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.serialization.adapter.DataAdapter;
import com.guillaumevdn.gcore.lib.serialization.data.DataIO;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;

/**
 * @author GuillaumeVDN
 */
public final class AdapterUserBG extends DataAdapter<UserBG> {

	public static final AdapterUserBG INSTANCE = new AdapterUserBG();

	private AdapterUserBG() {
		super(UserBG.class, 1);
	}

	@Override
	public void write(UserBG user, DataIO writer) throws Throwable {
		writer.write("uuid", user.getUniqueId());

		writer.writeObject("lastGameParticipation", w -> user.getLastGameParticipation().forEach((id, last) -> w.write(id, last)));
		writer.write("winNotificationsToggle", user.isWinNotificationsToggle());
		writer.write("loseNotificationsToggle", user.isLoseNotificationsToggle());

		writer.writeObjectOrThrow("awaitingItems", listWriter -> {
			WrapperInteger id = WrapperInteger.of(0);
			user.getAwaitingItems().forEachThrowable(pair -> {
				listWriter.writeObjectOrThrow("" + id.alter(1), w -> {
					w.write("item", pair.getA());
					w.write("amount", pair.getB());
				});
			});
		});
	}

	@Override
	public UserBG read(int version, DataIO reader) throws Throwable {
		if (version == 1) {
			UUID uuid = reader.readSerialized("uuid", UUID.class);

			RWLowerCaseHashMap<Long> lastGameParticipation = reader.readSimpleMap("lastGameParticipation", String.class, new RWLowerCaseHashMap<>(5, 1f), (key, keyDeserialized, r) -> r.readLong(key));
			boolean winNotificationsToggle = reader.readBoolean("winNotificationsToggle");
			boolean loseNotificationsToggle = reader.readBoolean("loseNotificationsToggle");

			RWHashSet<Pair<ItemStack, Integer>> awaitingItems = reader.readObjectOrThrow("awaitingItems", listReader -> {
				RWHashSet<Pair<ItemStack, Integer>> result = new RWHashSet<>(listReader.getKeys().size());
				for (String key : listReader.getKeys()) {
					result.add(listReader.readObjectOrThrow(key, r -> {
						return Pair.of(r.readItem("item"), r.readInteger("amount"));
					}));
				}
				return result;
			});
			if (awaitingItems == null) awaitingItems = new RWHashSet<>(0);

			return new UserBG(uuid, lastGameParticipation, winNotificationsToggle, loseNotificationsToggle, awaitingItems);
		}
		throw new IllegalArgumentException("unknown adapter version " + version);
	}

}
