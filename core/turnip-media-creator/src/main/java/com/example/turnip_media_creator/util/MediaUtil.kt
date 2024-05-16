package com.example.turnip_media_creator.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.annotation.FloatRange
import androidx.annotation.RequiresApi
import com.bumptech.glide.load.resource.bitmap.TransformationUtils
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.view.AssetUtil
import com.vansuita.gaussianblur.GaussianBlur
import java.io.*
import java.lang.Long
import kotlin.Exception
import kotlin.Float
import kotlin.Int
import kotlin.Throws


object MediaUtil {
    /**
     * This method is responsible for solving the rotation issue if exist. Also scale the images to
     * 1024x1024 resolution
     *
     * @param context       The current context
     * @param selectedImage The Image URI
     * @return Bitmap image results
     * @throws IOException
     */
    @Throws(IOException::class)
    fun handleSamplingAndRotationBitmap(context: Context, selectedImage: Uri?): Bitmap {
        val MAX_HEIGHT = 1024
        val MAX_WIDTH = 1024

        // First decode with inJustDecodeBounds=true to check dimensions
        val options: BitmapFactory.Options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        var imageStream: InputStream? = context.contentResolver.openInputStream(selectedImage!!)
        BitmapFactory.decodeStream(imageStream, null, options)
        imageStream?.close()

        // Calculate inSampleSize
        options.inSampleSize = calculateInSampleSize(options, MAX_WIDTH, MAX_HEIGHT)

        // Decode bitmap with inSampleSize set
        options.inJustDecodeBounds = false
        imageStream = context.contentResolver.openInputStream(selectedImage)
        var img = BitmapFactory.decodeStream(imageStream, null, options)
        img = rotateImageIfRequired(context, img!!, selectedImage)
        return img!!
    }

    /**
     * Calculate an inSampleSize for use in a [BitmapFactory.Options] object when decoding
     * bitmaps using the decode* methods from [BitmapFactory]. This implementation calculates
     * the closest inSampleSize that will result in the final decoded bitmap having a width and
     * height equal to or larger than the requested width and height. This implementation does not
     * ensure a power of 2 is returned for inSampleSize which can be faster when decoding but
     * results in a larger bitmap which isn't as useful for caching purposes.
     *
     * @param options   An options object with out* params already populated (run through a decode*
     * method with inJustDecodeBounds==true
     * @param reqWidth  The requested width of the resulting bitmap
     * @param reqHeight The requested height of the resulting bitmap
     * @return The value to be used for inSampleSize
     */
    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int, reqHeight: Int
    ): Int {
        // Raw height and width of image
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {

            // Calculate ratios of height and width to requested height and width
            val heightRatio = Math.round(height.toFloat() / reqHeight.toFloat())
            val widthRatio = Math.round(width.toFloat() / reqWidth.toFloat())

            // Choose the smallest ratio as inSampleSize value, this will guarantee a final image
            // with both dimensions larger than or equal to the requested height and width.
            inSampleSize = if (heightRatio < widthRatio) heightRatio else widthRatio

            // This offers some additional logic in case the image has a strange
            // aspect ratio. For example, a panorama may have a much larger
            // width than height. In these cases the total pixels might still
            // end up being too large to fit comfortably in memory, so we should
            // be more aggressive with sample down the image (=larger inSampleSize).
            val totalPixels = (width * height).toFloat()

            // Anything more than 2x the requested pixels we'll sample down further
            val totalReqPixelsCap = (reqWidth * reqHeight * 2).toFloat()
            while (totalPixels / (inSampleSize * inSampleSize) > totalReqPixelsCap) {
                inSampleSize++
            }
        }
        return inSampleSize
    }


    /**
     * Rotate an image if required.
     *
     * @param img           The image bitmap
     * @param selectedImage Image URI
     * @return The resulted Bitmap after manipulation
     */
    @Throws(IOException::class)
    fun rotateImageIfRequired(context: Context, img: Bitmap, selectedImage: Uri): Bitmap? {
        val input = context.contentResolver.openInputStream(selectedImage)
        val ei: ExifInterface
        if (Build.VERSION.SDK_INT > 23) ei = ExifInterface(input!!) else ei =
            ExifInterface(selectedImage.path!!)
        val orientation: Int =
            ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> TransformationUtils.rotateImage(img, 90)
            ExifInterface.ORIENTATION_ROTATE_180 -> TransformationUtils.rotateImage(img, 180)
            ExifInterface.ORIENTATION_ROTATE_270 -> TransformationUtils.rotateImage(img, 270)
            else -> img
        }
    }


    fun bitmapToFile(
        bitmap: Bitmap,
        context: Context
    ): File? {
        val filePath =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "turnip_zaps")
                .toString()

        val file = File(
            filePath, "Turnip-zap-" +
                    Long.toHexString(System.currentTimeMillis()) + ".jpeg"
        )

        if (!file.parentFile.exists()) {
            file.parentFile.mkdirs()
        }
        return try {
            //Convert bitmap to byte array
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos) // YOU can also save it in JPEG
            val bitmapdata = bos.toByteArray()
            //write the bytes in file
            val fos = FileOutputStream(file)
            fos.write(bitmapdata)
            fos.flush()
            fos.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            file // it will return null
        }
    }
    
    fun bitmapToFile(
        bitmap: Bitmap,
        context: Context,
        compressPercent:Int
    ): File? {
        val filePath =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "turnip_zaps")
                .toString()
        
        val file = File(
            filePath, "Turnip-zap-" +
                    Long.toHexString(System.currentTimeMillis()) + ".jpeg"
        )
        if (file.parentFile?.exists()?.not() == true) {
            file.parentFile?.mkdirs()
        }
        return try {
            //Convert bitmap to byte array
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, compressPercent, bos)
            val bitmapdata = bos.toByteArray()
            //write the bytes in file
            val fos = FileOutputStream(file)
            fos.write(bitmapdata)
            fos.flush()
            fos.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            file // it will return null
        }
    }

      fun bitmapToFileInInternalStorage(
        bitmap: Bitmap,
        context: Context
    ): File? {
          val file = File(context.filesDir, "Turnip-zap-" +
                  Long.toHexString(System.currentTimeMillis()) + ".png")

        if (!file.parentFile.exists()) {
            file.parentFile.mkdirs()
        }
        return try {
            //Convert bitmap to byte array
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos) // YOU can also save it in JPEG
            val bitmapdata = bos.toByteArray()
            //write the bytes in file
            val fos = FileOutputStream(file)
            fos.write(bitmapdata)
            fos.flush()
            fos.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            file // it will return null
        }
    }



    @RequiresApi(Build.VERSION_CODES.M)
    fun scaleImageWhilePreservingAspectRatio(
        imageToScaleInput: Bitmap?, destinationWidth: Int,
        destinationHeight: Int,
        context: Context
    ): Bitmap? {
        var imageToScale = imageToScaleInput
        return if (destinationHeight > 0 && destinationWidth > 0 && imageToScale != null) {
            var backgroundImageBitmap = Bitmap.createScaledBitmap(imageToScale, destinationWidth, destinationHeight, true)
            val backgroundBlurredImageBitmap =
                Bitmap.createScaledBitmap(getBlurredBitmapWithColorEffect(backgroundImageBitmap, context), destinationWidth, destinationHeight, true)

            val width = imageToScale.width
            val height = imageToScale.height
            val widthRatio = destinationWidth.toFloat() / width.toFloat()
            val heightRatio = destinationHeight.toFloat() / height.toFloat()
            var finalWidth = Math.floor((width * widthRatio).toDouble()).toInt()
            var finalHeight = Math.floor((height * widthRatio).toDouble()).toInt()
            if (finalWidth > destinationWidth || finalHeight > destinationHeight) {
                finalWidth = Math.floor((width * heightRatio).toDouble()).toInt()
                finalHeight = Math.floor((height * heightRatio).toDouble()).toInt()
            }

            imageToScale = Bitmap.createScaledBitmap(imageToScale, finalWidth, finalHeight, true)

            val scaledImage =
                Bitmap.createBitmap(destinationWidth, destinationHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(scaledImage)

            val paint = Paint();
//            val filter: ColorFilter = LightingColorFilter(context.getColor(R.color.grey_med_opacity_20), 0)
//            paint.setColorFilter(filter);

//            paint.maskFilter = BlurMaskFilter(
//                2000f /* shadowRadius */,
//                BlurMaskFilter.Blur.SOLID
//            )
            paint.style = Paint.Style.FILL
            canvas.drawBitmap(backgroundBlurredImageBitmap, 0f, 0f, paint)

            paint.color = context.resources.getColor(R.color.turnipBlackOpacity30)
            canvas.drawRect(0f, 0f, canvas.width.toFloat(), canvas.height.toFloat(), paint)

            // <--- till here
            //Calculate the ratios and decide which part will have empty areas (width or height)
            val ratioBitmap = finalWidth.toFloat() / finalHeight.toFloat()
            val destinationRatio = destinationWidth.toFloat() / destinationHeight.toFloat()
            val left: Float =
                if (ratioBitmap >= destinationRatio) 0f else (destinationWidth - finalWidth).toFloat() / 2
            val top: Float =
                if (ratioBitmap < destinationRatio) 0f else (destinationHeight - finalHeight).toFloat() / 2
            canvas.drawBitmap(imageToScale, left, top, null)
            scaledImage
        } else {
            imageToScale
        }
    }


    private fun getBlurredBitmapWithColorEffect(bitmap: Bitmap, context: Context): Bitmap {
        var blurredBitmap: Bitmap  = GaussianBlur.with(context).size(100f).radius(25).render(bitmap)
        return blurredBitmap

    }
    
    
    fun getResizedBitmapWithMaxWidth(image: Bitmap, maxWidth: Int): Bitmap {
        var width = image.width
        var height = image.height
        val bitmapRatio = width.toFloat() / height.toFloat()
        if (bitmapRatio > 0) {
            width = maxWidth
            height = (width / bitmapRatio).toInt()
        } else {
            width = maxWidth
            height = (width * bitmapRatio).toInt()
        }
        return Bitmap.createScaledBitmap(image, width, height, true)
    }
    
    
    
    fun bitmapToFileLocal(
        context: Context,
        bitmap: Bitmap,
        fileNameToSave: String,
        compressPercent:Int
    ): File? {
        
        val file =
            File(AssetUtil.getZapFacesDirectory(context), "$fileNameToSave.jpeg")
        if (file.exists()) {
            file.delete()
        }
        if(file.parentFile?.exists()?.not() == true){
            file.parentFile?.mkdirs()
        }
        return try {
            //Convert bitmap to byte array
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, compressPercent, bos)
            val bitmapdata = bos.toByteArray()
            //write the bytes in file
            val fos = FileOutputStream(file)
            fos.write(bitmapdata)
            fos.flush()
            fos.close()
            context.sendBroadcast(Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file)))
            file
        } catch (e: Exception) {
            e.printStackTrace()
            file
        }
    }
    
    
}