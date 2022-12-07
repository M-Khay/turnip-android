package com.rooms.network.data.zap.upload

import android.content.ContentResolver
import android.content.Context
import android.util.Log
import okhttp3.MediaType
import okhttp3.RequestBody
import okio.BufferedSink
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.lang.ref.WeakReference

class ProgressRequestBody(context: Context?, uploadInfo: UploadInfo, listener: ProgressCallback) : RequestBody() {
    interface ProgressCallback {
        fun onProgress(progress: Long, total: Long)
    }

    class UploadInfo(val file: File) {
        //Content uri for the file

        // File size in bytes
        var contentLength: Long = file.length()
    }

    private val mContextRef: WeakReference<Context>
    private val mUploadInfo: UploadInfo
    private val mListener: ProgressCallback

    override fun contentType(): MediaType {
        // NOTE: We are posting the upload as binary data so we don't need the true mimeType
        return MediaType.parse("application/octet-stream")!!
    }

    @Throws(IOException::class)
    override fun writeTo(sink: BufferedSink) {
        val fileLength = mUploadInfo.contentLength
        val buffer = ByteArray(UPLOAD_PROGRESS_BUFFER_SIZE)
        val inputStream: InputStream? = inputS()
        var uploaded: Long = 0
        try {
            var read = 0
            while (inputStream?.read(buffer).also {
                    if (it != null) {
                        read = it
                    }
                } != -1) {
                mListener.onProgress(uploaded, fileLength)
                uploaded += read.toLong()
                sink.write(buffer, 0, read)
            }
        } finally {
            inputStream?.close()
        }
    }

    /**
     * WARNING: You must override this function and return the file size or you will get errors
     */
    @Throws(IOException::class)
    override fun contentLength(): Long {
        return mUploadInfo.contentLength
    }

    @Throws(IOException::class)
    private fun inputS(): InputStream? {
        var stream: InputStream? = null
        try {
            stream = mUploadInfo.file!!.inputStream()
        } catch (ex: Exception) {
            Log.e(LOG_TAG, "Error getting input stream for upload", ex)
        }
        return stream
    }

    private val contentResolver: ContentResolver?
        get() = if (mContextRef.get() != null) {
            mContextRef.get()!!.contentResolver
        } else null

    companion object {
        private val LOG_TAG = ProgressRequestBody::class.java.simpleName
        private const val UPLOAD_PROGRESS_BUFFER_SIZE = 8192
    }

    init {
        mContextRef = WeakReference(context)
        mUploadInfo = uploadInfo
        mListener = listener
    }
}