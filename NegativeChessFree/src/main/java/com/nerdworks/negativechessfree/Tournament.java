package com.nerdworks.negativechessfree;

import android.content.Context;

import java.util.ArrayList;
import java.util.Random;

public class Tournament {
	
	
	public static int MAX_TOURNAMENT_ENTRIES = 2;

	public ArrayList<Integer> matchStatus = new ArrayList<Integer>();
	public ArrayList<Integer> matchWinner = new ArrayList<Integer>();

	public ArrayList<Integer> arraylistVirtualPlayerId = new ArrayList<Integer>();
	ArrayList<VirtualPlayer> listVirtualPlayers = new ArrayList<VirtualPlayer>(PLAYER_IDX_PLAYERMAX);
	
	public ArrayList<OnlineGameMessage> inboxTurnData = new ArrayList<OnlineGameMessage>(NUM_MAX_MESSAGES);
	public ArrayList<OnlineGameMessage> outboxTurnData = new ArrayList<OnlineGameMessage>(NUM_MAX_MESSAGES);
	
	public boolean isTournamentNeedToStart = true;
	public boolean isTournamentDone = false;
	
	public boolean isInboxTurnDataPending = false;
	public boolean isOutboxTurnDataPending = false;
	
	public int myPieceColor = Game.PIECE_COLOR_BLACK;
	
	public static final int PLAYER_IDX_NONE = -1;
	public static final int PLAYER_IDX_ALL = 0;
	public static final int PLAYER_IDX_PLAYER1 = 1;
	public static final int PLAYER_IDX_PLAYER2 = 2;
	public static final int PLAYER_IDX_PLAYER3 = 3;
	public static final int PLAYER_IDX_PLAYER4 = 4;
	public static final int PLAYER_IDX_PLAYER5 = 5;
	public static final int PLAYER_IDX_PLAYER6 = 6;
	public static final int PLAYER_IDX_PLAYER7 = 7;
	public static final int PLAYER_IDX_PLAYER8 = 8;
	public static final int PLAYER_IDX_PLAYERMAX = 9;
	
	
	public static final int TOURNAMENT_STATE = 0;
	
	public static final int MATCH_IDX_NONE = -1;
	public static final int MATCH_IDX_MATCH0 = 0;
	public static final int MATCH_IDX_MATCH1 = 1;
	public static final int MATCH_IDX_MATCH2 = 2;
	public static final int MATCH_IDX_MATCH3 = 3;
	public static final int MATCH_IDX_MATCH4 = 4;
	public static final int MATCH_IDX_MATCH5 = 5;
	public static final int MATCH_IDX_MATCH6 = 6;
	
	public static final int NUM_MATCHES = 7;
	public static final int NUM_MAX_MESSAGES = 8;
	
	
	public static final int TOURNAMENT_MATCH_STATUS_NOT_READY = 0;
	public static final int TOURNAMENT_MATCH_STATUS_IN_PROGRESS = 1;
	public static final int TOURNAMENT_MATCH_STATUS_READY_FOR_GAME = 2;
	public static final int TOURNAMENT_MATCH_STATUS_COMPLETE = 3;
	
	int myPlayerIdx = PLAYER_IDX_NONE;
	int myOpponentPlayerIdx = PLAYER_IDX_NONE;
	String myParticipantId;
	int myMatchIdx = MATCH_IDX_NONE;
	
	/*
	 * P1
	 * 	   	]match0
	 * P2
	 * 					]match4
	 * P3
	 * 		]match1
	 * P4
	 * 
	 * 								]match6
	 * 
	 * P5
	 * 		]match2
	 * P6
	 * 					]match5
	 * P7
	 * 		]match3
	 * P8
	 */
	private int[][] tournamentPlayerMatchList = new int[][] {
			{MATCH_IDX_NONE,MATCH_IDX_NONE,MATCH_IDX_NONE}, /*First entry applies to PLAYER_IDX_NONE, so useless data really*/
			{MATCH_IDX_MATCH0,MATCH_IDX_MATCH4,MATCH_IDX_MATCH6},
			{MATCH_IDX_MATCH0,MATCH_IDX_MATCH4,MATCH_IDX_MATCH6},
			{MATCH_IDX_MATCH1,MATCH_IDX_MATCH4,MATCH_IDX_MATCH6},
			{MATCH_IDX_MATCH1,MATCH_IDX_MATCH4,MATCH_IDX_MATCH6},
			{MATCH_IDX_MATCH2,MATCH_IDX_MATCH5,MATCH_IDX_MATCH6},
			{MATCH_IDX_MATCH2,MATCH_IDX_MATCH5,MATCH_IDX_MATCH6},
			{MATCH_IDX_MATCH3,MATCH_IDX_MATCH5,MATCH_IDX_MATCH6},
			{MATCH_IDX_MATCH3,MATCH_IDX_MATCH5,MATCH_IDX_MATCH6},
	};

	
	
	public Tournament() {
		/*Initialize the match status arraylists */
		for(int idx=0;idx<NUM_MATCHES;idx++) {
			matchStatus.add(TOURNAMENT_MATCH_STATUS_NOT_READY);
			matchWinner.add(PLAYER_IDX_NONE);
		}
	}
	
	public void setMyParticipantId(String participantId) {
		myParticipantId = participantId;
	}
	
	public void getMyNextMatchIdx() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.getMyNextMatchIdx(myPlayerIdx=" + myPlayerIdx + ")");
			Globals.postCallFlowLogMsg("Tournament.getMyNextMatchIdx(matchStatus=" + matchStatus.get(tournamentPlayerMatchList[myPlayerIdx][0]) + ")");
		}
		
		if (matchStatus.get(tournamentPlayerMatchList[myPlayerIdx][0]) == TOURNAMENT_MATCH_STATUS_READY_FOR_GAME) {
			myMatchIdx = tournamentPlayerMatchList[myPlayerIdx][0];/* If first round game is ready for game, then that's the game to play */
		} 
		else if (matchStatus.get(tournamentPlayerMatchList[myPlayerIdx][0]) == TOURNAMENT_MATCH_STATUS_COMPLETE) { /* First round is complete, check second round */
			if (matchStatus.get(tournamentPlayerMatchList[myPlayerIdx][1]) == TOURNAMENT_MATCH_STATUS_READY_FOR_GAME) {
				myMatchIdx = tournamentPlayerMatchList[myPlayerIdx][1];/* If first round game is ready for game, then that's the game to play */
			}
			else if (matchStatus.get(tournamentPlayerMatchList[myPlayerIdx][1]) == TOURNAMENT_MATCH_STATUS_COMPLETE) { /* Second round is complete, check third round */
				if (matchStatus.get(tournamentPlayerMatchList[myPlayerIdx][2]) == TOURNAMENT_MATCH_STATUS_READY_FOR_GAME) {
					myMatchIdx = tournamentPlayerMatchList[myPlayerIdx][2];/* If first round game is ready for game, then that's the game to play */
				}
				else if (matchStatus.get(tournamentPlayerMatchList[myPlayerIdx][1]) == TOURNAMENT_MATCH_STATUS_COMPLETE) { /* Third round is complete, check fourth round */
					myMatchIdx = MATCH_IDX_NONE;
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogErrorMsg("Tournament.getMyNextMatchIdx()-trying to access fourth round, FATAL\n");
					}
				}
			}
		}
		else {
			/* Cannot find game yet, return -1 so user can continue to keep checking */
			myMatchIdx = MATCH_IDX_NONE;
		}
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.getMyNextMatchIdx(PLAYER" + myPlayerIdx + ") = MATCH" + myMatchIdx + "\n");
		}
	}
	
	public void getMyMatchOpponentIdx() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.getMyMatchOpponentIdx(matchIdx:" + myMatchIdx + ",myPlayerIdx:" + myPlayerIdx + ")\n");
		}

		switch(myMatchIdx) {
			case MATCH_IDX_NONE:
				myOpponentPlayerIdx = PLAYER_IDX_NONE;
				break;
			case MATCH_IDX_MATCH0:
				if (myPlayerIdx == PLAYER_IDX_PLAYER1) {
					myOpponentPlayerIdx = PLAYER_IDX_PLAYER2;
				}
				else if (myPlayerIdx == PLAYER_IDX_PLAYER2) {
					myOpponentPlayerIdx = PLAYER_IDX_PLAYER1;
				}
				else {
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogErrorMsg("Tournament.getMyMatchOpponentIdx()-*FATAL*-someone other than player 1 or 2 is requesting an opponent for MATCH 0");
					}
				}
				break;
			case MATCH_IDX_MATCH1:
				if (myPlayerIdx == PLAYER_IDX_PLAYER3) {
					myOpponentPlayerIdx = PLAYER_IDX_PLAYER4;
				}
				else if (myPlayerIdx == PLAYER_IDX_PLAYER4) {
					myOpponentPlayerIdx = PLAYER_IDX_PLAYER3;
				}
				else {
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogErrorMsg("Tournament.getMyMatchOpponentIdx()-*FATAL*-someone other than player 3 or 4 is requesting an opponent for MATCH 1");
					}
				}
				break;
			case MATCH_IDX_MATCH2:
				if (myPlayerIdx == PLAYER_IDX_PLAYER5) {
					myOpponentPlayerIdx = PLAYER_IDX_PLAYER6;
				}
				else if (myPlayerIdx == PLAYER_IDX_PLAYER6) {
					myOpponentPlayerIdx = PLAYER_IDX_PLAYER5;
				}
				else {
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogErrorMsg("Tournament.getMyMatchOpponentIdx()-*FATAL*-someone other than player 5 or 6 is requesting an opponent for MATCH 2");
					}
				}
				break;
			case MATCH_IDX_MATCH3:
				if (myPlayerIdx == PLAYER_IDX_PLAYER7) {
					myOpponentPlayerIdx = PLAYER_IDX_PLAYER8;
				}
				else if (myPlayerIdx == PLAYER_IDX_PLAYER8) {
					myOpponentPlayerIdx = PLAYER_IDX_PLAYER7;
				}
				else {
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogErrorMsg("Tournament.getMyMatchOpponentIdx()-*FATAL*-someone other than player 7 or 8 is requesting an opponent for MATCH 3");
					}
				}
				break;
			case MATCH_IDX_MATCH4:
				switch (myPlayerIdx) {
					case PLAYER_IDX_PLAYER1:
					case PLAYER_IDX_PLAYER2:
						myOpponentPlayerIdx = matchWinner.get(MATCH_IDX_MATCH1); // This will return player idx of winner of match 1
						break;
					case PLAYER_IDX_PLAYER3:
					case PLAYER_IDX_PLAYER4:
						myOpponentPlayerIdx = matchWinner.get(MATCH_IDX_MATCH0); // This will return player idx of winner of match 0
						break;
					default:
						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogErrorMsg("Tournament.getMyMatchOpponentIdx()-*FATAL*, non player 1,2,3,4 requesting with MATCH_IDX_MATCH4 \n");
						}
						break;
					
				}
				break;
			case MATCH_IDX_MATCH5:
				switch (myPlayerIdx) {
				case PLAYER_IDX_PLAYER5:
				case PLAYER_IDX_PLAYER6:
					myOpponentPlayerIdx = matchWinner.get(MATCH_IDX_MATCH3); // This will return player idx of winner of match 3
					break;
				case PLAYER_IDX_PLAYER7:
				case PLAYER_IDX_PLAYER8:
					myOpponentPlayerIdx = matchWinner.get(MATCH_IDX_MATCH2); // This will return player idx of winner of match 2
					break;
				default:
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogErrorMsg("Tournament.getMyMatchOpponentIdx()-*FATAL*, non player 5,6,7,8 requesting with MATCH_IDX_MATCH5 \n");
					}
					break;
				}
				break;

			case MATCH_IDX_MATCH6:
				switch (myPlayerIdx) {
				case PLAYER_IDX_PLAYER1:
				case PLAYER_IDX_PLAYER2:
				case PLAYER_IDX_PLAYER3:
				case PLAYER_IDX_PLAYER4:
					myOpponentPlayerIdx = matchWinner.get(MATCH_IDX_MATCH5); // This will return player idx of winner of match 3
					break;
				case PLAYER_IDX_PLAYER5:
				case PLAYER_IDX_PLAYER6:
				case PLAYER_IDX_PLAYER7:
				case PLAYER_IDX_PLAYER8:
					myOpponentPlayerIdx = matchWinner.get(MATCH_IDX_MATCH4); // This will return player idx of winner of match 2
					break;
				default:
					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogErrorMsg("Tournament.getMyMatchOpponentIdx()-*FATAL*, invalid PLAYER IDX " + myPlayerIdx + " \n");
					}
					break;
				}
				break;
			default:
				break;
		}

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.getMyMatchOpponentIdx(matchIdx:" + myMatchIdx + ",myPlayerIdx:PLAYER" + myPlayerIdx + ") = PLAYER" + myOpponentPlayerIdx + "\n");
		}
		
	}

	/*The player with the smaller value of player ID will be player1, other will be player2*/
	public void setPlayerIdx(ArrayList<String> participantIds) {
		String myOpponentParticipantId = "";
		for (String id : participantIds) {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("Tournament.setPlayerIdx(), participantId:" + id);
			}
			if (!id.equals(myParticipantId)) {
				myOpponentParticipantId = id;
			}
		}

		int compare = myParticipantId.compareToIgnoreCase(myOpponentParticipantId);
		if (compare > 0) {
			myPlayerIdx = PLAYER_IDX_PLAYER1;
		}
		else {
			myPlayerIdx = PLAYER_IDX_PLAYER2;
		}
	}

	public String getParticipantId(int playerIdx) {
		Integer participantIdx = playerIdx;
		String participantId = "p_"+participantIdx.toString(); /*in our reference here playerIdx starts from 1, and game services first player is p_1*/
		return(participantId);
	}

	public int getPlayerIdx(String participantId) {
		int playerIdx = PLAYER_IDX_NONE;
		
		if (participantId.compareTo("p_1")==0) {
			playerIdx = PLAYER_IDX_PLAYER1;
		}
		else if (participantId.compareTo("p_2")==0) {
			playerIdx = PLAYER_IDX_PLAYER2;
		}
		else if (participantId.compareTo("p_3")==0) {
			playerIdx = PLAYER_IDX_PLAYER3;
		}
		else if (participantId.compareTo("p_4")==0) {
			playerIdx = PLAYER_IDX_PLAYER4;
		}
		else if (participantId.compareTo("p_5")==0) {
			playerIdx = PLAYER_IDX_PLAYER5;
		}
		else if (participantId.compareTo("p_6")==0) {
			playerIdx = PLAYER_IDX_PLAYER6;
		}
		else if (participantId.compareTo("p_7")==0) {
			playerIdx = PLAYER_IDX_PLAYER7;
		}
		else if (participantId.compareTo("p_8")==0) {
			playerIdx = PLAYER_IDX_PLAYER8;
		}
		else {
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogErrorMsg("Tournament.getPlayerIdx(" + participantId + ") not supported for this player Idx\n");
			}
			playerIdx = PLAYER_IDX_NONE;
		}
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.getPlayerIdx(" + participantId + ")=PLAYER_IDX_PLAYER" + playerIdx + "\n");
		}

		return(playerIdx);
	}
	
	public String getLog() {
		String logMsg=null;
		logMsg = "myTournament:Log:myPlayerIdx("+myPlayerIdx+"),myOpponentPlayerIdx("+myOpponentPlayerIdx+"),myParticipantId("+myParticipantId+"),myMatchIdx("+myMatchIdx+"),matchIdx-matchStatus-matchWinner(";
		for (int idx=0;idx<NUM_MATCHES;idx++) {
			logMsg = logMsg+idx+"-"+matchStatus.get(idx)+"-"+matchWinner.get(idx);
			if (idx<NUM_MATCHES-1) {
				logMsg+=",";
			}
		}
		logMsg+= ")";
		logMsg+= "\n";
		return(logMsg);
	}



	public void setPieceColor() {
		if (myPlayerIdx < myOpponentPlayerIdx) {
			myPieceColor = Game.PIECE_COLOR_BLACK;
		}
		else {
			myPieceColor = Game.PIECE_COLOR_WHITE;
		}
		
	}
	
	public void getNext() {
		getMyNextMatchIdx();
		getMyMatchOpponentIdx();
		setPieceColor();
	}
	
	public void updateMatchResult(int rxMatchIdx, int rxMatchWinnerPlayerIdx) {
		matchWinner.set(rxMatchIdx, rxMatchWinnerPlayerIdx);		
	}

	public void initializeRound1() {
		for(int idx=0;idx<NUM_MATCHES;idx++) {
			matchStatus.set(idx,TOURNAMENT_MATCH_STATUS_READY_FOR_GAME);
			matchWinner.set(idx,PLAYER_IDX_NONE);
		}
	}
	
	public void addInboxTurnData(OnlineGameMessage newTurnData) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.addInboxTurnData():newTurnData added\n");
			Globals.postCallFlowLogMsg("Tournament.addInboxTurnData():" + newTurnData.payloadHeader + "," + newTurnData.recipientPlayerId + "," + newTurnData.pickSqIdx + "," + newTurnData.placeSqIdx + "\n");
		}
		inboxTurnData.add(newTurnData);
		isInboxTurnDataPending = true;
		
	}

	public OnlineGameMessage getInboxTurnData() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.getInboxTurnData()\n");
		}
		if (!inboxTurnData.isEmpty()) {
			return(inboxTurnData.get(0));
		}
		else {
			return null;
		}
	}
	
	public void flushOnceInboxTurnData() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.flushOnceInboxTurnData()\n");
		}
		// if not empty remove the first element in the fifo
		if (!inboxTurnData.isEmpty()) {
			inboxTurnData.remove(0);
		}

		// once flushed, if inbox is empty, then set the pending flag to false to indicate no messages available to act on
		if (inboxTurnData.isEmpty()) {
			isInboxTurnDataPending = false;
		}
	}
	
	
	
	
	
	public void addOutboxTurnData(OnlineGameMessage newTurnData) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.addOutboxTurnData():newTurnData added\n");
		}
		outboxTurnData.add(newTurnData);
		isOutboxTurnDataPending = true;
	}

	public OnlineGameMessage getOutboxTurnData() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.getOutboxTurnData()\n");
		}
		if (!outboxTurnData.isEmpty()) {
			return(outboxTurnData.get(0));
		}
		else {
			return null;
		}
	}
	
	public void flushOnceOutboxTurnData() {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.flushOnceOutboxTurnData()\n");
		}
		// if not empty remove the first element in the fifo
		if (!outboxTurnData.isEmpty()) {
			outboxTurnData.remove(0);
		}

		// once flushed, if outbox is empty, then set the pending flag to false to indicate no messages available to act on
		if (outboxTurnData.isEmpty()) {
			isOutboxTurnDataPending = false;
		}
	}
	

	/**setupVirtualTournament() does all of the following
	 * 1. based on the level of play, creates a list of 7 players from NUM_VIRTUAL_PLAYERS/NUM_LEVELS_OF_PLAY integer indices that can be used for with the VirtualPlayerDatabase
	 * */
	public void setupVirtualTournament(VirtualPlayerDatabase virtualPlayerDatabase) {
		int startIdxVirtualDatabase = 0;
		int gameLevel = virtualPlayerDatabase.virtualMe.playerLevel;/*When virtualPlayerDatabase was setup, gameLevel was established by the player*/
		int playerRank = virtualPlayerDatabase.virtualMe.playerRank;

		//startIdxVirtualDatabase = (Globals.NUM_LEVELS_OF_PLAY-gameLevel)*VirtualPlayerDatabase.VIRTUAL_PLAYER_LEVEL_BIN_OFFSET; /*Note that if number of players changes, this factor of 15 needs to change*/
		startIdxVirtualDatabase = playerRank - VirtualPlayerDatabase.VIRTUAL_PLAYER_LEVEL_BIN_OFFSET;
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Tournament.setupVirtualTournament():startIdxVirtualDatabase=" + startIdxVirtualDatabase + "\n");
		}

		Random r = new Random();
		for (int idx=0;idx<PLAYER_IDX_PLAYERMAX;idx++) {//Need 7 players
			arraylistVirtualPlayerId.add(0);
			listVirtualPlayers.add(new VirtualPlayer());
			
		}
		for (int idx=PLAYER_IDX_PLAYER2;idx<=PLAYER_IDX_PLAYER8;idx++) {//Need 7 players
			boolean foundUnique = false;
			int virtualPlayerId=startIdxVirtualDatabase;
			while (!foundUnique) {
				virtualPlayerId =  Math.max(0, Math.min(VirtualPlayerDatabase.NUM_VIRTUAL_PLAYERS, startIdxVirtualDatabase + r.nextInt(VirtualPlayerDatabase.NUM_VIRTUAL_PLAYERS / VirtualPlayerDatabase.NUM_PLAYER_BINS)));
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("Tournament.setupVirtualTournament(), virtualPlayerId="+virtualPlayerId+", arraylistVirtualPlayerId="+arraylistVirtualPlayerId.toString());

				}
				if (virtualPlayerDatabase.playerList.get(virtualPlayerId).playerTag.compareTo(Globals.KEY_MY_VIRTUAL_PLAYER_TAG) == 0) { // if the search returned my own self continue on to next
					continue;
				}
				if (arraylistVirtualPlayerId.contains(virtualPlayerId)) {
					foundUnique = false;
				}
				else {
					foundUnique = true;
				}
			}
			if (Globals.isEnabledLogs) {
				Globals.postCallFlowLogMsg("Tournament.setupVirtualTournament():adding playerId:" + idx + "," + virtualPlayerId + ") to game\n");
			}
			arraylistVirtualPlayerId.set(idx, virtualPlayerId);

			listVirtualPlayers.set(idx, virtualPlayerDatabase.playerList.get(virtualPlayerId));
		}
	}
	
	public void recordMatchFinshInfo(int matchIdx, int winner) {
		matchStatus.set(matchIdx,TOURNAMENT_MATCH_STATUS_COMPLETE);
		matchWinner.set(matchIdx, winner);
	}

	public void autoPlayOtherMatchesInRound(Context context, int matchIdx, VirtualPlayerDatabase virtualPlayerDatabase) {
		switch (matchIdx) {
			case MATCH_IDX_MATCH0:
				autoPlayOneMatch(context,MATCH_IDX_MATCH1,PLAYER_IDX_PLAYER3,PLAYER_IDX_PLAYER4);
				autoPlayOneMatch(context,MATCH_IDX_MATCH2,PLAYER_IDX_PLAYER5,PLAYER_IDX_PLAYER6);
				autoPlayOneMatch(context,MATCH_IDX_MATCH3,PLAYER_IDX_PLAYER7,PLAYER_IDX_PLAYER8);
				if (matchWinner.get(MATCH_IDX_MATCH0) != PLAYER_IDX_PLAYER1) {
					autoPlayOneMatch(context,MATCH_IDX_MATCH4,matchWinner.get(MATCH_IDX_MATCH0),matchWinner.get(MATCH_IDX_MATCH1));
					autoPlayOneMatch(context,MATCH_IDX_MATCH5,matchWinner.get(MATCH_IDX_MATCH2),matchWinner.get(MATCH_IDX_MATCH3));
					autoPlayOneMatch(context,MATCH_IDX_MATCH6,matchWinner.get(MATCH_IDX_MATCH4),matchWinner.get(MATCH_IDX_MATCH5));
				}
				break;
			case MATCH_IDX_MATCH1:
				autoPlayOneMatch(context,MATCH_IDX_MATCH0,PLAYER_IDX_PLAYER1,PLAYER_IDX_PLAYER2);
				autoPlayOneMatch(context,MATCH_IDX_MATCH2,PLAYER_IDX_PLAYER5,PLAYER_IDX_PLAYER6);
				autoPlayOneMatch(context,MATCH_IDX_MATCH3,PLAYER_IDX_PLAYER7,PLAYER_IDX_PLAYER8);
				break;
			case MATCH_IDX_MATCH2:
				autoPlayOneMatch(context,MATCH_IDX_MATCH0,PLAYER_IDX_PLAYER1,PLAYER_IDX_PLAYER2);
				autoPlayOneMatch(context,MATCH_IDX_MATCH1,PLAYER_IDX_PLAYER3,PLAYER_IDX_PLAYER4);
				autoPlayOneMatch(context,MATCH_IDX_MATCH3,PLAYER_IDX_PLAYER7,PLAYER_IDX_PLAYER8);
				break;
			case MATCH_IDX_MATCH3:
				autoPlayOneMatch(context,MATCH_IDX_MATCH0,PLAYER_IDX_PLAYER1,PLAYER_IDX_PLAYER2);
				autoPlayOneMatch(context,MATCH_IDX_MATCH1,PLAYER_IDX_PLAYER3,PLAYER_IDX_PLAYER4);
				autoPlayOneMatch(context,MATCH_IDX_MATCH2,PLAYER_IDX_PLAYER5,PLAYER_IDX_PLAYER6);
				break;
			case MATCH_IDX_MATCH4:
				autoPlayOneMatch(context,MATCH_IDX_MATCH5,matchWinner.get(MATCH_IDX_MATCH2),matchWinner.get(MATCH_IDX_MATCH3));
				if (matchWinner.get(MATCH_IDX_MATCH4) != PLAYER_IDX_PLAYER1) { //i.e. if we lost in semifinal, need to autoplay the final
					autoPlayOneMatch(context,MATCH_IDX_MATCH6,matchWinner.get(MATCH_IDX_MATCH4),matchWinner.get(MATCH_IDX_MATCH5));
				}
				break;
			case MATCH_IDX_MATCH6:
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogWarningMsg("Tournament.autoPlayOtherMatchesInRound()|called with MATCH_IDX_MATCH6 which is the FINAL, no action\n");
				}
				break;
			default:
				break;
		}
	}
	
	public void autoPlayOneMatch(Context context, int matchIdx, int playerIdxPlayerA, int playerIdxPlayerB) {

		Score scoreObj = new Score();
		scoreObj.virtualPlayerA = listVirtualPlayers.get(playerIdxPlayerA);
		scoreObj.virtualPlayerB = listVirtualPlayers.get(playerIdxPlayerB);

		PlayerRatingContainer playerRatingContainer;
		playerRatingContainer = ScoreManager.calculateScoreSingle(scoreObj.virtualPlayerA.playerRating, 
				scoreObj.virtualPlayerB.playerRating, (byte) 0); 
		
		Random r=new Random();
		int randomInt = r.nextInt(100);
		if (randomInt<playerRatingContainer.playerAOldOdds*100) {
			recordMatchFinshInfo(matchIdx, playerIdxPlayerA); // finish the match with id=matchidx, and declare playerA as the winner
			scoreObj.gameResult = Game.GAMERESULT_WIN; // reference to player A
		}
		else {
			recordMatchFinshInfo(matchIdx,playerIdxPlayerB);
		}

		// Removed below line on 11/3/2015 since we don't update virtual database scores anymore
		//ScoreManager.updateOfflineScore(context, scoreObj);

	}
	
	/**Returns the name for a given tournaments*/
	public static String getTournamentName(int tournamentId) {
		String tournamentName = "INVALID";
		if (tournamentId==Globals.TOURNAMENT_ARENA) { tournamentName = "The Arena"; }
		if (tournamentId==Globals.TOURNAMENT_MAUI_BEACHBUM) { tournamentName = "Maui Beachbum"; }
		if (tournamentId==Globals.TOURNAMENT_MIAMI_HOT) { tournamentName = "Miami Hot"; }
		if (tournamentId==Globals.TOURNAMENT_REYKJAVIK_CLASSIC) { tournamentName = "Reykjavik Classic"; }
		if (tournamentId==Globals.TOURNAMENT_VIENNA_RAPID) { tournamentName = "Vienna Rapid"; }
		if (tournamentId==Globals.TOURNAMENT_MOSCOW_BLITZ) { tournamentName = "Moscow Blitz"; }
		if (tournamentId==Globals.TOURNAMENT_LINARES_MASTERS) { tournamentName = "Linares Masters"; }
		return(tournamentName);

	}
	
	/**Returns the max countdown timer for a given tournament*/
	public static int getTournamentMaxTimer(int tournamentId) {
		int retVal = 100;
		if (tournamentId==Globals.TOURNAMENT_ARENA) { retVal = 90; }
		if (tournamentId==Globals.TOURNAMENT_MAUI_BEACHBUM) { retVal = 60; }
		if (tournamentId==Globals.TOURNAMENT_MIAMI_HOT) { retVal = 45; }
		if (tournamentId==Globals.TOURNAMENT_REYKJAVIK_CLASSIC) { retVal = 30; }
		if (tournamentId==Globals.TOURNAMENT_VIENNA_RAPID) { retVal = 20; }
		if (tournamentId==Globals.TOURNAMENT_MOSCOW_BLITZ) { retVal = 15; }
		if (tournamentId==Globals.TOURNAMENT_LINARES_MASTERS) { retVal = 10; }
		return(retVal);
	}
	
	/**Returns the entree fee for a given tournament*/
	public static int getTournamentEntryFee(int tournamentId) {
		int retVal = 0;
		if (tournamentId==Globals.TOURNAMENT_ARENA) { retVal = 1000; }
		if (tournamentId==Globals.TOURNAMENT_MAUI_BEACHBUM) { retVal = 50; }
		if (tournamentId==Globals.TOURNAMENT_MIAMI_HOT) { retVal = 100; }
		if (tournamentId==Globals.TOURNAMENT_REYKJAVIK_CLASSIC) { retVal = 250; }
		if (tournamentId==Globals.TOURNAMENT_VIENNA_RAPID) { retVal = 750; }
		if (tournamentId==Globals.TOURNAMENT_MOSCOW_BLITZ) { retVal = 2000; }
		if (tournamentId==Globals.TOURNAMENT_LINARES_MASTERS) { retVal = 5000; }
		return(retVal);
	}
	
	/**Returns the entree fee for a given tournament*/
	public static int getTournamentPrizeMoney(int tournamentId) {
		int retVal = 0;
		retVal = getTournamentEntryFee(tournamentId)*6; // prize money is just 6x of entry fee
		return(retVal);
	}

	/**returns the minimum category of player required to play tournament */
	public static int getTournamentMinimumCategory(int tournamentId) {
		int retVal = 0;
		if (tournamentId==Globals.TOURNAMENT_ARENA) { retVal = Globals.CATEGORY_AMATEUR; }
		if (tournamentId==Globals.TOURNAMENT_MAUI_BEACHBUM) { retVal = Globals.CATEGORY_AMATEUR; }
		if (tournamentId==Globals.TOURNAMENT_MIAMI_HOT) { retVal = Globals.CATEGORY_AMATEUR; }
		if (tournamentId==Globals.TOURNAMENT_REYKJAVIK_CLASSIC) { retVal = Globals.CATEGORY_INTERMEDIATE; }
		if (tournamentId==Globals.TOURNAMENT_VIENNA_RAPID) { retVal = Globals.CATEGORY_EXPERT; }
		if (tournamentId==Globals.TOURNAMENT_MOSCOW_BLITZ) { retVal = Globals.CATEGORY_SENIOR_EXPERT; }
		if (tournamentId==Globals.TOURNAMENT_LINARES_MASTERS) { retVal = Globals.CATEGORY_MASTER; }
		return(retVal);
		
	}
	
	/**returns the maximum category of player required to play tournament */
	public static int getTournamentMaximumCategory(int tournamentId) {
		int retVal = 0;
		if (tournamentId==Globals.TOURNAMENT_ARENA) { retVal = Globals.CATEGORY_GRANDMASTER; }
		if (tournamentId==Globals.TOURNAMENT_MAUI_BEACHBUM) { retVal = Globals.CATEGORY_INTERMEDIATE; }
		if (tournamentId==Globals.TOURNAMENT_MIAMI_HOT) { retVal = Globals.CATEGORY_PROFESSIONAL; }
		if (tournamentId==Globals.TOURNAMENT_REYKJAVIK_CLASSIC) { retVal = Globals.CATEGORY_SENIOR_MASTER; }
		if (tournamentId==Globals.TOURNAMENT_VIENNA_RAPID) { retVal = Globals.CATEGORY_GRANDMASTER; }
		if (tournamentId==Globals.TOURNAMENT_MOSCOW_BLITZ) { retVal = Globals.CATEGORY_GRANDMASTER; }
		if (tournamentId==Globals.TOURNAMENT_LINARES_MASTERS) { retVal = Globals.CATEGORY_GRANDMASTER; }
		return(retVal);
	}



}

