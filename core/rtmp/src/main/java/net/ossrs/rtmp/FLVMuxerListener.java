package net.ossrs.rtmp;

public interface FLVMuxerListener {
    void onVideoFrameDropped(long droppedVideoFrames);
}
