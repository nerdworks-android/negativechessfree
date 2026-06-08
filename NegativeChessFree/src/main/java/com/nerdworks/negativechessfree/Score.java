package com.nerdworks.negativechessfree;

public class Score {

	int playLevel=-1;
	int gameType=-1;
	byte gameResult=(byte) 255;
	int gameLevel=-1;
	VirtualPlayer virtualPlayerA;
	VirtualPlayer virtualPlayerB;

	public Score() {
		virtualPlayerA = new VirtualPlayer();
		virtualPlayerB = new VirtualPlayer();
	}
}
