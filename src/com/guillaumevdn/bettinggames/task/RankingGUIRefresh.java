package com.guillaumevdn.bettinggames.task;

import com.guillaumevdn.bettinggames.lib.gui.RankingGUI;
import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;

/**
 * @author GuillaumeVDN
 */
public class RankingGUIRefresh implements ThrowableRunnable {

	@Override
	public void run() {
		RankingGUI.refreshAll();
	}

}
