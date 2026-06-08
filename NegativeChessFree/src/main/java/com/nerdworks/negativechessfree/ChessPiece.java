/**
 * 
 */
package com.nerdworks.negativechessfree;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.util.ArrayList;

/**
 * @author ketanh
 * This class implements the chess piece objects and 
 * all their run time properties and methods
 * pieceLocation : Index 1-64 of which square the piece is on
 * pieceType : defines if the piece is a rook or horse or pawn or king or queen or bishop 
 * isPawn : true/false indicator to tell if a piece is a pawn or not
 * isAlive : Indicates if the piece is still in the game
 * listKills : list of all the squares that it can move to and result in a kill in the current turn
 * listMoves : list of all possible squares that the piece can move to
 * listKillMoves : List of all potential kill squares of the chess piece
 * hasMovedPiece : identifies if piece has been moved yet. Used for pawn to implement double square move
 * List<Integer> ints = new ArrayList<Integer> 
 * Then to change the list you use ints.add(y) and 
 * ints.remove(z) amongst many other handy methods you can find 
 * in the appropriate Javadocs. 
 */
public class ChessPiece {
	byte pieceLocation = 0;
	byte pieceType = 0;
	byte pieceOwner = 0;
	boolean isPawn = false;
	boolean isAlive = true;
	boolean hasMoved = false;
	int xLoc,yLoc;
	private Context myContext;
	Bitmap pieceImage;
	
	static final byte NONE = -1;
	static final byte ROOK = 0;
	static final byte HORSE = 1;
	static final byte BISHOP = 2;
	static final byte KING = 3;
	static final byte QUEEN = 4;
	static final byte PAWN = 5;
	static final char[] CHARLIST_PIECETYPE = {'r','h','b','k','q','p'};

	static final byte PLAYER_NONE = 0;
	static final byte PLAYER1 = 1;
	static final byte PLAYER2 = 2;
	static final byte PLAYER_LOSTConnection = 3;
	static final char[] PIECECOLOR = {'w','b'};
	
	static String pieceSet = Globals.CHESSPIECE_DEFAULT;
	
	ArrayList<ArrayList<Byte>> arrayListAllMoves = new ArrayList<ArrayList<Byte>>();
	ArrayList<Byte> listKills = new ArrayList<Byte>(4);
	ArrayList<Byte> listMoves = new ArrayList<Byte>(8);
	ArrayList<Byte> listKillMoves = new ArrayList<Byte>(8);
	ArrayList<Byte> listInfluence = new ArrayList<Byte>(8);
	
	/** This constructor will instantiate a new chess piece, 
	 * it is required that the location, type and owner of the piece be known
	 * at time of creation, so no () constructor is provided */
    public ChessPiece(Context context, byte pieceType, byte pieceLocation, byte pieceOwner) {
    	myContext = context;
    	this.pieceLocation = pieceLocation;
    	this.pieceType = pieceType;
    	this.pieceOwner = pieceOwner;
    	if (pieceType==PAWN) {
    		isPawn = true; }
    	else {
    		isPawn = false; 
    	}
    	isAlive = true;
    	hasMoved = false;
    }
    
	/** This constructor is used mainly by the AI to get a copy of all the arrays in the current chessPiece, so 
	 * the next move can be figured out by iterating over the pieces */
    public ChessPiece(ChessPiece chessPiece) {
    	pieceOwner = chessPiece.pieceOwner;
    	pieceLocation = chessPiece.pieceLocation;
    	isAlive = chessPiece.isAlive;
    	isPawn = chessPiece.isPawn;
    	pieceType = chessPiece.pieceType;
    	hasMoved = chessPiece.hasMoved;
    	for (Byte val : chessPiece.listInfluence) {
    		listInfluence.add(val);
    	}
    	for (Byte val : chessPiece.listKillMoves) {
    		listKillMoves.add(val);
    		
    	}
    	for (Byte val : chessPiece.listKills) {
    		listKills.add(val);
    	}
    	for (Byte val : chessPiece.listMoves) {
    		listMoves.add(val);
    	}
		
	}

	/* Methods to update the state of the chess piece */
	public void setPieceLocation (byte pieceLocation) {
		this.pieceLocation = pieceLocation;
	}
	public void setPieceType (byte pieceType) {
		this.pieceType = pieceType;
	}
	public void setPieceOwner (byte pieceOwner) {
		this.pieceOwner = pieceOwner;
	}
	public void setPieceIsPawn (boolean isPawn) {
		this.isPawn = isPawn;
	}
	public void setPieceIsAlive (boolean isAlive) {
		this.isAlive = isAlive;
	}
	public void setPieceHasMoved (boolean hasMoved) {
		this.hasMoved = hasMoved;
	}
	public void setPieceListMoves (ArrayList<Byte> listMoves) {
		this.listMoves.clear();
		for (byte val: listMoves) {
			this.listMoves.add(val);
		}
	}
	public void setPieceListKills (ArrayList<Byte> listKills) {
		this.listKills.clear();
		for (byte val: listKills) {
			this.listKills.add(val);
		}
	}
	public void setPieceListKillMoves (ArrayList<Byte> listKillMoves) {
		this.listKillMoves.clear();
		for (byte val: listKillMoves) {
			this.listKillMoves.add(val);
		}
	}
	public void setPieceListInfluence (ArrayList<Byte> listInfluence) {
		this.listInfluence.clear();
		for (byte val: listInfluence) {
			this.listInfluence.add(val);
		}
	}
	public void setPieceArrayListAllMoves (ArrayList<ArrayList<Byte>> arrayListAllMoves) {
		this.arrayListAllMoves.clear();
		for (ArrayList<Byte> val: arrayListAllMoves) {
			this.arrayListAllMoves.add(val);
		}
	}
	
	public void setPieceImage(int sqWidth,Game curGame) {
		StringBuffer concatBuffer = new StringBuffer(2);
		concatBuffer.append("set"+ChessPiece.pieceSet+"_");
		if (pieceOwner == PLAYER1) {
			concatBuffer.append(getPieceColor(curGame.pieceColorP1));
		} else {
			concatBuffer.append(getPieceColor(curGame.pieceColorP2));
		}
			
		concatBuffer.append(ChessPiece.CHARLIST_PIECETYPE[pieceType]);
		
		
		int drawableId = myContext.getResources().getIdentifier(concatBuffer.toString(),
						"drawable", (String) myContext.getPackageName());
		pieceImage = BitmapFactory.decodeResource(myContext.getResources(), drawableId);
		pieceImage = Bitmap.createScaledBitmap(pieceImage, sqWidth, sqWidth, false);
	}

	private char getPieceColor(int pieceColor) {
		char retVal='w';
		switch (pieceColor) {
			case Game.PIECE_COLOR_BLACK:
				retVal = 'b';
				break;
			case Game.PIECE_COLOR_WHITE:
				retVal = 'w';
				break;
			default:
				break;
		}
		return retVal;
	}

    public String getPieceTypeString() {
        String retVal;
        switch (pieceType) {
            case ROOK:
                retVal = "ROOK";
                break;
            case BISHOP:
                retVal = "BISHOP";
                break;
            case HORSE:
                retVal = "HORSE";
                break;
            case QUEEN:
                retVal = "QUEEN";
                break;
            case PAWN:
                retVal = "PAWN";
                break;
            case KING:
                retVal = "KING";
                break;
            default:
                retVal = "NONE";
                break;
        }
        return(retVal);
    }
}
