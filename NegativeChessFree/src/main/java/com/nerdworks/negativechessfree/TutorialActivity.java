package com.nerdworks.negativechessfree;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import androidx.core.app.NavUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Random;

import appinventor.ai_ketanh.NegativeChessFree.R;

public class TutorialActivity extends Activity {

	private ChessBoardView board;
	private Game myGame;
	private Intent myIntent;
	private boolean isTutorialComplete = false;

	Random r = new Random();

	private int lessonNumber = -1;

	ArrayList<ChessPiece> piecesPicked = new ArrayList<>();

	Handler myRunnableTaskHandler = new Handler();
	static Runnable runnableTaskTutorialHandler;

	private int myDelayPostRunnableTask = 50;

	SharedPreferencesDB myLocalDB;


	@SuppressLint("NewApi")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("TutorialActivity.OnCreate()");
		}

		setContentView(R.layout.activity_tutorial);
		/*Get the ChessBoardView type Object 'board'. This will hold the chessBoard*/
		initializeTouchListeners();
		Typeface font = Typeface.createFromAsset(getAssets(), "hwygcond.ttf");
		setNavigationViewOptions();
		myLocalDB = new SharedPreferencesDB(this);

		initializeRunnables();
		myRunnableTaskHandler.postDelayed(runnableTaskTutorialHandler, myDelayPostRunnableTask);

	}

	private void initializeTouchListeners() {
		/** Set the method that will respond to touch events on the canvas  */
		board = (ChessBoardView) findViewById(R.id.tutorial_chess_board);
		board.setOnTouchListener(new View.OnTouchListener() {
			@Override
			public boolean onTouch(View v, MotionEvent event) {
				int action = event.getActionMasked();
				if (action == MotionEvent.ACTION_DOWN) {
					return true;
					//touchDownSqIdx = board.getBoardTouchSqIdx(v, event);
					//Globals.postCallFlowLogMsg("TutorialActivity.board.setOnTouchListener, touchDownSqIdx="+touchDownSqIdx);
				} else if (action == MotionEvent.ACTION_UP) {
					board.viewTouchProcessor(event);
				} else {
					return true;
				}

				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("TutorialActivity.board.setOnTouchListener, touchSqIdx,lessonNumber=" + board.touchSqIdx + ","
							+ lessonNumber + ",listLegalPlace=" + myGame.listLegalPlace.toString());
				}

				switch (lessonNumber) {
					case 0:
						/*in lesson number 0, we are waiting for user to touch a piece of his own, once he does that we can increment the lesson number */
						if (board.touchSqIdx > 48) {
							if (Globals.isEnabledLogs) {
								Globals.postCallFlowLogMsg("TutorialActivity.board.setOnTouchListener, user touched his piece in lesson 0");
							}
							/*User has touched one of his pieces*/
							nextLesson();
						} else {
							Toast.makeText(TutorialActivity.this, "Touch one of your pieces to proceed", Toast.LENGTH_SHORT).show();
						}
						break;
					case 1:
					case 3:
					case 5:
					case 7:
					case 10:
						/*in lesson number 1, game is in pick state, user has to pick one of the green pieces*/
						if (myGame.listLegalPick.contains(board.pickSqIdx)) {
							ChessPiece piecePicked = myGame.listOfChessPieces.get(myGame.chessBoardSqPieceIdx.get(board.pickSqIdx - 1));
							if (piecesPicked.contains(piecePicked)) {
								myGame.gameState = Game.GAMESTATE_WAITPICK;
								Toast.makeText(TutorialActivity.this, "Please select another piece", Toast.LENGTH_SHORT).show();
							} else {
								piecesPicked.add(piecePicked);
								nextLesson();
							}
						} else {
							myGame.gameState = Game.GAMESTATE_WAITPICK;
							Toast.makeText(TutorialActivity.this, "Touch a piece with a green square around it", Toast.LENGTH_SHORT).show();
						}
						break;
					case 2:
					case 4:
					case 6:
						/*Waiting for user to place on a valid blue square*/
						if (myGame.listLegalPlace.contains(board.placeSqIdx)) {
							nextLesson();
						} else {
							myGame.gameState = Game.GAMESTATE_WAITPLACE;
							Toast.makeText(TutorialActivity.this, "You can only place the selected piece on a square marked BLUE.", Toast.LENGTH_SHORT).show();
						}
						break;
					case 8:
						if (myGame.listLegalPlace.contains(board.placeSqIdx)) {
							nextLesson();
						} else {
							myGame.gameState = Game.GAMESTATE_WAITPLACE;
							Toast.makeText(TutorialActivity.this, "You can only place the selected piece on a square marked RED.", Toast.LENGTH_SHORT).show();
						}
						break;
					case 9:
					case 12:
						if (board.touchSqIdx > 0 && board.touchSqIdx < 65) {
							nextLesson();
						}
						break;
					case 11:
						if (board.placeSqIdx == 2 || board.placeSqIdx == 57) {
							nextLesson();
						} else {
							myGame.gameState = Game.GAMESTATE_WAITPLACE;
							((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_10_11_user_trouble));
						}
						break;
					default:
						break;
				}

				return true;
			}
		});

		findViewById(R.id.tutorial_full_layout).setOnTouchListener(new View.OnTouchListener() {
			@Override
			public boolean onTouch(View v, MotionEvent event) {
				int action = event.getActionMasked();
				float x = event.getX();
				float y = event.getY();
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("TutorialActivity.onTouchListener for tutorial_full_layout, User touched screen, action=" + action
							+ ", event X,Y = (" + x + "," + y + ")");
				}

				if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP) {

				}
				return true;
			}
		});

	}

	private void nextLesson() {
		//Toast.makeText(TutorialActivity.this,"Great job",Toast.LENGTH_SHORT).show();
		if (lessonNumber==2) { // we are skipping lessons 3,4,5,6 because we are showing too much move business
			lessonNumber = 7;
		}
		else {
			lessonNumber++;
		}
		runnableTaskTutorialHandlerMethod();
		//myRunnableTaskHandler.postDelayed(runnableTaskTutorialHandler, myDelayPostRunnableTask);
		//myRunnableTaskHandler.post(runnableTaskTutorialHandler);
	}

	private void initializeRunnables() {
			    /* This is an object of Runnable() class that takes care of all online tournament initialization */
		runnableTaskTutorialHandler = new Runnable() {
			@Override
			public void run() {
				runnableTaskTutorialHandlerMethod();
			}
		};

	}

	private void runnableTaskTutorialHandlerMethod(){
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("TutorialActivity.runnableTaskTutorialHandler, lessonNumber=" + lessonNumber);
		}
		// Depending on the lesson number we'll display appropriate screen instructions
		switch (lessonNumber) {
			case -1:
				popupShowUserWhyOnlySomePiecesCanBeMovedStep2();
				break;
			case 0:
				initializeGame();
				myGame.initializePieceTypesAndLocations(Game.SCENARIO_BASIC_GAME);
						/* Since we have figured out whose turn it is just now, need to create appropriate list legal pick */
				myGame.createListLegalPick();
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("TutorialActivity.runnableTaskTutorialHandlerMethod, myGame.pieceColorP2="+myGame.pieceColorP2+", pieceColorRandom="+myGame.pieceColorRandom);
				}
				board.allowReDraw = true;
				board.isViewInitDone = false;
				board.isPieceResizeDone = false;
				myGame.gameState = Game.GAMESTATE_INACTIVE;
				board.invalidate();
				break;
			case 1:
				myLocalDB.setUserHasFinishedTutorial(TutorialActivity.this);

						/*Wait for user to pick a piece*/
				myGame.initializePieceTypesAndLocations(Game.SCENARIO_BASIC_GAME);
				setupForUserToPick();
				break;
			case 2:
			case 4:
			case 6:
			case 8:
			case 11:
						/*User has successfully touched a green piece, now we can move to WAITPLACE state and ask him to place the piece*/
				setupForUserToPlace();
				break;
			case 3:
			case 5:
						/*Wait for user to pick a piece*/
				movePiece();
				setupForUserToPick();
				break;
			case 7:
						/*Time to show attack moves*/
				initializeGame();
				myGame.initializePieceTypesAndLocations(Game.SCENARIO_TUTORIAL_ATTACK);
				setupForUserToPick();
				break;
			case 9:
				movePiece();
				setupForUserToPick();
				break;
			case 10:
				piecesPicked.clear();
				initializeGame();
				myGame.initializePieceTypesAndLocations(Game.SCENARIO_TUTORIAL_GET_KILL);
				setupForUserToPick();
				break;
			case 12:
				movePiece();
				myGame.swapTurn();
				setupForUserToPick();
				board.pickSqIdx = myGame.listLegalPick.get((byte) r.nextInt(myGame.listLegalPick.size()));
				myGame.createListLegalPlace(board.pickSqIdx);
				board.placeSqIdx = myGame.listLegalPlace.get((byte) r.nextInt(myGame.listLegalPlace.size()));
				board.touchSqIdx = board.placeSqIdx;
				movePiece();
				myGame.swapTurn();
				setupForUserToPick();
				nextLesson();
				break;
			case 13:
				isTutorialComplete = true;
				DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						switch (which){
							case DialogInterface.BUTTON_POSITIVE:
								//Yes button clicked
								popupShowReminderRuleNumber1();
								break;
							default:
								finish();
								break;
						}
					}
				};
				AlertDialog.Builder builder = new AlertDialog.Builder(TutorialActivity.this);
				builder.setMessage(getString(R.string.tutorial_msg_bottom_lesson_complete)+"\n"+getString(R.string.tutorial_msg_play_practice_game))
						.setPositiveButton(R.string.Yes, dialogClickListener)
						.setNegativeButton(R.string.No, dialogClickListener)
						.show();
				break;
			default:
				break;
		}
		showTutorialMsg();
	}

	private void popupShowReminderRuleNumber1() {

		SharedPreferences sharedPreferences = TutorialActivity.this.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
		SharedPreferences.Editor sharedPreferencesEditor = sharedPreferences.edit();
		sharedPreferencesEditor.putBoolean(Globals.KEY_HAS_USER_FINISHED_TUTORIAL,true);
		sharedPreferencesEditor.apply();

		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_NEUTRAL:
						//Ok button clicked
						myIntent = new Intent(TutorialActivity.this, GameActivity.class);
						myIntent.putExtra(Globals.GAME_TYPE, Globals.GAME_TYPE_PRACTICE);
						startActivity(myIntent);
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle("Remember Rule #1\n")
				.setMessage("You win by losing all your pieces.")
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
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle("Objective: Lose all your pieces to win the game.")
				.setMessage("Unlike regular chess, in this game of "+getString(R.string.app_name)+", you must LOSE all of your pieces to win the game.\n\nThis a reverse chess app.")
				.setPositiveButton(R.string.OK, dialogClickListener)
				.show();
	}

	private void popupShowUserWhyOnlySomePiecesCanBeMovedStep2() {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						//Ok button clicked
						lessonNumber++;
						runnableTaskTutorialHandlerMethod();
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setCancelable(false);
		builder.setTitle("Important Rules: ")
				.setMessage("You win by losing all your pieces.\n\nCapturing is compulsory.\n\nYou also win if you have no more moves left." +
						"\n\nCapturing King does not end game")
				.setPositiveButton(R.string.OK, dialogClickListener)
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
				.setMessage("Let's say you and your opponent each have only one Rook, and it is your turn to play. Your goal is to have your Rook captured so you can win." +
						"You place your Rook next to your opponent's Rook, but your opponent refuses to capture your Rook. Instead, he moves to another square where you must now capture his Rook. " +
						"However, you want to win the game, so you will not capture his Rook either. A game could never end if we allowed this." +
						" The correct move is to force your opponent to capture your Rook, and have you win the game.\n\nDoes the rule seem reasonable now? ")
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
						lessonNumber++;
						runnableTaskTutorialHandlerMethod();
						break;
					default:
						break;
				}
			}
		};
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setTitle("Great, let's start the tutorial !")
				.setMessage("If you have any questions feel free to send an email to the developer. From the Main screen, in the Extras-->Help section you will find a link to email the developer.")
				.setPositiveButton(R.string.OK, dialogClickListener)
				.show();
	}

	private void popupShowUserWhyOnlySomePiecesCanBeMovedStep4() {
		DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				switch (which){
					case DialogInterface.BUTTON_POSITIVE:
						//Yes button clicked
						lessonNumber++;
						runnableTaskTutorialHandlerMethod();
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
				.setPositiveButton(R.string.resumeTutorial, dialogClickListener)
				.setNegativeButton(R.string.takeMeToWikipedia, dialogClickListener)
				.setNeutralButton(R.string.getHelpFromDeveloper, dialogClickListener)
				.show();
	}


	private void movePiece() {
		myGame.movePiece(board.pickSqIdx, board.placeSqIdx);
		myGame.updateMoveArrays(board.pickSqIdx, board.placeSqIdx);
	}

	private void setupForUserToPick() {
		myGame.createListLegalPick();
		board.allowReDraw = true;
		board.isViewInitDone = false;
		board.isPieceResizeDone = false;
		myGame.gameState = Game.GAMESTATE_WAITPICK;
		board.invalidate();
	}

	private void setupForUserToPlace() {
		board.allowReDraw = true;
		board.isViewInitDone = false;
		board.isPieceResizeDone = false;
		myGame.createListLegalPlace(board.pickSqIdx);
		myGame.gameState = Game.GAMESTATE_WAITPLACE;
		board.invalidate();
	}

	private void showTutorialMsg() {
		showMsgViews(lessonNumber == 0 ? true : false, true);

		switch(lessonNumber) {
			case 0:
				((TextView) findViewById(R.id.tutorial_msg_top)).setText(getString(R.string.tutorial_msg_top_lesson_00));
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_00));
				break;
			case 1:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_01));
				break;
			case 2:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_02));
				break;
			case 3:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_03));
				break;
			case 4:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_04_06));
				break;
			case 5:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_05));
				break;
			case 6:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_04_06));
				break;
			case 7:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_07));
				break;
			case 8:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_08));
				break;
			case 9:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_09));
				break;
			case 10:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_10_11));
				break;
			case 11:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_10_11));
				break;
			case 12:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_12));
				break;
			case 13:
				((TextView) findViewById(R.id.tutorial_msg_bottom)).setText(getString(R.string.tutorial_msg_bottom_lesson_complete));
				break;
			default:
				break;
		}
	}

	private void showMsgViews(boolean showTopMsgView, boolean showBottomMsgView) {
		findViewById(R.id.tutorial_msg_top).setVisibility(showTopMsgView ? View.VISIBLE : View.INVISIBLE);
		findViewById(R.id.tutorial_msg_bottom).setVisibility(showBottomMsgView ? View.VISIBLE : View.INVISIBLE);
	}

	/* This function is called to initialize the game objects and other view objects */
	public void initializeGame() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameActivity.initializeGame() Start\n");
		}

		myGame = new Game(this, Game.PIECE_COLOR_BLACK); // just for tutorial
		board.setChessBoardGame(myGame); //Send the game object to the chessboardview class
		myGame.setChessBoardViewHandler(board); //Send the ChessBoardView object to the Game class
		myGame.isP1AI = true;
		myGame.countDownTimerMax = 60;

	}


	private void setNavigationViewOptions() {
		/*getWindow().getDecorView().setSystemUiVisibility(
				View.SYSTEM_UI_FLAG_LAYOUT_STABLE
						| View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
						| View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
						| View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
						| View.SYSTEM_UI_FLAG_FULLSCREEN
						| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);*/
	}



	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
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

	@Override
	public void onResume() {
		super.onResume();
		if (isTutorialComplete) {
			finish();
		}
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("TutorialActivity.onResume()\n");
		}
	}

}
