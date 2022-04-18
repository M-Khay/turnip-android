package com.rooms.ui.room.info

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.example.rooms_ui.R
import com.rooms.network.data.registration.PriceUpdate
import com.rooms.network.data.registration.UpdateItemPriceRequest
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.info.adapter.RegistrationItemClickListener
import com.rooms.util.AudioRoomCommonUtils.isOwner
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.UserUtil
import kotlinx.android.synthetic.main.fragment_add_room_payment.*
import kotlinx.android.synthetic.main.fragment_add_room_payment.registration_closed_view
import kotlinx.android.synthetic.main.registration_closed_view.view.*
import kotlinx.android.synthetic.main.view_set_up_payments.*

class AddRoomPaymentFragment(containerFragmentListener: ContainerFragmentListener?) :
    InfoContainerBaseFragment(containerFragmentListener), RegistrationItemClickListener {

    constructor() : this(null)

    val ROOM_INFO = "room_info"
    var roomInfo: RoomInfo? = null

    val viewModel: RoomRegistrationDetailsViewModel by viewModels({ requireParentFragment().requireParentFragment() })

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_room_payment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //viewModel.getAllRegistrationFields(requireContext())

        roomInfo = arguments?.getSerializable(ROOM_INFO)?.let {
            it as RoomInfo
        }

        roomInfo?.let {
            setupView(it)
        }
        wireObservers()
    }

    private fun setupView(roomInfo: RoomInfo) {
        when(UserUtil.getUserCountry(requireContext()).toLowerCase()){
            "in",""->{
                if (roomInfo.kycStatus == "completed") {
                    view_stub.layoutResource = R.layout.view_set_up_payments
                    view_stub.inflate()

                    val registrationDetails = roomInfo.registrationDetails
                    registrationDetails?.get(0)?.let {
                        if (it.state == RegistrationState.INACTIVE.value) {
                            registration_closed_view.visibility = View.VISIBLE
                            registration_closed_view.userRegisteredStatetitle.text = resources.getString(R.string.cannot_edit_payment_title)
                            registration_closed_view.userRegisteredStateSubTitle.text = resources.getString(R.string.cannot_edit_payment_subtitle)
                            payment_container_view.visibility = View.GONE
                            return
                        }
                        val price = it.price
                        price.let {
                            if (it > 0) {
                                payment_details_container.visibility = View.VISIBLE
                                paymentSwitch.isChecked = true
                                amount_et.setText(it.toInt().toString())
                            }
                        }
                    }
                    wireListenersForPaymentsView()
                } else {
                    if (isOwner(roomInfo.role)) {
                        view_stub.layoutResource =  R.layout.view_update_kyc
                        view_stub.inflate()

                        view?.findViewById<TextView>(R.id.launch_kyc)?.setOnClickListener {
                            findNavController().navigate(R.id.KYCRegistrationFragment)
                        }
                    } else {
                        view_stub.layoutResource = R.layout.view_payment_kyc_owner_note
                        view_stub.inflate()
                    }
                    wireListenersDefaultView()
                }
            }
            else->{
                view_stub.layoutResource = R.layout.payments_coming_soon_view
                view_stub.inflate()
                wireListenersDefaultView()
            }
        }




    }

    private fun wireListenersDefaultView() {
        done.setOnClickListener {
            mContainerFragmentListener?.onDoneClicked()
        }
    }

    private fun wireObservers() {

        viewModel.roomDetails.observe(viewLifecycleOwner, Observer { state ->
            if (state is Success<RoomDetailsResponse>) {
                Log.d(TAG, "room update Success")
                mContainerFragmentListener?.onDoneClicked()
            } else if (state is Failed) {
                Log.d(TAG, "room update failed")
                mContainerFragmentListener?.onDoneClicked()
            }
        })

    }

    private fun wireListenersForPaymentsView() {
        paymentSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                payment_details_container.visibility = View.VISIBLE
                paySubtitle.text = resources.getString(R.string.payment_enable_subtitle)

            } else {
                payment_details_container.visibility = View.GONE
                paySubtitle.text = resources.getString(R.string.payment_disable_subtitle)
            }
        }

        done.setOnClickListener {
            // if state is inactive, just dismiss the bottom sheet.
            if(roomInfo?.registrationDetails?.getOrNull(0)?.state == RegistrationState.INACTIVE.value){
                mContainerFragmentListener?.onDoneClicked()
                return@setOnClickListener
            }

            if (paymentSwitch.isChecked) {
                if (amount_et.text.isNullOrEmpty() || amount_et.text.toString().toInt() < 2) {
                    Toast.makeText(
                        requireContext(),
                        "Price Should be minimum ₹2",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                updatePriceInfo(amount_et.text.toString())
            } else if (roomInfo?.hasRegistration == true) {
                updatePriceInfo(0.toString())
            } else {
               mContainerFragmentListener?.onDoneClicked()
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


    override fun onItemClicked(position: Int, selected: Boolean) {
        //
    }
}