package com.guillaumevdn.bettinggames;

import com.guillaumevdn.gcore.lib.string.TextElement;
import com.guillaumevdn.gcore.lib.string.TextEnumElement;

/**
 * @author GuillaumeVDN
 */
public enum TextEditorBG implements TextEnumElement {

	// gui
	descriptionGuiItemGUIGUI,

	descriptionGuiItemGUIRankingGames,

	descriptionGuiItemGameGame,

	descriptionGuiItemToggleSettingSetting,
	descriptionGuiItemToggleSettingIconOn,
	descriptionGuiItemToggleSettingIconOff,

	editorMainTitle,
	
	editorGamesTitle,
	editorGamesIconName,

	editorGUIsTitle,
	editorGUIsIconName,

	editorGlobalGUIItemsTitle,
	editorGlobalGUIItemsIconName,

	// game
	descriptionGameType,
	descriptionGameName,
	descriptionGameParticipationPermission,
	descriptionGameParticipationCooldown,
	descriptionGameAllowBetCurrencies,
	descriptionGameAllowBetItems,
	descriptionGameMinBetCurrencies,
	descriptionGameMaxBetCurrencies,
	descriptionGameMinBetItems,
	descriptionGameMaxBetItems,
	descriptionGameLockBetsOnDrawDelay,
	descriptionGameOnWinBehavior,
	descriptionGameOnLoseBehavior,
	descriptionGameOnDrawBehavior,
	descriptionGameHubGUICommands,
	descriptionGameHubGUI,
	descriptionGameActiveGUI,
	descriptionGameActiveGUIStopCloseDelay,
	descriptionGameAnimationDuration,
	descriptionGameAnimationTicksStart,
	descriptionGameAnimationTicksMin,
	descriptionGameAnimationTicksMax,
	descriptionGameAnimationTicksFormulaStep,
	descriptionGameAnimationSound,

	descriptionGameDrawPlayers,
	descriptionGameDrawDelay,
	descriptionGameDrawMaxConcurrentGames,
	descriptionGameDrawHubGUIItemBet,
	descriptionGameDrawHubGUIItemDraw,
	descriptionGameDrawHubGUIItemDrawAwaitingGames,
	descriptionGameDrawHubGUIItemDrawAwaitingPlayers,
	descriptionGameDrawHubGUIItemDrawCountdown,
	descriptionGameDrawHubGUIItemPlayer,

	descriptionGameCrashChances,
	descriptionGameCrashChanceChance,
	descriptionGameCrashChanceMin,
	descriptionGameCrashChanceMax,
	descriptionGameCrashValueStart,
	descriptionGameCrashValueFormulaStep,
	descriptionGameCrashActiveGUIItemValue,
	descriptionGameCrashActiveGUIItemPlayerActive,
	descriptionGameCrashActiveGUIItemPlayerStopped,

	descriptionGameJackpotActiveGUIPlayerSlots,
	descriptionGameJackpotActiveGUIActivePlayerSlot,
	descriptionGameJackpotActiveGUIItemPlayer,

	descriptionGameRouletteChoices,
	descriptionGameRouletteChoiceName,
	descriptionGameRouletteChoiceChance,
	descriptionGameRouletteChoiceMultiplier,
	descriptionGameRouletteChoiceIcon,
	descriptionGameRouletteChoiceIconBetInactive,
	descriptionGameRouletteChoiceIconBetActive,
	descriptionGameRouletteActiveGUIChoiceSlots,
	descriptionGameRouletteActiveGUIActiveChoiceSlot,
	descriptionGameRouletteBetChoiceGUI,

	descriptionGameVersusHubGUIItemBet,
	descriptionGameVersusHubGUIItemPlayer,

	descriptionGameCoinFlipActiveGUIPlayerSlots,
	descriptionGameCoinFlipActiveGUIActivePlayerSlot,
	descriptionGameCoinFlipActiveGUIItemPlayer,

	descriptionGameRockPaperScissorsRounds,
	descriptionGameRockPaperScissorsRoundsMax,
	descriptionGameRockPaperScissorsChoiceDelay,
	descriptionGameRockPaperScissorsItemRock,
	descriptionGameRockPaperScissorsItemPaper,
	descriptionGameRockPaperScissorsItemScissors,
	descriptionGameRockPaperScissorsNotifyChoice,
	descriptionGameRockPaperScissorsNotifyRoundWon,
	descriptionGameRockPaperScissorsNotifyRoundDraw,
	descriptionGameRockPaperScissorsNotifyRoundLost,
	descriptionGameRockPaperScissorsActiveGUIRoundOpenDelay,
	descriptionGameRockPaperScissorsActiveGUISlotRock,
	descriptionGameRockPaperScissorsActiveGUISlotPaper,
	descriptionGameRockPaperScissorsActiveGUISlotScissors,

	descriptionGameBarGambleNotifyBuy,
	descriptionGameBarGambleItems,
	descriptionGameBarGambleItemName,
	descriptionGameBarGambleItemCostCurrencies,
	descriptionGameBarGambleItemCostItems,
	descriptionGameBarGambleItemItem,
	descriptionGameBarGambleItemItemLocations,
	descriptionGameBarGambleItemChances,
	descriptionGameBarGambleItemChanceChance,
	descriptionGameBarGambleItemChanceMin,
	descriptionGameBarGambleItemChanceMax,
	descriptionGameBarGambleItemChanceEffects,

	descriptionGameUpgradeUpgrades,
	descriptionGameUpgradeUpgradeName,
	descriptionGameUpgradeUpgradeCostCurrencies,
	descriptionGameUpgradeUpgradeCostItems,
	descriptionGameUpgradeUpgradeIcon,
	descriptionGameUpgradeUpgradeResultItems,
	descriptionGameUpgradeUpgradeResultItemIsWin,
	descriptionGameUpgradeUpgradeResultItemChance,
	descriptionGameUpgradeUpgradeResultItemItem,

	// misc
	descriptionWinLoseBehaviorCommands,
	descriptionWinLoseBehaviorNotifyPlayer,
	descriptionWinLoseBehaviorNotifyBroadcast,

	;

	private TextElement text = new TextElement();

	TextEditorBG() {
	}

	// get
	@Override
	public String getId() {
		return name();
	}

	@Override
	public TextElement getText() {
		return text;
	}

}
