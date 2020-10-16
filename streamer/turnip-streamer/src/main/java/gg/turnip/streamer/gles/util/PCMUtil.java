package gg.turnip.streamer.gles.util;

import android.util.Log;

import java.nio.ByteBuffer;
import java.nio.ShortBuffer;

/**
 * Created by pedro on 3/07/17.
 */
public class PCMUtil {

  public static final float RANGE_PCM = 128.0f;

  private static final String  TAG = "PCMUtil";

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

  public float[] convertToShort(byte[] data) {
    // Convert byte[] to short[] (16 bit) to float[] (32 bit) (End result: Big Endian)
    ShortBuffer sbuf = ByteBuffer.wrap(data).asShortBuffer();
    short[] audioShorts = new short[sbuf.capacity()];
    sbuf.get(audioShorts);

    float[] audioFloats = new float[audioShorts.length];

    for (int i = 0; i < audioShorts.length; i++) {
      audioFloats[i] = ((float)Short.reverseBytes(audioShorts[i])/0x8000);
    }

    return audioFloats;
  }

  public static byte[] mixBuffers(byte[] bufferA, byte[] bufferB) {
    byte[] array = new byte[bufferA.length];

    for (int i=0; i<bufferA.length-1; i+=2) {
      short buf1A = bufferA[i+1];
      short buf2A = bufferA[i];
      buf1A = (short) ((buf1A & 0xff) << 8);
      buf2A = (short) (buf2A & 0xff);

      short buf1B = bufferB[i+1];
      short buf2B = bufferB[i];
      buf1B = (short) ((buf1B & 0xff) << 8);
      buf2B = (short) (buf2B & 0xff);

      short buf1C = (short) (buf1A + buf1B);
      short buf2C = (short) (buf2A + buf2B);

      short res = (short) (buf1C + buf2C);

      array[i] = (byte) res;
      array[i+1] = (byte) (res >> 8);
    }

    return array;
  }

  public static byte[] mixPCMDATA2(byte[] pcm1, byte[] pcm2) {

    byte[] longerPcm;
    byte[] shorterPcm;

    if (pcm1.length > pcm2.length) {
      longerPcm = pcm1;
      shorterPcm = pcm2;
    } else {
      longerPcm = pcm2;
      shorterPcm = pcm1;
    }

     // Convert byte[] to short[] (16 bit) to float[] (32 bit) (End result: Big Endian)
    ShortBuffer sbuf1 = ByteBuffer.wrap(longerPcm).asShortBuffer();
    short[] audioShorts1 = new short[sbuf1.capacity()];
    sbuf1.get(audioShorts1);

    ShortBuffer sbuf2 = ByteBuffer.wrap(shorterPcm).asShortBuffer();
    short[] audioShorts2 = new short[sbuf2.capacity()];
    sbuf2.get(audioShorts2);

    float[] audioFloats1 = new float[audioShorts1.length];
    float[] audioFloats2 = new float[audioShorts2.length];
    float[] finalOutput = new float[audioShorts1.length];

    for (int i = 0; i < audioShorts1.length; i++) {
      audioFloats1[i] = ((float)Short.reverseBytes(audioShorts1[i])/0x8000);
    }
    for (int i = 0; i < audioShorts2.length; i++) {
      audioFloats2[i] = ((float)Short.reverseBytes(audioShorts2[i])/0x8000);
    }

    for (int i = 0 ; i < audioFloats1.length ; i++) {
      if (i < audioFloats2.length) {
        finalOutput[i] = (audioFloats1[i] + audioFloats2[i])/2;
        if(finalOutput[i] > 1) {
          Log.d(TAG, "mixPCMDATA2: " + " 1: " + audioFloats1[i] + " 2: " + audioFloats2[i] + " 3: " + finalOutput[i]);
        }
      } else {
        finalOutput[i] = audioFloats1[i];
      }

    }

    // Convert float[] to short[] to byte[] (End result: Little Endian)
    short[] audioShorts = new short[finalOutput.length];
    for (int i = 0; i < finalOutput.length; i++) {
      audioShorts[i] = Short.reverseBytes((short) ((finalOutput[i])*0x8000));
    }

    byte[] byteArray = new byte[audioShorts.length * 2];
    ByteBuffer buffer = ByteBuffer.wrap(byteArray);
    ShortBuffer sbuf = buffer.asShortBuffer();
    sbuf.put(audioShorts);

    return buffer.array();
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
}
