package gg.turnip.chat.ui.widgets

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Looper
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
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
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.MessageStatus


class OtherImageFileMessageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_file_style
) : GroupChannelMessageView(context, attrs, defStyle) {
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

    override fun drawMessage(message: RoomChatMessage) {
//        boolean sendingState = message.getSendingStatus() == BaseMessage.SendingStatus.SUCCEEDED;
//        boolean hasReaction = message.getReactions() != null && message.getReactions().size() > 0;
//        boolean showProfile = messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE || messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL;
//        boolean showNickname = (messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE || messageGroupType == MessageGroupType.GROUPING_TYPE_HEAD) && !MessageUtils.hasParentMessage(message);
//
//        binding.ivProfileView.setVisibility(showProfile ? View.VISIBLE : View.INVISIBLE);
//        binding.tvNickname.setVisibility(showNickname ? View.VISIBLE : View.GONE);
//        binding.emojiReactionListBackground.setVisibility(hasReaction ? View.VISIBLE : View.GONE);
//        binding.rvEmojiReactionList.setVisibility(hasReaction ? View.VISIBLE : View.GONE);
//        binding.tvSentAt.setVisibility((sendingState && (messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE)) ? View.VISIBLE : View.GONE);
//        binding.tvSentAt.setText(DateUtils.formatTime(getContext(), message.getCreatedAt()));
//
//        ViewUtils.drawNickname(binding.tvNickname, message);
//        ViewUtils.drawReactionEnabled(binding.rvEmojiReactionList, channel);
//        ViewUtils.drawProfile(binding.ivProfileView, message);
//        ViewUtils.drawThumbnail(binding.ivThumbnail, (FileMessage) message);
//        ViewUtils.drawThumbnailIcon(binding.ivThumbnailIcon, (FileMessage) message);

//        int paddingTop = getResources().getDimensionPixelSize((messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType == MessageGroupType.GROUPING_TYPE_BODY) ? R.dimen.sb_size_1 : R.dimen.sb_size_8);
//        int paddingBottom = getResources().getDimensionPixelSize((messageGroupType == MessageGroupType.GROUPING_TYPE_HEAD || messageGroupType == MessageGroupType.GROUPING_TYPE_BODY) ? R.dimen.sb_size_1 : R.dimen.sb_size_8);
//        binding.root.setPadding(binding.root.getPaddingLeft(), paddingTop, binding.root.getPaddingRight(), paddingBottom);

//        ViewUtils.drawQuotedMessage(binding.quoteReplyPanel, message);


        binding!!.userName.text = message.sender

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
            binding!!.ivThumbnailIcon.layoutParams.width = screenWidthDp + 20
            binding!!.ivThumbnailIcon.layoutParams.height = scaledHeight.toInt() + 40
            binding!!.ivSentImage.visibility = View.GONE

        } else {
            binding!!.ivSentImage.layoutParams.width = imageWidth
            binding!!.ivSentImage.layoutParams.height = imageHeight
        }

        binding!!.ivSentImage.requestLayout();
        binding!!.ivThumbnailIcon.requestLayout();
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
            .transform(CenterCrop(), RoundedCorners(40))
            .error(
                Glide.with(binding!!.userImage.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(40))
            )
            .into(binding!!.userImage)
//        if(message.status == "success") {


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
            binding!!.ivThumbnailIcon.visibility = View.GONE
        } else {
            binding!!.message.visibility = View.GONE
            binding!!.ivSentImage.visibility = View.INVISIBLE


        }
        binding!!.timeStamp.text = DateTimeUtil.getChatMessageTimeStamp(message.clientTimestamp)

    }

    private val imageDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: ImageChatMessageData? =
                    snapshot.getValue(ImageChatMessageData::class.java)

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

//                                binding!!.ivThumbnail.layoutParams.height =
//                                    resource?.intrinsicHeight ?: 0
//                                binding!!.ivThumbnail.layoutParams.width =
//                                    resource?.intrinsicWidth ?: 0
//                                binding!!.ivThumbnailIcon.visibility = View.INVISIBLE
//                                binding!!.pbImageLoading.visibility = View.INVISIBLE

                                return false
                            }
                        })
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
//                        .override(Target.SIZE_ORIGINAL, Target.SIZE_ORIGINAL)
                        .into(binding!!.ivSentImage).getSize { width, height ->
                            Log.d("OriginalSize image", "$width $height")
                        }
                }
            } catch (e: Exception) {

            }
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }


    init {
        init(context, attrs, defStyle)
    }
}