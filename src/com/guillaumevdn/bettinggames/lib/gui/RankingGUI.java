package com.guillaumevdn.bettinggames.lib.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.bettinggames.BettingGames;
import com.guillaumevdn.bettinggames.ConfigBG;
import com.guillaumevdn.bettinggames.lib.game.ElementGame;
import com.guillaumevdn.bettinggames.lib.statistic.StatisticsBG;
import com.guillaumevdn.gcore.WorkerGCore;
import com.guillaumevdn.gcore.data.BoardStatistics;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.data.DataBackEnd;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.IntegerPair;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;

/**
 * @author GuillaumeVDN
 */
public class RankingGUI extends ActiveExtraElementGUI {

	// integer pair here = <games started, games won>
	// the ranking criteria is the amount of games won

	private Map<ElementGame, Map<UUID, IntegerPair>> data;
	private Map<UUID, IntegerPair> dataCombined;

	private RankingGUI(Map<ElementGame, Map<UUID, IntegerPair>> data, Replacer replacer) {
		super(ConfigBG.guiRanking, replacer, Option.DONT_UNREGISTER_ON_CLOSE);
		this.data = data;
		this.dataCombined = new HashMap<>();
		data.forEach((game, map) -> {
			map.forEach((uuid, ratio) -> dataCombined.compute(uuid, (__, curr) -> curr != null ? IntegerPair.of(curr.getA() + ratio.getA(), curr.getB() + ratio.getB()) : ratio));
		});
		setAsyncInit();
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();

		WrapperInteger rankWrapper = WrapperInteger.of(0);
		WrapperInteger pageWrapper = WrapperInteger.of(0);
		WrapperInteger slotWrapper = WrapperInteger.of(-1);

		List<Integer> takenSlots = getElement().getContents().stream()
				.filter(item -> item.getPersistent().parse(getReplacer()).orElse(false))
				.flatMap(item -> item.parseLocations(getReplacer()).stream().map(loc -> loc.getB()))
				.collect(Collectors.toList());
		List<Integer> freeSlots = NumberUtils.rangeStream(0, getType().getRegularItemSlotsEnd())
				.filter(slot -> !takenSlots.contains(slot))
				.sorted()
				.collect(Collectors.toList());

		if (!freeSlots.isEmpty()) {
			dataCombined.entrySet().stream()
			.map(entry -> Pair.of(Bukkit.getOfflinePlayer(entry.getKey()), entry.getValue()))
			.filter(pair -> pair.getA() != null)
			.sorted((a, b) -> -a.getB().getB().compareTo(b.getB().getB()))
			.collect(Collectors.toList())
			.forEach(pair -> {
				int rank = rankWrapper.alter(1);

				// calculate position
				for (;;) {
					slotWrapper.alter(1);

					if (slotWrapper.get() > 44) {
						slotWrapper.set(0);
						pageWrapper.alter(1);
						break;
					}

					if (freeSlots.contains(slotWrapper.get())) {
						break;
					}
				}

				int page = pageWrapper.get();
				int slot = slotWrapper.get();

				// build name/lore
				OfflinePlayer player = pair.getA();
				Replacer replacer = Replacer.of("{player}", () -> player.getName());

				String name = ConfigBG.guiRanking.getItemName().parse(replacer).orElse(player.getName());
				List<String> lore = ConfigBG.guiRanking.getItemLore().parse(replacer.with("{rank}", () -> rank).with("{won}", () -> pair.getB().getB()).with("{played}", () -> pair.getB().getA()).with("{ratio}", () -> ratio(pair.getB()))).orEmptyList();

				if (data.size() > 1) {  // if more than one game, add detail for each (otherwise it'll just use combined count (for the single game))
					data.forEach((game, gameData) -> {
						IntegerPair d = gameData.get(player.getUniqueId());
						if (d != null) {
							lore.addAll(ConfigBG.guiRanking.getItemLoreGame().parse(replacer.with("{game}", () -> game.getName().parseGeneric().orElse(game.getId())).with("{won}", () -> d.getB()).with("{played}", () -> d.getA()).with("{ratio}", () -> ratio(d))).orEmptyList());
						}
					});
				}

				// build player head
				more.add(new ItemHolder("player_" + player.getUniqueId()) {
					@Override
					public ActiveItemHolder newActive(ActiveGUI instance) {
						return new ActiveItemHolder(instance, this) {
							@Override
							protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
								WorkerGCore.inst().buildPlayerHead(player, name, lore, headItem -> {
									GUIItem item = new GUIItem(getId(), CollectionUtils.asList(IntegerPair.of(page, slot)), headItem);
									callback.accept(CollectionUtils.asList(item), new HashSet<>(0), null);
									//Bukkit.getLogger().info("built player head in thread " + Thread.currentThread().getName());
								});
							}
						};
					}
				});
			});
		}

		return more;
	}

	private static double ratio(IntegerPair pair) {
		if (pair.getA() == 0) {
			return pair.getB() > 0 ? 100d : 0d;
		}
		return pair.getB().doubleValue() / pair.getA().doubleValue() * 100d;
	}

	// ----- cache

	private static RWWeakHashMap<Integer, RankingGUI> cache = new RWWeakHashMap<>(1, 1f);  // key is the hash of the sorted list containing all games IDs

	public static void open(List<ElementGame> games, Player player, ClickCall fromCall) {
		games.sort(Comparator.comparing(ElementGame::getId));

		// cached
		RankingGUI instance = cache.get(games.hashCode());
		if (instance != null) {
			instance.openFor(player, fromCall);
		}
		// create new
		else {
			Map<ElementGame, Map<UUID, IntegerPair>> data = new HashMap<>();
			List<ElementGame> remainingGames = CollectionUtils.asList(games);
			fetchDataThenOpen(games, player, fromCall, remainingGames, data);
		}
	}

	private static void fetchDataThenOpen(List<ElementGame> games, Player player, ClickCall fromCall, List<ElementGame> remainingGames, Map<ElementGame, Map<UUID, IntegerPair>> data) {
		ElementGame game = remainingGames.remove(0);
		BoardStatistics.inst().fetchValuesByPrimary(StatisticsBG.statisticGamesStarted(game), gamesStarted -> {
			BoardStatistics.inst().fetchValuesByPrimary(StatisticsBG.statisticGamesWon(game), gamesWon -> {
				Map<UUID, IntegerPair> map = new HashMap<>();
				gamesStarted.forEach((uuid, started) -> map.put(uuid, IntegerPair.of(started.intValue(), 0)));
				gamesWon.forEach((uuid, won) -> map.compute(uuid, (__, curr) -> curr != null ? IntegerPair.of(curr.getA(), won.intValue()) : IntegerPair.of(0, won.intValue()) /* ? */));
				data.put(game, map);
				if (remainingGames.isEmpty()) {
					BettingGames.inst().operateSync(() -> {
						RankingGUI inst = new RankingGUI(data, Replacer.of(player));
						cache.put(games.hashCode(), inst);
						inst.openFor(player, fromCall);
					});
				} else {
					fetchDataThenOpen(games, player, fromCall, remainingGames, data);
				}
			}, !BoardStatistics.inst().getBackEnd().equals(DataBackEnd.JSON), true);
		}, !BoardStatistics.inst().getBackEnd().equals(DataBackEnd.JSON), true);
	}

	public static void refreshAll() {
		cache.forEach((__, gui) -> gui.deactivate(true));
		cache.clear();
	}

}
