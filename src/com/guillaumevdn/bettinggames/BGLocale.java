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
			"fr_FR", "&6BettingGames >> &7Vous ne pouvez pas vous défier vous-même... ^_^'",
			"it_IT", Utils.asList("&6BettingGames >> &7Non puoi sfidare te stesso... ^_^'"),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jūs negalite žaisti su savimi..."),
			"zh_TW", Utils.asList("&6BettingGames >> &7你不能挑戰你自己...")
			);

	public static final Text MSG_BETTINGGAMES_ERRORMAXBETVALUE = new Text(
			"MSG_BETTINGGAMES_ERRORMAXBETVALUE", file,
			"en_US", "&6BettingGames >> &7You reached the bet limit ! (&a{current}$&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez atteint la limite de valeur à parier ! (&a{current}$&7)",
			"it_IT", Utils.asList("&6BettingGames >> &7Hai raggiunto il limite delle scommesse! (&a{current}$&7)"),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jūs pasiekėte limitą ! (&a{current}$&7)"),
			"zh_TW", Utils.asList("&6BettingGames >> &7你達到了賭博上限! (&a{current}$&7)")
			);

	public static final Text MSG_BETTINGGAMES_ERRORMINMONEYBETVALUE = new Text(
			"MSG_BETTINGGAMES_ERRORMINMONEYBETVALUE", file,
			"en_US", "&6BettingGames >> &7You need to bet at least &c{money}&7.",
			"fr_FR", "&6BettingGames >> &7Vous devez parier au moins &c{money}&7.",
			"it_IT", Utils.asList("&6BettingGames >> &7Devi scommettere almeno &c{money}&7."),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jums reikia pastatyti mažiausiai &c{money}&7."),
			"zh_TW", Utils.asList("&6BettingGames >> &7你最少必須要下注 &c{money}$")
			);

	public static final Text MSG_BETTINGGAMES_CANTBETITEM = new Text(
			"MSG_BETTINGGAMES_CANTBETITEM", file,
			"en_US", "&6BettingGames >> &7You can't bet this item.",
			"fr_FR", "&6BettingGames >> &7Vous ne pouvez pas parier cet item.",
			"it_IT", Utils.asList("&6BettingGames >> &7Non puoi scommettere questo oggetto."),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jūs negalite statyti šio daikto."),
			"zh_TW", Utils.asList("&6BettingGames >> &7你不能使用這個物品當賭注")
			);

	public static final Text MSG_BETTINGGAMES_NOITEM = new Text(
			"MSG_BETTINGGAMES_NOITEM", file,
			"en_US", "&6BettingGames >> &7You don't have &c{item} &7in your inventory.",
			"fr_FR", "&6BettingGames >> &7Vous n'avez pas &c{item} &7dans votre inventaire.",
			"it_IT", Utils.asList("&6BettingGames >> &7Non hai &c{item} &7nel tuo inventario."),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jūs neturite tokio daikto inventoriuje."),
			"zh_TW", Utils.asList("&6BettingGames >> &7你的包包內並沒有 &c{item} ")
			);

	public static final Text MSG_BETTINGGAMES_UNKNOWNBARGAMBLE = new Text(
			"MSG_BETTINGGAMES_UNKNOWNBARGAMBLE", file,
			"en_US", "&6BettingGames|Bargamble >> &7Couldn't find bargamble item &c{item} &7in game &c{game}&7.",
			"fr_FR", "&6BettingGames|Bargamble >> &7Impossible de trouver l'item &c{item} &7dans le bargamble &c{game}&7.",
			"it_IT", Utils.asList("&6BettingGames|Bargamble >> &7Non è possibile trovare l'oggetto &c{item} &7nel bargamble &c{game}&7."),
			"lt_LT", Utils.asList("&6BettingGames >> &7Nepavyko rasti elimento &c{item} &7žaidime &c{game}&7..."),
			"zh_TW", Utils.asList("&6BettingGames|Bargamble >> &7在遊戲 &c{game} &7找不到酒吧賭博的物品 &c{item}")
			);

	public static final Text MSG_BETTINGGAMES_WITHDRAWALREMINDER = new Text(
			"MSG_BETTINGGAMES_WITHDRAWALREMINDER", file,
			"en_US", "&6BettingGames >> &7You won items but didn't withdraw them ! There are &a{items} item{plural} &7in your GUI withdrawal GUI (&a/bettinggames withdraw&7).",
			"fr_FR", "&6BettingGames >> &7Vous avez gagné des items mais ne les avez pas récupérés ! Il y a &a{items} item{plural} &7dans votre GUI de récupération (&a/bettinggames withdraw&7).",
			"it_IT", Utils.asList("&6BettingGames >> &7Hai vinto gli oggetti ma non li hai ritirati ! Ci sono &a{items} oggetti{plural} &7nella gui dei premi da ritirare (&a/bettinggames withdraw&7)."),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jūs laimėjote daiktus, bet jų neatsiėmėte! Yra &a{items}"),
			"zh_TW", Utils.asList("&6BettingGames >> &7你贏得了物品但是你沒有將他們領出，目前有 &a{items}  &7在暫存 空間內(&a使用:&f/bettinggames")
			);

	public static final Text MSG_BETTINGGAMES_MONEYASK = new Text(
			"MSG_BETTINGGAMES_MONEYASK", file,
			"en_US", "&6BettingGames >> &7Type in the chat how much money you want to add to your bet ! (currently &a{current}$&7/&a{max}$&7)",
			"fr_FR", "&6BettingGames >> &7Écrivez dans le chat combien d'argent vous voulez ajouter à votre pari ! (actuellement &a{current}$&7/&a{max}$&7)",
			"it_IT", Utils.asList("&6BettingGames >> &7Digita in chat quanti soldi vuoi aggiungere alla scommessa! (attualmente &a{current}$&7/&a{max}$&7)"),
			"lt_LT", Utils.asList("&6BettingGames >> &7Įveskitę pinigų sumą kurią norite statyti į pranešimų langą"),
			"zh_TW", Utils.asList("&6BettingGames >> &7在聊天室輸入你要下注的金額! (目前資訊: &a{current}$&7/&a{max}$&7}")
			);

	public static final Text MSG_BETTINGGAMES_MONEYADD = new Text(
			"MSG_BETTINGGAMES_MONEYADD", file,
			"en_US", "&6BettingGames >> &7You added &a{money} &7to your bet ! (total &a{current}$&7/&a{max}$&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez ajouté &a{money} &7à votre pari ! (total &a{current}$&7/&a{max}$&7)",
			"it_IT", Utils.asList("&6BettingGames >> &7Hai aggiunto &a{money} &7Alla tua scommessa ! (total &a{current}$&7/&a{max}$&7)"),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jūs pridėjote &a{money} &7prie savo statymo! (Šiuo metu"),
			"zh_TW", Utils.asList("&6BettingGames >> &7你在賭盤內下注 &a{money}$ (總計: &a{current}$&7/&a{max}$&7)")
			);

	public static final Text MSG_BETTINGGAMES_MONEYRESET = new Text(
			"MSG_BETTINGGAMES_MONEYRESET", file,
			"en_US", "&6BettingGames >> &7You took &c{money} &7from your bet. (total &c{current}$&7/&c{max}$&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez récupéré &c{money} &7de votre pari. (total &c{current}$&7/&c{max}$&7)",
			"it_IT", Utils.asList("&6BettingGames >> &7Hai levato &c{money} &7dalla tua scommessa. (totale &c{current}$&7/&c{max}$&7)"),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jūs paėmėte &c{money} &7iš savo statymo. (Šiuo metu yra"),
			"zh_TW", Utils.asList("&6BettingGames >> &7你從賭盤內取回 &c{money}$ (總計: &a{current}$&7/&a{max}$&7)")
			);

	public static final Text MSG_BETTINGGAMES_ITEMADD = new Text(
			"MSG_BETTINGGAMES_ITEMADD", file,
			"en_US", "&6BettingGames >> &7You added &a{amount} item{plural} &7for a value of &a{value}$ &7to your bet ! (total &a{current}&7/&a{max}&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez ajouté &a{amount} item{plural} &7pour une valeur de &a{value}$ &7à votre pari ! (total &a{current}&7/&a{max}&7)",
			"it_IT", Utils.asList("&6BettingGames >> &7Hai aggiunto &a{amount} oggetti{plural} &7per un valore di &a{value}$ &7alla tua scommessa ! (totale &a{current}&7/&a{max}&7)"),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jūs pridėjote &a{amount} daiktų{plural} &7vertė &a{value}$"),
			"zh_TW", Utils.asList("&6BettingGames >> &7你新增了 &a{amount} 個物品&7價值 &a{value}$ &7當你的賭注! (總計 &a{current}&7/&a{max}$&7)")
			);

	public static final Text MSG_BETTINGGAMES_ITEMSRESET = new Text(
			"MSG_BETTINGGAMES_ITEMSRESET", file,
			"en_US", "&6BettingGames >> &7You took &c{items} item{plural} &7from your bet. (total &c{current}&7/&c{max}&7)",
			"fr_FR", "&6BettingGames >> &7Vous avez récupéré &c{items} item{plural} &7de votre pari. (total &c{current}&7/&c{max}&7)",
			"it_IT", Utils.asList("&6BettingGames >> &7Hai levato &c{items} oggetti{plural} &7dalla tua scommessa. (totale &c{current}&7/&c{max}&7)"),
			"lt_LT", Utils.asList("&6BettingGames >> &7Jūs paėmėte &c{items} daiktų{plural} &7iš savo statymo."),
			"zh_TW", Utils.asList("&6BettingGames >> &7你從賭盤內取回 &c{items) &7個物品 (總計: &a{current}$&7/&a{max}$&7)")
			);

	public static final Text MSG_BETTINGGAMES_BARGAMBLENOSPACE = new Text(
			"MSG_BETTINGGAMES_BARGAMBLENOSPACE", file,
			"en_US", "&6BettingGames|Bargamble >> &7You need &can empty slot in your inventory &7to buy this bargamble bottle.",
			"fr_FR", "&6BettingGames|Bargamble >> &7Vous avez besoin &cd'une case vide dans votre inventaire &7pour acheter cette bouteille de bargamble.",
			"it_IT", Utils.asList("&6BettingGames|Bargamble >> &7Hai bisogno &di uno slot vuoto nell'inventario &7per comprare una bottiglia di bargamble."),
			"lt_LT", Utils.asList("&6BettingGames|Buteliukai >> &7Jūs neturite &cpakankamai tusčios vietos savo"),
			"zh_TW", Utils.asList("&6BettingGames|Bargamble >> &7你必須要在包包內空出&c一格空間&7才能購買幸運調酒")
			);

	public static final Text MSG_BETTINGGAMES_BARGAMBLEBUY = new Text(
			"MSG_BETTINGGAMES_BARGAMBLEBUY", file,
			"en_US", "&6BettingGames|Bargamble >> &7You just bought one &a{name} &7bargamble bottle ! Drink it to try your luck !",
			"fr_FR", "&6BettingGames|Bargamble >> &7Vous avez acheté une bouteille bargamble &a{name} &7! Buvez-la pour tenter votre chance !",
			"it_IT", Utils.asList("&6BettingGames|Bargamble >> &7Hai comprato una bottiglia di &a{name} &7bargamble ! Bevila e spera di essere fortunato!"),
			"lt_LT", Utils.asList("&6BettingGames|Buteliukai >> &7Jus tiesiog nusipirkite vieną &a{name} &7bargamble"),
			"zh_TW", Utils.asList("&6BettingGames|Bargamble >> &7你購買了一瓶 &a{name} &7調酒!喝了它賭看看你的運氣")
			);

	public static final Text MSG_BETTINGGAMES_BARGAMBLEWON = new Text(
			"MSG_BETTINGGAMES_BARGAMBLEWON", file,
			"en_US", "&6BettingGames|Bargamble >> &7You got &a{amount}$ &7(&a{percentage}% &7of initial cost) by drinking the &a{name} &7bargamble bottle. That's a GG !",
			"fr_FR", "&6BettingGames|Bargamble >> &7Vous avez reçu &a{amount}$ &7(&a{percentage}% &7du coût initial) en buvant la bouteille &a{name} &7du bargamble. C'est le GG !",
			"it_IT", Utils.asList("&6BettingGames|Bargamble >> &7Hai ricevuto &a{amount}$ &7(&a{percentage}% &7di costo iniziare) bevendo una bottiglia di &a{name} &7bargamble. GG !"),
			"lt_LT", Utils.asList("&6BettingGames|Buteliukai >> &7Jūs gavote &a{amount}$ &7(&a{percentage}% &7pradinių"),
			"zh_TW", Utils.asList("&6BettingGames|Bargamble >> &7你獲得了 &a{amount}$ &7(購買價格的 &a{percentage}%&7)")
			);

	public static final Text MSG_BETTINGGAMES_BARGAMBLELOST = new Text(
			"MSG_BETTINGGAMES_BARGAMBLELOST", file,
			"en_US", "&6BettingGames|Bargamble >> &7You got &c{amount}$ &7(&c{percentage}% &7of initial cost) by drinking the &c{name} &7bargamble bottle. Luck wasn't on your side this time !",
			"fr_FR", "&6BettingGames|Bargamble >> &7Vous avez reçu &c{amount}$ &7(&c{percentage}% &7du coût initial) en buvant la bouteille &c{name} &7du bargamble. La chance n'était pas de votre côté cette fois !",
			"it_IT", Utils.asList("&6BettingGames|Bargamble >> &7Hai ricevuto &c{amount}$ &7(&c{percentage}% &7di costo iniziale) bevendo la bottiglia di &c{name} &7bargamble. La fortuna non era con te !"),
			"lt_LT", Utils.asList("&6BettingGames|Buteliukai >> &7Jūs gavote &c{amount}$ &7(&c{percentage}% &7pradinių"),
			"zh_TW", Utils.asList("&6BettingGames|Bargamble >> &7你獲得了 &c{amount}$ &7(購買價格的 &c{percentage}%&7)")
			);

	public static final Text MSG_BETTINGGAMES_COINFLIPWON = new Text(
			"MSG_BETTINGGAMES_COINFLIPWON", file,
			"en_US", "&6BettingGames|CoinFlip >> &7You won &a{won} &7in your coin flip game against &a{player}&7. Congrats !",
			"fr_FR", "&6BettingGames|CoinFlip >> &7Vous avez gagné &a{won} &7dans votre partie de coin flip contre &a{player}&7. Félicitations !",
			"it_IT", Utils.asList("&6BettingGames|CoinFlip >> &7Hai vinto &a{won} &7nel coin flip creato da te &a{player}&7. Complimenti!"),
			"lt_LT", Utils.asList("&6BettingGames|Monetos >> &7Jūs laimėjote &a{won} &7savo monetų žaidime prieš"),
			"zh_TW", Utils.asList("&6BettingGames|CoinFlip >> &7你在硬幣翻轉中贏過 &a{player} &7獲得了 &a{won}")
			);

	public static final Text MSG_BETTINGGAMES_COINFLIPLOST = new Text(
			"MSG_BETTINGGAMES_COINFLIPLOST", file,
			"en_US", "&6BettingGames|CoinFlip >> &7You &clost {lost} &7in your coin flip game against &c{player}&7. Meh, better luck next time !",
			"fr_FR", "&6BettingGames|CoinFlip >> &7Vous avez &cperdu {lost} &7dans votre partie de coin flip contre &c{player}&7. Meh, plus de chance la prochaîne fois !",
			"it_IT", Utils.asList("&6BettingGames|CoinFlip >> &7Hai &cperso {lost} &7rigioca con &c{player}&7. Meh, sarai fortunato la prossima volta !"),
			"lt_LT", Utils.asList("&6BettingGames|Monetos >> &7Jūs &cpralaimėjote {lost} &7monetų žaidime prieš  &c{player}&7."),
			"zh_TW", Utils.asList("&6BettingGames|CoinFlip >> &7你在硬幣翻轉中輸給 &c{player} &7損失了 &c{lost} &7下次會更好的")
			);

	public static final Text MSG_BETTINGGAMES_CRASHSTOPPEDLOST = new Text(
			"MSG_BETTINGGAMES_CRASHSTOPPEDLOST", file,
			"en_US", "&6BettingGames|Crash >> &7Value crashed at &c{value} &7and you stopped at &c{stopped}&7, so you got &c{won} &7back from your bet. Meh.",
			"fr_FR", "&6BettingGames|Crash >> &7La valeur a crash à &c{value} &7et vous vous êtes arrêté à &c{stopped}&7, donc vous récupérez &c{won} &7de votre pari. Meh.",
			"lt_LT", Utils.asList("&6BettingGames|Bumpk >> &7Bumpk suma &c{value} &7ir sustojote prie &c{stopped}&7,"),
			"zh_TW", Utils.asList("&6BettingGames|Crash >> &7轉盤停在 &c{vaule} &7但你停在 &c{stopped} &7所以你從賭盤內損失了")
			);

	public static final Text MSG_BETTINGGAMES_CRASHSTOPPEDWON = new Text(
			"MSG_BETTINGGAMES_CRASHWON", file,
			"en_US", "&6BettingGames|Crash >> &7Value crashed at &a{value} &7and you stopped at &a{stopped}&7, so you won &a{won}&7. Well played !",
			"fr_FR", "&6BettingGames|Crash >> &7La valeur a crash à &a{value} &7et vous vous êtes arrêtés à &a{stopped}&7, donc vous gagnez &a{won}&7. Félicitations !",
			"it_IT", Utils.asList("&6BettingGames|Crash >> &7Valore schiantato a &a{value} &7e ti sei fermato, percui hai vinto &a{won}&7. Ben fatto !")
			);

	public static final Text MSG_BETTINGGAMES_CRASHLOST = new Text(
			"MSG_BETTINGGAMES_CRASHLOST", file,
			"en_US", "&6BettingGames|Crash >> &7Value crashed at &c{value} &7and you didn't stopped, so you lost &c{lost}&7. Maybe you should stop earlier next time ?",
			"fr_FR", "&6BettingGames|Crash >> &7La valeur a crash à &c{value} &7et vous ne vous êtes pas arrêtés, donc vous perdez &c{lost}&7. Arrêtez-vous peut-être plus tôt la prochaîne fois ?",
			"it_IT", Utils.asList("&6BettingGames|Crash >> &7Valore schiantato a &c{value} &7e non ti puoi fermare, hai perso &c{lost}&7. Forse dovresti fermarti prima la prossima volta ?"),
			"lt_LT", Utils.asList("&6BettingGames|Bumpk >> &7Bumpk suma &c{value} &7ir tu nesustojai, ir pralošėte"),
			"zh_TW", Utils.asList("&6BettingGames|Crash >> &7轉盤停在 &c{value} &7但是你沒有按停，所以你損失了 &c{lost}&7。或許你下一次要提早按停?")
			);

	public static final Text MSG_BETTINGGAMES_CRASHALREADYSTOPPED = new Text(
			"MSG_BETTINGGAMES_CRASHALREADYSTOPPED", file,
			"en_US", "&6BettingGames|Crash >> &7You already stopped at &a{value}&7.",
			"fr_FR", "&6BettingGames|Crash >> &7Vous vous êtes déjà arrêtés à &a{value}&7.",
			"it_IT", Utils.asList("&6BettingGames|Crash >> &7Hai già fermato a &a{value}&7."),
			"lt_LT", Utils.asList("&6BettingGames|Bumpk >> &7Jūs sustojote ties &a{value}&7."),
			"zh_TW", Utils.asList("&6BettingGames|Crash >> &7你已經在 &a{vaule} &7時按停了")
			);

	public static final Text MSG_BETTINGGAMES_CRASHCANTSTOPYET = new Text(
			"MSG_BETTINGGAMES_CRASHCANTSTOPYET", file,
			"en_US", "&6BettingGames|Crash >> &7You can't stop under &a1.0&7.",
			"fr_FR", "&6BettingGames|Crash >> &7Vous ne pouvez pas vous arrêter en-dessous de &a1.0&7.",
			"it_IT", Utils.asList("&6BettingGames|Crash >> &7Non puoi fermare sotto l'&a1.0&7."),
			"lt_LT", Utils.asList("&6BettingGames|Bumpk >> &7Jūs negalite sustoti pagal &a1.0&7."),
			"zh_TW", Utils.asList("&6BettingGames|Crash >> &7你不能在 &a1.0 &7以下按停")
			);

	public static final Text MSG_BETTINGGAMES_CRASHSTOPPED = new Text(
			"MSG_BETTINGGAMES_CRASHSTOPPED", file,
			"en_US", "&6BettingGames|Crash >> &7You stopped at &a{value} &7! Are you going to regret it ? Who knows...",
			"fr_FR", "&6BettingGames|Crash >> &7Vous vous arrêtez à &a{value} &7! Le regretterez-vous ? Qui sait...",
			"it_IT", Utils.asList("&6BettingGames|Crash >> &7Ti sei fermato a &a{value} &7! Hai intenzione di rimpiangerlo? Chissà..."),
			"lt_LT", Utils.asList("&6BettingGames|Bumpk >> &7Jūs sustojote ties &a{value} &7! Ar ketini dėl to"),
			"zh_TW", Utils.asList("&6BettingGames|Crash >> &7你在 &a{value} &7時按停! 會不會後悔呢? 誰知道...")
			);

	public static final Text MSG_BETTINGGAMES_JACKPOTWON = new Text(
			"MSG_BETTINGGAMES_JACKPOTWON", file,
			"en_US", "&6BettingGames|Jackpot >> &7You won &a{won} &7in your jackpot game ! Congratulations !",
			"fr_FR", "&6BettingGames|Jackpot >> &7Vous avez gagné &a{won} &7dans votre partie de jackpot ! Félicitations !",
			"it_IT", Utils.asList("&6BettingGames|Jackpot >> &7Hai vinto &a{won} &7nella tua partita di jackpot ! Congratulazione !"),
			"lt_LT", Utils.asList("&6BettingGames|Jackpotas >> &7Jūs laimėjote &a{won} &7savo jackpoto žaidime"),
			"zh_TW", Utils.asList("&6BettingGames|Jackpot >> &7你在獎持內贏得了 &a{won} &7恭喜!")
			);

	public static final Text MSG_BETTINGGAMES_JACKPOTLOST = new Text(
			"MSG_BETTINGGAMES_JACKPOTLOST", file,
			"en_US", "&6BettingGames|Jackpot >> &c{winner} &7won your jackpot game ! You lost &c{lost}&7. Bet more for more chance to win !",
			"fr_FR", "&6BettingGames|Jackpot >> &c{winner} &7a gagné votre partie de jackpot ! Vous avez perdu &c{lost}&7. Pariez plus pour plus de chances de victoire !",
			"it_IT", Utils.asList("&6BettingGames|Jackpot >> &c{winner} &7ha vinto a jackpot ! Hai perso &c{lost}&7. Più scommetti più hai probabilità di vincere !"),
			"lt_LT", Utils.asList("&6BettingGames|Jackpotas >> &c{winner} &7laimėjo jackpoto žaidime ! Jūs praradote"),
			"zh_TW", Utils.asList("&6BettingGames|Jackpot >> &c{winner} &7在獎池內獲勝! 你損失了 &c{lost} ")
			);

	public static final Text MSG_BETTINGGAMES_RPSCHOOSE = new Text(
			"MSG_BETTINGGAMES_RPSCHOOSE", file,
			"en_US", "&6BettingGames|RPS >> &7You choose &a{choice}&7.",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez sélectionné &a{choice}&7.",
			"it_IT", Utils.asList("&6BettingGames|RPS >> &7Hai selezionato &a{choice}&7."),
			"lt_LT", Utils.asList("&6BettingGames|APŽ >> &7Jūsų pasirinkimas &a{choice}&7."),
			"zh_TW", Utils.asList("&6BettingGames|RPS >> &7你選擇了 &a{choice}")
			);

	public static final Text MSG_BETTINGGAMES_RPSROUNDWON = new Text(
			"MSG_BETTINGGAMES_RPSROUNDWON", file,
			"en_US", "&6BettingGames|RPS >> &7You &awon &7round &a{round} &7of your rock/paper/scissors game against &a{player} &7(&a{winnerchoice} &7wins against &a{looserchoice}&7). Keep going !",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez &agagné &7la manche &a{round} &7de voter partie de pierre/papier/ciseaux contre &a{player} &7(&a{winnerchoice} &7gagne contre &a{looserchoice}&7). Continuez comme ça !",
			"it_IT", Utils.asList("&6BettingGames|RPS >> &7Hai &avinto &7il round &a{round} &7su carta sasso forbici &a{player} &7(&a{winnerchoice} &7ha rivinto &a{looserchoice}&7). Keep going !"),
			"lt_LT", Utils.asList("&6BettingGames|APŽ >> &7Jūs &alaimėjote &7rounde &a{round} &7su savo akmuo/popierius/žirklės"),
			"zh_TW", Utils.asList("&6BettingGames|RPS >> &7你在 剪刀/石頭/布 的遊戲中 第 &a{round} &7回合，打敗了 &a{player}")
			);

	public static final Text MSG_BETTINGGAMES_RPSROUNDLOST = new Text(
			"MSG_BETTINGGAMES_RPSROUNDLOST", file,
			"en_US", "&6BettingGames|RPS >> &7You &clost &7round &c{round} &7of your rock/paper/scissors game against &c{player} &7(&c{looserchoice} &7looses against &c{winnerchoice}&7). Maybe you should reconsider your choice ?",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez &cperdu &7la manche &c{round} &7de votre match de pierre/papier/ciseaux &c{player} &7(&c{looserchoice} &7perd contre &c{winnerchoice}&7). Peut-être devriez-vous reconsidérer votre choix ?",
			"it_IT", Utils.asList("&6BettingGames|RPS >> &7Hai &cperso &7un round &c{round} &7su sasso carta forbici dinuovo &c{player} &7(&c{looserchoice} &7ha perso nuovamente &c{winnerchoice}&7). forse dovresti riconsiderare la tua scelta?"),
			"lt_LT", Utils.asList("&6BettingGames|APŽ >> &7Jūs &cpralošėte &7rounde &c{round} &7su savo akmuo/popierius/žirklės"),
			"zh_TW", Utils.asList("&6BettingGames|RPS >> &7你在 剪刀/石頭/布 的遊戲中 第 &c{round} &7回合，輸給了 &c{player}")
			);

	public static final Text MSG_BETTINGGAMES_RPSDEUCE = new Text(
			"MSG_BETTINGGAMES_RPSDEUCE", file,
			"en_US", "&6BettingGames|RPS >> &7You both choose &a{choice} &7! Let's try again.",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez tous les deux choisi &a{choice} &7! Réessayons.",
			"it_IT", Utils.asList("&6BettingGames|RPS >> &7Entrambi scegliete &a{choice} &7! Riprova."),
			"lt_LT", Utils.asList("&6BettingGames|APŽ >> &7Jūs abu pasirenkate &a{choice} &7! Pabandykime dar kartą."),
			"zh_TW", Utils.asList("&6BettingGames|RPS >> &7你們都選擇了 &a{choice} &7平手所以再對決一次!!")
			);

	public static final Text MSG_BETTINGGAMES_RPSWON = new Text(
			"MSG_BETTINGGAMES_RPSWON", file,
			"en_US", "&6BettingGames|RPS >> &7You won &a{won} &7in your rock/paper/scissors game against &a{player}&7. Congrats !",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez gagné &a{won} &7dans votre partie de pierre/papier/ciseaux contre &a{player}&7. Félicitations !",
			"it_IT", Utils.asList("&6BettingGames|RPS >> &7Hai vinto &a{won} &7su sasso carta forbici &a{player}&7. Congratulazioni!"),
			"lt_LT", Utils.asList("&6BettingGames|APŽ >> &7Jūs laimėjote &a{won} &7su savo pasirinkimu akmuo/popierius/žirklės"),
			"zh_TW", Utils.asList("&6BettingGames|RPS >> &7你在 剪刀/石頭/布 的遊戲中，打敗了 &a{player} &7贏得 &a{won}")
			);

	public static final Text MSG_BETTINGGAMES_RPSLOST = new Text(
			"MSG_BETTINGGAMES_RPSLOST", file,
			"en_US", "&6BettingGames|RPS >> &7You &clost {lost} &7in your rock/paper/scissors against &c{player}&7. Meh, better luck next time !",
			"fr_FR", "&6BettingGames|RPS >> &7Vous avez &cperdu {lost} &7dans votre partie de pierre/papier/ciseaux &c{player}&7. Meh, plus de chance la prochaîne fois !",
			"it_IT", Utils.asList("&6BettingGames|RPS >> &7Hai &cperso {lost} &7nuovamente a sasso carta forbici &c{player}&7. Meh, Sarai fortunato la prossima volta!"),
			"lt_LT", Utils.asList("&6BettingGames|APŽ >> &7Jūs &cpralaimėjote {lost} &7su savo pasirinkimu akmuo/popierius/žirklės"),
			"zh_TW", Utils.asList("&6BettingGames|RPS >> &7你在 剪刀/石頭/布 的遊戲中，輸給了 &c{player} &7損失 &c{lost}")
			);

	// TODO : btw, this time limitation thing could be a problem, players could choose to stop deliberately because the score isn't looking good for them.
	public static final Text MSG_BETTINGGAMES_RPSCANCELTIME = new Text(
			"MSG_BETTINGGAMES_RPSCANCELTIME", file,
			"en_US", "&6BettingGames|RPS >> &7The game was cancelled because one of the participants took too much time to decide ! :/",
			"fr_FR", "&6BettingGames|RPS >> &7La partie a été arrêtée parce que l'un des participants a pris trop de temps pour décider ! :/",
			"it_IT", Utils.asList("&6BettingGames|RPS >> &7Il gioco è stato cancellato poichè un giocatore ci ha messo tanto a scegliere! :/"),
			"lt_LT", Utils.asList("&6BettingGames|APŽ >> &7Žaidimas buvo atšauktas, nes vienas iš dalyvių per daug"),
			"zh_TW", Utils.asList("&6BettingGames|RPS >> &7遊戲已取消，因為對手在選擇上花太久的時間了!")
			);

	public static final Text MSG_BETTINGGAMES_WHEELWON = new Text(
			"MSG_BETTINGGAMES_WHEELWON", file,
			"en_US", "&6BettingGames|Wheel >> &7You &awon &7{won} by betting on &a{choice}&7, well played !",
			"fr_FR", "&6BettingGames|Wheel >> &7Vous avez &agagné &7{won} en misant sur &a{choice}&7, bien joué !",
			"it_IT", Utils.asList("&6BettingGames|Wheel >> &7Hai &avinto &7{won} scommettendo &a{choice}&7, bella giocata !"),
			"lt_LT", Utils.asList("&6BettingGames|Ruletė >> &7Jūs &alaimėjote &7{won} lažybose su &a{choice}&7,"),
			"zh_TW", Utils.asList("&6BettingGames|Wheel >> &7你下注在 &a{choice} &7所以贏得了 &7{won}")
			);

	public static final Text MSG_BETTINGGAMES_WHEELLOST = new Text(
			"MSG_BETTINGGAMES_WHEELLOST", file,
			"en_US", "&6BettingGames|Wheel >> &7You &clost &7{lost} by betting on &c{choice}&7... unlucky !",
			"fr_FR", "&6BettingGames|Wheel >> &7Vous avez &cperdu &7{lost} en misant sur &c{choice}&7... malchanceux !",
			"it_IT", Utils.asList("&6BettingGames|Wheel >> &7Hai &cperso &7{lost} scommettendo &c{choice}&7... sfortunato !"),
			"lt_LT", Utils.asList("&6BettingGames|Ruletė >> &7Jūs &cpralošėte &7{lost} su savo pasirinkimu &c{choice}&7..."),
			"zh_TW", Utils.asList("&6BettingGames|Wheel >> &7你下注在 &c{choice} &7所以損失了 &c{lost}")
			);

	public static final Text MSG_BETTINGGAMES_UPGRADENOITEM = new Text(
			"MSG_BETTINGGAMES_UPGRADENOITEM", file,
			"en_US", "&6BettingGames|Upgrade >> &7You don't have this item in your inventory.",
			"fr_FR", "&6BettingGames|Upgrade >> &7Vous n'avez pas cet item dans votre inventaire.",
			"it_IT", Utils.asList("&6BettingGames|Upgrade >> &7Non hai questo oggetto nel tuo invetario."),
			"lt_LT", Utils.asList("&6BettingGames|Tobulinimas >> &7Jūs neturite tokio daikto davo inventoriuje."),
			"zh_TW", Utils.asList("&6BettingGames|Upgrade >> &7你的背包中並沒有這個物品")
			);

	public static final Text MSG_BETTINGGAMES_UPGRADESTART = new Text(
			"MSG_BETTINGGAMES_UPGRADESTART", file,
			"en_US", "&6BettingGames|Upgrade >> &7Choose an item to try to upgrade to it.",
			"fr_FR", "&6BettingGames|Upgrade >> &7Chosissez un item vers lequel essayer d'améliorer.",
			"it_IT", Utils.asList("&6BettingGames|Upgrade >> &7Scegli un oggetto che vuoi provare a migliorare."),
			"lt_LT", Utils.asList("&6BettingGames|Tobulinimas >> &7Pasirinkite daiktą kurį norite tobulinti."),
			"zh_TW", Utils.asList("&6BettingGames|Upgrade >> &7選擇一個物品並試著升級它")
			);

	public static final Text MSG_BETTINGGAMES_UPGRADENOSPACE = new Text(
			"MSG_BETTINGGAMES_UPGRADENOSPACE", file,
			"en_US", "&6BettingGames|Upgrade >> &7You need &can empty slot in your inventory &7to upgrade to this item.",
			"fr_FR", "&6BettingGames|Upgrade >> &7Vous avez besoin &cd'une case vide dans votre inventaire &7pour améliorer vers cet item.",
			"it_IT", Utils.asList("&6BettingGames|Upgrade >> &7Hai bisogno &cdi uno slot vuoto nel tuo inventario &7per migliorare questo oggetto."),
			"lt_LT", Utils.asList("&6BettingGames|Tobulinimas >> &7Jūs neturite &ctusčios vietos inventoriuje &7norint"),
			"zh_TW", Utils.asList("&6BettingGames|Upgrade >> &7你的包包中至少要有&c一個空位&7才能升級這個物品")
			);

	public static final Text MSG_BETTINGGAMES_UPGRADEWON = new Text(
			"MSG_BETTINGGAMES_UPGRADEWON", file,
			"en_US", "&6BettingGames|Upgrade >> &7You &asuccessfully &7upgraded your item. Amazing !",
			"fr_FR", "&6BettingGames|Upgrade >> &7Vous avez amélioré votre item &aavec succès&7. Formidable !",
			"it_IT", Utils.asList("&6BettingGames|Upgrade >> &7Hai migliorato con &asuccesso &7il tuo oggetto. Amazing !"),
			"lt_LT", Utils.asList("&6BettingGames|Tobulinimas >> &7Jūs &asiekmingai &7patobulinote savo daiktą."),
			"zh_TW", Utils.asList("&6BettingGames|Upgrade >> &7你 &a成功的 &升級了物品~ 驚喜!!")
			);

	public static final Text MSG_BETTINGGAMES_UPGRADELOST = new Text(
			"MSG_BETTINGGAMES_UPGRADELOST", file,
			"en_US", "&6BettingGames|Upgrade >> &7The upgrade &cdidn't work &7this time. Unlucky :(",
			"fr_FR", "&6BettingGames|Upgrade >> &7L'amélioration &cn'a pas marché &7cette fois. Pas de chance :(",
			"it_IT", Utils.asList("&6BettingGames|Upgrade >> &7Il miglioramento &cnon andrà &7in questo momento. Sfortunatamente :("),
			"lt_LT", Utils.asList("&6BettingGames|Tobulinimas >> &7Šis patobulinimas &cneveikia &7šiuo metu. Nesiseka"),
			"zh_TW", Utils.asList("&6BettingGames|Upgrade >> &7你對這個物品的升級 &c失敗了~ &7真是不幸:(")
			);

	// ------------------------------------------------------------
	// MISC
	// ------------------------------------------------------------

	public static final Text MISC_BETTINGGAMES_BETDESCRIPTION = new Text(
			"MISC_BETTINGGAMES_BETDESCRIPTION", file,
			"en_US", "{money}$ and {items}$ worth of items",
			"fr_FR", "{money}$ et {items}$ d'items",
			"it_IT", Utils.asList("{money}$ e {items}$ oggetti"),
			"lt_LT", Utils.asList("{money}$ ir {items}$ vertės daiktų"),
			"zh_TW", Utils.asList("{money}$ 和 {items}$ 價值的物品")
			);

	public static final Text MISC_BETTINGGAMES_BETDESCRIPTIONMONEY = new Text(
			"MISC_BETTINGGAMES_BETDESCRIPTIONMONEY", file,
			"en_US", "{money}$",
			"lt_LT", Utils.asList("{money}€‎"),
			"zh_TW", Utils.asList("{money}$")
			);

	public static final Text MISC_BETTINGGAMES_BETDESCRIPTIONITEMS = new Text(
			"MISC_BETTINGGAMES_BETDESCRIPTIONITEMS", file,
			"en_US", "{items}$ worth of items",
			"fr_FR", "{items}$ d'items",
			"it_IT", Utils.asList("{items}$ oggetti"),
			"lt_LT", Utils.asList("{items}$ vertės daiktų"),
			"zh_TW", Utils.asList("{items}$ 價值的物品")
			);

	public static final Text MISC_BETTINGGAMES_RPSROCK = new Text(
			"MISC_BETTINGGAMES_RPSROCK", file,
			"en_US", "rock",
			"fr_FR", "pierre",
			"it_IT", Utils.asList("sasso"),
			"lt_LT", Utils.asList("akmuo"),
			"zh_TW", Utils.asList("石頭")
			);

	public static final Text MISC_BETTINGGAMES_RPSPAPER = new Text(
			"MISC_BETTINGGAMES_RPSPAPER", file,
			"en_US", "paper",
			"fr_FR", "papier",
			"it_IT", Utils.asList("carta"),
			"lt_LT", Utils.asList("popierius"),
			"zh_TW", Utils.asList("布")
			);

	public static final Text MISC_BETTINGGAMES_RPSSCISSORS = new Text(
			"MISC_BETTINGGAMES_RPSSCISSORS", file,
			"en_US", "scissors",
			"fr_FR", "ciseaux",
			"it_IT", Utils.asList("forbici"),
			"lt_LT", Utils.asList("žirklės"),
			"zh_TW", Utils.asList("剪刀")
			);

	public static final Text MISC_BETTINGGAMES_PLAYERPROFILE = new Text(
			"MISC_BETTINGGAMES_PLAYERPROFILE", file,
			"en_US", Utils.asList("&6&m     &r &6&l{player} &6&m     &r", "&7Rank &6#{ranking}", "&7Total points : &6{total_points}", "{detailed_points}"),
			"fr_FR", Utils.asList("&6&m     &r &6&l{player} &6&m     &r", "&7Rang &6#{ranking}", "&7Points totaux : &6{total_points}", "{detailed_points}"),
			"it_IT", Utils.asList("&6&m     &r &6&l{player} &6&m     &r", "&7Grado &6#{ranking}", "&7Punti totali : &6{total_points}", "{detailed_points}"),
			"lt_LT", Utils.asList("&6&m     &r &6&l{player} &6&m     &r", "&7Rangas &6#{ranking}", "&7Išviso taškų : &6{total_points}", "{detailed_points}"),
			"zh_TW", Utils.asList("&6&m     &r &6&l{player} &6&m     &r", "&7排名 &6#{ranking}", "&7總分數 : &6{total_points}", "{detailed_points}")
			);

	public static final Text MISC_BETTINGGAMES_PLAYERPROFILEDETAIL = new Text(
			"MISC_BETTINGGAMES_PLAYERPROFILEDETAIL", file,
			"en_US", "&7{name} : &6{won}&7/&6{started} &7(win rate &6{win_rate}%&7)",
			"it_IT", Utils.asList("&7- {name} : &6{won}&7/&6{started} &7(rateo di vittorie &6{win_rate}%&7)"),
			"lt_LT", Utils.asList("&7- {name} : &6{won}&7/&6{started} &7(laimėjimo dažnis &6{win_rate}%&7)"),
			"zh_TW", Utils.asList("&7- {name} : &6{won}&7/&6{started} &7(獲勝機率 &6{win_rate}%&7)")
			);

	public static final Text MISC_BETTINGGAMES_BARGAMBLE = new Text(
			"MISC_BETTINGGAMES_PLAYERPROFILEDETAIL", file,
			"en_US", "Bargamble"
			);

	public static final Text MISC_BETTINGGAMES_COINFLIP = new Text(
			"MISC_BETTINGGAMES_COINFLIP", file,
			"en_US", "Coin flip",
			"fr_FR", "Pile ou face",
			"it_IT", Utils.asList("Coin flip"),
			"lt_LT", Utils.asList("Monetos metimas"),
			"zh_TW", Utils.asList("翻硬幣")
			);

	public static final Text MISC_BETTINGGAMES_CRASH = new Text(
			"MISC_BETTINGGAMES_CRASH", file,
			"en_US", "Crash",
			"it_IT", Utils.asList("Crash"),
			"lt_LT", Utils.asList("Bumpt"),
			"zh_TW", Utils.asList("搶機率")
			);

	public static final Text MISC_BETTINGGAMES_JACKPOT = new Text(
			"MISC_BETTINGGAMES_JACKPOT", file,
			"en_US", "Jackpot",
			"it_IT", Utils.asList("Jackpot"),
			"lt_LT", Utils.asList("Jackpotas"),
			"zh_TW", Utils.asList("獎池")
			);

	public static final Text MISC_BETTINGGAMES_ROCKPAPERSCISSORS = new Text(
			"MISC_BETTINGGAMES_ROCKPAPERSCISSORS", file,
			"en_US", "Rock/paper/scissors",
			"fr_FR", "Pierre/papier/ciseaux",
			"it_IT", Utils.asList("Sasso/carta/forbici"),
			"lt_LT", Utils.asList("Akmuo/popierius/žirklės"),
			"zh_TW", Utils.asList("剪刀/石頭/布")
			);

	public static final Text MISC_BETTINGGAMES_UPGRADE = new Text(
			"MISC_BETTINGGAMES_UPGRADE", file,
			"en_US", "Upgrade",
			"it_IT", Utils.asList("Migliora"),
			"lt_LT", Utils.asList("Tobulinimas"),
			"zh_TW", Utils.asList("升級")
			);

	public static final Text MISC_BETTINGGAMES_WHEEL = new Text(
			"MISC_BETTINGGAMES_WHEEL", file,
			"en_US", "Wheel",
			"fr_FR", "Roulette",
			"it_IT", Utils.asList("Roulette"),
			"lt_LT", Utils.asList("Ruletė"),
			"zh_TW", Utils.asList("輪盤")
			);

	// ------------------------------------------------------------
	// GUI
	// ------------------------------------------------------------

	public static final Text GUI_BETTINGGAMES_RANKINGNAME = new Text(
			"GUI_BETTINGGAMES_RANKINGNAME", file,
			"en_US", "{name} ranking",
			"fr_FR", "Classement {name}",
			"it_IT", Utils.asList("{name} gradi"),
			"lt_LT", Utils.asList("{name} rangas"),
			"zh_TW", Utils.asList("{name} 等級")
			);

	public static final Text GUI_BETTINGGAMES_RANKINGGLOBALNAME = new Text(
			"GUI_BETTINGGAMES_RANKINGGLOBALNAME", file,
			"en_US", "global",
			"it_IT", Utils.asList("globale"),
			"lt_LT", Utils.asList("globalus"),
			"zh_TW", Utils.asList("伺服器")
			);

	public static final Text GUI_BETTINGGAMES_WITHDRAWALNAME = new Text(
			"GUI_BETTINGGAMES_WITHDRAWALNAME", file,
			"en_US", "Withdraw won items",
			"fr_FR", "Retirer items gagnés",
			"it_IT", Utils.asList("Ritira gli oggetti vinti"),
			"lt_LT", Utils.asList("Surinkite laimėtus daiktus"),
			"zh_TW", Utils.asList("暫存包包(你贏得的物品)")
			);

	public static final Text GUI_BETTINGGAMES_BETNAME = new Text(
			"GUI_BETTINGGAMES_BETNAME", file,
			"en_US", "Select your bet",
			"fr_FR", "Sélectionnez votre pari",
			"it_IT", Utils.asList("Seleziona la tua scommessa"),
			"lt_LT", Utils.asList("Pasirinkite savo statymą"),
			"zh_TW", Utils.asList("選擇你要下注的選項")
			);

	public static final Text GUI_BETTINGGAMES_RANKINGPLAYERLORE = new Text(
			"GUI_BETTINGGAMES_RANKINGPLAYERLORE", file,
			"en_US", Utils.asList("&7Rank &6#{ranking}", "&6{points} &7points", "", "&7Games :", "{detailed_points}", "", "&7Click to see profile"),
			"fr_FR", Utils.asList("&7Rang &6#{ranking}", "&6{points} &7points", "", "&7Jeux :", "{detailed_points}", "", "&7Cliquez pour voir le profil"),
			"it_IT", Utils.asList("&7Grado &6#{ranking}", "&6{points} &7punti", "", "&7Giochi :", "{detailed_points}", "", "&7Clicca per vedere il profilo"),
			"lt_LT", Utils.asList("&7Rangas &6#{ranking}", "&6{points} &7taškai", "", "&7Žaidimai :", "{detailed_points}", "", "&7Spustelkite norint", "&7peržiūrėti profilį"),
			"zh_TW", Utils.asList("&7排行 &6#{ranking}", "&6{points} &7分數", "", "&7下賭統計 :", "{detailed_points}", "", "&7點擊查看詳細資料")
			);

	public static final Text GUI_BETTINGGAMES_RANKINGPLAYERLOREDETAIL = new Text(
			"MISC_BETTINGGAMES_PLAYERPROFILEDETAIL", file,
			"en_US", "&7- {name} : &6{won}&7/&6{started} &7(win rate &6{win_rate}%&7)"
			);

	public static final Text GUI_BETTINGGAMES_STOPITEM = new Text(
			"GUI_BETTINGGAMES_STOPITEM", file,
			"en_US", "&6Stop",
			"fr_FR", "&6S'arrêter",
			"it_IT", Utils.asList("&6Stop"),
			"lt_LT", Utils.asList("&6Sustoti"),
			"zh_TW", Utils.asList("&6停止")
			);

	public static final Text GUI_BETTINGGAMES_JACKPOTPLAYERITEMLORE = new Text(
			"GUI_BETTINGGAMES_JACKPOTPLAYERITEMLORE", file,
			"en_US", Utils.asList("&7Chance : &a{chance}"),
			"it_IT", Utils.asList("&7Opportunità : &a{chance}"),
			"lt_LT", Utils.asList("&7Šansas : &a{chance}"),
			"zh_TW", Utils.asList("&7機率: &a{chance}")
			);

	public static final Text GUI_BETTINGGAMES_WHEELPLAYERITEMLORE = new Text(
			"GUI_BETTINGGAMES_WHEELPLAYERITEMLORE", file,
			"en_US", Utils.asList("&7Chance : &a{chance}"),
			"it_IT", Utils.asList("&7Opportunità : &a{chance}"),
			"lt_LT", Utils.asList("&7Šansas : &a{chance}"),
			"zh_TW", Utils.asList("&7機率: &a{chance}")
			);

	public static final Text GUI_BETTINGGAMES_UPGRADEITEMLORE = new Text(
			"GUI_BETTINGGAMES_UPGRADEITEMLORE", file,
			"en_US", Utils.asList("&7Chance : &a{chance}%", "&7Cost : &a{cost}$"),
			"en_US", Utils.asList("&7Chance : &a{chance}%", "&7Prix : &a{cost}$"),
			"it_IT", Utils.asList("&7Opportunità : &a{chance}%", "&7Prezzo : &a{cost}$"),
			"lt_LT", Utils.asList("&7Šansas : &a{chance}%", "&7Kaina : &a{cost}$"),
			"zh_TW", Utils.asList("&7機率 : &a{chance}%", "&7價格 : &a{cost}$")
			);

}
