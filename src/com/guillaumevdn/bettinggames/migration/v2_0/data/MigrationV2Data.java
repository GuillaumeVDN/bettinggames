package com.guillaumevdn.bettinggames.migration.v2_0.data;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.material.MaterialData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.data.user.UserBG;
import com.guillaumevdn.bettinggames.lib.serialization.SerializerBG;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTCompound;
import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTItem;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.data.sql.Query;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.libs.com.google.gson.Gson;
import com.guillaumevdn.gcore.migration.v8_0.config.MigrationV8Config;
import com.guillaumevdn.gcore.migration.v8_0.data.InstantMySQL;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV2Data extends Migration {

	public MigrationV2Data() {
		super(BettingGames.inst(), null, "v1 -> v2 (data)", "data_v2/migrated_v2.0.0_data.DONTREMOVE");
	}

	@Override
	public boolean mustMigrate() {
		return true;  // if not done already
	}

	private final Gson gson = getPlugin().createGsonBuilder().create();
	private final Gson prettyGson = getPlugin().createGsonBuilder().setPrettyPrinting().create();
	private InstantMySQL mysql = null;

	@Override
	protected void doMigrate() throws Throwable {
		YMLConfiguration config = getPlugin().loadConfigurationFile("config.yml");

		// init QC serializers
		SerializerBG.init();

		// mysql
		if (config.readString("data_backend.bettinggames_users_v2", "JSON").equalsIgnoreCase("MYSQL")) {
			// connect
			attemptOperation("connecting to MySQL", BackupBehavior.NONE, () -> {
				YMLConfiguration gcoreConfig = GCore.inst().loadConfigurationFile("config.yml");
				String host = gcoreConfig.readMandatoryString("mysql.host");
				String name = gcoreConfig.readMandatoryString("mysql.name");
				String usr = gcoreConfig.readMandatoryString("mysql.user");
				String pwd = gcoreConfig.readMandatoryString("mysql.pass");
				String customArgs = gcoreConfig.readString("mysql.args", "");
				String url = "jdbc:mysql://" + host + "/" + name + "?allowMultiQueries=true" + customArgs;
				mysql = new InstantMySQL(url, usr, pwd);
			});

			// create tables
			attemptOperation("creating MySQL tables", BackupBehavior.NONE, () -> {
				mysql.performUpdateQuery(getPlugin(), new Query("DROP TABLE IF EXISTS bettinggames_users_v2;"
						+ "CREATE TABLE bettinggames_users_v2("
						+ "user_uuid CHAR(36) NOT NULL,"
						+ "data LONGTEXT NOT NULL,"
						+ "PRIMARY KEY(user_uuid)"
						+ ") ENGINE=InnoDB DEFAULT CHARSET = 'utf8';"));
			});

			// users
			attemptOperation("converting MySQL users board", BackupBehavior.NONE, () -> {
				ResultSet set = mysql.performGetQuery(getPlugin(), new Query("SELECT * FROM bettinggames_users"));
				while (set.next()) {
					UUID uuid = null;
					try {
						// read
						uuid = migrateUserInfo(set.getString("id"));
						UserBG user = migrateUserData(uuid, set.getString("item_withdrawal"), null);
						// write
						mysql.performUpdateQuery(getPlugin(), new Query("INSERT INTO bettinggames_users_v2 (user_uuid,data) VALUES (" + Query.escapeValue(uuid.toString()) + ", " + Query.escapeValue(gson.toJson(user)) + ");"));
						countMod();
					} catch (Throwable exception) {
						error("Couldn't convert saved user " + uuid + ", skipping", exception);
					}
				}
				set.close();
			});

			// close connection
			mysql.close();
		}
		// json
		else {

			// users
			attemptOperation("converting JSON users board", BackupBehavior.NONE, () -> {
				File srcUsers = new File(getPluginFolder().getParentFile() + "/GCore_backup_on_v7/userdata");
				if (srcUsers.exists()) {
					File targetUsersQC = new File(getPluginFolder() + "/data_v2/users");
					for (File userRoot : srcUsers.listFiles()) {
						File srcUserBG = new File(userRoot + "/bettinggames_user.json");
						if (srcUserBG.exists()) {
							try {
								UserBG user = migrateUserData(migrateUserInfo(userRoot.getName()), null, new FileReader(srcUserBG));
								toJson(user, new File(targetUsersQC + "/" + user.getUniqueId() + ".json"));
								countMod();
							} catch (Throwable exception) {
								error("Couldn't convert saved user " + FileUtils.getSimpleName(srcUserBG) + ", skipping", exception);
							}
						}
					}
				}
			});
		}
	}

	private UserBG migrateUserData(UUID player, String fromString, FileReader fromFile) throws Throwable {
		RWLowerCaseHashMap<Long> lastGameParticipation = new RWLowerCaseHashMap<>(16, 1f);
		RWHashSet<Pair<ItemStack, Integer>> awaitingItems = new RWHashSet<>(16);

		if (fromFile != null) {
			V2BGUserJson v5 = gson.fromJson(fromFile, V2BGUserJson.class);
			if (v5.lastParticipation != null) {
				v5.lastParticipation.forEach((gameId, last) -> lastGameParticipation.put(gameId, last));
			}
			if (v5.itemWithdrawal != null) {
				v5.itemWithdrawal.forEach(item -> {
					awaitingItems.add(Pair.of(item, item.getAmount()));
					item.setAmount(1);
				});
			}
		} else if (fromString != null && !fromString.equals("/")) {
			for (String it : fromString.split(",,,")) {
				ItemStack item = migrateItemStack(it);
				if (item != null) {
					awaitingItems.add(Pair.of(item, item.getAmount()));
					item.setAmount(1);
				}
			}
		}

		return new UserBG(player, lastGameParticipation, true, true, awaitingItems);
	}

	private UUID migrateUserInfo(String userInfo) {
		if (userInfo == null) { // might happen
			return null;
		}
		int index = userInfo.indexOf('_');
		return UUID.fromString(index == -1 ? userInfo : userInfo.substring(0, index));
	}

	private ItemStack migrateItemStack(String serialized) {
		if (serialized == null || serialized.equals("null")) {
			return null;
		}
		ItemStack item = null;
		String[] serializedItemStack = serialized.split(":::");
		for (String itemInfo : serializedItemStack) {
			String[] itemAttribute = itemInfo.split("@@@");
			if (itemAttribute[0].equals("t")) {
				Mat mat = Mat.firstFromIdOrDataName(itemAttribute[1]).orElse(null);
				if (mat == null) {
					return null;
				}
			} else if (itemAttribute[0].equals("dr") && item != null) {
				item.setDurability(Short.valueOf(itemAttribute[1]));
			} else if (itemAttribute[0].equals("d") && item != null && !Version.ATLEAST_1_13) {
				try {
					item.setData(new MaterialData(item.getType(), Byte.valueOf(itemAttribute[1])));
				} catch (Throwable exception) {}
			} else if (itemAttribute[0].equals("a") && item != null) {
				item.setAmount(Integer.valueOf(itemAttribute[1]));
			} else if (itemAttribute[0].equals("e") && item != null) {
				item.addUnsafeEnchantment(Enchantment.getByName(itemAttribute[1]), Integer.valueOf(itemAttribute[2]));
			} else if (itemAttribute[0].equals("o") && item != null) {
				ItemMeta meta = item.getItemMeta();
				((SkullMeta) meta).setOwner(itemAttribute[1]);
				item.setItemMeta(meta);
			} else if (itemAttribute[0].equals("eff") && item != null) {
				ItemMeta meta = item.getItemMeta();
				((PotionMeta) meta).addCustomEffect(new PotionEffect(PotionEffectType.getByName(itemAttribute[1]), Integer.parseInt(itemAttribute[2]), Integer.parseInt(itemAttribute[3])), true);
				item.setItemMeta(meta);
			} else if (itemAttribute[0].equals("n") && item != null) {
				ItemMeta meta = item.getItemMeta();
				meta.setDisplayName(itemAttribute[1]);
				item.setItemMeta(meta);
			} else if (itemAttribute[0].equals("l") && item != null) {
				ItemMeta meta = item.getItemMeta();
				List<String> lore = new ArrayList<String>();
				for (int i = 1; i < itemAttribute.length; i++) {
					lore.add(itemAttribute[i]);
				}
				meta.setLore(lore);
				item.setItemMeta(meta);
			} else if (itemAttribute[0].equals("nbt") && item != null) {
				String nbtString = itemAttribute[1];
				try {
					NBTItem nbtItem = new NBTItem(item, new NBTCompound(null, "root", 0, (nbtString.toLowerCase().startsWith("custom:") ? MigrationV8Config.PARSE_MOJANGSON : MigrationV8Config.UNSERIALIZE_NBT).process(nbtString)).getTag());
					item = nbtItem.getModifiedItem();
				} catch (Throwable exception) {
					error("Couldn't migrate item nbt '" + nbtString + "'", exception);
				}
			}
		}
		return item;
	}

	private void toJson(Object object, File file) throws IOException {
		file.getParentFile().mkdirs();
		FileUtils.reset(file);
		try (FileWriter writer = new FileWriter(file)) {
			prettyGson.toJson(object, writer);
		}
	}

}
