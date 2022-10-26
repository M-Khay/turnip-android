package gg.turnip.chat.ui.widgets

import android.app.Activity
import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.TransitionDrawable
import android.os.Build
import android.os.Looper
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.databinding.SbViewOtherFileImageMessageComponentBinding
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.chat.util.MessageCommonUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.MessageStatus


class OtherImageFileMessageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_file_style
) : GroupChannelMessageView(context, attrs, defStyle) {

    companion object {
        val TAG: String = OtherImageFileMessageView::class.java.name
    }
    private var attached: Boolean = false
    private var binding: SbViewOtherFileImageMessageComponentBinding? = null
    override fun getBinding(): SbViewOtherFileImageMessageComponentBinding {
        return binding!!
    }

    override fun getLayout(): View {
        return binding!!.getRoot()
    }

    private fun init(context: Context, attrs: AttributeSet?, defStyle: Int) {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.sb_view_other_file_image_message_component,
            this,
            true
        )
    }

    override fun drawMessage(message: RoomChatMessage, replyToMessage: RoomChatMessage?) {
//        binding!!.userName.text = message.sender
        MessageCommonUtil.getUserDisplayName(context,message.role,message.sender,binding?.userName!!)

        var screenWidthDp = resources.displayMetrics.run { widthPixels }
        screenWidthDp -= 324
        val screenHeightDp = resources.displayMetrics.run { heightPixels }
        val imageWidth = message.objectProperties?.width ?: 0
        var imageHeight = message.objectProperties?.height ?: 0

        if (imageWidth > screenWidthDp) {
            val factor: Float = (imageWidth.toFloat() / screenWidthDp).toFloat()
            val scaledHeight = (imageHeight.toFloat() / factor.toFloat()).toFloat()
            binding!!.ivSentImage.layoutParams.width = screenWidthDp + 20
            binding!!.ivSentImage.layoutParams.height = scaledHeight.toInt() + 40
            binding!!.message.layoutParams.width = screenWidthDp + 20
//            binding!!.message.layoutParams.height = scaledHeight.toInt() + 40
            binding!!.ivThumbnailIcon.layoutParams.width = screenWidthDp + 20
            binding!!.ivThumbnailIcon.layoutParams.height = scaledHeight.toInt() + 40
            binding!!.ivSentImage.visibility = View.GONE

        } else {
            binding!!.ivSentImage.layoutParams.width = imageWidth
            binding!!.ivSentImage.layoutParams.height = imageHeight
            binding!!.message.layoutParams.width = imageWidth
//            binding!!.message.layoutParams.height = imageHeight
        }

        if(message.isPreviousMine){
            binding!!.userImage.visibility = View.INVISIBLE
            binding!!.userName.visibility = View.GONE
            binding!!.timeStamp.visibility = View.GONE
            val layoutParams =   binding!!.messageParentView.layoutParams as FrameLayout.LayoutParams
            layoutParams.topMargin = MessageCommonUtil.dpFormat(context,4)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                binding!!.sentImageContainer.background =
                    if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else context.getDrawable(
                        R.drawable.background_rounded_corner_10dp_gray_black
                    )
                binding!!.ivSentImage.background =
                    if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else context.getDrawable(
                        R.drawable.background_rounded_corner_10dp_gray_black
                    )
                binding!!.ivThumbnailIcon.background =
                    if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else context.getDrawable(
                        R.drawable.background_rounded_corner_10dp_gray_black
                    )

                if(!message.replyToMessageId.isNullOrEmpty()) {
                    binding!!.replyToMessageView.background = context.getDrawable(R.drawable.chat_reply_bubble_background_black_with_grey_border_rounded)
                }
            }
        }else{
            binding!!.userImage.visibility = View.VISIBLE
            binding!!.userName.visibility = View.VISIBLE
            binding!!.timeStamp.visibility = View.VISIBLE
            val layoutParams =   binding!!.messageParentView.layoutParams as FrameLayout.LayoutParams
            layoutParams.topMargin = MessageCommonUtil.dpFormat(context,12)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                binding!!.sentImageContainer.background = if(message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_highlight) else context.getDrawable(R.drawable.chat_bubble_background_grey_black)
                binding!!.ivSentImage.background = if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else context.getDrawable(R.drawable.chat_bubble_background_grey_black)
                binding!!.ivThumbnailIcon.background = if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else context.getDrawable(R.drawable.chat_bubble_background_grey_black)

                if(!message.replyToMessageId.isNullOrEmpty()) {
                    binding!!.replyToMessageView.background = context.getDrawable(R.drawable.chat_reply_bubble_background_black_with_grey_border)

                    binding!!.sentImageContainer.background =
                        if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else context.getDrawable(
                            R.drawable.background_rounded_corner_10dp_gray_black
                        )
                    binding!!.ivSentImage.background =
                        if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else context.getDrawable(
                            R.drawable.background_rounded_corner_10dp_gray_black
                        )
                    binding!!.ivThumbnailIcon.background =
                        if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else context.getDrawable(
                            R.drawable.background_rounded_corner_10dp_gray_black
                        )
                }
            }
        }

        binding!!.ivSentImage.requestLayout();
        binding!!.ivThumbnailIcon.requestLayout();

        binding?.let{
            if(!message.replyToMessageId.isNullOrEmpty() && replyToMessage != null){
                Log.d(OtherVideoFileMessageView.TAG, "reply message not null for message: $message")
                it.replyToMessageView.run {
                    drawPreview(replyToMessage)
                    visibility = View.VISIBLE
                    requestLayout()
                    Log.d(
                        OtherVideoFileMessageView.TAG,
                        "Enable Reply Highlight View for message: $message"
                    )
                }

                val layoutParams = binding!!.sentImageContainer.layoutParams as ConstraintLayout.LayoutParams
                layoutParams.topMargin = MessageCommonUtil.dpFormat(context, -8)
            } else {
                Log.d(
                    OtherVideoFileMessageView.TAG,
                    "Disabled Reply Highlight View for message: $message"
                )
                val layoutParams = binding!!.sentImageContainer.layoutParams as ConstraintLayout.LayoutParams
                layoutParams.topMargin = MessageCommonUtil.dpFormat(context, 0)

                it.replyToMessageView.visibility = View.GONE
            }
        }
        Log.d(
            "OriginalSize ImageView",
            "${message.pushKey} ${binding!!.ivSentImage.width} ${binding!!.ivSentImage.height}"
        )
        Log.d("OriginalSize max ", "${screenWidthDp} ${screenHeightDp}")

        Log.d(
            "OriginalSize stored",
            "${message.objectProperties?.width} ${message.objectProperties?.height}"
        )


        Glide.with(binding!!.userImage.context).load(message.profilePic)
            .transform(CenterCrop(), RoundedCorners(56))
            .error(
                Glide.with(binding!!.userImage.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(56))
            )
            .into(binding!!.userImage)

        if(message.message.isNotEmpty()){
            binding!!.message.visibility = View.VISIBLE
            binding!!.message.text = message.message
        }


        when (message.status) {
            MessageStatus.FAILED.value -> {
                binding!!.pbImageLoading.visibility = View.GONE
                binding!!.ivSentImage.visibility = View.INVISIBLE
                binding!!.ivThumbnailIcon.visibility = View.VISIBLE
                binding!!.tvRetry.visibility = View.VISIBLE
            }
            MessageStatus.SENDING.value -> {
                binding!!.pbImageLoading.visibility = View.VISIBLE
                binding!!.ivThumbnailIcon.visibility = View.VISIBLE
                binding!!.tvRetry.visibility = View.GONE
                Glide.with(context).load(message?.objectProperties?.localUri)
                    .into(binding!!.ivThumbnailIcon)

            }
            else -> {
                binding!!.pbImageLoading.visibility = View.VISIBLE
                binding!!.ivThumbnailIcon.visibility = View.VISIBLE
                binding!!.tvRetry.visibility = View.GONE
                // only fetch for image if it has not been deleted.
                if (message.deleted.not())
                    TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                        ?.getImageMessageData(
                            message.roomId,
                            message.clubId,
                            message.objectKey,
                            imageDataValueEventListener
                        )
            }
        }
        if (message.deleted) {
            binding!!.message.text = binding!!.message.context.getString(R.string.message_deleted)
            binding!!.message.visibility = View.VISIBLE
            binding!!.ivSentImage.visibility = View.GONE
            binding!!.pbImageLoading.visibility = View.GONE
            binding!!.tvRetry.visibility = View.GONE
            binding!!.ivThumbnailIcon.visibility = View.GONE
        } else {
            binding!!.ivSentImage.visibility = View.INVISIBLE
        }
        binding!!.timeStamp.text = DateTimeUtil.getChatMessageTimeStamp(message.clientTimestamp)
        binding!!.rvEmojiReactionList.visibility = if(message?.reactions != null ) View.VISIBLE else View.GONE

        animateHighLight(message.highlightMessage)
    }

    private fun animateHighLight(animate: Boolean) {
        if (animate) {
            Log.d(OtherUserMessageView.TAG, "Animation started")
            /*val animationDrawable = binding!!.message.background as AnimationDrawable
            animationDrawable.start()*/
            val transitionDrawable = binding!!.sentImageContainer.background as TransitionDrawable
            val transitionDrawable2 = binding!!.ivSentImage.background as TransitionDrawable
            val transitionDrawable3 = binding!!.ivThumbnailIcon.background as TransitionDrawable
            postDelayed({
                transitionDrawable.startTransition(800)
                transitionDrawable2.startTransition(800)
                transitionDrawable3.startTransition(800)
            }, 300)
        }
    }

    private val imageDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: ImageChatMessageData? =
                    snapshot.getValue(ImageChatMessageData::class.java)


                if(isValidContextForGlide(context)){
                    Glide.with(context).load(data?.thumbnailUrl?.split("?")?.get(0))
                        .into(binding!!.ivThumbnailIcon)

                    android.os.Handler(Looper.getMainLooper()).post {
                        Glide.with(context).load(data?.imageUrl?.split("?")?.get(0))
                            .error(R.drawable.ic_turnip_icon_rounded)
                            .listener(object : RequestListener<Drawable> {
                                override fun onLoadFailed(
                                    e: GlideException?,
                                    model: Any?,
                                    target: Target<Drawable>?,
                                    isFirstResource: Boolean
                                ): Boolean {
                                    Log.d("Error", "&{e.message}")
                                    return true
                                }

                                override fun onResourceReady(
                                    resource: Drawable?,
                                    model: Any?,
                                    target: Target<Drawable>?,
                                    dataSource: DataSource?,
                                    isFirstResource: Boolean
                                ): Boolean {
                                    binding!!.ivSentImage.visibility = View.VISIBLE
                                    binding!!.pbImageLoading.visibility = View.INVISIBLE
                                    binding!!.ivSentImage.setImageDrawable(resource)
                                    return false
                                }
                            })
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .into(binding!!.ivSentImage).getSize { width, height ->
                                Log.d("OriginalSize image", "$width $height")
                            }
                    }
                }

            } catch (e: Exception) {

                }
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }



    fun   isValidContextForGlide( context :Context) : Boolean{
        if (context is Activity) {
            if (context.isDestroyed || context.isFinishing) {
                return false;
            }
        }
        return true;
    }


    init {
        init(context, attrs, defStyle)
    }
}