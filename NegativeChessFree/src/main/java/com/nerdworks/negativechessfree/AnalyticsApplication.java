package com.nerdworks.negativechessfree;

import android.app.Application;
import android.content.SharedPreferences;
import com.google.android.gms.games.PlayGamesSdk;
import com.google.firebase.analytics.FirebaseAnalytics;
import java.util.Random;

public class AnalyticsApplication extends Application {

    private static final String[] ADJECTIVES = {
        "Swift", "Crafty", "Bold", "Silent", "Rogue", "Mighty", "Nimble", "Sneaky",
        "Fierce", "Clever", "Sly", "Brave", "Daring", "Wily", "Cunning", "Sleek"
    };
    private static final String[] NOUNS = {
        "Knight", "Rook", "Bishop", "Pawn", "King", "Queen",
        "Gambit", "Blitz", "Tactician", "Endgame", "Zephyr", "Phantom"
    };

    private FirebaseAnalytics mFirebaseAnalytics;

    @Override
    public void onCreate() {
        super.onCreate();
        PlayGamesSdk.initialize(this);
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        ensureGuestNickname();
    }

    private void ensureGuestNickname() {
        SharedPreferences prefs = getSharedPreferences(Globals.SHAREDPREF_GENERAL, MODE_PRIVATE);
        String current = prefs.getString(Globals.KEY_PLAYER_NICKNAME, Globals.PLAYER_NICKNAME_DEFAULT);
        if (Globals.PLAYER_NICKNAME_DEFAULT.equals(current)) {
            Random rng = new Random();
            String name = ADJECTIVES[rng.nextInt(ADJECTIVES.length)]
                    + NOUNS[rng.nextInt(NOUNS.length)]
                    + (100 + rng.nextInt(900)); // e.g. "CraftyKnight472"
            prefs.edit().putString(Globals.KEY_PLAYER_NICKNAME, name).apply();
        }
    }

    public FirebaseAnalytics getAnalytics() {
        return mFirebaseAnalytics;
    }
}
