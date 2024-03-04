package com.rooms.util

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.rooms_ui.R
import java.io.*
import java.lang.Long
import kotlin.Array
import kotlin.Boolean
import kotlin.ByteArray
import kotlin.Exception
import kotlin.Int
import kotlin.String
import kotlin.also
import kotlin.apply
import kotlin.arrayOf
import kotlin.let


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

    fun roundCornerOfBitmap(bitmap: Bitmap, pixels: Int): Bitmap {
        val output: Bitmap = Bitmap.createBitmap(
            bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(output)
        val color = -0xbdbdbe
        val paint = Paint()
        val rect = Rect(0, 0, bitmap.width, bitmap.height)
        val rectF = RectF(rect)
        val roundPx = pixels.toFloat()
        paint.isAntiAlias = true
        canvas.drawARGB(0, 0, 0, 0)
        paint.color = color
        canvas.drawRoundRect(rectF, roundPx, roundPx, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(bitmap, rect, rect, paint)
        return output
    }

    fun saveBitMap(context: Context, Final_bitmap: Bitmap): File? {

        val pictureFileDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "turnip_zaps"),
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
                context.resources.getString(R.string.link_copied),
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
                // do anything on success, like showing toast
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.i("TAG", "There was an issue scanning gallery.")
        }
    }

    fun saveBitmapInCacheAndGetUri(context: Context, bitmap: Bitmap?): Uri? {
        try {
            val cacheFile = "image_${System.currentTimeMillis()}.png"
            val cachePath: File = File(context.cacheDir, "images")
            cachePath.mkdirs() // don't forget to make the directory
            val stream =
                FileOutputStream(File(cachePath, cacheFile)) // overwrites this image every time
            bitmap?.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()
            val newCreatedFile = File(cachePath, cacheFile)
            val contentUri: Uri =
                FileProvider.getUriForFile(
                    context,
                    "gg.turnip.android.fileprovider",
                    newCreatedFile
                )
            return contentUri
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    fun saveImageInGalleryAndGetUri(
        context: Context,
        bitmap: Bitmap?,
        filename: String,
        parentFileName: String,
        contentResolver: ContentResolver,
        showToast: Boolean = true

    ): Uri? {

        val fos: OutputStream?
        val uri: Uri?
        val contentValues = ContentValues()
        contentValues.apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.Files.FileColumns.MIME_TYPE, "image/png")
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + File.separator + parentFileName
            )
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        uri =
            contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        uri?.let { contentResolver.openOutputStream(it) }.also { fos = it }

        fos?.use { bitmap?.compress(Bitmap.CompressFormat.PNG, 100, it) }
        fos?.flush()
        fos?.close()
        contentValues.clear()
        contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
        uri?.let {
            contentResolver.update(it, contentValues, null, null)
        }
        if (showToast)
            Toast.makeText(
                context,
                context.resources.getString(R.string.link_copied),
                Toast.LENGTH_SHORT
            ).show()

        return uri
    }


    // this is a logic of copying one file into another.
    fun copyFileToAnotherFile(context: Context, bitmapFile: Uri) {
        val publicFileDirectory =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "Turnip Images")
                .toString()
        val outputFile = File(
            publicFileDirectory, "Turnip-Image-" +
                    Long.toHexString(System.currentTimeMillis()) + ".jpeg"
        )
        if (outputFile.parentFile.exists().not()) {
            outputFile.parentFile.mkdirs()
        }

        val inputStream = bitmapFile.let {
            context.contentResolver.openInputStream(it)
        }
        val fileOut = FileOutputStream(outputFile)
        fileOut.use { output ->
            val buffer = ByteArray(4 * 1024)
            var read: Int
            while (inputStream!!.read(buffer).also { read = it } != -1) {
                output.write(buffer, 0, read)
            }
            output.flush()
        }

    }

    fun getBitmapFromViewUsingCanvas(uiView: View?): Bitmap? {
        var bitmap: Bitmap? = null
        var view: View? = uiView

        view?.isDrawingCacheEnabled = true;
        bitmap =
            Bitmap.createBitmap(view?.width ?: 1024, view?.height ?: 1024, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view?.draw(canvas)
        return bitmap
    }
}
