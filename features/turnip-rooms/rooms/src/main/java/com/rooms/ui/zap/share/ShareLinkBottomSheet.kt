package com.rooms.ui.zap.share

import android.app.Activity
import android.app.Dialog
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.annotation.ColorInt
import by.kirich1409.viewbindingdelegate.viewBinding
import com.appsflyer.AFInAppEventType
import com.appsflyer.AppsFlyerLib
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetShareLinkBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.JsonParser
import com.rooms.network.data.zap.invite.ShareLinkBottomSheetData
import com.rooms.network.data.zap.invite.ShareType
import com.rooms.network.data.zap.invite.SharedZapMetaData
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.invite.MyBroadCastReveicer
import com.rooms.ui.zap.widgets.TurnipBaseZapView
import com.rooms.util.Analytics
import com.rooms.util.ImageUtil
import com.turnipstyle.UiUtil.parseColorNonEmpty
import gg.turnip.streamer.utils.Log
import jp.wasabeef.glide.transformations.BlurTransformation
import net.rbague.screenshotcallback.ScreenshotObserver
import java.io.File


class ShareLinkBottomSheet : BottomSheetDialogFragment(R.layout.bottomsheet_share_link) {

    private var feedType: String = ""
    private var zapId: String = ""
    private var pageViewTimeStamp: kotlin.Long? = 0L
    var selectedZapBlurredAsBitmap: Bitmap? = null
    var sharedZapImageUrl : String? = null
    var sharedZapViewAsBitmap: Bitmap? = null

    var shareLinkBottomSheetData: ShareLinkBottomSheetData? = null
    var sharedZapMetaData: SharedZapMetaData? = null
    private var mObserver: ScreenshotObserver? = null

    private val binding: BottomsheetShareLinkBinding by viewBinding(BottomsheetShareLinkBinding::bind)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListener()
        setupUI()
        logPageViewEvent()
        Log.d("ShareLinkBottomSheet",resources.getDimension(R.dimen.flexible_16_dp_twice_on_h740dp).toString())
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
            shareLinkBottomSheetData?.shareType?.value ?: "",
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
        binding.sharedImageDummy.visibility = View.VISIBLE

         sharedZapImageUrl = arguments?.getString(SHARED_ZAP_IMAGE_URL)
        feedType = arguments?.getString(FEED_TYPE) ?: ""
        zapId = arguments?.getString(ZAP_ID) ?: ""
        shareLinkBottomSheetData = arguments?.getParcelable(SHARE_LINK_BOTTOMSHEET_DATA)
        sharedZapMetaData = arguments?.getParcelable(SHARED_ZAP_META_DATA)

        binding.shareSheetTitle.text = shareLinkBottomSheetData?.shareHeader
        binding.shareSheetSubTitle.text = shareLinkBottomSheetData?.shareSubHeader
        loadImageIntoShareView()
        Glide.with(requireContext()).load(sharedZapImageUrl)
            .transform(CenterCrop(), RoundedCorners(40),
                BlurTransformation(25,5))
            .into(binding.background)
        Glide.with(this)
            .asBitmap()
            .load(sharedZapImageUrl)
            .transform(CenterCrop(), RoundedCorners(40))
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(
                    resource: Bitmap,
                    transition: Transition<in Bitmap>?
                ) {
                    val blurBitmap = ImageUtil.blur(requireContext(), resource)
                    selectedZapBlurredAsBitmap = blurBitmap
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                }
            })
    }

    private fun loadImageIntoShareView() {
        when (shareLinkBottomSheetData?.shareType) {
            ShareType.ZAPS -> {
                binding.sharedImageDummy.visibility = View.INVISIBLE
                binding.aiZapShareView.root.visibility = View.GONE
                binding.profileShareView.root.visibility = View.GONE
                binding.defaultZapShareView.root.visibility = View.VISIBLE
                Glide.with(this).load(sharedZapImageUrl)
                    .transform(CenterCrop(), RoundedCorners(40))
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(binding.defaultZapShareView.imageOriginalZap)
                sharedZapMetaData?.let {
                    Glide.with(requireContext()).load(it.userImage).circleCrop()
                        .into(binding.defaultZapShareView.userImage)
                    binding.defaultZapShareView.name.text = it.userName
                    binding.defaultZapShareView.date.text = it.userUniversity
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        binding.defaultZapShareView.zapBackCount.setTextAppearance(R.style.Rubik14spWhiteNormal)
                    }

                    if ((it.zapBackCount ?: 0) > 0) {
                        binding.defaultZapShareView.zapBackCount.text =
                            resources.getString(R.string.zapping_this_text, it.zapBackCount)
                        binding.defaultZapShareView.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.ic_zap_icon_active, 0, 0, 0
                        )
                    } else {
                        binding.defaultZapShareView.zapBackCount.visibility = View.GONE
                    }
                    it.topTwoReactionsUrl?.forEachIndexed { index, reactionUrl ->
                        when (index) {
                            0 -> {
                                binding.defaultZapShareView.reaction1.visibility = View.VISIBLE
                                Glide.with(requireContext()).load(reactionUrl).circleCrop()
                                    .into(binding.defaultZapShareView.reaction1)
                            }

                            1 -> {
                                binding.defaultZapShareView.reaction2.visibility = View.VISIBLE
                                Glide.with(requireContext()).load(reactionUrl).circleCrop()
                                    .into(binding.defaultZapShareView.reaction2)
                            }

                            else -> {

                            }
                        }
                    }
                }
                shareLinkBottomSheetData?.let {
                    zapHeaderbackgroundGradientDrawable(
                        binding.defaultZapShareView.containerLayout,
                        parseColorNonEmpty(it.backgroundBottomColor),
                        parseColorNonEmpty(it.backgroundTopColor)
                    )
                }
            }

            ShareType.AI_ZAP -> {
                binding.sharedImageDummy.visibility = View.INVISIBLE
                binding.aiZapShareView.root.visibility = View.VISIBLE
                binding.profileShareView.root.visibility = View.GONE
                binding.defaultZapShareView.root.visibility = View.GONE
                binding.setAsWhastappDpContainer.visibility = View.VISIBLE
                Glide.with(requireContext()).load(sharedZapImageUrl)
                    .transform(CenterCrop(), RoundedCorners(40),
                        BlurTransformation(25,5))
                    .into(binding.aiZapShareView.sharedImageAIBackground)
                Glide.with(this).load(sharedZapImageUrl)
                    .transform(CenterCrop(), RoundedCorners(40))
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(binding.aiZapShareView.sharedImageAI)
                binding.aiZapShareView.footerCaption.text = shareLinkBottomSheetData?.footerCaption
                binding.aiZapShareView.baseCaption.text = shareLinkBottomSheetData?.baseCaption

            }

            ShareType.PROFILE -> {
                binding.sharedImageDummy.visibility = View.INVISIBLE
                binding.aiZapShareView.root.visibility = View.GONE
                binding.profileShareView.root.visibility = View.VISIBLE
                binding.defaultZapShareView.root.visibility = View.GONE
                Glide.with(this).load(sharedZapImageUrl)
                    .transform(CenterCrop(), RoundedCorners(40))
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(binding.profileShareView.sharedImage)
            }


            else -> {}
        }

    }

    private fun wireListener() {
        binding.setAsWhastappDpContainer.setOnClickListener {
            setAsWhatsAppDp()
            logClickSharePlatform("whatsapp_dp")
        }
        binding.cross.setOnClickListener {
            dismiss()
        }
        binding.instagramContainer.setOnClickListener {
            shareOnInstagramStory()
            logClickSharePlatform("instagram")
        }

        binding.snapchatContainer.setOnClickListener {
            shareOnSnapchat()
            logClickSharePlatform("snapchat")

        }

        binding.whatsappContainer.setOnClickListener {
            shareOnWhatsapp()
            logClickSharePlatform("whatsapp")

        }

        binding.copyContainer.setOnClickListener {
            logClickSharePlatform("copy_link")
            copyInvite(1)
        }

        binding.shareToContainer.setOnClickListener {
            logClickSharePlatform("native_share")
            openShareSheet()
        }

        binding.saveToDeviceContainer.setOnClickListener {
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
                view = binding.defaultZapShareView.root
            }

            ShareType.AI_ZAP -> {
                view = binding.aiZapShareView.root
            }

            ShareType.PROFILE -> {
                view = binding.profileShareView.root
            }

            else -> {}
        }
        return ImageUtil.getBitmapFromViewUsingCanvas(view)
//        bitmap =
//            Bitmap.createBitmap(view?.width ?: 1024, view?.height ?: 1024, Bitmap.Config.ARGB_8888)
//        val canvas = Canvas(bitmap)
//        view?.draw(canvas)
//        return bitmap
    }

    private fun copyInvite(shareSourceType: Int) {
        binding.copyContainer.isEnabled = false
        binding.copyIV.setImageResource(R.drawable.ic_copied_white_tranparent_20)
        binding.copyTV.text = "Copied"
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
//        sharedZapViewAsBitmap = getBitmapFromViewUsingCanvas()
//
//        val backgroundAssetUri = ImageUtil.saveBitmapInCacheAndGetUri(
//            requireContext(), sharedZapViewAsBitmap
//        )
        val intent = Intent()
        intent.action = Intent.ACTION_SEND
        intent.putExtra(
            Intent.EXTRA_TEXT,
            "${shareLinkBottomSheetData?.shareText}${shareLinkBottomSheetData?.shareUrl}?c=2"
        )
        intent.type = "text/plain"
//        intent.putExtra(Intent.EXTRA_STREAM, backgroundAssetUri)
//        intent.type = "image/jpeg"
        intent.setPackage("com.whatsapp")
        startActivity(intent)
    }

    fun setAsWhatsAppDp() {
        try {
            sharedZapViewAsBitmap = getBitmapFromViewUsingCanvas()
            val backgroundAssetUri = ImageUtil.saveBitmapInCacheAndGetUri(
                requireContext(), sharedZapViewAsBitmap
            )
            val intent = Intent(Intent.ACTION_ATTACH_DATA)
            intent.setDataAndType(backgroundAssetUri, "image/*")
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            intent.putExtra(Intent.EXTRA_STREAM, backgroundAssetUri)
            intent.setPackage("com.whatsapp")
            startActivity(intent)
        } catch (exception: Exception) {

        }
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


    private fun logClickSharePlatform(platform: String) {
        val listOfProperties = listOf<Pair<String, String?>>(
            Pair("zap_id", zapId),
            Pair("platform", platform),
            Pair("share_type", shareLinkBottomSheetData?.shareType?.value ?: "")
        )
        ZapEventTrackerHelper(requireContext()).trackClickEventWithCustomProperties(
            "click_sharepage_platform", listOfProperties
        )

        val eventParameters2: MutableMap<String, Any> = HashMap()
        eventParameters2["platform"] = platform // Platform used to post shares
        AppsFlyerLib.getInstance().logEvent(requireContext(), AFInAppEventType.SHARE, eventParameters2);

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

    fun isBottomSheetVisible(): Boolean {
        return isVisible
    }
}