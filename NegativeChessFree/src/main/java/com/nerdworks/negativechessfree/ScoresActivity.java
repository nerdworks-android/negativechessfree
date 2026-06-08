package com.nerdworks.negativechessfree;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;

//@SuppressWarnings("unused")
public class ScoresActivity extends Activity {
	
	@SuppressLint("NewApi")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		//@SuppressWarnings("unused")
		//this.requestWindowFeature(Window.FEATURE_NO_TITLE);
		
        // Make sure we're running on Honeycomb or higher to use ActionBar APIs
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            // Show the Up button in the action bar.
            //getActionBar().setDisplayHomeAsUpEnabled(true);
        	//getActionBar().hide();
            
        }
        
		
	}

	
	/* This function is called to initialize the game objects and other view objects */
	
	
}
