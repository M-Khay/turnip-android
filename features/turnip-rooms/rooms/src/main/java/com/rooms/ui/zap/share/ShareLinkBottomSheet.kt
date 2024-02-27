package com.rooms.ui.zap.share

import android.app.Activity
import android.app.Dialog
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.ColorInt
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.invite.ShareLinkBottomSheetData
import com.rooms.network.data.zap.invite.ShareType
import com.rooms.network.data.zap.invite.SharedZapMetaData
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.invite.MyBroadCastReveicer
import com.rooms.ui.zap.widgets.TurnipBaseZapView
import com.rooms.util.Analytics
import com.rooms.util.ImageUtil
import com.squareup.moshi.Json
import com.turnipstyle.UiUtil.parseColorNonEmpty
import kotlinx.android.synthetic.main.ai_zap_share_layout.*
import kotlinx.android.synthetic.main.bottomsheet_share_link.*
import kotlinx.android.synthetic.main.default_zap_share_layout.*
import kotlinx.android.synthetic.main.profile_share_layout.*
import net.rbague.screenshotcallback.ScreenshotObserver
import java.io.File


class ShareLinkBottomSheet : BottomSheetDialogFragment() {

    private var feedType: String = ""
    private var zapId: String = ""
    private var pageViewTimeStamp: kotlin.Long? = 0L
    var selectedZapAsBitmap: Bitmap? = null
    var selectedZapBlurredAsBitmap: Bitmap? = null

    var sharedZapViewAsBitmap: Bitmap? = null

    var shareLinkBottomSheetData: ShareLinkBottomSheetData? = null
    var sharedZapMetaData: SharedZapMetaData? = null
    private var mObserver: ScreenshotObserver? = null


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
        logClickShareEvent()

    }

    override fun onResume() {
        super.onResume()
        mObserver = object : ScreenshotObserver() {
            override fun onScreenshotTaken(path: String?) {
                logScreenshotEventOnShareLinkBottomshet()
            }
        }
        mObserver?.startListnening()
    }

    private fun logScreenshotEventOnShareLinkBottomshet() {
        val feed = "sharing_page"
        ZapEventTrackerHelper(context).trackScreenShotEventOnShareLinkBottomsheet(
            zapId,
            feed,
            shareLinkBottomSheetData?.shareType?.value?:"",
            JsonParser.parseString(shareLinkBottomSheetData?.analytics)
                .getAsJsonObject()
        )
    }

    override fun onPause() {
        super.onPause()
        logViewSharingPage()
        mObserver?.stopListening()

    }


    private fun setupUI() {
        sharedImageDummy.visibility = View.VISIBLE

        val sharedZapImage = arguments?.getString(SHARED_ZAP_IMAGE_URL)
        feedType = arguments?.getString(FEED_TYPE) ?: ""
        zapId = arguments?.getString(ZAP_ID) ?: ""
        shareLinkBottomSheetData = arguments?.getParcelable(SHARE_LINK_BOTTOMSHEET_DATA)
        sharedZapMetaData = arguments?.getParcelable(SHARED_ZAP_META_DATA)

        shareSheetTitle.text = shareLinkBottomSheetData?.shareHeader
        shareSheetSubTitle.text = shareLinkBottomSheetData?.shareSubHeader
        Glide.with(this)
            .asBitmap()
            .load(sharedZapImage)
            .transform(CenterCrop(), RoundedCorners(40))
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(
                    resource: Bitmap,
                    transition: Transition<in Bitmap>?
                ) {
                    val blurBitmap = ImageUtil.blur(requireContext(), resource)
                    Glide.with(requireContext()).load(blurBitmap)
                        .into(background)
                    selectedZapAsBitmap = resource
                    selectedZapBlurredAsBitmap = blurBitmap

                    loadImageIntoShareView()
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                }
            })


    }

    private fun loadImageIntoShareView() {
        when (shareLinkBottomSheetData?.shareType) {
            ShareType.ZAPS -> {
                sharedImageDummy.visibility = View.INVISIBLE
                aiZapShareView.visibility = View.GONE
                profileShareView.visibility = View.GONE
                defaultZapShareView.visibility = View.VISIBLE
                imageOriginalZap.setImageBitmap(selectedZapAsBitmap)
                sharedZapMetaData?.let {
                    Glide.with(requireContext()).load(it.userImage).circleCrop()
                        .into(userImage)
                    name.text = it.userName
                    date.text = it.userUniversity
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        zapBackCount.setTextAppearance(R.style.Rubik14spWhiteNormal)
                    }

                    if ((it.zapBackCount ?: 0) > 0) {
                        zapBackCount.text =
                            resources.getString(R.string.zapping_this_text, it.zapBackCount)
                        zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.ic_zap_icon_active, 0, 0, 0
                        )
                    } else {
                        zapBackCount.visibility = View.GONE
                    }
                    it.topTwoReactionsUrl?.forEachIndexed { index, reactionUrl ->
                        when (index) {
                            0 -> {
                                reaction1.visibility = View.VISIBLE
                                Glide.with(requireContext()).load(reactionUrl).circleCrop()
                                    .into(reaction1)
                            }
                            1 -> {
                                reaction2.visibility = View.VISIBLE
                                Glide.with(requireContext()).load(reactionUrl).circleCrop()
                                    .into(reaction2)
                            }
                            else -> {

                            }
                        }
                    }
                }
                shareLinkBottomSheetData?.let {
                    zapHeaderbackgroundGradientDrawable(
                        containerLayout,
                        parseColorNonEmpty(it.backgroundBottomColor),
                        parseColorNonEmpty(it.backgroundTopColor)
                    )
                }
            }

            ShareType.AI_ZAP -> {
                sharedImageDummy.visibility = View.INVISIBLE
                aiZapShareView.visibility = View.VISIBLE
                profileShareView.visibility = View.GONE
                defaultZapShareView.visibility = View.GONE
                sharedImageAI.setImageBitmap(selectedZapAsBitmap)
                sharedImageAIBackground.setImageBitmap(selectedZapBlurredAsBitmap?.let {
                    ImageUtil.roundCornerOfBitmap(
                        it, 5
                    )
                })
                footer_caption.text = shareLinkBottomSheetData?.footerCaption
                base_caption.text = shareLinkBottomSheetData?.baseCaption


            }

            ShareType.PROFILE -> {
                sharedImageDummy.visibility = View.INVISIBLE
                aiZapShareView.visibility = View.GONE
                profileShareView.visibility = View.VISIBLE
                defaultZapShareView.visibility = View.GONE
                sharedImage.setImageBitmap(selectedZapAsBitmap)
            }


        }

    }

    private fun wireListener() {
        cross.setOnClickListener {
            dismiss()
        }
        instagramContainer.setOnClickListener {
            shareOnInstagramStory()
            logClickSharePlatform("instagram")
        }

        snapchatContainer.setOnClickListener {
            shareOnSnapchat()
            logClickSharePlatform("snapchat")

        }

        whatsappContainer.setOnClickListener {
            shareOnWhatsapp()
            logClickSharePlatform("whatsapp")

        }

        copyContainer.setOnClickListener {
            logClickSharePlatform("copy_link")
            copyInvite(1)
        }

        shareToContainer.setOnClickListener {
            logClickSharePlatform("native_share")
            openShareSheet()
        }

        saveToDeviceContainer.setOnClickListener {
            logClickSharePlatform("save_image")

            sharedZapViewAsBitmap = getBitmapFromViewUsingCanvas()
            sharedZapViewAsBitmap?.let { bitmap ->
                val filename = "savedZap_" + File.separator + System.currentTimeMillis() + ".jpg"
                ImageUtil.saveImageInGalleryAndGetUri(
                    requireContext(),
                    bitmap,
                    filename,
                    "turnip-zaps",
                    requireContext().contentResolver
                )
            }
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


    private fun getBitmapFromViewUsingCanvas(): Bitmap? {
        var bitmap: Bitmap? = null
        var view: View? = null
        when (shareLinkBottomSheetData?.shareType) {
            ShareType.ZAPS -> {
                view = defaultZapShareView
            }
            ShareType.AI_ZAP -> {
                view = aiZapShareView
            }
            ShareType.PROFILE -> {
                view = profileShareView
            }

        }
       return ImageUtil.getBitmapFromViewUsingCanvas(view)
//        bitmap =
//            Bitmap.createBitmap(view?.width ?: 1024, view?.height ?: 1024, Bitmap.Config.ARGB_8888)
//        val canvas = Canvas(bitmap)
//        view?.draw(canvas)
//        return bitmap
    }

    private fun copyInvite(shareSourceType: Int) {
        copyContainer.isEnabled = false
        copyIV.setImageResource(R.drawable.ic_copied_white_tranparent_20)
        copyTV.text = "Copied"
        val clipBoard = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText(
            "label",
            "${shareLinkBottomSheetData?.shareText}${shareLinkBottomSheetData?.shareUrl}?c=$shareSourceType"
        )
        clipBoard.setPrimaryClip(clipData)
    }

    private fun copyOnlyLink(shareSourceType: Int) {
        val clipBoard = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText(
            "label",
            "${shareLinkBottomSheetData?.shareUrl}?c=$shareSourceType"
        )
        clipBoard.setPrimaryClip(clipData)
    }

    private fun openShareSheet() {
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(
                Intent.EXTRA_TEXT,
                "${shareLinkBottomSheetData?.shareText}${shareLinkBottomSheetData?.shareUrl}?c=0"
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
//        val backgroundAssetUri = saveImageAndGetUri(
//            selectedZapAsBitmap,
//            "temp_share_image ${System.currentTimeMillis()}",
//            overlayFile,
//            requireContext().contentResolver
//        )
        sharedZapViewAsBitmap = getBitmapFromViewUsingCanvas()

        val backgroundAssetUri = ImageUtil.saveBitmapInCacheAndGetUri(
            requireContext(), sharedZapViewAsBitmap
        )

        val intent = Intent()
        intent.action = Intent.ACTION_SEND
        intent.putExtra(
            Intent.EXTRA_TEXT,
            "${shareLinkBottomSheetData?.shareText}${shareLinkBottomSheetData?.shareUrl}?c=2"
        )
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_STREAM, backgroundAssetUri)
        intent.type = "image/jpeg"
        intent.setPackage("com.whatsapp")
        startActivity(intent)

    }


    fun shareOnSnapchat() {
        copyOnlyLink(4)
        Toast.makeText(
            requireContext(),
            "Link copied. Attach it to your snap",
            Toast.LENGTH_LONG
        ).show()

        sharedZapViewAsBitmap = getBitmapFromViewUsingCanvas()

        val backgroundAssetUri = ImageUtil.saveBitmapInCacheAndGetUri(
            requireContext(), sharedZapViewAsBitmap
        )
        val intent = Intent()
        intent.action = Intent.ACTION_SEND
        intent.putExtra(
            Intent.EXTRA_TEXT,
            "${shareLinkBottomSheetData?.shareText}${shareLinkBottomSheetData?.shareUrl}?c=4"
        )
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_STREAM, backgroundAssetUri)
        intent.type = "image/jpeg"
        intent.setPackage("com.snapchat.android")
        startActivity(intent)

    }


    fun shareOnInstagramStory() {
        copyOnlyLink(7)
        Toast.makeText(
            requireContext(),
            "Link copied. Add it as a link sticker",
            Toast.LENGTH_LONG
        ).show()
        val intent = Intent("com.instagram.share.ADD_TO_STORY")
        val sourceApplication = "569783073972784" // Turnip application's FB ID
        intent.putExtra("source_application", sourceApplication)

        sharedZapViewAsBitmap = getBitmapFromViewUsingCanvas()

        val backgroundAssetUri = ImageUtil.saveBitmapInCacheAndGetUri(
            requireContext(), selectedZapBlurredAsBitmap
        )

        intent.setDataAndType(backgroundAssetUri, "image/*")

        val stickerAssetUri = ImageUtil.saveBitmapInCacheAndGetUri(
            requireContext(), sharedZapViewAsBitmap
        )

        intent.putExtra("interactive_asset_uri", stickerAssetUri)
        intent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION

        activity?.grantUriPermission(
            "com.instagram.android", stickerAssetUri, Intent.FLAG_GRANT_READ_URI_PERMISSION
        );

        val activity: Activity? = activity
        if (activity!!.packageManager.resolveActivity(intent, 0) != null) {
            activity!!.startActivityForResult(intent, 0)
        }

    }

    private fun logPageViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = "sharing_page")
    }

    private fun logClickShareEvent() {
        val listOfProperties = listOf<Pair<String, String>>(
            Pair("page_type", feedType),
            Pair("zap_id", zapId),
            Pair("share_type", shareLinkBottomSheetData?.shareType?.value ?: "")
        )
        ZapEventTrackerHelper(requireContext()).trackClickEventWithCustomProperties(
            "click_share", listOfProperties
        )
    }

    private fun logClickSharePlatform(platform: String) {
        val listOfProperties = listOf<Pair<String, String?>>(
            Pair("zap_id", zapId),
            Pair("platform", platform),
            Pair("share_type", shareLinkBottomSheetData?.shareType?.value ?: "")
        )
        ZapEventTrackerHelper(requireContext()).trackClickEventWithCustomProperties(
            "click_sharepage_platform", listOfProperties
        )
    }

    private fun logViewSharingPage() {

        val listOfProperties = listOf<Pair<String, String?>>(
            Pair("zap_id", zapId),
            Pair("referrer_page_type", feedType),
            Pair("share_type", shareLinkBottomSheetData?.shareType?.value ?: "")
        )
        ZapEventTrackerHelper(requireContext()).trackPageViewDurationWithCount(
            eventName = Analytics.TRACK_VIEW_SHARING_PAGE,
            startTime = pageViewTimeStamp,
            listOfProperties
        )
    }


    fun zapHeaderbackgroundGradientDrawable(
        view: View,
        @ColorInt startColor: Int,
        @ColorInt endColor: Int
    ) {
        val h = view.height.toFloat()
        val shapeDrawable = GradientDrawable()
        shapeDrawable.shape = GradientDrawable.RECTANGLE
        shapeDrawable.cornerRadii = floatArrayOf(
            TurnipBaseZapView.ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
            TurnipBaseZapView.ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
            TurnipBaseZapView.ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
            TurnipBaseZapView.ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
            TurnipBaseZapView.ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
            TurnipBaseZapView.ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
            TurnipBaseZapView.ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
            TurnipBaseZapView.ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT
        )
//        shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT
        shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT;
        shapeDrawable.orientation = GradientDrawable.Orientation.TOP_BOTTOM
        shapeDrawable.colors = intArrayOf(startColor, endColor, endColor, endColor, endColor)
        view.background = shapeDrawable
    }

    companion object {
        const val TAG = "ShareLinkBottomSheet"
        const val SHARED_ZAP_IMAGE_URL = "SHARED_ZAP_IMAGE_URL"
        const val SHARE_LINK_BOTTOMSHEET_DATA = "share_link_bottomsheet_data"
        const val SHARED_ZAP_META_DATA = "SHARED_ZAP_META_DATA"
        const val FEED_TYPE = "FEED_TYPE"
        const val ZAP_ID = "ZAP_ID"
        fun newInstance(
            selectedZapImageUrl: String?,
            shareLinkBottomSheetData: ShareLinkBottomSheetData,
            sharedZapMetaData: SharedZapMetaData? = null,
            feedType: ZapContainerFragment.Companion.ZapFeedType,
            zapId: String?,
        ) = ShareLinkBottomSheet().apply {
            arguments = Bundle().apply {
                putString(SHARED_ZAP_IMAGE_URL, selectedZapImageUrl)
                putString(FEED_TYPE, feedType.feedType)
                putString(ZAP_ID, zapId)
                putParcelable(SHARE_LINK_BOTTOMSHEET_DATA, shareLinkBottomSheetData)
                putParcelable(SHARED_ZAP_META_DATA, sharedZapMetaData)
            }
        }
    }

    fun isBottomSheetVisible():Boolean{
        return isVisible
    }
}