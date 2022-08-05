package com.guillaumevdn.bettinggames;

import com.guillaumevdn.gcore.lib.string.TextElement;
import com.guillaumevdn.gcore.lib.string.TextEnumElement;

/**
 * @author GuillaumeVDN
 */
public enum TextBG implements TextEnumElement {

	// ----- commands

	commandDescriptionBettinggames,
	commandDescriptionBettinggamesReload,
	commandDescriptionBettinggamesMenu,
	commandDescriptionBettinggamesGameMenu,
	commandDescriptionBettinggamesTop,
	commandDescriptionBettinggamesEdit,

	commandParameterUsageGUI,
	commandParameterUsageGame,
	commandParameterUsageGames,

	// ----- bet

	messageBetEditNothingToWithdraw,

	messageBetEditNotEnoughCurrency,
	messageBetEditTooMuchCurrency,
	messageBetEditCurrencyAdd,
	messageBetEditCurrencyWithdraw,
	messageBetEditCurrencyEnterChat,
	messageBetEditCurrencyEnterChatInvalidValue,

	messageBetEditNotEnoughItems,
	messageBetEditTooMuchItems,
	messageBetEditDisallowedItem,
	messageBetEditItemAdd,
	messageBetEditItemWithdraw,

	// ----- game

	messageGameMaxConcurrentReached,
	messageGameAlreadyPlaying,
	messageGameCooldownMustWait,
	messageGameLockBetsOnDrawDelayCantBet,

	messageGameCrashStopped,
	descriptionGameCrashBetMultiply,

	messageGameVersusChallengeSelf,
	messageGameVersusChallengeAccepted,

	nameGameRockPaperScissorsChoiceRock,
	nameGameRockPaperScissorsChoicePaper,
	nameGameRockPaperScissorsChoiceScissors,

	descriptionGameBarGambleBetMultiply,

	;

	private TextElement text = new TextElement();

	TextBG() {
	}

	@Override
	public String getId() {
		return name();
	}

	@Override
	public TextElement getText() {
		return text;
	}

}
