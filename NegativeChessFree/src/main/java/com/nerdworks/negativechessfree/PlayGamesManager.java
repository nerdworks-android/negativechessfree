package com.nerdworks.negativechessfree;

import android.app.Activity;
import android.content.SharedPreferences;

import com.google.android.gms.games.LeaderboardsClient;
import com.google.android.gms.games.PlayGames;
import com.google.android.gms.games.leaderboard.LeaderboardVariant;

public class PlayGamesManager {

    public interface StringCallback {
        void onResult(String value);
    }

    public interface BooleanCallback {
        void onResult(boolean value);
    }

    public interface LongCallback {
        void onResult(long value);
    }

    private static PlayGamesManager instance;

    private PlayGamesManager() {}

    public static PlayGamesManager getInstance() {
        if (instance == null) instance = new PlayGamesManager();
        return instance;
    }

    public void isSignedIn(Activity activity, BooleanCallback callback) {
        PlayGames.getGamesSignInClient(activity).isAuthenticated()
                .addOnCompleteListener(task ->
                        callback.onResult(task.isSuccessful() && task.getResult().isAuthenticated()));
    }

    public void signIn(Activity activity, Runnable onSuccess, Runnable onFailure) {
        PlayGames.getGamesSignInClient(activity).signIn()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().isAuthenticated()) {
                        cachePlayerName(activity, null);
                        onSuccess.run();
                    } else {
                        onFailure.run();
                    }
                });
    }

    public void getPlayerName(Activity activity, StringCallback callback) {
        PlayGames.getPlayersClient(activity).getCurrentPlayer()
                .addOnSuccessListener(player -> {
                    cachePlayerName(activity, player.getDisplayName());
                    callback.onResult(player.getDisplayName());
                })
                .addOnFailureListener(e -> callback.onResult(null));
    }

    /** Store the Play Games display name as the app nickname so offline code also sees it. */
    private void cachePlayerName(Activity activity, String name) {
        if (name == null) {
            // Fetch and cache
            PlayGames.getPlayersClient(activity).getCurrentPlayer()
                    .addOnSuccessListener(player -> writeNickname(activity, player.getDisplayName()));
            return;
        }
        writeNickname(activity, name);
    }

    private void writeNickname(Activity activity, String name) {
        SharedPreferences prefs = activity.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Activity.MODE_PRIVATE);
        prefs.edit().putString(Globals.KEY_PLAYER_NICKNAME, name).apply();
    }

    public void showAchievements(Activity activity) {
        PlayGames.getAchievementsClient(activity).getAchievementsIntent()
                .addOnSuccessListener(intent -> activity.startActivityForResult(intent, 9002));
    }

    public void showLeaderboards(Activity activity) {
        PlayGames.getLeaderboardsClient(activity).getAllLeaderboardsIntent()
                .addOnSuccessListener(intent -> activity.startActivityForResult(intent, 9003));
    }

    public void submitScore(Activity activity, String leaderboardId, long score) {
        isSignedIn(activity, signedIn -> {
            if (signedIn) PlayGames.getLeaderboardsClient(activity).submitScore(leaderboardId, score);
        });
    }

    public void unlockAchievement(Activity activity, String achievementId) {
        isSignedIn(activity, signedIn -> {
            if (signedIn) PlayGames.getAchievementsClient(activity).unlock(achievementId);
        });
    }

    public void incrementAchievement(Activity activity, String achievementId, int steps) {
        isSignedIn(activity, signedIn -> {
            if (signedIn) PlayGames.getAchievementsClient(activity).increment(achievementId, steps);
        });
    }

    /** Calls back with the player's current rank on the given leaderboard, or -1 if unavailable. */
    public void getLeaderboardRank(Activity activity, String leaderboardId, LongCallback callback) {
        isSignedIn(activity, signedIn -> {
            if (!signedIn) { callback.onResult(-1); return; }
            PlayGames.getLeaderboardsClient(activity)
                    .loadCurrentPlayerLeaderboardScore(leaderboardId,
                            LeaderboardVariant.TIME_SPAN_ALL_TIME,
                            LeaderboardVariant.COLLECTION_PUBLIC)
                    .addOnSuccessListener(score ->
                            callback.onResult(score != null && score.get() != null ? score.get().getRank() : -1))
                    .addOnFailureListener(e -> callback.onResult(-1));
        });
    }
}
