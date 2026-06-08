package com.nerdworks.negativechessfree;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import appinventor.ai_ketanh.NegativeChessFree.R;
import com.nerdworks.negativechessfree.SimpleGestureFilter.SimpleGestureListener;

public class TutorialActivity_V2 extends Activity implements SimpleGestureListener{
    private SimpleGestureFilter detector;

    int[] tutorialImages;
    int currentLessonIdx=0;
    static Runnable runnableAnimateSwipeGesture;
    private boolean isAnimationDone = false;
    View gestureView;
    int translationX = 0;
    int numSwaps=4;
    boolean isCurDirLeft=true;
    int MAX_TRANSLATION=100;
    Handler myRunnableHandler = new Handler();
    SharedPreferencesDB myLocalDB;
    boolean allowSwipeAnimation=true;


    private int fontSizeTutorialLessonView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            fontSizeTutorialLessonView = extras.getInt(Globals.FONT_SIZE_TUTORIAL);
        }

        myLocalDB = new SharedPreferencesDB(this);


        setContentView(R.layout.activity_tutorial_v2);

        gestureView = findViewById(R.id.imageview_tutorial_gesture);

        Typeface font = Typeface.createFromAsset(getAssets(), "hwygcond.ttf");
        ((TextView) findViewById(R.id.textview_tutorial_lesson)).setTypeface(font);
        ((TextView) findViewById(R.id.textview_tutorial_lesson)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeTutorialLessonView);

        tutorialImages = new int[10];
        tutorialImages[0] = R.drawable.tutorial_lesson_06;
        tutorialImages[1] = R.drawable.tutorial_lesson_07;
        tutorialImages[2] = R.drawable.tutorial_lesson_05;
        tutorialImages[3] = R.drawable.tutorial_lesson_01;
        tutorialImages[4] = R.drawable.tutorial_lesson_08;
        tutorialImages[5] = R.drawable.tutorial_lesson_09;
        tutorialImages[6] = R.drawable.tutorial_lesson_02;
        tutorialImages[7] = R.drawable.tutorial_lesson_03;
        tutorialImages[8] = R.drawable.tutorial_lesson_04;
        tutorialImages[9] = R.drawable.tutorial_lesson_10;

        updateImage();


        // Detect touched area
        detector = new SimpleGestureFilter(this,this);

        runnableAnimateSwipeGesture = new Runnable() {
            @Override
            public void run() {
                /*
                if (Globals.isEnabledLogs) {
                    Globals.postCallFlowLogMsg("TutorialActivity_V2.runnableAnimateSwipeGesture, isAnimationDone="+isAnimationDone+", numSwaps="+numSwaps+"" +
                            ", isCurDirLeft="+isCurDirLeft+", numTranslation="+numTranslation);
                }
                */
                if (numSwaps > 0) {
                    if (isCurDirLeft) {
                        translationX = translationX - 10;
                        gestureView.setTranslationX(translationX);
                        if (translationX < -1*MAX_TRANSLATION) {
                            numSwaps--;
                            isCurDirLeft=false;
                        }
                    }
                    else { // cur dir is right
                        translationX = translationX + 10;
                        gestureView.setTranslationX(translationX);
                        if (translationX > MAX_TRANSLATION) {
                            numSwaps--;
                            isCurDirLeft=true;
                        }
                    }
                    myRunnableHandler.postDelayed(runnableAnimateSwipeGesture,10);
                }
                else {
                    // final animation to bring back to center
                    int dir = translationX > 0 ? -1 : 1;
                    translationX = translationX + dir*10;
                    gestureView.setTranslationX(translationX);
                    if (translationX != 0) {
                        myRunnableHandler.postDelayed(runnableAnimateSwipeGesture,10);
                    }
                    else {
                        myRunnableHandler.postDelayed(runnableAnimateSwipeGesture,7000);
                        numSwaps=4;
                        isCurDirLeft=true;
                    }
                }
            }
        };

        myRunnableHandler.postDelayed(runnableAnimateSwipeGesture, 5000);


    }


    private void updateImage() {
        findViewById(R.id.imageview_tutorial_lesson).setBackgroundResource(tutorialImages[currentLessonIdx]);
        ((TextView) findViewById(R.id.textview_tutorial_lesson)).setText(getString(R.string.tutorial_lesson) + " " + (currentLessonIdx + 1) + " of " + tutorialImages.length);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent me){
        // Call onTouchEvent of SimpleGestureFilter class
        this.detector.onTouchEvent(me);
        return super.dispatchTouchEvent(me);
    }
    @Override
    public void onSwipe(int direction) {
        String str = "";

        switch (direction) {

            case SimpleGestureFilter.SWIPE_RIGHT : str = "Swipe Right";
                if (currentLessonIdx==0 ){
                    allowSwipeAnimation=false;
                }
                else {
                    allowSwipeAnimation=true;
                }

                currentLessonIdx=Math.max(0, currentLessonIdx - 1);
                updateImage();
                break;
            case SimpleGestureFilter.SWIPE_LEFT :  str = "Swipe Left";
                allowSwipeAnimation=true;
                if (!myLocalDB.hasUserFinishedTutorial) { // once the user swipes left we mark tutorial as complete
                    myLocalDB.setUserHasFinishedTutorial(TutorialActivity_V2.this);
                }
                if (++currentLessonIdx < tutorialImages.length) {
                    updateImage();
                }
                else {
                    Toast.makeText(TutorialActivity_V2.this,R.string.tutorial_completed,Toast.LENGTH_LONG).show();
                    finish();
                }
                break;
            case SimpleGestureFilter.SWIPE_DOWN :  str = "Swipe Down";
                break;
            case SimpleGestureFilter.SWIPE_UP :    str = "Swipe Up";
                break;

        }
        if (currentLessonIdx==0) {
            if (allowSwipeAnimation) {
                gestureView.setVisibility(View.VISIBLE);
                myRunnableHandler.postDelayed(runnableAnimateSwipeGesture,1000);
            }
        }
        else {
            gestureView.setVisibility(View.GONE);
            myRunnableHandler.removeCallbacks(runnableAnimateSwipeGesture);
        }
        //Toast.makeText(this, str, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDoubleTap() {
        //Toast.makeText(this, "Double Tap", Toast.LENGTH_SHORT).show();
    }

}