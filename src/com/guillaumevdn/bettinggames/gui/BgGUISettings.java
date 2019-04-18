package com.guillaumevdn.bettinggames.gui;

import java.util.List;

public class BgGUISettings {

	// fields and constructor
	private String id, name;
	private int size;
	private List<BgGUIItem> content;

	public BgGUISettings(String id, String name, int size, List<BgGUIItem> content) {
		this.id = id;
		this.name = name;
		this.size = size;
		this.content = content;
	}

	// getters
	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public int getSize() {
		return size;
	}

	public List<BgGUIItem> getContent() {
		return content;
	}

}
