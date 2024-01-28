package com.rooms.network.data.zap.upload
import android.util.Log
import com.rooms.ui.zap.worker.FETCH_URL_WEIGHTAGE
import com.rooms.ui.zap.worker.POLLING_WEIGHTAGE
import com.rooms.ui.zap.worker.UploadZapWorker
import kotlin.Throws
import okhttp3.MediaType
import okhttp3.RequestBody
import okio.BufferedSink
import java.io.File
import java.io.FileInputStream
import java.io.IOException

class NewProgressRequestBody(
    private val mFile: File,
    private val content_type: String,
    private val mListener: UploadCallbacks,
    private val isFaceUpload : Boolean
) : RequestBody() {

    interface UploadCallbacks {
        fun onProgressUpdate(percentage: Int)
        fun onError()
        fun onFinish()
    }

    override fun contentType(): MediaType? {
        return MediaType.parse(content_type)
    }

    @Throws(IOException::class)
    override fun contentLength(): Long {
        return mFile.length()
    }

    @Throws(IOException::class)
    override fun writeTo(sink: BufferedSink) {
        val fileLength = mFile.length()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        val `in` = FileInputStream(mFile)
        var uploaded: Long = 0
        try {
            var read: Int
            while (`in`.read(buffer).also { read = it } != -1) {

                val percentage : Int= if (isFaceUpload) ((uploaded * 100)/fileLength).toInt() else FETCH_URL_WEIGHTAGE + (percentageMax * uploaded / fileLength).toInt()
                mListener.onProgressUpdate(percentage)
                uploaded += read.toLong()
                sink.write(buffer, 0, read)
            }
        } catch (e : Exception) {
            Log.e(UploadZapWorker.TAG, "writeTo: ", e)
            mListener.onError()
        } finally {
            `in`.close()
        }
    }

    val percentageMax = 100 - POLLING_WEIGHTAGE - FETCH_URL_WEIGHTAGE

    companion object {
        private const val DEFAULT_BUFFER_SIZE = 2048*2
    }
}