package com.guillaumevdn.bettinggames.lib.serialization;

import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.game.GameType;
import com.guillaumevdn.bettinggames.lib.game.GameTypes;
import com.guillaumevdn.bettinggames.lib.gui.element.ElementGUIBG;
import com.guillaumevdn.gcore.lib.serialization.Serializer;

/**
 * @author GuillaumeVDN
 */
public final class SerializerBG {

	public static final Serializer<ElementGUIBG> GUI = Serializer.ofContainer(ElementGUIBG.class, () -> ConfigBG.guis);
	public static final Serializer<ElementGame> GAME = Serializer.ofContainer(ElementGame.class, () -> ConfigBG.games);
	public static final Serializer<GameType> GAME_TYPE = Serializer.ofTypable(GameType.class, () -> GameTypes.inst());

	public static void init() {}

}
