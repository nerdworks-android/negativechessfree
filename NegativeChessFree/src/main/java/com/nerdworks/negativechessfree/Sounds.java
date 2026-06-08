package com.nerdworks.negativechessfree;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;

import java.io.IOException;

import appinventor.ai_ketanh.NegativeChessFree.R;

public class Sounds {

	MediaPlayer mPlayer;
	static boolean isSoundEnabled=false;
	
	public static final int SOUND_WHOOSH = 0;
	public static final int SOUND_BEEP = 1;
	public static final int SOUND_BLIP = 2;
	public static final int SOUND_SHWINK = 3;
	public static final int SOUND_BUTTON = 4;
    public static final int SOUND_BACK = 5;
    public static final int SOUND_COIN_DEPOSIT = 6;

    public Sounds() {

	}
	
	public void playSound(Context context, int soundType){
		/*
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("Sounds.playSound\n");
		}

		if (!isSoundEnabled) {
			return;
		}

		int soundResource;
		switch(soundType) {
		case SOUND_WHOOSH:
			soundResource = R.raw.logowhoosh;
			break;
		case SOUND_BEEP:
			soundResource = R.raw.beep;
			break;
		case SOUND_BLIP:
			soundResource = R.raw.blip;
			break;
		case SOUND_SHWINK:
			soundResource = R.raw.shwink;
			break;
		case SOUND_BUTTON:
			soundResource = R.raw.button;
			break;
		case SOUND_BACK:
			soundResource = R.raw.back;
			break;
        case SOUND_COIN_DEPOSIT:
            soundResource = R.raw.coin_deposit;
            break;
		default:
			return;
		}

		//ToDo if we ever want to enable sounds again
		mPlayer = MediaPlayer.create(context, soundResource);
		
		

        try {
            mPlayer.prepareAsync();
        } catch (IllegalStateException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }


        
        
        mPlayer.setOnCompletionListener(new OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("Sounds.playSound.onCompletionListener.onCompletion");
				}
            	mp.stop();
            	mp.release();
            }
        });
        mPlayer.start();
        */
	}
	
	public void releasePlayer() {
		if (mPlayer != null) {
			mPlayer.release();
		}
	}

}
