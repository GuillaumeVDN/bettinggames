package com.guillaumevdn.bettinggames.command;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.PermissionBG;
import com.guillaumevdn.bettinggames.TextBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.GameTypes;
import com.guillaumevdn.bettinggames.lib.gui.RankingGUI;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentString;
import com.guillaumevdn.gcore.lib.object.NeedType;

public class BettinggamesTop extends Subcommand {

	private ArgumentString argumentGamesTypes = addArgumentString(NeedType.OPTIONAL, false, PermissionBG.inst().bettinggamesCommandTopGames, TextBG.commandParameterUsageGames);

	public BettinggamesTop() {
		super(true, PermissionBG.inst().bettinggamesCommandTop, TextBG.commandDescriptionBettinggamesTop, ConfigBG.commandsAliasesTop);
	}

	@Override
	public void perform(CommandCall call) {
		List<ElementGame> games = null;
		if (argumentGamesTypes.has(call)) {
			games = Arrays
					.stream(argumentGamesTypes.get(call).split(","))
					.map(id -> GameTypes.inst().safeValueOf(id))
					.filter(type -> type != null)
					.flatMap(type -> ConfigBG.games.values().stream().filter(game -> game.getType().equals(type)))
					.collect(Collectors.toList());
		}
		if (games == null || games.isEmpty()) {
			games = CollectionUtils.asList(ConfigBG.games.values());
		}
		RankingGUI.open(games, call.getSenderPlayer(), null);
	}

}
