package com.rooms.ui.room.chat

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import by.kirich1409.viewbindingdelegate.viewBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentFullScreenImagePreviewBinding
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData

class ViewImageFullScreenFragment : DialogFragment() {

//   val args :FullScreenImagePreviewFragmentArgs by navArgs()

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.BLACK));

    }

    val mBinding : FragmentFullScreenImagePreviewBinding by viewBinding(
        FragmentFullScreenImagePreviewBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        mBinding.backIcon.setOnClickListener {
            dismiss()
        }
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val roomId = arguments?.getString(ROOM_ID)
        val clubId = arguments?.getString(CLUB_ID)
        val objectKey = arguments?.getString(OBJECT_KEY)
        val pushKey = arguments?.getString(PUSH_KEY)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.getImageMessageData(
                roomId,
                clubId,
                objectKey,
                imageDataValueEventListener
            )

        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.getChatMessage(
                roomId,
                clubId,
                pushKey,
                imageMessageValueEventListener
            )
    }


    private val imageMessageValueEventListener =
        OnCompleteListener<DataSnapshot?> { snapshot ->
            try {
                val data: RoomChatMessage? = snapshot.result?.getValue(RoomChatMessage::class.java)

                if (data?.message?.isNotEmpty() == true) {
                    mBinding?.message?.text = data?.message
                    mBinding?.message?.visibility = View.VISIBLE

                }
                mBinding.senderName.text = data?.sender


            } catch (e: Exception) {

            }
        }



    private val imageDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: ImageChatMessageData? =
                    snapshot.getValue(ImageChatMessageData::class.java)



                mBinding.timestamp.text =
                    DateTimeUtil.getChatMessageTimeStamp(data?.serverTimestamp ?: 0L)

                mBinding.let {
                    Glide.with(requireContext()).load(data?.thumbnailUrl?.split("?")?.get(0))
                        .into(it.ivSentImage)

                    android.os.Handler(Looper.getMainLooper()).post {
                        Glide.with(requireContext()).load(data?.imageUrl?.split("?")?.get(0))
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
                                    it.ivSentImage.setImageDrawable(resource)
                                    return false
                                }
                            })
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .into(it.ivSentImage).getSize { width, height ->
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


    companion object {
        val ROOM_ID = "room_id"
        val CLUB_ID = "club_id"
        val OBJECT_KEY = "object_key"
        val PUSH_KEY = "push_key"

        @JvmStatic
        fun newInstance(objectKey: String, roomId: String, clubId: String, pushKey: String) =
            ViewImageFullScreenFragment().apply {
                arguments = Bundle().apply {
                    putString(ROOM_ID, roomId)
                    putString(CLUB_ID, clubId)
                    putString(OBJECT_KEY, objectKey)
                    putString(PUSH_KEY, pushKey)
                }

            }
    }
}