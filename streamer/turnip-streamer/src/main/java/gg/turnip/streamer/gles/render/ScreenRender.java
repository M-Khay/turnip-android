package gg.turnip.streamer.gles.render;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.os.Build;

import androidx.annotation.RequiresApi;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import gg.turnip.streamer.encoder2.utils.gl.GlUtil;
import gg.turnip.streamer.encoder2.utils.gl.SizeCalculator;
import gg.turnip.streamer.gles.BaseRenderOffScreen;
import gg.turnip.streamer.gles.util.CameraHelper;

/**
 * Created by pedro on 29/01/18.
 */

@RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
public class ScreenRender {

    //rotation matrix
    private final float[] squareVertexData = {
            // X, Y, Z, U, V
            -1f, -1f, 0f, 0f, 0f, //bottom left
            1f, -1f, 0f, 1f, 0f, //bottom right
            -1f, 1f, 0f, 0f, 1f, //top left
            1f, 1f, 0f, 1f, 1f, //top right
    };

    private FloatBuffer squareVertex;

    private float[] MVPMatrix = new float[16];
    private float[] STMatrix = new float[16];
    private boolean AAEnabled = false;  //FXAA enable/disable

    private int texId;

    private int program = -1;
    private int uMVPMatrixHandle = -1;
    private int uSTMatrixHandle = -1;
    private int aPositionHandle = -1;
    private int aTextureHandle = -1;
    private int uSamplerHandle = -1;
    private int uResolutionHandle = -1;
    private int uAAEnabledHandle = -1;

    private int streamWidth;
    private int streamHeight;
    private boolean isPortrait;

    public ScreenRender() {
        squareVertex =
                ByteBuffer.allocateDirect(squareVertexData.length * BaseRenderOffScreen.FLOAT_SIZE_BYTES)
                        .order(ByteOrder.nativeOrder())
                        .asFloatBuffer();
        squareVertex.put(squareVertexData).position(0);
        Matrix.setIdentityM(MVPMatrix, 0);
        Matrix.setIdentityM(STMatrix, 0);
    }

    public void initGl(Context context) {
        isPortrait = CameraHelper.isPortrait(context);
        GlUtil.checkGlError("initGl start");
        String vertexShader = "attribute vec4 aPosition;\n" +
                "attribute vec4 aTextureCoord;\n" +
                "uniform mat4 uMVPMatrix;\n" +
                "uniform mat4 uSTMatrix;\n" +
                "varying vec2 vTextureCoord;\n" +
                "void main() {\n" +
                "  gl_Position = uMVPMatrix * aPosition;\n" +
                "  vTextureCoord = (uSTMatrix * aTextureCoord).xy;\n" +
                "}";
        String fragmentShader = "/*\n" +
                "* http://www.geeks3d.com/20110405/fxaa-fast-approximate-anti-aliasing-demo-glsl-opengl-test-radeon-geforce/3/\n" +
                "*/\n" +
                "precision highp float;\n" +
                "\n" +
                "#define FXAA_SPAN_MAX 8.0\n" +
                "#define FXAA_REDUCE_MUL (1.0 / 8.0)\n" +
                "#define FXAA_REDUCE_MIN (1.0 / 256.0)\n" +
                "\n" +
                "uniform sampler2D uSampler;\n" +
                "uniform vec2 uResolution;\n" +
                "uniform float uAAEnabled;\n" +
                "\n" +
                "varying vec2 vTextureCoord;\n" +
                "\n" +
                "vec4 FxaaTexOff(sampler2D tex, vec2 p, vec2 o, vec2 r){\n" +
                "  return texture2D(tex, p + (o * r));\n" +
                "}\n" +
                "/**\n" +
                " *\n" +
                " * @param posPos {@link vec4} Output of FxaaVertexShader interpolated across screen.\n" +
                " * @param tex {@link sampler2D} The input texture.\n" +
                " * @param rcpFrame {@link vec2} Constant {1.0/frameWidth, 1.0/frameHeight}.\n" +
                " */\n" +
                "vec3 FxaaPixelShader(sampler2D tex, vec2 uv, vec2 pos, vec2 rcpFrame) {\n" +
                "/*---------------------------------------------------------*/\n" +
                "    vec3 rgbNW = texture2D(tex, pos).xyz;\n" +
                "    vec3 rgbNE = FxaaTexOff(tex, pos, vec2(1,0), rcpFrame).xyz;\n" +
                "    vec3 rgbSW = FxaaTexOff(tex, pos, vec2(0,1), rcpFrame).xyz;\n" +
                "    vec3 rgbSE = FxaaTexOff(tex, pos, vec2(1,1), rcpFrame).xyz;\n" +
                "    vec3 rgbM  = texture2D(tex, uv).xyz;\n" +
                "/*---------------------------------------------------------*/\n" +
                "    vec3 luma = vec3(0.299, 0.587, 0.114);\n" +
                "    float lumaNW = dot(rgbNW, luma);\n" +
                "    float lumaNE = dot(rgbNE, luma);\n" +
                "    float lumaSW = dot(rgbSW, luma);\n" +
                "    float lumaSE = dot(rgbSE, luma);\n" +
                "    float lumaM  = dot(rgbM,  luma);\n" +
                "/*---------------------------------------------------------*/\n" +
                "    float lumaMin = min(lumaM, min(min(lumaNW, lumaNE), min(lumaSW, lumaSE)));\n" +
                "    float lumaMax = max(lumaM, max(max(lumaNW, lumaNE), max(lumaSW, lumaSE)));\n" +
                "/*---------------------------------------------------------*/\n" +
                "    vec2 dir;\n" +
                "    dir.x = -((lumaNW + lumaNE) - (lumaSW + lumaSE));\n" +
                "    dir.y =  ((lumaNW + lumaSW) - (lumaNE + lumaSE));\n" +
                "/*---------------------------------------------------------*/\n" +
                "    float dirReduce = max((lumaNW + lumaNE + lumaSW + lumaSE) * (0.25 * FXAA_REDUCE_MUL), FXAA_REDUCE_MIN);\n" +
                "    float rcpDirMin = 1.0 / (min(abs(dir.x), abs(dir.y)) + dirReduce);\n" +
                "    dir = min(vec2( FXAA_SPAN_MAX,  FXAA_SPAN_MAX),\n" +
                "          max(vec2(-FXAA_SPAN_MAX, -FXAA_SPAN_MAX),\n" +
                "          dir * rcpDirMin)) * rcpFrame.xy;\n" +
                "/*--------------------------------------------------------*/\n" +
                "    vec3 rgbA = (1.0 / 2.0) * (\n" +
                "        texture2D(tex, uv + dir * (1.0 / 3.0 - 0.5)).xyz +\n" +
                "        texture2D(tex, uv + dir * (2.0 / 3.0 - 0.5)).xyz);\n" +
                "    vec3 rgbB = rgbA * (1.0 / 2.0) + (1.0 / 4.0) * (\n" +
                "        texture2D(tex, uv + dir * (0.0 / 3.0 - 0.5)).xyz +\n" +
                "        texture2D(tex, uv + dir * (3.0 / 3.0 - 0.5)).xyz);\n" +
                "    float lumaB = dot(rgbB, luma);\n" +
                "    if((lumaB < lumaMin) || (lumaB > lumaMax)) {\n" +
                "        return rgbA;\n" +
                "    }\n" +
                "    return rgbB;\n" +
                "}\n" +
                "\n" +
                "vec4 PostFX(sampler2D tex, vec2 uv) {\n" +
                "  vec2 rcpFrame = vec2(1.0 / uResolution.x, 1.0 / uResolution.y);\n" +
                "  vec4 c = vec4(0.0);\n" +
                "  vec2 pos = uv - (rcpFrame * (0.5 + FXAA_REDUCE_MUL));\n" +
                "  c.rgb = FxaaPixelShader(tex, uv, pos, rcpFrame);\n" +
                "  c.a = 1.0;\n" +
                "  return c;\n" +
                "}\n" +
                "\n" +
                "void main() {\n" +
                "\tgl_FragColor = uAAEnabled == 1.0 ? PostFX(uSampler, vTextureCoord) : texture2D(uSampler, vTextureCoord);\n" +
                "}";

        program = GlUtil.createProgram(vertexShader, fragmentShader);
        aPositionHandle = GLES20.glGetAttribLocation(program, "aPosition");
        aTextureHandle = GLES20.glGetAttribLocation(program, "aTextureCoord");
        uMVPMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix");
        uSTMatrixHandle = GLES20.glGetUniformLocation(program, "uSTMatrix");
        uSamplerHandle = GLES20.glGetUniformLocation(program, "uSampler");
        uResolutionHandle = GLES20.glGetUniformLocation(program, "uResolution");
        uAAEnabledHandle = GLES20.glGetUniformLocation(program, "uAAEnabled");
        GlUtil.checkGlError("initGl end");
    }

    public void draw(int width, int height, boolean keepAspectRatio, int mode, int rotation,
                     boolean isPreview) {
        GlUtil.checkGlError("drawScreen start");

        if (mode == 2 || mode == 3) { //stream rotation is enabled
            SizeCalculator.updateMatrix(rotation, width, height, isPreview, isPortrait, MVPMatrix);
        }
        SizeCalculator.calculateViewPort(keepAspectRatio, mode, width, height, streamWidth,
                streamHeight);

        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT | GLES20.GL_COLOR_BUFFER_BIT);

        GLES20.glUseProgram(program);

        squareVertex.position(BaseRenderOffScreen.SQUARE_VERTEX_DATA_POS_OFFSET);
        GLES20.glVertexAttribPointer(aPositionHandle, 3, GLES20.GL_FLOAT, false,
                BaseRenderOffScreen.SQUARE_VERTEX_DATA_STRIDE_BYTES, squareVertex);
        GLES20.glEnableVertexAttribArray(aPositionHandle);

        squareVertex.position(BaseRenderOffScreen.SQUARE_VERTEX_DATA_UV_OFFSET);
        GLES20.glVertexAttribPointer(aTextureHandle, 2, GLES20.GL_FLOAT, false,
                BaseRenderOffScreen.SQUARE_VERTEX_DATA_STRIDE_BYTES, squareVertex);
        GLES20.glEnableVertexAttribArray(aTextureHandle);

        GLES20.glUniformMatrix4fv(uMVPMatrixHandle, 1, false, MVPMatrix, 0);
        GLES20.glUniformMatrix4fv(uSTMatrixHandle, 1, false, STMatrix, 0);
        GLES20.glUniform2f(uResolutionHandle, width, height);
        GLES20.glUniform1f(uAAEnabledHandle, AAEnabled ? 1f : 0f);

        GLES20.glUniform1i(uSamplerHandle, 5);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE5);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId);
        //draw
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);

        GlUtil.checkGlError("drawScreen end");
    }

    public void release() {
        GLES20.glDeleteProgram(program);
    }

    public void setTexId(int texId) {
        this.texId = texId;
    }

    public void setAAEnabled(boolean AAEnabled) {
        this.AAEnabled = AAEnabled;
    }

    public boolean isAAEnabled() {
        return AAEnabled;
    }

    public void setStreamSize(int streamWidth, int streamHeight) {
        this.streamWidth = streamWidth;
        this.streamHeight = streamHeight;
    }
}
