package com.nerdworks.negativechessfree;

/**
 * Created by ketanh on 10/6/2015.
 */
public class PayloadHeader {

    public static final int PAYLOAD_HEADER_INVALID = 0;
    public static final int PAYLOAD_HEADER_UPDATE_MOVE_INFO = 1;
    public static final int PAYLOAD_HEADER_UPDATE_MATCH_RESULT = 2;
    public static final int PAYLOAD_HEADER_PLAYER_INFO = 3;
    public static final int PAYLOAD_HEADER_UPDATE_PICK_INFO = 4;
    public static final int PAYLOAD_HEADER_CHAT_MESSAGE = 5;
    public static final int PAYLOAD_HEADER_FORCE_DRAW_INITIATE_MESSAGE = 6;
    public static final int PAYLOAD_HEADER_FORCE_DRAW_ACCEPT_MESSAGE = 7;
    public static final int PAYLOAD_HEADER_HANDSHAKE_GAME_START = 8;
    public static final int PAYLOAD_HEADER_CONNECTION_PING_REQUEST = 9;
    public static final int PAYLOAD_HEADER_CONNECTION_PING_RESPONSE = 10;
    public static final int PAYLOAD_HEADER_PRE_MOVE_PING_REQUEST = 11;
    public static final int PAYLOAD_HEADER_PRE_MOVE_PING_RESPONSE = 12;
    public static final int PAYLOAD_HEADER_HANDSHAKE_GAME_START_RE_REQUEST = 13;
    public static final int PAYLOAD_HEADER_CHAT_MESSAGE_V2 = 14;
    public static final int PAYLOAD_HEADER_RESIGN = 15;
    public static final int PAYLOAD_HEADER_PLAY_AGAIN_REQUEST = 16;
    public static final int PAYLOAD_HEADER_PLAY_AGAIN_RESPONSE = 17;

    static String getPayloadHeaderString (int payloadHeader) {
        String str;
        switch (payloadHeader) {
            case PAYLOAD_HEADER_INVALID:
                str = "PAYLOAD_HEADER_INVALID";
                break;
            case PAYLOAD_HEADER_UPDATE_MOVE_INFO:
                str = "PAYLOAD_HEADER_UPDATE_MOVE_INFO";
                break;
            case PAYLOAD_HEADER_PRE_MOVE_PING_REQUEST:
                str = "PAYLOAD_HEADER_PRE_MOVE_PING_REQUEST";
                break;
            case PAYLOAD_HEADER_PRE_MOVE_PING_RESPONSE:
                str = "PAYLOAD_HEADER_PRE_MOVE_PING_RESPONSE";
                break;
            case PAYLOAD_HEADER_UPDATE_MATCH_RESULT:
                str = "PAYLOAD_HEADER_UPDATE_MATCH_RESULT";
                break;
            case PAYLOAD_HEADER_PLAYER_INFO:
                str = "PAYLOAD_HEADER_PLAYER_INFO";
                break;
            case PAYLOAD_HEADER_UPDATE_PICK_INFO:
                str = "PAYLOAD_HEADER_UPDATE_PICK_INFO";
                break;
            case PAYLOAD_HEADER_CHAT_MESSAGE:
                str = "PAYLOAD_HEADER_CHAT_MESSAGE";
                break;
            case PAYLOAD_HEADER_CHAT_MESSAGE_V2:
                str = "PAYLOAD_HEADER_CHAT_MESSAGE_V2";
                break;
            case PAYLOAD_HEADER_FORCE_DRAW_INITIATE_MESSAGE:
                str = "PAYLOAD_HEADER_FORCE_DRAW_INITIATE_MESSAGE";
                break;
            case PAYLOAD_HEADER_FORCE_DRAW_ACCEPT_MESSAGE:
                str = "PAYLOAD_HEADER_FORCE_DRAW_ACCEPT_MESSAGE";
                break;
            case PAYLOAD_HEADER_HANDSHAKE_GAME_START:
                str = "PAYLOAD_HEADER_HANDSHAKE_GAME_START";
                break;
            case PAYLOAD_HEADER_CONNECTION_PING_REQUEST:
                str = "PAYLOAD_HEADER_CONNECTION_PING_REQUEST";
                break;
            case PAYLOAD_HEADER_CONNECTION_PING_RESPONSE:
                str = "PAYLOAD_HEADER_CONNECTION_PING_RESPONSE";
                break;
            case PAYLOAD_HEADER_RESIGN:
                str = "PAYLOAD_HEADER_RESIGN";
                break;
            case PAYLOAD_HEADER_PLAY_AGAIN_REQUEST:
                str = "PAYLOAD_HEADER_PLAY_AGAIN_REQUEST";
                break;
            case PAYLOAD_HEADER_PLAY_AGAIN_RESPONSE:
                str = "PAYLOAD_HEADER_PLAY_AGAIN_RESPONSE";
                break;
            default:
                str = "PAYLOAD_HEADER_UNKNOWN";
                break;
        }
        
        return(str);
    }
}

