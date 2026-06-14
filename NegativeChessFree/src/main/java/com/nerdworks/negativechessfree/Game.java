/**
 * 
 */
package com.nerdworks.negativechessfree;

import android.content.Context;
import android.util.SparseIntArray;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import au.com.bytecode.opencsv.CSVReader;

/**
 * @author ketanh
 *
 */
public class Game {
	boolean isKillMode, isGameOver, isModeAutoPlay, isGameStalemate;
	int gameState, gameTimer, numKills;
	int countDownTimerMax = 10;
	double gameTimerFine;
	byte whoseTurn, gameWinner, gameResult;
	private String[] chessMovesFileNames = {"chessMovesRook","chessMovesHorse","chessMovesBishop",
			"chessMovesKing","chessMovesQueen","chessMovesPawnDownMoveFirst","chessMovesPawnDownMove",
			"chessMovesPawnDownKill","chessMovesPawnUpMoveFirst","chessMovesPawnUpMove",
			"chessMovesPawnUpKill"};
			/**/
	
	public static ArrayList<ArrayList<ArrayList<ArrayList<Byte>>>> arrayListMovesAll = new ArrayList<ArrayList<ArrayList<ArrayList<Byte>>>>();
	private byte[] arrayNumDir = {4,8,4,8,8,1,1,2,1,1,2};
	int numConsecutiveNonKillMoves = 0;
	int numConsecutiveKillsPlayer1 = 0;

	// Anti-shuffle: position history per player (reset on any capture)
	public ArrayList<Long> positionHistoryP1 = new ArrayList<>();
	public ArrayList<Long> positionHistoryP2 = new ArrayList<>();

	// Anti-shuffle: blocked move lists (rebuilt each turn by createListLegalPick/createListLegalPlace)
	public ArrayList<Byte> listLegalPickBlocked  = new ArrayList<>();
	public ArrayList<Byte> listLegalPlaceBlocked = new ArrayList<>();
	public SparseIntArray  mapPickBlockReason    = new SparseIntArray();
	public SparseIntArray  mapPlaceBlockReason   = new SparseIntArray();

	static final int BLOCK_REASON_REPETITION       = 1;
	static final int BLOCK_REASON_DISTANCE         = 2;
	static final int POSITION_HISTORY_WINDOW       = 8;
	static final int COMPOSITE_DIST_LULL_THRESHOLD = 8;

	private byte[] arrayPromotion_Player1;
	private byte[] arrayPromotion_Player2;

	private byte[] arrayPromotion_Player2_black = new byte[] {ChessPiece.ROOK,ChessPiece.HORSE,ChessPiece.BISHOP,
			ChessPiece.KING,ChessPiece.QUEEN,ChessPiece.BISHOP,ChessPiece.HORSE,ChessPiece.ROOK};
	private byte[] arrayPromotion_Player2_white = new byte[] {ChessPiece.ROOK,ChessPiece.HORSE,ChessPiece.BISHOP,
			ChessPiece.QUEEN,ChessPiece.KING,ChessPiece.BISHOP,ChessPiece.HORSE,ChessPiece.ROOK};
	private byte[] arrayPromotion_Player1_black = new byte[] {ChessPiece.ROOK,ChessPiece.HORSE,ChessPiece.BISHOP,
			ChessPiece.QUEEN,ChessPiece.KING,ChessPiece.BISHOP,ChessPiece.HORSE,ChessPiece.ROOK};
	private byte[] arrayPromotion_Player1_white = new byte[] {ChessPiece.ROOK,ChessPiece.HORSE,ChessPiece.BISHOP,
			ChessPiece.KING,ChessPiece.QUEEN,ChessPiece.BISHOP,ChessPiece.HORSE,ChessPiece.ROOK};

	static final int PIECE_COLOR_WHITE = 0;
	static final int PIECE_COLOR_BLACK = 1;

	public boolean hasGameBeenDeclaredADraw = false;
		
	public Context myContext;
	public int pieceColorP1 = PIECE_COLOR_WHITE;
	public int pieceColorP2 = PIECE_COLOR_BLACK;
    public int pieceColorRandom;
	boolean isP1AI = true;
	boolean isGameAIObject = false;
	public byte whichPlayerResigned;
	
	static final int GAMESTATE_INACTIVE = 0; 
	static final int GAMESTATE_WAITPICK = 1; 
	static final int GAMESTATE_WAITPLACE = 2; 
	static final int GAMESTATE_WAITHOLD = 3; 
	static final int GAMESTATE_WAITHOLDPICK = 4; 
	static final int GAMESTATE_WAITHOLDPLACE = 5; 
	static final int GAMESTATE_AUTOPLAY = 6;

	static final int NUM_CONSECUTIVE_NON_KILL_MOVES_BEFORE_FIRST_FORCE_DRAW_MESSAGE_LESS_PIECES = 12;
	static final int NUM_CONSECUTIVE_NON_KILL_MOVES_BEFORE_SECOND_FORCE_DRAW_MESSAGE_LESS_PIECES = 25;

	static final int NUM_CONSECUTIVE_NON_KILL_MOVES_BEFORE_FIRST_FORCE_DRAW_MESSAGE_MORE_PIECES = 20;
	static final int NUM_CONSECUTIVE_NON_KILL_MOVES_BEFORE_SECOND_FORCE_DRAW_MESSAGE_MORE_PIECES = 35;

	static final int THRESHOLD_LESS_MORE_PIECES_FOR_FORCE_DRAW = 4;

	static final int SCENARIO_BASIC_GAME = 0;
	static final int SCENARIO_TUTORIAL_ATTACK = 1;
	static final int SCENARIO_TUTORIAL_ONLY_ONE_SET = 2;
	static final int SCENARIO_TUTORIAL_GET_KILL = 3;
	static final int SCENARIO_TEST = 4;

	static final byte GAMERESULT_WIN = 0;
	static final byte GAMERESULT_LOSS = 1;
	static final byte GAMERESULT_DRAW = 2;

	static final String GAMELEVELTAG = "gameLevel";
	static int currentPlayLevel=3;
	static boolean autoPlaySingleKill=false;
	static boolean autoSelectPieceInKillMove=false;


	public boolean wasFirstForceDrawMessageShown=false, wasSecondForceDrawMessageShown=false;

	public ArrayList<ChessPiece> listOfChessPieces = new ArrayList<ChessPiece>(32);
	public ArrayList<Byte> chessBoardSqPieceType = new ArrayList<Byte>(64);
	public ArrayList<Byte> chessBoardSqPieceIdx = new ArrayList<Byte>(32);
	public ArrayList<Boolean> isChessBoardSqEmpty = new ArrayList<Boolean>(64);
	
	public ArrayList<Byte> listLegalPick = new ArrayList<Byte>(20);
	public ArrayList<Byte> listLegalPlace = new ArrayList<Byte>(20);
	public ArrayList<Byte> listLastMoveIndicator = new ArrayList<Byte>(2);
	public MovesArrayList<Byte> listMovesTrackerPickSqIdxPlayer1 = new MovesArrayList<Byte>();
	public MovesArrayList<Byte> listMovesTrackerPickSqIdxPlayer2 = new MovesArrayList<Byte>();
	public MovesArrayList<Byte> listMovesTrackerPlaceSqIdxPlayer1 = new MovesArrayList<Byte>();
	public MovesArrayList<Byte> listMovesTrackerPlaceSqIdxPlayer2 = new MovesArrayList<Byte>();

	public ArrayList<Byte> numPiecesAlive = new ArrayList<Byte>(2);

	static final String ANIMATION_SPEED_SLOW = "0";
	static final String ANIMATION_SPEED_DEFAULT = "1";
	static final String ANIMATION_SPEED_FAST = "2";
	static final String ANIMATION_SPEED_LIGHTNING_FAST = "3";


	static String animationSpeed = ANIMATION_SPEED_DEFAULT;

	private ChessBoardView chessBoard;

	public Game(Context context) {
		myContext = context;
		gameState = GAMESTATE_INACTIVE;
		long tic = System.currentTimeMillis();
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.Constructor() - @Time: " + tic + "\n");
		}

        pieceColorRandom = getRandomPieceColor();
		if (pieceColorRandom == PIECE_COLOR_BLACK) {
			whoseTurn = ChessPiece.PLAYER2;
		}
		else {
			whoseTurn = ChessPiece.PLAYER1;
		}

		whichPlayerResigned = ChessPiece.PLAYER_NONE;
		isGameOver = false;
		isKillMode = false;
		gameTimer = countDownTimerMax;
		initializeMovesStructure();

		listLastMoveIndicator.clear();
		isP1AI = true;
		isGameAIObject=false;

	}

	public Game(Context context, int pieceColorP2) { // Used only by tutorial
		myContext = context;
		gameState = GAMESTATE_INACTIVE;
		long tic = System.currentTimeMillis();
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.Constructor() - @Time: " + tic + "\n");
		}

		if (pieceColorP2 == PIECE_COLOR_BLACK) {
			whoseTurn = ChessPiece.PLAYER2;
		}
		else {
			whoseTurn = ChessPiece.PLAYER1;
		}

		whichPlayerResigned = ChessPiece.PLAYER_NONE;
		isGameOver = false;
		isKillMode = false;
		gameTimer = countDownTimerMax;
		initializeMovesStructure();

		listLastMoveIndicator.clear();
		isP1AI = true;
		isGameAIObject=false;

	}

	public Game() {
		gameState = GAMESTATE_INACTIVE;

		pieceColorRandom = getRandomPieceColor();
		pieceColorRandom = PIECE_COLOR_BLACK;

		whichPlayerResigned = ChessPiece.PLAYER_NONE;
		isGameOver = false;
		isKillMode = false;
		gameTimer = countDownTimerMax;

		listLastMoveIndicator.clear();
		isP1AI = true;
		isGameAIObject=false;

	}

	/** This constructor is used mainly by the AI to get a copy of all the arrays in the current game, so 
	 * the next move can be figured out by iterating over the game */
	public Game(Game curGame) {
		listLegalPick.clear();
		listLegalPlace.clear();
		chessBoardSqPieceIdx.clear();
		chessBoardSqPieceType.clear();
		isChessBoardSqEmpty.clear();
		listOfChessPieces.clear();
		
		for (Byte val : curGame.listLegalPick) {
			listLegalPick.add(val);
		}
		for (Byte val : curGame.listLegalPlace) {
			listLegalPlace.add(val);
		}
		for (Byte val : curGame.chessBoardSqPieceIdx) {
			chessBoardSqPieceIdx.add(val);
		}
		for (Byte val : curGame.chessBoardSqPieceType) {
			chessBoardSqPieceType.add(val);
		}
		for (Boolean val : curGame.isChessBoardSqEmpty) {
			isChessBoardSqEmpty.add(val);
		}
		for (ChessPiece chessPiece : curGame.listOfChessPieces) {
			listOfChessPieces.add(new ChessPiece(chessPiece));
		}
		myContext = curGame.myContext;
		isGameOver = curGame.isGameOver;
		isP1AI = curGame.isP1AI;
		isKillMode = curGame.isKillMode;
		whoseTurn = curGame.whoseTurn;
		setPieceColorP2(curGame.pieceColorP2);
		isGameAIObject=true;
		numConsecutiveNonKillMoves = curGame.numConsecutiveNonKillMoves;
		for (Long v : curGame.positionHistoryP1) positionHistoryP1.add(v);
		for (Long v : curGame.positionHistoryP2) positionHistoryP2.add(v);
	}

	public void createListLegalPlace(byte touchSqIdx) {
		if (!isGameAIObject) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("Game.createListLegalPlace(touchSqIdx=" + (touchSqIdx - 1) + "), chessPieceIdx(" + chessBoardSqPieceIdx.get(touchSqIdx - 1) + ")\n");
			}
		}
		listLegalPlaceBlocked.clear();
		mapPlaceBlockReason.clear();
		if (isKillMode) {
			listLegalPlace = listOfChessPieces.get(chessBoardSqPieceIdx.get(touchSqIdx-1)).listKills;
		} else {
			listLegalPlace = listOfChessPieces.get(chessBoardSqPieceIdx.get(touchSqIdx-1)).listMoves;
			if (numConsecutiveNonKillMoves > 0) {
				buildPlaceBlockLists(touchSqIdx);
			}
		}
	}
	
	public void movePiece(byte pickSqIdx, byte placeSqIdx) {
		movePieceAction(pickSqIdx,placeSqIdx,false);
	}
	
	public void movePiece(byte pickSqIdx, byte placeSqIdx, boolean isAITestMove) {
		movePieceAction(pickSqIdx,placeSqIdx,isAITestMove);
	}
	
	private static String sqStr(byte sq) {
		return "r" + ((sq-1)/8+1) + "c" + ((sq-1)%8+1) + "(sq" + sq + ")";
	}

	public void movePieceAction(byte pickSqIdx, byte placeSqIdx, boolean isAITestMove) {
		byte chessPiecePickIdx = (chessBoardSqPieceIdx.get(pickSqIdx-1));
		byte chessPiecePlaceIdx = (chessBoardSqPieceIdx.get(placeSqIdx-1));
		/* First do the basic thing, just move the piece that was picked up
		 * we will worry about taking care of a potentially killed piece next*/
		ChessPiece chessPiecePick = listOfChessPieces.get(chessPiecePickIdx);
		if (!isGameAIObject) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("Game.move: " + (whoseTurn==ChessPiece.PLAYER1?"P1":"P2")
						+ " " + chessPiecePick.getPieceTypeString()
						+ " " + sqStr(pickSqIdx) + " -> " + sqStr(placeSqIdx) + "\n");
			}
		}
		chessPiecePick.pieceLocation = placeSqIdx;
		chessPiecePick.hasMoved = true;

		isChessBoardSqEmpty.set(pickSqIdx-1, true);

		chessBoardSqPieceType.set(pickSqIdx-1, ChessPiece.NONE);

		chessBoardSqPieceIdx.set(pickSqIdx-1, (byte) 0);

		/* Now check if there was a piece already on the placeSq, and finish its last rites */
		if (!isChessBoardSqEmpty.get(placeSqIdx-1)) {
			if (!isGameAIObject) {
				if (Globals.isEnabledLogs) {
					ChessPiece chessPiecePlace = listOfChessPieces.get(chessPiecePlaceIdx);
					Globals.postCallFlowLogMsg("Game.move: captures " + chessPiecePlace.getPieceTypeString() + "\n");
				}
			}
			ChessPiece chessPiecePlace = listOfChessPieces.get(chessPiecePlaceIdx); 
			chessPiecePlace.isAlive = false;
			numConsecutiveNonKillMoves=0;
			positionHistoryP1.clear();
			positionHistoryP2.clear();
			if (whoseTurn==ChessPiece.PLAYER1) {/*We track number of consecutive kills for player1 in order to unlock blitz achievements*/
				numConsecutiveKillsPlayer1++;
			}
			else {
				numConsecutiveKillsPlayer1=0;
			}
			//numPiecesAlive.set(1-whoseTurn, (byte) (numPiecesAlive.get(1-whoseTurn)-1)); // decrement num pieces of other player

		}
		else {
			numConsecutiveNonKillMoves++;
			if (whoseTurn == ChessPiece.PLAYER1) {
				numConsecutiveKillsPlayer1=0;
			}
			ArrayList<Long> hist = (whoseTurn == ChessPiece.PLAYER1) ? positionHistoryP1 : positionHistoryP2;
			long hash = computePositionHash(whoseTurn);
			if (!hist.contains(hash)) {
				hist.add(hash);
				if (hist.size() > POSITION_HISTORY_WINDOW) hist.remove(0);
			}
		}
		if (!isGameAIObject) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogWarningMsg("Game.movePieceAction(), numConsecutiveNonKillMoves=" + numConsecutiveNonKillMoves);
			}
		}

		isChessBoardSqEmpty.set(placeSqIdx-1, false);
		chessBoardSqPieceType.set(placeSqIdx-1, chessPiecePick.pieceType);
		chessBoardSqPieceIdx.set(placeSqIdx - 1, chessPiecePickIdx);
		listLastMoveIndicator.clear();
		listLastMoveIndicator.add(pickSqIdx);
		listLastMoveIndicator.add(placeSqIdx);
		if (whoseTurn == ChessPiece.PLAYER1) {
			listMovesTrackerPickSqIdxPlayer1.add(pickSqIdx);
			listMovesTrackerPlaceSqIdxPlayer1.add(placeSqIdx);
		}
		else {
			listMovesTrackerPickSqIdxPlayer2.add(pickSqIdx);
			listMovesTrackerPlaceSqIdxPlayer2.add(placeSqIdx);
		}


		if (chessPiecePick.isPawn) {
			checkPawnPromotion(chessPiecePick, isAITestMove);
		}

		/*Check how many pieces are alive*/
		byte numPiecesAliveP1 = 0;
		byte numPiecesAliveP2 = 0;
		for (ChessPiece chessPiece : listOfChessPieces) {
			if (chessPiece.pieceOwner==ChessPiece.PLAYER1 && chessPiece.isAlive) {
				numPiecesAliveP1++;
			}
			else if (chessPiece.pieceOwner == ChessPiece.PLAYER2 && chessPiece.isAlive) {
				numPiecesAliveP2++;
			}
		}
		numPiecesAlive.clear();
		numPiecesAlive.add(numPiecesAliveP1);
		numPiecesAlive.add(numPiecesAliveP2);
		if (!isGameAIObject) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogWarningMsg("Game.movePieceAction, numPiecesAliveP1=" + numPiecesAliveP1 + ", numPiecesAliveP2=" + numPiecesAliveP2);
			}
		}

		/*If only two pieces are alive then check if they are both bishops and if they are on opposite colored squares */
		if (numPiecesAliveP1==1 && numPiecesAliveP2 == 1) {
			int sqColorBishopPlayer1=ChessBoardView.SQUARE_COLOR_NONE;
			int sqColorBishopPlayer2=ChessBoardView.SQUARE_COLOR_NONE;
			boolean isBishopAlivePlayer1=false;
			boolean isBishopAlivePlayer2=false;

			for (ChessPiece chessPiece : listOfChessPieces) {
				if (chessPiece.pieceOwner==ChessPiece.PLAYER1 && chessPiece.isAlive && chessPiece.pieceType == ChessPiece.BISHOP) {
					sqColorBishopPlayer1 = ChessBoardView.getSquareColor(chessPiece.pieceLocation);
					isBishopAlivePlayer1 = true;
				}
				if (chessPiece.pieceOwner==ChessPiece.PLAYER2 && chessPiece.isAlive && chessPiece.pieceType == ChessPiece.BISHOP) {
					sqColorBishopPlayer2 = ChessBoardView.getSquareColor(chessPiece.pieceLocation);
					isBishopAlivePlayer2 = true;
				}
			}
			if (isBishopAlivePlayer1 && isBishopAlivePlayer2) { //Each player has a bishop alive each, now check if same square color end game in draw
				if (sqColorBishopPlayer1 != sqColorBishopPlayer2) {
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogWarningMsg("Game.movePieceAction, two idle bishops found");
					}
					endGameDraw();//Draw
				}
			}
		}
	}

	public void checkPawnPromotion(ChessPiece chessPiecePromotionCandidate, boolean isAITestMove) {
		//if (!isGameAIObject) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.checkPawnPromotion, test for piece @ (" + chessPiecePromotionCandidate.pieceLocation + ")\n");
		}
		//}
		if (chessPiecePromotionCandidate.pieceOwner == ChessPiece.PLAYER1) {
			if (chessPiecePromotionCandidate.pieceLocation > 56) { //ready for promotion
				//if (!isGameAIObject) {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("Game.checkPawnPromotion, ready for promotion, arrayPromotion_Player1=" + arrayPromotion_Player1.toString() + "\n");
				}
				//}
				chessPiecePromotionCandidate.pieceType = arrayPromotion_Player1[chessPiecePromotionCandidate.pieceLocation-57];
				chessPiecePromotionCandidate.isPawn = false;
				if (!isAITestMove) {
					chessPiecePromotionCandidate.setPieceImage(chessBoard.mySqWidth,this);
				}
			}
		}
		if (chessPiecePromotionCandidate.pieceOwner == ChessPiece.PLAYER2) {
			if (chessPiecePromotionCandidate.pieceLocation < 9) { //ready for promotion
				//if (!isGameAIObject) {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("Game.checkPawnPromotion, ready for promotion, arrayPromotion_Player2=" + arrayPromotion_Player2.toString() + "\n");
				}
				//}
				chessPiecePromotionCandidate.pieceType = arrayPromotion_Player2[chessPiecePromotionCandidate.pieceLocation-1];
				chessPiecePromotionCandidate.isPawn = false;
				if (!isAITestMove) {
					chessPiecePromotionCandidate.setPieceImage(chessBoard.mySqWidth,this);
				}
			}
		}
	}
	
	public void updateMoveArrays(byte pickSqIdx, byte placeSqIdx) {
		if (!isGameAIObject) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("Game.updateMoveArrays(" + pickSqIdx + "," + placeSqIdx + "), whoseTurn=" + whoseTurn + "\n");
			}
		}
		listLegalPlace.clear();
		listLegalPick.clear();
		for (ChessPiece curChessPiece : listOfChessPieces) {
			if (curChessPiece.isAlive) {
				/*Globals.postCallFlowLogMsg("Game.updateMoveArrays: listInfluence(" + curChessPiece.listInfluence + 
						"), pickSqIdx(" + pickSqIdx + "), placeSqIdx(" + placeSqIdx + ")\n");*/
				if (curChessPiece.listInfluence.contains(pickSqIdx) || curChessPiece.listInfluence.contains(placeSqIdx)) {
					getNewMoves(curChessPiece);
					/*Globals.postCallFlowLogMsg("Game.updateMoveArrays: pcLoc(" + curChessPiece.pieceLocation +
							"), listMoves(" + curChessPiece.listMoves.toString() + 
							"), listKills(" + curChessPiece.listKills.toString() + ")\n");*/
				}
			}
		}
	}
	
	public void createListLegalPick() {
		if (!isGameAIObject) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("Game.createListLegalPick():whoseTurn=" + whoseTurn + "\n");
			}
		}
		listLegalPickBlocked.clear();
		mapPickBlockReason.clear();
		isKillMode = false;
		numKills = 0;
		for (ChessPiece curChessPiece : listOfChessPieces) {
			if (curChessPiece.isAlive && (curChessPiece.pieceOwner==whoseTurn)) {
				int numKillsCurPiece = curChessPiece.listKills.size();
                //Globals.postCallFlowLogErrorMsg("DELME0:createListLegalPick,numKillsCurPiece="+numKillsCurPiece);

				numKills += numKillsCurPiece;
				if (numKillsCurPiece > 0) {
					listLegalPick.add(curChessPiece.pieceLocation);
                    //Globals.postCallFlowLogErrorMsg("DELME1:createListLegalPick,pieceLocation="+curChessPiece.pieceLocation);
				}
			}
		}
		//Globals.postCallFlowLogMsg("Game.createListLegalPick() - ListLegalPick(Kills) = " + listLegalPick.toString() + "\n");
		if (numKills>0) {
			isKillMode = true;
		}
		//isKillMode = false;
		if (!isKillMode) {
			listLegalPick.clear();
			for (ChessPiece curChessPiece : listOfChessPieces) {
				if (curChessPiece.isAlive && (curChessPiece.pieceOwner==whoseTurn)) {
					if (curChessPiece.listMoves.size() > 0) {
						listLegalPick.add(curChessPiece.pieceLocation);
                        //Globals.postCallFlowLogErrorMsg("DELME2:createListLegalPick,pieceLocation="+curChessPiece.pieceLocation);
					}
				}
			}
			if (numConsecutiveNonKillMoves > 0) {
				buildAntiShufflePickLists();
			}
		}
		if (listLegalPick.size() == 0) {
			endGame(ChessPiece.PLAYER_NONE);
		}

		//Globals.postCallFlowLogMsg("Game.createListLegalPick() - ListLegalPick(Moves) = " + listLegalPick.toString() + "\n");
	}

	
	//@SuppressWarnings("unused")
	private void getNewMoves(ChessPiece curChessPiece) {
		if (!isGameAIObject) {
			//Globals.postCallFlowLogMsg("Game.getNewMoves(" + curChessPiece.getPieceTypeString() + ",owner="+curChessPiece.pieceOwner+")\n");
		}
		
		// First get the array of moves and kills for the current piece
		ArrayList<ArrayList<Byte>> arrayListMovesAllDir;
		ArrayList<ArrayList<Byte>> arrayListKillsAllDir;
		//ArrayList<ArrayList<ArrayList<Byte>>> arrayListMovesPawn;
		if (curChessPiece.isPawn) {
			//arrayListMovesPawn = arrayListMovesAll.get(8);
			//Globals.postCallFlowLogMsg("Game.getNewMoves - arrayListPawnUpMoveFirst - " + arrayListMovesPawn.toString() + "\n");
			/*The +1, +2, +3 etc are used to select between the different types of pawn move arrays, upmove, upkill, upmovefirst etc*/
			if (curChessPiece.pieceOwner == ChessPiece.PLAYER1) {
				arrayListKillsAllDir = arrayListMovesAll.get((int) curChessPiece.pieceType+2).get(curChessPiece.pieceLocation-1);
				if (curChessPiece.hasMoved) {
					arrayListMovesAllDir = arrayListMovesAll.get((int) curChessPiece.pieceType+1).get(curChessPiece.pieceLocation-1);
				} else {
					arrayListMovesAllDir = arrayListMovesAll.get((int) curChessPiece.pieceType).get(curChessPiece.pieceLocation-1);
				}
			} else {
				arrayListKillsAllDir = arrayListMovesAll.get((int) curChessPiece.pieceType+5).get(curChessPiece.pieceLocation-1);
				if (curChessPiece.hasMoved) {
					arrayListMovesAllDir = arrayListMovesAll.get((int) curChessPiece.pieceType+4).get(curChessPiece.pieceLocation-1);
				} else {
					arrayListMovesAllDir = arrayListMovesAll.get((int) curChessPiece.pieceType+3).get(curChessPiece.pieceLocation-1);
				}
			}
		} else {
			arrayListMovesAllDir = arrayListMovesAll.get((int) curChessPiece.pieceType).get(curChessPiece.pieceLocation-1);
			arrayListKillsAllDir = arrayListMovesAll.get((int) curChessPiece.pieceType).get(curChessPiece.pieceLocation-1);
		}
		if (!isGameAIObject) {
			//Globals.postCallFlowLogMsg("Game.getNewMoves(" + curChessPiece.pieceLocation + ") - arrayListMovesAllDir(" + arrayListMovesAllDir.toString() + ")\n");
			//Globals.postCallFlowLogMsg("Game.getNewMoves(" + curChessPiece.pieceLocation + ") - arrayListKillsAllDir(" + arrayListKillsAllDir.toString() + ")\n");
		}

		curChessPiece.listKillMoves.clear();
		curChessPiece.listKills.clear();
		curChessPiece.listMoves.clear();
		curChessPiece.listInfluence.clear();

		for (ArrayList<Byte> arrayListMovesCurDir : arrayListMovesAllDir) {
			boolean doneWithThisDirection = false;
			for (byte curMoveSqIdx : arrayListMovesCurDir) {
				if (!doneWithThisDirection) {
					if (isChessBoardSqEmpty.get(curMoveSqIdx-1)) {
						curChessPiece.listMoves.add(curMoveSqIdx);
					} else {
						doneWithThisDirection = true;
					}
					curChessPiece.listKillMoves.add(curMoveSqIdx);
					curChessPiece.listInfluence.add(curMoveSqIdx);
				}
			}
		}
		for (ArrayList<Byte> arrayListKillsCurDir : arrayListKillsAllDir) {
			boolean doneWithThisDirection = false;
			for (byte curKillSqIdx : arrayListKillsCurDir) {
				if (!doneWithThisDirection) {
					if (!isChessBoardSqEmpty.get(curKillSqIdx-1)) {
						doneWithThisDirection = true;
						byte chessPieceOnKillSqIdx = chessBoardSqPieceIdx.get(curKillSqIdx-1);
						ChessPiece chessPieceOnKillSq = listOfChessPieces.get(chessPieceOnKillSqIdx); 
						if (curChessPiece.pieceOwner != chessPieceOnKillSq.pieceOwner) {
							curChessPiece.listKills.add(curKillSqIdx);
						}
					}
					if (curChessPiece.listKillMoves.add(curKillSqIdx)) {

					}
					curChessPiece.listKillMoves.add(curKillSqIdx);
					curChessPiece.listInfluence.add(curKillSqIdx);
				}
			}
		}

		if (!isGameAIObject) {
			//Globals.postCallFlowLogMsg("Game.getNewMoves(" + curChessPiece.getPieceTypeString() + ").listMoves=" + curChessPiece.listMoves.toString());
			//Globals.postCallFlowLogMsg("Game.getNewMoves(" + curChessPiece.getPieceTypeString() + ").listKills=" + curChessPiece.listKills.toString());
			//Globals.postCallFlowLogMsg("Game.getNewMoves(" + curChessPiece.getPieceTypeString() + ").listKillMoves=" + curChessPiece.listKillMoves.toString());
			//Globals.postCallFlowLogMsg("Game.getNewMoves(" + curChessPiece.getPieceTypeString() + ").listInfluence=" + curChessPiece.listInfluence.toString());
		}
	}

	// ---- Anti-shuffle helpers ----

	private long computePositionHash(byte player) {
		long hash = 1L;
		for (ChessPiece p : listOfChessPieces) {
			if (p.isAlive && p.pieceOwner == player) {
				hash = hash * 131L + p.pieceLocation * 67L + p.pieceType;
			}
		}
		return hash;
	}

	private long computePositionHashAfterMove(byte player, byte fromSq, byte toSq) {
		long hash = 1L;
		for (ChessPiece p : listOfChessPieces) {
			if (p.isAlive && p.pieceOwner == player) {
				byte loc = (p.pieceLocation == fromSq) ? toSq : p.pieceLocation;
				hash = hash * 131L + loc * 67L + p.pieceType;
			}
		}
		return hash;
	}

	public long computeCompositeDistance() {
		long dist = 0;
		for (ChessPiece mine : listOfChessPieces) {
			if (!mine.isAlive || mine.pieceOwner != whoseTurn) continue;
			int myRow = (mine.pieceLocation - 1) / 8;
			int myCol = (mine.pieceLocation - 1) % 8;
			for (ChessPiece opp : listOfChessPieces) {
				if (!opp.isAlive || opp.pieceOwner == whoseTurn) continue;
				int dr = myRow - (opp.pieceLocation - 1) / 8;
				int dc = myCol - (opp.pieceLocation - 1) % 8;
				dist += dr * dr + dc * dc;
			}
		}
		return dist;
	}

	private long computeCompositeDistanceAfterMove(byte fromSq, byte toSq) {
		long dist = 0;
		int toRow = (toSq - 1) / 8, toCol = (toSq - 1) % 8;
		for (ChessPiece mine : listOfChessPieces) {
			if (!mine.isAlive || mine.pieceOwner != whoseTurn) continue;
			int myRow = (mine.pieceLocation == fromSq) ? toRow : (mine.pieceLocation - 1) / 8;
			int myCol = (mine.pieceLocation == fromSq) ? toCol : (mine.pieceLocation - 1) % 8;
			for (ChessPiece opp : listOfChessPieces) {
				if (!opp.isAlive || opp.pieceOwner == whoseTurn) continue;
				int dr = myRow - (opp.pieceLocation - 1) / 8;
				int dc = myCol - (opp.pieceLocation - 1) % 8;
				dist += dr * dr + dc * dc;
			}
		}
		return dist;
	}

	/** Returns bitmask of BLOCK_REASON_* flags for the given pick→place, 0 if the move is allowed. */
	public int getPlaceBlockReason(ArrayList<Long> history, boolean distActive, long curDist, byte pickSq, byte placeSq) {
		int reason = 0;
		long newHash = computePositionHashAfterMove(whoseTurn, pickSq, placeSq);
		if (history.contains(newHash)) reason |= BLOCK_REASON_REPETITION;
		if (distActive) {
			ChessPiece movingPiece = listOfChessPieces.get(chessBoardSqPieceIdx.get(pickSq - 1));
			if (!movingPiece.isPawn) {
				long newDist = computeCompositeDistanceAfterMove(pickSq, placeSq);
				if (newDist >= curDist) reason |= BLOCK_REASON_DISTANCE;
			}
		}
		return reason;
	}

	private void buildAntiShufflePickLists() {
		ArrayList<Long> history = (whoseTurn == ChessPiece.PLAYER1) ? positionHistoryP1 : positionHistoryP2;
		boolean distActive = (numConsecutiveNonKillMoves >= COMPOSITE_DIST_LULL_THRESHOLD);
		long curDist = distActive ? computeCompositeDistance() : 0;

		ArrayList<Byte> goodPicks = new ArrayList<>();
		for (Byte pickSq : new ArrayList<>(listLegalPick)) {
			ChessPiece piece = listOfChessPieces.get(chessBoardSqPieceIdx.get(pickSq - 1));
			boolean hasGoodPlace = false;
			int worstReason = 0;
			for (Byte placeSq : piece.listMoves) {
				int reason = getPlaceBlockReason(history, distActive, curDist, pickSq, placeSq);
				if (reason == 0) { hasGoodPlace = true; break; }
				worstReason |= reason;
			}
			if (hasGoodPlace) {
				goodPicks.add(pickSq);
			} else {
				listLegalPickBlocked.add(pickSq);
				mapPickBlockReason.put(pickSq & 0xFF, worstReason);
			}
		}
		// Fallback: if every pick is blocked, restore all (never freeze)
		if (goodPicks.isEmpty()) {
			listLegalPickBlocked.clear();
			mapPickBlockReason.clear();
			return;
		}
		listLegalPick.clear();
		listLegalPick.addAll(goodPicks);
	}

	private void buildPlaceBlockLists(byte pickSq) {
		if (listLegalPlace.isEmpty()) return;
		ArrayList<Long> history = (whoseTurn == ChessPiece.PLAYER1) ? positionHistoryP1 : positionHistoryP2;
		boolean distActive = (numConsecutiveNonKillMoves >= COMPOSITE_DIST_LULL_THRESHOLD);
		long curDist = distActive ? computeCompositeDistance() : 0;

		ArrayList<Byte> goodPlaces = new ArrayList<>();
		for (Byte placeSq : listLegalPlace) {
			int reason = getPlaceBlockReason(history, distActive, curDist, pickSq, placeSq);
			if (reason == 0) {
				goodPlaces.add(placeSq);
			} else {
				listLegalPlaceBlocked.add(placeSq);
				mapPlaceBlockReason.put(placeSq & 0xFF, reason);
			}
		}
		// Fallback: if every destination is blocked, restore all (never freeze)
		if (goodPlaces.isEmpty()) {
			listLegalPlaceBlocked.clear();
			mapPlaceBlockReason.clear();
			return;
		}
		listLegalPlace = goodPlaces;
	}

	/**
	 * Post-search filter for AI/SIM moves. Returns a non-blocked [pick, place] if one exists,
	 * otherwise returns the preferred move unchanged (never freeze the AI).
	 */
	public int[] findAntiShuffleValidMove(byte preferredPick, byte preferredPlace) {
		if (isKillMode || numConsecutiveNonKillMoves == 0) return new int[]{preferredPick, preferredPlace};
		ArrayList<Long> history = (whoseTurn == ChessPiece.PLAYER1) ? positionHistoryP1 : positionHistoryP2;
		boolean distActive = (numConsecutiveNonKillMoves >= COMPOSITE_DIST_LULL_THRESHOLD);
		long curDist = distActive ? computeCompositeDistance() : 0;

		if (getPlaceBlockReason(history, distActive, curDist, preferredPick, preferredPlace) == 0) {
			return new int[]{preferredPick, preferredPlace};
		}
		// Try to find a valid place for the preferred pick
		for (Byte place : listOfChessPieces.get(chessBoardSqPieceIdx.get(preferredPick - 1)).listMoves) {
			if (getPlaceBlockReason(history, distActive, curDist, preferredPick, place) == 0) {
				return new int[]{preferredPick, place};
			}
		}
		// Try any pick from the filtered listLegalPick
		for (Byte pick : listLegalPick) {
			for (Byte place : listOfChessPieces.get(chessBoardSqPieceIdx.get(pick - 1)).listMoves) {
				if (getPlaceBlockReason(history, distActive, curDist, pick, place) == 0) {
					return new int[]{pick, place};
				}
			}
		}
		return new int[]{preferredPick, preferredPlace}; // absolute fallback
	}

	public void swapTurn() {
		if (whoseTurn == ChessPiece.PLAYER1) {
			whoseTurn = ChessPiece.PLAYER2;
		} else {
			whoseTurn = ChessPiece.PLAYER1;
		}
		if (!isGameAIObject) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("Game.swapTurn() - newPlayer(Player" + (whoseTurn) + ")\n");
			}
		}
	}


	public void resetGameTimer() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameObject.resetGameTimer()\n");
		}
		gameTimer = countDownTimerMax;
		gameTimerFine = 0;
	}

	public void endGameDraw() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.endGameDraw(whichPlayerResigned=" + whichPlayerResigned + ")\n");
		}
		isGameStalemate = false;
		listLegalPick.clear();
		listLegalPlace.clear();
		gameResult = GAMERESULT_DRAW;
		gameWinner = ChessPiece.PLAYER_NONE;
		isGameOver = true;
	}

	public void endGame(byte whichPlayerResigned) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.endGame(whichPlayerResigned=" + whichPlayerResigned + ")\n");
		}
		byte numAliveP1=0;
		byte numAliveP2=0;
		isGameStalemate = false;
		listLegalPick.clear();
		listLegalPlace.clear();

		if (whichPlayerResigned == ChessPiece.PLAYER_LOSTConnection) {
			gameWinner = ChessPiece.PLAYER_NONE;
		}
		else {
			for (ChessPiece piece : listOfChessPieces) {
				if (piece.pieceOwner == ChessPiece.PLAYER1 && piece.isAlive) {
					numAliveP1++;
				}
				if (piece.pieceOwner == ChessPiece.PLAYER2 && piece.isAlive) {
					numAliveP2++;
				}
			}
			if (whichPlayerResigned == ChessPiece.PLAYER2) {
				gameWinner = ChessPiece.PLAYER1;
			}
			else if (whichPlayerResigned == ChessPiece.PLAYER1) {
				gameWinner = ChessPiece.PLAYER2;
			}
			else {
				if (numAliveP1 >0 && numAliveP2 > 0) {
					/*This is a stalemate case, modified on Oct 31st, 2015 to be a win for the player stalemated*/
					gameWinner = whoseTurn;
					isGameStalemate = true;
				} else {
					if (numAliveP1==0) {
						gameWinner = ChessPiece.PLAYER1;
					} else {
						gameWinner = ChessPiece.PLAYER2;
					}
				}

			}
		}

		if (gameWinner==ChessPiece.PLAYER2) {
			gameResult = GAMERESULT_WIN; //since we are player2
		}
		else if(gameWinner==ChessPiece.PLAYER1) {
			gameResult = GAMERESULT_LOSS;
		}
		else {
			gameResult = GAMERESULT_DRAW;
		}


		isGameOver = true;
	}
	
	//@SuppressWarnings("unused")
	public void initializeGame() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("GameObject.initializeGame()\n");
		}
		listOfChessPieces.clear();
		byte[] initArrayPiecesPlayer1 = {ChessPiece.ROOK, ChessPiece.HORSE, ChessPiece.BISHOP,
				ChessPiece.KING, ChessPiece.QUEEN, ChessPiece.BISHOP, ChessPiece.HORSE, 
				ChessPiece.ROOK, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, 
				ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN};
		byte[] initArrayPiecesPlayer2 = {ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, 
				ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
				ChessPiece.ROOK, ChessPiece.HORSE, ChessPiece.BISHOP, 
				ChessPiece.KING, ChessPiece.QUEEN, ChessPiece.BISHOP, ChessPiece.HORSE, 
				ChessPiece.ROOK};
		byte[] initListLegalPickPlayer1 = new byte[] {2,7,9,10,11,12,13,14,15,16};
		byte[] initListLegalPickPlayer2 = new byte[] {49,50,51,52,53,54,55,56,58,63};
		
		listLegalPick.clear();
		if (whoseTurn==ChessPiece.PLAYER1) {
			for (byte pick : initListLegalPickPlayer1) {
				listLegalPick.add(pick);
			}
		}
		else {
			for (byte pick : initListLegalPickPlayer2) {
				listLegalPick.add(pick);
			}
		}
		byte[][] initListKills =  new byte[][] {
				{},
				{},
				{},
				{},
				{},
				{},
				{},
				{},
				{},
				{},
				{},
				{},
				{},
				{},
				{},
				{},
			};

		byte[][] initListMovesPlayer1 =  new byte[][] {
				{},
				{17,19},
				{},
				{},
				{},
				{},
				{22,24},
				{},
				{17,25},
				{18,26},
				{19,27},
				{20,28},
				{21,29},
				{22,30},
				{23,31},
				{24,32}			
			};
		
		byte[][] initListMovesPlayer2 =  new byte[][]  {
				{41,33},
				{42,34},
				{43,35},
				{44,36},
				{45,37},
				{46,38},
				{47,39},
				{48,40},
				{},
				{41,43},
				{},
				{},
				{},
				{},
				{46,48},
				{},
			};

		byte[][] initListKillMovesPlayer1 = new byte[][] {
				{2,9},
				{17,19,12},
				{10,12},
				{3,11,12,13,5},
				{4,12,13,14,6},
				{13,15},
				{13,22,24},
				{7,16},
				{18},
				{17,19},
				{18,20},
				{19,21},
				{20,22},
				{21,23},
				{22,24},
				{24},
		};
		
		byte[][] initListKillMovesPlayer2 = new byte[][] {
				{42},
				{41,43},
				{42,44},
				{43,45},
				{44,46},
				{45,47},
				{46,48},
				{48},
				{49,58},
				{41,43,52},
				{50,52},
				{59,51,52,53,61},
				{60,52,53,54,62},
				{53,55},
				{53,48,48},
				{56,63},
		};

		
		byte[][] initListInfluencePlayer1 = new byte[][] {
				{2,9},
				{17,19,12},
				{10,12},
				{3,11,12,13,5},
				{4,12,13,14,6},
				{13,15},
				{13,22,24},
				{7,16},
				{17,18,25},
				{17,18,19,26},
				{18,19,20,27},
				{19,20,21,28},
				{20,21,22,29},
				{21,22,23,30},
				{22,23,24,31},
				{23,24,32},
		};
		
		byte[][] initListInfluencePlayer2 = new byte[][] {
				{41,42,33},
				{41,42,43,34},
				{42,43,44,35},
				{43,44,45,36},
				{44,45,46,37},
				{45,46,47,38},
				{46,47,48,39},
				{47,48,40},
				{49,58},
				{41,43,52},
				{50,52},
				{59,51,52,53,61},
				{60,52,53,54,62},
				{53,55},
				{53,46,48},
				{56,63},
		};
		
		
		byte curSqIdx=0;
		byte sqPieceIdx=0;
		byte pieceIdx=0;
		chessBoardSqPieceType.clear();
		chessBoardSqPieceIdx.clear();
		for (byte piecesTypePlayer1 : initArrayPiecesPlayer1) {
            if (piecesTypePlayer1 != ChessPiece.NONE) {
                chessBoardSqPieceType.add(piecesTypePlayer1);
                chessBoardSqPieceIdx.add(sqPieceIdx);
                isChessBoardSqEmpty.add(false);
                ChessPiece gameInitChessPieceObject;
                gameInitChessPieceObject = new ChessPiece(myContext, piecesTypePlayer1,
                        ++curSqIdx, ChessPiece.PLAYER1);
                for (byte curMove : initListMovesPlayer1[pieceIdx]) {
                    gameInitChessPieceObject.listMoves.add(curMove);
                }
                for (byte curKill : initListKills[pieceIdx]) {
                    gameInitChessPieceObject.listKills.add(curKill);
                }
                for (byte curKillMove : initListKillMovesPlayer1[pieceIdx]) {
                    gameInitChessPieceObject.listKillMoves.add(curKillMove);
                }
                for (byte curSqInfluence : initListInfluencePlayer1[pieceIdx]) {
                    gameInitChessPieceObject.listInfluence.add(curSqInfluence);
                }
                listOfChessPieces.add(gameInitChessPieceObject);
                pieceIdx++; sqPieceIdx++;
            }
            else {
                chessBoardSqPieceType.add(ChessPiece.NONE);
                chessBoardSqPieceIdx.add((byte) 0);
                isChessBoardSqEmpty.add(true);
                curSqIdx++;
                pieceIdx++;
            }
		}
		for (int k=0;k<32;k++) {
			chessBoardSqPieceType.add(ChessPiece.NONE);
			chessBoardSqPieceIdx.add((byte) 0);
			isChessBoardSqEmpty.add(true);
			curSqIdx++;
			
		}
		pieceIdx=0;
		for (byte piecesTypePlayer2 : initArrayPiecesPlayer2) {
            if (piecesTypePlayer2 != ChessPiece.NONE) {
                chessBoardSqPieceType.add(piecesTypePlayer2);
                chessBoardSqPieceIdx.add(sqPieceIdx);
                isChessBoardSqEmpty.add(false);
                ChessPiece gameInitChessPieceObject;
                gameInitChessPieceObject = new ChessPiece(myContext, piecesTypePlayer2,
                        ++curSqIdx, ChessPiece.PLAYER2);
                for (byte curMove : initListMovesPlayer2[pieceIdx]) {
                    gameInitChessPieceObject.listMoves.add(curMove);
                }
                for (byte curKill : initListKills[pieceIdx]) {
                    gameInitChessPieceObject.listKills.add(curKill);
                }
                for (byte curKillMove : initListKillMovesPlayer2[pieceIdx]) {
                    gameInitChessPieceObject.listKillMoves.add(curKillMove);
                }
                for (byte curSqInfluence : initListInfluencePlayer2[pieceIdx]) {
                    gameInitChessPieceObject.listInfluence.add(curSqInfluence);
                }
                listOfChessPieces.add(gameInitChessPieceObject);
                pieceIdx++; sqPieceIdx++;
            }
            else {
                chessBoardSqPieceType.add(ChessPiece.NONE);
                chessBoardSqPieceIdx.add((byte) 0);
                isChessBoardSqEmpty.add(true);
                curSqIdx++;
                pieceIdx++;
            }
		}
        numPiecesAlive.add((byte) 16); /*Player 1*/
        numPiecesAlive.add((byte) 16); /*Player 2*/
	}

    public void initializePieceTypesAndLocations(int scenario) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.initializeGameRaw()");
		}


		/*This is the piece map for a basic game scenario*/
        byte[] initArrayPiecesPlayer1_white = {ChessPiece.ROOK, ChessPiece.HORSE, ChessPiece.BISHOP,
                ChessPiece.KING, ChessPiece.QUEEN, ChessPiece.BISHOP, ChessPiece.HORSE,
                ChessPiece.ROOK, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
                ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN};
        byte[] initArrayPiecesPlayer2_black = {ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
                ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
                ChessPiece.ROOK, ChessPiece.HORSE, ChessPiece.BISHOP,
                ChessPiece.KING, ChessPiece.QUEEN, ChessPiece.BISHOP, ChessPiece.HORSE,
                ChessPiece.ROOK};
		byte[] initArrayPiecesPlayer1_black = {ChessPiece.ROOK, ChessPiece.HORSE, ChessPiece.BISHOP,
				ChessPiece.QUEEN, ChessPiece.KING, ChessPiece.BISHOP, ChessPiece.HORSE,
				ChessPiece.ROOK, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
				ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN};
		byte[] initArrayPiecesPlayer2_white = {ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
				ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
				ChessPiece.ROOK, ChessPiece.HORSE, ChessPiece.BISHOP,
				ChessPiece.QUEEN, ChessPiece.KING, ChessPiece.BISHOP, ChessPiece.HORSE,
				ChessPiece.ROOK};
		byte[] initArrayPiecesSqIdxPlayer1 = new byte[] {1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16};
        byte[] initArrayPiecesSqIdxPlayer2 = new byte[] {49,50,51,52,53,54,55,56,57,58,59,60,61,62,63,64};


		/*This is the piece map for a tutorial pick scenario*/
		byte[] initArrayPiecesPlayer1_tutorial_pick_white = {};
		byte[] initArrayPiecesPlayer2_tutorial_pick_black = {ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
				ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
				ChessPiece.ROOK, ChessPiece.HORSE, ChessPiece.BISHOP,
				ChessPiece.KING, ChessPiece.QUEEN, ChessPiece.BISHOP, ChessPiece.HORSE,
				ChessPiece.ROOK};
		byte[] initArrayPiecesPlayer1_tutorial_pick_black = {};
		byte[] initArrayPiecesPlayer2_tutorial_pick_white = {ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
				ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN, ChessPiece.PAWN,
				ChessPiece.ROOK, ChessPiece.HORSE, ChessPiece.BISHOP,
				ChessPiece.QUEEN, ChessPiece.KING, ChessPiece.BISHOP, ChessPiece.HORSE,
				ChessPiece.ROOK};
		byte[] initArrayPiecesSqIdxPlayer1_tutorial_pick = new byte[] {};
		byte[] initArrayPiecesSqIdxPlayer2_tutorial_pick = new byte[] {49,50,51,52,53,54,55,56,57,58,59,60,61,62,63,64};


		/*This is the piece map for a tutorial attack scenario*/
        byte[] initArrayPiecesPlayer1_tutorial_attack_white = {ChessPiece.ROOK};
        byte[] initArrayPiecesPlayer2_tutorial_attack_black = {ChessPiece.ROOK, ChessPiece.HORSE};
		byte[] initArrayPiecesPlayer1_tutorial_attack_black = {ChessPiece.ROOK};
		byte[] initArrayPiecesPlayer2_tutorial_attack_white = {ChessPiece.ROOK, ChessPiece.HORSE};
		byte[] initArrayPiecesSqIdxPlayer1_tutorial_attack = new byte[] {8};
        byte[] initArrayPiecesSqIdxPlayer2_tutorial_attack = new byte[] {64,23};

		/*This is the piece map for a tutorial get kill scenario*/
		byte[] initArrayPiecesPlayer1_tutorial_get_kill_white = {ChessPiece.ROOK};
		byte[] initArrayPiecesPlayer2_tutorial_get_kill_black = {ChessPiece.ROOK};
		byte[] initArrayPiecesPlayer1_tutorial_get_kill_black = {ChessPiece.ROOK};
		byte[] initArrayPiecesPlayer2_tutorial_get_kill_white = {ChessPiece.ROOK};
		byte[] initArrayPiecesSqIdxPlayer1_tutorial_get_kill = new byte[] {1};
		byte[] initArrayPiecesSqIdxPlayer2_tutorial_get_kill = new byte[] {58};

		/*This is the piece map for a SCENARIO_TEST*/
		byte[] initArrayPiecesPlayer1_test_white = {ChessPiece.ROOK};
		byte[] initArrayPiecesPlayer2_test_black = {ChessPiece.ROOK};
		byte[] initArrayPiecesPlayer1_test_black = {ChessPiece.ROOK};
		byte[] initArrayPiecesPlayer2_test_white = {ChessPiece.ROOK};
		byte[] initArrayPiecesSqIdxPlayer1_test = new byte[] {1};
		byte[] initArrayPiecesSqIdxPlayer2_test = new byte[] {64};


		switch (scenario) {
			case SCENARIO_BASIC_GAME:
				if (pieceColorP2 == PIECE_COLOR_BLACK) {
					initializeScenario(initArrayPiecesPlayer1_white,initArrayPiecesPlayer2_black,initArrayPiecesSqIdxPlayer1,initArrayPiecesSqIdxPlayer2);
				}
				else {
					initializeScenario(initArrayPiecesPlayer1_black,initArrayPiecesPlayer2_white,initArrayPiecesSqIdxPlayer1,initArrayPiecesSqIdxPlayer2);
				}
				break;
			case SCENARIO_TUTORIAL_ONLY_ONE_SET:
				if (pieceColorP2 == PIECE_COLOR_BLACK) {
					initializeScenario(initArrayPiecesPlayer1_tutorial_pick_white,initArrayPiecesPlayer2_tutorial_pick_black,initArrayPiecesSqIdxPlayer1_tutorial_pick,initArrayPiecesSqIdxPlayer2_tutorial_pick);
				}
				else {
					initializeScenario(initArrayPiecesPlayer1_tutorial_pick_black,initArrayPiecesPlayer2_tutorial_pick_white,initArrayPiecesSqIdxPlayer1_tutorial_pick,initArrayPiecesSqIdxPlayer2_tutorial_pick);
				}
				break;
			case SCENARIO_TUTORIAL_ATTACK:
				if (pieceColorP2 == PIECE_COLOR_BLACK) {
					initializeScenario(initArrayPiecesPlayer1_tutorial_attack_white,initArrayPiecesPlayer2_tutorial_attack_black,initArrayPiecesSqIdxPlayer1_tutorial_attack,initArrayPiecesSqIdxPlayer2_tutorial_attack);
				}
				else {
					initializeScenario(initArrayPiecesPlayer1_tutorial_attack_black,initArrayPiecesPlayer2_tutorial_attack_white,initArrayPiecesSqIdxPlayer1_tutorial_attack,initArrayPiecesSqIdxPlayer1_tutorial_attack);
				}
				break;
			case SCENARIO_TUTORIAL_GET_KILL:
				if (pieceColorP2 == PIECE_COLOR_BLACK) {
					initializeScenario(initArrayPiecesPlayer1_tutorial_get_kill_white,initArrayPiecesPlayer2_tutorial_get_kill_black,initArrayPiecesSqIdxPlayer1_tutorial_get_kill,initArrayPiecesSqIdxPlayer2_tutorial_get_kill);
				}
				else {
					initializeScenario(initArrayPiecesPlayer1_tutorial_get_kill_black,initArrayPiecesPlayer2_tutorial_get_kill_white,initArrayPiecesSqIdxPlayer1_tutorial_get_kill,initArrayPiecesSqIdxPlayer2_tutorial_get_kill);
				}
				break;
			case SCENARIO_TEST:
				if (pieceColorP2 == PIECE_COLOR_BLACK) {
					initializeScenario(initArrayPiecesPlayer1_test_white,initArrayPiecesPlayer2_test_black,initArrayPiecesSqIdxPlayer1_test,initArrayPiecesSqIdxPlayer2_test);
				}
				else {
					initializeScenario(initArrayPiecesPlayer1_test_black,initArrayPiecesPlayer2_test_white,initArrayPiecesSqIdxPlayer1_test,initArrayPiecesSqIdxPlayer2_test);
				}
				break;
			default:
				break;
		}
    }

    private void initializeScenario(byte[] initArrayPiecesPlayer1, byte[] initArrayPiecesPlayer2, byte[] initArrayPiecesSqIdxPlayer1, byte[] initArrayPiecesSqIdxPlayer2) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.initializeScenario(), whoseTurn=" + whoseTurn + "\n");
		}
        listOfChessPieces.clear();


        ArrayList<Byte> initArrayListPiecesSqIdxPlayer1 = new ArrayList<Byte>();
        for (byte b : initArrayPiecesSqIdxPlayer1) {
            initArrayListPiecesSqIdxPlayer1.add(b);
        }
        ArrayList<Byte> initArrayListPiecesSqIdxPlayer2 = new ArrayList<Byte>();
        for (byte b : initArrayPiecesSqIdxPlayer2) {
            initArrayListPiecesSqIdxPlayer2.add(b);
        }

        byte numPiecesAliveP1 = 0;
        byte numPiecesAliveP2 = 0;

        for (byte sqIdx = 0; sqIdx <64; sqIdx++) {
            chessBoardSqPieceType.add(ChessPiece.NONE);
            chessBoardSqPieceIdx.add((byte) 0);
            isChessBoardSqEmpty.add(false);
        }

        byte sqPieceIdx = 0;
        for (byte sqIdx = 0; sqIdx <64; sqIdx++) {
            byte sqNum = sqIdx;
            sqNum+=1;
            if (initArrayListPiecesSqIdxPlayer1.contains(sqNum)) {
                byte pieceType = initArrayPiecesPlayer1[initArrayListPiecesSqIdxPlayer1.indexOf(sqNum)];
                chessBoardSqPieceType.add(sqIdx,pieceType);
                chessBoardSqPieceIdx.add(sqIdx,sqPieceIdx);
                isChessBoardSqEmpty.add(sqIdx,false);
                ChessPiece gameInitChessPieceObject;
                numPiecesAliveP1++;
                gameInitChessPieceObject = new ChessPiece(myContext, pieceType,
                        sqNum, ChessPiece.PLAYER1);
                listOfChessPieces.add(gameInitChessPieceObject);
                sqPieceIdx++;
            }
            else if (initArrayListPiecesSqIdxPlayer2.contains(sqNum)) {
                byte pieceType = initArrayPiecesPlayer2[initArrayListPiecesSqIdxPlayer2.indexOf(sqNum)];
                chessBoardSqPieceType.add(sqIdx,pieceType);
                chessBoardSqPieceIdx.add(sqIdx,sqPieceIdx);
                isChessBoardSqEmpty.add(sqIdx,false);
                numPiecesAliveP2++;
                ChessPiece gameInitChessPieceObject;
                gameInitChessPieceObject = new ChessPiece(myContext, pieceType,
                        sqNum, ChessPiece.PLAYER2);
                listOfChessPieces.add(gameInitChessPieceObject);
                sqPieceIdx++;
            }
            else { /* sq is empty */
                chessBoardSqPieceType.add(sqIdx,ChessPiece.NONE);
                chessBoardSqPieceIdx.add(sqIdx,(byte) 0);
                isChessBoardSqEmpty.add(sqIdx,true);
            }
        }

        for (ChessPiece chessPiece : listOfChessPieces) {
            getNewMoves(chessPiece);
            //Globals.postCallFlowLogErrorMsg("Globals.initGameTournament(),pieceLocation="+chessPiece.pieceLocation+",pieceType="+chessPiece.pieceType);
        }

        numPiecesAlive.add(numPiecesAliveP1);
        numPiecesAlive.add(numPiecesAliveP2);

        //createListLegalPick();
    }

	/** This method implements reading all the csv files and extract move data*/
	public void initializeMovesStructure() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.initializeMoveStructure()");
		}
		int fileIdx=0;
		//TextView t = (TextView) findViewById(R.id.debug_text);
		arrayListMovesAll.clear();
		for (String filename : chessMovesFileNames) {
			//t.setText(t.getText()+filename+"\n");
			try {
				CSVReader reader = new CSVReader(new InputStreamReader(myContext.getAssets().open(filename+".csv")));
				List<String[]> myEntries = reader.readAll();
				reader.close();
				ArrayList<ArrayList<ArrayList<Byte>>> arrayListMovesCurPiece = new ArrayList<ArrayList<ArrayList<Byte>>>();
				ArrayList<ArrayList<Byte>> arrayListMovesCurPieceCurSq = new ArrayList<ArrayList<Byte>>();
				int rowIdx=1;
				for (String[] ssRow : myEntries) {
					ArrayList<Byte> arrayListMovesCurDir = new ArrayList<Byte>();
					for (String ssRowElement : ssRow) {
						if (!ssRowElement.equals("0")) {
							arrayListMovesCurDir.add(Byte.parseByte(ssRowElement));
						}
					}
					arrayListMovesCurPieceCurSq.add(arrayListMovesCurDir);
					if (arrayNumDir[fileIdx]==1) {
						arrayListMovesCurPiece.add(arrayListMovesCurPieceCurSq);
						arrayListMovesCurPieceCurSq = new ArrayList<ArrayList<Byte>>();
					} else {
						if (rowIdx>1) {
							if (rowIdx % arrayNumDir[fileIdx] == 0) {
								arrayListMovesCurPiece.add(arrayListMovesCurPieceCurSq);
								arrayListMovesCurPieceCurSq = new ArrayList<ArrayList<Byte>>();
							}
						}
						rowIdx++;
					}
				}
				arrayListMovesAll.add(arrayListMovesCurPiece);
				//t.setText(t.getText()+"\n"+arrayListMovesAll.toString());
				//t.setText(t.getText()+" -- (allPiece)\n");

			} catch (IOException e) {
				Toast.makeText(myContext,"Encountered fatal error in setup\nCannot startup game",Toast.LENGTH_LONG);
				}
			fileIdx++;
		}
	}

	public String getGameStateString() {
		/*
		static final int GAMESTATE_WAITPICK = 0; 
		static final int GAMESTATE_WAITPLACE = 1; 
		static final int GAMESTATE_WAITHOLD = 3; 
		static final int GAMESTATE_WAITHOLDPICK = 4; 
		static final int GAMESTATE_WAITHOLDPLACE = 5;
		*/ 
		String gameStateString;
		switch (gameState) {
		case GAMESTATE_WAITPICK:
			gameStateString = "WAITPICK";
			break;
		case GAMESTATE_WAITPLACE:
			gameStateString = "WAITPLACE";
			break;
		case GAMESTATE_WAITHOLD:
			gameStateString = "WAITHOLD";
			break;
		case GAMESTATE_WAITHOLDPICK:
			gameStateString = "WAITHOLDPICK";
			break;
		case GAMESTATE_WAITHOLDPLACE:
			gameStateString = "WAITHOLDPLACE";
			break;
		default:
			gameStateString = "ILLEGAL STATE, something is WROOONG BUDDY";
			break;
		}
		return gameStateString;
	}
	
	public void setChessBoardViewHandler(ChessBoardView view) {
		chessBoard = view;
	}

	public void setPieceColorP2(int pieceColorP2_here) {
		pieceColorP2 = pieceColorP2_here;
		if (pieceColorP2 == PIECE_COLOR_WHITE) {
			pieceColorP1 = PIECE_COLOR_BLACK;
		}
		else {
			pieceColorP1 = PIECE_COLOR_WHITE;
		}

		if (pieceColorP2 == PIECE_COLOR_BLACK) {
			arrayPromotion_Player1 = arrayPromotion_Player1_white;
			arrayPromotion_Player2 = arrayPromotion_Player2_black;
		}
		else {
			arrayPromotion_Player1 = arrayPromotion_Player1_black;
			arrayPromotion_Player2 = arrayPromotion_Player2_white;
		}
	}

    private int getRandomPieceColor() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.getRandomPieceColor()");
		}
        Random r = new Random();
        int retValRandomPieceColor = r.nextInt(2);

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Game.getRandomPieceColor(),retValRandomPieceColor=" + retValRandomPieceColor);
		}

        if (retValRandomPieceColor==0) {
            retValRandomPieceColor = PIECE_COLOR_BLACK;
        }
        else {
            retValRandomPieceColor = PIECE_COLOR_WHITE;
        }
        return retValRandomPieceColor;
    }

	public String getPieceColorString(int pieceColor) {
		if (pieceColor == PIECE_COLOR_BLACK) {
			return ("Black");
		}
		else {
			return ("White");
		}
	}


}
