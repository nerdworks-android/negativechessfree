package com.nerdworks.negativechessfree;

import com.nerdworks.negativechessfree.BuildConfig;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.ActivityManager.MemoryInfo;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.provider.Settings;
import androidx.core.app.NavUtils;
import android.text.Html;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.GoogleApiAvailability;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import com.nerdworks.negativechessfree.R;

/** This is the core of the application, all game activity originates from here */
//@SuppressWarnings("unused")
public class GameActivity extends Activity {
    public static final String TAG = "DrawingActivity";

	// The following fields control which layouts appear on the screen
	private final int SCREEN_NONE=0;
	private final int SCREEN_WAIT=1;
	private final int SCREEN_TOURNAMENT_VIEW_2PLAYER=2;
	private final int SCREEN_TOURNAMENT_VIEW_8PLAYER=3;
	private final int SCREEN_GAME=4;
	private final int SCREEN_RESULT=5;
	static int ANIMATION_SPEED_SLOW = 1;

	private int idGeneralTask=0;
	private int iterGeneralTask=0;

	final int TASK_WAIT_FOR_ONLINE_HANDSHAKE = 10;
	final int TASK_LEAVE_ROOM = 11;
	final int TASK_LOOKING_FOR_USER_TO_JOIN_ROOM = 12;
	final int TASK_LEAVE_ROOM_AND_FINISH = 13;

	int idDialogInterfaceGeneral = 0;
	final int ID_DIALOG_INTERFACE_HANDSHAKE_FAILED = 1;
	final int ID_DIALOG_INTERFACE_BACK_PRESSED = 2;
	final int ID_DIALOG_INTERFACE_ERROR_ONLINE_GAME_CREATION = 3;
	final int ID_DIALOG_INTERFACE_INVITATION_REMOVED = 4;

	private int delayBeforePlacingPiece;

    int screenMode=SCREEN_NONE;
	int buttonIdPlayAgain;
	
    // For our intents
    private static final int RC_SIGN_IN = 9001;
    final static int RC_SELECT_PLAYERS = 10000;
    final static int RC_LOOK_AT_MATCHES = 10001;

    int countBackPressed=0;
    
	final int myTimerPlayClock = 33;
    final int myTimerAnimatorClock = 10;
    final int myTimerAnimationDone = 10;
    final int myTimerGeneralTask = 50;
    final int myTimerTournamentCreator = 100;
    final int myTimerTournamentHandler = 100;
    final int myTimerEndGameHandler = 50; /*allow 50 msec seconds before exiting game end*/
    final int myTimerTournamentMatchStarter = 80;
    final int myTimerCountdownClock = 1000; //msec

	DialogInterface.OnClickListener dialogClickListenerGeneralTask;
	private boolean isReceivedHandshakeMessage = false;
	private boolean isPeerConnectionAttemptedOnce = false;
	private boolean isPeerConnectionAttemptedTwice = false;
	private boolean isPeerJoinedForRequestedVariant = false;
	private boolean isPeerJoinedForUniversalVariant = false;
	private boolean isChatEnabledForOnlineOpponent = false;
	private boolean isReadyToSendTerminalPingRequest = false;

	private boolean isPlayerLostConnection = false;

	private boolean hasOnlineBotSentGoodLuckMessage = false;
	private boolean hasOnlineBotSentYoureGoodMessage = false;
	private boolean isPendingThanksReply = false;
	private boolean isPendingGoodGameReply = false;

	private boolean wasAdShowAttempted=false;

	private int numWrongTouches = 0;
	private int numWrongPickInKillMode = 0;
	private boolean doesUserNeedKillModePieceSelectionWarnings = false;

	//Chat message drawer
	String[] chatMessages;
	String[] chatMessages_v2;

	private static ChessBoardView board;
	private TimerView viewTimerCountdown;
	public NumberFormat nf = NumberFormat.getInstance();
	Handler myRunnableHandler = new Handler();
	static Runnable timerTaskCountdown;
	static Runnable timerTaskPlay;
	static Runnable timerTaskAIMove;
	static Runnable threadTaskAI;
	static Runnable threadTaskBot;
	static Runnable threadTaskStartGame;
	static Runnable timerTaskAnimator;
	static Runnable timerTaskOfflineTournamentCreator;
    static Runnable timerTaskEndTournamentHandler;
    static Runnable timerTaskEndGameAnimator;
	static Runnable timerTaskOfflineTournamentHandler;
	static Runnable timerTaskOfflineMatchStarter;
	static Runnable timerTaskOnlineTournamentCreator;
	static Runnable timerTaskOnlineTournamentHandler;
	static Runnable timerTaskGeneral;
	static Runnable timerTaskWaitingForMovePingResponse;
	static Thread myThreadTaskAIMove;
	static Thread myThreadTaskBotMove;
	private double startTime;
	private double lastMsgTime;
	private double curTime;
	Random r = new Random();
	
	int counter=0;

	byte gameType;
	int matchState = States.MATCH_STATE_NOT_STARTED;
    // This is the current match data after being unpersisted.
    // Do not retain references to match data once you have
    // taken an action on the match, such as takeTurn()
    public OnlineGameMessage myOnlineGameMessage;
    public OnlineGameMessage inboxTurnData;
    public boolean isDoingTurn = false;

	String myRoomId = null;
	String myParticipantId = null;
	// Message buffer for sending messages
	byte[] mMsgBuf = new byte[2];

	Tournament myTournament;
	VirtualPlayerDatabase virtualPlayerDatabase;
	VirtualPlayer virtualOpponent=new VirtualPlayer();
	VirtualPlayer virtualMe=new VirtualPlayer();
	VirtualPlayer VirtualMeBefore;
	Score scoreObj;
	SharedPreferencesDB myLocalDB;

	private static final int HINT_COST = 200;
	private View hintButton;
	private volatile boolean isHintSearchRunning = false;
	private boolean isSimulationMode = false;
	private android.widget.TextView simButton;
	static Runnable threadTaskSimPlayer2;

	Game myGame, myGameTemp1, myGameTemp2;
	private boolean hasAnimationStarted = false;
    private boolean hasEndGameAnimationStarted = false;
	private int pickXLoc, pickYLoc, placeXLoc, placeYLoc, curXLoc, curYLoc, curYTranslation;
	private int numAnimationSteps;
	private int iterAnimation;
	private boolean isAnimationDone;
    private boolean isEndGameAnimationDone;
	private boolean isWaitingForConnectionPingResponse=false;
	private boolean isReceivedConnectionPingResponse=true;
	private int numConnectionPingRequests = 0;
	private boolean isReceivedMovePingResponse=false;
	private int numAttemptsSendMoveData=0;
	private int numChecksMovePingResponse=0;
	private static int MIN_CHECK_BEFORE_RESENDING_PRE_MOVE_PING=50;
	private static int MAX_ATTEMPTS_SEND_PRE_MOVE_PING=3;
	static final int MAX_CONNECTION_PING_ATTEMPTS = 15;
	private boolean isOnlineGamingBotActive = false;
	private boolean hasOnlinePlayerRequestedPlayAgain = false;
	private boolean haveWeSentOnlinePlayerRequestToPlayAgain = false;

	private String mInvitationId;
	private String mInviterName;
	private boolean isGameForInvitation=false;

	// Firebase online match fields
	private FirebaseManager firebaseManager;
	private String firebaseGameId;
	private String firebaseOpponentId;
	private boolean firebaseIsHost;
	private int firebaseWager;
	private int firebaseTotalMoveCount = 0;
	private boolean firebaseGameEnded = false;

	private int movePacketId=0;

	private static TextView viewProgress;

    String extStorageDirectory;
    //private AlertDialog mAlertDialog;

	ConnectionDetector connectionDetector;
	GoogleApiAvailability googleApiAvailability;

	int fontSize12sp;
	int fontSize20sp;
	int fontSize24sp;
	int fontSize26sp;
	int fontSize28sp;
	int fontSize34sp;

	//@SuppressWarnings("unused")
	@SuppressLint("NewApi")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		/* Get the extras passed from calling intent*/
		Bundle extras = getIntent().getExtras();
		if (extras != null) {
			gameType = extras.getByte(Globals.GAME_TYPE);
			mInvitationId = extras.getString(Globals.INVITATION_ID);
			mInviterName = extras.getString(Globals.INVITER_NAME);
			firebaseGameId = extras.getString(Globals.EXTRA_GAME_ID);
			firebaseIsHost = extras.getBoolean(Globals.EXTRA_IS_HOST, false);
			firebaseWager = extras.getInt(Globals.EXTRA_WAGER, 0);
			if (extras.containsKey(Globals.EXTRA_OPPONENT_NICKNAME)) {
				// Opponent info stored for display — applied in onlineMatchCreator
				virtualOpponent.playerNickName = extras.getString(Globals.EXTRA_OPPONENT_NICKNAME);
				virtualOpponent.playerOnlineRating = extras.getInt(Globals.EXTRA_OPPONENT_RATING, 0);
			}
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("GameActivity.onCreate(), extras: gameType="+gameType+", mInvitationId="+mInvitationId+", mInviterName="+mInviterName);
			}
		}
		else {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogErrorMsg("GameActivity.onCreate(), extras=null");
			}
		}

		connectionDetector = new ConnectionDetector(this);
		googleApiAvailability = GoogleApiAvailability.getInstance();

		Display display = getWindowManager().getDefaultDisplay();
		Point size = new Point();
		display.getSize(size);
		int screenWidth = size.x;
		int screenHeight = size.y;
		float screenDensity = getResources().getDisplayMetrics().density;
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onCreate()::ScreenDimensions::Width:" + screenWidth + ",Height:" + screenHeight + ", screenDensity = " + screenDensity);
		}
		updateViewSizes(screenWidth, screenHeight);

        extStorageDirectory = Environment.getExternalStorageDirectory().toString();


		initView();


		setNavigationViewOptions();

        setLayoutTransition(SCREEN_WAIT);
        /*Initialize the score*/

        myLocalDB = new SharedPreferencesDB(this);
		if (myLocalDB.virtualMe.playerName.compareTo(Globals.onlineGamingBotName) == 0
				|| myLocalDB.virtualMe.playerName.compareTo(Globals.onlineGamingBotName2) == 0) {
			isOnlineGamingBotActive = true;
		}
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onCreate, playerName = "+myLocalDB.virtualMe.playerName);
			Globals.postCallFlowLogMsg("GameActivity.onCreate, isBotActive = " + isOnlineGamingBotActive);
		}

		retrieveGamePlayOptions();
        createTimerTaskHandlers(); /* call function that creates all timers like count-down timer and play timer etc */
		createDialogInterfaceGeneral();
		createChatMessagesList();
        disableAllTimers();


		/* At this point, if opponent is AI, then just start the game
		* If it's going to be a real time game with live opponent, then the game will start
		* after google api connection has been initiated in onStart */

		if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_PRACTICE ) {
			Tournament.MAX_TOURNAMENT_ENTRIES=2;
			myRunnableHandler.postDelayed(timerTaskOfflineTournamentCreator, myTimerGeneralTask);
		}
		else if (gameType==Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
			Tournament.MAX_TOURNAMENT_ENTRIES=8;
			myRunnableHandler.postDelayed(timerTaskOfflineTournamentCreator, myTimerGeneralTask);
		}
		else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1) {
			Tournament.MAX_TOURNAMENT_ENTRIES=2;
			myRunnableHandler.postDelayed(timerTaskOfflineTournamentCreator, myTimerGeneralTask);
		}


		SharedPreferences sharedPreferences = this.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
		if (myLocalDB.getSecureOfflineWins(sharedPreferences,1) + myLocalDB.getSecureOnlineWins(sharedPreferences,1) < 3) {
			doesUserNeedKillModePieceSelectionWarnings = true; // If user hasn't won many games, we will keep throwing kill mode piece selection warnings
		}
		//SharedPreferences.Editor sharedPreferencesEditor = sharedPreferences.edit();
		//sharedPreferencesEditor.putLong(Globals.KEY_OFFLINE_RATING_1, 3500);
		//sharedPreferencesEditor.putLong(Globals.KEY_OFFLINE_RATING_2, 3500);
		//sharedPreferencesEditor.putLong(Globals.KEY_OFFLINE_RATING_3, 3500);
		//sharedPreferencesEditor.apply();


		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.OnCreate() End\n");
		}

	}

	private void initView() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogWarningMsg("GameActivity.initView()");
		}

		setContentView(R.layout.activity_game);

		viewProgress = (TextView) findViewById(R.id.progressTextView);
		buttonIdPlayAgain = R.id.gameButton3;

		Typeface font = Typeface.createFromAsset(getAssets(), "hwygcond.ttf");
		((TextView) findViewById(R.id.view_winner)).setTypeface(font);
		viewProgress.setTypeface(font);
		((TextView)  findViewById(R.id.view_info_player1)).setTypeface(font);
		((TextView)  findViewById(R.id.view_info_player2)).setTypeface(font);
		((TextView)  findViewById(R.id.view_stats_update)).setTypeface(font);
		((TextView) findViewById(R.id.tourn8_message)).setTypeface(font);
		((TextView) findViewById(R.id.tourn8_title)).setTypeface(font);
		((TextView) findViewById(R.id.tourn8_message)).setGravity(View.TEXT_ALIGNMENT_CENTER);

		((TextView)  findViewById(R.id.view_info_player1)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize20sp);
		((TextView)  findViewById(R.id.view_info_player2)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize20sp);
		((TextView)  findViewById(R.id.view_stats_update)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize20sp);
		((TextView)  findViewById(R.id.tourn8_message)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize34sp);
		((TextView)  findViewById(R.id.tourn8_title)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize34sp);
		((TextView)  findViewById(R.id.view_winner)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize28sp);
		viewProgress.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize20sp);
		((TextView)  findViewById(R.id.tourn8_round1)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize12sp);
		((TextView)  findViewById(R.id.tourn8_round2)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize12sp);
		((TextView)  findViewById(R.id.tourn8_round3)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize12sp);
		((TextView)  findViewById(R.id.gameButton2)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize26sp);
		((TextView)  findViewById(R.id.gameButton1)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize26sp);
		((TextView)  findViewById(buttonIdPlayAgain)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize26sp);

		findViewById(buttonIdPlayAgain).setVisibility(View.GONE);
				/*Get the ChessBoardView type Object 'board'. This will hold the chessBoard*/
		initializeBoardTouchListener();
	}

	/**
	 This method will update all the variables that hold size information for view objects on main activity
	 */
	private void updateViewSizes(int w, int h) {

		double screenWidth = (double) w;
		double screenHeight = (double) h;

		double scale_factor = 1.0;

		fontSize12sp = (int) ((48.0 / 2392.0 * scale_factor * screenHeight));
		fontSize20sp = (int) ((80.0 / 2392.0 * scale_factor * screenHeight));
		fontSize24sp = (int) ((96.0 / 2392.0 * scale_factor * screenHeight));
		fontSize26sp = (int) ((104 / 2392.0 * scale_factor * screenHeight));
		fontSize28sp = (int) ((112.0 / 2392.0 * scale_factor * screenHeight));
		fontSize34sp = (int) ((136.0 / 2392.0 * scale_factor * screenHeight));

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("MainActivity.updateViewSizes, SIZE_TEST" +
							"\n SIZE_TEST, screenWidth = " + screenWidth +
							"\n SIZE_TEST, screenHeight = " + screenHeight +
							"\n SIZE_TEST, fontSize12sp = " + fontSize12sp +
							"\n SIZE_TEST, fontSize20sp = " + fontSize20sp +
							"\n SIZE_TEST, fontSize24sp = " + fontSize24sp +
							"\n SIZE_TEST, fontSize34sp = " + fontSize34sp
			);
		}

	}

	private void setNavigationViewOptions() {
		/*
		getWindow().getDecorView().setSystemUiVisibility(
				View.SYSTEM_UI_FLAG_LAYOUT_STABLE
						| View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
						| View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
						| View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
						| View.SYSTEM_UI_FLAG_FULLSCREEN
						| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);*/
	}

	private void createChatMessagesList() {
		chatMessages = new String[7];
		chatMessages[0] = getString(R.string.chat_message_01_good_luck);
		chatMessages[1] = getString(R.string.chat_message_02_take_it_easy_on_me);
		chatMessages[2] = getString(R.string.chat_message_03_nice_move);
		chatMessages[3] = getString(R.string.chat_message_04_you_are_good);
		chatMessages[4] = getString(R.string.chat_message_05_you_play_fast);
		chatMessages[5] = getString(R.string.chat_message_06_bad_luck);
		chatMessages[6] = getString(R.string.chat_message_07_well_played);
		//chatMessages[7] = getString(R.string.chat_message_08_great_game);
		//chatMessages[8] = getString(R.string.chat_message_09_ha_ha);

		if (!isOnlineGamingBotActive) {
			chatMessages_v2 = new String[10];
			chatMessages_v2[0] = getString(R.string.chat_message_v2_01_good_luck);
			chatMessages_v2[1] = getString(R.string.chat_message_v2_02_thanks);
			chatMessages_v2[2] = getString(R.string.chat_message_v2_03_oops);
			chatMessages_v2[3] = getString(R.string.chat_message_v2_04_nice_move);
			chatMessages_v2[4] = getString(R.string.chat_message_v2_05_good_game);
			chatMessages_v2[5] = getString(R.string.chat_message_v2_06_bad_luck);
			chatMessages_v2[6] = getString(R.string.chat_message_v2_07_well_played);
			chatMessages_v2[7] = getString(R.string.chat_message_v2_08_ha_ha);
			chatMessages_v2[8] = getString(R.string.chat_message_v2_09_draw_request);
			chatMessages_v2[9] = getString(R.string.chat_message_v2_10_youre_good);
		}
		else {
			chatMessages_v2 = new String[12];
			chatMessages_v2[0] = getString(R.string.chat_message_v2_01_good_luck);
			chatMessages_v2[1] = getString(R.string.chat_message_v2_02_thanks);
			chatMessages_v2[2] = getString(R.string.chat_message_v2_03_oops);
			chatMessages_v2[3] = getString(R.string.chat_message_v2_04_nice_move);
			chatMessages_v2[4] = getString(R.string.chat_message_v2_05_good_game);
			chatMessages_v2[5] = getString(R.string.chat_message_v2_06_bad_luck);
			chatMessages_v2[6] = getString(R.string.chat_message_v2_07_well_played);
			chatMessages_v2[7] = getString(R.string.chat_message_v2_08_ha_ha);
			chatMessages_v2[8] = getString(R.string.chat_message_v2_09_draw_request);
			chatMessages_v2[9] = getString(R.string.chat_message_v2_10_youre_good);
			chatMessages_v2[10] = getString(R.string.chat_message_v2_11_sorry_gotta_go);
			chatMessages_v2[11] = "Custom";
		}

	}

	private void sendChatMessage(int index) {
		// Online multiplayer not available
	}

	private void sendChatMessage(String chatMessage) {
		// Online multiplayer not available
	}

	private void sendChatMessageOnlineGamingBot(int index) {
		// Online multiplayer not available
	}

	/* This function is called to initialize the game objects and other view objects */
	public void initializeGame() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.initializeGame() Start\n");
		}

		myGame = new Game(this);
		board.setChessBoardGame(myGame); //Send the game object to the chessboardview class
		myGame.setChessBoardViewHandler(board); //Send the ChessBoardView object to the Game class
        myGame.isP1AI = isP1AI(gameType);

		myGame.countDownTimerMax = getCountDownTimerMax(virtualMe, virtualOpponent);
        if (myGame.countDownTimerMax < 10) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogWarningMsg("GameActivity.initializeGame()-myGame.countDownTimerMax=" + myGame.countDownTimerMax + "\n");
			}
        }

	}

    private void initializeBoardTouchListener() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.initializeBoardTouchListener");
		}

        /** Set the method that will respond to touch events on the canvas  */
        board = (ChessBoardView) findViewById(R.id.chess_board);
        hintButton = findViewById(R.id.hintButton);
        hintButton.setOnClickListener(v -> onHintButtonClicked());
        simButton = findViewById(R.id.simButton);
        simButton.setOnClickListener(v -> toggleSimulationMode());

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.initializeBoardTouchListener, board="+board);
		}

		board.setOnTouchListener(new OnTouchListener() {
			@Override
			public boolean onTouch(View v, MotionEvent event) {
				int action = event.getActionMasked();
				if (myGame.isGameOver) {
					return true;
				}

				if (myGame.whoseTurn != ChessPiece.PLAYER2) {
					if (curTime - lastMsgTime > 5000) {
						if (action == MotionEvent.ACTION_DOWN) {
							if (myLocalDB.isShowMoveWarningsInGame) {
								if (numWrongTouches > 2) {
									Toast.makeText(GameActivity.this, R.string.msg_not_your_turn, Toast.LENGTH_SHORT).show();
									lastMsgTime = System.currentTimeMillis();
									numWrongTouches = 0;
								} else {
									numWrongTouches++;
								}
							}
						}
					}
					return true;
				}
				if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP) {
					int prevGameState = myGame.gameState;
					myRunnableHandler.removeCallbacks(timerTaskPlay);
					//Globals.postCallFlowLogMsg("GameActivity.onTouch start (" + action + "), GameState " + myGame.getGameStateString() + "\n");
					board.viewTouchProcessor(event);
					//Globals.postCallFlowLogMsg("GameActivity.onTouch done (" + action + "), GameState " + myGame.getGameStateString() + "\n");
					myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);

					/*Let us check if user tried multiple times to pick a piece that cannot be moved in this round*/
					//First things first, is the square a valid piece for Player2
					if (action == MotionEvent.ACTION_DOWN) {
						int sqIdx = board.touchSqIdx - 1;
						byte pieceIdx = myGame.chessBoardSqPieceIdx.get(sqIdx);
						boolean isSqEmpty = myGame.isChessBoardSqEmpty.get(sqIdx);
						ChessPiece chessPiece = myGame.listOfChessPieces.get(pieceIdx);
						byte pieceType = chessPiece.pieceType;
						byte pieceOwner = chessPiece.pieceOwner;
						if ((!isSqEmpty && pieceOwner == ChessPiece.PLAYER2 &&
								!myGame.listLegalPick.contains(board.touchSqIdx) && myGame.isKillMode)
								||
								(isSqEmpty && myGame.gameState == Game.GAMESTATE_WAITPLACE
										&& !myGame.listLegalPlace.contains(board.touchSqIdx) && myGame.isKillMode)
								) { // Only take all this action if user is touching his valid pieces, since we really need to communicate rules
							// also take action if waiting to place, but user picks an empty square in kill mode
							numWrongPickInKillMode++;
							if (myLocalDB.isShowMoveWarningsInGame && numWrongPickInKillMode <= 3 && (curTime - lastMsgTime > 5000)) {
								lastMsgTime = System.currentTimeMillis();
								Toast.makeText(GameActivity.this, R.string.msg_capturing_is_compulsory, Toast.LENGTH_LONG).show();
							}
							board.isDrawLineForKillMove = true;
							board.invalidate();
						} else if (!isSqEmpty && pieceOwner == ChessPiece.PLAYER1 && myGame.gameState == Game.GAMESTATE_WAITHOLDPICK) { // If user touches opponent's piece
							if (myLocalDB.isShowMoveWarningsInGame && (curTime - lastMsgTime > 3000)) {
								lastMsgTime = System.currentTimeMillis();
								if (myGame.pieceColorP2 == Game.PIECE_COLOR_WHITE) {
									Toast.makeText(GameActivity.this, R.string.msg_you_can_only_move_white_pieces, Toast.LENGTH_LONG).show();
								} else {
									Toast.makeText(GameActivity.this, R.string.msg_you_can_only_move_black_pieces, Toast.LENGTH_LONG).show();
								}
							}
						}

						if (board.isDrawLineForKillMove) { // if we have drawn the line this time we want to execute moves on touch
							if (myGame.listLegalPick.size() == 1) { // if only one move is available
								board.pickSqIdx = myGame.listLegalPick.get(0);
								myGame.createListLegalPlace(board.pickSqIdx);
								if (myGame.listLegalPlace.size() == 1) { // if we pass this there is only one move available
									byte placeSqIdx = myGame.listLegalPlace.get(0);
									if (Globals.isEnabledLogs) {
										Globals.postCallFlowLogMsg("GameActivity.board.setOnTouchListener, touchSqIdx=" + board.touchSqIdx + ", pickSqIdx=" + board.pickSqIdx + ", placeSqIdx=" + board.placeSqIdx);
									}
									if (board.touchSqIdx == board.pickSqIdx || board.touchSqIdx == placeSqIdx) {
										if (Globals.isEnabledLogs) {
											Globals.postCallFlowLogMsg("GameActivity.board.setOnTouchListener, wtf");
										}
										board.placeSqIdx = placeSqIdx;
										board.touchSqIdx = board.placeSqIdx;
										myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE; // execute the move
									}
								}

							}


						}

						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogMsg("GameActivity.board.setOnTouchListener, touchSqIdx=" + board.touchSqIdx + ", isSqEmpty=" + isSqEmpty + ", pieceIdx=" + pieceIdx + ", pieceType=" + pieceType + ", pieceOwner=" + pieceOwner + ", numWrongPickInKillMode=" + numWrongPickInKillMode);
						}

						// Anti-shuffle: show message when user taps a blocked pick or destination
						byte tapped = board.touchSqIdx;
						if (prevGameState == Game.GAMESTATE_WAITPICK
								&& myGame.listLegalPickBlocked.contains(tapped)) {
							showAntiShuffleMessage(myGame.mapPickBlockReason.get(tapped & 0xFF));
						} else if (prevGameState == Game.GAMESTATE_WAITPLACE
								&& myGame.listLegalPlaceBlocked.contains(tapped)) {
							showAntiShuffleMessage(myGame.mapPlaceBlockReason.get(tapped & 0xFF));
						}
					}
				}
				return true;
			}
		});

		findViewById(R.id.view_info_player1).setOnTouchListener(new OnTouchListener() {
			@Override
			public boolean onTouch(View v, MotionEvent event) {
				int action = event.getActionMasked();
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.view_info_player1, touch listener, action=" + action);
				}
				boolean isOkToProceed = true;
				if (gameType != Globals.GAME_TYPE_ONLINE_1ON1 && gameType != Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
					return true;
				}
				if (!(action == MotionEvent.ACTION_DOWN)) {
					return true;
				}
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.view_info_player1, touch listener, valid action, isMyChatEnabled=" + myLocalDB.isEnableOnlineGamingChat + ", isChatEnabledForOnlineOpponent=" + isChatEnabledForOnlineOpponent);
				}
				if (!myLocalDB.isEnableOnlineGamingChat) {
					Toast toast = Toast.makeText(GameActivity.this, R.string.chat_throw_you_have_disabled_chat_in_settings, Toast.LENGTH_SHORT);
					toast.setGravity(Gravity.TOP, 0, 0);
					toast.show();
					isOkToProceed = false;
				} else if (!isChatEnabledForOnlineOpponent) {
					Toast toast = Toast.makeText(GameActivity.this, R.string.chat_throw_your_opponent_has_disabled_chat, Toast.LENGTH_SHORT);
					toast.setGravity(Gravity.TOP, 0, 0);
					toast.show();
					isOkToProceed = false;
				}

				if (!isOkToProceed) {
					return true;
				} else {
					if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
						// enable chat message picker
						DialogInterface.OnClickListener dialogClickListenerChatMessage = new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog, int which) {
								if (Globals.isEnabledLogs) {
									Globals.postCallFlowLogMsg("GameActivity.gameButtonOnClick, sending chat message with id=" + which);
								}
								if (isOnlineGamingBotActive) {
									sendChatMessageOnlineGamingBot(which);
								} else {
									sendChatMessage(which);
								}
							}
						};
						AlertDialog.Builder builder = new AlertDialog.Builder(GameActivity.this);
					/*builder.setTitle("Pick a chat message")
							.setItems(chatMessages.toArray(new String[chatMessages.size()]), dialogClickListenerChatMessage)
							.show();*/
						builder.setTitle("Chat Message")
								.setItems(chatMessages_v2, dialogClickListenerChatMessage)
								.show();
					}
				}
				return true;
			}
		});

    }

    public void restartGame() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.restartGame()");
		}
        disableAllTimers();
        board.allowReDraw = false;
        ((TimerView) findViewById(R.id.countdown_timer_view_player1)).setVisibility(View.VISIBLE);
        ((TimerView) findViewById(R.id.countdown_timer_view_player2)).setVisibility(View.VISIBLE);
        //((TextView) findViewById(R.id.view_winner)).setVisibility(View.INVISIBLE);

        initializeGame();
        if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_PRACTICE || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
            myGame.setPieceColorP2(myGame.pieceColorRandom);
        }
        else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
            myGame.setPieceColorP2(myTournament.myPieceColor);
        }
        else {
            Toast.makeText(GameActivity.this, "Undefined gameType("+gameType+")", Toast.LENGTH_LONG).show();
        }

        if (myGame.pieceColorP2 == Game.PIECE_COLOR_BLACK) {
            myGame.whoseTurn = ChessPiece.PLAYER2; /* If we have black pieces, then we start the game */
        }
        else {
            myGame.whoseTurn = ChessPiece.PLAYER1;
        }
        setCountdownTimerView(myGame.whoseTurn);
		myGame.initializePieceTypesAndLocations(Game.SCENARIO_BASIC_GAME);
		//myGame.initializePieceTypesAndLocations(Game.SCENARIO_TEST);
		/* Since we have figured out whose turn it is just now, need to create appropriate list legal pick */
        myGame.createListLegalPick();

		board.allowReDraw = true;
        board.isViewInitDone = false;
        board.isPieceResizeDone = false;
        board.invalidate();

	    /* START THE GAME HERE */
        startTime = System.currentTimeMillis();
		lastMsgTime = startTime-3000;
        myGame.gameState = Game.GAMESTATE_WAITPICK; // start the game in wait state for player

		//dismissSpinner();
		board.setVisibility(View.VISIBLE);

		board.invalidate();

		hasOnlineBotSentGoodLuckMessage=false;
		hasOnlineBotSentYoureGoodMessage=false;

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.restartGame, board="+board);
		}



	}

    private void setLayoutTransition(int newScreenMode) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.setLayoutTransition, from: " + getScreenModeString(screenMode) + ", to: " + getScreenModeString(newScreenMode));
		}
        for (int viewId : Arrays.asList(R.id.gameProgressLayout,R.id.tournamentLayout2Player,R.id.tournamentLayout8Player,R.id.gameLayout)) {
            View v = findViewById(viewId);
            v.setVisibility(View.GONE);
        }

        switch (newScreenMode) {
			case SCREEN_WAIT:
				findViewById(R.id.gameProgressLayout).setVisibility(View.VISIBLE);
				break;
			case SCREEN_TOURNAMENT_VIEW_2PLAYER:
				findViewById(R.id.tournamentLayout2Player).setVisibility(View.VISIBLE);
				break;
			case SCREEN_TOURNAMENT_VIEW_8PLAYER:
				findViewById(R.id.tournamentLayout8Player).setVisibility(View.VISIBLE);
                if (myTournament.isTournamentDone) {
                    ((TextView) findViewById(R.id.gameButton2)).setText(getString(R.string.finish));
                }
                else {
                    ((TextView) findViewById(R.id.gameButton2)).setText(getString(R.string.playNext));
                }
                ((TextView) findViewById(R.id.gameButton2)).setTypeface(Typeface.createFromAsset(getAssets(), "hwygcond.ttf"));
                ((TextView) findViewById(R.id.gameButton2)).setTextColor(Color.DKGRAY);
				break;
			case SCREEN_GAME:
				findViewById(R.id.gameLayout).setVisibility(View.VISIBLE);
                findViewById(R.id.view_winner).setVisibility(View.INVISIBLE);
				findViewById(R.id.gameButton1).setVisibility(View.INVISIBLE);
				findViewById(buttonIdPlayAgain).setVisibility(View.GONE);
				break;
			case SCREEN_RESULT:
				findViewById(R.id.tournamentLayout2Player).setVisibility(View.VISIBLE);
				break;
            case SCREEN_NONE:
                break;
			default:
				break;
		}
		screenMode = newScreenMode;

	}


	private int getCountDownTimerMax(VirtualPlayer virtualMe, VirtualPlayer virtualOpponent) {
		double countDownTimerMax;
		if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
			countDownTimerMax = Globals.GAME_TIMER_MIN + ((double) (Globals.GAME_TIMER_MAX-Globals.GAME_TIMER_MIN))*
					(Math.pow(((double)(Globals.NUM_LEVELS_OF_PLAY - virtualMe.playerLevel))/((double)(Globals.NUM_LEVELS_OF_PLAY - 1)),2.0));
		}
		else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
			int roomVariantMy = ScoreManager.getRoomVariant(virtualMe.playerOnlineRating);
			int roomVariantOpponent = ScoreManager.getRoomVariant(virtualOpponent.playerOnlineRating);
			int roomVariantMax = Math.max(roomVariantMy,roomVariantOpponent);

			switch(roomVariantMax) {
				case 1:
					countDownTimerMax = 30;
					break;
				case 2:
					countDownTimerMax = 24;
					break;
				case 3:
					countDownTimerMax = 18;
					break;
				case 4:
					countDownTimerMax = 15;
					break;
				case 5:
					countDownTimerMax = 12;
					break;
				case 6:
					countDownTimerMax = 10;
					break;
				default:
					countDownTimerMax = 20;
					break;
			}
		}
		else if (gameType == Globals.GAME_TYPE_PRACTICE || gameType == Globals.GAME_TYPE_TUTORIAL) {
			countDownTimerMax = 240; /*4 minutes countdown timer*/
		}
		else {
			countDownTimerMax = 20; //for default games, unused condition for now 10/9/2015
		}
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.getCountDownTimerMax()|playerLevel="+virtualMe.playerLevel+",countDownTimerMax="+countDownTimerMax+"\n");
		}
//		return ( (int) Math.ceil(countDownTimerMax));
		if (Globals.ENABLE_DEV_FLAGS && Globals.devFlag_useHighCountdownTimerMax) {
			return(1200);
		}
		else {
			return((int) countDownTimerMax);
		}
	}

	/** function that creates the various timer tasks, called from initializeGame() only */
	public void createTimerTaskHandlers() {
		/* runnable that handles the count-down timer every second */
		timerTaskCountdown = new Runnable() {
			@Override
	        public void run() {
                myRunnableHandler.removeCallbacks(timerTaskPlay);
				showTimer();

				//Globals.postCallFlowLogMsg("GameActivity.timerTaskCountdown, gameState="+myGame.getGameStateString()+",whoseTurn="+myGame.whoseTurn);
				//Globals.postCallFlowLogMsg("GameActivity.countDownTimer(" + myGame.gameTimer + "," + myGame.whoseTurn + ")\n");
				if (isHintSearchRunning) { myRunnableHandler.postDelayed(timerTaskCountdown, 1000); return; }
	        	if (--myGame.gameTimer <= 0) {
		        	//viewCountDownTimer.setText("0:" + nf.format(myGame.gameTimer));

					boolean isInternetPresent = connectionDetector.isConnectingToInternet(); // true or false
					if (!isInternetPresent && (myGame.gameTimer == 0 || myGame.gameTimer == -30)) {
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogErrorMsg("GameActivity.timerTaskCountdown, we have lost internet connection");
						}
						handleLostInternetDuringGame();
					}
					else {
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogMsg("GameActivity.timerTaskCountdown, Internet is ACTIVE");
						}
						}

					if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
						if (matchState == States.MATCH_STATE_IN_GAME_THEIR_TURN) {
							if (Globals.isEnabledLogs) {
								Globals.postCallFlowLogMsg("GameActivity.timerTaskCountdown, myGame.gameTimer=" + myGame.gameTimer + ", isReceivedConnectionPingResponse=" + isReceivedConnectionPingResponse +
										", isReadyToSendTerminalPingRequest=" + isReadyToSendTerminalPingRequest);
								Globals.postCallFlowLogMsg("timerTaskCountdown|timer expired-not our turn, it's ok, let's wait\n");
							}
							Toast toast;
							switch(myGame.gameTimer) {
								case -2:
									if (Globals.isEnabledLogs) {
										Globals.postCallFlowLogMsg("GameActivity.timerTaskCountdown, send first ping request");
									}
									myOnlineGameMessage= new OnlineGameMessage();
									myOnlineGameMessage.payloadHeader = PayloadHeader.PAYLOAD_HEADER_CONNECTION_PING_REQUEST;
									myOnlineGameMessage.recipientPlayerId = myTournament.myOpponentPlayerIdx;
									isReceivedConnectionPingResponse = false;
									toast = Toast.makeText(GameActivity.this,  getString(R.string.cannot_reach_opponent)+" ("+1+"/"+3+")", Toast.LENGTH_LONG);
									toast.setGravity(Gravity.TOP,0,0);
									toast.show();
									sendConnectionPingMessage(myOnlineGameMessage);
									break;
								case -7:
									if (Globals.isEnabledLogs) {
										Globals.postCallFlowLogMsg("GameActivity.timerTaskCountdown, check first ping response");
									}
									if (!isReceivedConnectionPingResponse) {
										isReadyToSendTerminalPingRequest = true; // if ping response was not received, then if we don't receive response after second ping request, we will call off the game
									}
									break;
								case -12:
									if (Globals.isEnabledLogs) {
										Globals.postCallFlowLogMsg("GameActivity.timerTaskCountdown, send second ping request");
									}
									myOnlineGameMessage= new OnlineGameMessage();
									myOnlineGameMessage.payloadHeader = PayloadHeader.PAYLOAD_HEADER_CONNECTION_PING_REQUEST;
									myOnlineGameMessage.recipientPlayerId = myTournament.myOpponentPlayerIdx;
									isReceivedConnectionPingResponse = false;
									toast = Toast.makeText(GameActivity.this,  getString(R.string.cannot_reach_opponent)+" ("+2+"/"+3+")", Toast.LENGTH_LONG);
									toast.setGravity(Gravity.TOP,0,0);
									toast.show();
									sendConnectionPingMessage(myOnlineGameMessage);
									break;
								case -17:
									if (Globals.isEnabledLogs) {
										Globals.postCallFlowLogMsg("GameActivity.timerTaskCountdown, check 2nd ping response");
									}
									if (!isReceivedConnectionPingResponse) {
										if (isReadyToSendTerminalPingRequest) {
											endGameLostConnection();
										}
										else {
											isReadyToSendTerminalPingRequest = true;
										}
									}
									break;
								case -22:
									if (Globals.isEnabledLogs) {
										Globals.postCallFlowLogMsg("GameActivity.timerTaskCountdown, send 3rd ping request");
									}
									myOnlineGameMessage= new OnlineGameMessage();
									myOnlineGameMessage.payloadHeader = PayloadHeader.PAYLOAD_HEADER_CONNECTION_PING_REQUEST;
									myOnlineGameMessage.recipientPlayerId = myTournament.myOpponentPlayerIdx;
									isReceivedConnectionPingResponse = false;
									toast = Toast.makeText(GameActivity.this,  getString(R.string.cannot_reach_opponent)+" ("+3+"/"+3+")", Toast.LENGTH_LONG);
									toast.setGravity(Gravity.TOP,0,0);
									toast.show();
									sendConnectionPingMessage(myOnlineGameMessage);
									break;
								case -27:
									toast = Toast.makeText(GameActivity.this,  getString(R.string.cannot_reach_opponent_terminal_message), Toast.LENGTH_LONG);
									toast.setGravity(Gravity.TOP, 0, 0);
									toast.show();
									endGameLostConnection();
									toast.show();
									break;
								default:
									break;
							}


							myRunnableHandler.postDelayed(this, myTimerCountdownClock);
							//this.run();
							myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
						}
						else {
							handleExpiredTimer();
						}
					}
					else {
						handleExpiredTimer();
					}


	        	} else {
					// Check if the user is trying to move immovable pieces in a kill mode
					if (numWrongPickInKillMode > 3 && doesUserNeedKillModePieceSelectionWarnings) {
						popupUserNeedsKillModePieceSelectionWarning();
					}
					else if (numWrongPickInKillMode > 10) {
						popupUserNeedsKillModePieceSelectionWarning();
					}
					else {
						myRunnableHandler.postDelayed(this, myTimerCountdownClock);
						myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
					}
	        	}
	        }
	    };

//


		//This is an object of Runnable() class that takes care of all the play tasks every ~33msec.
		timerTaskPlay = new Runnable() {
			@Override
			public void run() {
	    		/*Globals.postCallFlowLogMsg("GameActivity.playTimer()\n");*/
				handlePlayTimer();
			}
		};

		//This is an object of Runnable() class that takes care of moving the pieces once AI has determined the move
		timerTaskAIMove = new Runnable() {
			@Override
			public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskAIMove, gameState=" + decodeGameState(myGame.gameState) + ", board.pickSqIdx=" + board.pickSqIdx + ", board.placeSqIdx=" + board.placeSqIdx);
				}
				switch(myGame.gameState) {
					case Game.GAMESTATE_WAITPICK:
						board.touchSqIdx = board.pickSqIdx;
						myGame.gameState = Game.GAMESTATE_WAITHOLDPICK;
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogErrorMsg("GameActivity.timerTaskAIMove(), gameTimerFine=" + myGame.gameTimerFine + ", delayBeforePlacingPiece=" + delayBeforePlacingPiece);
						}
						myRunnableHandler.postDelayed(timerTaskAIMove, (myGame.gameTimer*1000 < delayBeforePlacingPiece) ? 0 : delayBeforePlacingPiece); /*If timer has run out too much then immediately execute place*/
						break;
					case Game.GAMESTATE_WAITHOLDPICK:
						myRunnableHandler.postDelayed(timerTaskAIMove,100);
						break;
					case Game.GAMESTATE_WAITPLACE:
						board.touchSqIdx = board.placeSqIdx;
						myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;
						break;
					default:
						break;
				}
			}
		};

	    /* This is an object of Runnable() class that takes care of all online tournament initialization */
	    timerTaskOnlineTournamentCreator = new Runnable() {
	        @Override
	        public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskOnlineTournamentCreator()\n");
				}

				if (!isPeerJoinedForRequestedVariant && !isPeerJoinedForUniversalVariant) {
					if (isPeerConnectionAttemptedTwice) { //IF we come here after connection has been attempted twice, bail with toast
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogWarningMsg("GameActivity.timerTaskOnlineTournamentCreator, can't find players even in universal room variant");
						}
						Toast.makeText(GameActivity.this, getString(R.string.msg_automatch_could_not_find_player), Toast.LENGTH_LONG).show();
						finish();
						return;
					}
					if (isSignedIn()) {
						int roomVariant;
						if (Globals.ENABLE_DEV_FLAGS && Globals.devFlag_useDefaultVariant) {
							roomVariant = 100;
						}
						else {
							if (!isPeerConnectionAttemptedOnce) {
								//ToDo at some point we need to enable search by player titles, once we have enough online players
								//roomVariant = ScoreManager.getRoomVariant(virtualMe.playerOnlineRating);
								// By default user will look for variant = 101 and capture the sony device, if not fall back to tablet with 100 variant
								if (myLocalDB.virtualMe.playerName.compareTo(Globals.onlineGamingBotName) == 0) { //Johny Manchester, sony phone
									roomVariant = ScoreManager.getDefaultRoomVariant();
								}
								else if (myLocalDB.virtualMe.playerName.compareTo(Globals.onlineGamingBotName2) == 0) { //Aneita Petrenko, tablet
									roomVariant = ScoreManager.getDefaultRoomVariant()+1;
								}
								else {
									roomVariant = ScoreManager.getDefaultRoomVariant();
								}
								if (Globals.isEnabledLogs) {
									Globals.postCallFlowLogMsg("GameActivity.timerTaskOnlineTournamentCreator, first attempt to create room with roomVariant=" + roomVariant);
								}
								isPeerConnectionAttemptedOnce = true;
							}
							else { //Here because we attempted once and it failed, so we're here a second time, this time we will use a default variant
								if (myLocalDB.virtualMe.playerName.compareTo(Globals.onlineGamingBotName) == 0) { //Johny Manchester, sony phone
									roomVariant = ScoreManager.getDefaultRoomVariant();
								}
								else if (myLocalDB.virtualMe.playerName.compareTo(Globals.onlineGamingBotName2) == 0) { //Aneita Petrenko, tablet
									roomVariant = ScoreManager.getDefaultRoomVariant()+1;
								}
								else {
									roomVariant = ScoreManager.getDefaultRoomVariant()+1;
								}
								if (Globals.isEnabledLogs) {
									Globals.postCallFlowLogMsg("GameActivity.timerTaskOnlineTournamentCreator, second attempt to create room with roomVariant=" + roomVariant);
								}
								isPeerConnectionAttemptedTwice = true;
							}
							int delay;
							if (isOnlineGamingBotActive) {
								delay = 180000;
							}
							else {
								delay = (Globals.ENABLE_DEV_FLAGS && Globals.devFlag_timer_restart_game_search) ? 5000 : 15000;
							}
							myRunnableHandler.postDelayed(timerTaskOnlineTournamentCreator, delay); // Look for player for 15seconds
						}
						onlineTournamentCreator(roomVariant);
					}
					else {
						Toast.makeText(GameActivity.this, getString(R.string.noConnection), Toast.LENGTH_LONG).show();
						finish();
					}

				}else {
					//Toast.makeText(GameActivity.this, getString(R.string.msg_automatch_could_not_find_player), Toast.LENGTH_LONG).show();
					//finish();

				}

	        }
	    };

	    /* This is an object of Runnable() class that takes care of all online tournament initialization */
	    timerTaskOfflineTournamentCreator = new Runnable() {
	        @Override
	        public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskOfflineTournamentCreator()\n");
				}
	        	offlineTournamentCreator();
	        }
	    };

	    /* This is an object of Runnable() class that takes care of all online tournament initialization */
	    timerTaskOnlineTournamentHandler = new Runnable() {
	        @Override
	        public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskOnlineTournamentHandler()\n");
				}
	        	myOnlineTournamentHandler();
	        }
	    };

		/*Handle multiple tasks based on what idGeneralTask is set to*/
		timerTaskGeneral = new Runnable() {
			@Override
			public void run() {
				switch(idGeneralTask) {
					case TASK_WAIT_FOR_ONLINE_HANDSHAKE:
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogMsg("GameActivity.timerTaskGeneral, idGeneralTask=TASK_WAIT_FOR_ONLINE_HANDSHAKE");
						}
						if (isReceivedHandshakeMessage) {
							isReceivedHandshakeMessage=false; //reset the status for next time we send handshake message
							/*Handshake message has been received, this means we can start the game*/
							matchState = States.MATCH_STATE_READY_FOR_GAME;
							SharedPreferences sharedPreferences = GameActivity.this.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
							int numWins = myLocalDB.getSecureOfflineWins(sharedPreferences, 1) + myLocalDB.getSecureOnlineWins(sharedPreferences,1);

							if (numWins > 1) { // at least 2 win before we start deducting
								CoinManager.deductCoins(GameActivity.this, myLocalDB, virtualMe, gameType);
							}
							setLayoutTransition(SCREEN_GAME);
							setViewInfoPlayer(virtualOpponent, virtualMe);
							restartGame();
							startGame();
						}
						else {
							++iterGeneralTask;

							if (iterGeneralTask==50) { /*give 5seconds for handshake 50*100msec = 5sec, if no response then request handshake one more time*/
								if (Globals.isEnabledLogs) {
									Globals.postCallFlowLogMsg("GameActivity.timerTaskGeneral, idGeneralTask=TASK_WAIT_FOR_ONLINE_HANDSHAKE, it's been 5 seconds, no handshake response, request again");
								}
								sendOnlineHandshakeGameStartReRequest();
								myRunnableHandler.postDelayed(timerTaskGeneral, 100); /*Give it a 100msec before checking again*/

							}
							else if (iterGeneralTask==100) { /*give 10seconds for handshake 100*100msec = 10sec, if no response then bail lost connection*/
								idDialogInterfaceGeneral = ID_DIALOG_INTERFACE_HANDSHAKE_FAILED;
								Toast.makeText(GameActivity.this,R.string.msg_automatch_error_lost_connection,Toast.LENGTH_LONG).show();
								finish();
							}
							else {
								if (myRoomId != null) {
									myRunnableHandler.postDelayed(timerTaskGeneral,100); /*Give it a 100msec before checking again*/
								}
								else { //This condition will get called if the PeerLeft of PeerDisconnected in the middle of waiting for handshake in which case we finish
									if (Globals.isEnabledLogs) {
										Globals.postCallFlowLogMsg("GameActivity.timerTaskGeneral, idGeneralTask=TASK_WAIT_FOR_ONLINE_HANDSHAKE, myRoomId==null, gotta finish");
									}
									Toast.makeText(GameActivity.this,R.string.msg_automatch_error_lost_connection,Toast.LENGTH_LONG).show();
									finish();
								}
							}
						}
							
						break;
					case TASK_LEAVE_ROOM:
						myRoomId = null;
						break;
					case TASK_LEAVE_ROOM_AND_FINISH:
						myRoomId = null;
						finish();
						break;
					default:
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogMsg("GameActivity.timerTaskGeneral, idGeneralTask=" + idGeneralTask);
						}
						break;
				}
			}
		};

		/*Thos task will be called when we need to send data to online player.
		* First a MOVE Ping will be sent to make sure the user is there, then this task is called
		* In this task we wait for onRealTimeMessageReceived to set the isReceivedMovePing flag to TRUE
		* Once that flag has been set to TRUE we can send the data to the online player
		* */
		timerTaskWaitingForMovePingResponse = new Runnable() {
			@Override
			public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskWaitingForMovePingResponse(), isReceivedMovePingResponse=" + isReceivedMovePingResponse + ", numAttemptsSendMoveData=" + numAttemptsSendMoveData
							+ ", numChecksMoveAck=" + numChecksMovePingResponse);
				}
				if (isReceivedMovePingResponse) {
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogMsg("GameActivity.timerTaskWaitingForMovePingResponse(), Move ping response received, can send move data to online opponent now");
					}
					numAttemptsSendMoveData=0;
					numChecksMovePingResponse=0;
					takeTurn();
				} else {
					//Did not receive move ack, so we'll send the outbox turn data again
					numChecksMovePingResponse++;
					if (numChecksMovePingResponse >= MIN_CHECK_BEFORE_RESENDING_PRE_MOVE_PING) {
						numChecksMovePingResponse=0;
						numAttemptsSendMoveData++;
						if (numAttemptsSendMoveData > MAX_ATTEMPTS_SEND_PRE_MOVE_PING) {
							handlePeerConnectionLost();
							myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
						}
						else {
							sendPreMovePingRequestToOnlinePlayer();
						}
					}
					else {
						myRunnableHandler.postDelayed(timerTaskWaitingForMovePingResponse, 123); //123 msec delay before next check
					}
				}
			}
		};

	    /* This is an object of Runnable() class that takes care of all online tournament initialization */
	    timerTaskOfflineTournamentHandler = new Runnable() {
	        @Override
	        public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskOfflineTournamentHandler()\n");
				}
	    		offlineTournamentHandler();
	        }
	    };

	    /* This is an object of Runnable() class that takes care of all online tournament initialization */
	    timerTaskEndTournamentHandler = new Runnable() {
	        @Override
	        public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskEndTournamentHandler()\n");
				}
	    		handleEndTournament();
	        }
	    };

	    /* This is an object of Runnable() class that takes care of all end game animations */
        timerTaskEndGameAnimator = new Runnable() {
            @Override
            public void run() {
                //Globals.postCallFlowLogMsg("GameActivity.timerTaskEndGameAnimator()");
			if (!hasEndGameAnimationStarted) {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskEndGameAnimator(), initialize animation");
				}
		/* if this is just the beginning of the animation, then get the start and stop locations */
				pickYLoc = (int) board.getY();
				placeYLoc = 0;
				//linearAnimationSlope = (placeYLoc-pickYLoc)/(placeXLoc-pickXLoc);
				//linearAnimationOffset = placeYLoc - linearAnimationSlope * placeXLoc;
				numAnimationSteps = 25;
				iterAnimation = 0;
				hasEndGameAnimationStarted = true;
				isEndGameAnimationDone = false;
				myRunnableHandler.postDelayed(timerTaskEndGameAnimator, myTimerAnimatorClock);
				board.invalidate();
				if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
					findViewById(buttonIdPlayAgain).setVisibility(View.INVISIBLE);
				}
			} else {
				//Globals.postCallFlowLogMsg("GameActivity.timerTaskEndGameAnimator()-continue animation\n");
		/* check if animation iterations are done, and if done, continue with the game */
				if (!isEndGameAnimationDone) {
					//Globals.postCallFlowLogMsg("GameActivity.timerTaskEndGameAnimator(), animate");

			/* check if the board is still busy drawing, and don't do anything if it is*/
					iterAnimation++;
					if (iterAnimation>numAnimationSteps) {
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogMsg("GameActivity.timerTaskEndGameAnimator(), animation done");
						}
						isEndGameAnimationDone = true;
						myRunnableHandler.postDelayed(timerTaskEndGameAnimator, myTimerAnimationDone);
					} else {
						//Globals.postCallFlowLogMsg("GameActivity.timerTaskEndGameAnimator(), animation continuing");
						//curYLoc = pickYLoc + (iterAnimation)*(placeYLoc-pickYLoc)/numAnimationSteps;
						curYTranslation = (iterAnimation)*(placeYLoc-pickYLoc)/numAnimationSteps;
						//Globals.postDebugLogMsg("GameActivity.timerTaskEndGameAnimator -- curXLoc,curYLoc = "+curXLoc+","+curYLoc);
						//board.setY((float) curYLoc);
						board.setTranslationY(curYTranslation);

						float scaleBoard = 0.3f;

						float animationPercentage = ((float) iterAnimation / (float) numAnimationSteps);
						board.setScaleX(1.0f - scaleBoard * animationPercentage);
						board.setScaleY(1.0f - scaleBoard * animationPercentage);
						findViewById(R.id.view_info_player1).setTranslationY(curYTranslation * 0.4f);
						findViewById(R.id.view_info_player2).setTranslationY(curYTranslation*1.6f);
						findViewById(R.id.view_winner).setTranslationY(curYTranslation*1.3f);
						findViewById(R.id.view_stats_update).setTranslationY(curYTranslation*1.0f);
						findViewById(buttonIdPlayAgain).setTranslationY(curYTranslation*0.5f);
						findViewById(R.id.gameButton1).setTranslationY(curYTranslation*0.5f);
						findViewById(R.id.gameLayout).invalidate();

						myRunnableHandler.postDelayed(timerTaskEndGameAnimator, myTimerAnimatorClock);
					}

				} else {
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogMsg("GameActivity.timerTaskEndGameAnimator(), animation done 2");
					}
					hasEndGameAnimationStarted = false; //set to false so next time it is required animation can start again

					/*myRunnableHandler.postDelayed(timerTaskEndGameAnimator, myTimerAnimatorClock);*/
					if (gameType==Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_PRACTICE || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogMsg("GameActivity.timerTaskEndGameAnimator(), animation finishing up");
						}
						virtualMe = new VirtualPlayer(GameActivity.this, myLocalDB); /*passing context (this) to VirtualPlayer class constructor is tantamount to asking for info from sharedpreferences database SCORES_OFFLINE*/
						SharedPreferences sharedPreferences = GameActivity.this.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
						virtualMe.playerRating = myLocalDB.getSecureOfflineRating(sharedPreferences, 1);
						virtualMe.playerOnlineRating = myLocalDB.getSecureOnlineRating(sharedPreferences, 1);

						if (Globals.isEnabledLogs) {
							Globals.postDebugLogMsg("GameActivity.timerTaskEndGameAnimator()::gameType==GAME_TYPE_OFFLINE_1ON1::levelBefore:" + VirtualMeBefore.playerLevel + ",levelAfter:" +
									virtualMe.playerLevel + ",levelMax:" + virtualMe.playerLevelMax);
						}

						((TextView) findViewById(R.id.view_stats_update)).setText("New Rank   " + virtualPlayerDatabase.virtualMe.playerRank + "\nNew Rating " + virtualMe.playerRating);
						((TextView) findViewById(R.id.gameButton1)).setText(getString(R.string.finish));
						((TextView) findViewById(R.id.gameButton1)).setTypeface(Typeface.createFromAsset(getAssets(), "hwygcond.ttf"));
						((TextView) findViewById(R.id.gameButton1)).setTextColor(Color.DKGRAY);
						findViewById(R.id.view_stats_update).setVisibility(View.VISIBLE);
						findViewById(R.id.gameButton1).setVisibility(View.VISIBLE);

						((TextView) findViewById(buttonIdPlayAgain)).setText(getString(R.string.play_again));
						((TextView) findViewById(buttonIdPlayAgain)).setTypeface(Typeface.createFromAsset(getAssets(), "hwygcond.ttf"));
						((TextView) findViewById(buttonIdPlayAgain)).setTextColor(Color.DKGRAY);
						if (gameType != Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
							findViewById(buttonIdPlayAgain).setVisibility(View.VISIBLE);
							findViewById(buttonIdPlayAgain).setClickable(true);
						}
					}
					else if (gameType==Globals.GAME_TYPE_ONLINE_1ON1) {
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogMsg("GameActivity.timerTaskEndGameAnimator(), animation finishing up");
						}
						virtualMe = new VirtualPlayer(GameActivity.this, myLocalDB); /*passing context (this) to VirtualPlayer class constructor is tantamount to asking for info from sharedpreferences database SCORES_OFFLINE*/

						if (isOnlineGamingBotActive) {
							//ToDo need to kick start play again
							if (myRoomId != null && !isPlayerLostConnection) {
								sendPayloadHeaderToOnlinePlayer(PayloadHeader.PAYLOAD_HEADER_PLAY_AGAIN_REQUEST);
								haveWeSentOnlinePlayerRequestToPlayAgain=true;
								if (hasOnlinePlayerRequestedPlayAgain) {
									sendPayloadHeaderToOnlinePlayer(PayloadHeader.PAYLOAD_HEADER_PLAY_AGAIN_RESPONSE);
								}
								else {
									sendChatMessage(getString(R.string.play_again_q));
								}
							}
							else {
								leaveRoomAndFinish();
							}
							//finish();
						}
						else {
							((TextView) findViewById(R.id.view_stats_update)).setText("New Rating " + virtualMe.playerOnlineRating);
							((TextView) findViewById(R.id.gameButton1)).setText(getString(R.string.finish));
							((TextView) findViewById(R.id.gameButton1)).setTypeface(Typeface.createFromAsset(getAssets(), "hwygcond.ttf"));
							((TextView) findViewById(R.id.gameButton1)).setTextColor(Color.DKGRAY);

							((TextView) findViewById(buttonIdPlayAgain)).setText(getString(R.string.play_again));
							((TextView) findViewById(buttonIdPlayAgain)).setTypeface(Typeface.createFromAsset(getAssets(), "hwygcond.ttf"));
							((TextView) findViewById(buttonIdPlayAgain)).setTextColor(Color.DKGRAY);

							findViewById(R.id.view_stats_update).setVisibility(View.VISIBLE);
							findViewById(R.id.gameButton1).setVisibility(View.VISIBLE);
							if (myRoomId != null) {
								findViewById(buttonIdPlayAgain).setVisibility(View.VISIBLE);
								findViewById(buttonIdPlayAgain).setClickable(true);
							}
						}
					}

					if (gameType==Globals.GAME_TYPE_OFFLINE_1ON1 || gameType==Globals.GAME_TYPE_ONLINE_1ON1 || gameType==Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {

						SharedPreferences sharedPreferences = GameActivity.this.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
						int numWins = myLocalDB.getSecureOfflineWins(sharedPreferences, 1) + myLocalDB.getSecureOnlineWins(sharedPreferences, 1);
						int numLosses = myLocalDB.getSecureOfflineLosses(sharedPreferences, 1) + myLocalDB.getSecureOnlineLosses(sharedPreferences, 1);
						int numDraws = myLocalDB.getSecureOfflineDraws(sharedPreferences, 1) + myLocalDB.getSecureOnlineDraws(sharedPreferences, 1);
						int numTotalGames = numWins+numLosses+numDraws;
						if (myLocalDB.isShowMoveWarningsInGame) {
							if (numWins > 5) {
								SharedPreferences sharedPreferencesDefault = PreferenceManager.getDefaultSharedPreferences(GameActivity.this);
								SharedPreferences.Editor sharedPreferencesEditor = sharedPreferencesDefault.edit();
								sharedPreferencesEditor.putBoolean(Globals.KEY_IS_SHOW_MOVE_WARNINGS_IN_GAME,false);
								sharedPreferencesEditor.apply();
							}
							if (myLocalDB.haveWeShownFirstFewGamesPopup) {
								SharedPreferences.Editor sharedPreferencesEditor = sharedPreferences.edit();
								sharedPreferencesEditor.putBoolean(Globals.KEY_HAVE_WE_SHOWN_FIRST_FEW_GAMES_POPUP,true);
								sharedPreferencesEditor.apply();
								myLocalDB.haveWeShownFirstFewGamesPopup = true;
								popupShowUserFirstFewGamesRating();
							}
						}
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogErrorMsg("GameActivity.timerTaskEndGameAnimator, numTotalGames="+numTotalGames);
						}
					}

				}
			}
            }
        };


	    timerTaskOfflineMatchStarter = new Runnable() {
	        @Override
	        public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskOfflineMatchStarter");
				}

                switch (gameType) {
                    case Globals.GAME_TYPE_OFFLINE_1ON1:
						offlineMatchHandler();
						break;
					case Globals.GAME_TYPE_PRACTICE:
						popupPracticeGameMessage();
						break;
                    case Globals.GAME_TYPE_OFFLINE_TOURNAMENT:
                        break;
					case Globals.GAME_TYPE_ONLINE_1ON1:
						onlineMatchHandler();
						break;
                    default:
                        break;
                }

	        }
	    };

	   // Take care of move animation and then update game state and transfer control back to game
	   timerTaskAnimator = new Runnable() {
	        @Override
	        public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.timerTaskAnimator()\n");
				}
	        	handleMoveAnimations();
	       }
	    };

	   /* This timer handles the AI's moves, it is made to run on a background thread. A runnable can be made to run
	    * either by timer handlers, or by background task activity handlers.  */
		threadTaskAI = new Runnable() {
			@Override
			public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.threadTaskAI() Start\n");
				}
				try  {
					//Thread.sleep(1000);
					determineAIMove_v3(); // swap to determineAIMove() to revert to old AI
				} catch (Exception e) {
					counter=-10;

				}
			}
		};

		threadTaskBot = new Runnable() {
			@Override
			public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.threadTaskBot() Start\n");
				}
				try  {
					//Thread.sleep(1000);
					takeMoveForBot();
				} catch (Exception e) {
					counter=-10;

				}
			}
		};

		threadTaskSimPlayer2 = new Runnable() {
			@Override
			public void run() {
				try {
					simulatePlayer2Move();
				} catch (Exception e) {
					android.util.Log.e("SimMode", "simulatePlayer2Move failed", e);
				}
			}
		};

		threadTaskStartGame = new Runnable() {
	        @Override
	        public void run() {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.threadTaskStartGame() Start\n");
				}
	        	try  {
	        		//Thread.sleep(1000);
	        		startGame();
	        	} catch (Exception e) {
	        		counter=-10;

	        	}
	        }
	    };


	}

	private void popupShowUserFirstFewGamesRating() {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						//OK button clicked
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false)
				.setTitle("Rank and Rating")
				.setMessage("The action begins after you win two games. Until then, we will not deduct any coins from you. " +
						"\n\nSo take your time getting used to the game and getting your first win.")
				.setPositiveButton(R.string.OK, dialogClickListener)
				.show();
	}


	private void showAntiShuffleMessage(int reason) {
		StringBuilder msg = new StringBuilder();
		if ((reason & Game.BLOCK_REASON_REPETITION) != 0) {
			msg.append("This move would repeat a recent position");
		}
		if ((reason & Game.BLOCK_REASON_DISTANCE) != 0) {
			if (msg.length() > 0) msg.append("\n");
			msg.append("No longer allowed to move away from opponent");
		}
		if (msg.length() > 0) {
			Toast.makeText(this, msg.toString(), Toast.LENGTH_LONG).show();
		}
	}

	private void popupUserNeedsKillModePieceSelectionWarning() {
		numWrongPickInKillMode=0;
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						popupShowUserWhyOnlySomePiecesCanBeMovedStep2();
						//Yes button clicked
						break;
					case DialogInterface.BUTTON_NEGATIVE:
						//No button clicked, stop showing user this message
						myRunnableHandler.postDelayed(timerTaskCountdown, myTimerCountdownClock);
						myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle("Need some help?")
				.setMessage("Does it feel like the game doesn't let you freely move any piece you wish to?\n\nWould you like us to explain this?")
				.setPositiveButton(R.string.Yes, dialogClickListener)
				.setNegativeButton(R.string.No, dialogClickListener)
				.show();
	}


	private void popupPracticeGameMessage() {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_NEUTRAL:
						//Ok button clicked
						offlineMatchHandler();
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle("Game Screen")
				.setMessage("At the top of the screen you will see the Rank,Name,Country and Rating of your opponent. In a practice game you are playing against the computer.\n\n" +
						"The timer is shown as a green line under your name. As the timer expires, the green line gradually turns yellow, and then red. Once the timer expires, a random " +
						"move will be played for you.")
				.setNeutralButton(R.string.OK, dialogClickListener)
				.show();

	}


	private void popupShowUserWhyOnlySomePiecesCanBeMovedStep1() {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						//Ok button clicked
						popupShowUserWhyOnlySomePiecesCanBeMovedStep2();
						break;
					case DialogInterface.BUTTON_NEGATIVE:
						//Ok button clicked
						popupUserNeedsKillModePieceSelectionWarning();
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle(getString(R.string.app_name) + " Rule #1\nYou win by losing all your pieces")
				.setMessage("In normal chess, you need to capture your opponent's pieces to win the game.\n\n" +
						"In this game of " + getString(R.string.app_name) + ", you must LOSE all of your pieces to win the game. This game is a form of reverse chess.")
				.setPositiveButton(R.string.Next, dialogClickListener)
				.setNegativeButton(R.string.Previous, dialogClickListener)
				.show();
	}

	private void popupShowUserWhyOnlySomePiecesCanBeMovedStep2() {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						//Ok button clicked
						popupShowUserWhyOnlySomePiecesCanBeMovedStep3();
						break;
					case DialogInterface.BUTTON_NEGATIVE:
						//Ok button clicked
						popupUserNeedsKillModePieceSelectionWarning();
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle("Important Rule : When you can capture, you MUST capture")
				.setMessage("A very basic rule of reverse chess is that when you can capture, you must capture. It is not a bug in this game :)\n\n" +
						"When one of your pieces can capture your opponent's piece, " +
						"the game cannot allow you to play an alternate safe move.\n\nTo help you with which pieces can be moved in the current turn" +
						", we identify them with green squares.\n\nRemember that no reverse chess game can be played without this rule.")
				.setPositiveButton(R.string.Next, dialogClickListener)
				.setNegativeButton(R.string.Previous, dialogClickListener)
				.show();
	}

	private void popupShowUserWhyOnlySomePiecesCanBeMovedStep3() {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						//Yes button clicked
						popupShowUserWhyOnlySomePiecesCanBeMovedStep3b();
						break;
					case DialogInterface.BUTTON_NEGATIVE:
						// Previous
						popupShowUserWhyOnlySomePiecesCanBeMovedStep2();
						break;
					case DialogInterface.BUTTON_NEUTRAL:
						//Not Yet button clicked
						popupShowUserWhyOnlySomePiecesCanBeMovedStep4();

						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle("Example for Must Capture rule")
				.setMessage("Let's say you and your opponent each have only one Rook, and it is your turn to play. Your goal is to have your Rook captured so you can win. " +
						"You place your Rook next to your opponent's Rook, but your opponent refuses to capture your Rook. Instead, he moves to another square where you must now capture his Rook. " +
						"However, you want to win the game, so you will not capture his Rook either. The game will never end. " +
						"The correct move is to force your opponent to capture your Rook, so you win the game.\n\nDoes the rule seem reasonable now? ")
				.setPositiveButton(R.string.Yes, dialogClickListener)
				.setNeutralButton(R.string.notYet, dialogClickListener)
				.setNegativeButton(R.string.Previous, dialogClickListener)
				.show();
	}

	private void popupShowUserWhyOnlySomePiecesCanBeMovedStep3b() {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						//Yes button clicked
						numWrongPickInKillMode=0;
						myRunnableHandler.postDelayed(timerTaskCountdown, myTimerCountdownClock);
						myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle("Great, let's start playing !")
				.setMessage("If you have any more questions feel free to send an email to the developer. From the Main screen, in the Extras-->Help section you will find a link to email the developer.")
				.setPositiveButton(R.string.OK, dialogClickListener)
				.show();
	}

	private void popupShowUserWhyOnlySomePiecesCanBeMovedStep4() {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				numWrongPickInKillMode=0;
				myRunnableHandler.postDelayed(timerTaskCountdown, myTimerCountdownClock);
				myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						//Yes button clicked
						break;
					case DialogInterface.BUTTON_NEGATIVE:
						//No button clicked
						Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://en.wikipedia.org/wiki/Losing_chess#Rules_.28main_variant.29"));
						startActivity(browserIntent);
						break;
					case DialogInterface.BUTTON_NEUTRAL:
						Intent intent = new Intent (Intent.ACTION_VIEW , Uri.parse("mailto:" + "nerdworks2@gmail.com"));
						intent.putExtra(Intent.EXTRA_SUBJECT, "HELP: Question from "+getString(R.string.app_name)+" User");
						intent.putExtra(Intent.EXTRA_TEXT, "Thank you for taking the time to send an email to the developer. Please write your question/feedback below this line.\n\n");
						startActivity(intent);
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle("Not convinced yet ?")
				.setMessage("Ok, so we haven't convinced you yet. Here are some other options.")
				.setPositiveButton(R.string.returnToGame, dialogClickListener)
				.setNegativeButton(R.string.takeMeToWikipedia, dialogClickListener)
				.setNeutralButton(R.string.getHelpFromDeveloper, dialogClickListener)
				.show();
	}


	private void handleLostInternetDuringGame() {
		leaveMatch(ChessPiece.PLAYER2);
	}

	private void sendConnectionPingMessage(OnlineGameMessage onlineGameMessage) {
		// Online multiplayer not available
	}

	private void showDialogInterfaceGeneral(int resIdMessage, int resIdPositiveButton, int resIdNegativeButton, int resIdNeutralButton) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setMessage(resIdMessage);
		if (resIdPositiveButton != -1) {
			builder.setPositiveButton(resIdPositiveButton, dialogClickListenerGeneralTask);
		}
		if (resIdNegativeButton != -1) {
			builder.setNegativeButton(resIdNegativeButton, dialogClickListenerGeneralTask);
		}
		if (resIdNeutralButton != -1) {
			builder.setNeutralButton(resIdNeutralButton, dialogClickListenerGeneralTask);
		}
		builder.show();
	}
	
	
	private void showDialogInterfaceGeneral(String strMessage, String strPositiveButton, String strNegativeButton, String strNeutralButton) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setMessage(strMessage);
		if (strPositiveButton != null) {
			builder.setPositiveButton(strPositiveButton, dialogClickListenerGeneralTask);
		}
		if (strNegativeButton != null) {
			builder.setNegativeButton(strNegativeButton, dialogClickListenerGeneralTask);
		}
		if (strNeutralButton != null) {
			builder.setNeutralButton(strNeutralButton, dialogClickListenerGeneralTask);
		}
		builder.show();

	}

	private void createDialogInterfaceGeneral() {
		dialogClickListenerGeneralTask = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				listenerDialogInterfaceGeneral(which);
			}
		};

	}

	private void listenerDialogInterfaceGeneral(int whichButton) {
		switch(idDialogInterfaceGeneral) {
			case ID_DIALOG_INTERFACE_HANDSHAKE_FAILED:
				/*When handshake fails the user has option to try again or go back*/
				switch(whichButton) {
					case DialogInterface.BUTTON_POSITIVE:
						/*user opted to try again*/
						if (isSignedIn()) {
							matchState = States.MATCH_STATE_NOT_STARTED;
							viewProgress.setText(R.string.msg_automatch_connecting_to_server);
							myRunnableHandler.postDelayed(timerTaskOnlineTournamentCreator, myTimerTournamentCreator);
						}
						else {
							finish();
						}
						break;
					case DialogInterface.BUTTON_NEGATIVE:
						/*user opted to try again*/
						finish();
						break;
					default:
						break;
				}
				break;
			case ID_DIALOG_INTERFACE_BACK_PRESSED:
				switch (whichButton){
					case DialogInterface.BUTTON_POSITIVE:
						//Yes button clicked
						if (myGame.numPiecesAlive.get(0) + myGame.numPiecesAlive.get(1) > 29) { // if > 29 pieces are available, then we will draw on abandon
							if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
								sendChatMessage(getString(R.string.chat_message_v2_11_sorry_gotta_go));
							}
							forceDrawInitiate();
						}
						else {
							leaveMatch(ChessPiece.PLAYER2);
						}
						break;

					case DialogInterface.BUTTON_NEGATIVE:
						countBackPressed=0;
						//No button clicked
						//freezeGame();
						break;
					default:
						break;
				}
				break;
			case ID_DIALOG_INTERFACE_ERROR_ONLINE_GAME_CREATION:
				switch (whichButton){
					case DialogInterface.BUTTON_NEGATIVE:
						//No button clicked
						leaveRoomAndFinish();
						break;
					default:
						break;
				}
				break;
			case ID_DIALOG_INTERFACE_INVITATION_REMOVED:
				switch (whichButton){
					case DialogInterface.BUTTON_NEGATIVE:
						//No button clicked
						leaveRoomAndFinish();
						break;
					default:
						break;
				}
				break;
			default:
				break;
			
		}
	}

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    protected boolean isSignedIn() {
        return false;
    }

	protected void offlineTournamentCreator() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.offlineTournamentCreator()");
		}

		if (gameType == Globals.GAME_TYPE_ONLINE_1ON1) {
			onlineMatchCreator();
			return;
		}

    	myTournament = new Tournament();
    	myTournament.myPlayerIdx = Tournament.PLAYER_IDX_PLAYER1;
    	virtualPlayerDatabase = new VirtualPlayerDatabase(this, myLocalDB);
    	virtualMe = virtualPlayerDatabase.virtualMe;
    	VirtualMeBefore = new VirtualPlayer(virtualMe);
		myTournament.setupVirtualTournament(virtualPlayerDatabase);

		SharedPreferences sharedPreferences = GameActivity.this.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
		int numWins = myLocalDB.getSecureOfflineWins(sharedPreferences, 1) + myLocalDB.getSecureOnlineWins(sharedPreferences,1);

		// check for sufficient coins
		if (numWins > 1) { // at least 2 offline wins before we start deducting
			CoinManager.deductCoins(this, myLocalDB, virtualMe, gameType);
		}
		if (myTournament.isTournamentNeedToStart) {
			myTournament.initializeRound1();
			myRunnableHandler.postDelayed(timerTaskOfflineTournamentHandler, myTimerTournamentHandler);
			myTournament.isTournamentNeedToStart = false;
		}
	}

	private void onlineMatchCreator() {
		firebaseManager = FirebaseManager.getInstance();

		myTournament = new Tournament();
		myTournament.myPlayerIdx = Tournament.PLAYER_IDX_PLAYER1;
		myTournament.myOpponentPlayerIdx = Tournament.PLAYER_IDX_PLAYER2;

		virtualMe = new VirtualPlayer(this, myLocalDB);
		VirtualMeBefore = new VirtualPlayer(virtualMe);

		// virtualOpponent was pre-populated from intent extras in onCreate()

		// HOST = WHITE, GUEST = BLACK
		myTournament.myPieceColor = firebaseIsHost ? Game.PIECE_COLOR_WHITE : Game.PIECE_COLOR_BLACK;

		deductWagerCoins();
		startFirebaseGame();

		myRunnableHandler.postDelayed(timerTaskOfflineMatchStarter, myTimerTournamentMatchStarter);
	}

	private void deductWagerCoins() {
		if (firebaseWager <= 0) return;
		SharedPreferences prefs = getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
		int bank = myLocalDB.getSecureCoinsInTheBank(prefs, 1);
		int winnings = myLocalDB.getSecureCoinWinnings(prefs, 1);
		int fromBank = Math.min(firebaseWager, bank);
		int fromWinnings = Math.max(0, firebaseWager - fromBank);
		myLocalDB.writeSecureCoins(prefs, bank - fromBank, winnings - fromWinnings);
	}

	private void awardWagerCoins() {
		if (firebaseWager <= 0) return;
		SharedPreferences prefs = getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
		int bank = myLocalDB.getSecureCoinsInTheBank(prefs, 1);
		myLocalDB.writeSecureCoinsInTheBank(prefs, bank + (firebaseWager * 2));
	}

	private void startFirebaseGame() {
		if (firebaseGameId == null || firebaseManager == null) return;
		String myId = firebaseManager.getUserId();
		if (myId == null) return;

		// Resolve opponentId from Firestore, then set up listener
		com.google.firebase.firestore.FirebaseFirestore.getInstance()
				.collection("games").document(firebaseGameId)
				.get()
				.addOnSuccessListener(doc -> {
					if (doc.exists()) {
						String hostId = doc.getString("hostId");
						String guestId = doc.getString("guestId");
						firebaseOpponentId = myId.equals(hostId) ? guestId : hostId;
						firebaseTotalMoveCount = 0;
						List movesRaw = (List) doc.get("moves");
						if (movesRaw != null) firebaseTotalMoveCount = movesRaw.size();

						firebaseManager.listenForMoves(firebaseGameId, myId, firebaseTotalMoveCount, new FirebaseManager.MoveListener() {
							@Override
							public void onMoveReceived(byte pick, byte place) {
								runOnUiThread(() -> {
									OnlineGameMessage msg = new OnlineGameMessage();
									msg.payloadHeader = PayloadHeader.PAYLOAD_HEADER_UPDATE_MOVE_INFO;
									msg.pickSqIdx = pick;
									msg.placeSqIdx = place;
									msg.gameState = Game.GAMESTATE_WAITHOLDPLACE;
									myTournament.addInboxTurnData(msg);
								});
							}

							@Override
							public void onRemoteGameOver(String winnerId) {
								runOnUiThread(() -> {
									if (firebaseGameEnded) return;
									firebaseManager.cancelGameListener();
									String myId = firebaseManager.getUserId();
									if (winnerId == null) {
										// Draw
										endGameDraw();
									} else if (myId != null && myId.equals(winnerId)) {
										// I won — opponent resigned or abandoned
										endGameForceResign(ChessPiece.PLAYER1);
									} else {
										// I lost
										endGameForceResign(ChessPiece.PLAYER2);
									}
								});
							}
						});
					}
				});
	}

	/**This method handles the creation of a match at every round of a tournament*/
	protected void offlineTournamentHandler() {

		myTournament.getNext(); /*update the tournament for the next match for the user, looks through the list of available and complete matches*/
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg(myTournament.getLog());
		}

		if (myTournament.myMatchIdx==Tournament.MATCH_IDX_NONE) { /*Tournament is over*/
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("offlineTournamentHandler():myTournament.myMatchIdx==Tournament.MATCH_IDX_NONE");
			}
			handleEndTournament();
		}
		else {
			/*We have a valid match, so get the opponent information*/
			int oppIdx = myTournament.myOpponentPlayerIdx;
			int virtualPlayerId = myTournament.arraylistVirtualPlayerId.get(myTournament.myOpponentPlayerIdx);
			virtualOpponent = virtualPlayerDatabase.playerList.get(myTournament.arraylistVirtualPlayerId.get(myTournament.myOpponentPlayerIdx));
			//Globals.postCallFlowLogMsg(myTournament.getLog());
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("offlineTournamentHandler():" + oppIdx + "," + virtualPlayerId + ",virtualOpponent(" + virtualOpponent.playerName + "," + virtualOpponent.playerCountry
						+ "," + virtualOpponent.playerRank + "," + virtualOpponent.playerRating + "\n");
			}

			/*Need to setup the tournament view here*/
			showTournamentScreen();
			myRunnableHandler.postDelayed(timerTaskOfflineMatchStarter, myTimerTournamentMatchStarter);
			//offlineMatchHandler();
		}

	}

	private void showTournamentScreen() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.showTournamentScreen");
		}
		ActivityManager activityManager = (ActivityManager) this.getSystemService(ACTIVITY_SERVICE);
		MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
		activityManager.getMemoryInfo(memoryInfo);

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogErrorMsg(" memoryInfo.availMem " + memoryInfo.availMem + "\n");
			Globals.postCallFlowLogErrorMsg(" memoryInfo.lowMemory " + memoryInfo.lowMemory + "\n");
			Globals.postCallFlowLogErrorMsg(" memoryInfo.threshold " + memoryInfo.threshold + "\n");

			Globals.postCallFlowLogMsg("showTournamentScreen():Tournament.MAX_TOURNAMENT_ENTRIES=" + Tournament.MAX_TOURNAMENT_ENTRIES);
		}
		if (Tournament.MAX_TOURNAMENT_ENTRIES == 2) {
			return;
			/*
			String textHtml="";
			textHtml=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER1,Tournament.MATCH_IDX_MATCH0,true);
            ((TextView) findViewById(R.id.tourn2_matchup_player1)).setText(Html.fromHtml(textHtml));
            //Check if profile image file was saved, if yes, get it
            File imgFile = new  File(extStorageDirectory + "/" + Globals.KEY_IMAGE_FILENAME_MYPLAYER);
            Drawable myImageDrawable;
            if(imgFile.exists()){
                Globals.postDebugLogMsg("MainActivity.setLayoutTransition().SCREEN_MAIN, Valid Image Found\n");
                Bitmap myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                Globals.postDebugLogMsg("MainActivity.setLayoutTransition().SCREEN_MAIN, Valid Bitmap, width,height="+myBitmap.getWidth()+","+myBitmap.getHeight());
                myImageDrawable = new BitmapDrawable(getResources(),myBitmap);
            }
            else {
                Globals.postCallFlowLogErrorMsg("MainActivity.setLayoutTransition().SCREEN_MAIN, FAIL, No Image Found\n");
                myImageDrawable = getResources().getDrawable(R.drawable.anonymous_face);
            }


			//Drawable opponentImageDrawable = getResources().getDrawable(virtualOpponent.playerGender==VirtualPlayer.GENDER_MALE ? R.drawable.silhouette_male_1 : R.drawable.silhouette_female);

			((TextView) findViewById(R.id.tourn2_matchup_player1)).setCompoundDrawablesWithIntrinsicBounds(myImageDrawable, null, null, null);
            //((TextView) findViewById(R.id.tourn2_matchup_player2)).setCompoundDrawablesWithIntrinsicBounds(null, null, opponentImageDrawable, null);


			//textHtml+="<br><br><br>&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp;vs<br><br><br>";
            textHtml=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER2,Tournament.MATCH_IDX_MATCH0,true);
            ((TextView) findViewById(R.id.tourn2_matchup_player2)).setText(Html.fromHtml(textHtml));

            setLayoutTransition(SCREEN_TOURNAMENT_VIEW_2PLAYER);
            */
		}
		else if (Tournament.MAX_TOURNAMENT_ENTRIES==8) {
			String textHtml="";
			/*First figure out the round1 names*/
			textHtml="<b><u>Quarter-Final</u></b><br><br>";
			textHtml+=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER1,Tournament.MATCH_IDX_MATCH0,true);
			textHtml+="<br>vs<br>";
			textHtml+=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER2,Tournament.MATCH_IDX_MATCH0,true);
			textHtml+="<br><br><br><br><br>";
			textHtml+=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER3,Tournament.MATCH_IDX_MATCH1,true);
			textHtml+="<br>vs<br>";
			textHtml+=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER4,Tournament.MATCH_IDX_MATCH1,true);
			textHtml+="<br><br><br><br><br>";
			textHtml+=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER5,Tournament.MATCH_IDX_MATCH2,true);
			textHtml+="<br>vs<br>";
			textHtml+=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER6,Tournament.MATCH_IDX_MATCH2,true);
			textHtml+="<br><br><br><br><br>";
			textHtml+=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER7,Tournament.MATCH_IDX_MATCH3,true);
			textHtml+="<br>vs<br>";
			textHtml+=getPlayerTournamentScreenString(Tournament.PLAYER_IDX_PLAYER8,Tournament.MATCH_IDX_MATCH3,true);
			//Globals.postCallFlowLogErrorMsg("showTournamentScreen():"+textHtml+"\n");
			((TextView) findViewById(R.id.tourn8_round1)).setText(Html.fromHtml(textHtml));


			/*Now figure out round 2*/
			textHtml="<b><u>Semi-Final</u></b><br><br><br><br><br>";
			textHtml+=getPlayerTournamentScreenString(myTournament.matchWinner.get(Tournament.MATCH_IDX_MATCH0),Tournament.MATCH_IDX_MATCH4,false);
			textHtml+="<br>vs<br>";
			textHtml+=getPlayerTournamentScreenString(myTournament.matchWinner.get(Tournament.MATCH_IDX_MATCH1),Tournament.MATCH_IDX_MATCH4,false);
			textHtml+="<br><br><br><br><br><br><br><br><br><br><br><br>";
			textHtml+=getPlayerTournamentScreenString(myTournament.matchWinner.get(Tournament.MATCH_IDX_MATCH2),Tournament.MATCH_IDX_MATCH5,false);
			textHtml+="<br>vs<br>";
			textHtml+=getPlayerTournamentScreenString(myTournament.matchWinner.get(Tournament.MATCH_IDX_MATCH3),Tournament.MATCH_IDX_MATCH5,false);
			//Globals.postCallFlowLogErrorMsg("showTournamentScreen():"+textHtml+"\n");
			((TextView) findViewById(R.id.tourn8_round2)).setText(Html.fromHtml(textHtml));

			/*Now figure out round 3*/
			textHtml="<b><u>Final</u></b><br><br><br><br><br><br><br><br><br><br><br><br>";
			textHtml+=getPlayerTournamentScreenString(myTournament.matchWinner.get(Tournament.MATCH_IDX_MATCH4),Tournament.MATCH_IDX_MATCH6,false);
			textHtml+="<br>vs<br>";
			textHtml+=getPlayerTournamentScreenString(myTournament.matchWinner.get(Tournament.MATCH_IDX_MATCH5),Tournament.MATCH_IDX_MATCH6,false);
			//Globals.postCallFlowLogErrorMsg("showTournamentScreen():"+textHtml+"\n");
			((TextView) findViewById(R.id.tourn8_round3)).setText(Html.fromHtml(textHtml));

			setLayoutTransition(SCREEN_TOURNAMENT_VIEW_8PLAYER);
		}
	}

	private String getPlayerTournamentScreenString(int playerIdx, int matchIdx, boolean isAppendName) {
		if (playerIdx == Tournament.PLAYER_IDX_NONE) {
			return "?";
		}

		VirtualPlayer vP;
		boolean boldNameEn;
		if (playerIdx == Tournament.PLAYER_IDX_PLAYER1) {
			vP = virtualPlayerDatabase.virtualMe;
			boldNameEn=true;
		}
		else {
			vP = myTournament.listVirtualPlayers.get(playerIdx);
			boldNameEn=false;
		}
		String name = vP.playerName;
		String playerInfo=null;
		String localTextHtml="";
		String fontColor;
		/* First print for round 1 list */
		if (myTournament.matchWinner.get(matchIdx) == playerIdx) { // i.e. if i have won the tournament, then make my text green in round 1
			fontColor = "\"#00FF00\"";
		}
		else if (boldNameEn && myTournament.matchWinner.get(matchIdx) == Tournament.PLAYER_IDX_NONE) { // i.e. if i have lost make me white
			fontColor = "\"#FFBF00\"";
		}
		else { // if just started, then make me orange
			fontColor = "\"#FFFFFF\"";
		}
        String fontColorRankRating = "\"#3090f0\"";

        if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_PRACTICE ) {
            playerInfo  = "&nbsp;&nbsp;&nbsp;<small><b>"+name+" ("+vP.playerCountry+")&nbsp;&nbsp;&nbsp;<br><small>";
            playerInfo += "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Rank "+"<font color="+fontColorRankRating+"><b>"+vP.playerRank+"</b></font><br>";
            playerInfo += "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Rating "+"<font color="+fontColorRankRating+"><b>"+vP.playerRating+"</b></font><br>";
            playerInfo += "</small></small>";
            localTextHtml = playerInfo;
        }
		else {
			if (isAppendName) {
				playerInfo = vP.playerRank+" "+name;
			}
			else {
				playerInfo = vP.playerRank+"";
			}
            localTextHtml = localTextHtml+"<font color="+fontColor+">"+playerInfo+"</font>";
		}

		if (boldNameEn) {
            localTextHtml = "<b>"+localTextHtml+"</b>";
		}

		return(localTextHtml);
	}

	/**This is called after the tournament info screen is dismissed*/
	protected void offlineMatchHandler() {
		matchState = States.MATCH_STATE_READY_FOR_GAME;
		setLayoutTransition(SCREEN_GAME);
		setViewInfoPlayer(virtualOpponent, virtualPlayerDatabase.virtualMe);
		restartGame();
		startGame();
	}

	private void onlineMatchHandler() {
		matchState = States.MATCH_STATE_READY_FOR_GAME;
		setLayoutTransition(SCREEN_GAME);
		setViewInfoPlayer(virtualOpponent, virtualMe);
		restartGame();
		startGame();
	}

	private void setViewInfoPlayer(VirtualPlayer vP1,VirtualPlayer vP2) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("setViewInfoPlayer()\n");
		}
		if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
			((TextView)  findViewById(R.id.view_info_player1)).setText(" "+vP1.playerNickName + " (" + vP1.playerCountry + ") | " + vP1.playerOnlineRating + "\n");
			if (myLocalDB.isEnableOnlineGamingChat && isChatEnabledForOnlineOpponent) {
				((TextView) findViewById(R.id.view_info_player1)).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_chat_white_18dp, 0, 0, 0);
			}

			((TextView)  findViewById(R.id.view_info_player2)).setText(vP2.playerNickName + " (" + vP2.playerCountry + ") | " + vP2.playerOnlineRating + "\n");
		}
		else {
			((TextView)  findViewById(R.id.view_info_player1)).setText(vP1.playerRank + " " + vP1.playerName + " (" + vP1.playerCountry + ") | " + vP1.playerRating + "\n");
			((TextView)  findViewById(R.id.view_info_player2)).setText(vP2.playerRank + " " + vP2.playerName + " (" + vP2.playerCountry + ") | " + vP2.playerRating + "\n");
		}
	}

	private void handleEndTournament() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.handleEndTournament()\n");
		}
		String finalMessage="";
		if (gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
            myTournament.isTournamentDone = true;
			showTournamentScreen();
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("GameActivity.handleEndTournament():GAME_TYPE_OFFLINE_TOURNAMENT\n");
			}
			if (myTournament.matchWinner.get(Tournament.MATCH_IDX_MATCH6) == Tournament.PLAYER_IDX_PLAYER1) {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.handleEndTournament():YOU HAVE WON\n");
				}
				finalMessage+=getString(R.string.youWonTheTournament);
                finalMessage+="\n";
				CoinManager.addCoinWinnings(this, myLocalDB, virtualMe, gameType); // Add Coins for offline tournament victory
			}
			else {
				VirtualPlayer vP = myTournament.listVirtualPlayers.get(myTournament.matchWinner.get(Tournament.MATCH_IDX_MATCH6)); /* get winner info for Match6 */
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.handleEndTournament():" + vP.playerName + " HAS WON");
				}
				finalMessage+="Winner is "+vP.playerName;
			}
			getLatestScores();
			((TextView) findViewById(R.id.tourn8_message)).setText(finalMessage);
			((TextView) findViewById(R.id.tourn2_message)).setText(finalMessage);
		}
		else if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1  || gameType == Globals.GAME_TYPE_PRACTICE || gameType==Globals.GAME_TYPE_ONLINE_1ON1) {
			/*showTournamentScreen();*/
            finish();
            //myRunnableHandler.postDelayed(timerTaskEndGameAnimator, myTimerAnimatorClock);

		}
		else {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogErrorMsg("handleEndTournament():Unhandled gameType=" + gameType);
			}
		}

	}

	private void getLatestScores() {

	}

	/*This method is called when there are too many non-kill moves*/
	private void showOptionToDrawGame() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogErrorMsg("GameActivity.showOptionToDrawGame, wasFirstForceDrawMessageShown=" + myGame.wasFirstForceDrawMessageShown
					+ ", wasSecondForceDrawMessageShown=" + myGame.wasSecondForceDrawMessageShown);
		}

		if (isSimulationMode) {
			forceDrawInitiate();
			return;
		}

		myRunnableHandler.removeCallbacks(timerTaskPlay);
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						//Yes button clicked
						forceDrawInitiate();
						break;

					case DialogInterface.BUTTON_NEGATIVE:
					//No button clicked, nothing to do, let the game go on
						break;
					case DialogInterface.BUTTON_NEUTRAL:
						forceDrawInitiate();
						break;
				}
				myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		if (!myGame.wasFirstForceDrawMessageShown) {
			/*first message not shown yet so we'll just allow user to pick draw option*/
			builder.setMessage(getString(R.string.msg_too_many_non_kill_moves_first_message)).setPositiveButton(R.string.Yes, dialogClickListener).setNegativeButton(R.string.No, dialogClickListener).show();
			myGame.wasFirstForceDrawMessageShown = true;
		}
		else {
			/*second message has been shown there's no option here, we force a draw*/
			builder.setCancelable(false);
			builder.setMessage(getString(R.string.msg_too_many_non_kill_moves_second_message)).setNeutralButton(R.string.OK, dialogClickListener).show();
			myGame.wasSecondForceDrawMessageShown = true;
		}

	}

	/** This method will initiate creation of the Multiplayer game, either 1on1 or Cup */
	protected void onlineTournamentCreator(int roomVariant) {
		// Online multiplayer not available
	}

	/**This method handles all tournament related activities, finding next match, initiating next match, kick off game and player handshake */
	protected void myOnlineTournamentHandler() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg(myTournament.getLog());
		}

		/*Send a handshake message to the other player, game starts from on RealTimeMessageReceived with payload header of HandshakeMessage.*/
		sendOnlineHandshakeGameStart();

		idGeneralTask = TASK_WAIT_FOR_ONLINE_HANDSHAKE;
		iterGeneralTask = 0;
		myRunnableHandler.postDelayed(timerTaskGeneral, 50);

	}

	private void sendOnlineHandshakeGameStart() {
		// Online multiplayer not available
	}

	private void sendOnlineHandshakeGameStartReRequest() {
		// Online multiplayer not available
	}

    @Override
    public void onActivityResult(int requestCode, int responseCode, Intent intent) {
        super.onActivityResult(requestCode, responseCode, intent);
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onActivityResult(" + Globals.decodeRequestCode(requestCode) + "," + Globals.decodeResponseCode(responseCode) + "," + intent + ")");
		}
	}

	private void kickOffSearchForRandomOnlineOpponent() {
		matchState = States.MATCH_STATE_NOT_STARTED;
		viewProgress.setText(R.string.msg_automatch_connecting_to_server);
		myRunnableHandler.postDelayed(timerTaskOnlineTournamentCreator, myTimerTournamentCreator);
	}

	private void handleSelectPlayersResult(int responseCode, Intent data) {
		// Online multiplayer not available
		leaveRoomAndFinish();
	}


	private void sendPickSqDataToOnlinePlayer(byte pickSqIdxToSend) {
		// Online multiplayer not available
	}

	// Generic warning/info dialog
	public void showWarning(String title, String message) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogWarningMsg("showWarning(" + title + "," + message + ")");
		}
    }

    public void showSpinner() {
        findViewById(R.id.gameProgressLayout).setVisibility(View.VISIBLE);
    }

    public void dismissSpinner() {
        findViewById(R.id.gameProgressLayout).setVisibility(View.GONE);
    }


	/** Extract parameters from the options stored on the phone */
	public void retrieveGamePlayOptions() {
        nf.setMinimumIntegerDigits(2);
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.retrieveGameOptions()");
		}
		Game.autoSelectPieceInKillMove = myLocalDB.isAutoSelectInKillMode;
		Game.autoPlaySingleKill = myLocalDB.isAutoPlaySingleKill;
		ChessPiece.pieceSet = myLocalDB.chessPieceSet;
		Game.animationSpeed = myLocalDB.animationSpeed;

		switch (Game.animationSpeed) {
			case Game.ANIMATION_SPEED_SLOW:
				delayBeforePlacingPiece = 2000;
				break;
			case Game.ANIMATION_SPEED_DEFAULT:
				delayBeforePlacingPiece = 1000;
				break;
			case Game.ANIMATION_SPEED_FAST:
				delayBeforePlacingPiece = 500;
				break;
			case Game.ANIMATION_SPEED_LIGHTNING_FAST:
				delayBeforePlacingPiece = 0;
				break;
			default:
				delayBeforePlacingPiece = 1000;
				break;
		}

	}

	/* This function is called to start the game */
	public void startGame() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.startGame() Start\n");
		}

		myLocalDB.writeSecureIsGameInProgress(this, true);
		SharedPreferencesDB.setGameInProgressDetails(this, virtualMe, virtualOpponent, gameType);

		if (myGame.isP1AI && simButton != null && BuildConfig.DEBUG) {
			simButton.setVisibility(View.VISIBLE);
			simButton.setText(isSimulationMode ? "SIM ON" : "SIM");
			simButton.setTextColor(isSimulationMode
					? android.graphics.Color.rgb(0, 210, 60)
					: getResources().getColor(R.color.semi_white, null));
		}

		if (myGame.whoseTurn == ChessPiece.PLAYER1 && myGame.isP1AI) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("GameActivity.startGame(), myGame.whoseTurn = ChessPiece.PLAYER1 && myGame.isP1AI = true");
			}
	    	/* If opponent is the AI then just perform the 'threadTaskAI on a background thread */
		    myThreadTaskAIMove = performOnBackgroundThread(threadTaskAI);
	    	matchState = States.MATCH_STATE_IN_GAME_COMPUTER_TURN;
	    }
	    else if (myGame.whoseTurn == ChessPiece.PLAYER1 && !myGame.isP1AI) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("GameActivity.startGame(), myGame.whoseTurn = ChessPiece.PLAYER1 && myGame.isP1AI = false");
			}
	    	/* If the opponent is not the AI, then send the move info to server */
	        matchState = States.MATCH_STATE_IN_GAME_THEIR_TURN;
	    }
	    else {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("GameActivity.startGame(), myGame.whoseTurn = ChessPiece.PLAYER2");
			}
			if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 && isOnlineGamingBotActive) {
				// since we are a bot, for now just play a random move
				myGame.createListLegalPick();
				board.pickSqIdx = myGame.listLegalPick.get((byte) r.nextInt(myGame.listLegalPick.size()));
				myGame.createListLegalPlace(board.pickSqIdx);
				board.placeSqIdx = myGame.listLegalPlace.get((byte) r.nextInt(myGame.listLegalPlace.size()));
				board.touchSqIdx = board.placeSqIdx;
				myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;
			}

			matchState = States.MATCH_STATE_IN_GAME_MY_TURN;
	    }

        myGame.resetGameTimer();
	    myRunnableHandler.postDelayed(timerTaskCountdown, myTimerCountdownClock); /* Give 5sec head start for first move otherwise opponent may not be ready */
	    myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);

	}

	public void freezeGame() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogErrorMsg("GameActivity.freezeGame():*FATAL*, something requested us to stall the game\n");
		}
		/* Start new game here */
	}


	public void disableAllTimers () {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.disableAllTimers() Start\n");
		}
		if (myRunnableHandler != null) {
			myRunnableHandler.removeCallbacks(timerTaskPlay);
			myRunnableHandler.removeCallbacks(timerTaskCountdown);
			myRunnableHandler.removeCallbacks(timerTaskAnimator);
			myRunnableHandler.removeCallbacks(threadTaskAI);
			myRunnableHandler.removeCallbacks(threadTaskBot);
			myRunnableHandler.removeCallbacks(threadTaskStartGame);
			myRunnableHandler.removeCallbacks(timerTaskAnimator);
			myRunnableHandler.removeCallbacks(timerTaskOfflineTournamentCreator);
			myRunnableHandler.removeCallbacks(timerTaskEndTournamentHandler);
			myRunnableHandler.removeCallbacks(timerTaskOfflineTournamentHandler);
			myRunnableHandler.removeCallbacks(timerTaskOfflineMatchStarter);
			myRunnableHandler.removeCallbacks(timerTaskOnlineTournamentCreator);
			myRunnableHandler.removeCallbacks(timerTaskOnlineTournamentHandler);
			myRunnableHandler.removeCallbacks(timerTaskWaitingForMovePingResponse);
			myRunnableHandler.removeCallbacks(timerTaskAIMove);
			myRunnableHandler.removeCallbacks(timerTaskGeneral);
		}
	}

	protected void handleMoveAnimations() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.handleMoveAnimations()\n");
		}
		if (!hasAnimationStarted) {
			disableAllTimers();
			/* if this is just the beginning of the animation, then get the start and stop locations */
			pickXLoc = computeXLoc(board.pickSqIdx);
			pickYLoc = computeYLoc(board.pickSqIdx);
			placeXLoc = computeXLoc(board.placeSqIdx);
			placeYLoc = computeYLoc(board.placeSqIdx);

			double distance = Math.sqrt((pickXLoc-placeXLoc)*(pickXLoc-placeXLoc) + (pickYLoc-placeYLoc)*(pickYLoc-placeYLoc));

			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("GameActivity.handleMoveAnimations, " + pickXLoc + "," + pickYLoc + "," + placeXLoc + "," + placeYLoc);
				Globals.postCallFlowLogMsg("GameActivity.handleMoveAnimations, distance = " + distance);
			}

			//linearAnimationSlope = (placeYLoc-pickYLoc)/(placeXLoc-pickXLoc);
			//linearAnimationOffset = placeYLoc - linearAnimationSlope * placeXLoc;
			switch (Game.animationSpeed) {
				case Game.ANIMATION_SPEED_SLOW:
					numAnimationSteps = Math.max(4,(int) distance/10);
					break;
				case Game.ANIMATION_SPEED_DEFAULT:
					numAnimationSteps = Math.max(4,(int) distance/25);
					break;
				case Game.ANIMATION_SPEED_FAST:
					numAnimationSteps = Math.max(4,(int) distance/60);
					break;
				case Game.ANIMATION_SPEED_LIGHTNING_FAST:
					numAnimationSteps = 1;
					break;
				default:
					numAnimationSteps = 4;
					break;
			}
			iterAnimation = 0;
			hasAnimationStarted = true;
			isAnimationDone = false;
			board.hintPickSqIdx = 0;
			board.hintPlaceSqIdx = 0;
			myRunnableHandler.postDelayed(timerTaskAnimator, myTimerAnimatorClock);
		} else {
			//Globals.postCallFlowLogMsg("GameActivity.handleMoveAnimations()-continue animation\n");
			/* check if animation iterations are done, and if done, continue with the game */
			if (!isAnimationDone) {
				/* check if the board is still busy drawing, and don't do anything if it is*/
				if (!board.allowReDraw) {
					//Globals.postCallFlowLogMsg("GameActivity.handleMoveAnimations() iterAnimation="+iterAnimation+", numAnimationSteps="+numAnimationSteps);

					iterAnimation++;
					if (iterAnimation>numAnimationSteps) {
						isAnimationDone = true;
						myRunnableHandler.postDelayed(timerTaskAnimator, myTimerAnimationDone);
					} else {
						curXLoc = pickXLoc + (iterAnimation)*(placeXLoc-pickXLoc)/numAnimationSteps;
						curYLoc = pickYLoc + (iterAnimation)*(placeYLoc-pickYLoc)/numAnimationSteps;
						myGame.listOfChessPieces.get(myGame.chessBoardSqPieceIdx.get(board.pickSqIdx-1)).xLoc = curXLoc;
						myGame.listOfChessPieces.get(myGame.chessBoardSqPieceIdx.get(board.pickSqIdx-1)).yLoc = curYLoc;
						board.allowReDraw = true;
						board.isDrawLineForKillMove=false; // rule explaining aids
						numWrongPickInKillMode = 0; // rule explaining aids
						board.invalidate();
						myRunnableHandler.postDelayed(timerTaskAnimator, myTimerAnimatorClock);
					}

				}
				else {
					myRunnableHandler.postDelayed(timerTaskAnimator, myTimerAnimatorClock);
				}
			} else {
				if (!board.allowReDraw) {
					//Globals.postCallFlowLogMsg("GameActivity.handleMoveAnimations() Done, ready to swap turn..\n");
					/* Animation is done, continue with the game */
					myGame.movePiece(board.pickSqIdx, board.placeSqIdx);
					myGame.updateMoveArrays(board.pickSqIdx, board.placeSqIdx);
					checkForBlitzAchievementsToBeUnlocked();
					myGame.swapTurn();
					if (myGame.whoseTurn==ChessPiece.PLAYER1) { /* Player1 is always either AI or Online opponent */
						if (myGame.isP1AI) {
							matchState = States.MATCH_STATE_IN_GAME_COMPUTER_TURN;
						}
						else {
							matchState = States.MATCH_STATE_IN_GAME_THEIR_TURN;
						}
					}
					else {
						matchState = States.MATCH_STATE_IN_GAME_MY_TURN;
					}
					myGame.createListLegalPick();
					myGame.gameState = Game.GAMESTATE_WAITPICK;
					if (matchState != States.MATCH_STATE_IN_GAME_THEIR_TURN) { /* Do not initiate autokills/moves from here for online tournament
					the autokill moves will be initiated by the opponent's UE*/
						if (myGame.listLegalPick.size() == 1 && Game.autoSelectPieceInKillMove) {
							myGame.createListLegalPlace(myGame.listLegalPick.get(0));
							board.pickSqIdx = myGame.listLegalPick.get(0);
							board.touchSqIdx = myGame.listLegalPick.get(0);
							myGame.gameState = Game.GAMESTATE_WAITPLACE;
						}
						if (myGame.listLegalPick.size() == 1 && Game.autoPlaySingleKill) {
							if (!Game.autoSelectPieceInKillMove) {
								myGame.createListLegalPlace(myGame.listLegalPick.get(0));
								board.pickSqIdx = myGame.listLegalPick.get(0);
								board.touchSqIdx = myGame.listLegalPick.get(0);
								myGame.gameState = Game.GAMESTATE_WAITPLACE;
							}
							myGame.createListLegalPlace(board.pickSqIdx);
							if (myGame.listLegalPlace.size() == 1) {
								board.placeSqIdx = myGame.listLegalPlace.get(0);
								board.touchSqIdx = myGame.listLegalPlace.get(0);
								myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;
							}
						}

					}
					board.isViewInitDone = false;
					board.allowReDraw = true;
					board.invalidate();

					viewTimerCountdown.invalidate();
					myGame.resetGameTimer();
					startTime = System.currentTimeMillis();
					hasAnimationStarted = false;
					setCountdownTimerView(myGame.whoseTurn);

					if (myGame.whoseTurn == ChessPiece.PLAYER1 && myGame.isP1AI) {
                        if (myGame.gameState != Game.GAMESTATE_WAITHOLDPLACE) {
                            /*This if condition check for WAITHOLDPLACE is required to account for the fact that in previous part of this method
                            * there is a autoPlaySingleKill which will result in taking the turn for the AI already. running the perform on background thread
                             * will create a race condition with the play timer, which will act on the previously modified game state to waitholdplace*/
                            myThreadTaskAIMove = performOnBackgroundThread(threadTaskAI);
                        }
					    //Globals.postCallFlowLogMsg("GameActivity.handleMoveAnimations()-AI move background thread initiated\n");
						myRunnableHandler.postDelayed(timerTaskCountdown, myTimerCountdownClock);
						myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
						showTimer();
					}
					else if (myGame.whoseTurn == ChessPiece.PLAYER1 && !myGame.isP1AI) {
						/* This is for an online opponent, let us post data to the server */


						if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) { // This check may be redundant
							addMoveInfoToOutboxForOnlinePlayer(board.pickSqIdx,board.placeSqIdx);
							sendPreMovePingRequestToOnlinePlayer();

						}
						//Since this case is an online game, we don't start the play timers right away, we wait for a ping response
						//Globals.postCallFlowLogMsg("GameActivity.handleMoveAnimations()-data sent to online player\n");
					}
					else {
						// proceed to my turn
						if (myGame.isP1AI && hintButton != null) hintButton.setVisibility(View.VISIBLE);
						if (myGame.isP1AI && simButton != null && BuildConfig.DEBUG) simButton.setVisibility(View.VISIBLE);
						if (isSimulationMode && myGame.isP1AI) {
							performOnBackgroundThread(threadTaskSimPlayer2);
						}
						if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 && isOnlineGamingBotActive) { // take a short detour for online bot to do some actions
							if(!hasOnlineBotSentGoodLuckMessage) {
								if(isChatEnabledForOnlineOpponent) {
									sendChatMessage(getString(R.string.chat_message_v2_01_good_luck));
								}
								hasOnlineBotSentGoodLuckMessage=true;
							}
							else {
								if (!hasOnlineBotSentYoureGoodMessage) {
									int num1 = myGame.numPiecesAlive.get(0);
									int num2 = myGame.numPiecesAlive.get(1);
									if(num1+num2 < 20) { //if 12 pieces have been killed already
										if (num1-num2 > 5) { // and player 1 has 5 pieces more than us
											sendChatMessage(getString(R.string.chat_message_v2_10_youre_good));
											hasOnlineBotSentYoureGoodMessage=true;
										}
									}
								}
							}

							if (isPendingThanksReply) {
								sendChatMessage(getString(R.string.chat_message_v2_02_thanks));
								isPendingThanksReply=false;
							}
							if (isPendingGoodGameReply) {
								sendChatMessage(getString(R.string.chat_message_v2_05_good_game));
								isPendingGoodGameReply=false;
							}

							myThreadTaskBotMove = performOnBackgroundThread(threadTaskBot);
						}
						myRunnableHandler.postDelayed(timerTaskCountdown, myTimerCountdownClock);
						myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
						showTimer();

					}

				} else {
					myRunnableHandler.postDelayed(timerTaskAnimator, myTimerAnimatorClock);

				}
			}
		}
	}

	private void toggleSimulationMode() {
		isSimulationMode = !isSimulationMode;
		simButton.setText(isSimulationMode ? "SIM ON" : "SIM");
		simButton.setTextColor(isSimulationMode
				? android.graphics.Color.rgb(0, 210, 60)
				: getResources().getColor(R.color.semi_white, null));
		if (isSimulationMode && myGame != null && myGame.whoseTurn == ChessPiece.PLAYER2
				&& myGame.isP1AI && !myGame.isGameOver) {
			performOnBackgroundThread(threadTaskSimPlayer2);
		}
	}

	private void simulatePlayer2Move() {
		Game gameSnapshot = new Game(myGame);
		gameSnapshot.createListLegalPick();
		if (gameSnapshot.listLegalPick.isEmpty()) return;
		// Keep results in locals — never write board.pickSqIdx/placeSqIdx from background thread.
		// autoPlaySingleKill may commit P2's move and advance to P1's turn before this search
		// finishes; writing board coords from background would corrupt P1's state.
		byte bestPick = gameSnapshot.listLegalPick.get(0);
		gameSnapshot.createListLegalPlace(bestPick);
		byte bestPlace = gameSnapshot.listLegalPlace.get(0);

		double simS = 1.0; // default: full strength
		if (virtualPlayerDatabase != null) {
			for (VirtualPlayer vp : virtualPlayerDatabase.playerList) {
				if (vp.playerRank == 100) {
					simS = vp.playerStrength / VirtualPlayerDatabase.RATING_NORMALIZATION_SCALE;
					break;
				}
			}
		}
		android.util.Log.d("SimMode", "rank=100 strength=" + (int)(simS * 100) + "%");

		abTimedOut = false;
		long deadline = System.currentTimeMillis() + 5000L;
		for (int depth = 1; depth <= 7 && !abTimedOut; depth++) {
			if (depth > 2 && r.nextDouble() >= Math.pow(simS, depth - 2)) break;
			int[] result = abRoot(gameSnapshot, depth, deadline);
			if (!abTimedOut && result != null) {
				bestPick  = (byte) result[0];
				bestPlace = (byte) result[1];
			}
		}
		final byte finalPick  = bestPick;
		final byte finalPlace = bestPlace;
		runOnUiThread(() -> {
			// Guard: if autoPlaySingleKill already committed P2's move, the turn has advanced
			// to P1. Setting WAITHOLDPLACE here would corrupt P1's in-progress turn.
			if (myGame.whoseTurn == ChessPiece.PLAYER2 && !myGame.isGameOver) {
				int[] filtered = myGame.findAntiShuffleValidMove(finalPick, finalPlace);
				board.pickSqIdx  = (byte) filtered[0];
				board.placeSqIdx = (byte) filtered[1];
				board.touchSqIdx = (byte) filtered[1];
				myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;
			}
		});
	}

	private void takeMoveForBot() {
		// since we are a bot, for now just play a random move
		//myGame.createListLegalPick();
		//board.pickSqIdx = myGame.listLegalPick.get((byte) r.nextInt(myGame.listLegalPick.size()));
		//myGame.createListLegalPlace(board.pickSqIdx);
		//board.placeSqIdx = myGame.listLegalPlace.get((byte) r.nextInt(myGame.listLegalPlace.size()));
		//board.touchSqIdx = board.placeSqIdx;
		int sleepTimer1 = r.nextInt(1000)+1000;
		myGame.createListLegalPick();
		if (myGame.listLegalPick.size() != 0) {

			ArrayList<Byte> pickListGood = new ArrayList<Byte>();
			ArrayList<Byte> placeListGood = new ArrayList<Byte>();
			ArrayList<Boolean> getKillList = new ArrayList<Boolean>();
			ArrayList<Boolean> gameOverList = new ArrayList<Boolean>();
			ArrayList<Boolean> returnKillList = new ArrayList<Boolean>();
			/*pickListGood.clear();
			placeListGood.clear();
			getKillList.clear();
			returnKillList.clear();*/
			boolean forceRandomMove = false;

			if(virtualOpponent.playerOnlineRating < 799) {
				forceRandomMove = true;
			}

			/*if (myGame.listLegalPick.size() == 1) {
			//Globals.updateDebug1Msg("determineAIMove:pickList("+myGame.listLegalPick.toString()+",");
			myGame.createListLegalPlace(myGame.listLegalPick.get(0));
			Globals.updateDebug1Msg("determineAIMove:pickList("+myGame.listLegalPick.toString()+","+"placeList("+myGame.listLegalPlace.toString()+")\n");
			}*/
			boolean foundNonRandomMove = false;
			boolean myGameOver = false;
			boolean foundReturnKill = true;
			for (Byte pickSqIdx1_1 : myGame.listLegalPick) {
				myGame.createListLegalPlace(pickSqIdx1_1);
				for (Byte placeSqIdx1_1 : myGame.listLegalPlace) {
					myGameTemp1 = new Game(myGame);
					myGameTemp1.movePiece(pickSqIdx1_1, placeSqIdx1_1,true);
					myGameTemp1.updateMoveArrays(pickSqIdx1_1, placeSqIdx1_1);
					myGameTemp1.swapTurn();
					myGameTemp1.createListLegalPick();
					if (myGameTemp1.listLegalPick.size() != 0) {
						if (myGameTemp1.isKillMode) {
							foundNonRandomMove = true;
							pickListGood.add(pickSqIdx1_1);
							placeListGood.add(placeSqIdx1_1);
							getKillList.add(true);
							/*board.pickSqIdx = pickSqIdx1_1;
							board.placeSqIdx = placeSqIdx1_1;
							board.touchSqIdx = board.placeSqIdx;*/
							//Globals.updateDebug1Msg("determineAIMove: opponentList: " + myGameTemp1.listLegalPick.toString() + "\n");
							for (Byte pickSqIdx2_1 : myGameTemp1.listLegalPick) {
								myGameTemp1.createListLegalPlace(pickSqIdx2_1);
								for (Byte placeSqIdx2_1 : myGameTemp1.listLegalPlace) {
									myGameTemp2 = new Game(myGameTemp1);
									myGameTemp2.movePiece(pickSqIdx2_1, placeSqIdx2_1,true);
									myGameTemp2.updateMoveArrays(pickSqIdx2_1, placeSqIdx2_1);
									myGameTemp2.swapTurn();
									myGameTemp2.createListLegalPick();
									myGameOver = (myGameTemp2.listLegalPick.size() == 0);
									foundReturnKill = myGameTemp2.isKillMode;
								}
							}
							gameOverList.add(myGameOver);
							returnKillList.add(foundReturnKill);
						}
					}
				}
			}
			if (!foundNonRandomMove || forceRandomMove) {

			/* This part of the code has random logic */
				board.pickSqIdx = myGame.listLegalPick.get((byte) r.nextInt(myGame.listLegalPick.size()));
				myGame.createListLegalPlace(board.pickSqIdx);
				board.placeSqIdx = myGame.listLegalPlace.get((byte) r.nextInt(myGame.listLegalPlace.size()));
				board.touchSqIdx = board.placeSqIdx;
			} else {
				if (returnKillList.contains(false) || gameOverList.contains(true)) {
					for (int k=0;k<returnKillList.size();k++) {
						if (returnKillList.get(k) == false || gameOverList.get(k) == true) {
						/* Identified an opponent kill and an avoid kill move or win/stalemate move
						 * Pick this as the final move */
							board.pickSqIdx = pickListGood.get(k);
							myGame.createListLegalPlace(board.pickSqIdx);
							board.placeSqIdx = placeListGood.get(k);
							board.touchSqIdx = board.placeSqIdx;
						}
					}
				} else {
					/* Cannot avoid killing opponent piece once he kills, just pick a random entry from the good list */
					byte idx = (byte) r.nextInt(pickListGood.size());
					board.pickSqIdx = pickListGood.get(idx);
					myGame.createListLegalPlace(board.pickSqIdx);
					board.placeSqIdx = placeListGood.get(idx);
					board.touchSqIdx = board.placeSqIdx;
				}
			}

			myGame.gameState = Game.GAMESTATE_WAITHOLDPICK;

			if (myGame.listLegalPick.size() > 0) {
				try {
					Thread.sleep(sleepTimer1);
				} catch (Exception e) {
					counter = -10;

				}
			}

			myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;
		}


	}


	private void checkForBlitzAchievementsToBeUnlocked() {
		if (gameType == Globals.GAME_TYPE_ONLINE_1ON1) return; // PLAYER1 is opponent in online games
		if (virtualMe.playerRating <= Globals.CATEGORY_PROFESSIONAL_RATING_THRESHOLD) return;
		int kills = myGame.numConsecutiveKillsPlayer1;
		PlayGamesManager pgm = PlayGamesManager.getInstance();
		if (kills == 3)      pgm.unlockAchievement(this, getString(R.string.achievement_three_blitz));
		else if (kills == 5) pgm.unlockAchievement(this, getString(R.string.achievement_five_blitz));
		else if (kills == 7) pgm.unlockAchievement(this, getString(R.string.achievement_seven_blitz));
		else if (kills == 9) pgm.unlockAchievement(this, getString(R.string.achievement_nine_blitz));
	}

	private void setCountdownTimerView(byte whoseTurn) {
		if (whoseTurn == ChessPiece.PLAYER1) {
			viewTimerCountdown = ((TimerView) findViewById(R.id.countdown_timer_view_player1));
			((TimerView) findViewById(R.id.countdown_timer_view_player1)).setVisibility(View.VISIBLE);
			((TimerView) findViewById(R.id.countdown_timer_view_player2)).setVisibility(View.INVISIBLE);
		}
		else {
			viewTimerCountdown = ((TimerView) findViewById(R.id.countdown_timer_view_player2));
			((TimerView) findViewById(R.id.countdown_timer_view_player1)).setVisibility(View.INVISIBLE);
			((TimerView) findViewById(R.id.countdown_timer_view_player2)).setVisibility(View.VISIBLE);
		}
	}

	/** This method is called when online player needs to be sent new move data */
	private void addMoveInfoToOutboxForOnlinePlayer(byte pickSqIdx, byte placeSqIdx) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.addMoveInfoToOutboxForOnlinePlayer-(" + pickSqIdx + "," + placeSqIdx + ")\n");
		}

		myOnlineGameMessage = new OnlineGameMessage();
		myOnlineGameMessage.payloadHeader = PayloadHeader.PAYLOAD_HEADER_UPDATE_MOVE_INFO;
		myOnlineGameMessage.recipientPlayerId = myTournament.myOpponentPlayerIdx;
		myOnlineGameMessage.gameState = Game.GAMESTATE_WAITHOLDPLACE;
		movePacketId++;
		myOnlineGameMessage.packetId = movePacketId;
		myOnlineGameMessage.pickSqIdx = pickSqIdx;
		myOnlineGameMessage.placeSqIdx = placeSqIdx;

		myTournament.addOutboxTurnData(myOnlineGameMessage);

		showSpinner();
		myOnlineGameMessage = null;
	}

	/**
	 * This method will take the task of updating the game services with the next move, i.e. takeTurn
	 */
	private void takeTurn() {
		myRunnableHandler.postDelayed(timerTaskCountdown, myTimerCountdownClock + 1000);
		myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
		showTimer();
	}

	private void sendPayloadHeaderToOnlinePlayer(int payloadHeader) {
		// Online multiplayer not available
	}

	private void sendPreMovePingRequestToOnlinePlayer() {
		if (gameType != Globals.GAME_TYPE_ONLINE_1ON1) return;
		if (firebaseManager == null || firebaseGameId == null) return;

		OnlineGameMessage outbox = myTournament.getOutboxTurnData();
		if (outbox == null) return;

		String myId = firebaseManager.getUserId();
		if (myId == null || firebaseOpponentId == null) return;

		firebaseManager.sendMove(firebaseGameId, myId, outbox.pickSqIdx, outbox.placeSqIdx, firebaseOpponentId);
		myTournament.flushOnceOutboxTurnData();
		findViewById(R.id.gameProgressLayout).setVisibility(View.GONE);
		takeTurn();
	}

	private void sendPreMovePingResponseToOnlinePlayer() {
		// Online multiplayer not available
	}



	public void showTimer() {
		//Globals.postCallFlowLogMsg("GameActivity.showTimer() \n");
		viewTimerCountdown.updateTimerState(myGame.gameTimerFine, myGame.countDownTimerMax);
       	viewTimerCountdown.allowRedraw = true;
   		viewTimerCountdown.invalidate();
		//int minutes = 0;
		//int seconds = myGame.gameTimer % 60;
		//minutes = (int) ((double)myGame.gameTimer / 60);

		//((TextView) findViewById(R.id.countdown_timer_view_digital)).setText(minutes + ":" + seconds);
	}

	/* get AI */
	public int computeXLoc(byte sqIdx) {
		return ((sqIdx-1) % 8) * board.mySqWidth;
	}

	/* get AI */
	public int computeYLoc(byte sqIdx) {
		return (int) Math.floor((sqIdx-1)/8) * board.mySqWidth;
	}

	protected void determineAIMove_v2() {

		// Move Priority:
		// 1, find win
		// 2, avoid loss
		// 3, max kills in a row
		// 4, avoid return kill
		// 5, find best move with no kills in sight

		byte treeDepthAI = 0 ;
		byte MAX_TREE_DEPTH_AI = 2;

		

		ArrayList<Boolean> isWin = new ArrayList<Boolean>() ;
		ArrayList<Boolean> isLoss = new ArrayList<Boolean>() ;
		ArrayList<Boolean> isReturnKill = new ArrayList<Boolean>() ;
		ArrayList<Boolean> numReturnKillStreak = new ArrayList<Boolean>() ;
		ArrayList<Byte> numKillStreak = new ArrayList<Byte>() ;

		for (Byte pickSqIdx : myGame.listLegalPick) {
			myGame.createListLegalPlace(pickSqIdx);
			for (Byte placeSqIdx : myGame.listLegalPlace) {
				Game myGameLocal = new Game(myGame);
				MoveQualifier moveQualifier = new MoveQualifier();
				recursiveMoveQualifier(moveQualifier, myGameLocal, pickSqIdx, placeSqIdx, treeDepthAI, MAX_TREE_DEPTH_AI, true);
				isWin.add(moveQualifier.isWinningMove);
				isLoss.add(moveQualifier.isLosingMove);
				isReturnKill.add(moveQualifier.isReturnKill);
			}
		}
	}

	protected void recursiveMoveQualifier(MoveQualifier moveQualifier, Game myGameLocal, byte pickSqIdx, byte placeSqIdx, byte treeDepthAI, byte MAX_TREE_DEPTH_AI, boolean isAIMove) {
		treeDepthAI++ ;
		myGameLocal.movePiece(pickSqIdx, placeSqIdx,true);
		myGameLocal.updateMoveArrays(pickSqIdx, placeSqIdx);
		myGameLocal.swapTurn();
		myGameLocal.createListLegalPick();
		if (myGameLocal.isKillMode && isAIMove) {
			moveQualifier.isReturnKill = true;
		}

		if (myGameLocal.isGameOver && isAIMove) {
			moveQualifier.isWinningMove = true;
		}
		else if (myGameLocal.isGameOver && !isAIMove) {
			moveQualifier.isLosingMove = true;
		}



	}

	/** function to determine AI moves */
	protected void determineAIMove() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.determineAIMove(), gameState=" + decodeGameState(myGame.gameState));
		}
		/*try {
			Thread.sleep(10);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}*/

		/* ALGORITHM FOR MORE INTELLIGENT AI */
		/* Iterate over each legal pick/legal place pair */
		/* For every move that will result in a kill, record the number of kills for the opponent */
		/* For every kill move of the opponent, iterate over his kills and get the number of kills AI will need to make */
		/* Pick the kill route according to the smallest number of resulting kills for the AI*/
		boolean forceRandomMove;

		final double STRENGTH_MIN_RATIO = 1.0;

		int opponentRandomStrength = (int) ((((double)virtualOpponent.playerStrength + VirtualPlayerDatabase.RATING_NORMALIZATION_SCALE*STRENGTH_MIN_RATIO)/(1.0+STRENGTH_MIN_RATIO)));

		int randomInt = r.nextInt((int) VirtualPlayerDatabase.RATING_NORMALIZATION_SCALE+1);
		forceRandomMove = (randomInt>opponentRandomStrength);
		if (Globals.isEnabledLogs) {
			Globals.postDebugLogMsg("determineAIMove()|strength=" + virtualOpponent.playerStrength + ",opponentRandomStrength=" + opponentRandomStrength + ",randomInt=" + randomInt + ",forceRandomMove=" + forceRandomMove + "\n");
		}

		ArrayList<Byte> pickListGood = new ArrayList<Byte>();
		ArrayList<Byte> placeListGood = new ArrayList<Byte>();
		ArrayList<Boolean> getKillList = new ArrayList<Boolean>();
		ArrayList<Boolean> gameOverList = new ArrayList<Boolean>();
		ArrayList<Boolean> returnKillList = new ArrayList<Boolean>();
		/*pickListGood.clear();
		placeListGood.clear();
		getKillList.clear();
		returnKillList.clear();*/

		/*if (myGame.listLegalPick.size() == 1) {
			//Globals.updateDebug1Msg("determineAIMove:pickList("+myGame.listLegalPick.toString()+",");
			myGame.createListLegalPlace(myGame.listLegalPick.get(0));
			Globals.updateDebug1Msg("determineAIMove:pickList("+myGame.listLegalPick.toString()+","+"placeList("+myGame.listLegalPlace.toString()+")\n");
		}*/
		boolean foundNonRandomMove = false;
		boolean myGameOver = false;
		boolean foundReturnKill = true;
		for (Byte pickSqIdx1_1 : myGame.listLegalPick) {
			myGame.createListLegalPlace(pickSqIdx1_1);
			for (Byte placeSqIdx1_1 : myGame.listLegalPlace) {
				myGameTemp1 = new Game(myGame);
				myGameTemp1.movePiece(pickSqIdx1_1, placeSqIdx1_1,true);
				myGameTemp1.updateMoveArrays(pickSqIdx1_1, placeSqIdx1_1);
				myGameTemp1.swapTurn();
				myGameTemp1.createListLegalPick();
				if (myGameTemp1.listLegalPick.size() != 0) {
					if (myGameTemp1.isKillMode) {
						foundNonRandomMove = true;
						pickListGood.add(pickSqIdx1_1);
						placeListGood.add(placeSqIdx1_1);
						getKillList.add(true);
						/*board.pickSqIdx = pickSqIdx1_1;
						board.placeSqIdx = placeSqIdx1_1;
						board.touchSqIdx = board.placeSqIdx;*/
						//Globals.updateDebug1Msg("determineAIMove: opponentList: " + myGameTemp1.listLegalPick.toString() + "\n");
						for (Byte pickSqIdx2_1 : myGameTemp1.listLegalPick) {
							myGameTemp1.createListLegalPlace(pickSqIdx2_1);
							for (Byte placeSqIdx2_1 : myGameTemp1.listLegalPlace) {
								myGameTemp2 = new Game(myGameTemp1);
								myGameTemp2.movePiece(pickSqIdx2_1, placeSqIdx2_1,true);
								myGameTemp2.updateMoveArrays(pickSqIdx2_1, placeSqIdx2_1);
								myGameTemp2.swapTurn();
								myGameTemp2.createListLegalPick();
								myGameOver = (myGameTemp2.listLegalPick.size() == 0);
								foundReturnKill = myGameTemp2.isKillMode;
							}
						}
						gameOverList.add(myGameOver);
						returnKillList.add(foundReturnKill);
					}
				}
			}
		}
		if (!foundNonRandomMove || forceRandomMove) {

			/* This part of the code has random logic */
			board.pickSqIdx = myGame.listLegalPick.get((byte) r.nextInt(myGame.listLegalPick.size()));
			myGame.createListLegalPlace(board.pickSqIdx);
			board.placeSqIdx = myGame.listLegalPlace.get((byte) r.nextInt(myGame.listLegalPlace.size()));
			board.touchSqIdx = board.placeSqIdx;
		} else {
			if (returnKillList.contains(false) || gameOverList.contains(true)) {
				for (int k=0;k<returnKillList.size();k++) {
					if (returnKillList.get(k) == false || gameOverList.get(k) == true) {
						/* Identified an opponent kill and an avoid kill move or win/stalemate move
						 * Pick this as the final move */
						board.pickSqIdx = pickListGood.get(k);
						myGame.createListLegalPlace(board.pickSqIdx);
						board.placeSqIdx = placeListGood.get(k);
						board.touchSqIdx = board.placeSqIdx;
					}
				}
			} else {
					/* Cannot avoid killing opponent piece once he kills, just pick a random entry from the good list */
					byte idx = (byte) r.nextInt(pickListGood.size());
					board.pickSqIdx = pickListGood.get(idx);
					myGame.createListLegalPlace(board.pickSqIdx);
					board.placeSqIdx = placeListGood.get(idx);
					board.touchSqIdx = board.placeSqIdx;
			}
		}
		/*if (myGame.listLegalPick.size() == 1) {
			//Globals.updateDebug1Msg("determineAIMove(size=1msg):pickList("+myGame.listLegalPick.toString()+")\n");
			Globals.updateDebug1Msg("determineAIMove(size=1msg):other:" + foundNonRandomMove + "(" + pickListGood.toString() + "," + placeListGood.toString()
					+ "," + returnKillList.toString() + "," + gameOverList.toString() + "," +
					board.pickSqIdx + "," + board.placeSqIdx + ")\n");
		}*/

        /*Globals.postCallFlowLogMsg("determineAIMove():ReleasingBitmapResources for myGameTemp1, myGameTemp2\n");
        for (ChessPiece chessPiece : myGameTemp1.listOfChessPieces) {
            chessPiece.pieceImage.recycle();
        }
        for (ChessPiece chessPiece : myGameTemp2.listOfChessPieces) {
            chessPiece.pieceImage.recycle();
        }
        myGameTemp1 = null;
        myGameTemp2 = null;*/

		/*try {
			Thread.sleep(2);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}*/
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.determineAIMove, board.pickSqIdx=" + board.pickSqIdx + ", board.placeSqIdx=" + board.placeSqIdx);
		}
		if (delayBeforePlacingPiece==0) {
			board.touchSqIdx = board.placeSqIdx;
			myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;
		}
		else {
			myRunnableHandler.post(timerTaskAIMove);
		}
	}


	/* *************************************** */
	/* **** ALPHA-BETA AI (v3)                 */
	/* *************************************** */

	private volatile boolean abTimedOut;
	private static final int AB_WIN = 100_000;

	/** Alpha-beta negamax with iterative deepening. Replaces determineAIMove() at the call site. */
	protected void determineAIMove_v3() {
		// Clear any hint from the human's previous turn
		runOnUiThread(() -> {
			board.hintPickSqIdx = 0;
			board.hintPlaceSqIdx = 0;
			board.invalidate();
			if (hintButton != null) hintButton.setVisibility(View.INVISIBLE);
		});

		// Snapshot avoids logging noise (myGame.isGameAIObject=false logs every search call)
		// and prevents the search from touching myGame.listLegalPlace on the background thread.
		Game aiSnapshot = new Game(myGame);
		board.pickSqIdx = aiSnapshot.listLegalPick.get(0);
		aiSnapshot.createListLegalPlace(board.pickSqIdx);
		board.placeSqIdx = aiSnapshot.listLegalPlace.get(0);

		double s = virtualOpponent.playerStrength / VirtualPlayerDatabase.RATING_NORMALIZATION_SCALE;
		abTimedOut = false;
		long deadline = System.currentTimeMillis() + 3000L;
		long searchStart = System.currentTimeMillis();
		int depthReached = 0;
		for (int depth = 1; depth <= 7 && !abTimedOut; depth++) {
			// Depth 1+2 always run. Beyond that: P(reach depth d) = s^(d-2). Stronger players go deeper.
			if (depth > 2 && r.nextDouble() >= Math.pow(s, depth - 2)) break;
			int[] result = abRoot(aiSnapshot, depth, deadline);
			if (!abTimedOut && result != null) {
				board.pickSqIdx = (byte) result[0];
				board.placeSqIdx = (byte) result[1];
				depthReached = depth;
			}
		}
		android.util.Log.d("AISearch", "strength=" + (int)(s*100) + "% depth=" + depthReached
				+ " timedOut=" + abTimedOut
				+ " ms=" + (System.currentTimeMillis() - searchStart));

		// Apply anti-shuffle filter to the chosen move
		int[] filtered = myGame.findAntiShuffleValidMove(board.pickSqIdx, board.placeSqIdx);
		board.pickSqIdx  = (byte) filtered[0];
		board.placeSqIdx = (byte) filtered[1];

		// Show hint button now that it's the human's turn (vs-AI games only)
		if (myGame.isP1AI) {
			runOnUiThread(() -> { if (hintButton != null) hintButton.setVisibility(View.VISIBLE); });
		}

		board.touchSqIdx = board.placeSqIdx;
		if (delayBeforePlacingPiece == 0) {
			board.touchSqIdx = board.placeSqIdx;
			myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;
		} else {
			myRunnableHandler.post(timerTaskAIMove);
		}
	}

	/** Root search: returns [pick, place, bestScore, secondBestScore], or null if timed out. */
	private int[] abRoot(Game game, int maxDepth, long deadline) {
		int bestScore = -(AB_WIN + 1);
		int secondBestScore = -(AB_WIN + 1);
		int bestPick = -1, bestPlace = -1;
		for (Byte pick : new ArrayList<>(game.listLegalPick)) {
			if (abTimedOut) break;
			game.createListLegalPlace(pick);
			for (Byte place : new ArrayList<>(game.listLegalPlace)) {
				if (abTimedOut) break;
				Game child = new Game(game);
				child.movePiece(pick, place, true);
				child.updateMoveArrays(pick, place);
				child.swapTurn();
				child.createListLegalPick();
				int score = child.isGameOver ? -AB_WIN
						: -abSearch(child, maxDepth - 1, -(AB_WIN + 1), -bestScore, deadline);
				if (!abTimedOut && score > bestScore) {
					secondBestScore = bestScore;
					bestScore = score;
					bestPick = pick;
					bestPlace = place;
				} else if (!abTimedOut && score > secondBestScore) {
					secondBestScore = score;
				}
			}
		}
		return (abTimedOut || bestPick == -1) ? null : new int[]{bestPick, bestPlace, bestScore, secondBestScore};
	}

	/** Negamax alpha-beta. Score is always from the perspective of the player to move. */
	private int abSearch(Game game, int depth, int alpha, int beta, long deadline) {
		if (System.currentTimeMillis() > deadline) { abTimedOut = true; return 0; }
		if (game.isGameOver) return AB_WIN; // current player has no moves → wins in antichess
		if (depth == 0) return abEval(game);
		for (Byte pick : new ArrayList<>(game.listLegalPick)) {
			game.createListLegalPlace(pick);
			for (Byte place : new ArrayList<>(game.listLegalPlace)) {
				Game child = new Game(game);
				child.movePiece(pick, place, true);
				child.updateMoveArrays(pick, place);
				child.swapTurn();
				child.createListLegalPick();
				int score = -abSearch(child, depth - 1, -beta, -alpha, deadline);
				if (abTimedOut) return 0;
				if (score > alpha) alpha = score;
				if (alpha >= beta) return alpha;
			}
		}
		return alpha;
	}

	/** Piece-count evaluation from current player's perspective. Fewer own pieces = better in antichess.
	 *  Bonus for own pieces that are en prise (opponent can capture them next turn — those pieces are as good as gone). */
	private int abEval(Game game) {
		int own = 0, opp = 0, enPrise = 0;
		for (ChessPiece p : game.listOfChessPieces) {
			if (!p.isAlive) continue;
			if (p.pieceOwner == game.whoseTurn) {
				own++;
				byte loc = p.pieceLocation;
				for (ChessPiece op : game.listOfChessPieces) {
					if (op.isAlive && op.pieceOwner != game.whoseTurn && op.listKills.contains(loc)) {
						enPrise++;
						break;
					}
				}
			} else {
				opp++;
			}
		}
		// en prise pieces are effectively already captured — weight them double
		return opp - own + enPrise * 2;
	}

	/** Converts a square index (1-64) to chess notation e.g. 1→"a1", 64→"h8". */
	private String squareName(int sq) {
		return "" + (char)('a' + (sq - 1) % 8) + ((sq - 1) / 8 + 1);
	}

	/* *************************************** */
	/* **** HINT SYSTEM                        */
	/* *************************************** */

	private static final int HINT_WIN           = 4;
	private static final int HINT_STRONG        = 3;
	private static final int HINT_ESCAPE_CHAIN  = 2;
	private static final int HINT_AVOID_CAPTURE = 1;
	private static final int HINT_WEAK          = 0;

	private void onHintButtonClicked() {
		if (myGame == null || myGame.whoseTurn != ChessPiece.PLAYER2) return;
		SharedPreferences prefs = getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
		int bank     = myLocalDB.getSecureCoinsInTheBank(prefs, 1);
		int winnings = myLocalDB.getSecureCoinWinnings(prefs, 1);
		if (bank + winnings < HINT_COST) {
			android.widget.Toast.makeText(this, "Not enough coins for a hint (need " + HINT_COST + ")", android.widget.Toast.LENGTH_SHORT).show();
			return;
		}
		hintButton.setVisibility(View.INVISIBLE);
		isHintSearchRunning = true;
		final Game snapshot = new Game(myGame);
		new Thread(() -> {
			abTimedOut = false;
			long deadline = System.currentTimeMillis() + 5000L;
			int[] best = null;
			int hintDepthReached = 0;
			long hintStart = System.currentTimeMillis();
			for (int depth = 1; depth <= 7 && !abTimedOut; depth++) {
				int[] result = abRoot(snapshot, depth, deadline);
				if (!abTimedOut && result != null) { best = result; hintDepthReached = depth; }
			}
			android.util.Log.d("HintSearch", "depth=" + hintDepthReached
					+ " score=" + (best != null ? best[2] : "null")
					+ " timedOut=" + abTimedOut
					+ " ms=" + (System.currentTimeMillis() - hintStart));

			final int[] move = best;
			if (move == null) {
				runOnUiThread(() -> { isHintSearchRunning = false; hintButton.setVisibility(View.VISIBLE); });
				return;
			}

			final int category = classifyHintMove(snapshot, move);

			runOnUiThread(() -> {
				if (category == HINT_WEAK) {
					new android.app.AlertDialog.Builder(GameActivity.this)
							.setTitle("No Useful Move Found")
							.setMessage("No move was found that improves your position. Save your coins.")
							.setPositiveButton("OK", (d, w) -> {
								isHintSearchRunning = false;
								hintButton.setVisibility(View.VISIBLE);
							})
							.setOnCancelListener(d -> {
								isHintSearchRunning = false;
								hintButton.setVisibility(View.VISIBLE);
							})
							.show();
					return;
				}

				String title;
				String message;
				switch (category) {
					case HINT_WIN:
						title   = "Winning Move Found!";
						message = "A forced winning sequence exists from this position.";
						break;
					case HINT_STRONG:
						title   = "Strong Move Found";
						message = hintStrengthMessage(move[2]);
						break;
					case HINT_ESCAPE_CHAIN:
						title   = "Escape Move Found";
						message = "Move found that breaks you out of a forced capture sequence.";
						break;
					default: // HINT_AVOID_CAPTURE
						title   = "Defensive Move Found";
						message = "Move found that avoids having to capture your opponent's piece.";
						break;
				}
				message += "\n\nUse " + HINT_COST + " coins to reveal it?";

				new android.app.AlertDialog.Builder(GameActivity.this)
						.setTitle(title)
						.setMessage(message)
						.setPositiveButton("Use " + HINT_COST + " coins", (d, w) -> {
							int fromBank     = Math.min(HINT_COST, bank);
							int fromWinnings = Math.max(0, HINT_COST - fromBank);
							myLocalDB.writeSecureCoins(prefs, bank - fromBank, winnings - fromWinnings);
							applyHint(move);
							isHintSearchRunning = false;
						})
						.setNegativeButton("Cancel", (d, w) -> {
							isHintSearchRunning = false;
							hintButton.setVisibility(View.VISIBLE);
						})
						.setOnCancelListener(d -> {
							isHintSearchRunning = false;
							hintButton.setVisibility(View.VISIBLE);
						})
						.show();
			});
		}).start();
	}

	private int classifyHintMove(Game snapshot, int[] move) {
		if (move[2] >= AB_WIN) return HINT_WIN;

		boolean player2WasInKillMode = snapshot.isKillMode;

		Game test = new Game(snapshot);
		test.movePiece((byte) move[0], (byte) move[1], true);
		test.updateMoveArrays((byte) move[0], (byte) move[1]);
		test.swapTurn();
		test.createListLegalPick();

		// Opponent forced to capture your piece next turn
		if (test.isKillMode) return HINT_STRONG;

		// Check whether Player2's pieces currently have kills (approximation of next-turn kill mode)
		boolean player2HasKills = false;
		for (ChessPiece p : test.listOfChessPieces) {
			if (p.isAlive && p.pieceOwner == ChessPiece.PLAYER2 && !p.listKills.isEmpty()) {
				player2HasKills = true;
				break;
			}
		}

		if (!player2HasKills) {
			// Player2 won't be forced to capture on the next turn
			return player2WasInKillMode ? HINT_ESCAPE_CHAIN : HINT_AVOID_CAPTURE;
		}

		return HINT_WEAK;
	}

	private String hintStrengthMessage(int score) {
		if (score >= 8) return "Opponent is forced into a long capture chain.";
		if (score >= 4) return "Opponent is forced to take multiple of your pieces.";
		return "Opponent is forced to capture your piece.";
	}

	private void applyHint(int[] move) {
		runOnUiThread(() -> {
			board.hintPickSqIdx  = (byte) move[0];
			board.hintPlaceSqIdx = (byte) move[1];
			board.invalidate();
		});
	}

	/* *************************************** */
	/* **** PLAY TIMER HANDLER FUNCTION        */
	/* *************************************** */
	public void handlePlayTimer() {
		/*Globals.postCallFlowLogMsg("GameActivity.handlePlayTimer(" + myGame.getGameStateString() + ", whoseTurn="+myGame.whoseTurn+")");
		Globals.postDebugLogMsg("GameActivity.handlePlayTimer -- listLegalPick: " + myGame.listLegalPick.toString() + "\n" +
				"listLegalPlace: " + myGame.listLegalPlace.toString() + "\n");*/

		/*Need to process inbox turn data only for 1on1 multiplayer games or cups*/
		if ((gameType==Globals.GAME_TYPE_ONLINE_1ON1 || gameType==Globals.GAME_TYPE_ONLINE_TOURNAMENT) && (myTournament.isInboxTurnDataPending)) {
			// We have either a tournament match status update, or we have move info available
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("GameActivity.handlePlayTimer():Checking Inbox for TurnData\n");
			}
			//inboxTurnData = new OnlineGameMessage();
			inboxTurnData = myTournament.getInboxTurnData();
			if (inboxTurnData != null) {
				if (inboxTurnData.payloadHeader == PayloadHeader.PAYLOAD_HEADER_UPDATE_MOVE_INFO) { /*Received move info from opponent*/
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogMsg("GameActivity.handlePlayTimer():RX MSG with inboxTurnData.payloadHeader == PayloadHeader.PAYLOAD_HEADER_UPDATE_MOVE_INFO, pickSqIdx=" + inboxTurnData.pickSqIdx
								+ ", placeSqIdx=" + inboxTurnData.placeSqIdx);
					}
					board.pickSqIdx  = board.remapOpponentSquare(inboxTurnData.pickSqIdx);
					board.placeSqIdx = board.remapOpponentSquare(inboxTurnData.placeSqIdx);
					myGame.gameState = inboxTurnData.gameState;
				}
				myTournament.flushOnceInboxTurnData(); /*Current message successfully handled, so purge it*/
				inboxTurnData = null;
			}
		}

		if (myGame.isGameOver) {
			myGame.gameState = Game.GAMESTATE_WAITHOLD;
			handleGameOver();
		}
		switch (myGame.gameState) {
			case Game.GAMESTATE_WAITPICK:
			case Game.GAMESTATE_WAITPLACE:
	        	myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
	        	curTime = System.currentTimeMillis();
	        	myGame.gameTimerFine = curTime-startTime;
	        	break;
			case Game.GAMESTATE_WAITHOLDPICK:
				if (isLegalPick(board.pickSqIdx)) {
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogMsg("GameActivity.handlePlayTimer() - Legal Pick Made\n");
					}
					myGame.createListLegalPlace(board.pickSqIdx);
					myGame.gameState = Game.GAMESTATE_WAITPLACE;
					board.allowReDraw = true;
					board.invalidate();
					/*For online game, send unreliable message on pick square*/
					if (myGame.whoseTurn==ChessPiece.PLAYER2) { //Only if my turn i can send pick sq data to online player
						if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
							sendPickSqDataToOnlinePlayer(board.pickSqIdx);
						}
					}
				} else {
					/*if (myLocalDB.isShowMoveWarningsInGame && (curTime-lastMsgTime)>5000) {
						if (myGame.whoseTurn == ChessPiece.PLAYER2) {
							if (!myGame.isChessBoardSqEmpty.get(board.pickSqIdx-1)) {
								Toast.makeText(this,R.string.msg_you_cannot_move_that_piece,Toast.LENGTH_LONG).show();
								lastMsgTime = System.currentTimeMillis();
							}
						}
					}*/
					myGame.gameState = Game.GAMESTATE_WAITPICK;
				}
				myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
	        	break;
			case Game.GAMESTATE_WAITHOLDPLACE:
				if (isLegalPick(board.placeSqIdx)) { /*This condition is added in order to undo/swap the pick if same piece is selected or another piece is selected*/
					board.pickSqIdx = board.placeSqIdx;
					myGame.createListLegalPlace(board.pickSqIdx);
					myGame.gameState = Game.GAMESTATE_WAITPLACE;
					board.allowReDraw = true;
					board.invalidate();
					/*For online game, send unreliable message on pick square*/
					if (myGame.whoseTurn==ChessPiece.PLAYER2) { //Only if my turn i can send pick sq data to online player
						if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
							sendPickSqDataToOnlinePlayer(board.pickSqIdx);
						}
					}
				} else {
					myGame.createListLegalPlace(board.pickSqIdx); /* added on 2/2 in anticipation that for online opponent
					this information will not be available, since it will not go through WAITPLACE state, and comes directly
					to WAITHOLDPLACE */
					if (isLegalPlace(board.placeSqIdx)){
						myGame.gameState=Game.GAMESTATE_WAITHOLD;
			        	myRunnableHandler.removeCallbacks(timerTaskCountdown);
			        	myRunnableHandler.removeCallbacks(timerTaskPlay);
			        	hasAnimationStarted=false;
			        	myRunnableHandler.postDelayed(timerTaskAnimator, myTimerAnimatorClock);
					}
					else {
						/*if (myGame.whoseTurn == ChessPiece.PLAYER2 && myLocalDB.isShowMoveWarningsInGame && (curTime-lastMsgTime)>5000) {
							if (myGame.isKillMode) {
								Toast.makeText(this,R.string.msg_you_must_capture_piece,Toast.LENGTH_LONG).show();
							}
							else {
								Toast.makeText(this,R.string.msg_you_must_place_on_blue_square,Toast.LENGTH_LONG).show();
							}
							lastMsgTime = System.currentTimeMillis();
						}*/
						myGame.gameState = Game.GAMESTATE_WAITPLACE;
			        	myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
					}
				}
				break;
			case Game.GAMESTATE_WAITHOLD:
				break;
			default:
				break;
		}

		if (myGame.whoseTurn == ChessPiece.PLAYER2) {
			if (myGame.numPiecesAlive.get(0)+myGame.numPiecesAlive.get(1) > myGame.THRESHOLD_LESS_MORE_PIECES_FOR_FORCE_DRAW) {
				if (		myGame.numConsecutiveNonKillMoves >= Game.NUM_CONSECUTIVE_NON_KILL_MOVES_BEFORE_FIRST_FORCE_DRAW_MESSAGE_MORE_PIECES  && !myGame.wasFirstForceDrawMessageShown
						||  myGame.numConsecutiveNonKillMoves >= Game.NUM_CONSECUTIVE_NON_KILL_MOVES_BEFORE_SECOND_FORCE_DRAW_MESSAGE_MORE_PIECES && !myGame.wasSecondForceDrawMessageShown) {
					showOptionToDrawGame();
				}
			}
			else {
				if (		myGame.numConsecutiveNonKillMoves >= Game.NUM_CONSECUTIVE_NON_KILL_MOVES_BEFORE_FIRST_FORCE_DRAW_MESSAGE_LESS_PIECES  && !myGame.wasFirstForceDrawMessageShown
						||  myGame.numConsecutiveNonKillMoves >= Game.NUM_CONSECUTIVE_NON_KILL_MOVES_BEFORE_SECOND_FORCE_DRAW_MESSAGE_LESS_PIECES && !myGame.wasSecondForceDrawMessageShown) {
					showOptionToDrawGame();
				}
			}
		}

	}

	/* Checks if the current picked up piece is a legal piece or not */
	public boolean isLegalPick(byte touchSqIdx) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.isLegalPick(" + touchSqIdx + " in " + myGame.listLegalPick.toString() + ")\n");
		}
		return(myGame.listLegalPick.contains(touchSqIdx));
	}

	/* Checks if the current touched square is a legal place or not */
	public boolean isLegalPlace(byte touchSqIdx) {
		//Globals.postCallFlowLogMsg("GameActivity.isLegalPlace()\n");
		return(myGame.listLegalPlace.contains(touchSqIdx));
	}

	/* AutoPlay on expired timer */
	public void handleExpiredTimer() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.handleExpiredTimer(" + myGame.getGameStateString() + ")\n");
		}

		/* first dismiss timers */
		disableAllTimers();

		/* If the match state is IN_GAME_THEIR_TURN we are waiting for online opponent to move, so we don't really
		 * do anything with the expired timer. The expired timer implementation on the opponents UE side will take
		 * care of issuing the random move. On our side we just use the handleExpiredTimer to get a clue that we
		 * have hit an expiredTimer, but it's really not doing anything */
		/*Globals.postCallFlowLogMsg("handleExpiredTimer():myGame.listLegalPick="+myGame.listLegalPick.toString()+
				"myGame.listLegalPlace="+myGame.listLegalPlace.toString()+"\n");*/
		switch (myGame.gameState) {

			case Game.GAMESTATE_WAITPICK:
			case Game.GAMESTATE_WAITHOLDPICK:
				//Globals.postCallFlowLogMsg("handleExpiredTimer()-playing random move-GAMESTATE_WAITPICK\n");
				if (myGame.listLegalPick.size() == 0) {
					freezeGame();
					break;
				}
				board.pickSqIdx = myGame.listLegalPick.get((byte) r.nextInt(myGame.listLegalPick.size()));
				myGame.createListLegalPlace(board.pickSqIdx);
				if (myGame.listLegalPlace.size() == 0) {
					freezeGame();
					break;
				}
				board.placeSqIdx = myGame.listLegalPlace.get((byte) r.nextInt(myGame.listLegalPlace.size()));
				board.touchSqIdx = board.placeSqIdx;
                /*Globals.postDebugLogMsg("handleExpiredTimer():Game.GAMESTATE_WAITPICK :: myGame.listLegalPick="+myGame.listLegalPick.toString()+",board.pickSqIdx="+board.pickSqIdx+
                        "board.placeSqIdx="+board.placeSqIdx+"\n");*/
				myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;

                myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
                break;
			case Game.GAMESTATE_WAITPLACE:
			case Game.GAMESTATE_WAITHOLDPLACE:
				myGame.createListLegalPlace(board.pickSqIdx);
				if (myGame.listLegalPlace.size() == 0) {
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogErrorMsg("handleExpiredTimer():*FATAL*:myGame.listLegalPick=" + myGame.listLegalPick.toString() + ",board.pickSqIdx=" + board.pickSqIdx +
								",myGame.listLegalPlace=" + myGame.listLegalPlace + "\n");
					}
					freezeGame();
					break;
				}
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("handleExpiredTimer()-playing random move-GAMESTATE_WAITPLACE\n");
				}

				board.placeSqIdx = myGame.listLegalPlace.get((byte) r.nextInt(myGame.listLegalPlace.size()));
				board.touchSqIdx = board.placeSqIdx;
				myGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;

                myRunnableHandler.postDelayed(timerTaskPlay, myTimerPlayClock);
                break;
			default:
				break;
		}

	}

	/* Thread that will be used to execute AI moves */
	public static Thread performOnBackgroundThread(final Runnable runnable) {
	    final Thread myThread = new Thread() {
	        @Override
	        public void run() {
	    		//Globals.postCallFlowLogMsg("GameActivity.performOnBackgroundThread()\n");

	            try {
	                runnable.run();
	            } finally {

	            }
			}
	    };
		myThread.start();
	    return myThread;
	}

	@Override
	public void onRestart() {
		super.onRestart();
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onRestart()\n");
		}
		retrieveGamePlayOptions();
		board.isOrientationChanged = true;
		board.invalidate();
	}

	@Override
	public void onResume() {
		super.onResume();
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onResume()\n");
		}
	}


	@Override
	public void onBackPressed() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onBackPressed()" + countBackPressed + "\n");
		}
		setNavigationViewOptions();
		if (screenMode == SCREEN_TOURNAMENT_VIEW_8PLAYER || screenMode == SCREEN_TOURNAMENT_VIEW_2PLAYER) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("GameActivity.onBackPressed():screenMode == SCREEN_TOURNAMENT_VIEW_8PLAYER || screenMode == SCREEN_TOURNAMENT_VIEW_2PLAYER\n");
			}
			super.onBackPressed();
			return;
		}
		if (matchState == States.MATCH_STATE_NOT_STARTED) {
			if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
				leaveRoom();
			}
			super.onBackPressed();
			Toast.makeText(GameActivity.this, "online game search cancelled", Toast.LENGTH_SHORT).show();
        	return;

		}
		if (!myGame.isGameOver) {
			idDialogInterfaceGeneral = ID_DIALOG_INTERFACE_BACK_PRESSED;
			if (isOnlineGamingBotActive) { //when we press the back button, we want to take manual control of the game
				isOnlineGamingBotActive = false;
			}
			if (gameType == Globals.GAME_TYPE_PRACTICE) {
				showDialogInterfaceGeneral(R.string.ask_user_if_abandon_practice_game,R.string.Yes,R.string.No,-1);
			}
			else {
				if (myGame.numPiecesAlive.get(0) + myGame.numPiecesAlive.get(1) > 29) { // if > 29 pieces are alive, then we will draw on abandon
					showDialogInterfaceGeneral(R.string.ask_user_if_abandon_game_for_draw,R.string.Yes,R.string.No,-1);
				}
				else {
					showDialogInterfaceGeneral(R.string.ask_user_if_abandon_game,R.string.Yes,R.string.No,-1);
				}
			}
		}
		else { // if game is over don't let user press back button, allow transition to the tournament screen
			if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_1ON1){
				if (wasAdShowAttempted) {
					super.onBackPressed();
				}
				else {
					finishButtonAction();
				}
			}
		}
	}

	@Override
	public void onPause() {
		super.onPause();
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onPause()\n");
		}
	    /*if (!myGame.isGameOver) {
	    	endGameForceResign();
	    }
	    else {
	    	disableAllTimers();
	    }*/
	}

	@Override
	public void onDestroy() {
	    /*
	     * Notify the system to finalize and collect all objects of the
	     * application on exit so that the process running the application can
	     * be killed by the system without causing issues. NOTE: If this is set
	     * to true then the process will not be killed until all of its threads
	     * have closed.
	     */

		releaseViewObjects();

		leaveRoom();

		if (firebaseManager != null) {
			firebaseManager.cancelGameListener();
			firebaseManager.cancelSearch();
		}

		myLocalDB = null;


		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onDestroy()\n");
		}

		timerTaskCountdown = null;
		timerTaskPlay = null;
		threadTaskAI = null;
		threadTaskBot = null;
		threadTaskSimPlayer2 = null;
		threadTaskStartGame = null;
		timerTaskAnimator = null;
		timerTaskOfflineTournamentCreator = null;
		timerTaskEndTournamentHandler = null;
		timerTaskOfflineTournamentHandler = null;
		timerTaskOfflineMatchStarter = null;
		timerTaskOnlineTournamentCreator = null;
		timerTaskOnlineTournamentHandler = null;

		System.gc();
		super.onDestroy();

	}

	private void releaseViewObjects() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.releaseViewObjects");
		}
		if (myGame != null) {
			for (ChessPiece chessPiece : myGame.listOfChessPieces) {
				if(chessPiece != null) { // The null check is to cover for tournament screen itself being destroyed
					if (chessPiece.pieceImage != null) {
						chessPiece.pieceImage.recycle();
					}
				}
			}
		}
		if (board != null) {
			if (board.imageChessBoard != null) {
				// The null check is to cover for tournament screen itself being destroyed
				board.imageChessBoard.recycle();
			}
			board.destroyDrawingCache();
			board = null;

		}
		myTournament = null;
		myGame = null;

		viewTimerCountdown = null;
		findViewById(R.id.countdown_timer_view_player1).destroyDrawingCache();
		findViewById(R.id.countdown_timer_view_player2).destroyDrawingCache();

		findViewById(R.id.view_info_player1).destroyDrawingCache();
		findViewById(R.id.view_info_player2).destroyDrawingCache();
		findViewById(R.id.view_stats_update).destroyDrawingCache();

	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onCreateOptionsMenu()\n");
		}
		// Inflate the menu; this adds items to the action bar if it is present.
		//getMenuInflater().inflate(R.menu.activity_game, menu);
		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		if (Globals.isEnabledLogs) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("GameActivity.onOptionsItemSelected()\n");
			}
		}
		switch (item.getItemId()) {
		case android.R.id.home:
			// This ID represents the Home or Up button. In the case of this
			// activity, the Up button is shown. Use NavUtils to allow users
			// to navigate up one level in the application structure. For
			// more details, see the Navigation pattern on Android Design:
			//
			// http://developer.android.com/design/patterns/navigation.html#up-vs-back
			//
			NavUtils.navigateUpFromSameTask(this);
			return true;
		}
		return super.onOptionsItemSelected(item);
	}

	/* This function handles end of game */
	private void handleGameOver() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.handleGameOver");
		}
		disableAllTimers();
		((TimerView) findViewById(R.id.countdown_timer_view_player1)).setVisibility(View.INVISIBLE);
		((TimerView) findViewById(R.id.countdown_timer_view_player2)).setVisibility(View.INVISIBLE);
		((TextView) findViewById(R.id.view_winner)).setVisibility(View.VISIBLE);
    	if (myGame.gameResult==Game.GAMERESULT_DRAW) {
			((TextView) findViewById(R.id.view_winner)).setText(getString(R.string.msg_game_result_draw));
		}
		else if (myGame.gameResult == Game.GAMERESULT_LOSS) {
			((TextView) findViewById(R.id.view_winner)).setText(getString(R.string.msg_game_result_lose));
		}
		else {
			((TextView) findViewById(R.id.view_winner)).setText(getString(R.string.msg_game_result_win));
		}

        scoreObj = new Score();
		scoreObj.gameResult = myGame.gameResult;
		scoreObj.gameType = gameType;
		scoreObj.gameLevel = virtualMe.playerLevel;
		if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1  || gameType == Globals.GAME_TYPE_PRACTICE || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
			scoreObj.virtualPlayerA = virtualMe;
			scoreObj.virtualPlayerB = virtualOpponent;
		}
		else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
			scoreObj.virtualPlayerA = virtualMe;
			scoreObj.virtualPlayerB = virtualOpponent;
		}
		else {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogErrorMsg("GameActivity.handleGameOver(), gameType=" + gameType + ", is not handled");
			}
			return;
		}

		/*finish the match for online games*/
		/*If the match is still active, then finish it*/
		/* This section disabled, since we are implementing "Play Again" feature
		if (gameType == Globals.GAME_TYPE_ONLINE_1ON1) {
			if (myRoom.getStatus() == Room.ROOM_STATUS_ACTIVE) {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.handleGameOver(), finishing online match, it is still active");
				}
				leaveRoom();
			}
		}
		*/

		int winner=Tournament.PLAYER_IDX_NONE;
		if (myGame.gameResult == Game.GAMERESULT_WIN) {
			winner = myTournament.myPlayerIdx;
		}
		else if (myGame.gameResult == Game.GAMERESULT_LOSS) {
			winner = myTournament.myOpponentPlayerIdx;
		}
		else {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogErrorMsg("GameActivity.handleGameOver()-There is nothing but WIN or LOSS, why am I here?");
			}
		}

		//Check for score tampering before moving on to update all stats
		if (myLocalDB.isSharedPreferencesTamperedWith(this)) {
			Toast.makeText(this, R.string.scoreTampering, Toast.LENGTH_LONG).show();
		}

		/*update coins for single games, since there is need to only update coins once*/
		if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_1ON1) {
			if (myGame.gameResult == Game.GAMERESULT_WIN) {
				CoinManager.addCoinWinnings(this, myLocalDB, virtualMe, gameType);
			}
			else if (myGame.gameResult == Game.GAMERESULT_DRAW) {
				CoinManager.restoreCoins(this, myLocalDB, virtualMe, gameType);
			}
			else {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("GameActivity.handleGameOver(), no coins being added since player lost");
				}
			}
		}

		// Settle Firebase wager and update game status in Firestore
		if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 && firebaseGameId != null && firebaseManager != null) {
			firebaseGameEnded = true;
			String myId = firebaseManager.getUserId();
			if (myId != null) {
				if (myGame.gameResult == Game.GAMERESULT_WIN) {
					awardWagerCoins();
					firebaseManager.updateGameStatus(firebaseGameId, "completed", myId);
				} else if (myGame.gameResult == Game.GAMERESULT_LOSS) {
					firebaseManager.updateGameStatus(firebaseGameId, "completed", firebaseOpponentId);
				} else {
					// Draw: restore the wager to both sides (each gets their own back)
					awardWagerCoins(); // give back my wager (opponent gets theirs back locally on their device)
					firebaseManager.updateGameStatus(firebaseGameId, "completed", null);
				}
			}
			firebaseManager.cancelGameListener();
		}
		else if (gameType == Globals.GAME_TYPE_PRACTICE) {
			if (myGame.whichPlayerResigned == ChessPiece.PLAYER_NONE) { // If user didn't just resign from the game, then give him 50 coins for playing the practice game
				CoinManager.addCoinWinnings(this, myLocalDB, virtualMe, gameType);
			}
		}


		if (myTournament.myMatchIdx != Tournament.MATCH_IDX_NONE) {
			myTournament.recordMatchFinshInfo(myTournament.myMatchIdx, winner);
		}

		updateScore();

		// once all scores and coins have been written, update here to get the latest keys into myLocalDB
		myLocalDB.update(this);
		if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
			virtualPlayerDatabase.update(this, myLocalDB);
		}



		myLocalDB.writeSecureIsGameInProgress(this, false);
		submitPlayGamesScoresAndAchievements();

		/* Score update for single player game or look for next game in tournament */
		if (gameType==Globals.GAME_TYPE_OFFLINE_1ON1  || gameType == Globals.GAME_TYPE_PRACTICE || gameType==Globals.GAME_TYPE_ONLINE_1ON1) {
			if (isSimulationMode && (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_PRACTICE)) {
				myRunnableHandler.postDelayed(() -> {
					setLayoutTransition(SCREEN_WAIT);
					releaseViewObjects();
					initView();
					Tournament.MAX_TOURNAMENT_ENTRIES = 2;
					myRunnableHandler.postDelayed(timerTaskOfflineTournamentCreator, myTimerGeneralTask);
				}, 1500);
			} else {
				/*myRunnableHandler.postDelayed(timerTaskEndTournamentHandler, myTimerEndGameHandler);*/
				myRunnableHandler.postDelayed(timerTaskEndGameAnimator, myTimerAnimatorClock);
			}
		}
		else if  (gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {//finish off the other matches and kick off another round
			if (myTournament.isTournamentDone) {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogErrorMsg("handleGameOver()|How the hell did i get to this??\n");
				}
			}else {
				myTournament.autoPlayOtherMatchesInRound(this,myTournament.myMatchIdx, virtualPlayerDatabase);
				if (myGame.gameResult == Game.GAMERESULT_WIN) { // only if we won should we post another round of game
					myRunnableHandler.postDelayed(timerTaskOfflineTournamentHandler, myTimerTournamentHandler);
				}
				else { // once we lose , all matches have been autoplayed, so we end the tournament
			/*myRunnableHandler.postDelayed(timerTaskEndTournamentHandler, myTimerEndGameHandler);*/
                    myTournament.isTournamentDone = true;
                    myRunnableHandler.postDelayed(timerTaskEndGameAnimator, myTimerAnimatorClock);
				}
			}
		}
		else {

		}
	}

	/** This function merely updates the scores and category of player and puts in shared preferences after game is over
	 * If game was abandoned by player, this game is called with a "LOSS" result */

	private void updateScore() {
		if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT) {
			ScoreManager.updateOfflineScore(this, scoreObj);
		}
		else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
			ScoreManager.updateOnlineScore(this, scoreObj);
		}
		scoreObj = null;
	}

	private void submitPlayGamesScoresAndAchievements() {
		PlayGamesManager pgm = PlayGamesManager.getInstance();
		android.content.SharedPreferences sp = getSharedPreferences(Globals.SHAREDPREF_GENERAL, android.content.Context.MODE_PRIVATE);

		boolean isOffline = (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_OFFLINE_TOURNAMENT);
		boolean isOnline  = (gameType == Globals.GAME_TYPE_ONLINE_1ON1);

		boolean isProfessionalOrAbove = myLocalDB.virtualMe.playerRating > Globals.CATEGORY_PROFESSIONAL_RATING_THRESHOLD;

		// ── Leaderboard scores ────────────────────────────────────────────────
		if (isOffline) {
			long rating = myLocalDB.virtualMe.playerRating;
			pgm.submitScore(this, getString(R.string.leaderboard_rating_vs_computer), rating);
			// Check rank-based achievements after submitting (async; may reflect previous score)
			if (isProfessionalOrAbove) {
				String lbId = getString(R.string.leaderboard_rating_vs_computer);
				pgm.getLeaderboardRank(this, lbId, rank -> {
					if (rank <= 0) return;
					if (rank <= 200) pgm.unlockAchievement(this, getString(R.string.achievement_in_the_know));
					if (rank <= 100) pgm.unlockAchievement(this, getString(R.string.achievement_trending));
					if (rank <= 50)  pgm.unlockAchievement(this, getString(R.string.achievement_striking_gold));
					if (rank <= 10)  pgm.unlockAchievement(this, getString(R.string.achievement_league_of_the_extraordinary));
					if (rank == 1)   pgm.unlockAchievement(this, getString(R.string.achievement_top_of_the_world));
				});
			}
		} else if (isOnline) {
			long rating = myLocalDB.virtualMe.playerOnlineRating;
			pgm.submitScore(this, getString(R.string.leaderboard_online_rating), rating);
		}
		pgm.submitScore(this, getString(R.string.leaderboard_coins_earned), myLocalDB.myCoinBalance);

		// ── Win-only achievements ─────────────────────────────────────────────
		if (myGame.gameResult != Game.GAMERESULT_WIN) return;
		if (!isProfessionalOrAbove) return;

		pgm.unlockAchievement(this, getString(R.string.achievement_winner));

		// Consecutive-win streak (hot_streak=7, fiery_streak=14, frenzy=21)
		int streak = isOnline
				? myLocalDB.getSecureOnlineNumConsecutiveWins(sp, 1)
				: myLocalDB.getSecureOfflineNumConsecutiveWins(sp, 1);
		if (streak >= 7)  pgm.unlockAchievement(this, getString(R.string.achievement_hot_streak));
		if (streak >= 14) pgm.unlockAchievement(this, getString(R.string.achievement_fiery_streak));
		if (streak >= 21) pgm.unlockAchievement(this, getString(R.string.achievement_frenzy));

		// Master Blaster — beat an opponent rated above Master (>2199) in offline play
		if (isOffline && virtualOpponent.playerRating > Globals.CATEGORY_MASTER_RATING_THRESHOLD) {
			pgm.unlockAchievement(this, getString(R.string.achievement_master_blaster));
		}
	}


    public void gameButtonOnClick (View v) {
		/*playSound(Sounds.SOUND_BUTTON);*/
        switch (v.getId()) {
            case R.id.gameButton1: // Button to finish game
				finishButtonAction();
                break;
            case R.id.gameButton2: // Button to start game in tournament
                if (myTournament.isTournamentDone) {
                    finish();
                }
                else {
                    offlineMatchHandler();
                }
                break;
			case R.id.gameButton3: // Button to play again

				findViewById(buttonIdPlayAgain).setClickable(false); // don't let use click it again, we will enable it in end game animator again
				((TextView) findViewById(buttonIdPlayAgain)).setText(R.string.msg_requesting_rematch);
				if (gameType == Globals.GAME_TYPE_OFFLINE_1ON1 || gameType == Globals.GAME_TYPE_PRACTICE) {
					setLayoutTransition(SCREEN_WAIT);
					releaseViewObjects();
					initView();
					Tournament.MAX_TOURNAMENT_ENTRIES=2;
					myRunnableHandler.postDelayed(timerTaskOfflineTournamentCreator, myTimerGeneralTask);
				}
				else if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
					if (myRoomId != null) {
						sendPayloadHeaderToOnlinePlayer(PayloadHeader.PAYLOAD_HEADER_PLAY_AGAIN_REQUEST);
						haveWeSentOnlinePlayerRequestToPlayAgain=true;
						if (hasOnlinePlayerRequestedPlayAgain) {
							sendPayloadHeaderToOnlinePlayer(PayloadHeader.PAYLOAD_HEADER_PLAY_AGAIN_RESPONSE);
						}
						else {
							sendChatMessage(getString(R.string.play_again_q));
						}
					}
					else {
						if (mInviterName.compareTo(Globals.INVITER_NAME_NULL) == 0) {
							Toast.makeText(this,R.string.opponent_left,Toast.LENGTH_LONG).show();
						}
						else {
							Toast.makeText(this,mInviterName+" "+getString(R.string.msg_left_the_game),Toast.LENGTH_LONG).show();
						}
						findViewById(buttonIdPlayAgain).setVisibility(View.INVISIBLE);
					}
				}
				else {
					findViewById(buttonIdPlayAgain).setVisibility(View.INVISIBLE);
				}
				break;
            default:
                break;
        }
    }


	private void finishButtonAction() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.finishButtonAction");
		}
		leaveRoom();
		finish();
	}

	private void initializeVarPreGame() {
		haveWeSentOnlinePlayerRequestToPlayAgain = false;
		hasOnlinePlayerRequestedPlayAgain = false;
	}

	// Start all game activity methods

	private void offerDraw(){


	}

	/* This method will send a reliable message to other user initiating a force draw */
	private void forceDrawInitiate() {
		leaveMatchDraw();
	}

	/* This method will send a reliable message to other user initiating a force draw */
	private void forceDrawAccept() {
		leaveMatchDraw();
	}

	/** This method processes both resignations on our side in online game, as well as resignation in offline game
	 * For offline game, directly call endGameForceResign
	 * For online game, first leave the match and when onResult callback is received, then call endGameForceResign */
	private void leaveMatch(byte whichPlayerLeftMatch) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.leaveMatch(whichPlayerLeftMatch=" + whichPlayerLeftMatch);
		}
		myGame.whichPlayerResigned = whichPlayerLeftMatch;
		if (gameType == Globals.GAME_TYPE_ONLINE_1ON1 || gameType == Globals.GAME_TYPE_ONLINE_TOURNAMENT) {
			//leaveRoom();
			sendPayloadHeaderToOnlinePlayer(PayloadHeader.PAYLOAD_HEADER_RESIGN);
		}
		if (!myGame.hasGameBeenDeclaredADraw){ /*If the game has already been declared a draw, then the user leaving the room doesn't matter*/
			endGameForceResign(myGame.whichPlayerResigned);
		}
	}

	private void leaveMatchDraw() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.leaveMatchDraw");
		}
		endGameDraw();
	}

	private void endGameForceResign(byte whichPlayerResigned) {
		myGame.endGame(whichPlayerResigned);
	}

	private void endGameDraw() {
		myGame.endGameDraw();
	}

	private void endGameLostConnection() {
		isPlayerLostConnection = true;
		myGame.endGame(ChessPiece.PLAYER_LOSTConnection);
	}

	public void appendLog(String text)
	{

		boolean mExternalStorageAvailable = false;
		boolean mExternalStorageWriteable = false;
		String state = Environment.getExternalStorageState();

		if (Environment.MEDIA_MOUNTED.equals(state)) {
		    // We can read and write the media
		    mExternalStorageAvailable = mExternalStorageWriteable = true;
		} else if (Environment.MEDIA_MOUNTED_READ_ONLY.equals(state)) {
		    // We can only read the media
		    mExternalStorageAvailable = true;
		    mExternalStorageWriteable = false;
		} else {
		    // Something else is wrong. It may be one of many other states, but all we need
		    //  to know is we can neither read nor write
		    mExternalStorageAvailable = mExternalStorageWriteable = false;
		}

	   File logFile = new File(getExternalFilesDir(null),"logfile.txt");
	   if (!logFile.exists() || true)
	   {
	      try
	      {
	         logFile.createNewFile();
	      }
	      catch (IOException e)
	      {
	         e.printStackTrace();
	      }
	   }
		   try{
			   BufferedWriter buf = new BufferedWriter(new FileWriter(logFile, false));
			   buf.append(text);
			   buf.newLine();
			   buf.close();
			  }catch(Exception e){
			   e.printStackTrace();
			  }
	}


/*	@Override
	public void onInvitationReceived(Invitation arg0) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onInvitationReceived()\n");
		}
	}

	@Override
	public void onInvitationRemoved(String invitationId) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.onInvitationRemoved()\n");
		}
		mInvitationId=null;
		mInviterName=null;
	}
*/

	private String decodeMatchStatus(int status) {
		return "MATCH_STATUS_" + status;
	}


	private String decodeStatusCode(int statusCode) {
		return "STATUS_CODE_" + statusCode;
	}


    public String decodeGameState(int state) {

    	String retVal = null;
    	switch (state) {
		case Game.GAMESTATE_WAITPICK:
			retVal = "WAITPICK";
			break;
		case Game.GAMESTATE_WAITPLACE:
			retVal = "WAITPLACE";
			break;
		case Game.GAMESTATE_WAITHOLDPICK:
			retVal = "WAITHOLDPICK";
			break;
		case Game.GAMESTATE_WAITHOLDPLACE:
			retVal = "WAITHOLDPLACE";
			break;
		case Game.GAMESTATE_WAITHOLD:
			retVal = "WAITHOLD";
			break;
		default:
			retVal = "GAMESTATEUNDEF";
			break;

    	}

    	return retVal;


    }

    private String getScreenModeString(int localScreenMode) {
        String retVal;
        switch (localScreenMode) {
            case SCREEN_NONE:
                retVal = "SCREEN_NONE";
                break;
            case SCREEN_WAIT:
                retVal = "SCREEN_WAIT";
                break;
            case SCREEN_TOURNAMENT_VIEW_2PLAYER:
                retVal = "SCREEN_TOURNAMENT_VIEW_2PLAYER";
                break;
            case SCREEN_TOURNAMENT_VIEW_8PLAYER:
                retVal = "SCREEN_TOURNAMENT_VIEW_8PLAYER";
                break;
            case SCREEN_GAME:
                retVal = "SCREEN_GAME";
                break;
            case SCREEN_RESULT:
                retVal = "SCREEN_RESULT";
                break;
            default:
                retVal = "BUG";
                break;
        }
        return (retVal);
    }

    private boolean isP1AI(byte gameType) {
        boolean isP1AI;
        switch (gameType) {
            case Globals.GAME_TYPE_OFFLINE_1ON1:
			case Globals.GAME_TYPE_PRACTICE:
			case Globals.GAME_TYPE_OFFLINE_TOURNAMENT:
                isP1AI = true;
                break;
            case Globals.GAME_TYPE_ONLINE_1ON1:
            case Globals.GAME_TYPE_ONLINE_TOURNAMENT:
                isP1AI = false;
                break;
            default:
                isP1AI = true;
                break;
        }
        //Toast.makeText(GameActivity.isP1AI, "gameType,isP1AI="+gameType+","+isP1AI, Toast.LENGTH_SHORT).show();
        return (isP1AI);
    }

    @Override
    public void finish() {
		disableAllTimers();
        super.finish();
    }


	// Show error message about game being cancelled and return to main screen.
	void handleErrorOnlineGameCreation() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogWarningMsg("GameActivity.handleErrorOnlineGameCreation");
		}
		if (isOnlineGamingBotActive) {
			finish();
		}
		else {
			if (mInvitationId==null || mInvitationId.compareTo(Globals.INVITATION_ID_NULL)!=0) { //if either the id is null (invitation removed), or if the room failed and it was invited game we need to throw dialog
				mInvitationId=null;
				mInviterName=null;
				idDialogInterfaceGeneral = ID_DIALOG_INTERFACE_INVITATION_REMOVED;
				showDialogInterfaceGeneral(R.string.msg_your_friend_has_cancelled_the_game, R.string.find_player,R.string.leave,-1);
			}
			else {
				idDialogInterfaceGeneral = ID_DIALOG_INTERFACE_ERROR_ONLINE_GAME_CREATION;
				showDialogInterfaceGeneral(R.string.msg_automatch_error_lost_connection_try_again_q, R.string.Yes, R.string.No, -1);
			}
			//
		}
		//BaseGameUtils.makeSimpleDialog(this, getString(R.string.game_problem));
		//switchToMainScreen();
	}

	private void startNewOnlineTournament() {
		virtualMe = new VirtualPlayer(this,myLocalDB);
		myTournament = new Tournament();
		myTournament.setMyParticipantId(myParticipantId);
		ArrayList<String> participantIds = new ArrayList<>();
		if (myParticipantId != null) participantIds.add(myParticipantId);
		myTournament.setPlayerIdx(participantIds);
		myTournament.initializeRound1();
		myTournament.getNext();
		myRunnableHandler.postDelayed(timerTaskOnlineTournamentHandler,3000);
		myTournament.isTournamentNeedToStart = false;
	}

	private void leaveRoom() {
		myRoomId = null;
	}

	private void leaveRoomAndFinish() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.leaveRoomAndFinish, ready to quit");
		}
		idGeneralTask = TASK_LEAVE_ROOM_AND_FINISH;
		myRunnableHandler.postDelayed(timerTaskGeneral, 100);
	}

	//
	private void handlePeerLeft() {
		Toast.makeText(this, R.string.msg_your_opponent_resigned, Toast.LENGTH_SHORT).show();
		endGameForceResign(ChessPiece.PLAYER1); /*Since opponent left in the middle of the game, we are resigning him*/
		leaveRoom();
	}

	//
	private void handlePeerConnectionLost() {
		if (myGame.numPiecesAlive.get(0) + myGame.numPiecesAlive.get(1) > 19) { // if >22 pieces are alive we'll just draw it assuming player lost his connection
			endGameLostConnection();
		}
		else {
			// if not, we assume the other guy intentionally bailed coz he was losing
			handlePeerLeft();
		}
	}

	private boolean isInternetPresent() {
		boolean isInternetPresent = connectionDetector.isConnectingToInternet();
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogWarningMsg("GameActivity.isInternetPresent() = " + isInternetPresent);
		}
		return(isInternetPresent); // returns true or false
	}

	private boolean isConnectionAvailable() {
		return isInternetPresent();
	}



	private void restoreViewObjects() {
		board.setTranslationY(0);
		board.setScaleX(1.0f);
		board.setScaleY(1.0f);
		findViewById(R.id.view_info_player1).setTranslationY(0);
		findViewById(R.id.view_info_player2).setTranslationY(0);
		findViewById(R.id.view_winner).setTranslationY(0);
		findViewById(R.id.view_stats_update).setTranslationY(0);
		findViewById(buttonIdPlayAgain).setTranslationY(0);
		findViewById(R.id.gameButton1).setTranslationY(0);
		findViewById(R.id.gameLayout).invalidate();

		findViewById(R.id.view_winner).setVisibility(View.INVISIBLE);
		findViewById(R.id.view_stats_update).setVisibility(View.INVISIBLE);
		findViewById(buttonIdPlayAgain).setVisibility(View.GONE);
		findViewById(R.id.gameButton1).setVisibility(View.INVISIBLE);

	}

	private void restoreVars() {
		hasOnlinePlayerRequestedPlayAgain = false;
		haveWeSentOnlinePlayerRequestToPlayAgain = false;

	}

	void acceptInviteToRoom(String invId) {
		// Online multiplayer not available
	}

	void showWaitingRoom() {
		// Online multiplayer not available
	}


	private void showDialogInformational(int resIdTitle, int resIdMessage) {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
			}

		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setTitle(resIdTitle)
				.setMessage(resIdMessage)
				.setPositiveButton(R.string.OK, dialogClickListener)
				.show();        //switchToScreen(mCurScreen); // This will show the invitation popup
	}


	private String decodeRoomStatus(int roomStatus) {
		return "ROOM_STATUS_" + roomStatus;
	}

	void keepScreenOn() {
		getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
	}

	// Clears the flag that keeps the screen on.
	void stopKeepingScreenOn() {
		getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
	}

}
