package com.nerdworks.negativechessfree;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import java.util.Map;

/**
 * Stores per-device stats in SharedPreferences.
 *
 * Each numeric value is written to three independent keys so the tamper-detection
 * check in isSharedPreferencesTamperedWith() can catch naïve single-key edits.
 * There is no cryptographic protection: values are stored as plain ints.
 */
public class SharedPreferencesDB {

    int myCoinBalance=0;
    int myCoinWinnings=0;
    String myPlayerOfflineCategory="";
    String myPlayerOnlineCategory="";
    boolean isSoundEnabled=true;
    boolean isShowRatingsOnMainActivity=false;
    boolean isEnableOnlineGamingChat=false;
    boolean isEnableOnlineGamingShareNickname=false;
    boolean isAutoSelectInKillMode=false;
    boolean isAutoPlaySingleKill=false;
    boolean isAdvancedOptionsEnabled=false;
    boolean hasUserDepositedFeeForOnlinePlay=false;
    boolean isFirstTimeAppOpened=true;
    boolean hasUserFinishedTutorial=false;
    boolean haveWeShownFirstTimeTutorialPopup=false;
    boolean hasUserPlayedPracticeGame=false;
    boolean isShowMoveWarningsInGame=true;
    boolean haveWeShownGameRulePopup=false;
    boolean haveWeShownFirstFewGamesPopup=false;
    int hasUserBeenGivenFreeCoinsCompensation=Globals.TRUE_INT;
    String chessPieceSet;
    String animationSpeed;
    VirtualPlayer virtualMe;
    boolean hasUserRatedApp = false;

    public SharedPreferencesDB(Context context) {
        update(context);
    }

    public void update(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        SharedPreferences sharedPreferencesDefault = PreferenceManager.getDefaultSharedPreferences(context);

        virtualMe = new VirtualPlayer(context);
        virtualMe.playerRating = getSecureOfflineRating(sharedPreferences, 1);
        virtualMe.playerOnlineRating = getSecureOnlineRating(sharedPreferences, 1);
        myPlayerOfflineCategory = ScoreManager.getPlayerCategoryString(ScoreManager.getPlayerCategoryIdx(virtualMe.playerRating));
        myPlayerOnlineCategory = ScoreManager.getPlayerCategoryString(ScoreManager.getPlayerCategoryIdx(virtualMe.playerOnlineRating));
        myCoinBalance = getSecureCoinsInTheBank(sharedPreferences, 1) + getSecureCoinWinnings(sharedPreferences, 1);
        myCoinWinnings = getSecureCoinWinnings(sharedPreferences, 1);
        hasUserDepositedFeeForOnlinePlay = getSecureHasUserDepositedCoinsFeeForOnlinePlay(sharedPreferences, 1) == Globals.TRUE_INT;
        isFirstTimeAppOpened = sharedPreferences.getBoolean(Globals.KEY_IS_FIRST_TIME_APP_OPENED, true);
        hasUserFinishedTutorial = sharedPreferences.getBoolean(Globals.KEY_HAS_USER_FINISHED_TUTORIAL, false);
        hasUserRatedApp = sharedPreferences.getBoolean(Globals.KEY_HAS_USER_RATED_APP, false);
        haveWeShownGameRulePopup = sharedPreferences.getBoolean(Globals.KEY_HAVE_WE_SHOWN_GAME_RULE_POPUP, false);
        hasUserPlayedPracticeGame = sharedPreferences.getBoolean(Globals.KEY_HAS_USER_PLAYED_PRACTICE_GAME, false);
        hasUserBeenGivenFreeCoinsCompensation = getSecureHasUserBeenGivenFreeCoinsCompensation(sharedPreferences, Globals.FALSE_INT);
        haveWeShownFirstTimeTutorialPopup = sharedPreferences.getBoolean(Globals.KEY_HAVE_WE_SHOWN_FIST_TIME_TUTORIAL_POPUP, false);
        haveWeShownFirstFewGamesPopup = sharedPreferences.getBoolean(Globals.KEY_HAVE_WE_SHOWN_FIRST_FEW_GAMES_POPUP, false);

        isSoundEnabled = sharedPreferencesDefault.getBoolean(Globals.KEY_IS_SOUND_ENABLED, true);
        isShowRatingsOnMainActivity = sharedPreferencesDefault.getBoolean(Globals.KEY_IS_SHOW_RATINGS_ON_MAIN_ACTIVITY_ENABLED, true);
        isShowMoveWarningsInGame = sharedPreferencesDefault.getBoolean(Globals.KEY_IS_SHOW_MOVE_WARNINGS_IN_GAME, true);
        isEnableOnlineGamingChat = sharedPreferencesDefault.getBoolean(Globals.KEY_IS_ENABLE_ONLINE_GAMING_CHAT, true);
        isEnableOnlineGamingShareNickname = sharedPreferencesDefault.getBoolean(Globals.KEY_IS_ENABLE_ONLINE_GAMING_SHARE_NICKNAME, false);
        chessPieceSet = sharedPreferencesDefault.getString(Globals.KEY_CHESS_PIECE_SET, Globals.CHESSPIECE_DEFAULT);
        animationSpeed = sharedPreferencesDefault.getString(Globals.KEY_ANIMATION_SPEED, Game.ANIMATION_SPEED_DEFAULT);
        isAdvancedOptionsEnabled = sharedPreferencesDefault.getBoolean(Globals.KEY_SETTINGS_GENERAL_ADVANCED_OPTIONS_ENABLED, false);
        if (isAdvancedOptionsEnabled) {
            isAutoSelectInKillMode = sharedPreferencesDefault.getBoolean(Globals.TAGAUTOSELECTPIECEINKILLMOVE, false);
            isAutoPlaySingleKill = sharedPreferencesDefault.getBoolean(Globals.TAGAUTOPLAYSINGLEKILL, false);
        } else {
            isAutoSelectInKillMode = false;
            isAutoPlaySingleKill = false;
        }

        Sounds.isSoundEnabled = isSoundEnabled;
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogWarningMsg("SharedPreferencesDB.update(), myPlayerOfflineCategory=" + myPlayerOfflineCategory +
                    ", myPlayerOnlineCategory=" + myPlayerOnlineCategory + ", myCoinBalance=" + myCoinBalance);
        }
    }

    // ── Migration helper ──────────────────────────────────────────────────────
    // Old versions stored these values as Long (with an obfuscation formula).
    // New versions store plain Int. Fall back to the supplied default on a
    // ClassCastException so existing users simply start fresh rather than crash.
    private static int readInt(SharedPreferences sp, String key, int defaultVal) {
        try {
            return sp.getInt(key, defaultVal);
        } catch (ClassCastException e) {
            return defaultVal;
        }
    }

    // ── Stats write ───────────────────────────────────────────────────────────

    public boolean updateStatsSecure(SharedPreferences sharedPreferences, boolean isStatsOnline,
            int rating, int wins, int losses, int draws, int numConsecutiveWins) {
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("SharedPreferencesDB.updateStatsSecure, isStatsOnline=" + isStatsOnline +
                    ", rating=" + rating + ", wins=" + wins + ", losses=" + losses +
                    ", draws=" + draws + ", numConsecutiveWins=" + numConsecutiveWins);
        }
        SharedPreferences.Editor ed = sharedPreferences.edit();

        int ratingOther, winsOther, lossesOther, drawsOther, numConsecutiveWinsOther;
        if (isStatsOnline) {
            ratingOther          = getSecureOfflineRating(sharedPreferences, 1);
            winsOther            = getSecureOfflineWins(sharedPreferences, 1);
            lossesOther          = getSecureOfflineLosses(sharedPreferences, 1);
            drawsOther           = getSecureOfflineDraws(sharedPreferences, 1);
            numConsecutiveWinsOther = getSecureOfflineNumConsecutiveWins(sharedPreferences, 1);
        } else {
            ratingOther          = getSecureOnlineRating(sharedPreferences, 1);
            winsOther            = getSecureOnlineWins(sharedPreferences, 1);
            lossesOther          = getSecureOnlineLosses(sharedPreferences, 1);
            drawsOther           = getSecureOnlineDraws(sharedPreferences, 1);
            numConsecutiveWinsOther = getSecureOnlineNumConsecutiveWins(sharedPreferences, 1);
        }

        int coinsInTheBank   = getSecureCoinsInTheBank(sharedPreferences, 1);
        int coinWinnings     = getSecureCoinWinnings(sharedPreferences, 1);
        int adsEnabled       = getSecureIsAdsEnabled(sharedPreferences, 1);
        int hasUserDeposited = getSecureHasUserDepositedCoinsFeeForOnlinePlay(sharedPreferences, 1);
        int hasGivenComp     = getSecureHasUserBeenGivenFreeCoinsCompensation(sharedPreferences, 1);
        int isGameInProgress = getSecureIsGameInProgress(sharedPreferences, 1);

        writeInt3(ed, Globals.KEY_MY_COINS_IN_THE_BANK_1,  Globals.KEY_MY_COINS_IN_THE_BANK_2,  Globals.KEY_MY_COINS_IN_THE_BANK_3,  coinsInTheBank);
        writeInt3(ed, Globals.KEY_MY_COIN_WINNINGS_1,      Globals.KEY_MY_COIN_WINNINGS_2,      Globals.KEY_MY_COIN_WINNINGS_3,      coinWinnings);
        writeInt3(ed, Globals.KEY_MY_ADS_ENABLED_1,        Globals.KEY_MY_ADS_ENABLED_2,        Globals.KEY_MY_ADS_ENABLED_3,        adsEnabled);
        writeInt3(ed, Globals.KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_1, Globals.KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_2, Globals.KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_3, hasUserDeposited);
        writeInt3(ed, Globals.KEY_MY_IS_GAME_IN_PROGRESS_1, Globals.KEY_MY_IS_GAME_IN_PROGRESS_2, Globals.KEY_MY_IS_GAME_IN_PROGRESS_3, isGameInProgress);
        writeInt3(ed, Globals.KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_1, Globals.KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_2, Globals.KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_3, hasGivenComp);

        if (isStatsOnline) {
            writeInt3(ed, Globals.KEY_ONLINE_RATING_1,  Globals.KEY_ONLINE_RATING_2,  Globals.KEY_ONLINE_RATING_3,  rating);
            writeInt3(ed, Globals.KEY_OFFLINE_RATING_1, Globals.KEY_OFFLINE_RATING_2, Globals.KEY_OFFLINE_RATING_3, ratingOther);
            writeInt3(ed, Globals.KEY_ONLINE_WINS_1,    Globals.KEY_ONLINE_WINS_2,    Globals.KEY_ONLINE_WINS_3,    wins);
            writeInt3(ed, Globals.KEY_OFFLINE_WINS_1,   Globals.KEY_OFFLINE_WINS_2,   Globals.KEY_OFFLINE_WINS_3,   winsOther);
            writeInt3(ed, Globals.KEY_ONLINE_LOSSES_1,  Globals.KEY_ONLINE_LOSSES_2,  Globals.KEY_ONLINE_LOSSES_3,  losses);
            writeInt3(ed, Globals.KEY_OFFLINE_LOSSES_1, Globals.KEY_OFFLINE_LOSSES_2, Globals.KEY_OFFLINE_LOSSES_3, lossesOther);
            writeInt3(ed, Globals.KEY_ONLINE_DRAWS_1,   Globals.KEY_ONLINE_DRAWS_2,   Globals.KEY_ONLINE_DRAWS_3,   draws);
            writeInt3(ed, Globals.KEY_OFFLINE_DRAWS_1,  Globals.KEY_OFFLINE_DRAWS_2,  Globals.KEY_OFFLINE_DRAWS_3,  drawsOther);
            writeInt3(ed, Globals.KEY_ONLINE_NUM_CONSECUTIVE_WINS_1,  Globals.KEY_ONLINE_NUM_CONSECUTIVE_WINS_2,  Globals.KEY_ONLINE_NUM_CONSECUTIVE_WINS_3,  numConsecutiveWins);
            writeInt3(ed, Globals.KEY_OFFLINE_NUM_CONSECUTIVE_WINS_1, Globals.KEY_OFFLINE_NUM_CONSECUTIVE_WINS_2, Globals.KEY_OFFLINE_NUM_CONSECUTIVE_WINS_3, numConsecutiveWinsOther);
        } else {
            writeInt3(ed, Globals.KEY_OFFLINE_RATING_1, Globals.KEY_OFFLINE_RATING_2, Globals.KEY_OFFLINE_RATING_3, rating);
            writeInt3(ed, Globals.KEY_ONLINE_RATING_1,  Globals.KEY_ONLINE_RATING_2,  Globals.KEY_ONLINE_RATING_3,  ratingOther);
            writeInt3(ed, Globals.KEY_OFFLINE_WINS_1,   Globals.KEY_OFFLINE_WINS_2,   Globals.KEY_OFFLINE_WINS_3,   wins);
            writeInt3(ed, Globals.KEY_ONLINE_WINS_1,    Globals.KEY_ONLINE_WINS_2,    Globals.KEY_ONLINE_WINS_3,    winsOther);
            writeInt3(ed, Globals.KEY_OFFLINE_LOSSES_1, Globals.KEY_OFFLINE_LOSSES_2, Globals.KEY_OFFLINE_LOSSES_3, losses);
            writeInt3(ed, Globals.KEY_ONLINE_LOSSES_1,  Globals.KEY_ONLINE_LOSSES_2,  Globals.KEY_ONLINE_LOSSES_3,  lossesOther);
            writeInt3(ed, Globals.KEY_OFFLINE_DRAWS_1,  Globals.KEY_OFFLINE_DRAWS_2,  Globals.KEY_OFFLINE_DRAWS_3,  draws);
            writeInt3(ed, Globals.KEY_ONLINE_DRAWS_1,   Globals.KEY_ONLINE_DRAWS_2,   Globals.KEY_ONLINE_DRAWS_3,   drawsOther);
            writeInt3(ed, Globals.KEY_OFFLINE_NUM_CONSECUTIVE_WINS_1, Globals.KEY_OFFLINE_NUM_CONSECUTIVE_WINS_2, Globals.KEY_OFFLINE_NUM_CONSECUTIVE_WINS_3, numConsecutiveWins);
            writeInt3(ed, Globals.KEY_ONLINE_NUM_CONSECUTIVE_WINS_1,  Globals.KEY_ONLINE_NUM_CONSECUTIVE_WINS_2,  Globals.KEY_ONLINE_NUM_CONSECUTIVE_WINS_3,  numConsecutiveWinsOther);
        }

        ed.apply();
        return false;
    }

    private static void writeInt3(SharedPreferences.Editor ed, String k1, String k2, String k3, int value) {
        ed.putInt(k1, value);
        ed.putInt(k2, value);
        ed.putInt(k3, value);
    }

    // ── Stat readers ──────────────────────────────────────────────────────────

    public int getSecureOfflineRating(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_OFFLINE_RATING_2 : (formula == 3 ? Globals.KEY_OFFLINE_RATING_3 : Globals.KEY_OFFLINE_RATING_1);
        return readInt(sp, key, Globals.PLAYER_RATING_DEFAULT);
    }

    public int getSecureOfflineWins(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_OFFLINE_WINS_2 : (formula == 3 ? Globals.KEY_OFFLINE_WINS_3 : Globals.KEY_OFFLINE_WINS_1);
        return readInt(sp, key, 0);
    }

    public int getSecureOfflineLosses(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_OFFLINE_LOSSES_2 : (formula == 3 ? Globals.KEY_OFFLINE_LOSSES_3 : Globals.KEY_OFFLINE_LOSSES_1);
        return readInt(sp, key, 0);
    }

    public int getSecureOfflineDraws(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_OFFLINE_DRAWS_2 : (formula == 3 ? Globals.KEY_OFFLINE_DRAWS_3 : Globals.KEY_OFFLINE_DRAWS_1);
        return readInt(sp, key, 0);
    }

    public int getSecureOfflineNumConsecutiveWins(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_OFFLINE_NUM_CONSECUTIVE_WINS_2 : (formula == 3 ? Globals.KEY_OFFLINE_NUM_CONSECUTIVE_WINS_3 : Globals.KEY_OFFLINE_NUM_CONSECUTIVE_WINS_1);
        return readInt(sp, key, 0);
    }

    public int getSecureOnlineRating(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_ONLINE_RATING_2 : (formula == 3 ? Globals.KEY_ONLINE_RATING_3 : Globals.KEY_ONLINE_RATING_1);
        return readInt(sp, key, Globals.PLAYER_RATING_DEFAULT);
    }

    public int getSecureOnlineWins(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_ONLINE_WINS_2 : (formula == 3 ? Globals.KEY_ONLINE_WINS_3 : Globals.KEY_ONLINE_WINS_1);
        return readInt(sp, key, 0);
    }

    public int getSecureOnlineLosses(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_ONLINE_LOSSES_2 : (formula == 3 ? Globals.KEY_ONLINE_LOSSES_3 : Globals.KEY_ONLINE_LOSSES_1);
        return readInt(sp, key, 0);
    }

    public int getSecureOnlineDraws(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_ONLINE_DRAWS_2 : (formula == 3 ? Globals.KEY_ONLINE_DRAWS_3 : Globals.KEY_ONLINE_DRAWS_1);
        return readInt(sp, key, 0);
    }

    public int getSecureOnlineNumConsecutiveWins(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_ONLINE_NUM_CONSECUTIVE_WINS_2 : (formula == 3 ? Globals.KEY_ONLINE_NUM_CONSECUTIVE_WINS_3 : Globals.KEY_ONLINE_NUM_CONSECUTIVE_WINS_1);
        return readInt(sp, key, 0);
    }

    public int getSecureCoinsInTheBank(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_MY_COINS_IN_THE_BANK_2 : (formula == 3 ? Globals.KEY_MY_COINS_IN_THE_BANK_3 : Globals.KEY_MY_COINS_IN_THE_BANK_1);
        return readInt(sp, key, Globals.COINS_IN_THE_BANK_DEFAULT);
    }

    public int getSecureCoinWinnings(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_MY_COIN_WINNINGS_2 : (formula == 3 ? Globals.KEY_MY_COIN_WINNINGS_3 : Globals.KEY_MY_COIN_WINNINGS_1);
        return readInt(sp, key, Globals.COIN_WINNINGS_DEFAULT);
    }

    public int getSecureIsAdsEnabled(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_MY_ADS_ENABLED_2 : (formula == 3 ? Globals.KEY_MY_ADS_ENABLED_3 : Globals.KEY_MY_ADS_ENABLED_1);
        return readInt(sp, key, Globals.TRUE_INT);
    }

    public int getSecureHasUserDepositedCoinsFeeForOnlinePlay(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_2 : (formula == 3 ? Globals.KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_3 : Globals.KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_1);
        return readInt(sp, key, Globals.FALSE_INT);
    }

    public int getSecureIsGameInProgress(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_MY_IS_GAME_IN_PROGRESS_2 : (formula == 3 ? Globals.KEY_MY_IS_GAME_IN_PROGRESS_3 : Globals.KEY_MY_IS_GAME_IN_PROGRESS_1);
        return readInt(sp, key, Globals.TRUE_INT);
    }

    public int getSecureHasUserBeenGivenFreeCoinsCompensation(SharedPreferences sp, int formula) {
        String key = formula == 2 ? Globals.KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_2 : (formula == 3 ? Globals.KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_3 : Globals.KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_1);
        return readInt(sp, key, Globals.FALSE_INT);
    }

    // ── Non-stats writes ──────────────────────────────────────────────────────

    public static void writeSecureAdsEnabled(Context context, boolean isAdsEnabled) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit();
        int val = isAdsEnabled ? Globals.TRUE_INT : Globals.FALSE_INT;
        writeInt3(ed, Globals.KEY_MY_ADS_ENABLED_1, Globals.KEY_MY_ADS_ENABLED_2, Globals.KEY_MY_ADS_ENABLED_3, val);
        ed.apply();
    }

    public void writeSecureUserHasDepositedCoinsFeeForOnlinePlay(Context context) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit();
        writeInt3(ed, Globals.KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_1, Globals.KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_2, Globals.KEY_HAS_USER_DEPOSITED_FEE_FOR_ONLINE_PLAY_3, Globals.TRUE_INT);
        ed.apply();
    }

    public void writeSecureCoins(SharedPreferences sp, int coinsInTheBank, int coinWinnings) {
        SharedPreferences.Editor ed = sp.edit();
        writeInt3(ed, Globals.KEY_MY_COINS_IN_THE_BANK_1, Globals.KEY_MY_COINS_IN_THE_BANK_2, Globals.KEY_MY_COINS_IN_THE_BANK_3, coinsInTheBank);
        writeInt3(ed, Globals.KEY_MY_COIN_WINNINGS_1,     Globals.KEY_MY_COIN_WINNINGS_2,     Globals.KEY_MY_COIN_WINNINGS_3,     coinWinnings);
        ed.apply();
    }

    public void writeSecureCoinsInTheBank(SharedPreferences sp, int coinsInTheBank) {
        SharedPreferences.Editor ed = sp.edit();
        writeInt3(ed, Globals.KEY_MY_COINS_IN_THE_BANK_1, Globals.KEY_MY_COINS_IN_THE_BANK_2, Globals.KEY_MY_COINS_IN_THE_BANK_3, coinsInTheBank);
        ed.apply();
    }

    public void writeSecureCoinWinnings(SharedPreferences sp, int coinWinnings) {
        SharedPreferences.Editor ed = sp.edit();
        writeInt3(ed, Globals.KEY_MY_COIN_WINNINGS_1, Globals.KEY_MY_COIN_WINNINGS_2, Globals.KEY_MY_COIN_WINNINGS_3, coinWinnings);
        ed.apply();
    }

    public void writeSecureIsGameInProgress(Context context, boolean isGameInProgress) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit();
        int val = isGameInProgress ? Globals.TRUE_INT : Globals.FALSE_INT;
        writeInt3(ed, Globals.KEY_MY_IS_GAME_IN_PROGRESS_1, Globals.KEY_MY_IS_GAME_IN_PROGRESS_2, Globals.KEY_MY_IS_GAME_IN_PROGRESS_3, val);
        ed.apply();
    }

    public void writeSecureUserHasBeenGivenFreeCoinsCompensation(Context context) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit();
        writeInt3(ed, Globals.KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_1, Globals.KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_2, Globals.KEY_HAS_USER_BEEN_GIVEN_FREE_COINS_COMPENSATION_3, Globals.TRUE_INT);
        ed.apply();
    }

    // ── Non-stats field writes (unchanged) ────────────────────────────────────

    public void setUserHasFinishedTutorial(Context context) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        sp.edit().putBoolean(Globals.KEY_HAS_USER_FINISHED_TUTORIAL, true).apply();
        hasUserFinishedTutorial = true;
    }

    public void setUserHasPlayedPracticeGame(Context context) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        sp.edit().putBoolean(Globals.KEY_HAS_USER_PLAYED_PRACTICE_GAME, true).apply();
        hasUserPlayedPracticeGame = true;
    }

    public void updatePlayerNameInDatabase(Context context, String name, String nickname) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        sp.edit()
          .putString(Globals.KEY_PLAYER_NAME, name)
          .putString(Globals.KEY_PLAYER_NICKNAME, nickname)
          .apply();
    }

    public static boolean isPendingCoinUpdate(Context context) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        return sp.getBoolean(Globals.KEY_MY_IS_PENDING_COIN_REFRESH, false);
    }

    public static void isPendingCoinUpdate(Context context, boolean isPending) {
        isPendingCoinUpdate(context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE), isPending);
    }

    public static void isPendingCoinUpdate(SharedPreferences sp, boolean isPending) {
        sp.edit().putBoolean(Globals.KEY_MY_IS_PENDING_COIN_REFRESH, isPending).apply();
    }

    public static void addCoinsInTheBank(Context context, int coinsToAdd) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        SharedPreferencesDB db = new SharedPreferencesDB(context);
        int current = db.getSecureCoinsInTheBank(sp, 1);
        int updated = Math.max(0, current + coinsToAdd);
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("SharedPreferencesDB.addCoinsInTheBank()|old=" + current + ", new=" + updated);
        }
        db.writeSecureCoinsInTheBank(sp, updated);
        isPendingCoinUpdate(sp, true);
    }

    public static void setGameInProgressDetails(Context context, VirtualPlayer me, VirtualPlayer opponent, byte gameType) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit();
        ed.putInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_GAME_TYPE, (int) gameType);
        ed.putString(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERTAG, me.playerTag);
        ed.putString(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERTAG, opponent.playerTag);
        if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
            ed.putInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERRATING, me.playerRating);
            ed.putInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERRATING, opponent.playerRating);
        } else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
            ed.putInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERRATING, me.playerOnlineRating);
            ed.putInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERRATING, opponent.playerOnlineRating);
        }
        ed.apply();
    }

    public void updateScoreForAbandonedGame(Context context) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        int gameTypeSaved = sp.getInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_GAME_TYPE, Globals.ILLEGAL_INT);
        if (gameTypeSaved == Globals.ILLEGAL_INT) return;
        byte gameType = (byte) gameTypeSaved;

        Score scoreObj = new Score();
        scoreObj.gameResult = Game.GAMERESULT_LOSS;

        VirtualPlayer playerA = new VirtualPlayer();
        VirtualPlayer playerB = new VirtualPlayer();
        playerA.playerTag = sp.getString(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERTAG, Globals.ILLEGAL_STRING);
        playerB.playerTag = sp.getString(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERTAG, Globals.ILLEGAL_STRING);

        if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
            playerA.playerRating = sp.getInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERRATING, Globals.ILLEGAL_INT);
            playerB.playerRating = sp.getInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERRATING, Globals.ILLEGAL_INT);
            if (playerA.playerRating == Globals.ILLEGAL_INT || playerB.playerRating == Globals.ILLEGAL_INT) return;
        } else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
            playerA.playerOnlineRating = sp.getInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERA_PLAYERRATING, Globals.ILLEGAL_INT);
            playerB.playerOnlineRating = sp.getInt(Globals.KEY_MY_GAME_IN_PROGRESS_DETAILS_PLAYERB_PLAYERRATING, Globals.ILLEGAL_INT);
            if (playerA.playerOnlineRating == Globals.ILLEGAL_INT || playerB.playerOnlineRating == Globals.ILLEGAL_INT) return;
        } else {
            return;
        }

        if (playerA.playerTag.equals(Globals.ILLEGAL_STRING) || playerB.playerTag.equals(Globals.ILLEGAL_STRING)) return;

        scoreObj.virtualPlayerA = playerA;
        scoreObj.virtualPlayerB = playerB;

        if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
            ScoreManager.updateOfflineScore(context, scoreObj);
        } else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
            ScoreManager.updateOnlineScore(context, scoreObj);
        }
        writeSecureIsGameInProgress(context, false);
    }

    static boolean doesUserWantToBeSignedIn(Context context) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        return sp.getBoolean(Globals.KEY_MY_DOES_USER_WANT_TO_BE_SIGNED_IN, false);
    }

    static void setDoesUserWantToBeSignedIn(Context context, boolean value) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        sp.edit().putBoolean(Globals.KEY_MY_DOES_USER_WANT_TO_BE_SIGNED_IN, value).apply();
    }

    // ── Tamper detection ──────────────────────────────────────────────────────
    // Detects naive single-key edits: all three copies of each value must agree.

    public boolean isSharedPreferencesTamperedWith(Context context) {
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);

        boolean ok = allThreeEqual(getSecureOfflineRating(sp, 1),           getSecureOfflineRating(sp, 2),           getSecureOfflineRating(sp, 3))
                  && allThreeEqual(getSecureOfflineWins(sp, 1),             getSecureOfflineWins(sp, 2),             getSecureOfflineWins(sp, 3))
                  && allThreeEqual(getSecureOfflineLosses(sp, 1),           getSecureOfflineLosses(sp, 2),           getSecureOfflineLosses(sp, 3))
                  && allThreeEqual(getSecureOfflineDraws(sp, 1),            getSecureOfflineDraws(sp, 2),            getSecureOfflineDraws(sp, 3))
                  && allThreeEqual(getSecureOfflineNumConsecutiveWins(sp,1), getSecureOfflineNumConsecutiveWins(sp,2), getSecureOfflineNumConsecutiveWins(sp,3))
                  && allThreeEqual(getSecureOnlineRating(sp, 1),            getSecureOnlineRating(sp, 2),            getSecureOnlineRating(sp, 3))
                  && allThreeEqual(getSecureOnlineWins(sp, 1),              getSecureOnlineWins(sp, 2),              getSecureOnlineWins(sp, 3))
                  && allThreeEqual(getSecureOnlineLosses(sp, 1),            getSecureOnlineLosses(sp, 2),            getSecureOnlineLosses(sp, 3))
                  && allThreeEqual(getSecureOnlineDraws(sp, 1),             getSecureOnlineDraws(sp, 2),             getSecureOnlineDraws(sp, 3))
                  && allThreeEqual(getSecureOnlineNumConsecutiveWins(sp,1),  getSecureOnlineNumConsecutiveWins(sp,2),  getSecureOnlineNumConsecutiveWins(sp,3))
                  && allThreeEqual(getSecureCoinWinnings(sp, 1),            getSecureCoinWinnings(sp, 2),            getSecureCoinWinnings(sp, 3))
                  && allThreeEqual(getSecureCoinsInTheBank(sp, 1),          getSecureCoinsInTheBank(sp, 2),          getSecureCoinsInTheBank(sp, 3))
                  && allThreeEqual(getSecureIsAdsEnabled(sp, 1),            getSecureIsAdsEnabled(sp, 2),            getSecureIsAdsEnabled(sp, 3))
                  && allThreeEqual(getSecureHasUserDepositedCoinsFeeForOnlinePlay(sp,1), getSecureHasUserDepositedCoinsFeeForOnlinePlay(sp,2), getSecureHasUserDepositedCoinsFeeForOnlinePlay(sp,3));

        if (!ok) {
            if (Globals.isEnabledLogs) Globals.postCallFlowLogErrorMsg("SharedPreferencesDB: tamper detected, resetting");
            resetEverythingForTampering(context, sp);
            update(context);
        }
        return !ok;
    }

    private static boolean allThreeEqual(int a, int b, int c) {
        return a == b && b == c;
    }

    private void resetEverythingForTampering(Context context, SharedPreferences sp) {
        writeSecureCoins(sp, Globals.COINS_IN_THE_BANK_DEFAULT, Globals.COIN_WINNINGS_DEFAULT);
        writeSecureAdsEnabled(context, true);
        writeSecureUserHasDepositedCoinsFeeForOnlinePlay(context);
        updateStatsSecure(sp, false, Globals.PLAYER_RATING_DEFAULT, 0, 0, 0, 0);
        updateStatsSecure(sp, true,  Globals.PLAYER_RATING_DEFAULT, 0, 0, 0, 0);
    }

    public void getLog(Context context) {
        if (!Globals.isEnabledLogs) return;
        SharedPreferences sp = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
        Globals.postCallFlowLogWarningMsg("SharedPreferencesDB.getLog()");
        for (Map.Entry<String, ?> entry : sp.getAll().entrySet()) {
            Globals.postCallFlowLogWarningMsg("  (" + entry.getKey() + ": " + entry.getValue() + ")");
        }
    }
}
