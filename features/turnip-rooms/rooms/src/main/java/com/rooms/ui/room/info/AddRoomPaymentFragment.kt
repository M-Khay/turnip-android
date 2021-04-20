package com.rooms.ui.room.info

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.rooms_ui.R
import com.rooms.network.data.registration.PriceUpdate
import com.rooms.network.data.registration.UpdateItemPriceRequest
import com.rooms.network.data.roomdetails.Fields
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.info.adapter.RegistrationItemClickListener
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_add_room_payment.*

class AddRoomPaymentFragment(containerFragmentListener: ContainerFragmentListener) :
    InfoContainerBaseFragment(containerFragmentListener), RegistrationItemClickListener {

    val ROOM_INFO = "room_info"
    var roomInfo: RoomInfo? = null

    val viewModel: RoomRegistrationDetailsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_room_payment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //viewModel.getAllRegistrationFields(requireContext())

        roomInfo = arguments?.getParcelable(ROOM_INFO)

        roomInfo?.let {
            setupView(it)
        }
        wireListeners()
        wireObservers()
    }

    private fun setupView(roomInfo: RoomInfo) {
        val price = roomInfo.registrationDetails?.get(0)?.price
        price?.let {
            if (it > 0) {
                payment_details_container.visibility = View.VISIBLE
                paymentSwitch.isChecked = true
                amount_et.setText(it.toInt().toString())
            }
        }
    }

    private fun wireObservers() {
        viewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        Log.d("RoomRegistration", state.data.toString())
                    }
                    is Failed -> {
                        Log.d("RoomRegistration", "FAILED")
                    }
                }
            })

        viewModel.roomPriceUpdate.observe(viewLifecycleOwner, Observer { state ->
            if (state is Success<Any>) {
                Log.d(TAG, "room update Success")
                mContainerFragmentListener.onDoneClicked()
            } else if (state is Failed) {
                Log.d(TAG, "room update failed")
                mContainerFragmentListener.onDoneClicked()
            }
        })

    }

    private fun wireListeners() {
        paymentSwitch.setOnCheckedChangeListener { _, isChecked ->
            payment_details_container.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        done.setOnClickListener {
            if (paymentSwitch.isChecked) {
                updatePriceInfo(amount_et.text.toString())
            } else {
                updatePriceInfo(0.toString())
            }
        }

    }

    companion object {
        const val TAG = "AddRoomPaymentFragment"

        fun newInstance(
            roomInfo: RoomInfo?,
            containerFragmentListener: ContainerFragmentListener
        ): AddRoomPaymentFragment =
            AddRoomPaymentFragment(containerFragmentListener).apply {
                arguments = Bundle().apply {
                    putSerializable(ROOM_INFO, roomInfo)
                }
            }
    }

    private fun updatePriceInfo(amount: String) {
        viewModel.updateRoomPrice(
            roomInfo?._id!!,
            UpdateItemPriceRequest(PriceUpdate(amount)),
            requireContext()
        )
    }


    override fun onItemClicked(registrationItem: Fields, selected: Boolean) {
        //
    }
}