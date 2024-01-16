package com.rooms.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.os.Environment
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.util.Log
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object ImageUtil {

    private val BITMAP_SCALE = .1f
    private val BLUR_RADIUS = 25.0f
    val downloadedZapImagePath =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "Turnip Zap Images")
            .toString()

    fun blur(context: Context?, image: Bitmap): Bitmap {
        val mWidth = Math.round(image.width * BITMAP_SCALE)
        val mHeight = Math.round(image.height * BITMAP_SCALE)
        val givenBitmap = Bitmap.createScaledBitmap(image, mWidth, mHeight, false)
        val takenBitmap = Bitmap.createBitmap(givenBitmap)
        val rs: RenderScript = RenderScript.create(context)
        val theIntrinsic: ScriptIntrinsicBlur = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
        val tmpIn: Allocation = Allocation.createFromBitmap(rs, givenBitmap)
        val tmpOut: Allocation = Allocation.createFromBitmap(rs, takenBitmap)
        theIntrinsic.setRadius(BLUR_RADIUS)
        theIntrinsic.setInput(tmpIn)
        theIntrinsic.forEach(tmpOut)
        tmpOut.copyTo(takenBitmap)
        return takenBitmap
    }

     fun saveBitMap(context: Context, Final_bitmap: Bitmap): File? {
        val pictureFileDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            "Turnip Zap Images"
        )
        if (!pictureFileDir.exists()) {
            val isDirectoryCreated = pictureFileDir.mkdirs()
            if (!isDirectoryCreated) Log.i("TAG", "Can't create directory to save the image")
            return null
        }
        val filename = pictureFileDir.path + File.separator + System.currentTimeMillis() + ".jpg"
        val pictureFile = File(filename)
        try {
            pictureFile.createNewFile()
            val oStream = FileOutputStream(pictureFile)
            Final_bitmap.compress(Bitmap.CompressFormat.PNG, 100, oStream)
            oStream.flush()
            oStream.close()
            Toast.makeText(
                context,
                "Save Image Successfully..",
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: IOException) {
            e.printStackTrace()
            Log.i("TAG", "There was an issue saving the image.")
        }
        showFileInGallery(context, pictureFile.canonicalPath)
        return pictureFile
    }

     fun showFileInGallery(cntx: Context, path: String) {
        try {
            MediaScannerConnection.scanFile(
                cntx, arrayOf(path),
                Array<String>(1) { "image/*" },
            ) { path, uri ->
                Toast.makeText(
                    cntx,
                    "Save Image Successfully..",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.i("TAG", "There was an issue scanning gallery.")
        }
    }

}
