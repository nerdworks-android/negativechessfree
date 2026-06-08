package com.nerdworks.negativechessfree;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import androidx.core.app.NavUtils;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import android.text.Html;
import android.text.Spanned;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.android.gms.common.GoogleApiAvailability;

import org.w3c.dom.Text;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import appinventor.ai_ketanh.NegativeChessFree.R;

/** This is the core of the application, all game activity originates from here */
//@SuppressWarnings("unused")
//@SuppressWarnings("deprecation")
public class MainActivity extends Activity {

    private static final int SCREEN_NONE=-1;
	private static final int SCREEN_MAIN=0;
	private static final int SCREEN_PLAY_OFFLINE=1;
	private static final int SCREEN_PLAY_ONLINE=2;
	private static final int SCREEN_SCORES=3;
	private static final int SCREEN_TOURNAMENT=4;
	private static final int SCREEN_SHOP=5;
	private static final int SCREEN_SETTINGS=6;
    private static final int SCREEN_HELP=7;

    private boolean didUserClickNoSignInButtonOnce = false;

    int screenMode=SCREEN_NONE;

    private int myTimerGeneralTask = 500;
    private int myTimerTwoSecTask = 2000;

    File fileProfileImage;

	public boolean isEnabledCallFlow = true;
	public int screenOrientation;
	@SuppressWarnings("unused")
	private int action;
	public NumberFormat nf = NumberFormat.getInstance();
	Random r = new Random();
    Handler myRunnableTaskHandler = new Handler();
    Runnable runnableTaskEnableLayout;
    Runnable runnableTaskCoinRefresh;

    private int clickedView;

	PurchaseHandler myPurchaseHandler;

	Sounds mySounds;

	int counter=0;

    ArrayList<Integer> viewsMainScreen = new ArrayList<Integer>();
    ArrayList<Integer> viewsScoreScreen = new ArrayList<Integer>();
    ArrayList<Integer> viewsHelpScreen = new ArrayList<Integer>();
    ArrayList<Integer> viewsShopScreen = new ArrayList<Integer>();

    ArrayList<Integer> viewsAll = new ArrayList<Integer>();

    ArrayList<Integer> buttonsAll = new ArrayList<Integer>();

    SharedPreferencesDB myLocalDB;

    private DrawerLayout mDrawerLayout;
    private ListView mDrawerListView;
    CustomDrawerAdapter customDrawerAdapterSignIn;
    CustomDrawerAdapter customDrawerAdapterSignOut;
    List<DrawerItem> dataListSignIn;
    List<DrawerItem> dataListSignOut;


	private Intent myIntent;

	ConnectionDetector connectionDetector;
    GoogleApiAvailability googleApiAvailability;

    Drawable myImageDrawable;

    String extStorageDirectory;
    Bitmap bm;

    VirtualPlayerDatabase virtualPlayerDatabase;

    //Layout parameters
    int widthTitleButton, heightTitleButton;
    int widthMainButtons, heightMainButtons;
    int widthPlayerStats, heightPlayerStats;
    int widthProfileImage, heightProfileImage;
    int fontSizeTitle, fontSizePlayerStats, fontSizeMainButton, fontSizeHint, fontSizeMainButtonPrice, fontSizeOptionsButtons;
    int pxOptionsButtons20dp,pxOptionsButtons10dp;

    int screenWidthTrue;
    int screenHeightTrue;
    float screenDensity;

    Rect rectTouch;

    private boolean isOnlineGamingBotActive = false;
    private FirebaseAnalytics mFirebaseAnalytics;

    String[] messageListHints;
    int hintIdx=0;
    
    //@SuppressWarnings("unused")
	@SuppressLint("NewApi")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogWarningMsg("MainActivity.OnCreate() Start, App Version Code=" + Globals.APP_VERSION_CODE);
        }
		setContentView(R.layout.activity_main);

        /*Get the display size, we will use this to determine font sizes*/
        Display display = getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        screenWidthTrue = size.x;
        screenHeightTrue = size.y;
        screenDensity = getResources().getDisplayMetrics().density;
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.onCreate()::ScreenDimensions::Width:" + screenWidthTrue + ",Height:" + screenHeightTrue + ", screenDensity = " + screenDensity);
        }
        updateViewSizes(screenWidthTrue, screenHeightTrue, screenDensity);


		// If the Android version is lower than Jellybean, use this call to hide the status bar.
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("Build.VERSION.SDK_INT=" + Build.VERSION.SDK_INT + "\n");
        }
        if (Build.VERSION.SDK_INT < 16) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);

        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);

        PurchaseHandler.myApplicationContext = this;
		myPurchaseHandler = new PurchaseHandler(this);

        extStorageDirectory = Environment.getExternalStorageDirectory().toString();
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.onCreate, extStorageDirectory="+extStorageDirectory);

        }

        createHints();

        //Setup the navigation drawer
        dataListSignIn = new ArrayList<DrawerItem>();
        dataListSignOut = new ArrayList<DrawerItem>();
        mDrawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        mDrawerListView = (ListView) findViewById(R.id.left_drawer);
        mDrawerLayout.setDrawerShadow(R.drawable.drawer_shadow, GravityCompat.START);

        dataListSignIn.add(new DrawerItem(getString(R.string.menu_statistics), R.drawable.ic_dashboard_white_24dp));
        dataListSignIn.add(new DrawerItem(getString(R.string.menu_achievements), R.drawable.ic_star_white_24dp));
        dataListSignIn.add(new DrawerItem(getString(R.string.menu_leaderboards), R.drawable.ic_people_white_24dp));
        dataListSignIn.add(new DrawerItem(getString(R.string.menu_tutorial), R.drawable.ic_school_white_24dp));
        dataListSignIn.add(new DrawerItem(getString(R.string.menu_shop), R.drawable.ic_add_shopping_cart_white_24dp));
        dataListSignIn.add(new DrawerItem(getString(R.string.menu_help), R.drawable.ic_help_circle_white_24dp));
        dataListSignIn.add(new DrawerItem(getString(R.string.menu_sign_in), R.drawable.ic_google_controller_white_24dp));
        dataListSignIn.add(new DrawerItem(getString(R.string.menu_exit), R.drawable.ic_cancel_white_24dp));

        dataListSignOut.add(new DrawerItem(getString(R.string.menu_statistics), R.drawable.ic_dashboard_white_24dp));
        dataListSignOut.add(new DrawerItem(getString(R.string.menu_achievements), R.drawable.ic_star_white_24dp));
        dataListSignOut.add(new DrawerItem(getString(R.string.menu_leaderboards), R.drawable.ic_people_white_24dp));
        dataListSignOut.add(new DrawerItem(getString(R.string.menu_tutorial), R.drawable.ic_school_white_24dp));
        dataListSignOut.add(new DrawerItem(getString(R.string.menu_shop), R.drawable.ic_add_shopping_cart_white_24dp));
        dataListSignOut.add(new DrawerItem(getString(R.string.menu_help), R.drawable.ic_help_circle_white_24dp));
        dataListSignOut.add(new DrawerItem(getString(R.string.menu_sign_out), R.drawable.ic_google_controller_off_white_24dp));
        dataListSignOut.add(new DrawerItem(getString(R.string.menu_exit), R.drawable.ic_cancel_white_24dp));

        //mDrawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        //mDrawerListView = (ListView) findViewById(R.id.left_drawer);
        //mDrawerLayout.setDrawerShadow(R.drawable.drawer_shadow, GravityCompat.START);
        customDrawerAdapterSignIn = new CustomDrawerAdapter(this, R.layout.custom_drawer_item, dataListSignIn);
        customDrawerAdapterSignOut = new CustomDrawerAdapter(this, R.layout.custom_drawer_item, dataListSignOut);

        mDrawerListView.setAdapter(customDrawerAdapterSignIn);
        mDrawerListView.setOnItemClickListener(new DrawerItemClickListener());


        configureViewFontsAndSizes();
        setViewTouchListeners();


		myLocalDB = new SharedPreferencesDB(this);
        myLocalDB.getLog(this);
        if (myLocalDB.virtualMe.playerName.compareTo(Globals.onlineGamingBotName) == 0 ||
                myLocalDB.virtualMe.playerName.compareTo(Globals.onlineGamingBotName2) == 0) {
            isOnlineGamingBotActive = true;
        }

        if (!isOnlineGamingBotActive) {
            analyticsSendScreenViewHit("CREATE");
        }
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.onCreate, playerName = "+myLocalDB.virtualMe.playerName);
            Globals.postCallFlowLogMsg("MainActivity.onCreate, isBotActive = " + isOnlineGamingBotActive);
        }
        SharedPreferences sharedPreferences = this.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
        //SharedPreferences.Editor sharedPreferencesEditor = sharedPreferences.edit();
        //sharedPreferencesEditor.putLong(Globals.KEY_OFFLINE_RATING_1, 3500);
        //sharedPreferencesEditor.putLong(Globals.KEY_OFFLINE_RATING_2, 3500);
        //sharedPreferencesEditor.putLong(Globals.KEY_OFFLINE_RATING_3, 3500);
        //sharedPreferencesEditor.putBoolean(Globals.KEY_HAS_USER_RATED_APP, false);
        //sharedPreferencesEditor.apply();
        virtualPlayerDatabase = new VirtualPlayerDatabase(this, myLocalDB);

        //ToDo remove hack to add coins
        //if (myLocalDB.getSecureCoinsInTheBank(getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE), 1) < 10000) {
        //    SharedPreferencesDB.addCoinsInTheBank(this, -750);
        //}

        flushAbandonedGames();
		updateOptions();
        createRunnables();
        setLayoutTransition(SCREEN_NONE);

        nf.setMinimumIntegerDigits(2);

        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.OnCreate() End\n");
        }

        connectionDetector = new ConnectionDetector(this);
        googleApiAvailability = GoogleApiAvailability.getInstance();

    }

    private void configureViewFontsAndSizes() {
        //OOO
        buttonsAll.add(R.id.mainButtonGameTitle);
        buttonsAll.add(R.id.mainButtonStatisticsTitle);
        buttonsAll.add(R.id.mainButtonShopTitle);
        buttonsAll.add(R.id.mainButtonHelpTitle);
        buttonsAll.add(R.id.mainButtonHint);
        buttonsAll.add(R.id.mainButtonPlayerStats1);
        buttonsAll.add(R.id.mainButtonPlayerStats2);
        buttonsAll.add(R.id.mainButtonQuickGameText);
        buttonsAll.add(R.id.mainButtonTournamentText);
        buttonsAll.add(R.id.mainButtonOnlineOpponentText);
        buttonsAll.add(R.id.mainButtonQuickGamePrice);
        buttonsAll.add(R.id.mainButtonTournamentPrice);
        buttonsAll.add(R.id.mainButtonOnlineOpponentPrice);
        buttonsAll.add(R.id.mainViewScoreTitles);
        buttonsAll.add(R.id.mainViewScoreValues);
        buttonsAll.add(R.id.mainButtonShop1Text);
        buttonsAll.add(R.id.mainButtonShop2Text);
        buttonsAll.add(R.id.mainButtonShop3Text);
        buttonsAll.add(R.id.mainButtonShop1Price);
        buttonsAll.add(R.id.mainButtonShop2Price);
        buttonsAll.add(R.id.mainButtonShop3Price);

        viewsMainScreen.add(R.id.mainButtonGameTitle);
        viewsMainScreen.add(R.id.mainRelativeLayout_Hint);
        viewsMainScreen.add(R.id.mainRelativeLayout_stats);
        viewsMainScreen.add(R.id.mainRelativeLayout_gamingbuttons);

        viewsScoreScreen.add(R.id.mainButtonStatisticsTitle);
        viewsScoreScreen.add(R.id.mainRelativeLayout_score);

        viewsHelpScreen.add(R.id.mainButtonHelpTitle);
        viewsHelpScreen.add(R.id.mainRelativeLayout_Help);

        viewsShopScreen.add(R.id.mainButtonShopTitle);
        viewsShopScreen.add(R.id.mainRelativeLayout_stats);
        viewsShopScreen.add(R.id.mainRelativeLayout_Shop);

        viewsAll.add(R.id.mainButtonGameTitle);
        viewsAll.add(R.id.mainButtonStatisticsTitle);
        viewsAll.add(R.id.mainButtonShopTitle);
        viewsAll.add(R.id.mainButtonHelpTitle);
        viewsAll.add(R.id.mainRelativeLayout_Hint);
        viewsAll.add(R.id.mainRelativeLayout_stats);
        viewsAll.add(R.id.mainRelativeLayout_gamingbuttons);
        viewsAll.add(R.id.mainRelativeLayout_score);
        viewsAll.add(R.id.mainRelativeLayout_Help);
        viewsAll.add(R.id.mainRelativeLayout_Shop);


        Typeface font = Typeface.createFromAsset(getAssets(), "hwygcond.ttf");
        //Typeface font = Typeface.createFromAsset(getAssets(), "avenir.ttf");

        for (int resId : buttonsAll) {
            ((TextView) findViewById(resId)).setTypeface(font);
        }

        // Set Font sizes
        ((TextView) findViewById(R.id.mainViewScoreTitles)).setTextSize(TypedValue.COMPLEX_UNIT_PX,fontSizePlayerStats);
        ((TextView) findViewById(R.id.mainViewScoreValues)).setTextSize(TypedValue.COMPLEX_UNIT_PX,fontSizePlayerStats);
        ((TextView) findViewById(R.id.mainButtonHint)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeHint);

        ((TextView) findViewById(R.id.mainButtonGameTitle)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeTitle);
        ((TextView) findViewById(R.id.mainButtonStatisticsTitle)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeTitle);
        ((TextView) findViewById(R.id.mainButtonShopTitle)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeTitle);
        ((TextView) findViewById(R.id.mainButtonHelpTitle)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeTitle);

        ((TextView) findViewById(R.id.mainButtonPlayerStats1)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizePlayerStats);
        ((TextView) findViewById(R.id.mainButtonPlayerStats2)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizePlayerStats);

        ((TextView) findViewById(R.id.mainButtonQuickGameText)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButton);
        ((TextView) findViewById(R.id.mainButtonTournamentText)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButton);
        ((TextView) findViewById(R.id.mainButtonOnlineOpponentText)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButton);

        ((TextView) findViewById(R.id.mainButtonQuickGamePrice)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButtonPrice);
        ((TextView) findViewById(R.id.mainButtonTournamentPrice)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButtonPrice);
        ((TextView) findViewById(R.id.mainButtonOnlineOpponentPrice)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButtonPrice);

        ((TextView) findViewById(R.id.mainButtonShop1Text)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButton);
        ((TextView) findViewById(R.id.mainButtonShop2Text)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButton);
        ((TextView) findViewById(R.id.mainButtonShop3Text)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButton);

        ((TextView) findViewById(R.id.mainButtonShop1Price)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButtonPrice);
        ((TextView) findViewById(R.id.mainButtonShop2Price)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButtonPrice);
        ((TextView) findViewById(R.id.mainButtonShop3Price)).setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButtonPrice);



    }

    private void setLayoutMarginLeft(View view,int pxMarginLeft,int pxMarginTop,int pxMarginRight,int pxMarginBottom) {

        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) view.getLayoutParams();
        params.setMargins(pxMarginLeft, pxMarginTop, pxMarginRight, pxMarginBottom);
        view.setLayoutParams(params);
    }


    private void setViewTouchListeners() {

        findViewById(R.id.mainButtonGameTitle).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action != MotionEvent.ACTION_UP) {
                    return true;
                }
                int widthView = v.getWidth();
                //if (Globals.isEnabledLogs) {
                //    Globals.postCallFlowLogMsg("MainActivity.mainButtonGameTitle.setOnTouchListener, widthView="+widthView+", e.getX="+event.getX()+", e.getY="+event.getY());
                //}
                if (event.getX() < v.getWidth()/4) {
                    // Start basic sign in process
                    mDrawerLayout.openDrawer(mDrawerListView);
                }
                else if (event.getX() > 3*v.getWidth()/4) {
                    // Settings Button
                    analyticsSendScreenViewHit("Settings");
                    myIntent = new Intent(MainActivity.this, SettingsActivity.class);
                    startActivity(myIntent);
                }
                return true;
            }
        });

        findViewById(R.id.mainButtonStatisticsTitle).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action != MotionEvent.ACTION_UP) {
                    return true;
                }
                if (event.getX() < v.getWidth()/4) {
                    // back
                    setLayoutTransition(SCREEN_MAIN);
                }
                return true;
            }
        });
        findViewById(R.id.mainButtonShopTitle).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action != MotionEvent.ACTION_UP) {
                    return true;
                }
                if (event.getX() < v.getWidth()/4) {
                    // back
                    setLayoutTransition(SCREEN_MAIN);
                }
                return true;
            }
        });

        findViewById(R.id.mainButtonHelpTitle).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action != MotionEvent.ACTION_UP) {
                    return true;
                }
                if (event.getX() < v.getWidth()/4) {
                    // back
                    setLayoutTransition(SCREEN_MAIN);
                }
                return true;
            }
        });

        findViewById(R.id.mainButtonHint).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action != MotionEvent.ACTION_UP) {
                    return true;
                }
                int widthView = v.getWidth();
                //if (Globals.isEnabledLogs) {
                //    Globals.postCallFlowLogMsg("MainActivity.mainButtonGameTitle.setOnTouchListener, widthView="+widthView+", e.getX="+event.getX()+", e.getY="+event.getY());
                //}
                if (event.getX() < v.getWidth() / 2) {
                    // Previous Hint
                    if (hintIdx==0) {
                        hintIdx=messageListHints.length-1;
                    }
                    else {
                        hintIdx--;
                    }
                    
                } else if (event.getX() >= v.getWidth() / 2) {
                    // Next Hint
                    if (hintIdx == messageListHints.length-1) {
                        hintIdx=0;
                    }
                    else {
                        hintIdx++;
                    }

                }
                ((TextView) v).setText(messageListHints[hintIdx]);
                return true;
            }
        });

        findViewById(R.id.relativeLayout_QuickGame).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                onTouchListenerHandlerGameButtons(v,event);
                return true;
            }
        });

        findViewById(R.id.relativeLayout_Tournament).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                onTouchListenerHandlerGameButtons(v,event);
                return true;
            }
        });

        findViewById(R.id.relativeLayout_OnlineOpponent).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                onTouchListenerHandlerGameButtons(v,event);
                return true;
            }
        });

        findViewById(R.id.relativeLayout_ShopOption1).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                onTouchListenerHandlerShop(v, event);
                return true;
            }
        });

        findViewById(R.id.relativeLayout_ShopOption2).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                onTouchListenerHandlerShop(v, event);
                return true;
            }
        });

        findViewById(R.id.relativeLayout_ShopOption3).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                onTouchListenerHandlerShop(v, event);
                return true;
            }
        });


    }

    private void onTouchListenerHandlerGameButtons(View v, MotionEvent event) {
        int action = event.getActionMasked();
        if (Globals.isEnabledLogs ){
            Globals.postCallFlowLogMsg("MainActivity.onTouchListenerHandlerGameButtons, touchX="+event.getX()+", touchY="+event.getY()+", action="+action+"" +
                    ", sizeX="+v.getX()+", sizeY="+v.getY());

        }
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                rectTouch = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom()); // establish the bounds
                break;
            case MotionEvent.ACTION_UP:
                if (rectTouch.contains(v.getLeft() + (int) event.getX(), v.getTop() + (int) event.getY())) {
                    if (Globals.isEnabledLogs) {
                        Globals.postCallFlowLogMsg("MainActivity.onTouchListenerHandlerGameButtons, ACTION_UP is in_bounds");
                    }
                    gameButtonOnClick(v.getId());
                }
                break;
            default:
                break;
        }
    }

    private void onTouchListenerHandlerShop(View v, MotionEvent event) {
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                rectTouch = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom()); // establish the bounds
                break;
            case MotionEvent.ACTION_UP:
                if (rectTouch.contains(v.getLeft() + (int) event.getX(), v.getTop() + (int) event.getY())) {
                    takeShopAction(v.getId());
                }
                break;
            default:
                break;
        }
    }

    private void takeShopAction(int resIdShopLayout) {

        switch (resIdShopLayout) {
            case R.id.relativeLayout_ShopOption1:
                break;
            case R.id.relativeLayout_ShopOption2:
                if (Globals.isEnabledLogs) {
                    Globals.postDebugLogMsg("MainActivity.gameButtonOnClick-SCREEN_SHOP, Attempt SKU_BUY_COINS_10000");
                }
                myPurchaseHandler.makePurchase((Activity) this,PurchaseHandler.SKU_BUY_COINS_10000);
                break;
            case R.id.relativeLayout_ShopOption3:
                DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which) {
                            case DialogInterface.BUTTON_POSITIVE:
                                myLocalDB.addCoinsInTheBank(MainActivity.this,500);
                                break;
                            default:
                                break;
                        }
                    }
                };
                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                String title = "Under Construction";
                String str;
                if (myLocalDB.hasUserBeenGivenFreeCoinsCompensation == Globals.FALSE_INT) {
                    myLocalDB.writeSecureUserHasBeenGivenFreeCoinsCompensation(MainActivity.this);
                    str = "Sorry, we have not yet added the ability to get free coins by watching ads. " +
                            "Please check back in a few days. We have deposited 500 coins as compensation.";
                    builder.setTitle(title)
                            .setMessage(str)
                            .setPositiveButton(R.string.OK, dialogClickListener)
                            .show();
                }
                else {
                    str = "Sorry, we have not yet added the ability to get free coins by watching ads. " +
                            "Please check back in a few days.";
                    builder.setTitle(title)
                            .setMessage(str)
                            .setNegativeButton(R.string.OK, dialogClickListener)
                            .show();
                }

                break;
            default:
                break;
        }
    }

    private void createHints() {
        
        messageListHints = new String[2];
        messageListHints[0] = getString(R.string.hint_01);
        messageListHints[1] = getString(R.string.hint_02);

        
    }

    @Override
    protected void onStart() {
        super.onStart();
        myRunnableTaskHandler.postDelayed(runnableTaskEnableLayout, myTimerGeneralTask);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.onResume()\n");
        }

        // Update drawer based on current auth state — never initiate sign-in automatically
        PlayGamesManager.getInstance().isSignedIn(this, signedIn -> {
            if (signedIn) {
                mDrawerListView.setAdapter(customDrawerAdapterSignOut);
                PlayGamesManager.getInstance().getPlayerName(this, name -> {});
            } else {
                mDrawerListView.setAdapter(customDrawerAdapterSignIn);
            }
        });

        mySounds = new Sounds();
        updateOptions();
        setLayoutTransition(SCREEN_MAIN);

    }

    @Override
    protected void onStop() {
        super.onStop();
    }


    private boolean isInternetPresent() {
        boolean isInternetPresent = connectionDetector.isConnectingToInternet();
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogWarningMsg("MainActivity.isInternetPresent() = " + isInternetPresent);
        }
        return(isInternetPresent); // returns true or false
    }

    private boolean isConnectionAvailable() {
        return isInternetPresent();
    }

    /**
     This method will update all the variables that hold size information for view objects on main activity
     */
    private void updateViewSizes(int w, int h, float screenDensity) {

        double screenWidth = (double) w;
        double screenHeight = (double) h;



        widthTitleButton  = (int) (870.0/1080.0 * screenWidth);
        heightTitleButton = (int) (333.0/1776.0 * screenHeight);

        widthMainButtons = (int) (870.0/1080.0 * screenWidth);;
        heightMainButtons = (int) (234.0/1776.0 * screenHeight);
        heightMainButtons = (int) (10.0/1776.0 * screenHeight);

        widthPlayerStats = (int) (870.0/1080.0 * screenWidth);
        heightPlayerStats = (int) (501.0/1776.0 * screenHeight);

        widthProfileImage = (int) (216.0/1080.0 * screenWidth);
        heightProfileImage = (int) (294.0/1776.0 * screenHeight);

        double scale_factor = 1.0;

        //fontSizeTitle = (int) ((822.0 * scale_factor * screenHeight) / 10000); // 180/2392 implemented as 752/10000
        fontSizeTitle = (int) ((700 * scale_factor * screenHeight) / 10000); // 180/2392 implemented as 752/10000
        fontSizePlayerStats = (int) ((300.0 * scale_factor * screenHeight) / 10000); // 96/2392 implemented as 401/10000
        fontSizeOptionsButtons = (int) ((300.0 * scale_factor * screenHeight) / 10000); // 96/2392 implemented as 401/10000
        fontSizeHint = (int) ((401.0 * scale_factor * screenHeight) / 10000); // 96/2392 implemented as 401/10000
        fontSizeMainButton = (int) ((401.0 * scale_factor * screenHeight) / 10000); // 112/2392 implemented as 468/10000
        fontSizeMainButtonPrice = (int) ((250.0 * scale_factor * screenHeight) / 10000);

        pxOptionsButtons20dp = (int) (60.0 * (screenWidth/1080.0) * 1.0/(screenDensity));
        pxOptionsButtons10dp = (int) (40.0 * (screenWidth/1080.0) * 1.0/(screenDensity));

        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.updateViewSizes, SIZE_TEST" +
                            "\n SIZE_TEST, screenWidth = " + screenWidth +
                            "\n SIZE_TEST, screenHeight = " + screenHeight +
                            "\n SIZE_TEST, widthTitleButton = " + widthTitleButton +
                            "\n SIZE_TEST, heightTitleButton = " + heightTitleButton +
                            "\n SIZE_TEST, widthMainButtons = " + widthMainButtons +
                            "\n SIZE_TEST, heightMainButtons = " + heightMainButtons +
                            "\n SIZE_TEST, widthPlayerStats = " + widthPlayerStats +
                            "\n SIZE_TEST, heightPlayerStats = " + heightPlayerStats +
                            "\n SIZE_TEST, widthProfileImage = " + widthProfileImage +
                            "\n SIZE_TEST, heightProfileImage = " + heightProfileImage +
                            "\n SIZE_TEST, fontSizeTitle = " + fontSizeTitle +
                            "\n SIZE_TEST, fontSizePlayerStats = " + fontSizePlayerStats +
                            "\n SIZE_TEST, fontSizeMainButton = " + fontSizeMainButton +
                            "\n SIZE_TEST, pxOptionsButtons20dp = " + pxOptionsButtons20dp
            );
        }

        //
        float yGaming = findViewById(R.id.mainRelativeLayout_gamingbuttons).getY();
        float yTitle = findViewById(R.id.mainButtonGameTitle).getY();
        float yHint = findViewById(R.id.mainRelativeLayout_Hint).getY();
        float yStats = findViewById(R.id.mainRelativeLayout_stats).getY();

        float sizGaming = findViewById(R.id.mainRelativeLayout_gamingbuttons).getHeight();
        float sizTitle = findViewById(R.id.mainButtonGameTitle).getHeight();
        float sizHint = findViewById(R.id.mainRelativeLayout_Hint).getHeight();
        float sizStats = findViewById(R.id.mainRelativeLayout_stats).getHeight();


        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.updateViewSizes, yGaming="+yGaming+", yTitle="+yTitle+", yHint="+yHint+", yStats="+yStats);
            Globals.postCallFlowLogMsg("MainActivity.updateViewSizes, sizGaming="+sizGaming+", sizTitle="+sizTitle+", sizHint="+sizHint+", sizStats="+sizStats);

        }



    }


    private void analyticsSendScreenViewHit(String screenName) {
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogWarningMsg("MainActivity.analyticsSendScreenViewHit(screenName=" + screenName + ")");
        }
        if (!isOnlineGamingBotActive) {
            android.os.Bundle bundle = new android.os.Bundle();
            bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
            bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity");
            mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle);
        }
    }

    private boolean doesUserWantToBeSignedIn() {
        return(SharedPreferencesDB.doesUserWantToBeSignedIn(this));
    }

    private void collectFeeForOnlinePlay() {
        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which){
                    case DialogInterface.BUTTON_POSITIVE:
                        if (myLocalDB.myCoinBalance < CoinManager.COINS_FEE_FOR_ONLINE_PLAY) {
                            setLayoutTransition(SCREEN_SHOP);
                        } else {
                            CoinManager.deductCoinsFeeForOnlinePlay(MainActivity.this, myLocalDB);
                            myLocalDB.writeSecureUserHasDepositedCoinsFeeForOnlinePlay(MainActivity.this);
                            myLocalDB.update(MainActivity.this);
                            updateMainButtonPlayerStats();
                        }
                        break;
                    case DialogInterface.BUTTON_NEGATIVE:
                        break;
                    default:
                        break;
                }
            }
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        if (myLocalDB.myCoinBalance < CoinManager.COINS_FEE_FOR_ONLINE_PLAY) {
            // use does not have sufficent coins to pay fee for online game
            builder.setMessage(R.string.insufficient_coins_for_online_play_fee)
                    .setPositiveButton(R.string.buy_coins, dialogClickListener)
                    .setNegativeButton(R.string.continue_playing, dialogClickListener)
                    .show();
        }
        else {
            builder.setMessage(R.string.request_fee_deposit_for_online_play)
                    .setPositiveButton(R.string.Yes, dialogClickListener)
                    .setNegativeButton(R.string.No, dialogClickListener)
                    .show();
        }
    }

    private void handleInsufficientCoins() {
        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which){
                    case DialogInterface.BUTTON_POSITIVE:
                        // user wants to buy coins
                        setLayoutTransition(SCREEN_SHOP);
                        break;
                    case DialogInterface.BUTTON_NEGATIVE:
                        // user wants to play practice game
                        myIntent = new Intent(MainActivity.this, GameActivity.class);
                        myIntent.putExtra(Globals.GAME_TYPE, Globals.GAME_TYPE_PRACTICE);
                        startActivity(myIntent);
                        break;
                    default:
                        break;
                }
            }
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(R.string.insufficient_coins)
                .setPositiveButton(R.string.insufficient_coins_button_positive, dialogClickListener)
                .setNegativeButton(R.string.insufficient_coins_button_negative, dialogClickListener)
                .show();
    }


    private void myHandlerNoInternetOrGPlayConnection() {
        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which){
                    case DialogInterface.BUTTON_POSITIVE:
                        //Yes button clicked
                        setLayoutTransition(SCREEN_MAIN);
                        break;
                    default:
                        finish();
                        break;
                }
            }
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(getString(R.string.noConnection)).setPositiveButton("Ok", dialogClickListener).show();
    }

    private void requestUserSignInDialog() {
        PlayGamesManager.getInstance().signIn(this,
                () -> runOnUiThread(() -> {
                    mDrawerListView.setAdapter(customDrawerAdapterSignOut);
                    Toast.makeText(this, "Signed in to Play Games!", Toast.LENGTH_SHORT).show();
                }),
                () -> runOnUiThread(() ->
                        Toast.makeText(this, "Sign-in failed. Try again.", Toast.LENGTH_SHORT).show()));
    }

    private void createRunnables() {
        /*Create a runnable to render the main screen*/
        /* This timer task delays the SCREEN_MAIN transition at startup to ensure we got all that we need
        , it is made to run on a background thread. A runnable can be made to run
	    * either by timer handlers, or by background task activity handlers.  */
        runnableTaskEnableLayout = new Runnable() {
            @Override
            public void run() {
                if (Globals.isEnabledLogs) {
                    Globals.postCallFlowLogMsg("MainActivity.threadTaskEnableLayout() Start\n");
                }
                try  {
                    //Thread.sleep(1000);
                    setLayoutTransition(SCREEN_MAIN);
                } catch (Exception e) {
                    counter=-10;
                }
            }
        };

        runnableTaskCoinRefresh = new Runnable() {
            @Override
            public void run() {
                Context context = getApplication().getApplicationContext();
                if (Globals.isEnabledLogs) {
                    Globals.postCallFlowLogMsg("MainActivity.runnableTaskCoinRefresh");
                }
                if(SharedPreferencesDB.isPendingCoinUpdate(context)) {
                    if (Globals.isEnabledLogs) {
                        Globals.postCallFlowLogMsg("MainActivity.runnableTaskCoinRefresh, pending coin refresh");
                    }
                    /*coin update is pending, so let's refresh the view_stats*/
                    myLocalDB.update(context);
                    updateMainButtonPlayerStats();
                    playSound(Sounds.SOUND_COIN_DEPOSIT);
                    SharedPreferencesDB.isPendingCoinUpdate(context,false);
                }
                else {
                    myRunnableTaskHandler.postDelayed(runnableTaskCoinRefresh, myTimerTwoSecTask);
                }
            }
        };

    }

    public static Bitmap drawableToBitmap (Drawable drawable) {
        //Globals.postDebugLogMsg("MainActivity.drawableToBitmap, width=" + drawable.getIntrinsicWidth() + "height = " + drawable.getIntrinsicHeight());
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable)drawable).getBitmap();
        }


        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);

        return bitmap;
    }

    // The click listener for ListView in the navigation drawer
    private class DrawerItemClickListener implements ListView.OnItemClickListener {
        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            selectItem(position);
        }
    }

    private void selectItem(int position) {
        // update selected item and title, then close the drawer
        mDrawerListView.setItemChecked(position, false);
        mDrawerLayout.closeDrawer(mDrawerListView);
        switch(position) {
            case 0: //Statistics
                setLayoutTransition(SCREEN_SCORES);
                break;
            case 1: //Achievements
                PlayGamesManager.getInstance().isSignedIn(this, signedIn -> {
                    if (signedIn) {
                        PlayGamesManager.getInstance().showAchievements(this);
                    } else {
                        Toast.makeText(this, getString(R.string.requestSignInAchievements), Toast.LENGTH_LONG).show();
                        requestUserSignInDialog();
                    }
                });
                break;
            case 2: //Leaderboards
                PlayGamesManager.getInstance().isSignedIn(this, signedIn -> {
                    if (signedIn) {
                        PlayGamesManager.getInstance().showLeaderboards(this);
                    } else {
                        Toast.makeText(this, getString(R.string.requestSignInLeaderboards), Toast.LENGTH_LONG).show();
                        requestUserSignInDialog();
                    }
                });
                break;
            case 3: //Tutorial
                myIntent = new Intent(this, TutorialActivity_V2.class);
                myIntent.putExtra(Globals.FONT_SIZE_TUTORIAL, fontSizeMainButton);
                startActivity(myIntent);
                break;
            case 4: //Shop
                setLayoutTransition(SCREEN_SHOP);
                break;
            case 5: //Help
                setLayoutTransition(SCREEN_HELP);
                break;
            case 6: //Sign In/Out
                PlayGamesManager.getInstance().isSignedIn(this, signedIn -> {
                    if (signedIn) {
                        // Play Games v2 has no sign-out — switch drawer back to sign-in state
                        mDrawerListView.setAdapter(customDrawerAdapterSignIn);
                    } else {
                        requestUserSignInDialog();
                    }
                });
                break;
            case 7: //Exit
                finish();
                break;
            default:
                break;
        }


    }



    @Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.onConfigurationChanged");
        }
		 // Checks the orientation of the screen
	    if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            if (Globals.isEnabledLogs) {
                Globals.postCallFlowLogMsg("MainActivity.onConfigurationChanged::landscape");
            }
	    } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT){
            if (Globals.isEnabledLogs) {
                Globals.postCallFlowLogMsg("MainActivity.onConfigurationChanged::portrait");
            }
	    }
	}
	
	
	private void updateOptions() {
        myLocalDB.update(MainActivity.this);
		Sounds.isSoundEnabled = myLocalDB.isSoundEnabled;

        if (myLocalDB.isSharedPreferencesTamperedWith(MainActivity.this)) {
            if (Globals.isEnabledLogs) {
                Globals.postCallFlowLogErrorMsg("MainActivity.onCreate, isTamperedWith=true");
            }
            DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    switch (which){
                        case DialogInterface.BUTTON_POSITIVE:
                            //Yes button clicked
                            break;
                        default:
                            finish();
                            break;
                    }
                }
            };
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setMessage(getString(R.string.scoreTampering)).setPositiveButton("Ok", dialogClickListener).show();
        }
        virtualPlayerDatabase.update(this, myLocalDB);

    }

    private void flushAbandonedGames() {
        if (myLocalDB.getSecureIsGameInProgress(this.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE), 1) == Globals.TRUE_INT) { /*If true, a game was abandoned by killing app from task manager*/
            /**/
            myLocalDB.updateScoreForAbandonedGame(this);
        }
    }
	
	private void setLayoutTransition(int nextScreenMode) {
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.setLayoutTransition, change from(" + decodeScreenMode(screenMode) + ") to (" + decodeScreenMode(nextScreenMode) + ")");
        }

        for (int resId : viewsAll) {
            findViewById(resId).setVisibility(View.INVISIBLE);

        }
        String textHtml="";
        String textHtml2="";

        switch(nextScreenMode) {
            case SCREEN_NONE:
                break;
			case SCREEN_MAIN:
                //analyticsSendScreenViewHit("MAIN");
                initAllAnimStartOffset(0);
                myLocalDB.update(this);

                textHtml=getString(R.string.buttonTextPlayComputer);
                textHtml2="Entry "+"<font color="+Globals.fontColorBlue+">"+CoinManager.getCoinRequirement(virtualPlayerDatabase.virtualMe, Globals.GAME_TYPE_OFFLINE_1ON1, myLocalDB)+"</font>"+
                        " | Prize "+"<font color="+Globals.fontColorBlue+">"+CoinManager.getPrize(virtualPlayerDatabase.virtualMe, Globals.GAME_TYPE_OFFLINE_1ON1, myLocalDB)+"<font>";
                ((TextView) findViewById(R.id.mainButtonQuickGameText)).setText(Html.fromHtml(textHtml));
                ((TextView) findViewById(R.id.mainButtonQuickGamePrice)).setText(Html.fromHtml(textHtml2));


                textHtml=getString(R.string.buttonTextPlayTournament);
                textHtml2="Entry "+"<font color="+Globals.fontColorBlue+">"+CoinManager.getCoinRequirement(virtualPlayerDatabase.virtualMe, Globals.GAME_TYPE_OFFLINE_TOURNAMENT, myLocalDB)+"</font>"+
                        " | Prize "+"<font color="+Globals.fontColorBlue+">"+CoinManager.getPrize(virtualPlayerDatabase.virtualMe, Globals.GAME_TYPE_OFFLINE_TOURNAMENT, myLocalDB)+"<font>";
                ((TextView) findViewById(R.id.mainButtonTournamentText)).setText(Html.fromHtml(textHtml));
                ((TextView) findViewById(R.id.mainButtonTournamentPrice)).setText(Html.fromHtml(textHtml2));

                textHtml=getString(R.string.buttonTextPlayOnlineOpponent);
                textHtml2="Entry "+"<font color="+Globals.fontColorBlue+">"+CoinManager.getCoinRequirement(virtualPlayerDatabase.virtualMe, Globals.GAME_TYPE_ONLINE_1ON1, myLocalDB)+"</font>"+
                        " | Prize "+"<font color="+Globals.fontColorBlue+">"+CoinManager.getPrize(virtualPlayerDatabase.virtualMe, Globals.GAME_TYPE_ONLINE_1ON1, myLocalDB)+"<font>";
                ((TextView) findViewById(R.id.mainButtonOnlineOpponentText)).setText(Html.fromHtml(textHtml));
                ((TextView) findViewById(R.id.mainButtonOnlineOpponentPrice)).setText(Html.fromHtml(textHtml2));

                for (int resId : viewsMainScreen) {
                    findViewById(resId).setVisibility(View.VISIBLE);
                }

                if (Globals.isEnabledLogs) {
                    Globals.postCallFlowLogMsg("MainActivity.setLayoutTransition, SIZE_TEST, mainButtonGameTitle textSize = " + ((TextView) findViewById(R.id.mainButtonGameTitle)).getTextSize());
                }

                updateMainButtonPlayerStats();
                if (Globals.isEnabledLogs) {
                    Globals.postCallFlowLogMsg("MainActivity.setLayoutTransition, SIZE_TEST, mainButtonPlayerStats textSize = " + ((TextView) findViewById(R.id.mainButtonPlayerStats1)).getTextSize());
                }
                //findViewById(R.id.mainButtonPlayerStats).setVisibility(View.VISIBLE);

                if (isOnlineGamingBotActive) {
                    gameButtonOnClickScreenMainHandler(R.id.relativeLayout_OnlineOpponent);
                }

                break;
            case SCREEN_HELP:
                analyticsSendScreenViewHit("HELP");

                for (int resId : viewsHelpScreen) {
                    findViewById(resId).setVisibility(View.VISIBLE);
                }

                textHtml="";

                textHtml+="<b><u>SEND FEEDBACK</u></b><br><br>";

                String mString = "";
                mString+="%0AVERSION.CODENAME {" + Build.VERSION.CODENAME + "}";
                mString+="%0AVERSION.SDK_INT {" + Build.VERSION.SDK_INT + "}";
                mString+="%0AVERSION.RELEASE {" + Build.VERSION.RELEASE + "}";
                mString+="%0AVERSION.INCREMENTAL {" + Build.VERSION.INCREMENTAL + "}";
                mString+="%0AHARDWARE {" + Build.HARDWARE + "}";
                mString+="%0AMANUFACTURER {" + Build.MANUFACTURER + "}";
                mString+="%0AMODEL {" + Build.MODEL + "}";
                mString+="%0ABOARD {" + Build.BOARD + "}";
                mString+="%0ABRAND {" + Build.BRAND + "}";
                mString+="%0ADEVICE {" + Build.DEVICE + "}";
                mString+="%0ADISPLAY {" + Build.DISPLAY + "}";
                mString+="%0ASCREEN_WIDTH {"+screenWidthTrue+"}";
                mString+="%0ASCREEN_HEIGHT {"+screenHeightTrue+"}";
                mString+="%0ASCREEN_DENSITY {"+screenDensity+"}";
                /*mString+="%0AFINGERPRINT {" + Build.FINGERPRINT + "}";
                mString+="%0AHOST {" + Build.HOST + "}";
                mString+="%0AID {" + Build.ID + "}";*/
                mString+="%0A%0A";
                mString+="Please enter your feedback below this line.%0A";
                mString+="-------------------------------------------%0A%0A";
                if (Globals.isEnabledLogs) {
                    Globals.postCallFlowLogMsg("MainActivity.setLayoutTransition(SCREEN_HELP), mString="+mString);
                }
                textHtml+="<a href=\"mailto:nerdworks2@gmail.com?subject=Feedback%20for%20Negative%20Chess%20Android%20Application&body="+mString+"\" target=\"_top\" style=\"color: #ffffff\">Click to send email to developer</a>";

                textHtml+="<br><br><br>";
                textHtml+="<b><u>BASIC RULES</u></b><br><br>";
                /*textHtml+="<a href = \"https://en.wikipedia.org/wiki/Losing_chess#Rules_.28main_variant.29\">Click here for reference to rules used by this game.</a><br>";
                textHtml+="\t- A player wins by losing all pieces, or with stalemate.<br>";
                textHtml+="\t- Stalemate is a win for the stalemated player.<br>";
                textHtml+="\t- Capturing is compulsory.<br>";
                textHtml+="\t- When more than one capture is available, the player may choose.<br>";
                textHtml+="\t- The king has no royal power and accordingly:<br>";
                textHtml+="\t\t\t- The king may be captured as any other piece.<br>";
                textHtml+="\t\t\t- There is no check or checkmate.<br>";
                textHtml+="\t\t\t- There is no castling.<br>";
                textHtml+="\t- In addition to its normal promotion options, a pawn may promote to a king.<br>";
                */

                textHtml+="<a href = \"https://en.wikipedia.org/wiki/Losing_chess#Rules_.28main_variant.29\" style=\"color: #ffffff\">Click here for reference to rules used by this game.</a><br>";
                textHtml+="<UL style=\"list-style-position:inside;padding-left:0;\">";
                textHtml+="<LI>A player wins by losing all pieces, or with stalemate.<br>";
                textHtml+="<LI>Stalemate is a win for the stalemated player.<br>";
                textHtml+="<LI>Capturing is compulsory.<br>";
                textHtml+="<LI>When more than one capture is available, the player may choose.<br>";
                textHtml+="<LI>The king has no royal power and accordingly:<br>";
                textHtml+="<UL style=\"list-style-position:inside;padding-left:15;\">";
                textHtml+="<LI>The king may be captured as any other piece.<br>";
                textHtml+="<LI>There is no check or checkmate.<br>";
                textHtml+="<LI>There is no castling.<br>";
                textHtml+="</UL>";
                textHtml+="<LI>In addition to its normal promotion options, a pawn may promote to a king.<br>";
                textHtml+="</UL>";


                textHtml+="<br><br>";
                textHtml+="<b><u>OFFLINE GAMING</u></b><br><br>";
                textHtml+="In offline gaming, you play in a pool of 200 virtual players. Each of the 200 players has a certain rating, which determines the computer's strength. " +
                        "Your goal in offline gaming is to advance your rating and rank against this set of 200 virtual players, and unlock achievements as you go along.<br>";

                textHtml+="<br><br>";
                textHtml+="<b><u>ONLINE GAMING</u></b><br><br>";
                textHtml+="Online gaming uses Google Play Game Services APIs. This requires you to sign in to google+ within the app to play against live opponents. " +
                        "The game will first try to find a player of your level online. If unsuccessful it will fall back to finding a player in a larger pool of players. " +
                        "If chat is enabled, you can send chat messages to the online player by clicking on their name on the game screen.<br>";

                textHtml+="<br><br>";
                textHtml+="<b><u>RATING SCHEME</u></b><br><br>";
                textHtml+="<table><font color=" + Globals.fontColorWhite + ">"+
                        "<tr><th align=\"right\">Rating</th><th></th><th align=\"center\">Title</th></tr>" +
                        "<tr align=\"center\"><td>0</td><td>899</td><td>Beginner</td></tr>" +
                        "<tr align=\"center\"><td>900</td><td>1299</td><td>Intermediate</td></tr>" +
                        "<tr align=\"center\"><td>1300</td><td>1599</td><td>Student</td></tr>" +
                        "<tr align=\"center\"><td>1600</td><td>1799</td><td>Professional</td></tr>" +
                        "<tr align=\"center\"><td>1800</td><td>1999</td><td>Expert</td></tr>" +
                        "<tr align=\"center\"><td>2000</td><td>2199</td><td>Senior Expert</td></tr>" +
                        "<tr align=\"center\"><td>2200</td><td>2399</td><td>Master</td></tr>" +
                        "<tr align=\"center\"><td>2400</td><td>2599</td><td>Senior Master</td></tr>" +
                        "<tr align=\"center\"><td>2600</td><td>2899</td><td>Grandmaster</td></tr>" +
                        "<tr align=\"center\"><td>2900</td><td>-</td><td>Titan</td></tr>" +
                        "</font></table>";

                textHtml+="<br><br>";
                textHtml+="<b><u>FAQ</u></b><br><br>";
                textHtml+="Q- Why does the game force me to capture a piece?<br>";
                textHtml+="A- In "+getString(R.string.app_name)+", you must capture a piece when you can. Think of it this way, if you have the choice to avoid capturing a piece, your opponent also has " +
                        "the choice to avoid capturing your pieces. If neither player captures any pieces, the game will never end. It is an essential part of "+getString(R.string.app_name)+" to enforce " +
                        "you to capture a piece.";

                textHtml+="<br><br>";
                textHtml+="Q- Why is there a timer in the game?<br>";
                textHtml+="A- In "+getString(R.string.app_name)+", we don't like games to take very long. So a timer is enforced.";

                textHtml+="<br><br>";
                textHtml+="Q- How is the duration of the timer determined?<br>";
                textHtml+="A- The timer is determined by your title. " +
                        "In offline gaming, you get more time to play your moves.";

                textHtml+="<br><br><br>";
                textHtml+="<b><u>APP INFORMATION</u></b><br><br>";
                textHtml+="Application Version - v"+Globals.APP_VERSION_NAME+"<br>";

                textHtml+="<br><br>";
                textHtml = "<font color="+Globals.fontColorWhite+">"+textHtml+"</font>";

                WebView wV = ((WebView) findViewById(R.id.mainViewRules));
                wV.loadDataWithBaseURL(null, textHtml, "text/html", "utf-8", null);
                WebSettings settings = wV.getSettings();
                settings.setTextZoom(85);
                wV.setBackgroundColor(Color.TRANSPARENT);
                wV.getSettings().setBuiltInZoomControls(true);
                //wV.getSettings().setDisplayZoomControls(false);

                break;
			case SCREEN_TOURNAMENT:
				initAllAnimStartOffset(0);
				
				ArrayList<Integer> tournamentIdList = new ArrayList<Integer>();
				tournamentIdList.add(Globals.TOURNAMENT_ARENA);
				tournamentIdList.add(Globals.TOURNAMENT_MAUI_BEACHBUM);
				tournamentIdList.add(Globals.TOURNAMENT_MIAMI_HOT);
				tournamentIdList.add(Globals.TOURNAMENT_REYKJAVIK_CLASSIC);
				tournamentIdList.add(Globals.TOURNAMENT_VIENNA_RAPID);
				tournamentIdList.add(Globals.TOURNAMENT_MOSCOW_BLITZ);
				tournamentIdList.add(Globals.TOURNAMENT_LINARES_MASTERS);
				
				for (int tournamentId : tournamentIdList) {
					if (getTournamentButtonVisibility(tournamentId) == View.VISIBLE) {
						enableButton(tournamentId+1,Html.fromHtml(getTournamentButtonString(tournamentId)));
					}
				}
				((TextView) findViewById(R.id.mainButtonGameTitle)).setText(R.string.buttonTextTournamentMenu);
				((TextView) findViewById(R.id.mainButtonGameTitle)).setVisibility(View.VISIBLE);
				//((TextView) findViewById(R.id.mainButtonGameTitle)).startAnimation(myAnimator.animTranslateFromTop);
				
				break;
            case SCREEN_SHOP:
                analyticsSendScreenViewHit("SHOP");

                //findViewById(R.id.main_gameLayout).setBackgroundResource(R.drawable.background_blue);

                initAllAnimStartOffset(0);

                /*Local prices and description are gotten from the purchase handler*/
                ((TextView) findViewById(R.id.mainButtonShop1Text)).setText("Ad-Free Game");
                ((TextView) findViewById(R.id.mainButtonShop1Price)).setText("Free");

                ((TextView) findViewById(R.id.mainButtonShop2Text)).setText(myPurchaseHandler.getProductDescription(PurchaseHandler.SKU_BUY_COINS_10000));
                ((TextView) findViewById(R.id.mainButtonShop2Price)).setText(myPurchaseHandler.getProductPrice(PurchaseHandler.SKU_BUY_COINS_10000));

                ((TextView) findViewById(R.id.mainButtonShop3Text)).setText(myPurchaseHandler.getProductDescription(PurchaseHandler.SKU_BUY_COINS_1000));
                ((TextView) findViewById(R.id.mainButtonShop3Price)).setText("Watch Ad");

                for (int resId : viewsShopScreen) {
                    findViewById(resId).setVisibility(View.VISIBLE);
                }

                break;
			case SCREEN_SCORES:
                analyticsSendScreenViewHit("SCORES");
                //findViewById(R.id.main_gameLayout).setBackgroundResource(R.drawable.background_blue);


				SharedPreferences sharedPreferences = getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
                int offlineWins = myLocalDB.getSecureOfflineWins(sharedPreferences, 1);
                int offlineLosses = myLocalDB.getSecureOfflineLosses(sharedPreferences, 1);
                int offlineDraws = myLocalDB.getSecureOfflineDraws(sharedPreferences, 1);
                int totalOfflineGames = offlineDraws+offlineLosses+offlineWins;

                int onlineWins = myLocalDB.getSecureOnlineWins(sharedPreferences, 1);
                int onlineLosses = myLocalDB.getSecureOnlineLosses(sharedPreferences, 1);
                int onlineDraws = myLocalDB.getSecureOnlineDraws(sharedPreferences, 1);
                int totalOnlineGames = onlineDraws+onlineLosses+onlineWins;


                textHtml="";
                textHtml+=getString(R.string.totalCoins)+"<br>";
                textHtml+=getString(R.string.coinsWon)+"<br>";

                textHtml+="<br>";
                textHtml+="<b>"+getString(R.string.offlineStats)+"</b><br>";
                textHtml+=getString(R.string.rank)+"<br>";
                textHtml+=getString(R.string.rating)+"<br>";
                textHtml+=getString(R.string.title)+"<br>";
                textHtml+=getString(R.string.gamesPlayed)+"<br>";
                textHtml+=getString(R.string.wins)+"<br>";
                textHtml+=getString(R.string.losses)+"<br>";
                textHtml+=getString(R.string.draws)+"<br>";

                textHtml+="<br>";
                textHtml+="<b>"+getString(R.string.onlineStats)+"</b><br>";
                textHtml+=getString(R.string.rating)+"<br>";
                textHtml+=getString(R.string.title)+"<br>";
                textHtml+=getString(R.string.gamesPlayed)+"<br>";
                textHtml+=getString(R.string.wins)+"<br>";
                textHtml+=getString(R.string.losses)+"<br>";
                textHtml+=getString(R.string.draws)+"<br>";

                ((TextView) findViewById(R.id.mainViewScoreTitles)).setText(Html.fromHtml(textHtml));
                if (Globals.isEnabledLogs) {
                    Globals.postCallFlowLogMsg("MainActivity.setLayoutTransition, case SCREEN_SCORES, textHtml for titles=" + textHtml);
                }

                textHtml="";
                textHtml+=myLocalDB.myCoinBalance+"<br>";
                textHtml+=myLocalDB.myCoinWinnings+"<br>";

                textHtml+="<br>";
                textHtml+="<br>";
                textHtml+=virtualPlayerDatabase.virtualMe.playerRank+"<br>";
                textHtml+=myLocalDB.virtualMe.playerRating+"<br>";
                textHtml+=myLocalDB.myPlayerOfflineCategory+"<br>";
                textHtml+=totalOfflineGames+"<br>";
                textHtml+=offlineWins+"<br>";
                textHtml+=offlineLosses+"<br>";
                textHtml+=offlineDraws+"<br>";

                textHtml+="<br>";
                textHtml+="<br>";
                textHtml+=myLocalDB.virtualMe.playerOnlineRating+"<br>";
                textHtml+=myLocalDB.myPlayerOnlineCategory+"<br>";
                textHtml+=totalOnlineGames+"<br>";
                textHtml+=onlineWins+"<br>";
                textHtml+=onlineLosses+"<br>";
                textHtml+=onlineDraws+"<br>";

                textHtml = "<font color="+Globals.fontColorBlue+">"+textHtml+"</font>";

                ((TextView) findViewById(R.id.mainViewScoreValues)).setText(Html.fromHtml(textHtml));
                if (Globals.isEnabledLogs) {
                    Globals.postCallFlowLogMsg("MainActivity.setLayoutTransition, case SCREEN_SCORES, textHtml for values=" + textHtml);
                }

                for (int resId : viewsScoreScreen) {
                    findViewById(resId).setVisibility(View.VISIBLE);
                }

                break;
            default:
                break;
		}
		screenMode = nextScreenMode;
	}

    private String decodeScreenMode(int screenMode) {
        String retVal;
        switch(screenMode) {
            case SCREEN_MAIN:
                retVal="SCREEN_MAIN";
                break;
            case SCREEN_NONE:
                retVal="SCREEN_NONE";
                break;
            case SCREEN_SHOP:
                retVal="SCREEN_SHOP";
                break;
            case SCREEN_SCORES:
                retVal="SCREEN_SCORES";
                break;
            case SCREEN_SETTINGS:
                retVal="SCREEN_SETTINGS";
                break;
            default:
                retVal="SCREEN_UNKNOWN";
                break;
        }
        return(retVal);
    }

    private void updateMainButtonPlayerStats() {
        String textHtml1,textHtml2;
        textHtml1="";
        textHtml2="";
        //if (isSignedIn()) {
        //    textHtml+="&nbsp;&nbsp;&nbsp;"+myLocalDB.virtualMe.playerName+"<br>";
        //}
        /*textHtml+="&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;"+myLocalDB.myPlayerOfflineCategory+"<br>";
        textHtml+="&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Rank "+"<font color="+Globals.fontColorWhite+"><b>"+myLocalDB.virtualMe.playerRank+"</b></font><br>";
        textHtml+="&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Level "+"<font color="+Globals.fontColorWhite+"><b>"+myLocalDB.virtualMe.playerLevel+"</b></font><br>";*/
        textHtml1+="Coins";
        if (myLocalDB.isShowRatingsOnMainActivity) {
            textHtml1+="<br>Rating vs Computer";
            textHtml1+="<br>Online Rating";
        }
        else {
            textHtml1+="<br>";
        }


        textHtml2+="<font color="+Globals.fontColorBlue+">"+myLocalDB.myCoinBalance+"</font>";
        if (myLocalDB.isShowRatingsOnMainActivity) {
            textHtml2+="<br>"+myLocalDB.virtualMe.playerRating+" ("+myLocalDB.myPlayerOfflineCategory+")";
            textHtml2+="<br>"+myLocalDB.virtualMe.playerOnlineRating+" ("+myLocalDB.myPlayerOnlineCategory+")";
        }
        else {
            textHtml2+="<br>";
        }
        //textHtml2 = "<font color="+Globals.fontColorBlue+">"+textHtml2+"</font>";


        ((TextView) findViewById(R.id.mainButtonPlayerStats1)).setText(Html.fromHtml(textHtml1));
        ((TextView) findViewById(R.id.mainButtonPlayerStats2)).setText(Html.fromHtml(textHtml2));

    }

	private void enableButton(int buttonId, Spanned fromHtml) {
        /*
		TextView textView;
		textView = (TextView) findViewById(buttonsAll.get(buttonId));
		textView.setText(fromHtml);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButton);
        textView.setVisibility(View.VISIBLE);
        */
	}

	private void enableButton(int buttonId, String resButtonText) {
        /*
		TextView textView;
		textView = (TextView) findViewById(buttonsAll.get(buttonId));
		textView.setText(resButtonText);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButton);
		textView.setVisibility(View.VISIBLE);
		*/
	}

    private void enableButton(int buttonId, int resIdButtonText) {
        /*
        TextView textView;
        textView = (TextView) findViewById(buttonsAll.get(buttonId));
        textView.setText(getString(resIdButtonText));
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizeMainButton);
        textView.setVisibility(View.VISIBLE);
        */
    }

	private String getTournamentButtonString(int tournamentId) {
		String textHtml="";
		
		textHtml=Tournament.getTournamentName(tournamentId)+"<br><small><small>Entry "+"<font color="+Globals.fontColorBlue+">"+Tournament.getTournamentEntryFee(tournamentId)
				+"</font>"+" | Prize "+"<font color="+Globals.fontColorBlue+">"+Tournament.getTournamentPrizeMoney(tournamentId)+"</font>"+"</small></small>";
		return(textHtml);
	}
	
	private int getTournamentButtonVisibility(int tournamentId) {
		int playerCategoryIdx = ScoreManager.getPlayerCategoryIdx(myLocalDB.virtualMe.playerRating);
		if (playerCategoryIdx>=Tournament.getTournamentMinimumCategory(tournamentId) && playerCategoryIdx<=Tournament.getTournamentMaximumCategory(tournamentId)) {
			return(View.VISIBLE);
		}
		else {
			return(View.GONE);
		}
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

    private void dialogListenerRateApp() {
        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SharedPreferences sharedPreferences = MainActivity.this.getSharedPreferences(Globals.SHAREDPREF_GENERAL, Context.MODE_PRIVATE);
                SharedPreferences.Editor sharedPreferencesEditor = sharedPreferences.edit();
                switch (which){
                    case DialogInterface.BUTTON_POSITIVE:
                        //Yes button clicked
                        sharedPreferencesEditor.putBoolean(Globals.KEY_HAS_USER_RATED_APP,true);
                        sharedPreferencesEditor.apply();
                        rateApp();
                        break;
                    case DialogInterface.BUTTON_NEGATIVE:
                    case DialogInterface.BUTTON_NEUTRAL:
                        sharedPreferencesEditor.putBoolean(Globals.KEY_HAS_USER_REFUSED_TO_RATE_APP, true);
                        sharedPreferencesEditor.apply();
                        break;
                    default:
                        break;
                }
            }
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        String title = "Rate Negative Chess";
        String str = "Looks like you are enjoying the game :)\n\nWould you please support us by rating the app?";
        builder.setTitle(title).setMessage(str).setPositiveButton(R.string.Yes, dialogClickListener).setNegativeButton(R.string.No, dialogClickListener).setNeutralButton(R.string.MaybeLater, dialogClickListener).setCancelable(false).show();
    }

	public void gameButtonOnClick (int viewResId) {
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.gameButtonOnClick, viewResId="+viewResId);
        }
        clickedView = viewResId;
        SharedPreferences sharedPreferences = MainActivity.this.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
        boolean hasUserRatedApp = sharedPreferences.getBoolean(Globals.KEY_HAS_USER_RATED_APP, false);
        boolean hasUserRefusedToRateApp = sharedPreferences.getBoolean(Globals.KEY_HAS_USER_REFUSED_TO_RATE_APP,false);
        int numWins = myLocalDB.getSecureOfflineWins(sharedPreferences,1) + myLocalDB.getSecureOnlineWins(sharedPreferences,1);
        switch (numWins) {
            case 10:
                if (!hasUserRatedApp && !hasUserRefusedToRateApp) {
                    dialogListenerRateApp();
                }
                break;
            case 20:
                if (!hasUserRatedApp) {
                    dialogListenerRateApp();
                }
                break;
            case 30:
                if (!hasUserRatedApp) {
                    dialogListenerRateApp();
                }
                break;
            default:
                break;
        }
		/*playSound(Sounds.SOUND_BUTTON);*/
		switch(screenMode) {
			case SCREEN_MAIN:
                if (myLocalDB.hasUserFinishedTutorial) { // mainButton4 is the "Options Button", don't show tutorial for this
                    gameButtonOnClickScreenMainHandler(viewResId);
                }
                else {
                    // show user tutorial message
                    DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            switch (which){
                                case DialogInterface.BUTTON_POSITIVE:
                                    //Yes button clicked, user accepted tutorial
                                    myIntent = new Intent(MainActivity.this, TutorialActivity_V2.class);
                                    myIntent.putExtra(Globals.FONT_SIZE_TUTORIAL, fontSizeMainButton);
                                    startActivity(myIntent);
                                    break;
                                case DialogInterface.BUTTON_NEGATIVE:
                                    //No button clicked, user doesn't want tutorial second time in a row, just skip it and mark tutorial complete
                                    myLocalDB.setUserHasFinishedTutorial(MainActivity.this);
                                    gameButtonOnClickScreenMainHandler(clickedView);
                                    break;
                                default:
                                    break;
                            }
                        }
                    };
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    String title = "Tutorial";
                    String str = "Would you like to take the tutorial?";
                    builder.setTitle(title)
                            .setMessage(str)
                            .setPositiveButton(R.string.Yes, dialogClickListener)
                            .setNegativeButton(R.string.No, dialogClickListener)
                            .show();
                }
                break;

            case SCREEN_SHOP:
                /*
                myRunnableTaskHandler.postDelayed(runnableTaskCoinRefresh,myTimerTwoSecTask);
                switch(v.getId()) {
                    case R.id.mainButton1: // Remove Ads
                        myPurchaseHandler.makePurchase((Activity) this, PurchaseHandler.SKU_REMOVE_ADS);
                        break;
                    case R.id.mainButton2: // Buy 10000 coins
                        if (Globals.isEnabledLogs) {
                            Globals.postDebugLogMsg("MainActivity.gameButtonOnClick-SCREEN_SHOP, Attempt SKU_BUY_COINS_10000");
                        }
                        myPurchaseHandler.makePurchase((Activity) this,PurchaseHandler.SKU_BUY_COINS_10000);
                        break;
                    case R.id.mainButton3: // Get 10000 coins by watching an ad
                        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                switch (which) {
                                    case DialogInterface.BUTTON_POSITIVE:
                                        myLocalDB.addCoinsInTheBank(MainActivity.this,500);
                                        break;
                                    default:
                                        break;
                                }
                            }
                        };
                        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                        String title = "Under Construction";
                        String str;
                        if (myLocalDB.hasUserBeenGivenFreeCoinsCompensation == Globals.FALSE_INT) {
                            myLocalDB.writeSecureUserHasBeenGivenFreeCoinsCompensation(MainActivity.this);
                            str = "Sorry, we have not yet added the ability to get free coins by watching ads. " +
                                    "Please check back in a few days. We have deposited 500 coins as compensation.";
                            builder.setTitle(title)
                                    .setMessage(str)
                                    .setPositiveButton(R.string.OK, dialogClickListener)
                                    .show();
                        }
                        else {
                            str = "Sorry, we have not yet added the ability to get free coins by watching ads. " +
                                    "Please check back in a few days.";
                            builder.setTitle(title)
                                    .setMessage(str)
                                    .setNegativeButton(R.string.OK, dialogClickListener)
                                    .show();
                        }
                        break;
                    default:
                        break;
                }
        */
                break;
			default:
				break;
		}
	}

    private void popupPlayPracticeGameMessage() {
        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which){
                    case DialogInterface.BUTTON_POSITIVE:
                        //OK button clicked
                        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                switch (which){
                                    case DialogInterface.BUTTON_NEUTRAL:
                                        //Ok button clicked
                                        myLocalDB.setUserHasPlayedPracticeGame(MainActivity.this);
                                        myIntent = new Intent(MainActivity.this, GameActivity.class);
                                        myIntent.putExtra(Globals.GAME_TYPE, Globals.GAME_TYPE_PRACTICE);
                                        startActivity(myIntent);
                                        break;
                                    default:
                                        break;
                                }
                            }
                        };
                        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                        builder.setCancelable(false);
                        builder.setTitle("Remember Rule #1\n")
                                .setMessage("You win by losing all your pieces.")
                                .setNeutralButton(R.string.OK, dialogClickListener)
                                .show();
                        break;
                    default:
                        break;
                }
            }
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        String title = "Practice Game";
        String str = "Ok, let us play a practice game.\n\nNo coins will be deducted.";
        builder.setTitle(title)
                .setMessage(str)
                .setPositiveButton(R.string.OK, dialogClickListener)
                .setCancelable(false)
                .show();
    }

    public void gameButtonOnClickScreenMainHandler(int viewId) {
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.gameButtonOnClickScreenMainHandler, viewId="+viewId);
        }
        clickedView = viewId;
        SharedPreferences sharedPreferences = MainActivity.this.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);

        switch (viewId) {
            case R.id.relativeLayout_QuickGame:
            case R.id.relativeLayout_Tournament:
                if (myLocalDB.haveWeShownGameRulePopup || isOnlineGamingBotActive) {
                    startGameActivity(clickedView);
                }
                else {
                    SharedPreferences.Editor sharedPreferencesEditor = sharedPreferences.edit();
                    sharedPreferencesEditor.putBoolean(Globals.KEY_HAVE_WE_SHOWN_GAME_RULE_POPUP,true);
                    sharedPreferencesEditor.apply();
                    myLocalDB.haveWeShownGameRulePopup = true;

                    DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            switch (which){
                                case DialogInterface.BUTTON_NEUTRAL:
                                    //Ok button clicked
                                    startGameActivity(clickedView);
                                    break;
                                default:
                                    break;
                            }
                        }
                    };
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setCancelable(false);
                    builder.setTitle("Remember Rule #1")
                            .setMessage("This is reverse chess.\n\nYou must LOSE all of your pieces to win.")
                            .setNeutralButton(R.string.OK, dialogClickListener)
                            .show();
                }
                break;
            case R.id.relativeLayout_OnlineOpponent:
                myIntent = new Intent(this, OnlineMatchActivity.class);
                startActivity(myIntent);
                break;
            default:
                break;

        }
    }

    public void rateApp()
    {
        try
        {
            Intent rateIntent = rateIntentForUrl("market://details");
            startActivity(rateIntent);
        }
        catch (ActivityNotFoundException e)
        {
            Intent rateIntent = rateIntentForUrl("http://play.google.com/store/apps/details");
            startActivity(rateIntent);
        }
    }

    private Intent rateIntentForUrl(String url)
    {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(String.format("%s?id=%s", url, getPackageName())));
        int flags = Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_ACTIVITY_MULTIPLE_TASK;
        if (Build.VERSION.SDK_INT >= 21)
        {
            flags |= Intent.FLAG_ACTIVITY_NEW_DOCUMENT;
        }
        else
        {
            //noinspection deprecation
            flags |= Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET;
        }
        intent.addFlags(flags);
        return intent;
    }

    private void startGameActivity(int viewId) {
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.startGameActivity, viewId="+viewId);
        }
        screenMode = SCREEN_NONE;
        switch (viewId) {
            case R.id.relativeLayout_QuickGame: // Quick game offline
                //first check if sufficient coins
                analyticsSendScreenViewHit("QuickGame");
                myIntent = new Intent(this, GameActivity.class);
                myIntent.putExtra(Globals.GAME_TYPE, Globals.GAME_TYPE_OFFLINE_1ON1);
                startActivity(myIntent);
                break;
            case R.id.relativeLayout_Tournament: // Offline Tournament
                analyticsSendScreenViewHit("Tournament");
                myIntent = new Intent(this, GameActivity.class);
                myIntent.putExtra(Globals.GAME_TYPE, Globals.GAME_TYPE_OFFLINE_TOURNAMENT);
                startActivity(myIntent);
                break;
            case R.id.relativeLayout_OnlineOpponent: // Online Opponent
                myIntent = new Intent(this, OnlineMatchActivity.class);
                startActivity(myIntent);
                break;
            default:
                break;
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int responseCode, Intent intent) {
        super.onActivityResult(requestCode, responseCode, intent);
    }




	// Start all game activity methods
    private void acceptInviteAndStartOnlineGame(String invitationID, String inviterName) {
        myIntent = new Intent(this, GameActivity.class);
        myIntent.putExtra(Globals.GAME_TYPE, Globals.GAME_TYPE_ONLINE_1ON1);
        myIntent.putExtra(Globals.INVITATION_ID, invitationID);
        myIntent.putExtra(Globals.INVITER_NAME, inviterName);
        startActivity(myIntent);
    }

    private void playSound(int soundType) {
		//mySounds.playSound(this, soundType);
	}
	
	public void initAllAnimStartOffset(int startOffset) {
		//myAnimator.setAllStartOffset(0);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.onCreateOptionsMenu()\n");
        }
		// Inflate the menu; this adds items to the action bar if it is present.
		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
        return super.onOptionsItemSelected(item);
	}

	@Override
	public void onRestart() {
		super.onRestart();
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("MainActivity.onRestart()\n");
        }
		updateOptions();
		//setLayoutTransition(SCREEN_MAIN);
	}
	
    
	// We're being destroyed. It's important to dispose of the helper here!
    @Override
    public void onDestroy() {
        super.onDestroy();
        myPurchaseHandler.onDestroy();
    }

	
	@Override
	public void onBackPressed () {
		mySounds.playSound(this, Sounds.SOUND_BUTTON);

        /*
        if (mDrawerLayout.isDrawerOpen(mDrawerListView)) {
            mDrawerLayout.closeDrawer(mDrawerListView);
            return;
        }
        */

		switch(screenMode) {
			case SCREEN_NONE:
				super.onBackPressed();
				break;
			case SCREEN_MAIN:
                //mDrawerLayout.openDrawer(mDrawerListView);
                DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case DialogInterface.BUTTON_POSITIVE:
                                // User wants to quit
                                finish();
                                break;
                            default:
                                break;
                        }
                    }
                };
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setMessage("Leave game?").setPositiveButton("Yes", dialogClickListener).setNegativeButton("No", dialogClickListener).show();
				break;
			case SCREEN_PLAY_OFFLINE:
			case SCREEN_PLAY_ONLINE:
			case SCREEN_SHOP:
                myRunnableTaskHandler.removeCallbacks(runnableTaskCoinRefresh);
                setLayoutTransition(SCREEN_MAIN);
                break;
			case SCREEN_SCORES:
			case SCREEN_SETTINGS:
            case SCREEN_HELP:
				setLayoutTransition(SCREEN_MAIN);
				break;
			case SCREEN_TOURNAMENT:
				setLayoutTransition(SCREEN_PLAY_ONLINE);
				break;
			default:
				super.onBackPressed();
				break;
		}
	}
	
    protected boolean isSignedIn() {
        // Synchronous check not possible with v2 — callers that need this should use
        // PlayGamesManager.getInstance().isSignedIn(activity, callback) instead.
        return false;
    }

	/* This method will reset the game history for current user in google play game services */
    public void resetGameServicesMatches() {
        // Create a new HttpClient and Post Header
    	/*
        HttpClient httpclient = new DefaultHttpClient();
        HttpPost httppost = new HttpPost("https://www.googleapis.com/auth/games?client_id=492818731036.apps.googleusercontent.com&redirect_uri=urn:ietf:wg:oauth:2.0:oob");

        try {
        	HttpResponse response = httpclient.execute(httppost);
			myResponse = response;
        } catch (ClientProtocolException e) {
        } catch (IOException e) {
        }*/
    }
    
	/* to perform background threads */
	public static Thread performOnBackgroundThread(final Runnable runnable) {
	    final Thread myThread = new Thread() {
	        @Override
	        public void run() {
	            try {
	                runnable.run();
	            } finally {

	            }
	        }
	    };
	    myThread.start();
	    return myThread;
	}
	
	public void resetMatchHistory() {
        // Online match history reset not supported
    }

    public boolean saveImageToInternalStorage(Bitmap image, String fName) {
        try {
            // Use the compress method on the Bitmap object to write image to
            // the OutputStream
            FileOutputStream fos = this.openFileOutput(fName, Context.MODE_PRIVATE);

            // Writing the bitmap to the output stream
            image.compress(Bitmap.CompressFormat.PNG, 85, fos);
            fos.close();

            return true;
        } catch (Exception e) {
            if (Globals.isEnabledLogs) {
                Globals.postCallFlowLogErrorMsg("MainActivity.saveImageToInternalStorage(" + fName + ") - " + e.getMessage());
            }
            return false;
        }
    }

    public Bitmap getBitmapFromInternalStorage(String fName) {

        Bitmap bitmap = null;

        try {
            File filePath = this.getFileStreamPath(fName);
            FileInputStream fi = new FileInputStream(filePath);
            bitmap = BitmapFactory.decodeStream(fi);
        } catch (Exception ex) {
            if (Globals.isEnabledLogs) {
                Globals.postCallFlowLogErrorMsg("MainActivity.getBitmapFromInternalStorage() - " + ex.getMessage());
            }
        }
        return bitmap;
    }

}
