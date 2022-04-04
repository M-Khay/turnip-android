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
import androidx.viewpager.widget.ViewPager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.rooms_ui.R
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import kotlinx.android.synthetic.main.fragment_full_screen_image_preivew_scrollable.view.*

class RoomAllImageFullscreenImageViewFragment  : DialogFragment() {

    var imageList: List<ImageChatMessageData>? = null
    var startPosition: Int = 0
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
        mView = inflater.inflate(
            R.layout.fragment_full_screen_image_preivew_scrollable,
            container,
            false
        )
        mView?.back_icon?.setOnClickListener {
            dismiss()
        }
        return mView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = FullScreenImageViewPagerAdapter(requireContext(), imageList!!)
        view.imageViewPager.adapter = adapter
        val listOfImage = arguments?.getParcelableArrayList<ImageChatMessageData>(IMAGE_URL)
        adapter.setImageList(listOfImage!!)
        adapter.notifyDataSetChanged()
        view.imageViewPager.currentItem = startPosition

        view.imageViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {

                mView?.sender_name?.text = imageList?.get(position)?.sender
                mView?.timestamp?.text = imageList?.get(position)?.serverTimestamp
                    ?.let { com.rooms.ui.bottomSheetDialog.DateTimeUtil.getFormattedDateTime(it.toString()) }


            }

            override fun onPageSelected(position: Int) {
            }

            override fun onPageScrollStateChanged(state: Int) {
            }

        })
    }


    companion object {
        //        val SENDER = "sender"
//        val TIMESTAMP = "timestamp"
        val IMAGE_URL = "image_url"
//

        @JvmStatic
        fun newInstance(imageList: List<ImageChatMessageData>, startPosition: Int) =
            RoomAllImageFullscreenImageViewFragment().apply {
                this.imageList = imageList
                this.startPosition = startPosition
                arguments = Bundle().apply {
//                    putString(SENDER,sender)
                    val imageArrayList = arrayListOf<ImageChatMessageData>()
                    imageArrayList.addAll(imageList)
                    putParcelableArrayList(IMAGE_URL, imageArrayList)
//                    putLong(TIMESTAMP,timeStamp?:0L)
//                }

                }
            }
    }
}