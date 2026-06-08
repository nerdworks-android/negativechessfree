/**
 * 
 */
package com.nerdworks.negativechessfree;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Paint.Style;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * @author ketanh
 *
 */
public class TimerView extends View {
	//private Bitmap imageCT10;
	//private Bitmap imageCT09;
	private Paint myRectPaint = new Paint();
	private RectF myRectF = new RectF();
	public boolean allowRedraw = false;
	private float[] myHSV = {0,0,0};
	private int myHeight;
	private int myWidth;
	private double gameTimerFine;
	private int countDownTimerMax;
	/**
	 * @param context
	 */

	public TimerView(Context context) {
		super(context);
	}
	
	/**
	 * @param context
	 * @param attrs
	 */
	public TimerView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	/**
	 * @param context
	 * @param attrs
	 * @param defStyle
	 */
	
	@Override
	public void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("TimerView.onSizeChanged() (w,h,oldw,olh)=" + w + "," + h + "," + oldw + "," + oldh + "\n");
		}
		myWidth = w;
		myHeight = h;
		//isViewInitDone = false;
		//isOrientationChanged = true;
		//allowReDraw = true;
		//invalidate();
	}

	
	@Override
	public void onDraw(Canvas myCanvasTimer) {
		super.onDraw(myCanvasTimer);
		//allowRedraw=false;
		if (allowRedraw) {
			myRectPaint.setStyle(Style.FILL);
			float gameFraction=1.0f;
			gameFraction = (float) (1.0-(gameTimerFine/(countDownTimerMax*1000)));
			
			myHSV[0] = 100.0f * gameFraction;
			myHSV[1] = 1;
			myHSV[2] = 1;
			//localDebugView.setText("Color:" + myHSV.toString() + "\n");
			myRectF.set(0.0f,0.0f,myWidth*gameFraction,(float) myHeight);
			myRectPaint.setColor(Color.HSVToColor(myHSV));
			myRectPaint.setStrokeWidth(10);
			//int color = Color.rgb(0, 255, 0);
			//myRectPaint.setColor(Color.rgb(0, 255, 0));
			
			myCanvasTimer.drawRect(myRectF, myRectPaint);
			allowRedraw = false;
		}
	}
	
	public TimerView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	public void updateTimerState(double inGameTimerFine, int inCountDownTimerMax) {
		gameTimerFine = inGameTimerFine;
		countDownTimerMax = inCountDownTimerMax;
	}

}
