package gg.turnip.android.recorder.util;

import android.util.Log;

import androidx.annotation.NonNull;

public class PCMUtil {

    public static final float RANGE_PCM = 128.0f;

    private static final String  TAG = "PCMUtil";

    private static final Double micMultiplierConfig = 1.0 ;
    private static final Double internalAudioMultiplierConfig = 1.0;

    //no tested
    //see https://stackoverflow.com/questions/15652432/how-to-mix-overlay-two-mp3-audio-file-into-one-mp3-file-not-concatenate/33255658#33255658
    public static byte[] mixPCM(byte[] pcm1, byte[] pcm2) {
        int len1 = pcm1.length;
        int len2 = pcm2.length;
        byte[] pcmL;
        byte[] pcmS;
        int lenL; // length of the longest
        int lenS; // length of the shortest
        if (len2 > len1) {
            lenL = len1;
            pcmL = pcm1;
            lenS = len2;
            pcmS = pcm2;
        } else {
            lenL = len2;
            pcmL = pcm2;
            lenS = len1;
            pcmS = pcm1;
        }
        int divider = 127;
        for (int idx = 0; idx < lenL; idx++) {
            int sample;
            if (idx >= lenS) {
                sample = pcmL[idx];
            } else {
                sample =  pcmS[idx] + pcmL[idx];
            }
//      sample = (int) (sample * .91);

//      if (sample > 127) sample = 127;
//      if (sample < -128) sample = -128;
            pcmL[idx] = (byte) (sample);
        }
        return pcmL;
    }

    public static byte[] mixPCMData(byte[] pcm1, byte[] pcm2) {

        int len1 = pcm1.length;
        int len2 = pcm2.length;
        int lenL; // length of the longest
        int lenS; // length of the shortest
        if (len1 > len2) {
            lenL = len1;
            lenS = len2;
        } else {
            lenL = len2;
            lenS = len1;
        }

        byte[] output = new byte[lenL];

        for (int i = 0; i < lenL; i++) {
            float mixed = 0.0f;
            if (i >= lenS) {
                mixed = (lenS == pcm1.length) ? pcm2[i]  : pcm1[i];
            } else {
                mixed = pcm1[i]  + pcm2[i] ;
            }
            mixed *= 0.8;

            if (mixed > 127.0f) mixed = 127.0f;
            if (mixed < -128.0f) mixed = -128.0f;

            output[i] = (byte) (mixed );
        }

        return output;
    }

    public static byte[] downscalePCM(byte[] bufferA, double bufferBMultiplier) {
        try {
            byte[] array = new byte[bufferA.length + 1];

            for (int i = 0; i < bufferA.length - 1; i += 2) {
                short buf1A = bufferA[i + 1];
                short buf2A = bufferA[i];
                buf1A = (short) ((buf1A & 0xff) << 8);
                buf2A = (short) (buf2A & 0xff);

                short buf1C = (short) (buf1A*bufferBMultiplier );
                short buf2C = (short) (buf2A*bufferBMultiplier );

                short res = (short) (buf1C + buf2C);

                array[i] = (byte) res;
                array[i + 1] = (byte) (res >> 8);
            }
            return array;
        } catch (Exception e) {
            Log.e(TAG,e.getLocalizedMessage(),e);
        }
        return bufferA;
    }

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

                short buf1C = (short) (buf1A * micMultiplierConfig + buf1B*bufferBMultiplier* internalAudioMultiplierConfig );
                short buf2C = (short) (buf2A * micMultiplierConfig+ buf2B*bufferBMultiplier * internalAudioMultiplierConfig);

                short res = (short) (buf1C + buf2C);

                array[i] = (byte) res;
                array[i + 1] = (byte) (res >> 8);
            }
            return array;
        } catch (Exception e) {
            Log.e(TAG,e.getLocalizedMessage(),e);
        }
        return bufferA;
    }


    private static final byte[] pcmBufferStereo = new byte[4096];

    /**
     * Experimental method to downgrade pcm with 3 channels or more to stereo.
     *
     * @return pcm buffer in stereo (2 channels)
     */
    public static byte[] pcmToStereo(byte[] pcm, int channels) {
        int cont = 0;
        for (int i = 0; i < pcm.length; i += channels) {
            byte channel1 = pcm[i];
            byte channel2 = pcm[i + 1];

            pcmBufferStereo[cont] = channel1;
            pcmBufferStereo[cont + 1] = channel2;
            cont += 2;
        }
        return pcmBufferStereo;
    }


//    @NonNull
//    private static Double getMicMultiplier() {
//        Double value = StreamerRemoteConfig.INSTANCE.getDouble(KEY_STREAM_MIC_MIXING_FACTOR);
//        if (value != null && value > 0) {
//            Log.d(TAG, "getMicMultiplier: config " + value);
//            return value;
//        } else {
//            Log.d(TAG, "getMicMultiplier: default");
//            return 1.0;
//        }
//    }
//
//    @NonNull
//    private static Double getInternalAudioMultiplier() {
//        Double value = StreamerRemoteConfig.INSTANCE.getDouble(KEY_STREAM_INTERNAL_MIXING_FACTOR);
//        if (value != null && value > 0) {
//            Log.d(TAG, "getInternalAudioMultiplier: config "+value);
//            return value;
//        } else {
//            Log.d(TAG, "getInternalAudioMultiplier: default");
//            return 1.0;
//        }
//    }
}
