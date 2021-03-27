package com.rooms.ui.room.info

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.StrictMode
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.AddOrEditRoomInfoDialogFragment
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_room_info.*
import kotlinx.android.synthetic.main.room_info_actions_view.*
import java.net.URL


class RoomInfoFragment : BaseNavFragment() {
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private var roomInfo: RoomInfo? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_room_info, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObserver()
        wireListeners()
    }

    private fun wireObserver() {
        roomContainerViewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                    is Success<RoomDetailsResponse> -> {
                        loading_view.visibility = View.GONE
                        roomInfo = state.data.data
                        setupRoomInfoView()
                    }
                }
            })
    }

    private fun setupRoomInfoView() {
        if (roomInfo?.host == true) {
            add_edit_details.visibility = View.VISIBLE
        }
        roomInfo?.club?.name?.let {
            club_name.visibility = View.VISIBLE
            club_name.text = it
        }
        roomInfo?.club?.thumbnailUrl?.let {
            club_icon.visibility = View.VISIBLE
            Glide.with(this).load(it)
                .transform(CenterCrop(), RoundedCorners(18))
                .error(
                    Glide.with(this).load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(18))
                )
                .into(club_icon)
        }
        roomInfo?.thumbnailUrl?.let {
            room_icon.visibility = View.VISIBLE
            Glide.with(this).load(it)
                .transform(CenterCrop(), RoundedCorners(96))
                .error(
                    Glide.with(this).load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(96))
                )
                .into(room_icon)
        }

        roomInfo?.name?.let {
            room_name.visibility = View.VISIBLE
            room_name.text = it
        }

        roomInfo?.roomDetails?.eventDate?.let {
            event_details_container.visibility = View.VISIBLE
            event_time_tv.text = it

        }
        roomInfo?.roomDetails?.prizeMoney?.let {
            event_price_container.visibility = View.VISIBLE
            event_price_tv.text = it.toString()
        }

        roomInfo?.roomDetails?.description?.let {
            event_details_container.visibility = View.VISIBLE
            add_edit_details.text = resources.getString(R.string.edit_details_text)
        }
    }

    fun wireListeners() {
        add_edit_details.setOnClickListener {
            // open bottom sheet from here.
            AddOrEditRoomInfoDialogFragment.newInstance(roomInfo?.name, roomInfo?._id)
                .show(childFragmentManager, tag)
        }
        share.setOnClickListener {
            // open share sheet here.
        }
        share_whatsapp.setOnClickListener {
            shareOnWhatsapp()
        }
    }

    private fun shareOnWhatsapp() {
//        val whatsAppMessage: String = message.getText().toString()
        val builder: StrictMode.VmPolicy.Builder = StrictMode.VmPolicy.Builder()
        StrictMode.setVmPolicy(builder.build())
//        FileProvider.getUriForFile(
//            requireActivity(),
//            BuildConfig.APPLICATION_ID + ".provider",
//            createImageFile()
//        );
//        //You can read the image from external drove too
//        val uri: Uri =
//            Uri.parse(Prefs.getString(Constants.CUSTOM_BANNER_URI))
//        val uri =
//            Uri.parse("android.resource://com.code2care.example.whatsappintegrationexample/drawable/mona")
        val url = URL("https://homepages.cae.wisc.edu/~ece533/images/baboon.png")
        val uri = Uri.parse(url.toString())
        val resourceScheme = "res"
//        val uri  = Uri.parse("android.resource://gg.turnip.android/" + R.drawable.audio_room_footer_image);


        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            setPackage("com.whatsapp")
            type = "text/plain";
            putExtra(Intent.EXTRA_TITLE, "whatsAppMessage")
            putExtra(Intent.EXTRA_TEXT, "whatsAppMessage")
            putExtra(Intent.EXTRA_STREAM, uri)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        startActivity(intent)
    }


    companion object {
        @JvmStatic
        fun newInstance() = RoomInfoFragment()
    }
}