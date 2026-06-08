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
public class HandshakeMessage {

    public static final String TAG = "HandshakeMessage";

    public int payloadHeader = PayloadHeader.PAYLOAD_HEADER_INVALID;
    public int recipientPlayerId = 0;
    public int playerOnlineRating = 0;
    public String playerNickName = Globals.PLAYER_NICKNAME_DEFAULT;
    public String playerCountry = "UNK";


    public HandshakeMessage() {
    }

    // This is the byte array we will write out to the TBMP API.
    public byte[] persist() {
        JSONObject retVal = new JSONObject();

        try {
            retVal.put("payloadHeader", payloadHeader);
            retVal.put("recipientPlayerId", recipientPlayerId);
            retVal.put("playerOnlineRating", playerOnlineRating);
            retVal.put("playerNickName", playerNickName);
            retVal.put("playerCountry", playerCountry);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        String st = retVal.toString();

        //Log.d(TAG, "==== PERSISTING\n" + st);
        if (Globals.isEnabledLogs) {
            Globals.postCallFlowLogMsg("HandshakeMessage.persist, st=(" + st + "), charset=" + st.getBytes(Charset.forName("UTF-16")) + ", length=" + st.getBytes(Charset.forName("UTF-16")).length);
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
    static public HandshakeMessage unpersist(byte[] byteArray) {

        if (byteArray == null) {
            if (Globals.isEnabledLogs) {
                Globals.postCallFlowLogErrorMsg("HandshakeMessage.unpersist(), Empty array---possible bug");
            }
            return new HandshakeMessage();
        }

        String st = null;
        try {
            st = new String(byteArray, "UTF-16");
        } catch (UnsupportedEncodingException e1) {
            e1.printStackTrace();
            return null;
        }

        //Log.d(TAG, "====UNPERSIST \n" + st);

        HandshakeMessage retVal = new HandshakeMessage();

        try {
            JSONObject obj = new JSONObject(st);

            if (obj.has("payloadHeader")) {
                retVal.payloadHeader = obj.getInt("payloadHeader");
            }
            if (obj.has("recipientPlayerId")) {
                retVal.recipientPlayerId = obj.getInt("recipientPlayerId");
            }
            if (obj.has("playerOnlineRating")) {
                retVal.playerOnlineRating = obj.getInt("playerOnlineRating");
            }
            if (obj.has("playerNickName")) {
                retVal.playerNickName = obj.getString("playerNickName");
            }
            if (obj.has("playerCountry")) {
                retVal.playerCountry = obj.getString("playerCountry");
            }

        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return retVal;
    }
}
