package com.guillaumevdn.bettinggames.lib.game;

import java.util.Comparator;
import java.util.List;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.ElementTypableElementType;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public final class ElementGameType extends ElementTypableElementType<GameType> {

	public ElementGameType(Element parent, String id, Text editorDescription) {
		super(GameTypes.inst(), parent, id, editorDescription);
	}

	public static RWWeakHashMap<Object, List<GameType>> valuesCache = new RWWeakHashMap<>(1, 1f);
	@Override
	protected List<GameType> cacheOrBuild() {
		return cachedOrBuild(valuesCache, () -> GameTypes.inst().values().stream().sorted(Comparator.comparing(e -> e.getId())));
	}

	@Override
	public Mat editorIconType() {
		return parseGeneric().ifPresentMap(GameType::getIcon).orElse(CommonMats.GOLD_INGOT);
	}

}
