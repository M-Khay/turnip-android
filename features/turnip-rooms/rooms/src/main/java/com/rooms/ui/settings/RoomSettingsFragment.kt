package com.rooms.ui.settings

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.details.RoomAudioLobbyViewModel
import com.rooms.util.Analytics
import com.rooms.util.RoomCommonUtils
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.bottomsheet_create_new_room.*
import kotlinx.android.synthetic.main.fragment_room_settings.*
import kotlinx.android.synthetic.main.fragment_room_settings.privilegedChatNote
import kotlinx.android.synthetic.main.fragment_room_settings.privilegedChatSwitch

class RoomSettingsFragment : Fragment() {

    private val viewModel: RoomAudioLobbyViewModel by viewModels()
    private val args: RoomSettingsFragmentArgs by navArgs()

    private var roomName : String? = null
    private var privilegedChatDisable : Boolean? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_room_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        populateRoomData()
        wireObservers()
        initListeners()

        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    if(room_name.text.isNullOrEmpty()){
                        Toast.makeText(requireContext(),"Room name cannot be empty", Toast.LENGTH_SHORT).show()
                        return
                    }
                    updateRoomDetails()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
//        setupView()
    }

//    private fun setupView() {
//        if (RoomCommonUtils.hasDeleteRoomPermission(args.permissionList?.toList() ?: arrayListOf() )) {
//            delete_room.visibility = View.VISIBLE
//        }
//        if (RoomCommonUtils.hasFetchMemberPermission(args.permissionList?.toList() ?: arrayListOf() )) {
//            members.visibility = View.VISIBLE
//        }
//    }

    private fun initListeners() {
        back_icon.setOnClickListener {
            if(room_name.text.isNullOrEmpty()){
                Toast.makeText(requireContext(),"Room name cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            updateRoomDetails()
        }

//        delete_room.setOnClickListener {
//            val dialog = DeleteConfirmBottomSheet.newInstance(isDeleteRoom = true)
//            dialog.show(childFragmentManager, "delete_room_bottom_sheet")
//        }
//        share_room.setOnClickListener {
//            inviteUsingLink()
//        }
//
//        members.setOnClickListener {
//            findNavController().navigate(
//                RoomSettingsFragmentDirections.actionRoomSettingsFragmentToRoomMembersFragment(
//                    args.roomId,
//                    args.isOwner
//                )
//            )
//        }
        profile_icon.setOnClickListener {
            onProfileIconClicked()
        }
//        room_name.setOnFocusChangeListener { v, hasFocus ->
//            if (!hasFocus) {
//                roomName = room_name.text.toString()
//            }
//        }


        privilegedChatSwitch.setOnCheckedChangeListener { _, isChecked ->
            privilegedChatDisable  = isChecked
            privilegedChatNote.text =
                requireContext().getString(if (isChecked) R.string.anyone_can_post_enable_note else R.string.anyone_can_post_disbale_note)
        }

        room_name.addTextChangedListener(textWatcher)

    }

    private fun updateRoomDetails() {

            viewModel.updateRoomDetails(
                args.roomId,
                requireContext(),
               roomName?:"",
                args.thumbnail ?: "",
                privilegedChatDisable?.not()?:false
            )
    }

    private fun onProfileIconClicked() {

    }


    private fun wireObservers() {


        viewModel.roomDetailsUpdateResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        loading_view.visibility = View.GONE
                        findNavController().popBackStack()
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                        Log.d(TAG, "room delete Loading ")
                    }
                    is Failed -> {
                        loading_view.visibility = View.GONE
                        Log.d(TAG, "room delete api failed")
                        Toast.makeText(requireContext(), "Something went wrong, please try again", Toast.LENGTH_SHORT).show()
                        populateRoomData()
                    }
                }
            })

    }

//    private fun inviteUsingLink() {
//        if (!TextUtils.isEmpty(args.inviteLink)) {
//            val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
//            shareRoomInviteLink.type = "text/*"
//            shareRoomInviteLink.putExtra(
//                Intent.EXTRA_TEXT,
//                "Join ${args.roomName} @ ${args.inviteLink}"
//            )
//            val intent = Intent.createChooser(shareRoomInviteLink, "Invite Friends to your room")
//            startActivity(intent)
//        }
//    }

    private fun populateRoomData() {
        room_name.text = args.roomName
        Glide.with(this).load(args.thumbnail)
            .transform(CenterCrop(), RoundedCorners(96))
            .into(room_image)

        privilegedChatSwitch.isChecked = args.privilegedMode.not()

        roomName = args.roomName
        privilegedChatDisable = args.privilegedMode.not()

    }

    companion object {
        const val TAG = "RoomSettingsFragment"
    }



    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        }

        override fun afterTextChanged(s: Editable?) {
            roomName =room_name.text.toString()
        }

    }

}