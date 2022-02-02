package gg.turnip.streamer.encoder2.audio;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;

import gg.turnip.analytics.AnalyticsApi;
import gg.turnip.analytics.AnalyticsApiImpl;
import gg.turnip.crash_reporting.TurnipCrashReportingApi;
import gg.turnip.platform.TurnipPlatformApiImpl;
import gg.turnip.streamer.encoder2.audio.exception.AudioEncoderInitializationException;
import gg.turnip.streamer.utils.Constants;
import gg.turnip.streamer.utils.Log;
import androidx.annotation.NonNull;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import gg.turnip.streamer.encoder2.BaseEncoder;
import gg.turnip.streamer.encoder2.Frame;
import gg.turnip.streamer.encoder2.input.audio.GetMicrophoneData;
import gg.turnip.streamer.encoder2.utils.CodecUtil;

import static gg.turnip.streamer.utils.Constants.Analytics.AUDIO_INPUT_BUFFER_AVAILABLE_AGAIN;
import static gg.turnip.streamer.utils.Constants.Analytics.AUDIO_INPUT_BUFFER_NOT_AVAILABLE;
import static gg.turnip.streamer.utils.Constants.Analytics.AUDIO_INPUT_BUFFER_NOT_AVAILABLE_FLUSH;
import static gg.turnip.streamer.utils.Constants.Analytics.MIC_RETRY_LIMITER_INITIATED;

/**
 * Created by pedro on 19/01/17.
 *
 * Encode PCM audio data to ACC and return in a callback
 */

public class AudioEncoder extends BaseEncoder implements GetMicrophoneData, BaseEncoder.InputBufferNotAvailableListener {

  private static final String TAG = "AudioEncoder";

  private GetAacData getAacData;
  private int bitRate = 64 * 1024;  //in kbps
  private int sampleRate = 32000; //in hz
  private boolean isStereo = true;
  private TurnipCrashReportingApi reportingApi = TurnipPlatformApiImpl.INSTANCE.getApp().getAPI(TurnipCrashReportingApi.class);

  public AudioEncoder(GetAacData getAacData, Context context) {
    this.getAacData = getAacData;
    this.context = context;
  }

  /**
   * Prepare encoder with custom parameters
   */
  public boolean prepareAudioEncoder(int bitRate, int sampleRate, boolean isStereo,
      int maxInputSize) {
    this.sampleRate = sampleRate;
    isBufferMode = true;
    try {
      List<MediaCodecInfo> encoders = new ArrayList<>();
      if (force == CodecUtil.Force.HARDWARE) {
        encoders = CodecUtil.getAllHardwareEncoders(CodecUtil.AAC_MIME);
      } else if (force == CodecUtil.Force.SOFTWARE) {
        encoders = CodecUtil.getAllSoftwareEncoders(CodecUtil.AAC_MIME);
      }

      if (force == CodecUtil.Force.FIRST_COMPATIBLE_FOUND) {
        MediaCodecInfo encoder = chooseEncoder(CodecUtil.AAC_MIME);
        if (encoder != null) {
          codec = MediaCodec.createByCodecName(encoder.getName());
        } else {
          String msg = "Valid encoder not found";
          Log.e(TAG, msg);
          reportingApi.logException(new AudioEncoderInitializationException(msg));
          return false;
        }
      } else {
        if (encoders.isEmpty()) {
          String msg = "Valid encoder not found";
          Log.e(TAG, msg);
          reportingApi.logException(new AudioEncoderInitializationException(msg));
          return false;
        } else {
          codec = MediaCodec.createByCodecName(encoders.get(0).getName());
        }
      }

      int channelCount = (isStereo) ? 2 : 1;
      MediaFormat audioFormat =
          MediaFormat.createAudioFormat(CodecUtil.AAC_MIME, sampleRate, channelCount);
      audioFormat.setInteger(MediaFormat.KEY_BIT_RATE, bitRate);
      audioFormat.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, maxInputSize);
      audioFormat.setInteger(MediaFormat.KEY_AAC_PROFILE,
          MediaCodecInfo.CodecProfileLevel.AACObjectLC);
      codec.configure(audioFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
      running = false;
      Log.i(TAG, "prepared");
      return true;
    } catch (IOException | IllegalStateException e) {
      Log.e(TAG, "Create AudioEncoder failed.", e);
      reportingApi.logException(new AudioEncoderInitializationException(e));
      return false;
    }
  }

  /**
   * Prepare encoder with default parameters
   */
  public boolean prepareAudioEncoder() {
    return prepareAudioEncoder(bitRate, sampleRate, isStereo, 0);
  }

  @Override
  public void start(boolean resetTs) {
    if(resetTs) {
      presentTimeUs = System.nanoTime() / 1000;
    }
    codec.start();
    AnalyticsApiImpl.INSTANCE.track(context, Constants.Analytics.AUDIO_ENCODER_START);
    running = true;
    Log.i(TAG, "started");
  }

  @Override
  protected void stopImp() {
    unAvailableInputBufferReportingTime = 0;
    Log.i(TAG, "stopped");
  }

  @Override
  protected Frame getInputFrame() throws InterruptedException {
    return null;
  }

  @Override
  protected void checkBuffer(@NonNull ByteBuffer byteBuffer,
      @NonNull MediaCodec.BufferInfo bufferInfo) {
    fixTimeStamp(bufferInfo);
  }

  @Override
  protected void sendBuffer(@NonNull ByteBuffer byteBuffer,
      @NonNull MediaCodec.BufferInfo bufferInfo) {
    getAacData.getAacData(byteBuffer, bufferInfo);
  }

  @Override
  public void inputBufferAvailable(int bufferIndex) {
    if (inputBufferUnavailable) {
      inputBufferUnavailable = false;
      AnalyticsApiImpl.INSTANCE.track(context, AUDIO_INPUT_BUFFER_AVAILABLE_AGAIN);
    }
  }

  @Override
  public void codecFlushed(int bufferIndex) {
    AnalyticsApiImpl.INSTANCE.track(context, AUDIO_INPUT_BUFFER_NOT_AVAILABLE_FLUSH);
  }

  @Override
  public void inputBufferNotAvailable(int bufferIndex) {
    long fiveMinutes = 5 * 60 * 1000;
    TurnipCrashReportingApi reportingApi = TurnipPlatformApiImpl.INSTANCE.getApp().getAPI(TurnipCrashReportingApi.class);
    long currentTime = System.currentTimeMillis();

    if (!inputBufferUnavailable) { // once input buffer was available again then don't wait for 5 mins diff, treat it as fresh case
      unAvailableInputBufferReportingTime = 0;
    }

    if ((unAvailableInputBufferReportingTime == 0 || currentTime - unAvailableInputBufferReportingTime > fiveMinutes)) {
      inputBufferUnavailable = true;
      AnalyticsApiImpl.INSTANCE.track(context, AUDIO_INPUT_BUFFER_NOT_AVAILABLE);
      unAvailableInputBufferReportingTime = currentTime;

      if (reportingApi != null) {
        reportingApi.logException(new RuntimeException("Audio Input buffer not available. BufferIndex: " + bufferIndex));
      }
    }
  }

  /**
   * Set custom PCM data.
   * Use it after prepareAudioEncoder(int sampleRate, int channel).
   * Used too with microphone.
   *
   */
  @Override
  public void inputPCMData(Frame frame) {
    if (running) {
      try {
        getDataFromEncoder(frame, this,0);
      } catch (MediaCodec.CodecException e) {
        // more details about exception https://developer.android.com/reference/android/media/MediaCodec#error-handling
        Log.i(TAG, "Encoding error", e);
        codec.reset();
        prepareAudioEncoder();
        // when restarting the {presentTimeUs} should not be reset, otherwise audio/video sync issues will occur.
        restart();
        AnalyticsApiImpl.INSTANCE.track(context, Constants.Analytics.MEDIA_CODEC_EXCEPTION + "| isRecoverable: " + e.isRecoverable() + " | isTransient: " + e.isTransient());
        TurnipCrashReportingApi reportingApi = TurnipPlatformApiImpl.INSTANCE.getApp().getAPI(TurnipCrashReportingApi.class);
        if (reportingApi != null) {
          reportingApi.logException(e);
          Log.e(TAG, "MediaCodec.CodecException Error isRecoverable"+ e.isRecoverable());
          Log.e(TAG, "MediaCodec.CodecException Error isTransient"+ e.isTransient());
        }
      } catch (IllegalStateException e) {
        Log.i(TAG, "Encoding error", e);
        codec.reset();
        prepareAudioEncoder();
        TurnipPlatformApiImpl.INSTANCE.getApp().getAPI(AnalyticsApi.class).track(context, Constants.Analytics.CODEC_ILLEGAL_STATE_EXCEPTION);
        TurnipCrashReportingApi reportingApi = TurnipPlatformApiImpl.INSTANCE.getApp().getAPI(TurnipCrashReportingApi.class);
        if (reportingApi != null) {
          reportingApi.logException(e);
        }
      }

    } else {
      Log.i(TAG, "frame discarded");
    }
  }

  @Override
  protected MediaCodecInfo chooseEncoder(String mime) {
    List<MediaCodecInfo> mediaCodecInfoList = CodecUtil.getAllEncoders(mime);
    for (MediaCodecInfo mediaCodecInfo : mediaCodecInfoList) {
      String name = mediaCodecInfo.getName().toLowerCase();
      if (!name.contains("omx.google")) return mediaCodecInfo;
    }
    if (mediaCodecInfoList.size() > 0) {
      return mediaCodecInfoList.get(0);
    } else {
      return null;
    }
  }

  public void setSampleRate(int sampleRate) {
    this.sampleRate = sampleRate;
  }

  @Override
  public void formatChanged(@NonNull MediaCodec mediaCodec, @NonNull MediaFormat mediaFormat) {
    getAacData.onAudioFormat(mediaFormat);
  }
}
