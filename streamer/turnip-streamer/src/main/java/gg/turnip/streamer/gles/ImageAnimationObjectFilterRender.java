package gg.turnip.streamer.gles;

import android.graphics.Bitmap;
import android.opengl.GLES20;
import android.os.Build;

import androidx.annotation.RequiresApi;

import gg.turnip.streamer.gles.render.BaseObjectFilterRender;
import gg.turnip.streamer.gles.util.gl.ImageStreamObject;

/**
 * Created by pedro on 27/07/18.
 */

@RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
public class ImageAnimationObjectFilterRender extends BaseObjectFilterRender {
  private long startTime = 0;
  private ImageAnimationObjectFilterRenderListener listener;

  public ImageAnimationObjectFilterRender(ImageAnimationObjectFilterRenderListener listener) {
    super();
    this.listener = listener;
    this.alpha = 0f;
    streamObject = new ImageStreamObject();
  }

  public interface ImageAnimationObjectFilterRenderListener {
    void animationStarted();
    void animationCompleted();
  }

  public void resetAnimationTimer() {
    this.startTime = 0;
  }

  @Override
  protected void drawFilter() {
    super.drawFilter();
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, streamObjectTextureId[0]);
    //Set alpha. 0f if no image loaded.
//    GLES20.glUniform1f(uAlphaHandle, streamObjectTextureId[0] == -1 ? 0f : alpha);

    GLES20.glUniform1f(uAlphaHandle, getAlphaValue(System.currentTimeMillis()));

    if (startTime == 0) {
      startTime = System.currentTimeMillis();
    }
  }

  private float getAlphaValue(long time) {
    int animationTimeInMS = 500;
    int singleChange = animationTimeInMS/10;

    long diff = time - startTime;
    long reverseStartTime = startTime + animationTimeInMS + 5000;
    long reverseDiff = time - reverseStartTime;

    if (diff >= 0 && diff <= singleChange) {
      alpha = 0.1f;
      listener.animationStarted();
    }
    else if (diff > singleChange && diff <= singleChange*2) alpha = 0.2f;
    else if (diff > singleChange*2 && diff <= singleChange*3) alpha = 0.3f;
    else if (diff > singleChange*3 && diff <= singleChange*4) alpha = 0.4f;
    else if (diff > singleChange*4 && diff <= singleChange*5) alpha = 0.5f;
    else if (diff > singleChange*5 && diff <= singleChange*6) alpha = 0.6f;
    else if (diff > singleChange*6 && diff <= singleChange*7) alpha = 0.7f;
    else if (diff > singleChange*7 && diff <= singleChange*8) alpha = 0.8f;
    else if (diff > singleChange*8 && diff <= singleChange*9) alpha = 0.9f;
    else if (diff > singleChange*9 && diff <= singleChange*10) alpha = 1.0f;

    if (reverseDiff >= 0 && reverseDiff <= singleChange) alpha = 0.9f;
    else if (reverseDiff > singleChange && reverseDiff <= singleChange*2) alpha = 0.8f;
    else if (reverseDiff > singleChange*2 && reverseDiff <= singleChange*3) alpha = 0.7f;
    else if (reverseDiff > singleChange*3 && reverseDiff <= singleChange*4) alpha = 0.6f;
    else if (reverseDiff > singleChange*4 && reverseDiff <= singleChange*5) alpha = 0.5f;
    else if (reverseDiff > singleChange*5 && reverseDiff <= singleChange*6) alpha = 0.4f;
    else if (reverseDiff > singleChange*6 && reverseDiff <= singleChange*7) alpha = 0.3f;
    else if (reverseDiff > singleChange*7 && reverseDiff <= singleChange*8) alpha = 0.2f;
    else if (reverseDiff > singleChange*8 && reverseDiff <= singleChange*9) alpha = 0.1f;
    else if (reverseDiff > singleChange * 9 && reverseDiff <= singleChange * 10) {
      alpha = 0.0f;
      listener.animationCompleted();
    }

    return alpha;
  }

  @Override
  public void release() {
    super.release();
    listener.animationCompleted();
  }

  public void setImage(Bitmap bitmap) {
    ((ImageStreamObject) streamObject).load(bitmap);
    shouldLoad = true;
  }
}
