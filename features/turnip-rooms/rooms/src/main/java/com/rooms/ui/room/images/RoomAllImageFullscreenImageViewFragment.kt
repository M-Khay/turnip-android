package com.rooms.ui.room.images

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.viewpager.widget.ViewPager
import com.example.rooms_ui.databinding.FragmentFullScreenImagePreivewScrollableBinding
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData

class RoomAllImageFullscreenImageViewFragment  : DialogFragment() {

    var imageList: List<ImageChatMessageData>? = null
    var startPosition: Int = 0

    private val binding : FragmentFullScreenImagePreivewScrollableBinding by viewBinding(FragmentFullScreenImagePreivewScrollableBinding::bind)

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

        binding.backIcon.setOnClickListener {
            dismiss()
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = FullScreenImageViewPagerAdapter(requireContext(), imageList!!)
        binding.imageViewPager.adapter = adapter
        val listOfImage = arguments?.getParcelableArrayList<ImageChatMessageData>(IMAGE_URL)
        adapter.setImageList(listOfImage!!, clubId = arguments?.getString(CLUB_ID,""),arguments?.getString(
            ROOM_ID,""))
        adapter.notifyDataSetChanged()
        binding.imageViewPager.currentItem = startPosition

        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.getChatMessage(
                arguments?.getString(ROOM_ID,""),
                arguments?.getString(CLUB_ID,""),
                imageList?.get(startPosition)?.pushKey,
                imageMessageValueEventListener
            )

//        mView?.sender_name?.text = imageList?.get(startPosition)?.sender
//        mView?.timestamp?.text = imageList?.get(startPosition)?.serverTimestamp
//            ?.let { com.rooms.util.DateTimeUtil.getFormattedDateTime(it.toString()) }
//

        binding.imageViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {

                TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                    ?.getChatMessage(
                        arguments?.getString(ROOM_ID,""),
                        arguments?.getString(CLUB_ID,""),
                        imageList?.get(position)?.pushKey,
                        imageMessageValueEventListener
                    )
            }

            override fun onPageSelected(position: Int) {
            }

            override fun onPageScrollStateChanged(state: Int) {
            }

        })
    }

    private val imageMessageValueEventListener =
        OnCompleteListener<DataSnapshot?> { snapshot ->
            try {
                val data: RoomChatMessage? = snapshot.result?.getValue(RoomChatMessage::class.java)

                binding.senderName.text = data?.sender
                binding.timestamp.text =data?.serverTimestamp
                    ?.let { com.rooms.util.DateTimeUtil.getFormattedDateTimeAsDateAndTime(it.toString()) }



            } catch (e: Exception) {

            }
        }

    companion object {
        val IMAGE_URL = "image_url"
        val CLUB_ID = "club_id"
        val ROOM_ID = "room_id"

        @JvmStatic
        fun newInstance(imageList: List<ImageChatMessageData>, clubId: String, roomId:String, startPosition: Int) =
            RoomAllImageFullscreenImageViewFragment().apply {
                this.imageList = imageList
                this.startPosition = startPosition
                arguments = Bundle().apply {
                    putString(CLUB_ID,clubId)
                    putString(ROOM_ID,roomId)
                    val imageArrayList = arrayListOf<ImageChatMessageData>()
                    imageArrayList.addAll(imageList)
                    putParcelableArrayList(IMAGE_URL, imageArrayList)
//                }

                }
            }
    }
}