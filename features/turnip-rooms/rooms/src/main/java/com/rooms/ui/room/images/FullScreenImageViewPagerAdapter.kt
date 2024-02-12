package com.rooms.ui.room.images

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.viewpager.widget.PagerAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.rooms_ui.R
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import java.util.Objects


class FullScreenImageViewPagerAdapter(context: Context, images: List<ImageChatMessageData>) :
    PagerAdapter() {
    var context: Context? = context
    var images: List<ImageChatMessageData>? = null
    var clubId: String? = null
    var roomId: String? = null
    var mLayoutInflater: LayoutInflater? = null
    var mView: View? = null

    init {
        mLayoutInflater =
            context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater?
    }

    override fun getCount(): Int {
        // return the number of images
        return images?.size ?: 0
    }

    override fun isViewFromObject(view: View, `object`: Any): Boolean {
        return view === `object` as ConstraintLayout
    }

    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        // inflating the item.xml
        mView =
            mLayoutInflater!!.inflate(R.layout.layout_fullscreen_image, container, false)

        val ivSentImage = mView!!.findViewById<ImageView>(R.id.ivSentImage)
        val message = mView!!.findViewById<TextView>(R.id.message)

        try {
            mView?.let {mView->
                android.os.Handler(Looper.getMainLooper()).post {
                    Glide.with(mView.context)
                        .load(images?.get(position)?.imageUrl?.split("?")?.get(0))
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

                                ivSentImage.setImageDrawable(resource)
                                return false
                            }
                        })
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .into(ivSentImage).getSize { width, height ->
                            Log.d("OriginalSize image", "$width $height")
                        }

                TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                    ?.getChatMessage(
                        roomId,
                        clubId,
                        images?.get(position)?.pushKey,
                    ) {
                        val data: RoomChatMessage? =
                            it.result?.getValue(RoomChatMessage::class.java)

                        if (data?.message?.isNotEmpty() == true) {
                            message?.text = data.message
                            message?.visibility = View.VISIBLE

                        }

                    }
                }

            }

        } catch (e: Exception) {

        }
        // Adding the View
        Objects.requireNonNull(container)?.addView(mView)
        return mView!!
    }


    override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
        container.removeView(`object` as ConstraintLayout?)
    }

    fun setImageList(imageList: List<ImageChatMessageData>, clubId: String?, roomId: String?) {
        this.clubId = clubId
        this.roomId = roomId
        this.images = imageList

    }
}
