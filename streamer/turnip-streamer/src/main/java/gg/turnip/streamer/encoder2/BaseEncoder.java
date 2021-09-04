package gg.turnip.streamer.encoder2;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.os.Build;

import androidx.annotation.NonNull;

import gg.turnip.analytics.AnalyticsApiImpl;
import gg.turnip.streamer.encoder2.utils.CodecUtil;
import gg.turnip.streamer.utils.Constants;
import gg.turnip.streamer.utils.Log;

import java.nio.ByteBuffer;

/**
 * Created by pedro on 18/09/19.
 */
public abstract class BaseEncoder implements EncoderCallback {

  private static final String TAG = "BaseEncoder";
  private MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
  protected MediaCodec codec;
  protected long presentTimeUs;
  protected volatile boolean running = false;
  protected boolean isBufferMode = true;
  protected CodecUtil.Force force =  CodecUtil.Force.FIRST_COMPATIBLE_FOUND;
  protected long unAvailableInputBufferReportingTime = 0;
  protected boolean inputBufferUnavailable = false;
  protected Context context;

  private long oldTimeStamp = 0L;

  public interface InputBufferNotAvailableListener {
    void inputBufferNotAvailable(int bufferIndex);
    void inputBufferAvailable(int bufferIndex);
    void codecFlushed(int bufferIndex);
  }

  public void start() {
    start(true);
  }

  public void restart() {
    start(false);
  }


  public abstract void start(boolean resetTs);

  protected abstract void stopImp();

  public void stop() {
    running = false;
    stopImp();
    try {
      codec.stop();
      codec.release();
      codec = null;
    } catch (IllegalStateException | NullPointerException e) {
      codec = null;
    }
    oldTimeStamp = 0L;
  }

  protected abstract MediaCodecInfo chooseEncoder(String mime);

  protected void getDataFromEncoder(Frame frame, InputBufferNotAvailableListener inputBufferListener, int type) throws IllegalStateException {
    if (isBufferMode) {
      int inBufferIndex = codec.dequeueInputBuffer(0);

      int retryCount = 500;

      while (inBufferIndex < 0 && retryCount >= 0) {
        codec.flush();
        inBufferIndex = codec.dequeueInputBuffer(0);
        if (inputBufferListener != null && (retryCount == 500 || retryCount == 250 || retryCount == 0)) {
          inputBufferListener.codecFlushed(inBufferIndex);
        }
        retryCount --;
        Log.e(TAG, "Flushing encoder");
      }

      if (inBufferIndex >= 0) {
        if (inputBufferListener != null) {
          inputBufferListener.inputBufferAvailable(inBufferIndex);
        }
        inputAvailable(codec, inBufferIndex, frame,type);
      } else {
        if (inputBufferListener != null) {
          inputBufferListener.inputBufferNotAvailable(inBufferIndex);
        }
        Log.i(TAG, "bufferIndex is less than zero: "+ inBufferIndex+" audio won't be available");
      }
    }
    for (; running; ) {
      int outBufferIndex = codec.dequeueOutputBuffer(bufferInfo, 0);

      if (outBufferIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
        MediaFormat mediaFormat = codec.getOutputFormat();
        formatChanged(codec, mediaFormat);
      } else if (outBufferIndex >= 0) {
        outputAvailable(codec, outBufferIndex, bufferInfo,type);
      } else {
        break;
      }
    }
  }

  protected abstract Frame getInputFrame() throws InterruptedException;

  private void processInput(@NonNull ByteBuffer byteBuffer, @NonNull MediaCodec mediaCodec,
      int inBufferIndex, Frame frame, int type) throws IllegalStateException {
    try {
      if (frame == null) frame = getInputFrame();
      byteBuffer.clear();
      byteBuffer.put(frame.getBuffer(), frame.getOffset(), frame.getSize());
      long pts = System.nanoTime() / 1000 - presentTimeUs;
//    Log.d(TAG, "processInput  pts: "+ pts + " Type " + type );

      if (frame.getSize() > 0 && inBufferIndex > -1) {
        mediaCodec.queueInputBuffer(inBufferIndex, 0, frame.getSize(), pts, 0);
      Log.d(TAG, "processInput  pts: "+ bufferInfo.presentationTimeUs + " Type " + type );
//        bufferInfo.presentationTimeUs = pts;
//        Log.d(TAG, "processInput after queue  pts: "+ pts + " Type " + type );
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  protected void fixTimeStamp(MediaCodec.BufferInfo info) {
    if (oldTimeStamp > info.presentationTimeUs) info.presentationTimeUs = oldTimeStamp;
    else oldTimeStamp = info.presentationTimeUs;
  }

  protected abstract void checkBuffer(@NonNull ByteBuffer byteBuffer,
      @NonNull MediaCodec.BufferInfo bufferInfo);

  protected abstract void sendBuffer(@NonNull ByteBuffer byteBuffer,
      @NonNull MediaCodec.BufferInfo bufferInfo);

  private void processOutput(@NonNull ByteBuffer byteBuffer, @NonNull MediaCodec mediaCodec,
      int outBufferIndex, @NonNull MediaCodec.BufferInfo bufferInfo, int type) throws IllegalStateException {
    checkBuffer(byteBuffer, bufferInfo);
    // check time stamp here if its the same.
    Log.d(TAG, "ProcessOutput   pts: "+ bufferInfo.presentationTimeUs + " Type "+ type);
    sendBuffer(byteBuffer, bufferInfo);
    mediaCodec.releaseOutputBuffer(outBufferIndex, false);
  }

  public void setForce(CodecUtil.Force force) {
    this.force = force;
  }

  public boolean isRunning() {
    return running;
  }

  @Override
  public void inputAvailable(@NonNull MediaCodec mediaCodec, int inBufferIndex, Frame frame,int type)
      throws IllegalStateException {
    ByteBuffer byteBuffer;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
      byteBuffer = mediaCodec.getInputBuffer(inBufferIndex);
    } else {
      byteBuffer = mediaCodec.getInputBuffers()[inBufferIndex];
    }
    processInput(byteBuffer, mediaCodec, inBufferIndex, frame,type);
  }

  @Override
  public void outputAvailable(@NonNull MediaCodec mediaCodec, int outBufferIndex,
      @NonNull MediaCodec.BufferInfo bufferInfo,int type) throws IllegalStateException {
    ByteBuffer byteBuffer;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
      byteBuffer = mediaCodec.getOutputBuffer(outBufferIndex);
    } else {
      byteBuffer = mediaCodec.getOutputBuffers()[outBufferIndex];
    }
    processOutput(byteBuffer, mediaCodec, outBufferIndex, bufferInfo, type);
  }
}
