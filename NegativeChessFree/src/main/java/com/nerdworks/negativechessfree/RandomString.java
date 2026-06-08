package com.nerdworks.negativechessfree;

import java.util.Random;

/**
 * Created by ketanh on 10/14/2015.
 */
public class RandomString {

    private static final char[] symbols;

    static {
        StringBuilder tmp = new StringBuilder();
        for (char ch = '0'; ch <= '9'; ++ch)
            tmp.append(ch);
        for (char ch = 'a'; ch <= 'z'; ++ch)
            tmp.append(ch);
        symbols = tmp.toString().toCharArray();
    }

    private final Random random = new Random();

    private final char[] buf;

    public RandomString(int length) {
        if (length < 1)
            throw new IllegalArgumentException("length < 1: " + length);
        buf = new char[length];
    }

    public String nextString() {
        for (int idx = 0; idx < buf.length; ++idx)
            buf[idx] = symbols[random.nextInt(symbols.length)];
        return new String(buf);
    }

    public long getHashCode(String str) {
        long retVal=0;

        for (int idx=0;idx<str.length();idx++) {
            char c = str.charAt(idx);
            int x = (int) c;
            //Globals.postCallFlowLogErrorMsg("RandomString.getHashCode, str="+str+", c="+c+", x="+x);
            retVal += x*Math.pow(30,(str.length()-idx-1));
        }
        //Globals.postCallFlowLogErrorMsg("RandomString.getHashCode, retVal="+retVal);
        return(retVal);

    }
}
