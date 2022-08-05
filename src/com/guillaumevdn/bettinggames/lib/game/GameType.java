package com.guillaumevdn.bettinggames.lib.game;

import com.guillaumevdn.bettinggames.lib.game.types.GameHub;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableElementType;

/**
 * @author GuillaumeVDN
 */
public abstract class GameType extends TypableElementType<ElementGame> {

	public GameType(String id, Mat icon) {
		super(id, icon);
	}

	public abstract GameHub newHub(ElementGame element);

}
