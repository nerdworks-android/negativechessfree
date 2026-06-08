package com.nerdworks.negativechessfree;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;

/**
 * Basic turn data. It's just a blank data string and a turn number counter.
 * 
 * @author wolff
 * 
 */
public class OnlineGameMessage {

    public static final String TAG = "OnlineGameMessage";

    public byte pickSqIdx = 0;
    public byte placeSqIdx = 0;
    public int payloadHeader = PayloadHeader.PAYLOAD_HEADER_INVALID;
    public int recipientPlayerId = Tournament.PLAYER_IDX_NONE;
    public int gameState = Game.GAMESTATE_INACTIVE;
    public int playerOnlineRating = 0;
    public String playerNickName = Globals.PLAYER_NICKNAME_DEFAULT;
    public String playerCountry = "UNK";
    public int chatMessageResId = 0;
    public String chatMessage = "";
    public boolean isEnabledChat = false;
    public int packetId = 0;
    public String appVersionName = "pre_2p14";

    static final int REQUEST = 1;
    static final int RESPONSE = 2;

    public OnlineGameMessage() {
    }

    // This is the byte array we will write out to the TBMP API.
    public byte[] persist() {
        JSONObject retVal = new JSONObject();

        try {
            retVal.put("payloadHeader", payloadHeader);
            retVal.put("recipientPlayerId", recipientPlayerId);
            retVal.put("pickSqIdx", pickSqIdx);
            retVal.put("placeSqIdx", placeSqIdx);
            retVal.put("gameState", gameState);
            retVal.put("packetId", packetId);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        String st = retVal.toString();

        //Log.d(TAG, "==== PERSISTING\n" + st);
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("OnlineGameMessage.persist, st=(" + st + "), charset=" + st.getBytes(Charset.forName("UTF-16")) + ", length=" + st.getBytes(Charset.forName("UTF-16")).length);
        }
        return st.getBytes(Charset.forName("UTF-16"));
    }

    // This is the byte array we will write out to the TBMP API.
    public byte[] persistHandshakeMessage() {
        JSONObject retVal = new JSONObject();

        try {
            retVal.put("payloadHeader", payloadHeader);
            retVal.put("recipientPlayerId", recipientPlayerId);
            retVal.put("playerOnlineRating", playerOnlineRating);
            retVal.put("playerNickName", playerNickName);
            retVal.put("playerCountry", playerCountry);
            retVal.put("isEnabledChat", isEnabledChat);
            retVal.put("appVersionName", appVersionName);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        String st = retVal.toString();

        //Log.d(TAG, "==== PERSISTING\n" + st);
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("OnlineGameMessage.persistHandshakeMessage, st=(" + st + "), charset=" + st.getBytes(Charset.forName("UTF-16")) + ", length=" + st.getBytes(Charset.forName("UTF-16")).length);
        }
        return st.getBytes(Charset.forName("UTF-16"));
    }

    // This is the byte array we will write out to the TBMP API.
    public byte[] persistChatMessage() {
        JSONObject retVal = new JSONObject();

        try {
            retVal.put("payloadHeader", payloadHeader);
            retVal.put("recipientPlayerId", recipientPlayerId);
            retVal.put("chatMessageResId", chatMessageResId);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        String st = retVal.toString();

        //Log.d(TAG, "==== PERSISTING\n" + st);
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("OnlineGameMessage.persistChatMessage, st=(" + st + "), charset=" + st.getBytes(Charset.forName("UTF-16")) + ", length=" + st.getBytes(Charset.forName("UTF-16")).length);
        }
        return st.getBytes(Charset.forName("UTF-16"));
    }

    // This is the byte array we will write out to the TBMP API.
    public byte[] persistChatMessage_V2() {
        JSONObject retVal = new JSONObject();

        try {
            retVal.put("payloadHeader", payloadHeader);
            retVal.put("recipientPlayerId", recipientPlayerId);
            retVal.put("chatMessage", chatMessage);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        String st = retVal.toString();

        //Log.d(TAG, "==== PERSISTING\n" + st);
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("OnlineGameMessage.persistChatMessage, st=(" + st + "), charset=" + st.getBytes(Charset.forName("UTF-16")) + ", length=" + st.getBytes(Charset.forName("UTF-16")).length);
        }
        return st.getBytes(Charset.forName("UTF-16"));
    }

    // This is the byte array we will write out to the TBMP API.
    public byte[] persistHeaderOnly() {
        JSONObject retVal = new JSONObject();

        try {
            retVal.put("payloadHeader", payloadHeader);
            retVal.put("recipientPlayerId", recipientPlayerId);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        String st = retVal.toString();

        //Log.d(TAG, "==== PERSISTING\n" + st);
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("OnlineGameMessage.persistHeaderOnly, st=(" + st + "), charset=" + st.getBytes(Charset.forName("UTF-16")) + ", length=" + st.getBytes(Charset.forName("UTF-16")).length);
        }
        return st.getBytes(Charset.forName("UTF-16"));
    }

    // This is the byte array we will write out to the realtime API.
    public byte[] persistInvalid() {
        JSONObject retVal = new JSONObject();

        try {
            retVal.put("payloadHeader", PayloadHeader.PAYLOAD_HEADER_INVALID);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        String st = retVal.toString();

        //Log.d(TAG, "==== PERSISTING\n" + st);

        return st.getBytes(Charset.forName("UTF-16"));
    }

    // Creates a new instance of SkeletonTurn.
    static public OnlineGameMessage unpersist(byte[] byteArray) {

        if (byteArray == null) {
            if (Globals.isEnabledLogs) {
                Globals.postCallFlowLogErrorMsg("OnlineGameMessage.unpersist(), Empty array---possible bug");
            }
            return new OnlineGameMessage();
        }

        String st = null;
        try {
            st = new String(byteArray, "UTF-16");
        } catch (UnsupportedEncodingException e1) {
            e1.printStackTrace();
            return null;
        }

        //Log.d(TAG, "====UNPERSIST \n" + st);

        OnlineGameMessage retVal = new OnlineGameMessage();

        try {
            JSONObject obj = new JSONObject(st);

            if (obj.has("payloadHeader")) {
                retVal.payloadHeader = obj.getInt("payloadHeader");
            }
            if (obj.has("recipientPlayerId")) {
                retVal.recipientPlayerId = obj.getInt("recipientPlayerId");
            }
            if (obj.has("pickSqIdx")) {
                retVal.pickSqIdx = (byte) obj.getInt("pickSqIdx");
            }
            if (obj.has("placeSqIdx")) {
                retVal.placeSqIdx = (byte) obj.getInt("placeSqIdx");
            }
            if (obj.has("gameState")) {
                retVal.gameState = (byte) obj.getInt("gameState");
            }
            if (obj.has("playerOnlineRating")) {
                retVal.playerOnlineRating = obj.getInt("playerOnlineRating");
            }
            if (obj.has("playerNickName")) {
                retVal.playerNickName = obj.getString("playerNickName");
            }
            if (obj.has("chatMessage")) {
                retVal.chatMessage = obj.getString("chatMessage");
            }
            if (obj.has("playerCountry")) {
                retVal.playerCountry = obj.getString("playerCountry");
            }
            if (obj.has("chatMessageResId")) {
                retVal.chatMessageResId = obj.getInt("chatMessageResId");
            }
            if (obj.has("isEnabledChat")) {
                retVal.isEnabledChat = obj.getBoolean("isEnabledChat");
            }
            if (obj.has("packetId")) {
                retVal.packetId = obj.getInt("packetId");
            }
            if (obj.has("appVersionName")) {
                retVal.appVersionName = obj.getString("appVersionName");
            }


        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return retVal;
    }
}
