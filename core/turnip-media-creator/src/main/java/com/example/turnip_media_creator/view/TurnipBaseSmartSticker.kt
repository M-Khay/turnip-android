package com.example.turnip_media_creator.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.os.Build
import android.text.TextPaint
import androidx.appcompat.content.res.AppCompatResources
import com.example.turnip_media_creator.R
import ly.img.android.pesdk.backend.model.ImageSize
import ly.img.android.pesdk.backend.model.chunk.MultiRect
import ly.img.android.pesdk.backend.model.chunk.recycleAfter
import ly.img.android.pesdk.backend.smart.SmartSticker
import ly.img.android.pesdk.kotlin_extension.ColorValue
import ly.img.android.pesdk.ui.smart.MetadataProvider
import ly.img.android.pesdk.ui.smart.StickerMetadataListener
import kotlin.math.roundToInt

// <code-region>
/**
 * A [SmartSticker] that displays a link.
 * The link text is passed to the sticker through its constructor as part of the metadata via [ExampleMetadataFragment].
 * The link text is passed to the sticker through its constructor as part of the metadata via [ExampleMetadataFragment].
 */
open class TurnipBaseSmartSticker(
    context: Context,
    val metadata: Map<String, String>?,
    private val textColor: ColorValue,
    font: Font = Font.OpenSans,
    boxColor: ColorValue = Color.TRANSPARENT,
    val stickerType: SmartStickerType
) : SmartSticker(context), MetadataProvider {
    override lateinit var stickerMetadataListener: StickerMetadataListener
    private val fontSize = 17.0f
    private val verticalMargin = 12.0f
    private val leftMargin = 10.0f
    private val rightMargin = 24.0f
    private val cornerRadius = 8.0f
    private val drawableSize = 24.0f
    private val drawablePadding = 4.0f

    // shadow properties
    var offsetX = 50
    var offsetY = 40
    var blurRadius = 5
    val shadowColor = Color.BLACK; // this color can also have alpha
    private val drawableFont = getDrawableFont(font)

    private val boxPaint by lazy {
        if (boxColor != Color.TRANSPARENT) {
            Paint().also {
                it.isAntiAlias = true
                it.color = boxColor
                it.style = Paint.Style.FILL
            }
        } else {
            null
        }
    }

    private val textPaintWithUndelrine by lazy {
        TextPaint().also {
            it.isAntiAlias = true
            it.textAlign = Paint.Align.LEFT
            it.textSize = fontSize
            it.style = Paint.Style.FILL
            it.typeface = drawableFont.font
            it.flags = Paint.UNDERLINE_TEXT_FLAG
            if (textColor == Color.TRANSPARENT) {
                it.color = Color.WHITE
                if (boxPaint != null) {
                    it.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_OUT)
                }
            } else {
                it.color = textColor
            }
        }
    }
    private val textPaint by lazy {
        TextPaint().also {
            it.isAntiAlias = true
            it.textAlign = Paint.Align.LEFT
            it.textSize = fontSize
            it.style = Paint.Style.FILL
            it.typeface = drawableFont.font

            if (textColor == Color.TRANSPARENT) {
                it.color = context.resources.getColor(R.color.turnipWhiteOpacity70)
                if (boxPaint != null) {
                    it.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_OUT)
                }
            } else {
                it.color = textColor
            }
        }
    }

    private var userName: String = ""
        get() {
            val name = ("" + metadata?.get("name")?.takeWhile { it != '/' })
           return   remove_Emojis_For_Devices_API_24_Onwards(name)?:""
        }

    private val text = metadata?.get("customText")?.takeWhile { it != '/' } ?: "Custom Text"
    private val profileUrl = metadata?.get("thumbnailUrl") ?: ""

    private val textBounds by lazy {
        if (stickerType == SmartStickerType.TAGGING_STICKER) {
            drawableFont.boundsOf(userName, fontSize = fontSize)
        } else {
            drawableFont.boundsOf(text, fontSize = fontSize)

        }
    }

    override fun calculateSize(): ImageSize {
        return ImageSize(
            width = (textBounds.width() + leftMargin + rightMargin).roundToInt(),
            height = (verticalMargin * 2).roundToInt()
        )
    }

    @SuppressLint("Range")
    private fun drawBackground(canvas: Canvas) {
        val shadowBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG);
        shadowBoxPaint.style = Paint.Style.FILL
        shadowBoxPaint.color = shadowColor
        shadowBoxPaint.maskFilter = BlurMaskFilter(
            blurRadius.toFloat() /* shadowRadius */,
            BlurMaskFilter.Blur.NORMAL
        )

        // Draw shadow before drawing object
//        MultiRect.obtain(
//            0, 0, size.width+offsetX, size.height
//        ).recycleAfter {
//            canvas.drawRoundRect(it, cornerRadius+4.0f, cornerRadius+4.0f, boxPaint!!)
//        }

        val boxPaint = this.boxPaint
        if (boxPaint != null) {
            MultiRect.obtain(
                0, 0, size.width, size.height
            ).recycleAfter {
                canvas.drawRoundRect(it, cornerRadius, cornerRadius, boxPaint)
            }
        }


    }

    @SuppressLint("Range")
    override fun draw(canvas: Canvas) {
        canvas.save()

        if (textColor == Color.TRANSPARENT) {
            @Suppress("DEPRECATION") canvas.saveLayer(
                0f,
                0f,
                size.width.toFloat(),
                size.height.toFloat(),
                Paint(),
                Canvas.ALL_SAVE_FLAG
            )
        }

        drawBackground(canvas)

//        val drawable = AppCompatResources.getDrawable(context!!, R.drawable.ic_add_members)!!
//        drawable.setTint(textColor)
//        drawable.setBounds(
//            (leftMargin).toInt(),
//            (verticalMargin).toInt(),
//            (leftMargin ).toInt(),
//            (verticalMargin).toInt()
//        )
//        drawable.draw(canvas)
        canvas.translate(-textBounds.left, -textBounds.top)
        userName = remove_Emojis_For_Devices_API_24_Onwards(userName) ?: ""
        if (stickerType == SmartStickerType.TAGGING_STICKER) {
            canvas.drawText(
                userName, 24f, 4f, textPaintWithUndelrine
            )
            canvas.drawText(
                "@", 8f, 4f, textPaint
            )
        } else {
            canvas.drawText(
                text, 8f, 4f, textPaint
            )
        }
        if (textColor == Color.TRANSPARENT) {
            canvas.restore()
        }
        canvas.restore()
    }

    open fun remove_Emojis_For_Devices_API_24_Onwards(name: String): String? {
        // we will store all the non emoji characters in this array list
        val nonEmoji: ArrayList<Char> = ArrayList()

        // this is where we will store the reasembled name
        var newName = ""

        //Character.UnicodeScript.of () was not added till API 24 so this is a 24 up solution
        if (Build.VERSION.SDK_INT > 23) {
            /* we are going to cycle through the word checking each character
         to find its unicode script to compare it against known alphabets*/
            for (i in 0 until name.length) {
                // currently emojis don't have a devoted unicode script so they return UNKNOWN
                if (Character.UnicodeScript.of(name[i].code).toString() + "" != "UNKNOWN") {
                    nonEmoji.add(name[i]) //its not an emoji so we add it
                }
            }
            // we then cycle through rebuilding the string
            for (i in 0 until nonEmoji.size) {
                newName += nonEmoji[i]
            }
        }
        return newName
    }

}

open class TurnipBaseLinkSmartSticker(
    context: Context,
    metadata: Map<String, String>?,
    private val textColor: ColorValue,
    font: Font = Font.OpenSans,
    boxColor: ColorValue = Color.TRANSPARENT,
    val stickerType: SmartStickerType
) : SmartSticker(context), MetadataProvider {
    override lateinit var stickerMetadataListener: StickerMetadataListener
    private val fontSize = 17.0f
    private val verticalMargin = 4.0f
    private val leftMargin = 8.0f
    private val rightMargin = 20.0f
    private val cornerRadius = 10.0f
    private val drawableSize = 24.0f
    private val drawablePadding = 4.0f

    private val drawableFont = getDrawableFont(font)

    private val boxPaint by lazy {
        if (boxColor != Color.TRANSPARENT) {
            Paint().also {
                it.isAntiAlias = true
                it.color = boxColor
                it.style = Paint.Style.FILL
            }
        } else {
            null
        }
    }

    private val textPaint by lazy {
        TextPaint().also {
            it.isAntiAlias = true
            it.textAlign = Paint.Align.LEFT
            it.textSize = fontSize
            it.style = Paint.Style.FILL
            it.typeface = drawableFont.font
            if (textColor == Color.TRANSPARENT) {
                it.color = Color.WHITE
                if (boxPaint != null) {
                    it.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_OUT)
                }
            } else {
                it.color = textColor
            }
        }
    }

    private val userName = metadata?.get("name")?.takeWhile { it != '/' } ?: "Username"
    private val text = metadata?.get("customText")?.takeWhile { it != '/' } ?: "Custom Text"
    private val profileUrl = metadata?.get("thumbnailUrl") ?: ""

    private val textBounds by lazy {
        if (stickerType == SmartStickerType.TAGGING_STICKER) {
            drawableFont.boundsOf(userName, fontSize = fontSize)
        } else {
            drawableFont.boundsOf(text, fontSize = fontSize)

        }
    }

    override fun calculateSize(): ImageSize {
        return if (stickerType == SmartStickerType.TAGGING_STICKER) {
            ImageSize(
                width = (textBounds.width() + leftMargin + rightMargin).roundToInt(),
                height = (verticalMargin * 2).roundToInt()
            )
        } else {
            ImageSize(
                width = (textBounds.width() + leftMargin + rightMargin + drawableSize + drawablePadding).roundToInt(),
                height = (drawableSize + verticalMargin * 2).roundToInt()
            )
        }
    }

    @SuppressLint("Range")
    private fun drawBackground(canvas: Canvas) {
        val boxPaint = this.boxPaint
        if (boxPaint != null) {
            MultiRect.obtain(
                0, 0, size.width, size.height
            ).recycleAfter {
                canvas.drawRoundRect(it, cornerRadius, cornerRadius, boxPaint)
            }
        }
    }

    @SuppressLint("Range")
    override fun draw(canvas: Canvas) {
        canvas.save()

        if (textColor == Color.TRANSPARENT) {
            @Suppress("DEPRECATION") canvas.saveLayer(
                0f,
                0f,
                size.width.toFloat(),
                size.height.toFloat(),
                Paint(),
                Canvas.ALL_SAVE_FLAG
            )
        }

        drawBackground(canvas)

        if (stickerType == SmartStickerType.TAGGING_STICKER) {
            canvas.translate(-textBounds.left, -textBounds.top)
            canvas.drawText(
                userName, 8f, 4f, textPaint
            )
        } else {
            val drawable = AppCompatResources.getDrawable(context!!, R.drawable.ic_custom_link)!!
            drawable.setTint(textColor)
            drawable.setBounds(
                (leftMargin).toInt(),
                (verticalMargin).toInt(),
                (leftMargin + drawableSize).toInt(),
                (verticalMargin + drawableSize).toInt()
            )
            drawable.draw(canvas)
            canvas.translate(-textBounds.left, -textBounds.top)
            canvas.drawText(
                text,
                drawable.bounds.right + drawablePadding,
                (drawable.bounds.centerY() - textBounds.height / 2),
                textPaint
            )

        }
        if (textColor == Color.TRANSPARENT) {
            canvas.restore()
        }
        canvas.restore()
    }


}

// We have two different variants of the smart sticker here. Similarly, more variants can be created.
class SmartStickerForTagging(context: Context, metadata: Map<String, String>?) :
    TurnipBaseSmartSticker(
        context,
        metadata,
        textColor = Color.parseColor("#17202A"),
        boxColor = Color.parseColor("#99FFFFFF"),
        stickerType = SmartStickerType.TAGGING_STICKER

    )

class SmartStickerForLink(context: Context, metadata: Map<String, String>?) :
    TurnipBaseLinkSmartSticker(
        context,
        metadata,
        textColor = Color.parseColor("#17202A"),
        boxColor = Color.parseColor("#FFE975"),
        stickerType = SmartStickerType.LINK_STICKER
    )
// <code-region>

enum class SmartStickerType(value: String) {
    TAGGING_STICKER("tagging"),
    LINK_STICKER("link")
}