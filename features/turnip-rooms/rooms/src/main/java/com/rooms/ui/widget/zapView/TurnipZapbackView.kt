package com.rooms.ui.widget.zapView

import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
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
import kotlinx.android.synthetic.main.tp_parent_zap_view.view.*
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.deleteZapContainer
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.originalZap

class TurnipZapbackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle) {

    private val binding: TurnipZapBackViewBinding
//    var zapDetails: ZapDetails? = null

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
//        this.zapDetails = zapDetails

        binding.name.text = zapBackDetails.userUsername
        binding.date.text = DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(zapBackDetails.timestamp)

        Glide.with(context).load(zapBackDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)

        if (zapBackDetails.imageUrl == null) {
            binding.zapBack.visibility = View.INVISIBLE
            binding.zapBackLoader.visibility = View.VISIBLE
        } else {
            binding.zapBack.visibility = View.VISIBLE
            binding.zapBackLoader.visibility = View.GONE
            Glide.with(context).load(zapBackDetails.imageThumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(48))
                .into(binding.zapBack)

            Glide.with(context).load(zapBackDetails.imageUrl)
                .transform(CenterCrop(), RoundedCorners(48))
                .into(binding.zapBack)
        }

        if (zapBackDetails.parentZapId != null) {
            binding.zappedUsername.text = zapBackDetails.parentZapId.userUsername
            Glide.with(context).load(zapBackDetails.parentZapId.userProfilePic)
                .circleCrop()
                .into(binding.zappedUserImage)

            Glide.with(context).load(zapBackDetails.parentZapId.imageUrl)
                .transform(CenterCrop(), RoundedCorners(48))
                .into(binding.originalZap)
        }


        zapBack.setOnClickListener {
            val density = Resources.getSystem().displayMetrics.density
            val  zapBackNewlength = 240*density
            val  zapNewlength = 120*density

            slideView(it,it.layoutParams.height,zapBackNewlength.toInt())
            slideView(originalZap,originalZap.layoutParams.height,zapNewlength.toInt())

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                zapBack.elevation = 2f
                originalZap.elevation = 1f
            }
            binding.viewOriginalZap.visibility = View.GONE

        }

        originalZap.setOnClickListener {
            Handler(
                Looper.getMainLooper()).postDelayed({
                    binding.viewOriginalZap.visibility = View.VISIBLE
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    binding.viewOriginalZap.elevation = 5f
                }
            },1000)

            val density = Resources.getSystem().displayMetrics.density
            val  zapBackNewlength = 240*density
            val  zapNewlength = 120*density

            slideView(it,it.layoutParams.height,zapBackNewlength.toInt())
            slideView(zapBack,zapBack.layoutParams.height,zapNewlength.toInt())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                originalZap.elevation = 2f
                zapBack.elevation = 1f
            }
        }

        if (zapDetails.userId == Prefs.getString(USER_ID))
            binding.zapOptions.visibility = View.VISIBLE
        else{
            binding.zapOptions.visibility = View.GONE

        }

        binding.zapOptions.setOnClickListener {
            if(deleteZapContainer.visibility == View.VISIBLE){
                deleteZapContainer.visibility= View.GONE
            }else{
                deleteZapContainer.visibility= View.VISIBLE
            }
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
                        binding.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_zap_icon_active,0,0,0)

                    } else {
                        binding.zapBackCount.text = "No Zaps Yet"
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            binding.zapBackCount.setTextAppearance(R.style.Rubik14spGreyMediumNormal)
                        }
                        binding.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_zap_icon_inactive,0,0,0)

                    }
                }
            } catch (e: java.lang.Exception) {
//                Log.e(TAG, "populateSelectedResponseForPollId: ", e)
            }
        }

    fun slideView( view : View,
                   initialLength : Int,
                   finalLength : Int) {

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

        val animationSet =  AnimatorSet()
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