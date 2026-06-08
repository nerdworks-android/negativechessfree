package com.nerdworks.negativechessfree;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Random;


/*Handle everything related to scores for the local player*/
public abstract class ScoreManager implements SharedPreferences {

	private static double SCORE_K_FACTOR_LOW = 0;
	private static double SCORE_K_FACTOR_PLAYERA=500; //value will be determined based on number of games played
	private static double SCORE_K_FACTOR_PLAYERB=500; //value will be determined based on number of games played
	public static double SCALE_RATING = 400;
	public static double NEGATIVITY_EA_SUM_SCALE = 100;
		
	final static int REQUEST_VARIANT_LOW=0;
	final static int REQUEST_VARIANT_HIGH=1;
	final static int VARIANT_GENERIC = 100;


	public ScoreManager () {
		
	}

	/** This function merely updates the scores and category of player and puts in shared preferences after game is over 
	 * If game was abandoned by player, this game is called with a "LOSS" result */

	public static void updateOfflineScore(Context context, Score scoreObj) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("ScoreManager.updateOfflineScore(), gameResult=" + scoreObj.gameResult);
		}
		// get the shared preferences of the 'scores' tag
		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
		SharedPreferencesDB myLocalDB = new SharedPreferencesDB(context);


		String playerATag = scoreObj.virtualPlayerA.playerTag;

		int playerBRating = scoreObj.virtualPlayerB.playerRating;
		
		/*update the ratings into local storage*/
		/*sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_SCORES_LEVEL+""+myScore.playLevel,Context.MODE_PRIVATE);*/


		int winsA = myLocalDB.getSecureOfflineWins(sharedPreferences, 1);
		int lossesA = myLocalDB.getSecureOfflineLosses(sharedPreferences, 1);
		int drawsA = myLocalDB.getSecureOfflineDraws(sharedPreferences, 1);
		int numConsecutiveWinsA = myLocalDB.getSecureOfflineNumConsecutiveWins(sharedPreferences, 1);

		int totalGamesA = winsA+lossesA+drawsA;

		if (playerATag.compareTo(Globals.KEY_MY_VIRTUAL_PLAYER_TAG) == 0) {//This is the current user if this condition is satisfied
			if (totalGamesA == 0) { // This is the first game
				if (scoreObj.gameResult==Game.GAMERESULT_LOSS) { // First game was a loss, leave scores alone
					return;
				}
			}
		}

		if (scoreObj.gameResult == Game.GAMERESULT_WIN) { /*gameResult tells us about player A*/
			winsA++;
			numConsecutiveWinsA++;
		}
		else if (scoreObj.gameResult == Game.GAMERESULT_LOSS) {
			lossesA++;
			numConsecutiveWinsA=0;
		}
		else if (scoreObj.gameResult == Game.GAMERESULT_DRAW) {
			drawsA++;
			numConsecutiveWinsA=0;
		}
		else {
			numConsecutiveWinsA=0;
		}

		SharedPreferences.Editor sharedPreferencesEditor;
		sharedPreferencesEditor = sharedPreferences.edit();
		int playerARating =  myLocalDB.getSecureOfflineRating(sharedPreferences, 1);
		SCORE_K_FACTOR_PLAYERA = Math.max(SCORE_K_FACTOR_LOW, (Globals.PLAYER_RATING_MAX - playerARating)/10);
		SCORE_K_FACTOR_PLAYERB = Math.max(SCORE_K_FACTOR_LOW, (Globals.PLAYER_RATING_MAX - playerBRating)/10);
		PlayerRatingContainer playerRatingContainer = ScoreManager.calculateScoreSingle(playerARating, playerBRating, scoreObj.gameResult);

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("ScoreManager.updateOfflineScore()|losses_playerA=" + lossesA);
			Globals.postCallFlowLogMsg("ScoreManager.updateOfflineScore()|new_rating_playerA=" + playerRatingContainer.playerANewRating);
			Globals.postCallFlowLogMsg("ScoreManager.updateOfflineScore()|old_rating_playerA=" + playerRatingContainer.playerAOldRating);
		}

		myLocalDB.updateStatsSecure(sharedPreferences, false, playerRatingContainer.playerANewRating, winsA, lossesA, drawsA, numConsecutiveWinsA);
		sharedPreferencesEditor.apply();

	}

	public static void updateOnlineScore(Context context, Score scoreObj) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("ScoreManager.updateOnlineScore(), gameResult=" + scoreObj.gameResult);
		}
		// get the shared preferences of the 'scores' tag
		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
		SharedPreferencesDB myLocalDB = new SharedPreferencesDB(context);

		String playerATag = scoreObj.virtualPlayerA.playerTag;

		/*added below to make initial rankings rake up much faster*/
		int playerBRating = Math.max(Globals.PLAYER_RATING_MIN_FOR_ONLINE_SCORE_COMPUTATION,scoreObj.virtualPlayerB.playerRating);

		int winsA = myLocalDB.getSecureOnlineWins(sharedPreferences, 1);
		int lossesA = myLocalDB.getSecureOnlineLosses(sharedPreferences, 1);
		int drawsA = myLocalDB.getSecureOnlineDraws(sharedPreferences, 1);
		int numConsecutiveWinsA = myLocalDB.getSecureOnlineNumConsecutiveWins(sharedPreferences, 1);

		int totalGamesA = winsA+lossesA+drawsA;

		if (playerATag.compareTo(Globals.KEY_MY_VIRTUAL_PLAYER_TAG) == 0) {//This is the current user if this condition is satisfied
			if (totalGamesA == 0) { // This is the first game
				if (scoreObj.gameResult==Game.GAMERESULT_LOSS) { // First game was a loss, leave scores alone
					return;
				}
			}
		}

		if (scoreObj.gameResult == Game.GAMERESULT_WIN) { /*gameResult tells us about player A*/
			winsA++;
			numConsecutiveWinsA++;
		}
		else if (scoreObj.gameResult == Game.GAMERESULT_LOSS) {
			lossesA++;
			numConsecutiveWinsA=0;
		}
		else if (scoreObj.gameResult == Game.GAMERESULT_DRAW) {
			drawsA++;
			numConsecutiveWinsA=0;
		}
		else {
			numConsecutiveWinsA=0;
			//nothing to do
		}

		SharedPreferences.Editor sharedPreferencesEditor;
		sharedPreferencesEditor = sharedPreferences.edit();
		int playerARating =  myLocalDB.getSecureOnlineRating(sharedPreferences, 1);
		SCORE_K_FACTOR_PLAYERA = Math.max(SCORE_K_FACTOR_LOW, (Globals.PLAYER_RATING_MAX - playerARating)/10);
		SCORE_K_FACTOR_PLAYERB = Math.max(SCORE_K_FACTOR_LOW, (Globals.PLAYER_RATING_MAX - playerBRating)/10);
		PlayerRatingContainer playerRatingContainer = ScoreManager.calculateScoreSingle(playerARating, playerBRating, scoreObj.gameResult);
		myLocalDB.updateStatsSecure(sharedPreferences, true, playerRatingContainer.playerANewRating, winsA, lossesA, drawsA, numConsecutiveWinsA);
		sharedPreferencesEditor.apply();

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("ScoreManager.updateOnlineScore()|losses_playerA=" + lossesA);
			Globals.postCallFlowLogMsg("ScoreManager.updateOnlineScore()|new_rating_playerA=" + playerRatingContainer.playerANewRating);
			Globals.postCallFlowLogMsg("ScoreManager.updateOnlineScore()|old_rating_playerA=" + playerRatingContainer.playerAOldRating);
		}
	}


	public static PlayerRatingContainer calculateScoreSingle(int playerARating, int playerBRating, byte gameResultPlayerA) {
		double Ra = (double) playerARating;
		double Rb = (double) playerBRating;
		
		double Qa = Math.pow(10.0,Ra/SCALE_RATING);
		double Qb = Math.pow(10.0,Rb/SCALE_RATING);
		
		double Ea = Qa/(Qa+Qb);
		double Eb = Qb/(Qa+Qb);
		
		double Sa;
		double Sb;
		if (gameResultPlayerA == Game.GAMERESULT_WIN) { /*playerA won*/
			Sa = 1;
			Sb = 0;
		}
		else if (gameResultPlayerA == Game.GAMERESULT_LOSS) {
			Sa = 0;
			Sb = 1;
		}
		else { /*STALEMATE/DRAW*/
			Sa = Ea;
			Sb = Eb;
		}
		
		PlayerRatingContainer retValPlayerRating = new PlayerRatingContainer();
		retValPlayerRating.playerAOldRating = playerARating;
		retValPlayerRating.playerBOldRating = playerBRating;
		if (playerARating<1000 && gameResultPlayerA==Game.GAMERESULT_LOSS) { // In the initial stages we won't penalize much the player score for a loss
			retValPlayerRating.playerANewRating = (int) Math.max(Globals.PLAYER_RATING_MIN, Math.min(Globals.PLAYER_RATING_MAX,playerARating-playerARating/300));
		}
		else {
			retValPlayerRating.playerANewRating = (int) Math.max(Globals.PLAYER_RATING_MIN, Math.min(Globals.PLAYER_RATING_MAX,(Ra+SCORE_K_FACTOR_PLAYERA*(Sa-Ea))));
		}
		retValPlayerRating.playerBNewRating = (int) Math.max(Globals.PLAYER_RATING_MIN, Math.min(Globals.PLAYER_RATING_MAX,(Rb+SCORE_K_FACTOR_PLAYERB*(Sb-Eb))));
		retValPlayerRating.playerAOldOdds = Ea;
		retValPlayerRating.playerBOldOdds = Eb;
		
		return(retValPlayerRating);
	}
	
	public static int getPlayerCategoryIdx(int playerRating) {
		int playerCategoryIdx=Globals.CATEGORY_AMATEUR;
		if (playerRating>599) { playerCategoryIdx = Globals.CATEGORY_BEGINNER; }
		if (playerRating>899) { playerCategoryIdx = Globals.CATEGORY_INTERMEDIATE; }
		if (playerRating>1299) { playerCategoryIdx = Globals.CATEGORY_STUDENT; }
		if (playerRating>1599) { playerCategoryIdx = Globals.CATEGORY_PROFESSIONAL; }
		if (playerRating>1799) { playerCategoryIdx = Globals.CATEGORY_EXPERT; }
		if (playerRating>1999) { playerCategoryIdx = Globals.CATEGORY_SENIOR_EXPERT; }
		if (playerRating>2199) { playerCategoryIdx = Globals.CATEGORY_MASTER; }
		if (playerRating>2399) { playerCategoryIdx = Globals.CATEGORY_SENIOR_MASTER; }
		if (playerRating>2599) { playerCategoryIdx = Globals.CATEGORY_GRANDMASTER; }
		if (playerRating>2899) { playerCategoryIdx = Globals.CATEGORY_TITAN; }
		return(playerCategoryIdx);
		
	}

	//used by the method below (getRoomVariant(playerRating)
	public static int getRoomVariant(int playerRating, int variantRequested) {
		int playerRoomVariantLow=1, playerRoomVariantHigh=2;
		if (playerRating>799)  {playerRoomVariantLow=2;playerRoomVariantHigh=3;}
		if (playerRating>1699) {playerRoomVariantLow=3;playerRoomVariantHigh=4;}
		if (playerRating>2099) {playerRoomVariantLow=4;playerRoomVariantHigh=5;}
		if (playerRating>2499) {playerRoomVariantLow=5;playerRoomVariantHigh=6;}

		return( variantRequested==REQUEST_VARIANT_LOW ? playerRoomVariantLow : playerRoomVariantHigh );

	}

	public static int getRoomVariant(int playerRating) {
		Random r = new Random();
		int roomVariant;
		int rand = r.nextInt(1000);
		if (rand < 700) { //70% probability
			roomVariant = getRoomVariant(playerRating, REQUEST_VARIANT_LOW);
		}
		else {
			roomVariant = getRoomVariant(playerRating,REQUEST_VARIANT_HIGH);
		}
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("ScoreManager.getRoomVariant(playerRating=" + playerRating + "), rand=" + rand + ", roomVariant = " + roomVariant);
		}
		return(roomVariant);
	}

	public static int getDefaultRoomVariant() {
		return(100);
	}
	
	public static String getPlayerCategoryString(int playerCategoryIdx) {
		String playerCategory = "Amateur";
		if (playerCategoryIdx==Globals.CATEGORY_AMATEUR) { playerCategory = "Beginner"; }
		if (playerCategoryIdx==Globals.CATEGORY_BEGINNER) { playerCategory = "Beginner"; }
		if (playerCategoryIdx==Globals.CATEGORY_INTERMEDIATE) { playerCategory = "Intermediate"; }
		if (playerCategoryIdx==Globals.CATEGORY_STUDENT) { playerCategory = "Student"; }
		if (playerCategoryIdx==Globals.CATEGORY_PROFESSIONAL) { playerCategory = "Professional"; }
		if (playerCategoryIdx==Globals.CATEGORY_EXPERT) { playerCategory = "Expert"; }
		if (playerCategoryIdx==Globals.CATEGORY_SENIOR_EXPERT) { playerCategory = "Senior Expert"; }
		if (playerCategoryIdx==Globals.CATEGORY_MASTER) { playerCategory = "Master"; }
		if (playerCategoryIdx==Globals.CATEGORY_SENIOR_MASTER) { playerCategory = "Senior Master"; }
		if (playerCategoryIdx==Globals.CATEGORY_GRANDMASTER) { playerCategory = "Grandmaster"; }
		if (playerCategoryIdx==Globals.CATEGORY_TITAN) { playerCategory = "Titan"; }
		return(playerCategory);

	}
	
}
