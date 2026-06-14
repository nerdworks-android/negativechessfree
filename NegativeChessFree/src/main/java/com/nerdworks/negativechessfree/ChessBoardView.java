/**
 * 
 */
package com.nerdworks.negativechessfree;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Paint.Style;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;

import com.nerdworks.negativechessfree.R;

/**
 * @author ketanh
 *
 */
public class ChessBoardView extends View {


	static final int SQUARE_COLOR_NONE = -1;
	static final int SQUARE_COLOR_BLACK = 0;
	static final int SQUARE_COLOR_WHITE = 1;


	public Bitmap imageChessBoard;
	private int myBackgroundHeight;
	private int myBackgroundWidth;
	public int mySqWidth;
	private int myChessBoardImageX;
	private int myChessBoardImageY;
	private int myChessBoardX;
	private int myChessBoardY;
	
	private int screenRotation;
	Paint myPaint = new Paint();
	Paint myRectPaint = new Paint();
	RectF myRectF = new RectF();
	public static String callFlow="";
	Game curGame = new Game();
	Context myContext;
    @SuppressWarnings("unused")
	private int myLastRotation=-1;
    public boolean isViewInitDone=false;
    public boolean isPieceResizeDone=false;
    int x=0;
	public boolean isOrientationChanged = true;
	public boolean allowReDraw = true;
	public byte touchSqIdx = 0;
	public byte pickSqIdx = 0;
	public byte placeSqIdx = 0;
	public byte hintPickSqIdx = 0;
	public byte hintPlaceSqIdx = 0;
	
    public int chessBoardSize=0;
    public int chessBoardImageSize=0;

	public byte drawLineSqFrom = 0;
	public byte drawLineSqTo = 0;
	public boolean isDrawLineForKillMove = false;

	String myDebugMsg;
    
    public ArrayList<Byte> curPickInArrayForm = new ArrayList<Byte>();
	/**
	 * 
	 */
	public ChessBoardView(Context context, AttributeSet myAttrs) {
		super(context, myAttrs);
		myContext = context;

		if (Globals.isEnabledLogs){
			Globals.postCallFlowLogMsg("ChessBoardView.constructor");
		}

		myLastRotation=-1;
		isViewInitDone=false;
		isOrientationChanged = true;
		allowReDraw = true;
		
		BitmapFactory.Options options = new BitmapFactory.Options();
		options.inPreferredConfig = Bitmap.Config.ARGB_8888;
		imageChessBoard = BitmapFactory.decodeResource(getResources(), R.drawable.matlabchessboard19,options);

		myRectPaint.setStyle(Style.STROKE);
		if (Globals.isEnabledLogs){
			Globals.postCallFlowLogMsg("ChessBoardView.constructor, imageChessBoard="+imageChessBoard.toString());
		}
		//imageChessBoard = Bitmap.createScaledBitmap(imageChessBoard, 768, 768, false);
	}
	
/*	public ChessBoardView(Context myContext, AttributeSet myAttrs,int defStyle) {
		super(myContext, myAttrs,defStyle);
	}*/
	
	@Override
	public void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("ChessBoardView.onSizeChanged() (w,h,oldw,olh)=" + w + "," + h + "," + oldw + "," + oldh + "\n");
		}
		myDebugMsg = "ChessBoardView.onSizeChanged() (w,h,oldw,olh)=" + w + "," + h + "," + oldw + "," + oldh + "\n";
		myBackgroundWidth = w;
		myBackgroundHeight = h;
		isViewInitDone = false;
		isPieceResizeDone = false;
		isOrientationChanged = true;
		allowReDraw = true;
		invalidate();
	}
	
	//@SuppressLint({ "NewApi", "DrawAllocation" })
	@Override
	public void onDraw(Canvas myChessBoardCanvas) {
		super.onDraw(myChessBoardCanvas);
		if (Globals.isEnabledLogs) {
			//Globals.postCallFlowLogMsg("ChessBoardView.OnDraw()\n");
		}
		if (allowReDraw || true) {
			if (isOrientationChanged) {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("ChessBoardView.OnDraw() - Orientation has changed, redrawing()\n");
				}
				//Globals.updateCallFlow("ChessBoardView.OnDraw() - gameState: " + curGame.getGameStateString() + "\n");
				if (true) {
					float myChessBoardFraction = 2.2f;
					//myChessBoardFraction=0.0f*100/100 + 2569.0f/2569.0f; // chessboard22
					myChessBoardFraction=0.0f*100/100 + 2400.0f/2604.0f; // chessboard19
							
					//myBackgroundWidth = myChessBoardCanvas.getHeight();
					//myBackgroundHeight = myChessBoardCanvas.getWidth();
					double maxChessBoardSize = myChessBoardFraction * (float) Math.min(myBackgroundWidth,myBackgroundHeight);
					chessBoardSize = (int) Math.max(50,Math.floor(maxChessBoardSize/8)*8);
					chessBoardImageSize = (int) (((float) chessBoardSize)/myChessBoardFraction);
					imageChessBoard = Bitmap.createScaledBitmap( imageChessBoard, chessBoardImageSize, chessBoardImageSize, false);
					if (myBackgroundWidth > myBackgroundHeight) {
						myChessBoardImageX = (int) 0*Math.round((myBackgroundWidth-chessBoardImageSize)/3);
						myChessBoardImageY = (int) 0*Math.round((myBackgroundHeight-chessBoardImageSize)/2);
					} else {
						myChessBoardImageX = (int) 0*Math.round((myBackgroundWidth-chessBoardImageSize)/2);
						myChessBoardImageY = (int) (0*Math.round((myBackgroundHeight-chessBoardImageSize)/1.5));
					}
					myChessBoardX = myChessBoardImageX+(chessBoardImageSize-chessBoardSize)/2;
					myChessBoardY = myChessBoardImageY+(chessBoardImageSize-chessBoardSize)/2;
					mySqWidth = (int) (chessBoardSize/8);

					if (Globals.isEnabledLogs) {
						Globals.postCallFlowLogMsg("ChessBoardView.onDraw()|:myBackgroundHeight=" + myBackgroundHeight + ",myBackgroundWidth=" + myBackgroundWidth +
								",maxChessBoardSize=" + maxChessBoardSize + ",chessBoardSize=" + chessBoardSize +
								",chessBoardImageSize=" + chessBoardImageSize + ",myChessBoardFraction=" + myChessBoardFraction +
								",myChessBoardX=" + myChessBoardX +",myChessBoardY=" + myChessBoardY +
								",myChessBoardImageX=" + myChessBoardImageX +",myChessBoardImageY=" + myChessBoardImageY +
								",mySqWidth=" + mySqWidth + "\n");
					}

					myLastRotation = screenRotation;
					isViewInitDone = false;
					isPieceResizeDone = false;
				}
				isOrientationChanged = false;
			}


			/* If the sizes and locations of the chess pieces need to be computed
			 * all over again, then the isViewInitDone flag is set to 'true'
			 * This happens mostly when either
			 * a) the game is just starting, so a ChessBoardView has been initialized
			 * b) the game is in process, but the orientation of the screen changes, in which case
			 *    all the co-ordinates need to be recomputed for all the pieces
			 *    The piece xLoc and yLoc are relative to the (0,0) co-ordinate of the chessBoard
			 *    We will add the chessboardX and Y later in the part where the pieces are displayed in 
			 *    order to offset them correctly*/
			if (!isViewInitDone) {
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("ChessBoardView.onDraw(), isViewInitDone=" + isViewInitDone);
				}
				for (ChessPiece curPiece : curGame.listOfChessPieces) {
					int sqIdx = curPiece.pieceLocation;
					curPiece.xLoc = getXLocForSqIdx(sqIdx, mySqWidth);
					curPiece.yLoc = getYLocForSqIdx(sqIdx,mySqWidth);
				}
				if (!isPieceResizeDone) {
					for (ChessPiece curPiece : curGame.listOfChessPieces) {
							curPiece.setPieceImage(mySqWidth,curGame);
					}
					isPieceResizeDone = true;
				}
				isViewInitDone = true;
			}


			
			myChessBoardCanvas.drawBitmap(imageChessBoard, myChessBoardImageX, myChessBoardImageY, myPaint);
			double rectOffset = 0.05*mySqWidth;

			/* Depending on game state draw the correct required rectangles highlighting
			 * either (a) pick pieces, (b) place pieces (c) kill squares */

			if (Globals.isEnabledLogs) {
				//Globals.postCallFlowLogMsg("ChessBoardView.OnDraw()-before rectDraw" + "GameState: " + curGame.getGameStateString() + "\n");
			}
			if (curGame.whoseTurn == ChessPiece.PLAYER2 || curGame.whoseTurn == ChessPiece.PLAYER1) {
				switch (curGame.gameState) {
					case Game.GAMESTATE_WAITPICK:
					case Game.GAMESTATE_WAITHOLDPICK:
						myDrawRect(myChessBoardCanvas, curGame.listLastMoveIndicator, rectOffset, Color.rgb(186, 85, 211), (int) mySqWidth/40, Style.STROKE); //orange
						myDrawRect(myChessBoardCanvas, curGame.listLegalPick, rectOffset, Color.rgb(0, 205, 0), (int) mySqWidth/15, Style.STROKE); //green
						break;
					case Game.GAMESTATE_WAITPLACE:
					case Game.GAMESTATE_WAITHOLDPLACE:
						myRectPaint.setStrokeWidth((int) mySqWidth/20);
						if (curGame.isKillMode) {
							myDrawRect(myChessBoardCanvas, curGame.listLegalPlace, rectOffset, Color.rgb(255, 0, 0), (int) mySqWidth/17, Style.STROKE); //red
						}
						else {
							myDrawRect(myChessBoardCanvas, curGame.listLegalPlace, rectOffset*4, Color.rgb(0, 0, 200), (int) mySqWidth/22, Style.STROKE); //blue
						}
						if (curGame.whoseTurn == ChessPiece.PLAYER2) {
							myDrawRect(myChessBoardCanvas, curGame.listLegalPick, rectOffset, Color.rgb(0, 175, 0), (int) mySqWidth/30, Style.STROKE); //light green
						}
						curPickInArrayForm.clear();
						curPickInArrayForm.add(pickSqIdx);
						myDrawRect(myChessBoardCanvas, curPickInArrayForm, rectOffset, Color.rgb(0, 255, 0), (int) mySqWidth/15, Style.STROKE); //brightest green
						break;
					default:
						break;
				}
			}

			// Draw hint arrow (green, pick center → place center)
			if (hintPickSqIdx != 0) {
				float fromX = myChessBoardX + ((hintPickSqIdx  - 1) % 8 + 0.5f) * mySqWidth;
				float fromY = myChessBoardY + ((hintPickSqIdx  - 1) / 8 + 0.5f) * mySqWidth;
				float toX   = myChessBoardX + ((hintPlaceSqIdx - 1) % 8 + 0.5f) * mySqWidth;
				float toY   = myChessBoardY + ((hintPlaceSqIdx - 1) / 8 + 0.5f) * mySqWidth;

				double angle    = Math.atan2(toY - fromY, toX - fromX);
				float  headLen  = mySqWidth * 0.38f;
				float  spread   = (float) (Math.PI / 5);

				myRectPaint.setColor(Color.argb(220, 0, 191, 255));
				myRectPaint.setStyle(Style.STROKE);
				myRectPaint.setStrokeWidth(mySqWidth / 11f);
				myRectPaint.setStrokeCap(Paint.Cap.ROUND);
				myChessBoardCanvas.drawLine(fromX, fromY, toX, toY, myRectPaint);

				Path arrowHead = new Path();
				arrowHead.moveTo(toX, toY);
				arrowHead.lineTo(
					toX + headLen * (float) Math.cos(angle + Math.PI - spread),
					toY + headLen * (float) Math.sin(angle + Math.PI - spread));
				arrowHead.lineTo(
					toX + headLen * (float) Math.cos(angle + Math.PI + spread),
					toY + headLen * (float) Math.sin(angle + Math.PI + spread));
				arrowHead.close();
				myRectPaint.setStyle(Style.FILL);
				myChessBoardCanvas.drawPath(arrowHead, myRectPaint);
			}

			if (curGame != null) {
				for (ChessPiece curPiece : curGame.listOfChessPieces) {
					if (curPiece.isAlive) {
						//Globals.updateCallFlow("DrawingPiece: Xloc: " + curPiece.xLoc + ",Yloc: " + curPiece.yLoc + "\n");
						myChessBoardCanvas.drawBitmap(curPiece.pieceImage, curPiece.xLoc+myChessBoardX, curPiece.yLoc+myChessBoardY, myPaint);
					}
				}
				
			}

			// Draw anti-shuffle red crosses over pieces
			switch (curGame.gameState) {
				case Game.GAMESTATE_WAITPICK:
				case Game.GAMESTATE_WAITHOLDPICK:
					if (!curGame.listLegalPickBlocked.isEmpty()) {
						drawRedCross(myChessBoardCanvas, curGame.listLegalPickBlocked, mySqWidth / 10);
					}
					break;
				case Game.GAMESTATE_WAITPLACE:
				case Game.GAMESTATE_WAITHOLDPLACE:
					if (!curGame.listLegalPlaceBlocked.isEmpty()) {
						drawRedCross(myChessBoardCanvas, curGame.listLegalPlaceBlocked, mySqWidth / 10);
					}
					break;
				default:
					break;
			}

			if (isDrawLineForKillMove) {
				myRectPaint.setStyle(Style.STROKE);
				myRectPaint.setColor(Color.rgb(220, 0, 0)); //red
				ArrayList<Byte> listPickToDrawLineFrom = new ArrayList<Byte>(20);
				switch (curGame.gameState) {
					case Game.GAMESTATE_WAITPICK:
					case Game.GAMESTATE_WAITHOLDPICK:
						for (int idxPick=0;idxPick<curGame.listLegalPick.size();idxPick++) {
							listPickToDrawLineFrom.add(curGame.listLegalPick.get(idxPick));
						}
						if (listPickToDrawLineFrom.size()==1) {
							myRectPaint.setStrokeWidth(mySqWidth / 15);
						}
						else {
							myRectPaint.setStrokeWidth(mySqWidth / 20);
						}
						break;
					case Game.GAMESTATE_WAITPLACE:
					case Game.GAMESTATE_WAITHOLDPLACE:
						myRectPaint.setStrokeWidth(mySqWidth / 15);
						listPickToDrawLineFrom.add(pickSqIdx);
						break;
				}

				for (int idxPick=0;idxPick<listPickToDrawLineFrom.size();idxPick++) {
					drawLineSqFrom = listPickToDrawLineFrom.get(idxPick);
					curGame.createListLegalPlace(drawLineSqFrom);
					int aLength = mySqWidth/4;
					for (int idx=0;idx<curGame.listLegalPlace.size();idx++) {
						drawLineSqTo = curGame.listLegalPlace.get(idx);
						//myRectPaint.setColor(Color.rgb(0, 0, 200)); //blue

						int x0 = getXLocForSqIdx(drawLineSqFrom, mySqWidth)+myChessBoardX+mySqWidth/2;
						int y0 = getYLocForSqIdx(drawLineSqFrom, mySqWidth)+myChessBoardY+mySqWidth/2;
						int x1 = getXLocForSqIdx(drawLineSqTo, mySqWidth)+myChessBoardX+mySqWidth/2;
						int y1 = getYLocForSqIdx(drawLineSqTo, mySqWidth)+myChessBoardY+mySqWidth/2;

						int sqX0 = getSqX(drawLineSqFrom);
						int sqY0 = getSqY(drawLineSqFrom);
						int sqX1 = getSqX(drawLineSqTo);
						int sqY1 = getSqY(drawLineSqTo);

						int sgnX;
						int sgnY;
						if (x0>x1) {
							sgnX = 1;
						}
						else {
							sgnX = -1;
						}
						if (y0>y1) {
							sgnY = 1;
						}
						else {
							sgnY = -1;
						}

						int x2,y2,x3,y3;
						if(sqX0==sqX1) {
							x2 = x1-aLength;
							y2 = y1+sgnY*aLength;

							x3 = x1+aLength;
							y3 = y1+sgnY*aLength;
						}
						else if (sqY0==sqY1) {
							x2 = x1+sgnX*aLength;
							y2 = y1-aLength;

							x3 = x1+sgnX*aLength;
							y3 = y1+aLength;
						}
						else {
							x2 = x1;
							y2 = y1+sgnY*aLength;

							x3 = x1+sgnX*aLength;
							y3 = y1;
						}

						if (Globals.isEnabledLogs) {
							Globals.postCallFlowLogMsg("ChessBoardView.onDraw(), x0="+x0+", x1="+x1+", x2="+x2+", x3="+x3+", sgnX="+sgnX);
							Globals.postCallFlowLogMsg("ChessBoardView.onDraw(), y0=" + y0 + ", y1=" + y1 + ", y2=" + y2 + ", y3=" + y3 + ", sgnY=" + sgnY);
						}


						myChessBoardCanvas.drawLine(x0, y0, x1, y1, myRectPaint);
						myChessBoardCanvas.drawLine(x1, y1, x2, y2, myRectPaint);
						myChessBoardCanvas.drawLine(x1,y1,x3,y3,myRectPaint);
						myRectPaint.setStyle(Style.FILL);
						myChessBoardCanvas.drawCircle((float) x0, (float) y0, (float) mySqWidth/15, myRectPaint);
					}
				}
			}


			allowReDraw = false;
		}
		/*if (curGame.gameState==Game.GAMESTATE_WAITPICK) {
			pickSqIdx = 0;
			placeSqIdx = 0;
		}*/
	}
	
	private void drawRedCross(Canvas canvas, ArrayList<Byte> list, int strokeWidth) {
		myRectPaint.setColor(Color.rgb(220, 0, 0));
		myRectPaint.setStyle(Style.STROKE);
		myRectPaint.setStrokeWidth(strokeWidth);
		float pad = strokeWidth * 1.5f;
		for (Byte sqIdx : list) {
			float x0 = myChessBoardX + ((sqIdx - 1) % 8) * mySqWidth + pad;
			float y0 = myChessBoardY + ((sqIdx - 1) / 8) * mySqWidth + pad;
			float x1 = x0 + mySqWidth - 2 * pad;
			float y1 = y0 + mySqWidth - 2 * pad;
			canvas.drawLine(x0, y0, x1, y1, myRectPaint);
			canvas.drawLine(x1, y0, x0, y1, myRectPaint);
		}
	}

	public void myDrawRect(Canvas canvas, ArrayList<Byte> myListToDraw, double rectOffset, int drawColor, int strokeWidth, Style style) {
		myRectPaint.setStyle(style);
		myRectPaint.setStrokeWidth(strokeWidth);
		myRectPaint.setColor(drawColor); //orange
		for(byte curPickSq : myListToDraw) {
			//Globals.updateCallFlow("ChessBoardView.OnDraw()-rectDraw for Sq: " + curPickSq +"\n");
			myRectF.set((float) (myChessBoardX+(((curPickSq-1) % 8))*mySqWidth+rectOffset),
					(float) (myChessBoardY+((int) Math.floor((curPickSq-1)/8))*mySqWidth+rectOffset),
					(float) (myChessBoardX+((1+(curPickSq-1) % 8))*mySqWidth-rectOffset),
					(float) (myChessBoardY+(1+(int) Math.floor((curPickSq-1)/8))*mySqWidth-rectOffset)
					);
			canvas.drawRect(myRectF, myRectPaint);
		}
	}

	private int getXLocForSqIdx(int sqIdx, int mySqWidth) {
		return(((sqIdx-1) % 8) * mySqWidth);
	}

	private int getYLocForSqIdx(int sqIdx, int mySqWidth) {
		return((int) Math.floor((sqIdx-1)/8) * mySqWidth);
	}

	private int getSqX(int sqIdx) {
		return((sqIdx-1) % 8);
	}

	private int getSqY(int sqIdx) {
		return((int) Math.floor((sqIdx-1)/8));
	}

	//@SuppressWarnings("unused")
	public void viewTouchProcessor(MotionEvent e) {
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("ChessBoardView.viewTouchProcessor(), gameState=" + curGame.getGameStateString());
		}
		if (curGame.gameState == Game.GAMESTATE_WAITHOLDPICK || curGame.gameState == Game.GAMESTATE_WAITHOLDPLACE || 
				curGame.gameState == Game.GAMESTATE_WAITHOLD) {
			return;
		}
		if (curGame.whoseTurn == ChessPiece.PLAYER1 && curGame.isP1AI) {
			return;
		}
		//Globals.updateCallFlow("ChessBoardView.viewTouchProcessor(), passed HOLD condition \n");
		float x = (e.getX()-myChessBoardX)/chessBoardSize;
		float y = (e.getY()-myChessBoardY)/chessBoardSize;
		if (x<0 || y<0 || x>1 || y>1) {
			return;
		} else {
			touchSqIdx = (byte) (Math.ceil(x*8) + 8 * Math.floor(y*8));
		}
		if (Globals.isEnabledLogs) {
			Globals.updateCallFlow("ChessBoardView.OnTouch(): touchSqIdx="+touchSqIdx+"\n");
		}
		if ((touchSqIdx > 0 && touchSqIdx < 65 )) {
			switch (curGame.gameState) {
			case Game.GAMESTATE_WAITPICK:
				curGame.gameState = Game.GAMESTATE_WAITHOLDPICK;
				pickSqIdx = touchSqIdx;
				break;
			case Game.GAMESTATE_WAITPLACE:
				curGame.gameState = Game.GAMESTATE_WAITHOLDPLACE;

                placeSqIdx = touchSqIdx;
				break;
			default:
				break;
			}
		}

		//Globals.updateCallFlow("ChessBoardView.OnTouch(): touchSqIdx="+touchSqIdx+"\n");
		//Globals.updateCallFlow("ChessBoardView.OnTouch(): pickSqIdx="+pickSqIdx+"\n");
		//Globals.updateCallFlow("ChessBoardView.OnTouch(): placeSqIdx="+placeSqIdx+"\n");
	}

	public void setChessBoardGame(Game game) {
		curGame = game;
	}

	public byte remapOpponentSquare(byte opponentSquare) {
		/*byte[] myEquivalentSquare = {57,58,59,60,61,62,63,64,
				49,50,51,52,53,54,55,56,
				41,42,43,44,45,46,47,48,
				33,34,35,36,37,38,39,40,
				25,26,27,28,29,30,31,32,
				17,18,19,20,21,22,23,24,
				9,10,11,12,13,14,15,16,
				1,2,3,4,5,6,7,8};*/

		byte[] myEquivalentSquare = {64,63,62,61,60,59,58,57,
				56,55,54,53,52,51,50,49,
				48,47,46,45,44,43,42,41,
				40,39,38,37,36,35,34,33,
				32,31,30,29,28,27,26,25,
				24,23,22,21,20,19,18,17,
				16,15,14,13,12,11,10,9,
				8,7,6,5,4,3,2,1};

		
		return myEquivalentSquare[opponentSquare-1];
		
	}

	static byte getSquareColor(byte location) {

		byte[] squareColor = {	SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK,
								SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE,
								SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK,
								SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE,
								SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK,
								SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE,
								SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK,
								SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE, SQUARE_COLOR_BLACK, SQUARE_COLOR_WHITE};

		return(squareColor[location-1]);
	}

}
