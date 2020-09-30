package gg.turnip.streamer.encoder2.input.audio

import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException

class PCMDataFileWriter(val fileName: String) {

    private var os: FileOutputStream? = null
    var BufferElements2Rec = 4096 / 2 // want to play 2048 (2K) since 2 bytes we

    // use only 1024
    var BytesPerElement = 2 // 2 bytes in 16bit format

    init {
        val filePath = "/storage/emulated/0/Music/${fileName}.pcm"
        try {
            os = FileOutputStream(filePath)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }
    }

    fun write(byteArray: ByteArray) {
        try {
            os?.write(byteArray, 0, byteArray.size)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun close() {
        try {
            os?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

}