package com.nerdworks.negativechessfree;

import java.util.ArrayList;

/**
 * Created by ketanh on 10/5/2015.
 */
public class MovesArrayList<E> extends ArrayList<E> {



    public MovesArrayList() {


    }

    public String getLastNMovesInStringFormat(int N) {
        int size = size();
        if (size==0) {
            return("");
        }

        int numElements = Math.min(N, size);

        String str = "";

        //Globals.postCallFlowLogErrorMsg("GameActivity.movePieceAction, MovesArrayList, size="+size+", numElements="+numElements+", N="+N);

        for (int idx=(size-1);idx>=size-numElements;idx--) {
            //Globals.postCallFlowLogErrorMsg("GameActivity.movePieceAction, MovesArrayList, idx="+idx);
            if (idx==(size-1)) {
                str += ((Byte) get(idx)).toString();
            }
            else {
                str += ("_"+((Byte) get(idx)).toString());
            }
        }
        return(str);
    }

}
