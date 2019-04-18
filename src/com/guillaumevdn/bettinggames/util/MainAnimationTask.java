package com.guillaumevdn.bettinggames.util;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.bettinggames.BettingGames;

import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;

public class MainAnimationTask extends BukkitRunnable {

	// fields and constructor
	private GUI gui;
	private List<Integer> forbiddenSlots;
	private int movingIndex = Utils.random(BettingGames.inst().getMainBorderSlots().size());
	private int i = 0;
	private Mat lastMat = null;

	public MainAnimationTask(GUI gui, List<Integer> forbiddenSlots) {
		this.gui = gui;
		this.forbiddenSlots = forbiddenSlots;
	}

	// methods
	public void next() {
		// moving index
		if (++movingIndex >= BettingGames.inst().getMainBorderSlots().size()) {
			movingIndex = 0;
		}
	}

	public Mat getMat() {
		return i % 10 == 0 || lastMat == null ? Utils.random(BettingGames.inst().getBorderTypes()) : lastMat;
	}

	public List<Integer> getMovingIndexes() {
		int movingIndex2 = movingIndex - 1;
		if (movingIndex2 < 0) movingIndex2 += BettingGames.inst().getMainBorderSlots().size();
		int movingIndex3 = (movingIndex + (int) (BettingGames.inst().getMainBorderSlots().size() / 2));
		if (movingIndex3 > BettingGames.inst().getMainBorderSlots().size()) movingIndex3 -= BettingGames.inst().getMainBorderSlots().size();
		int movingIndex4 = movingIndex3 - 1;
		if (movingIndex4 < 0) movingIndex4 += BettingGames.inst().getMainBorderSlots().size();
		return Utils.asList(movingIndex, movingIndex2, movingIndex3, movingIndex4);
	}

	// run
	@Override
	public void run() {
		// has moving border type
		if (BettingGames.inst().getMovingBorderType() != null) {
			// calculate
			next();
			List<Integer> movingIndexes = getMovingIndexes(), proceeded = new ArrayList<Integer>();
			Mat mat = getMat();
			// animate
			for (int index = 0; index < BettingGames.inst().getMainBorderSlots().size(); index++) {
				int slot = BettingGames.inst().getMainBorderSlots().get(index);
				if (!forbiddenSlots.contains(slot) && !proceeded.contains(slot)) {
					proceeded.add(slot);
					gui.setPersistentItem(new ClickeableItem(new ItemData("border_" + slot, slot, movingIndexes.contains(index) ? BettingGames.inst().getMovingBorderType() : mat, 1, " ", null)));
				}
			}
		}
		// no moving border type
		else {
			// animate
			List<Integer> proceeded = new ArrayList<Integer>();
			for (int index = 0; index < BettingGames.inst().getMainBorderSlots().size(); index++) {
				int slot = BettingGames.inst().getMainBorderSlots().get(index);
				if (!forbiddenSlots.contains(slot) && !proceeded.contains(slot)) {
					proceeded.add(slot);
					gui.setPersistentItem(new ClickeableItem(new ItemData("border_" + slot, slot, Utils.random(BettingGames.inst().getBorderTypes()), 1, " ", null)));
				}
			}
		}
		// update first slot
		gui.updateFirstSlot();
	}

}
