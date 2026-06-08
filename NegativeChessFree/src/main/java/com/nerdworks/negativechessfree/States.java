package com.nerdworks.negativechessfree;

public class States {
	public static final int MATCH_STATE_NOT_STARTED = 0;
	public static final int MATCH_STATE_WAIT_AUTOMATCH = 1;
	public static final int MATCH_STATE_WAIT_INIT_HOST = 2;
	public static final int MATCH_STATE_WAIT_INIT_GUEST = 3;
	public static final int MATCH_STATE_WAIT_START_HOST = 4;
	public static final int MATCH_STATE_WAIT_START_GUEST = 5;
	public static final int MATCH_STATE_READY_FOR_GAME = 6;
	public static final int MATCH_STATE_IN_GAME_MY_TURN = 7;
	public static final int MATCH_STATE_IN_GAME_THEIR_TURN = 8;
	public static final int MATCH_STATE_IN_GAME_COMPUTER_TURN = 9;

}
