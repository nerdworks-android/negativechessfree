/**
 * 
 */
package com.nerdworks.negativechessfree;

import android.app.Activity;
import android.graphics.Color;
import android.util.Log;

import java.util.ArrayList;


/**
 * @author ketanh
 *
 */
public class Globals {

	public static int APP_VERSION_CODE = 52;
	public static String APP_VERSION_NAME = "3.01";
	public static final boolean isEnabledLogs = true;
	public static final String onlineGamingBotName  = "Johny1Manchester";
	public static final String onlineGamingBotName2 = "Aneita1 Petrenko";
	public static final int PLAYER_RATING_MIN_FOR_ONLINE_SCORE_COMPUTATION=999; //change to 999 for release
	//remember to restore variant to default 100


	public static String callFlow="";
	public static String Debug1Msg="";
	public static int idxCallFlowMsg = 0;
	public static int idxDebug1Msg = 0;
	public boolean pawnPromoDebug = false;
	
	public static boolean isEnabledCallFlow = false;
	static long tic0;
	static long tic;

    static final int RC_REQUEST = 10001;
    static final int RC_SIGN_IN = 9001;
	static final int RC_SELECT_PLAYERS = 10002;
	static final int RC_INVITATION_INBOX = 10003;
	static final int RC_WAITING_ROOM = 10004;

	public static final byte ILLEGAL_BYTE = (byte) 255;
	public static final int ILLEGAL_INT = -1;
	public static final String ILLEGAL_STRING = "illegal_string";


	public static final String PLAYER_NAME_DEFAULT = "You";
	public static final String PLAYER_NICKNAME_DEFAULT = "You";
	public static final String PLAYER_NICKNAME_REFUSE_SHARE = "refuse_nickname_sharing";


	public static final int CATEGORY_AMATEUR = 0;
	public static final int CATEGORY_BEGINNER = 1;
	public static final int CATEGORY_INTERMEDIATE = 2;
	public static final int CATEGORY_STUDENT = 3;
	public static final int CATEGORY_PROFESSIONAL = 4;
	public static final int CATEGORY_EXPERT = 5;
	public static final int CATEGORY_SENIOR_EXPERT = 6;
	public static final int CATEGORY_MASTER = 7;
	public static final int CATEGORY_SENIOR_MASTER = 8;
	public static final int CATEGORY_GRANDMASTER = 9;
	public static final int CATEGORY_TITAN = 10;
	public static final int CATEGORY_MAX = 11;

	public static final int TOURNAMENT_ARENA = 0;
	public static final int TOURNAMENT_MAUI_BEACHBUM = 1;
	public static final int TOURNAMENT_MIAMI_HOT = 2;
	public static final int TOURNAMENT_REYKJAVIK_CLASSIC = 3;
	public static final int TOURNAMENT_VIENNA_RAPID = 4;
	public static final int TOURNAMENT_MOSCOW_BLITZ = 5;
	public static final int TOURNAMENT_LINARES_MASTERS = 6;
	public static final int TOURNAMENT_MAX = 7;



	/*Benign keys*/
	public static final String SHAREDPREF_GENERAL = "shared_preferences_general";
	public static final String TAGAUTOSELECTPIECEINKILLMOVE = "shared_preferences_options_auto_select";
	public static final String TAGAUTOPLAYSINGLEKILL = "shared_preferences_options_auto_kill";
	public static final String KEY_SETTINGS_GENERAL_ADVANCED_OPTIONS_ENABLED = "shared_preferences_options_enable_advanced_options";
	public static final String KEY_CHESS_PIECE_SET = "chessPieceSet";
	public static final String KEY_ANIMATION_SPEED = "animationSpeed";
	public static final String KEY_MY_IS_PENDING_COIN_REFRESH = "are_coin_purchases_pending_refresh";
	public static final String KEY_PLAYER_NAME = "player_name";
	public static final String KEY_PLAYER_NICKNAME = "player_nickname";
	public static final String KEY_MY_VIRTUAL_PLAYER_TAG = "virtual_me";
	public static final String KEY_IS_SOUND_ENABLED = "shared_preferences_options_sound_enable";
	public static final String KEY_IS_SHOW_RATINGS_ON_MAIN_ACTIVITY_ENABLED = "shared_preferences_options_show_ratings_on_main_activity_enabled";
	public static final String KEY_IS_SHOW_MOVE_WARNINGS_IN_GAME = "shared_preferences_options_show_move_warnings_in_game";
	public static final String KEY_IS_ENABLE_ONLINE_GAMING_CHAT = "shared_preferences_options_enable_online_gaming_chat";
	public static final String KEY_IS_ENABLE_ONLINE_GAMING_SHARE_NICKNAME = "shared_preferences_options_enable_online_gaming_share_nickname";
	public static final String KEY_IMAGE_FILENAME_MYPLAYER = "nc_image_myplayer.PNG";
	public static final String CHESSPIECE_DEFAULT = "2"; //always use set 2 of chess pieces if not defined
	static final String KEY_MY_DOES_USER_WANT_TO_BE_SIGNED_IN = "KEY_MY_DOES_USER_WANT_TO_BE_SIGNED_IN";
	static final String KEY_IS_FIRST_TIME_APP_OPENED = "shared_preferences_is_first_time_app_opened";
	static final String KEY_HAS_USER_RATED_APP = "shared_preferences_has_user_rated_app";
	static final String KEY_HAS_USER_FINISHED_TUTORIAL = "shared_preferences_has_user_finished_tutorial";
	static final String KEY_HAS_USER_REFUSED_TO_RATE_APP = "shared_preferences_has_user_refused_to_rate_app";
	static final String KEY_HAVE_WE_SHOWN_GAME_RULE_POPUP = "shared_preferences_have_we_shown_game_rule_popup";
	static final String KEY_HAS_USER_PLAYED_PRACTICE_GAME = "shared_preferences_has_user_played_practice_game";
	static final String KEY_HAVE_WE_SHOWN_FIST_TIME_TUTORIAL_POPUP = "shared_preferences_have_we_shown_first_time_tutorial_popup";
	static final String KEY_HAVE_WE_SHOWN_FIRST_FEW_GAMES_POPUP = "shared_preferences_have_we_shown_first_few_games_popup";

	static final String KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION = "shared_preferences_has_user_been_given_free_coins_compensation";

	public static int NUM_LEVELS_OF_PLAY = 12;
	public static final byte GAME_TYPE_PRACTICE = 0;
	public static final byte GAME_TYPE_OFFLINE_1ON1 = 1;
	public static final byte GAME_TYPE_OFFLINE_TOURNAMENT = 2;
	public static final byte GAME_TYPE_ONLINE_1ON1 = 3;
	public static final byte GAME_TYPE_ONLINE_TOURNAMENT = 4;
	public static final byte GAME_TYPE_TUTORIAL = 5;
	public static final int GAME_TIMER_MIN = 10; //seconds
	public static final int GAME_TIMER_MAX = 90; //seconds
	public static final int PLAYER_RATING_MAX=3800;
	public static final int PLAYER_RATING_MIN=599;
	public static final int PLAYER_RATING_DEFAULT=599;
	public static final int CATEGORY_PROFESSIONAL_RATING_THRESHOLD=1599; // playerRating > this → Professional or above
	public static final int CATEGORY_MASTER_RATING_THRESHOLD=2199; // playerRating > this → Master or above
	public static final int PLAYER_NEGATIVITY_DEFAULT=0;
	public static final int COIN_WINNINGS_DEFAULT=0;
	public static final int COINS_IN_THE_BANK_DEFAULT=2000;
	public static final int TRUE_INT = 67;
	public static final int FALSE_INT = -33;



	/*SECURE KEYS*/
	// With names
	/*
	public static final String KEY_MY_COIN_WINNINGS_1 		= "KEY_MY_COIN_WINNINGS_1";
	public static final String KEY_MY_COIN_WINNINGS_2 		= "KEY_MY_COIN_WINNINGS_2";
	public static final String KEY_MY_COIN_WINNINGS_3 		= "KEY_MY_COIN_WINNINGS_3";
	public static final String KEY_MY_COINS_IN_THE_BANK_1 	= "KEY_MY_COINS_IN_THE_BANK_1";
	public static final String KEY_MY_COINS_IN_THE_BANK_2 	= "KEY_MY_COINS_IN_THE_BANK_2";
	public static final String KEY_MY_COINS_IN_THE_BANK_3 	= "KEY_MY_COINS_IN_THE_BANK_3";
	public static final String KEY_MY_ADS_ENABLED_1 		= "KEY_MY_ADS_ENABLED_1";
	public static final String KEY_MY_ADS_ENABLED_2 		= "KEY_MY_ADS_ENABLED_2";
	public static final String KEY_MY_ADS_ENABLED_3 		= "KEY_MY_ADS_ENABLED_3";
	public static final String KEY_MY_IS_GAME_IN_PROGRESS_1 = "KEY_MY_IS_GAME_IN_PROGRESS_1";
	public static final String KEY_MY_IS_GAME_IN_PROGRESS_2 = "KEY_MY_IS_GAME_IN_PROGRESS_2";
	public static final String KEY_MY_IS_GAME_IN_PROGRESS_3 = "KEY_MY_IS_GAME_IN_PROGRESS_3";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_GAME_TYPE = "KEY_MY_GAME_IN_PROGRESS_DETAILS_GAME_TYPE";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERTAG = "KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERTAG";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERRATING = "KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERRATING";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERTAG = "KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERTAG";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERRATING = "KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERRATING";

	public static final String KEY_OFFLINE_RATING_1 	= "KEY_OFFLINE_RATING_1";
	public static final String KEY_OFFLINE_RATING_2 	= "KEY_OFFLINE_RATING_2";
	public static final String KEY_OFFLINE_RATING_3 	= "KEY_OFFLINE_RATING_3";
	public static final String KEY_OFFLINE_WINS_1 		= "KEY_OFFLINE_WINS_1";
	public static final String KEY_OFFLINE_WINS_2 		= "KEY_OFFLINE_WINS_2";
	public static final String KEY_OFFLINE_WINS_3 		= "KEY_OFFLINE_WINS_3";
	public static final String KEY_OFFLINE_LOSSES_1		= "KEY_OFFLINE_LOSSES_1";
	public static final String KEY_OFFLINE_LOSSES_2		= "KEY_OFFLINE_LOSSES_2";
	public static final String KEY_OFFLINE_LOSSES_3		= "KEY_OFFLINE_LOSSES_3";
	public static final String KEY_OFFLINE_DRAWS_1		= "KEY_OFFLINE_DRAWS_1";
	public static final String KEY_OFFLINE_DRAWS_2		= "KEY_OFFLINE_DRAWS_2";
	public static final String KEY_OFFLINE_DRAWS_3		= "KEY_OFFLINE_DRAWS_3";
	public static final String KEY_OFFLINE_NUM_CONSECUTIVE_WINS_1 	= "KEY_OFFLINE_NUM_CONSECUTIVE_WINS_1";
	public static final String KEY_OFFLINE_NUM_CONSECUTIVE_WINS_2 	= "KEY_OFFLINE_NUM_CONSECUTIVE_WINS_2";
	public static final String KEY_OFFLINE_NUM_CONSECUTIVE_WINS_3 	= "KEY_OFFLINE_NUM_CONSECUTIVE_WINS_3";

	public static final String KEY_ONLINE_RATING_1 		= "KEY_ONLINE_RATING_1";
	public static final String KEY_ONLINE_RATING_2 		= "KEY_ONLINE_RATING_2";
	public static final String KEY_ONLINE_RATING_3 		= "KEY_ONLINE_RATING_3";
	public static final String KEY_ONLINE_WINS_1		= "KEY_ONLINE_WINS_1";
	public static final String KEY_ONLINE_WINS_2		= "KEY_ONLINE_WINS_2";
	public static final String KEY_ONLINE_WINS_3		= "KEY_ONLINE_WINS_3";
	public static final String KEY_ONLINE_LOSSES_1 		= "KEY_ONLINE_LOSSES_1";
	public static final String KEY_ONLINE_LOSSES_2 		= "KEY_ONLINE_LOSSES_2";
	public static final String KEY_ONLINE_LOSSES_3 		= "KEY_ONLINE_LOSSES_3";
	public static final String KEY_ONLINE_DRAWS_1 		= "KEY_ONLINE_DRAWS_1";
	public static final String KEY_ONLINE_DRAWS_2 		= "KEY_ONLINE_DRAWS_2";
	public static final String KEY_ONLINE_DRAWS_3 		= "KEY_ONLINE_DRAWS_3";
	public static final String KEY_ONLINE_NUM_CONSECUTIVE_WINS_1 	= "KEY_ONLINE_NUM_CONSECUTIVE_WINS_1";
	public static final String KEY_ONLINE_NUM_CONSECUTIVE_WINS_2 	= "KEY_ONLINE_NUM_CONSECUTIVE_WINS_2";
	public static final String KEY_ONLINE_NUM_CONSECUTIVE_WINS_3 	= "KEY_ONLINE_NUM_CONSECUTIVE_WINS_3";

	public static final String secureKey1				= "secureKey1";
	public static final String secureKey2				= "secureKey2";
	public static final String secureKey3				= "secureKey3";
	public static final String secureKey4				= "secureKey4";
	public static final String secureKey5				= "secureKey5";
	public static final String secureKey6				= "secureKey6";
	public static final String secureKey7				= "secureKey7";

	static final String KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_1 = "KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_1";
	static final String KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_2 = "KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_2";
	static final String KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_3 = "KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_3";
	*/

	public static final String KEY_MY_COIN_WINNINGS_1 		= "rhrthrthrthrthrth";
	public static final String KEY_MY_COIN_WINNINGS_2 		= "rthrthhetyntbdret";
	public static final String KEY_MY_COIN_WINNINGS_3 		= "h0gf8h0d9fhoijyor";
	public static final String KEY_MY_COINS_IN_THE_BANK_1 	= "6sESuijvwIxw3OrY6Y";
	public static final String KEY_MY_COINS_IN_THE_BANK_2 	= "sQpRoidD1PR6qZcyZ3";
	public static final String KEY_MY_COINS_IN_THE_BANK_3 	= "w1aQV7owLb3inBrwka";
	public static final String KEY_MY_ADS_ENABLED_1 		= "lCzM60Qymi40PeefJu";
	public static final String KEY_MY_ADS_ENABLED_2 		= "YqNq6rcZjp0DCm5MC3";
	public static final String KEY_MY_ADS_ENABLED_3 		= "TyJea9HEn8jWzkjjyw";
	public static final String KEY_MY_IS_GAME_IN_PROGRESS_1 = "KTuSRule7W12ColDZx";
	public static final String KEY_MY_IS_GAME_IN_PROGRESS_2 = "SLo6GLGqfbJ7MEjtRA";
	public static final String KEY_MY_IS_GAME_IN_PROGRESS_3 = "abeHuEDezm7NZEuid0";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_GAME_TYPE = "JlDLJTTBHsodDbUxv7";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERTAG = "kbLEkOgQJTnmjrn2gA";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERRATING = "yWMVBvC4tPXZq5iHVX";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERTAG = "1ev0lRsClKH0xnLcmZ";
	public static final String KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERRATING = "O3nDrHqeaj2VA8k9FP";

	public static final String KEY_OFFLINE_RATING_1 	= "2jN6EgxTjYM6wtN5a5";
	public static final String KEY_OFFLINE_RATING_2 	= "GsnMp5ynDAmZiijoYB";
	public static final String KEY_OFFLINE_RATING_3 	= "CtTTSERUUc1mbrxa24";
	public static final String KEY_OFFLINE_WINS_1 		= "Jhe6AkcDjN4tTMfwh5";
	public static final String KEY_OFFLINE_WINS_2 		= "ZrpOj27WweFcOhOss0";
	public static final String KEY_OFFLINE_WINS_3 		= "NhBMYBhUP0qFwpMfNN";
	public static final String KEY_OFFLINE_LOSSES_1		= "T1pN0xIASDArRR7eRe";
	public static final String KEY_OFFLINE_LOSSES_2		= "CnpEcSkhvYuvYUVLpd";
	public static final String KEY_OFFLINE_LOSSES_3		= "xztjgaBKEx0ZYrWzeJ";
	public static final String KEY_OFFLINE_DRAWS_1		= "bSCsKdonPEuriyc7m1";
	public static final String KEY_OFFLINE_DRAWS_2		= "4IckaaMueyRwcmV3Wm";
	public static final String KEY_OFFLINE_DRAWS_3		= "mzEihRvshqeRkAZZ9X";
	public static final String KEY_OFFLINE_NUM_CONSECUTIVE_WINS_1 	= "8nSN5Q8Pk0IgupF67Y";
	public static final String KEY_OFFLINE_NUM_CONSECUTIVE_WINS_2 	= "riK4iagYXNVtnnlnrY";
	public static final String KEY_OFFLINE_NUM_CONSECUTIVE_WINS_3 	= "fxMXxNFCbHk5QLPQbN";

	public static final String KEY_ONLINE_RATING_1 		= "8iZaRLmKWI8SL9dVWT";
	public static final String KEY_ONLINE_RATING_2 		= "xbPuUxMVVB7VjVctvf";
	public static final String KEY_ONLINE_RATING_3 		= "X6C3n8Va3HykmoNxCV";
	public static final String KEY_ONLINE_WINS_1		= "jvkJVj8WptqBn3By1p";
	public static final String KEY_ONLINE_WINS_2		= "p0lUrJTYAqPHCzQY9f";
	public static final String KEY_ONLINE_WINS_3		= "SkZjSmt1J9MGCJjgbQ";
	public static final String KEY_ONLINE_LOSSES_1 		= "cxfhO4rbfmOtu5q6kp";
	public static final String KEY_ONLINE_LOSSES_2 		= "KOIh5fiWd8ab5xN6Un";
	public static final String KEY_ONLINE_LOSSES_3 		= "22h4K33PlJGh72ctsh";
	public static final String KEY_ONLINE_DRAWS_1 		= "RaOnsE0pVstKl9v9rh";
	public static final String KEY_ONLINE_DRAWS_2 		= "kpVrudAT8L01lSSSw1";
	public static final String KEY_ONLINE_DRAWS_3 		= "FNlNUu8a1epoSKbtNW";
	public static final String KEY_ONLINE_NUM_CONSECUTIVE_WINS_1 	= "3R7Jnpcr0br6oLsmTR";
	public static final String KEY_ONLINE_NUM_CONSECUTIVE_WINS_2 	= "G7n7o89ujdVoRS3q9A";
	public static final String KEY_ONLINE_NUM_CONSECUTIVE_WINS_3 	= "f4ZIqsTtzviySUQah7";

	public static final String secureKey1				= "MbaWEkP2qz6ogQYliA";
	public static final String secureKey2				= "AobTE6lSri2M6xBZ6r";
	public static final String secureKey3				= "vZMoAy1rCMkthRlcBk";
	public static final String secureKey4				= "idInuXAlRvAyzc74X4";
	public static final String secureKey5				= "6aVtdzDu2qSrWDrHLX";
	public static final String secureKey6				= "IA4hW46htVSUEj9hwj";
	public static final String secureKey7				= "ebdQgZfvDHybaQqC9I";

	static final String KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_1 = "PH0TFR9GaDWONMHBG3";
	static final String KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_2 = "jvIJ2qlKMk8DV66kM1";
	static final String KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_3 = "kJBYrCUJrMvRhA4cLk";

	static final String KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_1 = "fdsgsfdjretj4390jj";
	static final String KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_2 = "gh97h904fdsg86ggfg";
	static final String KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_3 = "ITBJ90dgJVf7994FJ8";

	public static final String GAME_TYPE = "GAME_TYPE";
	public static final String FONT_SIZE_TUTORIAL = "FONT_SIZE_TUTORIAL";
	public static final String INVITATION_ID = "INVITATION_ID";
	public static final String INVITATION_ID_NULL = "INVITATION_ID_NULL";
	public static final String INVITER_NAME = "INVITER_NAME";
	public static final String INVITER_NAME_NULL = "INVITER_NAME_NULL";

	// Firebase online match extras
	public static final String EXTRA_GAME_ID = "EXTRA_GAME_ID";
	public static final String EXTRA_IS_HOST = "EXTRA_IS_HOST";
	public static final String EXTRA_OPPONENT_NICKNAME = "EXTRA_OPPONENT_NICKNAME";
	public static final String EXTRA_OPPONENT_RATING = "EXTRA_OPPONENT_RATING";
	public static final String EXTRA_WAGER = "EXTRA_WAGER";

	public static final int MAX_TOURNAMENT_ENTRIES = 8; //only allow max of 8 players so far



	public static final String fontColorBlue = "\"#3090f0\"";
	public static final String fontColorYellow = "\"#ffff00\"";
	public static final String fontColorWhite = "\"#ffffff\"";

	public static final int intColorShop = Color.rgb(0x3f, 0x53, 0x5e);
	public static final int intColorMain = Color.rgb(0x53, 0x4a, 0x3f);

	public static final boolean ENABLE_DEV_FLAGS = false;
	public static final boolean devFlag_useDefaultVariant = false;
	public static final boolean devFlag_timer_restart_game_search = false;
	public static final boolean devFlag_useHighCountdownTimerMax = false;
	public static final boolean devFlag_allowGameWithNoCoins = false;

	public static void updateCallFlow(String callFlowMsg) {
		if (isEnabledCallFlow) {
			if (idxCallFlowMsg==0) {
				tic0 = System.currentTimeMillis();
				tic = 0;
			} else {
				tic = System.currentTimeMillis() - tic0;
			}
					
			idxCallFlowMsg++;
			callFlow += (idxCallFlowMsg+",ts("+tic+") - " +callFlowMsg);
		}
	}

	public static void updateDebug1Msg(String debugMsg) {
		if (idxDebug1Msg==0) {
			tic0 = System.currentTimeMillis();
			tic = 0;
		} else {
			tic = System.currentTimeMillis() - tic0;
		}
		if (idxDebug1Msg == -1) {
			idxDebug1Msg=0;
			Debug1Msg="";
		} else {
			idxDebug1Msg++;
			Debug1Msg += (idxDebug1Msg+",ts("+tic+") - " +debugMsg);
		}
	}

	public static void postDebugLogMsg(String debugMsg) {
        Log.d("ncDebug", debugMsg);
	}
	
	public static void postCallFlowLogMsg(String debugMsg) {
		Log.d("callFlow", debugMsg);
	}

	public static void postCallFlowLogErrorMsg(String debugMsg) {
		Log.e("callFlow", debugMsg);
	}

	public static void postCallFlowLogWarningMsg(String debugMsg) {
		Log.w("callFlow", debugMsg);
	}

	public static String getBase64EncodedPublicKey() {
		ArrayList<Character> arrayListKey = new ArrayList<>();

		for (int ii=0;ii<392;ii++) {
			arrayListKey.add('x');
		}

		arrayListKey.set(73, '/');
		arrayListKey.set(214, '/');
		arrayListKey.set(311, '/');
		arrayListKey.set(380, '/');
		arrayListKey.set(52, '+');
		arrayListKey.set(125, '+');
		arrayListKey.set(131, '+');
		arrayListKey.set(144, '+');
		arrayListKey.set(160, '+');
		arrayListKey.set(197, '+');
		arrayListKey.set(218, '+');
		arrayListKey.set(296, '+');
		arrayListKey.set(310, '+');
		arrayListKey.set(360, '+');
		arrayListKey.set(18, '0');
		arrayListKey.set(148, '0');
		arrayListKey.set(151, '0');
		arrayListKey.set(152, '0');
		arrayListKey.set(178, '0');
		arrayListKey.set(254, '0');
		arrayListKey.set(342, '0');
		arrayListKey.set(75, '1');
		arrayListKey.set(76, '1');
		arrayListKey.set(114, '1');
		arrayListKey.set(239, '1');
		arrayListKey.set(287, '1');
		arrayListKey.set(383, '1');
		arrayListKey.set(51, '2');
		arrayListKey.set(58, '2');
		arrayListKey.set(102, '2');
		arrayListKey.set(115, '2');
		arrayListKey.set(149, '2');
		arrayListKey.set(289, '2');
		arrayListKey.set(305, '2');
		arrayListKey.set(352, '2');
		arrayListKey.set(219, '3');
		arrayListKey.set(319, '3');
		arrayListKey.set(320, '3');
		arrayListKey.set(54, '4');
		arrayListKey.set(172, '4');
		arrayListKey.set(250, '4');
		arrayListKey.set(263, '4');
		arrayListKey.set(283, '4');
		arrayListKey.set(176, '5');
		arrayListKey.set(269, '5');
		arrayListKey.set(280, '5');
		arrayListKey.set(297, '5');
		arrayListKey.set(366, '5');
		arrayListKey.set(378, '5');
		arrayListKey.set(259, '6');
		arrayListKey.set(293, '6');
		arrayListKey.set(374, '6');
		arrayListKey.set(133, '7');
		arrayListKey.set(140, '7');
		arrayListKey.set(159, '7');
		arrayListKey.set(236, '7');
		arrayListKey.set(347, '7');
		arrayListKey.set(350, '7');
		arrayListKey.set(375, '7');
		arrayListKey.set(30, '8');
		arrayListKey.set(89, '8');
		arrayListKey.set(136, '8');
		arrayListKey.set(169, '8');
		arrayListKey.set(16, '9');
		arrayListKey.set(86, '9');
		arrayListKey.set(207, '9');
		arrayListKey.set(229, '9');
		arrayListKey.set(60, 'a');
		arrayListKey.set(215, 'a');
		arrayListKey.set(260, 'a');
		arrayListKey.set(300, 'a');
		arrayListKey.set(309, 'a');
		arrayListKey.set(6, 'A');
		arrayListKey.set(20, 'A');
		arrayListKey.set(24, 'A');
		arrayListKey.set(25, 'A');
		arrayListKey.set(28, 'A');
		arrayListKey.set(31, 'A');
		arrayListKey.set(40, 'A');
		arrayListKey.set(43, 'A');
		arrayListKey.set(59, 'A');
		arrayListKey.set(104, 'A');
		arrayListKey.set(106, 'A');
		arrayListKey.set(170, 'A');
		arrayListKey.set(174, 'A');
		arrayListKey.set(223, 'A');
		arrayListKey.set(232, 'A');
		arrayListKey.set(294, 'A');
		arrayListKey.set(362, 'A');
		arrayListKey.set(369, 'A');
		arrayListKey.set(388, 'A');
		arrayListKey.set(390, 'A');
		arrayListKey.set(138, 'b');
		arrayListKey.set(165, 'b');
		arrayListKey.set(228, 'b');
		arrayListKey.set(316, 'b');
		arrayListKey.set(357, 'b');
		arrayListKey.set(3, 'B');
		arrayListKey.set(8, 'B');
		arrayListKey.set(19, 'B');
		arrayListKey.set(35, 'B');
		arrayListKey.set(71, 'B');
		arrayListKey.set(99, 'B');
		arrayListKey.set(100, 'B');
		arrayListKey.set(257, 'B');
		arrayListKey.set(290, 'B');
		arrayListKey.set(359, 'B');
		arrayListKey.set(391, 'B');
		arrayListKey.set(68, 'c');
		arrayListKey.set(87, 'c');
		arrayListKey.set(161, 'c');
		arrayListKey.set(187, 'c');
		arrayListKey.set(312, 'c');
		arrayListKey.set(27, 'C');
		arrayListKey.set(36, 'C');
		arrayListKey.set(39, 'C');
		arrayListKey.set(49, 'C');
		arrayListKey.set(61, 'C');
		arrayListKey.set(95, 'C');
		arrayListKey.set(96, 'C');
		arrayListKey.set(97, 'C');
		arrayListKey.set(349, 'C');
		arrayListKey.set(50, 'd');
		arrayListKey.set(65, 'd');
		arrayListKey.set(80, 'd');
		arrayListKey.set(164, 'd');
		arrayListKey.set(220, 'd');
		arrayListKey.set(240, 'd');
		arrayListKey.set(256, 'd');
		arrayListKey.set(273, 'D');
		arrayListKey.set(343, 'D');
		arrayListKey.set(367, 'D');
		arrayListKey.set(372, 'D');
		arrayListKey.set(387, 'D');
		arrayListKey.set(202, 'e');
		arrayListKey.set(224, 'e');
		arrayListKey.set(277, 'e');
		arrayListKey.set(279, 'e');
		arrayListKey.set(295, 'e');
		arrayListKey.set(22, 'E');
		arrayListKey.set(42, 'E');
		arrayListKey.set(48, 'E');
		arrayListKey.set(141, 'E');
		arrayListKey.set(230, 'E');
		arrayListKey.set(245, 'E');
		arrayListKey.set(248, 'E');
		arrayListKey.set(298, 'E');
		arrayListKey.set(361, 'f');
		arrayListKey.set(23, 'F');
		arrayListKey.set(127, 'F');
		arrayListKey.set(132, 'F');
		arrayListKey.set(188, 'F');
		arrayListKey.set(328, 'F');
		arrayListKey.set(329, 'F');
		arrayListKey.set(9, 'g');
		arrayListKey.set(37, 'g');
		arrayListKey.set(66, 'g');
		arrayListKey.set(184, 'g');
		arrayListKey.set(291, 'g');
		arrayListKey.set(307, 'g');
		arrayListKey.set(15, 'G');
		arrayListKey.set(284, 'G');
		arrayListKey.set(12, 'h');
		arrayListKey.set(129, 'h');
		arrayListKey.set(247, 'h');
		arrayListKey.set(381, 'h');
		arrayListKey.set(227, 'H');
		arrayListKey.set(292, 'H');
		arrayListKey.set(301, 'H');
		arrayListKey.set(327, 'H');
		arrayListKey.set(332, 'H');
		arrayListKey.set(355, 'H');
		arrayListKey.set(356, 'H');
		arrayListKey.set(376, 'H');
		arrayListKey.set(14, 'i');
		arrayListKey.set(93, 'i');
		arrayListKey.set(111, 'i');
		arrayListKey.set(163, 'i');
		arrayListKey.set(373, 'i');
		arrayListKey.set(1, 'I');
		arrayListKey.set(2, 'I');
		arrayListKey.set(4, 'I');
		arrayListKey.set(33, 'I');
		arrayListKey.set(34, 'I');
		arrayListKey.set(139, 'I');
		arrayListKey.set(261, 'I');
		arrayListKey.set(354, 'I');
		arrayListKey.set(371, 'I');
		arrayListKey.set(386, 'I');
		arrayListKey.set(5, 'j');
		arrayListKey.set(108, 'j');
		arrayListKey.set(150, 'j');
		arrayListKey.set(196, 'j');
		arrayListKey.set(266, 'j');
		arrayListKey.set(323, 'j');
		arrayListKey.set(370, 'j');
		arrayListKey.set(56, 'J');
		arrayListKey.set(130, 'J');
		arrayListKey.set(325, 'J');
		arrayListKey.set(10, 'k');
		arrayListKey.set(13, 'k');
		arrayListKey.set(64, 'k');
		arrayListKey.set(79, 'k');
		arrayListKey.set(123, 'k');
		arrayListKey.set(128, 'k');
		arrayListKey.set(231, 'k');
		arrayListKey.set(268, 'k');
		arrayListKey.set(272, 'k');
		arrayListKey.set(315, 'k');
		arrayListKey.set(330, 'k');
		arrayListKey.set(331, 'k');
		arrayListKey.set(38, 'K');
		arrayListKey.set(47, 'K');
		arrayListKey.set(82, 'K');
		arrayListKey.set(88, 'K');
		arrayListKey.set(98, 'K');
		arrayListKey.set(135, 'K');
		arrayListKey.set(143, 'K');
		arrayListKey.set(156, 'K');
		arrayListKey.set(166, 'K');
		arrayListKey.set(199, 'K');
		arrayListKey.set(216, 'K');
		arrayListKey.set(235, 'K');
		arrayListKey.set(267, 'K');
		arrayListKey.set(278, 'K');
		arrayListKey.set(379, 'K');
		arrayListKey.set(70, 'l');
		arrayListKey.set(198, 'l');
		arrayListKey.set(299, 'l');
		arrayListKey.set(84, 'L');
		arrayListKey.set(91, 'L');
		arrayListKey.set(126, 'L');
		arrayListKey.set(233, 'L');
		arrayListKey.set(258, 'L');
		arrayListKey.set(270, 'L');
		arrayListKey.set(44, 'm');
		arrayListKey.set(210, 'm');
		arrayListKey.set(244, 'm');
		arrayListKey.set(0, 'M');
		arrayListKey.set(32, 'M');
		arrayListKey.set(53, 'M');
		arrayListKey.set(57, 'M');
		arrayListKey.set(234, 'M');
		arrayListKey.set(246, 'M');
		arrayListKey.set(276, 'M');
		arrayListKey.set(364, 'M');
		arrayListKey.set(105, 'n');
		arrayListKey.set(162, 'n');
		arrayListKey.set(189, 'n');
		arrayListKey.set(238, 'n');
		arrayListKey.set(285, 'n');
		arrayListKey.set(286, 'n');
		arrayListKey.set(334, 'n');
		arrayListKey.set(7, 'N');
		arrayListKey.set(145, 'N');
		arrayListKey.set(180, 'N');
		arrayListKey.set(85, 'o');
		arrayListKey.set(122, 'o');
		arrayListKey.set(147, 'o');
		arrayListKey.set(173, 'o');
		arrayListKey.set(182, 'o');
		arrayListKey.set(190, 'o');
		arrayListKey.set(203, 'o');
		arrayListKey.set(358, 'o');
		arrayListKey.set(26, 'O');
		arrayListKey.set(45, 'O');
		arrayListKey.set(185, 'O');
		arrayListKey.set(195, 'O');
		arrayListKey.set(204, 'O');
		arrayListKey.set(222, 'O');
		arrayListKey.set(252, 'O');
		arrayListKey.set(333, 'O');
		arrayListKey.set(92, 'p');
		arrayListKey.set(116, 'p');
		arrayListKey.set(225, 'p');
		arrayListKey.set(275, 'p');
		arrayListKey.set(353, 'p');
		arrayListKey.set(158, 'P');
		arrayListKey.set(365, 'P');
		arrayListKey.set(11, 'q');
		arrayListKey.set(62, 'q');
		arrayListKey.set(78, 'q');
		arrayListKey.set(113, 'q');
		arrayListKey.set(243, 'q');
		arrayListKey.set(281, 'q');
		arrayListKey.set(326, 'q');
		arrayListKey.set(384, 'q');
		arrayListKey.set(21, 'Q');
		arrayListKey.set(29, 'Q');
		arrayListKey.set(41, 'Q');
		arrayListKey.set(74, 'Q');
		arrayListKey.set(109, 'Q');
		arrayListKey.set(118, 'Q');
		arrayListKey.set(271, 'Q');
		arrayListKey.set(363, 'Q');
		arrayListKey.set(389, 'Q');
		arrayListKey.set(94, 'r');
		arrayListKey.set(134, 'r');
		arrayListKey.set(168, 'r');
		arrayListKey.set(211, 'r');
		arrayListKey.set(55, 'R');
		arrayListKey.set(191, 'R');
		arrayListKey.set(200, 'R');
		arrayListKey.set(201, 'R');
		arrayListKey.set(288, 'R');
		arrayListKey.set(338, 'R');
		arrayListKey.set(112, 's');
		arrayListKey.set(193, 's');
		arrayListKey.set(274, 's');
		arrayListKey.set(318, 's');
		arrayListKey.set(348, 's');
		arrayListKey.set(120, 'S');
		arrayListKey.set(154, 'S');
		arrayListKey.set(175, 'S');
		arrayListKey.set(265, 'S');
		arrayListKey.set(282, 'S');
		arrayListKey.set(302, 'S');
		arrayListKey.set(339, 'S');
		arrayListKey.set(351, 'S');
		arrayListKey.set(368, 'S');
		arrayListKey.set(67, 't');
		arrayListKey.set(124, 't');
		arrayListKey.set(212, 't');
		arrayListKey.set(262, 't');
		arrayListKey.set(314, 't');
		arrayListKey.set(346, 't');
		arrayListKey.set(217, 'T');
		arrayListKey.set(221, 'T');
		arrayListKey.set(242, 'T');
		arrayListKey.set(251, 'T');
		arrayListKey.set(69, 'u');
		arrayListKey.set(103, 'u');
		arrayListKey.set(183, 'u');
		arrayListKey.set(209, 'u');
		arrayListKey.set(237, 'u');
		arrayListKey.set(110, 'U');
		arrayListKey.set(226, 'U');
		arrayListKey.set(253, 'U');
		arrayListKey.set(344, 'U');
		arrayListKey.set(77, 'v');
		arrayListKey.set(107, 'v');
		arrayListKey.set(321, 'v');
		arrayListKey.set(324, 'v');
		arrayListKey.set(119, 'V');
		arrayListKey.set(137, 'V');
		arrayListKey.set(146, 'V');
		arrayListKey.set(17, 'w');
		arrayListKey.set(63, 'w');
		arrayListKey.set(83, 'w');
		arrayListKey.set(167, 'w');
		arrayListKey.set(385, 'w');
		arrayListKey.set(155, 'W');
		arrayListKey.set(264, 'W');
		arrayListKey.set(308, 'W');
		arrayListKey.set(322, 'W');
		arrayListKey.set(192, 'x');
		arrayListKey.set(194, 'x');
		arrayListKey.set(208, 'x');
		arrayListKey.set(213, 'x');
		arrayListKey.set(336, 'x');
		arrayListKey.set(340, 'x');
		arrayListKey.set(72, 'X');
		arrayListKey.set(142, 'X');
		arrayListKey.set(179, 'X');
		arrayListKey.set(205, 'X');
		arrayListKey.set(255, 'X');
		arrayListKey.set(304, 'X');
		arrayListKey.set(313, 'X');
		arrayListKey.set(101, 'y');
		arrayListKey.set(181, 'y');
		arrayListKey.set(206, 'y');
		arrayListKey.set(317, 'y');
		arrayListKey.set(335, 'y');
		arrayListKey.set(345, 'y');
		arrayListKey.set(81, 'Y');
		arrayListKey.set(117, 'Y');
		arrayListKey.set(171, 'Y');
		arrayListKey.set(177, 'Y');
		arrayListKey.set(241, 'Y');
		arrayListKey.set(249, 'Y');
		arrayListKey.set(337, 'Y');
		arrayListKey.set(341, 'Y');
		arrayListKey.set(46, 'z');
		arrayListKey.set(153, 'z');
		arrayListKey.set(157, 'z');
		arrayListKey.set(303, 'z');
		arrayListKey.set(306, 'z');
		arrayListKey.set(382, 'z');
		arrayListKey.set(90, 'Z');
		arrayListKey.set(121, 'Z');
		arrayListKey.set(186, 'Z');
		arrayListKey.set(377, 'Z');

		String str="";
		for (int ii=0;ii<392;ii++) {
			str += arrayListKey.get(ii);
		}
		return(str);
	}


	public static String decodeRequestCode(int requestCode) {
		String str;
		switch (requestCode) {
			case Globals.RC_SELECT_PLAYERS:
				str = "RC_SELECT_PLAYERS";
				break;
			case Globals.RC_INVITATION_INBOX:
				str = "RC_INVITATION_INBOX";
				break;
			case Globals.RC_WAITING_ROOM:
				str = "RC_WAITING_ROOM";
				break;
			case Globals.RC_SIGN_IN:
				str = "RC_SIGN_IN";
				break;
			case Globals.RC_REQUEST:
				str = "RC_REQUEST";
				break;
			default:
				str = "RC_UNKNOWN";
		}
		return(str);
	}

	public static String decodeResponseCode(int responseCode) {
		switch (responseCode) {
			case Activity.RESULT_CANCELED:
				return "Activity.RESULT_CANCELED";
			case Activity.RESULT_OK:
				return "Activity.RESULT_OK";
			case Activity.RESULT_FIRST_USER:
				return "Activity.RESULT_FIRST_USER";
			default:
				return "RESULT_CODE_" + responseCode;
		}
	}


}
