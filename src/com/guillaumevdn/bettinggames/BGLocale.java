package com.guillaumevdn.bettinggames;

import java.io.File;

import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.util.Utils;

public class BGLocale {

	// ----------------------------------------------------------------------
	// Fields
	// ----------------------------------------------------------------------

	public static final File file = new File(BettingGames.inst().getDataFolder() + "/texts.yml");

	// ----------------------------------------------------------------------
	// Messages
	// ----------------------------------------------------------------------

	public static final Text MSG_BETTINGGAMES_CANTCHALLENGESELF = new Text(
			"MSG_BETTINGGAMES_CANTCHALLENGESELF", file,
			"en_US", "&6BettingGames >> &7You can't challenge yourself... ^_^'",
			"fr_FR", "&6BettingGames >> &7Vous ne pouvez pas vous défier vous-même... ^_^'"
			);

	public static final Text MSG_BETTINGGAMES_ERRORMAXBETVALUE = new Text(
			"MSG_BETTINGGAMES_ERRORMAXBETVALUE", file,
			"en_US", "&6BettingGames >> &7You reached the bet limit ! (&a{current}$&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez atteint la limite de valeur à parier ! (&a{current}$&7)"
			);

	public static final Text MSG_BETTINGGAMES_ERRORMINMONEYBETVALUE = new Text(
			"MSG_BETTINGGAMES_ERRORMINMONEYBETVALUE", file,
			"en_US", "&6BettingGames >> &7You need to bet at least &c{money}&7.",
			"fr_FR", "&6BettingGames >> &7Vous devez parier au moins &c{money}&7."
			);

	public static final Text MSG_BETTINGGAMES_CANTBETITEM = new Text(
			"MSG_BETTINGGAMES_CANTBETITEM", file,
			"en_US", "&6BettingGames >> &7You can't bet this item.",
			"fr_FR", "&6BettingGames >> &7Vous ne pouvez pas parier cet item."
			);

	public static final Text MSG_BETTINGGAMES_NOITEM = new Text(
			"MSG_BETTINGGAMES_NOITEM", file,
			"en_US", "&6BettingGames >> &7You don't have &c{item} &7in your inventory.",
			"fr_FR", "&6BettingGames >> &7Vous n'avez pas &c{item} &7dans votre inventaire."
			);

	public static final Text MSG_BETTINGGAMES_UNKNOWNBARGAMBLE = new Text(
			"MSG_BETTINGGAMES_UNKNOWNBARGAMBLE", file,
			"en_US", "&6BettingGames|Bargamble >> &7Couldn't find bargamble item &c{item} &7in game &c{game}&7.",
			"fr_FR", "&6BettingGames|Bargamble >> &7Impossible de trouver l'item &c{item} &7dans le bargamble &c{game}&7."
			);

	public static final Text MSG_BETTINGGAMES_WITHDRAWALREMINDER = new Text(
			"MSG_BETTINGGAMES_WITHDRAWALREMINDER", file,
			"en_US", "&6BettingGames >> &7You won items but didn't withdraw them ! There are &a{items} item{plural} &7in your GUI withdrawal GUI (&a/bettinggames withdraw&7).",
			"fr_FR", "&6BettingGames >> &7Vous avez gagné des items mais ne les avez pas récupérés ! Il y a &a{items} item{plural} &7dans votre GUI de récupération (&a/bettinggames withdraw&7)."
			);

	public static final Text MSG_BETTINGGAMES_MONEYASK = new Text(
			"MSG_BETTINGGAMES_MONEYASK", file,
			"en_US", "&6BettingGames >> &7Type in the chat how much money you want to add to your bet ! (currently &a{current}$&7/&a{max}$&7)",
			"fr_FR", "&6BettingGames >> &7Écrivez dans le chat combien d'argent vous voulez ajouter à votre pari ! (actuellement &a{current}$&7/&a{max}$&7)"
			);

	public static final Text MSG_BETTINGGAMES_MONEYADD = new Text(
			"MSG_BETTINGGAMES_MONEYADD", file,
			"en_US", "&6BettingGames >> &7You added &a{money} &7to your bet ! (total &a{current}$&7/&a{max}$&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez ajouté &a{money} &7à votre pari ! (total &a{current}$&7/&a{max}$&7)"
			);

	public static final Text MSG_BETTINGGAMES_MONEYRESET = new Text(
			"MSG_BETTINGGAMES_MONEYRESET", file,
			"en_US", "&6BettingGames >> &7You took &c{money} &7from your bet. (total &c{current}$&7/&c{max}$&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez récupéré &c{money} &7de votre pari. (total &c{current}$&7/&c{max}$&7)"
			);

	public static final Text MSG_BETTINGGAMES_ITEMADD = new Text(
			"MSG_BETTINGGAMES_ITEMADD", file,
			"en_US", "&6BettingGames >> &7You added &a{amount} item{plural} &7for a value of &a{value}$ &7to your bet ! (total &a{current}&7/&a{max}&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez ajouté &a{amount} item{plural} &7pour une valeur de &a{value}$ &7à votre pari ! (total &a{current}&7/&a{max}&7)"
			);

	public static final Text MSG_BETTINGGAMES_ITEMSRESET = new Text(
			"MSG_BETTINGGAMES_ITEMSRESET", file,
			"en_US", "&6BettingGames >> &7You took &c{items} item{plural} &7from your bet. (total &c{current}&7/&c{max}&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez récupéré &c{items} item{plural} &7de votre pari. (total &c{current}&7/&c{max}&7)"
			);

	public static final Text MSG_BETTINGGAMES_BARGAMBLENOSPACE = new Text(
			"MSG_BETTINGGAMES_BARGAMBLENOSPACE", file,
			"en_US", "&6BettingGames|Bargamble >> &7You need &can empty slot in your inventory &7to buy this bargamble bottle.",
			"fr_FR", "&6BettingGames|Bargamble >> &7Vous avez besoin &cd'une case vide dans votre inventaire &7pour acheter cette bouteille de bargamble."
			);

	public static final Text MSG_BETTINGGAMES_BARGAMBLEBUY = new Text(
			"MSG_BETTINGGAMES_BARGAMBLEBUY", file,
			"en_US", "&6BettingGames|Bargamble >> &7You just bought one &a{name} &7bargamble bottle ! Drink it to try your luck !",
			"fr_FR", "&6BettingGames|Bargamble >> &7Vous avez acheté une bouteille bargamble &a{name} &7! Buvez-la pour tenter votre chance !"
			);

	public static final Text MSG_BETTINGGAMES_BARGAMBLEWON = new Text(
			"MSG_BETTINGGAMES_BARGAMBLEWON", file,
			"en_US", "&6BettingGames|Bargamble >> &7You got &a{amount}$ &7(&a{percentage}% &7of initial cost) by drinking the &a{name} &7bargamble bottle. That's a GG !",
			"fr_FR", "&6BettingGames|Bargamble >> &7Vous avez reçu &a{amount}$ &7(&a{percentage}% &7du coût initial) en buvant la bouteille &a{name} &7du bargamble. C'est le GG !"
			);

	public static final Text MSG_BETTINGGAMES_BARGAMBLELOST = new Text(
			"MSG_BETTINGGAMES_BARGAMBLELOST", file,
			"en_US", "&6BettingGames|Bargamble >> &7You got &c{amount}$ &7(&c{percentage}% &7of initial cost) by drinking the &c{name} &7bargamble bottle. Luck wasn't on your side this time !",
			"fr_FR", "&6BettingGames|Bargamble >> &7Vous avez reçu &c{amount}$ &7(&c{percentage}% &7du coût initial) en buvant la bouteille &c{name} &7du bargamble. La chance n'était pas de votre côté cette fois !"
			);

	public static final Text MSG_BETTINGGAMES_COINFLIPWON = new Text(
			"MSG_BETTINGGAMES_COINFLIPWON", file,
			"en_US", "&6BettingGames|CoinFlip >> &7You won &a{won} &7in your coin flip game against &a{player}&7. Congrats !",
			"fr_FR", "&6BettingGames|CoinFlip >> &7Vous avez gagné &a{won} &7dans votre partie de coin flip contre &a{player}&7. Félicitations !"
			);

	public static final Text MSG_BETTINGGAMES_COINFLIPLOST = new Text(
			"MSG_BETTINGGAMES_COINFLIPLOST", file,
			"en_US", "&6BettingGames|CoinFlip >> &7You &clost {lost} &7in your coin flip game against &c{player}&7. Meh, better luck next time !",
			"fr_FR", "&6BettingGames|CoinFlip >> &7Vous avez &cperdu {lost} &7dans votre partie de coin flip contre &c{player}&7. Meh, plus de chance la prochaîne fois !"
			);

	public static final Text MSG_BETTINGGAMES_CRASHWON = new Text(
			"MSG_BETTINGGAMES_CRASHWON", file,
			"en_US", "&6BettingGames|Crash >> &7Value crashed at &a{value} &7and you stopped, so you won &a{won}&7. Well played !",
			"fr_FR", "&6BettingGames|Crash >> &7La valeur a crash à &a{value} &7et vous vous êtes arrêtés, donc vous gagnez &a{won}&7. Félicitations !"
			);

	public static final Text MSG_BETTINGGAMES_CRASHLOST = new Text(
			"MSG_BETTINGGAMES_CRASHLOST", file,
			"en_US", "&6BettingGames|Crash >> &7Value crashed at &c{value} &7and you didn't stopped, so you lost &c{lost}&7. Maybe you should stop earlier next time ?",
			"fr_FR", "&6BettingGames|Crash >> &7La valeur a crash à &c{value} &7et vous ne vous êtes pas arrêtés, donc vous perdez &c{lost}&7. Arrêtez-vous peut-être plus tôt la prochaîne fois ?"
			);

	public static final Text MSG_BETTINGGAMES_CRASHALREADYSTOPPED = new Text(
			"MSG_BETTINGGAMES_CRASHALREADYSTOPPED", file,
			"en_US", "&6BettingGames|Crash >> &7You already stopped at &a{value}&7.",
			"fr_FR", "&6BettingGames|Crash >> &7Vous vous êtes déjà arrêtés à &a{value}&7."
			);

	public static final Text MSG_BETTINGGAMES_CRASHCANTSTOPYET = new Text(
			"MSG_BETTINGGAMES_CRASHCANTSTOPYET", file,
			"en_US", "&6BettingGames|Crash >> &7You can't stop under &a1.0&7.",
			"fr_FR", "&6BettingGames|Crash >> &7Vous ne pouvez pas vous arrêter en-dessous de &a1.0&7."
			);

	public static final Text MSG_BETTINGGAMES_CRASHSTOPPED = new Text(
			"MSG_BETTINGGAMES_CRASHSTOPPED", file,
			"en_US", "&6BettingGames|Crash >> &7You stopped at &a{value} &7! Are you going to regret it ? Who knows...",
			"fr_FR", "&6BettingGames|Crash >> &7Vous vous arrêtez à &a{value} &7! Le regretterez-vous ? Qui sait..."
			);

	public static final Text MSG_BETTINGGAMES_JACKPOTWON = new Text(
			"MSG_BETTINGGAMES_JACKPOTWON", file,
			"en_US", "&6BettingGames|Jackpot >> &7You won &a{won} &7in your jackpot game ! Congratulations !",
			"fr_FR", "&6BettingGames|Jackpot >> &7Vous avez gagné &a{won} &7dans votre partie de jackpot ! Félicitations !"
			);

	public static final Text MSG_BETTINGGAMES_JACKPOTLOST = new Text(
			"MSG_BETTINGGAMES_JACKPOTLOST", file,
			"en_US", "&6BettingGames|Jackpot >> &c{winner} &7won your jackpot game ! You lost &c{lost}&7. Bet more for more chance to win !",
			"fr_FR", "&6BettingGames|Jackpot >> &c{winner} &7a gagné votre partie de jackpot ! Vous avez perdu &c{lost}&7. Pariez plus pour plus de chances de victoire !"
			);

	public static final Text MSG_BETTINGGAMES_RPSCHOOSE = new Text(
			"MSG_BETTINGGAMES_RPSCHOOSE", file,
			"en_US", "&6BettingGames|RPS >> &7You choose &a{choice}&7.",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez sélectionné &a{choice}&7."
			);

	public static final Text MSG_BETTINGGAMES_RPSROUNDWON = new Text(
			"MSG_BETTINGGAMES_RPSROUNDWON", file,
			"en_US", "&6BettingGames|RPS >> &7You &awon &7round &a{round} &7of your rock/paper/scissors game against &a{player} &7(&a{winnerchoice} &7wins against &a{looserchoice}&7). Keep going !",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez &agagné &7la manche &a{round} &7de voter partie de pierre/papier/ciseaux contre &a{player} &7(&a{winnerchoice} &7gagne contre &a{looserchoice}&7). Continuez comme ça !"
			);

	public static final Text MSG_BETTINGGAMES_RPSROUNDLOST = new Text(
			"MSG_BETTINGGAMES_RPSROUNDLOST", file,
			"en_US", "&6BettingGames|RPS >> &7You &clost &7round &c{round} &7of your rock/paper/scissors game against &c{player} &7(&c{looserchoice} &7looses against &c{winnerchoice}&7). Maybe you should reconsider your choice ?",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez &cperdu &7la manche &c{round} &7de votre match de pierre/papier/ciseaux &c{player} &7(&c{looserchoice} &7perd contre &c{winnerchoice}&7). Peut-être devriez-vous reconsidérer votre choix ?"
			);

	public static final Text MSG_BETTINGGAMES_RPSDEUCE = new Text(
			"MSG_BETTINGGAMES_RPSDEUCE", file,
			"en_US", "&6BettingGames|RPS >> &7You both choose &a{choice} &7! Let's try again.",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez tous les deux choisi &a{choice} &7! Réessayons."
			);

	public static final Text MSG_BETTINGGAMES_RPSWON = new Text(
			"MSG_BETTINGGAMES_RPSWON", file,
			"en_US", "&6BettingGames|RPS >> &7You won &a{won} &7in your rock/paper/scissors game against &a{player}&7. Congrats !",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez gagné &a{won} &7dans votre partie de pierre/papier/ciseaux contre &a{player}&7. Félicitations !"
			);

	public static final Text MSG_BETTINGGAMES_RPSLOST = new Text(
			"MSG_BETTINGGAMES_RPSLOST", file,
			"en_US", "&6BettingGames|RPS >> &7You &clost {lost} &7in your rock/paper/scissors against &c{player}&7. Meh, better luck next time !",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez &cperdu {lost} &7dans votre partie de pierre/papier/ciseaux &c{player}&7. Meh, plus de chance la prochaîne fois !"
			);

	// TODO : btw, this time limitation thing could be a problem, players could choose to stop deliberately because the score isn't looking good for them.
	public static final Text MSG_BETTINGGAMES_RPSCANCELTIME = new Text(
			"MSG_BETTINGGAMES_RPSCANCELTIME", file,
			"en_US", "&6BettingGames|RPS >> &7The game was cancelled because one of the participants took too much time to decide ! :/",
			"fr_FR", "&6BettingGames|RPS >> &7La partie a été arrêtée parce que l'un des participants a pris trop de temps pour décider ! :/"
			);

	public static final Text MSG_BETTINGGAMES_WHEELWON = new Text(
			"MSG_BETTINGGAMES_WHEELWON", file,
			"en_US", "&6BettingGames|Wheel >> &7You &awon &7{won} by betting on &a{choice}&7, well played !",
			"fr_FR", "&6BettingGames|Wheel >> &7Vous avez &cgagné &7{won} en misant sur &a{choice}&7, bien joué !"
			);

	public static final Text MSG_BETTINGGAMES_WHEELLOST = new Text(
			"MSG_BETTINGGAMES_WHEELLOST", file,
			"en_US", "&6BettingGames|Wheel >> &7You &clost &7{lost} by betting on &c{choice}&7... unlucky !",
			"fr_FR", "&6BettingGames|Wheel >> &7Vous avez &cgagné &7{lost} en misant sur &c{choice}&7... malchanceux !"
			);

	public static final Text MSG_BETTINGGAMES_UPGRADENOITEM = new Text(
			"MSG_BETTINGGAMES_UPGRADENOITEM", file,
			"en_US", "&6BettingGames|Upgrade >> &7You don't have this item in your inventory.",
			"fr_FR", "&6BettingGames|Upgrade >> &7Vous n'avez pas cet item dans votre inventaire."
			);

	public static final Text MSG_BETTINGGAMES_UPGRADESTART = new Text(
			"MSG_BETTINGGAMES_UPGRADESTART", file,
			"en_US", "&6BettingGames|Upgrade >> &7Choose an item to try to upgrade to it.",
			"fr_FR", "&6BettingGames|Upgrade >> &7Chosissez un item vers lequel essayer d'améliorer."
			);

	public static final Text MSG_BETTINGGAMES_UPGRADENOSPACE = new Text(
			"MSG_BETTINGGAMES_UPGRADENOSPACE", file,
			"en_US", "&6BettingGames|Upgrade >> &7You need &can empty slot in your inventory &7to upgrade to this item.",
			"fr_FR", "&6BettingGames|Upgrade >> &7Vous avez besoin &cd'une case vide dans votre inventaire &7pour améliorer vers cet item."
			);

	public static final Text MSG_BETTINGGAMES_UPGRADEWON = new Text(
			"MSG_BETTINGGAMES_UPGRADEWON", file,
			"en_US", "&6BettingGames|Upgrade >> &7You &asuccessfully &7upgraded your item. Amazing !",
			"fr_FR", "&6BettingGames|Upgrade >> &7Vous avez amélioré votre item &aavec succès&7. Formidable !"
			);

	public static final Text MSG_BETTINGGAMES_UPGRADELOST = new Text(
			"MSG_BETTINGGAMES_UPGRADELOST", file,
			"en_US", "&6BettingGames|Upgrade >> &7The upgrade &cdidn't work &7this time. Unlucky :(",
			"fr_FR", "&6BettingGames|Upgrade >> &7L'amélioration &cn'a pas marché &7cette fois. Pas de chance :("
			);

	// ------------------------------------------------------------
	// MISC
	// ------------------------------------------------------------

	public static final Text MISC_BETTINGGAMES_BETDESCRIPTION = new Text(
			"MISC_BETTINGGAMES_BETDESCRIPTION", file,
			"en_US", "{money}$ and {items}$ worth of items",
			"fr_FR", "{money}$ et {items}$ d'items"
			);

	public static final Text MISC_BETTINGGAMES_RPSROCK = new Text(
			"MISC_BETTINGGAMES_RPSROCK", file,
			"en_US", "rock",
			"fr_FR", "pierre"
			);

	public static final Text MISC_BETTINGGAMES_RPSPAPER = new Text(
			"MISC_BETTINGGAMES_RPSPAPER", file,
			"en_US", "paper",
			"fr_FR", "papier"
			);

	public static final Text MISC_BETTINGGAMES_RPSSCISSORS = new Text(
			"MISC_BETTINGGAMES_RPSSCISSORS", file,
			"en_US", "scissors",
			"fr_FR", "ciseaux"
			);

	public static final Text MISC_BETTINGGAMES_PLAYERPROFILE = new Text(
			"MISC_BETTINGGAMES_PLAYERPROFILE", file,
			"en_US", Utils.asList("&6&m     &r &6&l{player} &6&m     &r", "&7Rank &6#{ranking}", "&7Total points : &6{total_points}", "{detailed_points}"),
			"fr_FR", Utils.asList("&6&m     &r &6&l{player} &6&m     &r", "&7Rang &6#{ranking}", "&7Points totaux : &6{total_points}", "{detailed_points}")
			);

	public static final Text MISC_BETTINGGAMES_PLAYERPROFILEDETAIL = new Text(
			"MISC_BETTINGGAMES_PLAYERPROFILEDETAIL", file,
			"en_US", "&7{name} : &6{won}&7/&6{started} &7(win rate &6{win_rate}%&7)"
			);

	public static final Text MISC_BETTINGGAMES_BARGAMBLE = new Text(
			"MISC_BETTINGGAMES_PLAYERPROFILEDETAIL", file,
			"en_US", "Bargamble"
			);

	public static final Text MISC_BETTINGGAMES_COINFLIP = new Text(
			"MISC_BETTINGGAMES_COINFLIP", file,
			"en_US", "Coin flip",
			"fr_FR", "Pile ou face"
			);

	public static final Text MISC_BETTINGGAMES_CRASH = new Text(
			"MISC_BETTINGGAMES_CRASH", file,
			"en_US", "Crash"
			);

	public static final Text MISC_BETTINGGAMES_JACKPOT = new Text(
			"MISC_BETTINGGAMES_JACKPOT", file,
			"en_US", "Jackpot"
			);

	public static final Text MISC_BETTINGGAMES_ROCKPAPERSCISSORS = new Text(
			"MISC_BETTINGGAMES_ROCKPAPERSCISSORS", file,
			"en_US", "Rock/paper/scissors",
			"fr_FR", "Pierre/papier/ciseaux"
			);

	public static final Text MISC_BETTINGGAMES_UPGRADE = new Text(
			"MISC_BETTINGGAMES_UPGRADE", file,
			"en_US", "Upgrade"
			);

	public static final Text MISC_BETTINGGAMES_WHEEL = new Text(
			"MISC_BETTINGGAMES_WHEEL", file,
			"en_US", "Wheel",
			"fr_FR", "Roulette"
			);

	// ------------------------------------------------------------
	// GUI
	// ------------------------------------------------------------

	public static final Text GUI_BETTINGGAMES_RANKINGNAME = new Text(
			"GUI_BETTINGGAMES_RANKINGNAME", file,
			"en_US", "{name} ranking",
			"fr_FR", "Classement {name}"
			);

	public static final Text GUI_BETTINGGAMES_RANKINGGLOBALNAME = new Text(
			"GUI_BETTINGGAMES_RANKINGGLOBALNAME", file,
			"en_US", "global"
			);

	public static final Text GUI_BETTINGGAMES_WITHDRAWALNAME = new Text(
			"GUI_BETTINGGAMES_WITHDRAWALNAME", file,
			"en_US", "Withdraw won items",
			"fr_FR", "Retirer items gagnés"
			);

	public static final Text GUI_BETTINGGAMES_BETNAME = new Text(
			"GUI_BETTINGGAMES_BETNAME", file,
			"en_US", "Select your bet",
			"fr_FR", "Sélectionnez votre pari"
			);

	public static final Text GUI_BETTINGGAMES_RANKINGPLAYERLORE = new Text(
			"GUI_BETTINGGAMES_RANKINGPLAYERLORE", file,
			"en_US", Utils.asList("&7Rank &6#{ranking}", "&6{points} &7points", "", "&7Games :", "{detailed_points}", "", "&7Click to see profile"),
			"fr_FR", Utils.asList("&7Rang &6#{ranking}", "&6{points} &7points", "", "&7Jeux :", "{detailed_points}", "", "&7Cliquez pour voir le profil")
			);

	public static final Text GUI_BETTINGGAMES_RANKINGPLAYERLOREDETAIL = new Text(
			"MISC_BETTINGGAMES_PLAYERPROFILEDETAIL", file,
			"en_US", "&7- {name} : &6{won}&7/&6{started} &7(win rate &6{win_rate}%&7)"
			);

	public static final Text GUI_BETTINGGAMES_STOPITEM = new Text(
			"GUI_BETTINGGAMES_STOPITEM", file,
			"en_US", "&6Stop",
			"fr_FR", "&6S'arrêter"
			);

	public static final Text GUI_BETTINGGAMES_JACKPOTPLAYERITEMLORE = new Text(
			"GUI_BETTINGGAMES_JACKPOTPLAYERITEMLORE", file,
			"en_US", Utils.asList("&7Chance : &a{chance}")
			);

	public static final Text GUI_BETTINGGAMES_WHEELPLAYERITEMLORE = new Text(
			"GUI_BETTINGGAMES_WHEELPLAYERITEMLORE", file,
			"en_US", Utils.asList("&7Chance : &a{chance}")
			);

	public static final Text GUI_BETTINGGAMES_UPGRADEITEMLORE = new Text(
			"GUI_BETTINGGAMES_UPGRADEITEMLORE", file,
			"en_US", Utils.asList("&7Chance : &a{chance}%", "&7Cost : &a{cost}$"),
			"en_US", Utils.asList("&7Chance : &a{chance}%", "&7Prix : &a{cost}$")
			);

}
