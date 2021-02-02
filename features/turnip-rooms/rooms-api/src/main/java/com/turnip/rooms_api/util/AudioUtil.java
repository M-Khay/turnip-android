package com.turnip.rooms_api.util;

import android.util.Log;

public class AudioUtil {

    public static byte[] mixBuffers(byte[] bufferA, byte[] bufferB, double bufferBMultiplier) {
        try {
            byte[] array = new byte[bufferA.length];

            for (int i = 0; i < bufferA.length - 1; i += 2) {
                short buf1A = bufferA[i + 1];
                short buf2A = bufferA[i];
                buf1A = (short) ((buf1A & 0xff) << 8);
                buf2A = (short) (buf2A & 0xff);

                short buf1B = bufferB[i + 1];
                short buf2B = bufferB[i];
                buf1B = (short) ((buf1B & 0xff) << 8);
                buf2B = (short) (buf2B & 0xff);

                short buf1C = (short) (buf1A + buf1B*bufferBMultiplier );
                short buf2C = (short) (buf2A + buf2B*bufferBMultiplier );

                short res = (short) (buf1C + buf2C);

                array[i] = (byte) res;
                array[i + 1] = (byte) (res >> 8);
            }
            return array;
        } catch (Exception e) {
            Log.e("AudioUtil",e.getLocalizedMessage(),e);
        }
        return bufferA;
    }
}
