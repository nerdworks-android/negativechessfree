package com.nerdworks.negativechessfree;

import android.content.Context;
import android.content.SharedPreferences;

public class VirtualPlayer {

	String playerLastName = null;
	String playerFirstName = null;
	String playerName = null;
	String playerNickName = null;
	String playerCountry = null;
	String playerTag = "unknown";
	int playerGender=GENDER_MALE;
	int playerRank = 0;
	int playerStrength=0;
	int playerRating=0;
	int playerOnlineRating=0;
	int playerLevel = 0;
	int playerLevelMax = 0;
	int playerNegativity=0;
	boolean isRankProcessed=false;

	public static int GENDER_MALE = 0;
	public static int GENDER_FEMALE = 0;

	public VirtualPlayer() {

	}

	public VirtualPlayer(VirtualPlayer vP) {

		playerName = vP.playerName;
		playerLastName = vP.playerLastName;
		playerFirstName = vP.playerFirstName;
		playerNickName = vP.playerNickName;
		playerCountry = vP.playerCountry;
		playerRating = vP.playerRating;
		playerOnlineRating = vP.playerOnlineRating;
		playerTag = vP.playerTag;
		playerGender=vP.playerGender;
		playerRank = vP.playerRank;
		playerStrength=vP.playerStrength;
		playerLevel = vP.playerLevel;
		playerLevelMax = vP.playerLevelMax;
		playerNegativity=vP.playerNegativity;
		isRankProcessed=false;

	}

	/**This constructor is to get only virtual player for the local user from shared preferences */
	public VirtualPlayer(Context context) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("VirtualPlayer.VirtualPlayer(Context), creating new object using data from sharedpref");
		}
		helperConstructor(context, context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE));
	}

	/**This constructor is to get only virtual player for the local user from shared preferences */
	public VirtualPlayer(Context context, SharedPreferencesDB myLocalDB) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("VirtualPlayer.VirtualPlayer(Context), creating new object using data from sharedpref");
		}
		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
		helperConstructor(context, sharedPreferences);
		playerRating = myLocalDB.getSecureOfflineRating(sharedPreferences, 1);
		playerOnlineRating = myLocalDB.getSecureOnlineRating(sharedPreferences, 1);
	}

	private void helperConstructor(Context context, SharedPreferences sharedPreferences) {
		playerName =  sharedPreferences.getString(Globals.KEY_PLAYER_NAME, Globals.PLAYER_NAME_DEFAULT);
		playerNickName = sharedPreferences.getString(Globals.KEY_PLAYER_NICKNAME, Globals.PLAYER_NICKNAME_DEFAULT);
		try  {
			playerCountry = context.getResources().getConfiguration().locale.getISO3Country();
		} catch (Exception e) {

		}
		playerTag =  Globals.KEY_MY_VIRTUAL_PLAYER_TAG;
		isRankProcessed=false;

	}

}
