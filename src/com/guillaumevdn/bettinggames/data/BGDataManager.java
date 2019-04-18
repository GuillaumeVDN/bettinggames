package com.guillaumevdn.bettinggames.data;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.bettinggames.BettingGames;

import com.guillaumevdn.gcore.lib.data.DataManager;

public class BGDataManager extends DataManager {

	// constructor
	private BGUserBoard userBoard = null;
	private UserEvents userEvents = null;

	public BGDataManager(BackEnd backend) {
		super(BettingGames.inst(), backend);
	}

	// getters
	public BGUserBoard getUsers() {
		return userBoard;
	}

	// methods
	@Override
	protected void innerEnable() {
		// users
		this.userBoard = new BGUserBoard();
		userBoard.initAsync(new Callback() { @Override public void callback() {
			userBoard.pullOnline();
		}});
		// events
		Bukkit.getPluginManager().registerEvents(this.userEvents = new UserEvents(), getPlugin());
	}

	@Override
	protected void innerSynchronize() {
		userBoard.pullOnline();
	}

	@Override
	protected void innerReset() {
		userBoard.deleteAsync();
	}

	@Override
	protected void innerDisable() {
		this.userBoard = null;
		HandlerList.unregisterAll(userEvents);
		this.userEvents = null;
	}

}
