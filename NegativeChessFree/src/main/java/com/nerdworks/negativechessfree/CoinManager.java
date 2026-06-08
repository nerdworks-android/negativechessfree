	package com.nerdworks.negativechessfree;

import android.content.Context;
import android.content.SharedPreferences;

public class CoinManager {

	public static final int OFFLINE_COINS_UNIT_2PLAYER_ENTRY = 50; // 50 coins is the unit considered per level. for Level L, entry fee is L*50
	public static final int OFFLINE_COINS_UNIT_2PLAYER_PRIZE = 100; // 100 coins is the unit considered per level. for Level L, prize is L*100
	
	public static final int OFFLINE_COINS_UNIT_8PLAYER_ENTRY = 100; // 50 coins is the unit considered per level. for Level L, entry fee is L*50
	public static final int OFFLINE_COINS_UNIT_8PLAYER_PRIZE = 300; // 100 coins is the unit considered per level. for Level L, prize is L*100

	public static final int ONLINE_COINS_UNIT_2PLAYER_ENTRY = 100; // 50 coins is the unit considered per level. for Level L, entry fee is L*50
	public static final int ONLINE_COINS_UNIT_2PLAYER_PRIZE = 200; // 100 coins is the unit considered per level. for Level L, prize is L*100

	public static final int ONLINE_COINS_UNIT_8PLAYER_ENTRY = 200; // 50 coins is the unit considered per level. for Level L, entry fee is L*50
	public static final int ONLINE_COINS_UNIT_8PLAYER_PRIZE = 600; // 100 coins is the unit considered per level. for Level L, prize is L*100

	public static final int OFFLINE_COINS_DEPOSIT_FOR_PRACTICE_GAME_WIN = 50;

	public static final int COINS_FEE_FOR_ONLINE_PLAY = 5000;


	public CoinManager() {
	}


	public static void deductCoinsFeeForOnlinePlay(Context context, SharedPreferencesDB myLocalDB) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.deductCoinsFeeForOnlinePlay()|coinsToDeduct=" + COINS_FEE_FOR_ONLINE_PLAY);
		}

		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);


		int coinsInTheBank = myLocalDB.getSecureCoinsInTheBank(sharedPreferences, 1);
		int coinWinnings = myLocalDB.getSecureCoinWinnings(sharedPreferences, 1);

		int needToBorrowFromWinnings = Math.max(0,COINS_FEE_FOR_ONLINE_PLAY-coinsInTheBank);

		int newCoinsInTheBank = Math.max(0, coinsInTheBank - COINS_FEE_FOR_ONLINE_PLAY); //Note that here we don't check whether there are enough in the bank, this will be taken care of elsewhere
		int newCoinWinnings = Math.max(0, coinWinnings-needToBorrowFromWinnings);

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.deductCoinsFeeForOnlinePlay()\ncoinWinnings=" + coinWinnings + ",newCoinWinnings=" + newCoinWinnings + "\ncoinsInTheBank" + coinsInTheBank + ",newCoinsInTheBank=" + newCoinsInTheBank);
		}

		myLocalDB.writeSecureCoins(sharedPreferences, newCoinsInTheBank, newCoinWinnings);

	}

	public static void deductCoinsRaw(Context context, SharedPreferencesDB myLocalDB, int coinsToDeduct) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.deductCoinsRaw()|coinsToDeduct=" + coinsToDeduct);
		}

		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);

		int coinsInTheBank = myLocalDB.getSecureCoinsInTheBank(sharedPreferences, 1);
		int coinWinnings = myLocalDB.getSecureCoinWinnings(sharedPreferences, 1);

		int needToBorrowFromWinnings = Math.max(0,coinsToDeduct-coinsInTheBank);

		int newCoinsInTheBank = Math.max(0, coinsInTheBank - coinsToDeduct); //Note that here we don't check whether there are enough in the bank, this will be taken care of elsewhere
		int newCoinWinnings = Math.max(0, coinWinnings-needToBorrowFromWinnings);

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.deductCoinsRaw()\ncoinWinnings=" + coinWinnings + ",newCoinWinnings=" + newCoinWinnings + "\ncoinsInTheBank" + coinsInTheBank + ",newCoinsInTheBank=" + newCoinsInTheBank);
		}
		myLocalDB.writeSecureCoins(sharedPreferences, newCoinsInTheBank, newCoinWinnings);

	}



	public static void deductCoins(Context context, SharedPreferencesDB myLocalDB, VirtualPlayer virtualPlayer, int gameType) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.deductCoins()|currentPlayLevel=" + virtualPlayer.playerLevel + ",gameType=" + gameType + "\n");
		}

		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);

		int coinsInTheBank = myLocalDB.getSecureCoinsInTheBank(sharedPreferences, 1);
		int coinWinnings = myLocalDB.getSecureCoinWinnings(sharedPreferences, 1);

		int coinRequirement = getCoinRequirement(virtualPlayer, gameType, myLocalDB);
		int needToBorrowFromBank = Math.max(0,coinRequirement-coinWinnings);

		int newCoinWinnings = Math.max(0, coinWinnings - coinRequirement);
		int newCoinsInTheBank = Math.max(0, coinsInTheBank - needToBorrowFromBank); //Note that here we don't check whether there are enough in the bank, this will be taken care of elsewhere

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.deductCoins()\ncoinWinnings=" + coinWinnings + ",newCoinWinnings=" + newCoinWinnings + "\ncoinsInTheBank" + coinsInTheBank + ",newCoinsInTheBank=" + newCoinsInTheBank);
		}
		myLocalDB.writeSecureCoins(sharedPreferences, newCoinsInTheBank, newCoinWinnings);

	}

	public static int getCoinRequirement(VirtualPlayer virtualPlayer, int gameType, SharedPreferencesDB myLocalDB) {
		//Globals.postCallFlowLogMsg("CoinManager.getCoinRequirement, gameType="+gameType+", playerLevel="+virtualPlayer.playerLevel);
		int retVal;
		if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1) {
			retVal=OFFLINE_COINS_UNIT_2PLAYER_ENTRY*virtualPlayer.playerLevel;
		}
		else if (gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
			retVal=OFFLINE_COINS_UNIT_8PLAYER_ENTRY*virtualPlayer.playerLevel;
		}
		else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1) {
			retVal=ONLINE_COINS_UNIT_2PLAYER_ENTRY*ScoreManager.getRoomVariant(virtualPlayer.playerOnlineRating,ScoreManager.REQUEST_VARIANT_LOW);
		}
		else if (gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
			retVal=ONLINE_COINS_UNIT_8PLAYER_ENTRY*ScoreManager.getRoomVariant(virtualPlayer.playerOnlineRating,ScoreManager.REQUEST_VARIANT_LOW);
		}
		else {
			retVal=0; //practice game only for now
		}

		if (retVal > myLocalDB.myCoinBalance) {
			retVal = 0;
		}

		return(retVal);

	}

	public static int getPrize(VirtualPlayer virtualPlayer, int gameType, SharedPreferencesDB myLocalDB) {
		int retVal;
		if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1) {
			retVal=OFFLINE_COINS_UNIT_2PLAYER_PRIZE*virtualPlayer.playerLevel;
		}
		else if (gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
			retVal=OFFLINE_COINS_UNIT_8PLAYER_PRIZE*virtualPlayer.playerLevel;
		}
		else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1) {
			retVal=ONLINE_COINS_UNIT_2PLAYER_PRIZE*ScoreManager.getRoomVariant(virtualPlayer.playerOnlineRating,ScoreManager.REQUEST_VARIANT_LOW);
		}
		else if (gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
			retVal=ONLINE_COINS_UNIT_8PLAYER_PRIZE*ScoreManager.getRoomVariant(virtualPlayer.playerOnlineRating,ScoreManager.REQUEST_VARIANT_LOW);
		}
		else {
			retVal=50; //Practice game only for now
		}

		if (getCoinRequirement(virtualPlayer, gameType, myLocalDB) == 0) { // if coin requirement was 0 because of coin limitation, then prize is cut down to 50
			retVal = 50;
		}

		return(retVal);

	}

	/*handled addition of coins*/
	public static void addCoinWinnings(Context context, SharedPreferencesDB myLocalDB, VirtualPlayer virtualPlayer, int gameType) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.addCoinWinnings()|currentPlayLevel=" + virtualPlayer.playerLevel + ",gameType=" + gameType + "\n");
		}

		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);

		int coinWinnings = myLocalDB.getSecureCoinWinnings(sharedPreferences, 1);

		int newCoinWinnings = Math.max(0, coinWinnings+getPrize(virtualPlayer,gameType, myLocalDB));

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.addCoinWinnings()|old coinWinnings=" + coinWinnings + ",new newCoinWinnings=" + newCoinWinnings + "\n");
		}
		myLocalDB.writeSecureCoinWinnings(sharedPreferences, newCoinWinnings);
	}

	public static void restoreCoins(Context context, SharedPreferencesDB myLocalDB, VirtualPlayer virtualPlayer, int gameType) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.restoreCoins()|currentPlayLevel=" + virtualPlayer.playerLevel + ",gameType=" + gameType + "\n");
		}

		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);

		int coinsInTheBank = myLocalDB.getSecureCoinsInTheBank(sharedPreferences, 1);

		int newCoinsInTheBank = Math.max(0, coinsInTheBank+getCoinRequirement(virtualPlayer,gameType, myLocalDB));

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("CoinManager.restoreCoins()|old coinsInTheBank=" + coinsInTheBank + ", newCoinsInTheBank=" + newCoinsInTheBank + "\n");
		}

		myLocalDB.writeSecureCoinsInTheBank(sharedPreferences, newCoinsInTheBank);

	}

}
