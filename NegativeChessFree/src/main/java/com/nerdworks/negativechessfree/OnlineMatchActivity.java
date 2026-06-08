package com.nerdworks.negativechessfree;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import appinventor.ai_ketanh.NegativeChessFree.R;

public class OnlineMatchActivity extends Activity {

    private static final int[] WAGER_OPTIONS = {100, 500, 1000};

    private TextView textStatus;
    private Button btnWager100, btnWager500, btnWager1000, btnCancel;

    private SharedPreferencesDB myLocalDB;
    private FirebaseManager firebase;
    private boolean isSearching = false;
    private int selectedWager = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_online_match);

        myLocalDB = new SharedPreferencesDB(this);
        firebase = FirebaseManager.getInstance();

        textStatus = findViewById(R.id.text_online_status);
        btnWager100 = findViewById(R.id.btn_wager_100);
        btnWager500 = findViewById(R.id.btn_wager_500);
        btnWager1000 = findViewById(R.id.btn_wager_1000);
        btnCancel = findViewById(R.id.btn_cancel_search);

        btnWager100.setOnClickListener(v -> startSearch(100));
        btnWager500.setOnClickListener(v -> startSearch(500));
        btnWager1000.setOnClickListener(v -> startSearch(1000));
        btnCancel.setOnClickListener(v -> cancelSearch());

        btnCancel.setVisibility(View.GONE);

        firebase.signInAnonymously(
                () -> textStatus.setText("Ready to play! Choose a wager:"),
                () -> {
                    textStatus.setText("Connection error. Check your internet and try again.");
                    disableWagerButtons();
                }
        );
    }

    private void startSearch(int wager) {
        SharedPreferences prefs = getSharedPreferences(Globals.SHAREDPREF_GENERAL, MODE_PRIVATE);
        int coins = myLocalDB.getSecureCoinsInTheBank(prefs, 1)
                + myLocalDB.getSecureCoinWinnings(prefs, 1);

        if (coins < wager) {
            Toast.makeText(this, "Not enough coins! You need " + wager + " coins.", Toast.LENGTH_LONG).show();
            return;
        }

        selectedWager = wager;
        isSearching = true;
        setSearchingUi(true);

        VirtualPlayer me = new VirtualPlayer(this, myLocalDB);
        String nickname = me.playerNickName != null ? me.playerNickName : "Player";
        int rating = me.playerOnlineRating;

        firebase.findOrCreateMatch(nickname, rating, wager, new FirebaseManager.MatchFoundListener() {
            @Override
            public void onMatchFound(String gameId, boolean isHost, String opponentNickname, int opponentRating, int wager) {
                runOnUiThread(() -> launchGame(gameId, isHost, opponentNickname, opponentRating, wager));
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    isSearching = false;
                    setSearchingUi(false);
                    Toast.makeText(OnlineMatchActivity.this, "Error: " + message, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void launchGame(String gameId, boolean isHost, String opponentNickname, int opponentRating, int wager) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(Globals.GAME_TYPE, Globals.GAME_TYPE_ONLINE_1ON1);
        intent.putExtra(Globals.EXTRA_GAME_ID, gameId);
        intent.putExtra(Globals.EXTRA_IS_HOST, isHost);
        intent.putExtra(Globals.EXTRA_OPPONENT_NICKNAME, opponentNickname);
        intent.putExtra(Globals.EXTRA_OPPONENT_RATING, opponentRating);
        intent.putExtra(Globals.EXTRA_WAGER, wager);
        startActivity(intent);
        finish();
    }

    private void cancelSearch() {
        if (isSearching) {
            firebase.cancelSearch();
            isSearching = false;
            setSearchingUi(false);
        }
    }

    private void setSearchingUi(boolean searching) {
        if (searching) {
            textStatus.setText("Searching for opponent with " + selectedWager + " coin wager...");
            btnCancel.setVisibility(View.VISIBLE);
            disableWagerButtons();
        } else {
            textStatus.setText("Ready to play! Choose a wager:");
            btnCancel.setVisibility(View.GONE);
            enableWagerButtons();
        }
    }

    private void disableWagerButtons() {
        btnWager100.setEnabled(false);
        btnWager500.setEnabled(false);
        btnWager1000.setEnabled(false);
    }

    private void enableWagerButtons() {
        btnWager100.setEnabled(true);
        btnWager500.setEnabled(true);
        btnWager1000.setEnabled(true);
    }

    @Override
    public void onBackPressed() {
        if (isSearching) {
            new AlertDialog.Builder(this)
                    .setMessage("Cancel matchmaking?")
                    .setPositiveButton("Yes", (d, w) -> { cancelSearch(); finish(); })
                    .setNegativeButton("No", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isSearching) firebase.cancelSearch();
    }
}
