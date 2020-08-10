package gg.turnip.streamer.gles;

import android.content.Context;
import android.graphics.PointF;
import android.graphics.SurfaceTexture;
import android.opengl.GLES11Ext;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.os.Build;
import gg.turnip.streamer.utils.Log;
import android.view.Surface;

import androidx.annotation.RequiresApi;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import gg.turnip.streamer.gles.render.BaseObjectFilterRender;
import gg.turnip.streamer.gles.util.CameraSprite;
import gg.turnip.streamer.gles.util.Sprite;
import gg.turnip.streamer.gles.util.gl.GlUtil;
import gg.turnip.streamer.gles.util.gl.TranslateTo;
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBarBitmapPool;

/**
 * Created by pedro on 18/07/18.
 */

@RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
public class SurfaceFilterRender extends BaseObjectFilterRender {

    public interface SurfaceReadyCallback {
        void surfaceReady(SurfaceFilterRender surfaceFilterRender);
    }

    //rotation matrix
    private final float[] squareVertexDataFilter = {
            // X, Y, Z, U, V
            -1f, -1f, 0f, 0f, 0f, //bottom left
            1f, -1f, 0f, 1f, 0f, //bottom right
            -1f, 1f, 0f, 0f, 1f, //top left
            1f, 1f, 0f, 1f, 1f, //top right
    };

    private int program = -1;
    private int aPositionHandle = -1;
    private int aTextureHandle = -1;
    private int uMVPMatrixHandle = -1;
    private int uSTMatrixHandle = -1;
    private int uSamplerHandle = -1;
    private int uSamplerSurfaceHandle = -1;
    private int aTextureObjectHandle = -1;
    private int uAlphaHandle = -1;
    private int uAngleHandle = -1;
    private int uFlipXHandle = -1;
    private int uFlipYHandle = -1;
    private int uAspectHandle = -1;

    private int[] surfaceId = new int[]{-1};
    private CameraSprite sprite;
    private FloatBuffer squareVertexSurface;
    private SurfaceTexture surfaceTexture;
    private Surface surface;
    private float alpha = 1f;
    private SurfaceReadyCallback surfaceReadyCallback;

    private float angle = 0.0f;
    private float flipX = 0.0f;
    private float flipY = 0.0f;
    private float aspectRatio = 16/9;

    public SurfaceFilterRender() {
        this(null);
    }

    public SurfaceFilterRender(SurfaceReadyCallback surfaceReadyCallback) {
        this.surfaceReadyCallback = surfaceReadyCallback;
        squareVertex = ByteBuffer.allocateDirect(squareVertexDataFilter.length * FLOAT_SIZE_BYTES)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        squareVertex.put(squareVertexDataFilter).position(0);
        sprite = new CameraSprite();
        float[] vertices = sprite.getTransformedVertices();
        squareVertexSurface = ByteBuffer.allocateDirect(vertices.length * FLOAT_SIZE_BYTES)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        squareVertexSurface.put(vertices).position(0);
        sprite.getTransformedVertices();

        Matrix.setIdentityM(MVPMatrix, 0);
        Matrix.setIdentityM(STMatrix, 0);
    }

    @Override
    protected void initGlFilter(Context context) {
        String vertexShader = "attribute vec4 aPosition;\n" +
                "attribute vec4 aTextureCoord;\n" +
                "attribute vec4 aTextureObjectCoord;\n" +
                "uniform mat4 uMVPMatrix;\n" +
                "uniform mat4 uSTMatrix;\n" +
                "varying vec2 vTextureCoord;\n" +
                "varying vec2 vTextureObjectCoord;\n" +
                "void main() {\n" +
                "  gl_Position = uMVPMatrix * aPosition;\n" +
                "  vTextureCoord = (uSTMatrix * aTextureCoord).xy;\n" +
                "  vTextureObjectCoord = (uSTMatrix * aTextureObjectCoord).xy;\n" +
                "}";
        String fragmentShader = "#extension GL_OES_EGL_image_external : require\n" +
                "precision mediump float;\n" +
                "\n" +
                "uniform samplerExternalOES uSamplerSurface;\n" +
                "uniform sampler2D uSampler;\n" +
                "uniform float uAlpha;\n" +
                "uniform float uAngle;\n" +
                "uniform float uFlipX;\n" +
                "uniform float uFlipY;\n" +
                "uniform float uAspect;\n" +
                "const vec2 HALF = vec2(0.5);\n" +
                "\n" +
                "varying vec2 vTextureCoord;\n" +
                "varying vec2 vTextureObjectCoord;\n" +
                "\n" +
                "void main() {\n" +
                "  float sinFactor = sin(uAngle);\n" +
                "  float cosFactor = cos(uAngle);\n" +
                "  vec2 tc = vTextureObjectCoord;\n" +
                "  tc -= HALF.xy;\n" +
                "  tc.x *= uAspect;\n" +
                "  tc.y *= uAspect;\n" +
                "  tc *= mat2(cosFactor, sinFactor, -sinFactor, cosFactor);\n" +
                "  tc.x *= 1.0/uAspect;\n" +
                "  tc.y *= 1.0/uAspect;\n" +
                "  tc += HALF.xy;\n" +
                "  float x = abs(uFlipX - tc.x);\n" +
                "  float y = abs(uFlipY - tc.y);\n" +
                "  tc = vec2(x, y);\n" +
                "  vec4 color = texture2D(uSampler, vTextureCoord);\n" +
                "  vec4 surfaceColor = texture2D(uSamplerSurface, tc);\n" +
                "  if (vTextureObjectCoord.x < 0.0 || vTextureObjectCoord.x > 1.0 ||\n" +
                "  vTextureObjectCoord.y < 0.0 || vTextureObjectCoord.y > 1.0) {\n" +
                "    gl_FragColor = color;\n" +
                "  } else {\n" +
                "    gl_FragColor = mix(color, surfaceColor, surfaceColor.a * uAlpha);\n" +
                "  }\n" +
                "}";

        program = GlUtil.createProgram(vertexShader, fragmentShader);
        aPositionHandle = GLES20.glGetAttribLocation(program, "aPosition");
        aTextureHandle = GLES20.glGetAttribLocation(program, "aTextureCoord");
        aTextureObjectHandle = GLES20.glGetAttribLocation(program, "aTextureObjectCoord");
        uMVPMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix");
        uSTMatrixHandle = GLES20.glGetUniformLocation(program, "uSTMatrix");
        uSamplerHandle = GLES20.glGetUniformLocation(program, "uSampler");
        uSamplerSurfaceHandle = GLES20.glGetUniformLocation(program, "uSamplerSurface");
        uAlphaHandle = GLES20.glGetUniformLocation(program, "uAlpha");
        uAngleHandle = GLES20.glGetUniformLocation(program, "uAngle");
        uFlipXHandle = GLES20.glGetUniformLocation(program, "uFlipX");
        uFlipYHandle = GLES20.glGetUniformLocation(program, "uFlipY");
        uAspectHandle = GLES20.glGetUniformLocation(program, "uAspect");

        GlUtil.createExternalTextures(1, surfaceId, 0);
        surfaceTexture = new SurfaceTexture(surfaceId[0]);
        surfaceTexture.setDefaultBufferSize(getWidth(), getHeight());
        surface = new Surface(surfaceTexture);
        if (surfaceReadyCallback != null) surfaceReadyCallback.surfaceReady(this);
    }

    @Override
    protected void drawFilter() {
        surfaceTexture.updateTexImage();

        GLES20.glUseProgram(program);

        squareVertex.position(SQUARE_VERTEX_DATA_POS_OFFSET);
        GLES20.glVertexAttribPointer(aPositionHandle, 3, GLES20.GL_FLOAT, false,
                SQUARE_VERTEX_DATA_STRIDE_BYTES, squareVertex);
        GLES20.glEnableVertexAttribArray(aPositionHandle);

        squareVertex.position(SQUARE_VERTEX_DATA_UV_OFFSET);
        GLES20.glVertexAttribPointer(aTextureHandle, 2, GLES20.GL_FLOAT, false,
                SQUARE_VERTEX_DATA_STRIDE_BYTES, squareVertex);
        GLES20.glEnableVertexAttribArray(aTextureHandle);

        squareVertexSurface.position(SQUARE_VERTEX_DATA_POS_OFFSET);
        GLES20.glVertexAttribPointer(aTextureObjectHandle, 2, GLES20.GL_FLOAT, false,
                2 * FLOAT_SIZE_BYTES, squareVertexSurface);
        GLES20.glEnableVertexAttribArray(aTextureObjectHandle);

        GLES20.glUniformMatrix4fv(uMVPMatrixHandle, 1, false, MVPMatrix, 0);
        GLES20.glUniformMatrix4fv(uSTMatrixHandle, 1, false, STMatrix, 0);

        GLES20.glUniform1i(uSamplerHandle, 4);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE4);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, previousTexId);
        //Surface
        GLES20.glUniform1i(uSamplerSurfaceHandle, 5);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE5);
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, surfaceId[0]);
 /*       GLES20.glUniform1i(uSamplerSurfaceHandle, 5);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, surfaceId[0]);*/
        //draw
       // GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);

       /// GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        //Set alpha. 0f if no image loaded.
        GLES20.glUniform1f(uAlphaHandle, 1f);
        GLES20.glUniform1f(uAngleHandle, angle);
        GLES20.glUniform1f(uFlipXHandle, flipX);
        GLES20.glUniform1f(uFlipYHandle, flipY);
        GLES20.glUniform1f(uAspectHandle, aspectRatio);
    }

    @Override
    public void release() {
        if (surfaceId != null) GLES20.glDeleteTextures(1, surfaceId, 0);
        surfaceId = new int[]{-1};
        surfaceTexture.release();
        surface.release();
    }

    public SurfaceTexture getSurfaceTexture() {
        return surfaceTexture;
    }

    public void orientationChanges(int angle) {
        float width = getWidth();
        float height = getHeight();

        Log.d("Orientation", angle+"");

        switch (angle) {
            case 0:
            case 180:
                this.angle = -1.58f;
                flipY = 1.0f;
                flipX = 0.0f;
                height = getHeight();
                width = getWidth();
                aspectRatio = width / height;
                setScale(16.54f, 50.54f);
                break;
            case 90: this.angle = 0.0f;
                flipY = 0.0f;
                flipX = 1.0f;
                height = getHeight();
                width = getWidth();
                if (width > 0 && height > 0) {
                    aspectRatio = width / height;
                }
                setScale(29.41f, 28.5f);
                break;

            case 270: this.angle = -3.06f;
                flipY = 0.0f;
                flipX = 1.0f;
                height = getHeight();
                width = getWidth();
                if (width > 0 && height > 0) {
                    aspectRatio = width / height;
                }
                setScale(29.41f, 28.5f);
                break;
        }
        setPosition(InfoBarBitmapPool.bitmap != null ? TranslateTo.BOTTOM_LEFT_WITH_INFO_BAR : TranslateTo.BOTTOM_LEFT);
//        Log.d("Surface_Camera", "width: "+width+ "   height: "+height);
//        if (width > 0 && height > 0) {
//            aspectRatio = 1.0f;// width / height; //4608/2304; //width / height;
//        }
    }

    public Surface getSurface() {
        return surface;
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public void setScale(float scaleX, float scaleY) {
        sprite.scale(scaleX, scaleY);
        squareVertexSurface.put(sprite.getTransformedVertices()).position(0);
    }

    public void setPosition(float x, float y) {
        sprite.translate(x, y);
        squareVertexSurface.put(sprite.getTransformedVertices()).position(0);
    }

    public void setPosition(TranslateTo positionTo) {
        sprite.translate(positionTo);
        squareVertexSurface.put(sprite.getTransformedVertices()).position(0);
    }

    public PointF getScale() {
        return sprite.getScale();
    }

    public PointF getPosition() {
        return sprite.getTranslation();
    }
}
