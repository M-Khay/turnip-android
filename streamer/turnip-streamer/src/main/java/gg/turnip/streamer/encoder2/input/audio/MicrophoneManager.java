package gg.turnip.streamer.encoder2.input.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioPlaybackCaptureConfiguration;
import android.media.AudioRecord;
import android.media.AudioRecordingConfiguration;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;

import androidx.annotation.Nullable;

import com.example.turnip_audio.AudioSourceListener;
import com.example.turnip_audio.TurnipAudioApi;

import org.jetbrains.annotations.NotNull;

import gg.turnip.analytics.AnalyticsApiImpl;
import gg.turnip.crash_reporting.TurnipCrashReportingApi;
import gg.turnip.platform.TurnipPlatformApiImpl;
import gg.turnip.streamer.StreamManager;
import gg.turnip.streamer.gles.util.PCMUtil;
import gg.turnip.streamer.utils.Constants;
import gg.turnip.streamer.utils.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Queue;

import gg.turnip.streamer.encoder2.Frame;

import static android.media.MediaRecorder.AudioSource.CAMCORDER;
import static gg.turnip.streamer.utils.Constants.Analytics.MIC_RETRY_LIMITER_INITIATED;
import static gg.turnip.streamer.utils.Constants.Analytics.MIC_RETRY_LIMITER_LIMIT_REACHED;

/**
 * Created by pedro on 19/01/17.
 */

public class MicrophoneManager {
  FileOutputStream  micInputStream = null;
  File file;
  private final String TAG = "MicrophoneManager";
  private static final int BUFFER_SIZE = 4096;
  protected AudioRecord audioRecord;
  protected AudioRecord internalAudioRecord;
  private GetMicrophoneData getMicrophoneData;
  private ByteBuffer pcmBuffer = ByteBuffer.allocateDirect(BUFFER_SIZE);
  private ByteBuffer internalPcmBuffer = ByteBuffer.allocateDirect(BUFFER_SIZE);
  private byte[] pcmBufferMuted = new byte[BUFFER_SIZE];
  protected boolean running = false;
  protected boolean internalRunning = false;
  private boolean created = false;
  private Context context = null;
  private AudioManager.AudioRecordingCallback recordingCallback = null;

  //default parameters for microphone
  private int sampleRate = 48000; //hz
  private int audioFormat = AudioFormat.ENCODING_PCM_16BIT;
  private int channel = AudioFormat.CHANNEL_IN_STEREO;
  private int source = MediaRecorder.AudioSource.MIC;
  private boolean isStereo = false;
  private MediaProjection mediaProjection = null;

  private boolean echoCanceler = false;
  private boolean noiseSuppressor = false;

  private boolean muted = false;
  private AudioPostProcessEffect audioPostProcessEffect;
  private AudioPostProcessEffect internalAudioPostProcessEffect;
  HandlerThread handlerThread;
  HandlerThread internalHandlerThread;
  private CustomAudioEffect customAudioEffect = new NoAudioEffect();
  private int retry = 10;
  private boolean setToCamCorder = false;
  private double internalAudioFactor = 1.0;

  public int getInternalAudioPercentage() {
    return internalAudioPercentage;
  }

  private int internalAudioPercentage = 100;

  private boolean retryMicAccess = true;
  private boolean retryLimiterRunning = false;
  private Queue<byte[]> externalByteBuffer = null;
  private boolean isExternalAudioPresent = false;

  private long restartRecorderTimeStamp = 0;

//  private PCMDataFileWriter micFileWriter = new PCMDataFileWriter("turnip_mic_record");
//  private PCMDataFileWriter internalFileWriter = null;

  public MicrophoneManager(GetMicrophoneData getMicrophoneData, Context context) {
    this.getMicrophoneData = getMicrophoneData;
    this.context = context;
    registerExternalAudioListener();
  }

  private final AudioSourceListener externalAudioListener = new AudioSourceListener() {
    @Override
    public void onAudioBufferAdded(@NotNull Queue<byte[]> buffer) {
      externalByteBuffer = buffer;
      isExternalAudioPresent = true;
    }

    @Override
    public void onAudioBufferRemoved() {
      externalByteBuffer = null;
      isExternalAudioPresent = false;
    }
  };


  private void registerExternalAudioListener() {
    TurnipPlatformApiImpl.INSTANCE.getApp().getAPI(TurnipAudioApi.class).registerAudioSourceListener(externalAudioListener);
  }

  private void removeExternalAudioSourceListener() {
    TurnipPlatformApiImpl.INSTANCE.getApp().getAPI(TurnipAudioApi.class).removeAudioSourceListener(externalAudioListener);
  }

  public void setCustomAudioEffect(CustomAudioEffect customAudioEffect) {
    this.customAudioEffect = customAudioEffect;
  }

  /**
   * Create audio record
   */
  public void createMicrophone() {
    createMicrophone(sampleRate, true, false, false);
    Log.i(TAG, "Microphone created, " + sampleRate + "hz, Stereo");
  }

  /**
   * Create audio record with params and default audio source
   */
  public void createMicrophone(MediaProjection mediaProjection, int sampleRate, boolean isStereo, boolean echoCanceler,
                               boolean noiseSuppressor) {
    this.mediaProjection = mediaProjection;
    this.sampleRate = sampleRate;
    this.isStereo = isStereo;
    this.channel = isStereo ? AudioFormat.CHANNEL_IN_STEREO : AudioFormat.CHANNEL_IN_MONO;
    this.echoCanceler = echoCanceler;
    this.noiseSuppressor = noiseSuppressor;

    createInternalMicrophone(this.mediaProjection, this.sampleRate, this.isStereo);
    createMicrophone(source, this.sampleRate, this.echoCanceler, this.noiseSuppressor);
  }

  private void createInternalMicrophone(MediaProjection mediaProjection, int sampleRate, boolean isStereo) {
    //TODO: Check user preference, if selected and Android 10+ then record internal audio
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      try {
        createInternalMicrophone(new AudioPlaybackCaptureConfiguration.Builder(mediaProjection)
                .addMatchingUsage(AudioAttributes.USAGE_GAME)
                .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                .addMatchingUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .addMatchingUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING)
                .build(), sampleRate, isStereo);
      } catch (UnsupportedOperationException e) {
        e.printStackTrace();
        AnalyticsApiImpl.INSTANCE.track(context, Constants.Analytics.UNABLE_TO_INITIALIZE_INTERNAL_AUDIO);
        TurnipPlatformApiImpl.INSTANCE.getApp().getAPI(TurnipCrashReportingApi.class).logException(e);
      }
    }
  }

  /**
   * Create audio record with params and default audio source
   */
  public void createMicrophone(int sampleRate, boolean isStereo, boolean echoCanceler,
                               boolean noiseSuppressor) {
    createMicrophone(MediaRecorder.AudioSource.DEFAULT, sampleRate, echoCanceler, noiseSuppressor);
  }

  /**
   * Create audio record with params and selected audio source
   * @param audioSource - the recording source. See {@link MediaRecorder.AudioSource} for the recording source definitions.
   */
  public void createMicrophone(int audioSource, int sampleRate, boolean echoCanceler,
                               boolean noiseSuppressor) {
    this.sampleRate = sampleRate;
    audioRecord =
            new AudioRecord(audioSource, sampleRate, channel, audioFormat,
                    getPcmBufferSize());
    audioPostProcessEffect = new AudioPostProcessEffect(audioRecord.getAudioSessionId());
    if (echoCanceler) audioPostProcessEffect.enableEchoCanceler();
    if (noiseSuppressor) audioPostProcessEffect.enableNoiseSuppressor();
    audioPostProcessEffect.enableAutoGainControl();
    String chl = (channel == AudioFormat.CHANNEL_IN_STEREO) ? "Stereo" : "Mono";
    Log.i(TAG, "Microphone created, " + sampleRate + "hz, " + chl);
    created = true;
  }

  /**
   * Create audio record with params and AudioPlaybackCaptureConfig used for capturing internal audio
   * Notice that you should granted {@link android.Manifest.permission#RECORD_AUDIO} before calling this!
   *
   * @param config - AudioPlaybackCaptureConfiguration received from {@link android.media.projection.MediaProjection}
   *
   * @see AudioPlaybackCaptureConfiguration.Builder#Builder(MediaProjection)
   * @see "https://developer.android.com/guide/topics/media/playback-capture"
   * @see "https://medium.com/@debuggingisfun/android-10-audio-capture-77dd8e9070f9"
   */
  public void createInternalMicrophone(AudioPlaybackCaptureConfiguration config, int sampleRate, boolean isStereo) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      this.sampleRate = sampleRate;
      if (!isStereo) channel = AudioFormat.CHANNEL_IN_MONO;
      internalAudioRecord = new AudioRecord.Builder()
              .setAudioPlaybackCaptureConfig(config)
              .setAudioFormat(new AudioFormat.Builder()
                      .setEncoding(audioFormat)
                      .setSampleRate(sampleRate)
                      .setChannelMask(channel)
                      .build())
              .setBufferSizeInBytes(getPcmBufferSize())
              .build();

      internalAudioPostProcessEffect = new AudioPostProcessEffect(internalAudioRecord.getAudioSessionId());
      if (echoCanceler) internalAudioPostProcessEffect.enableEchoCanceler();
      if (noiseSuppressor) internalAudioPostProcessEffect.enableNoiseSuppressor();
      internalAudioPostProcessEffect.enableAutoGainControl();
      String chl = (isStereo) ? "Stereo" : "Mono";
      Log.i(TAG, "Internal microphone created, " + sampleRate + "hz, " + chl);
      created = true;
    } /*else createMicrophone(sampleRate, isStereo, false, false);*/
  }


  private boolean shouldRestartRecorder() {
    boolean shouldRestart = false;
    long currentTimeStamp = System.currentTimeMillis();
    if (restartRecorderTimeStamp == 0) {
      restartRecorderTimeStamp = currentTimeStamp;
      shouldRestart = true;
    } else if ((currentTimeStamp - restartRecorderTimeStamp) >= 1000) {
      restartRecorderTimeStamp = currentTimeStamp;
      shouldRestart = true;
    }
    return shouldRestart;
  }

  private void attachAudioRecordingCallback() {
//    AudioManager audioManager = (AudioManager)context.getSystemService(Context.AUDIO_SERVICE);
    if (audioRecord != null && Build.VERSION.SDK_INT >= 29) {
      recordingCallback = new AudioManager.AudioRecordingCallback() {
        @Override
        public void onRecordingConfigChanged(List<AudioRecordingConfiguration> configs) {
          super.onRecordingConfigChanged(configs);
          for (AudioRecordingConfiguration config : configs
          ) {
            if (config.isClientSilenced() && retryMicAccess && shouldRestartRecorder()) {
              retryLimiter();
              Log.e(TAG, "Silenced");
              restartRecorder(setToCamCorder ? CAMCORDER : source);
            }

            if (!retryMicAccess && config.isClientSilenced()) {
              retryMicAccess = true;
              retryLimiterRunning = false;
              Log.e(TAG, "Silenced but not retrying");
            }
            /*if (!config.isClientSilenced() && config.getAudioSource() == CAMCORDER && retry <= 0) {
              Log.e(TAG, "resetting Source to MIC");
              restartRecorder(source);
            }*/
            /*else {
              stopInternalRecording();
            }*/

          }
        }
      };
      audioRecord.registerAudioRecordingCallback(context.getMainExecutor(), recordingCallback);
    }
  }

  private void retryLimiter() {
    if (!retryLimiterRunning) {
      Log.d(TAG, "Setting up retry mic limiting");
      AnalyticsApiImpl.INSTANCE.track(context, MIC_RETRY_LIMITER_INITIATED);
      new Handler(context.getMainLooper()).postDelayed(new Runnable() {
        @Override
        public void run() {
          Log.d(TAG, "stopping up retry Mic");
          retryMicAccess = false;
          retryLimiterRunning = false;
          AnalyticsApiImpl.INSTANCE.track(context, MIC_RETRY_LIMITER_LIMIT_REACHED);
        }
      }, 40000);
      retryLimiterRunning = true;
    }
  }

  public void restartRecorder(int changedSource) {
    stop(false);
    createInternalMicrophone(this.mediaProjection, this.sampleRate, this.isStereo);
    createMicrophone(changedSource, sampleRate, echoCanceler, noiseSuppressor);
    start();
  }


  /**
   * Start record and get data
   */
  public synchronized void start() {
    init();
    initInternal();
//    startInternal();
    handlerThread = new HandlerThread(TAG);
    handlerThread.start();
    Handler handler = new Handler(handlerThread.getLooper());

    if (Build.VERSION.SDK_INT >= 29 && shouldRestartRecorder()) {
      AudioRecordingConfiguration config = audioRecord.getActiveRecordingConfiguration();
      if (config != null && config.isClientSilenced() && !muted) {
        Log.e(TAG, "Setting Source to CAMCORDER");
        setToCamCorder = true;
        restartRecorder(CAMCORDER);
      }
    }

    file= new File(StreamManager.getMIC_AUDIO_FILE_PATH());
    try {
      file.createNewFile();
    } catch (IOException e) {
      e.printStackTrace();
    }
    try {
      micInputStream = new FileOutputStream(file);
    } catch (FileNotFoundException e) {
      e.printStackTrace();
    }

    handler.post(new Runnable() {
      @Override
      public void run() {
        //roomPCM = new ExternalPCMFile(context.getApplicationContext(),"roomData.pcm");
        // KUSH
        // this is where you write the code to post data back to you screen recorder thread.

        while (running) {
          // if audio rooms joined
          if (!muted && isExternalAudioPresent && (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q)) {
            Frame extBufferData = readExternal();
            // if data is not null proceed, otherwise let default flow work
            if (extBufferData != null) {
              if (internalRunning && internalAudioFactor > 0) {
                Frame internal = readInternal();
                byte[] mixedBuff = PCMUtil.mixBuffers(extBufferData.getBuffer(), internal.getBuffer(), internalAudioFactor);

                try {
                  micInputStream.write(mixedBuff,0, mixedBuff.length);
                } catch (IOException e) {
                  e.printStackTrace();
                }
                getMicrophoneData.inputPCMData(new Frame(mixedBuff, Math.min(extBufferData.getOffset(), internal.getOffset()), Math.max(extBufferData.getSize(), internal.getSize())));
                Log.d(TAG, "Frames mixed mic: " + extBufferData.getSize() + " " + extBufferData.getOffset() + " 2 " + internal.getSize() + "  " + internal.getOffset());
              } else {
                getMicrophoneData.inputPCMData(extBufferData);
              }
            }

            //default flow without audio rooms
          } else {
            Frame frame = read();
            if (internalRunning && internalAudioFactor > 0 && !muted) {
              Frame internal = readInternal();
              byte[] mixedBuff = PCMUtil.mixBuffers(frame.getBuffer(), internal.getBuffer(), internalAudioFactor);
              getMicrophoneData.inputPCMData(new Frame(mixedBuff, Math.min(frame.getOffset(), internal.getOffset()), Math.max(frame.getSize(), internal.getSize())));
              Log.d(TAG, "Frames mixed mic: " + frame.getSize() + " " + frame.getOffset() + " 2 " + internal.getSize() + "  " + internal.getOffset());
            } else if (internalRunning && muted && internalAudioFactor > 0) {
              Frame internal = readInternal();
              getMicrophoneData.inputPCMData(new Frame(PCMUtil.downscalePCM(internal.getBuffer(), internalAudioFactor), internal.getOffset(), internal.getSize()));
              Log.d(TAG, "Frames internal mic: " + internal.getSize() + "  " + internal.getOffset());
            } else {
              getMicrophoneData.inputPCMData(frame);
              Log.d(TAG, " frame data : " + frame.getSize() + " " + frame.getOffset());
            }
          }
        }
      }
    });
  }

  private boolean isEmptyBuffer(byte[] buffer){
    boolean empty = true;
    for (int i = 0; i< buffer.length; i++) {
      if (buffer[i] > 0) {
        empty = false;
        break;
      }
    }
    return empty;
  }

  private void init() {
    if (audioRecord != null) {
//      attachAudioRecordingCallback();
      try {
        audioRecord.startRecording();
        if (audioRecord.getState() != AudioRecord.STATE_INITIALIZED) {
          Log.i(TAG, "Mic recording didn't started");
          initInternal();
//        startInternal();
        }

      } catch (IllegalStateException e) {
        e.printStackTrace();
        audioRecord.release();
        audioRecord = null;
      }
      running = true;
      Log.i(TAG, "Microphone started");
    } else {
      Log.e(TAG, "Error starting, microphone was stopped or not created, "
          + "use createMicrophone() before start()");
    }
  }

  /**
   * Start record and get data
   */
  public synchronized void startInternal() {
    initInternal();
    internalHandlerThread = new HandlerThread("internal"+TAG);
    internalHandlerThread.start();
    Handler handler = new Handler(internalHandlerThread.getLooper());
    handler.post(new Runnable() {
      @Override
      public void run() {
        while (internalRunning) {
          Frame frame = readInternal();
          if (frame != null) {
            getMicrophoneData.inputPCMData(frame);
          } else {
            internalRunning = false;
          }
        }
      }
    });
  }

  private void initInternal() {
    if (internalAudioRecord != null) {
      internalAudioRecord.startRecording();
      internalRunning = true;
      Log.i(TAG, "Internal Microphone started");
    } else {
      Log.e(TAG, "Error starting, internal microphone was stopped or not created, "
              + "use createMicrophone() before start()");
    }
  }

  public void mute() {
    muted = true;
  }

  public void unMute() {
    muted = false;
  }

  public boolean isMuted() {
    return muted;
  }

  /**
   * @return Object with size and PCM buffer data
   */
  private Frame read() {
    pcmBuffer.rewind();
    int size = 0;
    if (audioRecord != null) {
      size = audioRecord.read(pcmBuffer, pcmBuffer.remaining());
    }
    if (size <= 0) {
      return new Frame(pcmBufferMuted, 0, BUFFER_SIZE);
    }
    return new Frame(muted ? pcmBufferMuted : customAudioEffect.process(pcmBuffer.array()),
        muted ? 0 : pcmBuffer.arrayOffset(), size);
  }

  /**
   * @return Object with size and PCM buffer data
   */
  private Frame readInternal() {
    internalPcmBuffer.rewind();
    int size = internalAudioRecord != null ? internalAudioRecord.read(internalPcmBuffer, internalPcmBuffer.remaining()) : 0 ;
    if (size <= 0) {
      return new Frame(pcmBufferMuted, 0, BUFFER_SIZE);
    }

   /* if (internalFileWriter == null) {
      internalFileWriter = new PCMDataFileWriter("turnip_internal_record", this.context.getApplicationContext().getExternalFilesDir(Environment.DIRECTORY_MUSIC).getAbsolutePath());
    }
    internalFileWriter.write(internalPcmBuffer.array());*/
    return new Frame(customAudioEffect.process(internalPcmBuffer.array()),internalPcmBuffer.arrayOffset(), size);
  }

  @Nullable
  private Frame readExternal() {
    byte[] extBufferData = null;
    try {
      Log.d(TAG, "onRecordFrame: Queue size" + externalByteBuffer.size());
      extBufferData = externalByteBuffer.poll();
      if (extBufferData != null ) {
        return new Frame(customAudioEffect.process(extBufferData),0,extBufferData.length);
      }
    } catch (Exception e) {
      Log.e(TAG,"onRecordFrame: Exception",e);
    }
    return null;
  }

  private synchronized void stopInternalRecording() {
    Log.d(TAG, "stopping internal recording");
//    internalFileWriter.close();
    if (internalHandlerThread != null) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
        internalHandlerThread.quitSafely();
      } else {
        internalHandlerThread.quit();
      }

    }

    if (internalAudioRecord != null) {
      internalAudioRecord.setRecordPositionUpdateListener(null);
      internalAudioRecord.stop();
      internalAudioRecord.release();
      internalAudioRecord = null;
    }

  }

  /**
   * Stop and release microphone
   */
  public synchronized void stop(boolean stopStream) {
    if (stopStream) {
      retry = 10;
      setToCamCorder = false;
    }


    running = false;
    internalRunning = false;
    created = false;


    if (handlerThread != null) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
        handlerThread.quitSafely();
      } else {
        handlerThread.quit();
      }
    }

    if (audioRecord != null) {
      audioRecord.setRecordPositionUpdateListener(null);
      if (recordingCallback != null && Build.VERSION.SDK_INT >= 29) {
        audioRecord.unregisterAudioRecordingCallback(recordingCallback);
        recordingCallback = null;
      }
      audioRecord.stop();
      audioRecord.release();
      audioRecord = null;
    }

    stopInternalRecording();

    if (audioPostProcessEffect != null) {
      audioPostProcessEffect.releaseEchoCanceler();
      audioPostProcessEffect.releaseNoiseSuppressor();
      audioPostProcessEffect.releaseAutoGainControl();
    }

    removeExternalAudioSourceListener();

    try {
      micInputStream.close();


    } catch (IOException e) {
      e.printStackTrace();
    }

    Log.i(TAG, "Microphone stopped");
  }

  /**
   * Get PCM buffer size
   */
  private int getPcmBufferSize() {
    int pcmBufSize =
        AudioRecord.getMinBufferSize(sampleRate, channel, AudioFormat.ENCODING_PCM_16BIT);
    return pcmBufSize * 5;
  }

  public int getMaxInputSize() {
    return BUFFER_SIZE;
  }

  public int getSampleRate() {
    return sampleRate;
  }

  public void setSampleRate(int sampleRate) {
    this.sampleRate = sampleRate;
  }

  public int getAudioFormat() {
    return audioFormat;
  }

  public int getChannel() {
    return channel;
  }

  public boolean isRunning() {
    return running;
  }

  public boolean isCreated() {
    return created;
  }

  public void setInternalAudioPercentage(int percentage) {
    internalAudioPercentage = percentage;
    internalAudioFactor = ((double)percentage)/100;
  }
}
