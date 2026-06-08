package com.nerdworks.negativechessfree;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseManager {

    public interface MatchFoundListener {
        void onMatchFound(String gameId, boolean isHost, String opponentNickname, int opponentRating, int wager);
        void onError(String message);
    }

    public interface MoveListener {
        void onMoveReceived(byte pickSqIdx, byte placeSqIdx);
        /** winnerId=null → draw, winnerId=myId → I won, winnerId=opponentId → I lost */
        void onRemoteGameOver(String winnerId);
    }

    private static FirebaseManager instance;
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    private String currentLobbyId;
    private ListenerRegistration lobbyListener;
    private ListenerRegistration gameListener;
    private int localMoveCount;

    private FirebaseManager() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public static FirebaseManager getInstance() {
        if (instance == null) instance = new FirebaseManager();
        return instance;
    }

    public void signInAnonymously(Runnable onSuccess, Runnable onFailure) {
        FirebaseUser current = auth.getCurrentUser();
        if (current != null) {
            onSuccess.run();
            return;
        }
        auth.signInAnonymously()
                .addOnSuccessListener(result -> onSuccess.run())
                .addOnFailureListener(e -> onFailure.run());
    }

    public String getUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public void findOrCreateMatch(String nickname, int rating, int wager, MatchFoundListener listener) {
        String myId = getUserId();
        if (myId == null) {
            listener.onError("Not signed in");
            return;
        }

        // Search for an open lobby entry
        db.collection("lobby")
                .whereEqualTo("status", "waiting")
                .whereEqualTo("wager", wager)
                .limit(1)
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (!snapshots.isEmpty()) {
                        DocumentSnapshot doc = snapshots.getDocuments().get(0);
                        String hostId = doc.getString("hostId");
                        if (myId.equals(hostId)) {
                            // Found our own lobby — still waiting
                            return;
                        }
                        joinExistingLobby(doc.getId(), doc, myId, nickname, rating, wager, listener);
                    } else {
                        createLobbyEntry(myId, nickname, rating, wager, listener);
                    }
                })
                .addOnFailureListener(e -> listener.onError("Lobby search failed: " + e.getMessage()));
    }

    private void createLobbyEntry(String myId, String nickname, int rating, int wager, MatchFoundListener listener) {
        Map<String, Object> lobbyData = new HashMap<>();
        lobbyData.put("hostId", myId);
        lobbyData.put("hostNickname", nickname);
        lobbyData.put("hostRating", rating);
        lobbyData.put("wager", wager);
        lobbyData.put("status", "waiting");
        lobbyData.put("createdAt", FieldValue.serverTimestamp());

        db.collection("lobby")
                .add(lobbyData)
                .addOnSuccessListener(ref -> {
                    currentLobbyId = ref.getId();
                    listenForGuestJoin(ref.getId(), myId, nickname, rating, wager, listener);
                })
                .addOnFailureListener(e -> listener.onError("Could not create lobby: " + e.getMessage()));
    }

    private void listenForGuestJoin(String lobbyId, String myId, String myNickname, int myRating, int wager, MatchFoundListener listener) {
        lobbyListener = db.collection("lobby").document(lobbyId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) return;
                    String status = snapshot.getString("status");
                    if ("joined".equals(status)) {
                        String gameId = snapshot.getString("gameId");
                        String guestNickname = snapshot.getString("guestNickname");
                        int guestRating = safeInt(snapshot, "guestRating");
                        cancelLobbyListener();
                        listener.onMatchFound(gameId, true, guestNickname, guestRating, wager);
                    }
                });
    }

    private void joinExistingLobby(String lobbyId, DocumentSnapshot doc, String myId, String myNickname, int myRating, int wager, MatchFoundListener listener) {
        String hostId = doc.getString("hostId");
        String hostNickname = doc.getString("hostNickname");
        int hostRating = safeInt(doc, "hostRating");

        // Create the game document first
        Map<String, Object> gameData = new HashMap<>();
        gameData.put("hostId", hostId);
        gameData.put("guestId", myId);
        gameData.put("hostNickname", hostNickname);
        gameData.put("guestNickname", myNickname);
        gameData.put("hostRating", hostRating);
        gameData.put("guestRating", myRating);
        gameData.put("wager", wager);
        gameData.put("status", "active");
        gameData.put("winnerId", null);
        gameData.put("moves", new ArrayList<>());
        gameData.put("currentTurnPlayerId", hostId);
        gameData.put("createdAt", FieldValue.serverTimestamp());

        db.collection("games")
                .add(gameData)
                .addOnSuccessListener(gameRef -> {
                    // Update lobby to "joined" so host gets notified
                    Map<String, Object> update = new HashMap<>();
                    update.put("status", "joined");
                    update.put("gameId", gameRef.getId());
                    update.put("guestNickname", myNickname);
                    update.put("guestRating", myRating);
                    db.collection("lobby").document(lobbyId).update(update);

                    listener.onMatchFound(gameRef.getId(), false, hostNickname, hostRating, wager);
                })
                .addOnFailureListener(e -> listener.onError("Could not create game: " + e.getMessage()));
    }

    public void cancelSearch() {
        cancelLobbyListener();
        if (currentLobbyId != null) {
            db.collection("lobby").document(currentLobbyId).delete();
            currentLobbyId = null;
        }
    }

    public void sendMove(String gameId, String myId, byte pickSqIdx, byte placeSqIdx, String opponentId) {
        Map<String, Object> move = new HashMap<>();
        move.put("pick", (int) pickSqIdx);
        move.put("place", (int) placeSqIdx);
        move.put("playerId", myId);

        Map<String, Object> update = new HashMap<>();
        update.put("moves", FieldValue.arrayUnion(move));
        update.put("currentTurnPlayerId", opponentId);

        db.collection("games").document(gameId).update(update);
    }

    public void listenForMoves(String gameId, String myId, int initialMoveCount, MoveListener listener) {
        localMoveCount = initialMoveCount;
        gameListener = db.collection("games").document(gameId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null || !snapshot.exists()) return;
                    String status = snapshot.getString("status");
                    if ("abandoned".equals(status) || "completed".equals(status)) {
                        listener.onRemoteGameOver(snapshot.getString("winnerId"));
                        return;
                    }
                    List<Map<String, Object>> moves = (List<Map<String, Object>>) snapshot.get("moves");
                    if (moves == null || moves.size() <= localMoveCount) return;
                    // Process any new moves that are from the opponent
                    while (localMoveCount < moves.size()) {
                        Map<String, Object> move = moves.get(localMoveCount);
                        String playerId = (String) move.get("playerId");
                        localMoveCount++;
                        if (!myId.equals(playerId)) {
                            // This is the opponent's move
                            byte pick = ((Long) move.get("pick")).byteValue();
                            byte place = ((Long) move.get("place")).byteValue();
                            listener.onMoveReceived(pick, place);
                        }
                    }
                });
    }

    public void updateGameStatus(String gameId, String status, String winnerId) {
        Map<String, Object> update = new HashMap<>();
        update.put("status", status);
        update.put("winnerId", winnerId);
        db.collection("games").document(gameId).update(update);
    }

    public void cancelGameListener() {
        if (gameListener != null) {
            gameListener.remove();
            gameListener = null;
        }
    }

    private void cancelLobbyListener() {
        if (lobbyListener != null) {
            lobbyListener.remove();
            lobbyListener = null;
        }
    }

    private int safeInt(DocumentSnapshot doc, String field) {
        Long val = doc.getLong(field);
        return val != null ? val.intValue() : 0;
    }
}
