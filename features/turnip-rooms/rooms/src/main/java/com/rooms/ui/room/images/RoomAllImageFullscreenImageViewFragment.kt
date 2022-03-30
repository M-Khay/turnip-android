package com.rooms.ui.room.images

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
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.rooms_ui.R
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.rooms.ui.room.chat.FullScreenImagePreviewFragment
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import kotlinx.android.synthetic.main.fragment_full_screen_image_preview.view.*

class RoomAllImageFullscreenImageViewFragment  : DialogFragment() {

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.BLACK));

    }
    var mView: View? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        mView =  inflater.inflate(R.layout.fragment_full_screen_image_preview, container, false)
        mView?.back_icon?.setOnClickListener {
            dismiss()
        }

        return mView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {

            mView?.sender_name?.text = arguments?.getString(SENDER)
            mView?.timestamp?.text = arguments?.getLong(TIMESTAMP)
                ?.let { DateTimeUtil.getChatMessageTimeStamp(it) }

            mView?.let {


                android.os.Handler(Looper.getMainLooper()).post {
                    Glide.with(requireContext()).load(arguments?.getString(IMAGE_URL)?.split("?")?.get(0))
                        .error(gg.turnip.chat.ui.R.drawable.ic_turnip_icon_rounded)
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



    companion object {
        val SENDER = "sender"
        val TIMESTAMP = "timestamp"
        val IMAGE_URL = "image_url"


        @JvmStatic
        fun newInstance(sender: String?, timeStamp:Long?,imageUrl: String?) =
            RoomAllImageFullscreenImageViewFragment().apply {
                arguments = Bundle().apply {
                    putString(SENDER,sender)
                    putString(IMAGE_URL,imageUrl)
                    putLong(TIMESTAMP,timeStamp?:0L)
                }

            }
    }
}