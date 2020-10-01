package gg.turnip.streamer.gles.util;

/**
 * Created by pedro on 3/07/17.
 */
public class PCMUtil {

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
    if (len2 > len1) {
      lenL = len1;
      lenS = len2;
    } else {
      lenL = len2;
      lenS = len1;
    }

    byte[] output = new byte[len2];

    for (int i = 0; i < lenL; i++) {
      float mixed = 0.0f;
      if (i >= lenS) {
        mixed = (lenS == pcm1.length) ? (pcm2[i] / 128.0f) : (pcm1[i] / 128.0f);
      } else {
        mixed = (pcm1[i] / 128.0f) + (pcm2[i] / 128.0f);
      }

      if (mixed > 1.0f) mixed = 1.0f;
      if (mixed < -1.0f) mixed = -1.0f;

      output[i] = (byte) (mixed * 128.0f);
    }

    return output;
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
