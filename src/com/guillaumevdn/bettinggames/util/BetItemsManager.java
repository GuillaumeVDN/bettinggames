package com.guillaumevdn.bettinggames.util;

import java.io.File;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;

public class BetItemsManager {

	// fields
	private Map<Enchantment, Map<Integer, Double>> enchantMultipliers = new HashMap<Enchantment, Map<Integer, Double>>();
	private Map<Mat, BigDecimal> materials = new HashMap<Mat, BigDecimal>();

	public Map<Enchantment, Map<Integer, Double>> getEnchantsMultiplier() {
		return enchantMultipliers;
	}

	public Map<Mat, BigDecimal> getMaterials() {
		return materials;
	}

	public BigDecimal getStackValue(ItemStack item) {
		Mat mat = Mat.fromItem(item);
		if (!materials.containsKey(Mat.fromItem(item))) {
			return BigDecimal.ZERO;
		}
		BigDecimal value = materials.get(mat).multiply(new BigDecimal(item.getAmount()));
		for (Enchantment enchant : item.getEnchantments().keySet()) {
			int level = item.getEnchantments().get(enchant);
			if (enchantMultipliers.containsKey(enchant) && enchantMultipliers.get(enchant).containsKey(level)) {
				value = value.multiply(new BigDecimal(enchantMultipliers.get(enchant).get(level)));
			}
		}
		return value;
	}

	public boolean canBet(ItemStack item) {
		return materials.containsKey(Mat.fromItem(item));
	}

	// methods
	public void reloadConfig() {
		YMLConfiguration config = new YMLConfiguration(BettingGames.inst(), new File(BettingGames.inst().getDataFolder(), "items.yml"), "items.yml", true, true);

		// load enchants
		for (String rawEnchant : config.getKeysForSection("enchant_multipliers", false)) {
			Enchantment enchant = Utils.enchantmentOrNull(rawEnchant);
			if (enchant != null) {
				Map<Integer, Double> levels = new HashMap<Integer, Double>();
				for (String rawLevel : config.getKeysForSection("enchant_multipliers." + rawEnchant, false)) {
					try {
						levels.put(Integer.parseInt(rawLevel), config.getDouble("enchant_multipliers." + rawEnchant + "." + rawLevel, 1D));
					} catch (Throwable ignored) {}
				}
				enchantMultipliers.put(enchant, levels);
			}
		}

		// load materials
		for (String rawMat : config.getKeysForSection("materials", false)) {
			materials.put(Mat.valueOf(rawMat), new BigDecimal(config.getString("materials." + rawMat, "0")));
		}

		// log
		BettingGames.inst().success("Loaded " + materials.size() + Utils.getPluralFor(" item material", materials.size()) + " and " + enchantMultipliers.size() + Utils.getPluralFor(" enchant multiplier", enchantMultipliers.size()));
	}

}
