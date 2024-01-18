package com.rooms.ui.zap.share

import android.app.Activity
import android.app.Dialog
import android.app.PendingIntent
import android.content.*
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.zap.invite.ShareLinkBottomSheetData
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.invite.MyBroadCastReveicer
import com.rooms.util.Analytics
import com.rooms.util.ImageUtil
import kotlinx.android.synthetic.main.bottomsheet_share_link.*
import okhttp3.internal.platform.Platform
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.lang.Long
import kotlin.Array
import kotlin.ByteArray
import kotlin.Int
import kotlin.Pair
import kotlin.String
import kotlin.also
import kotlin.apply
import kotlin.arrayOf
import kotlin.let
import kotlin.run


class ShareLinkBottomSheet : BottomSheetDialogFragment() {

    private var pageViewTimeStamp: kotlin.Long? = 0L
    var selectedZapAsBitmap: Bitmap? = null

    var shareLinkBottomSheetData: ShareLinkBottomSheetData? = null

    val overlayFile =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "Turnip Images")
            .toString()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_share_link, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListener()
        setupUI()
        logPageViewEvent()

    }

    override fun onPause() {
        super.onPause()
        ZapEventTrackerHelper(requireContext()).trackPageViewDurationWithCount(
            eventName = Analytics.TRACK_VIEW_SHARING_PAGE,
            startTime = pageViewTimeStamp,
            Pair("share_type", shareLinkBottomSheetData?.shareType?.value?:"")
        )
    }

    private fun logPageViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = "sharing_page")
    }

    private fun logClickShareEvent() {
        val listOfProperties = listOf<Pair<String, String>>(
            Pair("page_type", "sharing_page"),
            Pair("share_type", shareLinkBottomSheetData?.shareType?.value?:"")
        )
        ZapEventTrackerHelper(requireContext()).trackClickEventWithCustomProperties(
            "click_share", listOfProperties
        )
    }

    private fun logClickSharePlatform(platform: String,nativeSharePlatform:String?) {
        val listOfProperties = listOf<Pair<String, String?>>(
            Pair("platform", platform),
            Pair("native_share_platform", nativeSharePlatform),
            Pair("share_type", shareLinkBottomSheetData?.shareType?.value?:"")
        )
        ZapEventTrackerHelper(requireContext()).trackClickEventWithCustomProperties(
            "click_sharepage_platform", listOfProperties
        )
    }

    private fun setupUI() {

        val sharedZapImage = arguments?.getString(SHARED_ZAP_IMAGE_URL)
        shareLinkBottomSheetData = arguments?.getParcelable(SHARED_ZAP_META_DATA)

        Glide.with(this)
            .asBitmap()
            .load(sharedZapImage)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(
                    resource: Bitmap,
                    transition: Transition<in Bitmap>?
                ) {
                    selectedZapAsBitmap = resource
                    val blurBitmap = ImageUtil.blur(requireContext(), resource)
                    Glide.with(requireContext()).load(blurBitmap)
                        .into(background)
                    sharedImage.setImageBitmap(resource)
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                }
            })

        shareSheetTitle.text = shareLinkBottomSheetData?.shareHeader
        shareSheetSubTitle.text = shareLinkBottomSheetData?.shareSubHeader

    }

    private fun wireListener() {
        cross.setOnClickListener {
            dismiss()
        }
        instagramContainer.setOnClickListener {
            shareOnInstagramStory()
            logClickShareEvent()
            logClickSharePlatform("instagram",null)
        }

        snapchatContainer.setOnClickListener {
            shareOnSnapchat()
            logClickShareEvent()
            logClickSharePlatform("snapchat",null)

        }

        whatsappContainer.setOnClickListener {
            shareOnWhatsapp()
            logClickShareEvent()
            logClickSharePlatform("whatsapp",null)

        }

        copyContainer.setOnClickListener {
            logClickSharePlatform("copy link",null)
            copyLink(1)
            logClickShareEvent()

        }

        shareToContainer.setOnClickListener {
            logClickSharePlatform("native_share","native_share")
            openShareSheet()
            logClickShareEvent()

        }

        saveToDeviceContainer.setOnClickListener {
            selectedZapAsBitmap?.let { it1 -> ImageUtil.saveBitMap(requireContext(), it1) }
        }


    }


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val dialog = it as BottomSheetDialog
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
                resources.displayMetrics.run {
                    dialog.behavior.peekHeight = (this.heightPixels)
                }

                this.parent.parent.requestLayout()
                val behavior = BottomSheetBehavior.from(this)
                behavior.isFitToContents = true

                behavior.halfExpandedRatio = 0.9f
            }
        }
        return dialog
    }

    fun saveImageToDevice() {
        val outputFile = File(
            overlayFile, "Turnip-Image-" +
                    Long.toHexString(System.currentTimeMillis()) + ".jpeg"
        )
        if (outputFile.parentFile.exists().not()) {
            outputFile.parentFile.mkdirs()
        }
        val backgroundAssetUri = saveImageAndGetUri(
            selectedZapAsBitmap,
            "temp_share_image ${System.currentTimeMillis()}",
            overlayFile,
            requireContext().contentResolver
        )

        val inputStream = backgroundAssetUri?.let {
            requireContext().contentResolver.openInputStream(it)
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

        MediaScannerConnection.scanFile(
            requireContext(), arrayOf(outputFile.canonicalPath.toString()),
            Array<String>(1) { "image/*" }, null
        )
    }


    private fun copyLink(shareSourceType: Int) {
        val clipBoard = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText(
            "label",
            "${shareLinkBottomSheetData?.shareText} ${shareLinkBottomSheetData?.shareUrl}?c=$shareSourceType"
        )
        clipBoard.setPrimaryClip(clipData)
    }

    private fun openShareSheet() {
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(
                Intent.EXTRA_TEXT,
                "${shareLinkBottomSheetData?.shareText} ${shareLinkBottomSheetData?.shareUrl}?c=0"
            )
            type = "text/plain"

        }

        val pi = PendingIntent.getBroadcast(
            requireContext(), 666,
            Intent(requireContext(), MyBroadCastReveicer::class.java),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val shareIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            Intent.createChooser(sendIntent, null, pi.intentSender)
        } else {
            Intent.createChooser(sendIntent, null)
        }
        startActivity(shareIntent)
    }

    fun shareOnWhatsapp() {
        val backgroundAssetUri = saveImageAndGetUri(
            selectedZapAsBitmap,
            "temp_share_image ${System.currentTimeMillis()}",
            overlayFile,
            requireContext().contentResolver
        )

        val intent = Intent()
        intent.action = Intent.ACTION_SEND
        intent.putExtra(
            Intent.EXTRA_TEXT,
            "${shareLinkBottomSheetData?.shareText} ${shareLinkBottomSheetData?.shareUrl}?c=2"
        )
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_STREAM, backgroundAssetUri)
        intent.type = "image/jpeg"
        intent.setPackage("com.whatsapp")
        startActivity(intent)

    }


    fun shareOnSnapchat() {
        copyLink(4)
        Toast.makeText(
            requireContext(),
            "Link Copied, past it as a text on Snap story",
            Toast.LENGTH_LONG
        ).show()

        val backgroundAssetUri = saveImageAndGetUri(
            selectedZapAsBitmap,
            "temp_share_image ${System.currentTimeMillis()}",
            overlayFile,
            requireContext().contentResolver
        )
        val intent = Intent()
        intent.action = Intent.ACTION_SEND
        intent.putExtra(
            Intent.EXTRA_TEXT,
            "${shareLinkBottomSheetData?.shareText} ${shareLinkBottomSheetData?.shareUrl}?c=4"
        )
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_STREAM, backgroundAssetUri)
        intent.type = "image/jpeg"
        intent.setPackage("com.snapchat.android")
        startActivity(intent)

    }


    fun shareOnInstagramStory() {
        copyLink(7)
        Toast.makeText(
            requireContext(),
            "Link Copied, paste it as a text on insta story",
            Toast.LENGTH_LONG
        ).show()
        val intent = Intent("com.instagram.share.ADD_TO_STORY")

        val sourceApplication = "569783073972784" // This is your application's FB ID

        intent.putExtra("source_application", sourceApplication)
        intent.putExtra("top_background_color", shareLinkBottomSheetData?.backgroundTopColor);
        intent.putExtra("bottom_background_color", shareLinkBottomSheetData?.backgroundBottomColor);
        val backgroundAssetUri = saveImageAndGetUri(
            selectedZapAsBitmap,
            "temp_share_image ${System.currentTimeMillis()}",
            overlayFile,
            requireContext().contentResolver
        )

        intent.setDataAndType(backgroundAssetUri, "image/*")

        intent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION

        val activity: Activity? = activity
        if (activity!!.packageManager.resolveActivity(intent, 0) != null) {
            activity!!.startActivityForResult(intent, 0)
        }

    }


    private fun saveImageAndGetUri(
        bitmap: Bitmap?,
        filename: String,
        parentFileName: String,
        contentResolver: ContentResolver
    ): Uri? {

        val fos: OutputStream?
        val uri: Uri?
        val contentValues = ContentValues()
        contentValues.apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.Files.FileColumns.MIME_TYPE, "image/png")
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + parentFileName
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
        return uri
    }

    companion object {
        const val TAG = "ShareLinkBottomSheet"
        const val SHARED_ZAP_IMAGE_URL = "SHARED_ZAP_IMAGE_URL"
        const val SHARED_ZAP_META_DATA = "SHARED_ZAP_META_DATA"
        fun newInstance(
            selectedZapImageUrl: String?,
            shareLinkBottomSheetData: ShareLinkBottomSheetData
        ) = ShareLinkBottomSheet().apply {
            arguments = Bundle().apply {
                putString(SHARED_ZAP_IMAGE_URL, selectedZapImageUrl)
                putParcelable(SHARED_ZAP_META_DATA, shareLinkBottomSheetData)
            }
        }

    }
}