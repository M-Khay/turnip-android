package com.rooms.ui.widget.zapView

import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Resources
import android.graphics.Point
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TurnipZapBackViewBinding
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.rooms.network.data.zap2.ZapBackCountDetails
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.zap.AllZapListFragment
import com.rooms.util.DateTimeUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Constants.USER_ID
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*

class TurnipZapbackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle) {

    private val binding: TurnipZapBackViewBinding
//    var zapDetails: ZapDetails? = null

    private var zapBackWidth: Int = 0
    private var originalZapWidth: Int = 0

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.turnip_zap_back_view,
            this,
            true
        )
    }

    override fun getBinding(): TurnipZapBackViewBinding {
        return binding
    }

    override fun getLayout(): View {
        return binding.root
    }


    override fun drawZap(zapDetails: ZapDetails) {
        val zapBackDetails = zapDetails as ZapBackDetails

        binding.name.text = zapBackDetails.userUsername
        binding.date.text = DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(zapBackDetails.timestamp)

        Glide.with(context).load(zapBackDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)

        binding.zapBack.visibility = View.VISIBLE



        if (zapBackDetails.parentZapId != null) {
            binding.zappedUsername.text = zapBackDetails.parentZapId.userUsername
            Glide.with(context).load(zapBackDetails.parentZapId.userProfilePic)
                .circleCrop()
                .into(binding.zappedUserImage)

            if (zapBackDetails.parentZapId.deleted == false) {
                Glide.with(context).load(zapBackDetails.parentZapId.imageUrl)
                    .transform(CenterCrop(), RoundedCorners(48))
                    .into(binding.originalZap)
            } else {
                Glide.with(context).load(R.drawable.ic_deleted_zap_back)
                    .transform(RoundedCorners(48))
                    .into(binding.originalZap)
            }
        }

        val density = Resources.getSystem().displayMetrics.density
//
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val display = windowManager.getDefaultDisplay();
        val size = Point();

        display.getSize(size);
        var width = size.x

        width = (width - 32 * density).toInt()

        val initialZapBackWidth = (width * .70).toInt()
        val initialOriginalZapWidth = (width * .36).toInt()
//
        zapBack.layoutParams.width = initialZapBackWidth
        originalZap.layoutParams.width = initialOriginalZapWidth


        originalZapWidth = binding.originalZap.layoutParams.width
        zapBackWidth = binding.zapBack.layoutParams.width
        zapBack.setOnClickListener {
//            val density = Resources.getSystem().displayMetrics.density
//
            val zapBackNewlength = zapBackWidth
            val zapNewlength = originalZapWidth
//            val zapBackcurrentLayoutParams = zapBack.layoutParams as ConstraintLayout.LayoutParams
//
//
            slideView(it, it.layoutParams.width, zapBackNewlength.toInt())
            slideView(originalZap, originalZap.layoutParams.width, zapNewlength.toInt())

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                zapBackContainer.elevation = 2f
                originZapContainer.elevation = 1f
            }
            binding.viewOriginalZap.visibility = View.GONE

        }

        originalZap.setOnClickListener {
            Handler(
                Looper.getMainLooper()
            ).postDelayed({
                if (it.layoutParams.height > 120) {
                    binding.viewOriginalZap.visibility = View.VISIBLE
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        binding.viewOriginalZap.elevation = 5f
                    }
                }
            }, 1000)
//
            val zapBackNewlength = zapBackWidth
            val zapNewlength = originalZapWidth

            slideView(it, it.layoutParams.width, zapBackNewlength.toInt())
            slideView(zapBack, zapBack.layoutParams.width, zapNewlength.toInt())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                originZapContainer.elevation = 2f
                zapBackContainer.elevation = 1f
            }
        }

        if (zapBackDetails.deleted == false) {
            Glide.with(context).load(zapBackDetails.imageThumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(48))
                .into(binding.zapBack)

            Glide.with(context).load(zapBackDetails.imageUrl)
                .transform(CenterCrop(), RoundedCorners(48))
                .into(binding.zapBack)
            if (zapDetails.userId == Prefs.getString(USER_ID))
                binding.zapOptions.visibility = View.VISIBLE
            else {
                binding.zapOptions.visibility = View.GONE

            }

            binding.zapOptions.setOnClickListener {
                if (deleteZapContainer.visibility == View.VISIBLE) {
                    deleteZapContainer.visibility = View.GONE
                } else {
                    deleteZapContainer.visibility = View.VISIBLE
                }
            }
            binding.postZapBack.visibility = View.VISIBLE
        } else if (zapBackDetails.deleted == true) {
            Glide.with(context).load(R.drawable.ic_deleted_zap_back)
                .transform(RoundedCorners(48))
                .into(binding.zapBack)
//            binding.zapBack.setBackgroundResource(R.drawable.ic_deleted_zap_back)
            binding.postZapBack.visibility = View.GONE
        }
        fetchZapBackCounts(zapBackDetails)
    }


    private fun fetchZapBackCounts(data: ZapDetails) {
        if (data.clubId != null && data._id != null)
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getZapBackCounts(
                clubId = data.clubId, zapId = data._id,
                zapBackCountOnCompleteListener
            )
    }

    private val zapBackCountOnCompleteListener: OnCompleteListener<DataSnapshot> =
        OnCompleteListener<DataSnapshot> { zapBackDetails ->
            try {
                zapBackDetails.result?.getValue(ZapBackCountDetails::class.java)?.let { info ->

                    if (info.zapBackCount > 0) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            binding.zapBackCount.setTextAppearance(R.style.Rubik14spWhiteNormal)
                        }
                        if (info.zapBackCount == 1) {
                            binding.zapBackCount.text = " ${info.zapBackCount.toString()} zap "
                        } else {
                            binding.zapBackCount.text = " ${info.zapBackCount.toString()} zaps "
                        }
                        binding.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.ic_zap_icon_active,
                            0,
                            0,
                            0
                        )

                    } else {
                        binding.zapBackCount.text = "No Zaps Yet"
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            binding.zapBackCount.setTextAppearance(R.style.Rubik14spGreyMediumNormal)
                        }
                        binding.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.ic_zap_icon_inactive,
                            0,
                            0,
                            0
                        )

                    }
                }
            } catch (e: java.lang.Exception) {
//                Log.e(TAG, "populateSelectedResponseForPollId: ", e)
            }
        }

    fun slideView(
        view: View,
        initialLength: Int,
        finalLength: Int
    ) {

        val slideAnimator = ValueAnimator
            .ofInt(initialLength, finalLength)
            .setDuration(500);

        /* We use an update listener which listens to each tick
         * and manually updates the height of the view  */

        slideAnimator.addUpdateListener {
            val value = it.getAnimatedValue() as Int
            view.getLayoutParams().height = value;
            view.getLayoutParams().width = value;
            view.requestLayout();
        }

        /*  We use an animationSet to play the animation  */

        val animationSet = AnimatorSet()
        animationSet.setInterpolator(AccelerateDecelerateInterpolator());
        animationSet.play(slideAnimator);
        animationSet.start()
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            AllZapListFragment().apply {
            }
    }

}