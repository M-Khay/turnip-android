package net.ossrs.rtmp;

import android.util.Log;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Created by pedro on 10/07/19.
 *
 * Calculate video and audio bitrate per second
 */
public class BitrateManager {


  public static final int BITRATE_ROLLING_WINDOW_SECONDS = 30;
  private long bitrate;
  private long timeStamp = System.currentTimeMillis();
  private ConnectCheckerRtmp connectCheckerRtmp;
  private final Queue<Long> videoBitRateQueue = new LinkedList<>();
  private Long total = 0L;


  public BitrateManager(ConnectCheckerRtmp connectCheckerRtsp) {
    this.connectCheckerRtmp = connectCheckerRtsp;
  }


  // returns the current bitrate.
  public synchronized void calculateBitrate(long size, Boolean isVideo) {
    bitrate += size;
    if (System.currentTimeMillis() - timeStamp >= 1000) {
      timeStamp = System.currentTimeMillis();
      if (isVideo) {
        addBitrateToVideoQueue(bitrate);
      } else {
        // audio bitrate
        connectCheckerRtmp.onNewBitrateRtmp(bitrate,false);
      }
      bitrate = 0;
    }
  }

  private void addBitrateToVideoQueue(long bitrate) {
    total += bitrate;
    videoBitRateQueue.add(bitrate);
    if (videoBitRateQueue.size() > BITRATE_ROLLING_WINDOW_SECONDS) {
      total -= videoBitRateQueue.poll();
      Long movingAverage = movingBitrateAverage();
      connectCheckerRtmp.onNewBitrateRtmp(bitrate,true);
      Log.d("BitrateManager", "addBitrateToQueue: " + movingAverage);
    }
  }

  private Long movingBitrateAverage() {
    return total/videoBitRateQueue.size();
  }

}
