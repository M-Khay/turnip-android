package com.rooms.ui.room.info

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentAddRoomPaymentBinding
import com.example.rooms_ui.databinding.PaymentsComingSoonViewBinding
import com.example.rooms_ui.databinding.ViewSetUpPaymentsBinding
import com.example.turnip_app_style.databinding.ViewUpdateKycBinding
import com.rooms.network.data.registration.PriceUpdate
import com.rooms.network.data.registration.UpdateItemPriceRequest
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.info.adapter.RegistrationItemClickListener
import com.rooms.util.AudioRoomCommonUtils.isOwner
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.util.UserUtil
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Success


class AddRoomPaymentFragment(containerFragmentListener: ContainerFragmentListener?) :
    InfoContainerBaseFragment(containerFragmentListener), RegistrationItemClickListener {

    private val mBinding : FragmentAddRoomPaymentBinding by viewBinding(FragmentAddRoomPaymentBinding::bind)

    var bindingPayments: ViewSetUpPaymentsBinding? = null

    constructor() : this(null)

    val ROOM_INFO = "room_info"
    var roomInfo: RoomInfo? = null

    val viewModel: RoomRegistrationDetailsViewModel by viewModels({ requireParentFragment().requireParentFragment() })

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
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
                    mBinding.viewStub.viewStub?.layoutResource = R.layout.view_set_up_payments
                    val view = mBinding.viewStub.viewStub!!.inflate()

                    bindingPayments = DataBindingUtil.bind(view)

                    val registrationDetails = roomInfo.registrationDetails
                    registrationDetails?.get(0)?.let {
                        if (it.state == RegistrationState.INACTIVE.value) {
                            mBinding.registrationClosedView.root.visibility = View.VISIBLE
                            mBinding.registrationClosedView.userRegisteredStatetitle.text = resources.getString(R.string.cannot_edit_payment_title)
                            mBinding.registrationClosedView.userRegisteredStateSubTitle.text = resources.getString(R.string.cannot_edit_payment_subtitle)
                            bindingPayments?.paymentContainerView?.visibility = View.GONE
                            return
                        }
                        val price = it.price
                        price.let {
                            if (it > 0) {
                                bindingPayments?.paymentDetailsContainer?.visibility = View.VISIBLE
                                bindingPayments?.paymentSwitch?.isChecked = true
                                bindingPayments?.amountEt?.setText(it.toInt().toString())
                            }
                        }
                    }
                    wireListenersForPaymentsView()
                } else {
                    if (isOwner(roomInfo.role)) {
                        mBinding.viewStub.viewStub?.layoutResource =  R.layout.view_update_kyc
                        mBinding.viewStub.viewStub?.inflate()

                        view?.findViewById<TextView>(R.id.launch_kyc)?.setOnClickListener {
                            findNavController().navigate(R.id.KYCRegistrationFragment)
                        }
                    } else {
                        mBinding.viewStub.viewStub?.layoutResource = R.layout.view_payment_kyc_owner_note
                        mBinding.viewStub.viewStub?.inflate()
                    }
                    wireListenersDefaultView()
                }
            }
            else->{
                mBinding.viewStub.viewStub?.layoutResource = R.layout.payments_coming_soon_view
                mBinding.viewStub.viewStub?.inflate()
                wireListenersDefaultView()
            }
        }




    }

    private fun wireListenersDefaultView() {
        mBinding.done.setOnClickListener {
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
        bindingPayments?.paymentSwitch?.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                bindingPayments?.paymentDetailsContainer?.visibility = View.VISIBLE
                bindingPayments?.paySubtitle?.text = resources.getString(R.string.payment_enable_subtitle)

            } else {
                bindingPayments?.paymentDetailsContainer?.visibility = View.GONE
                bindingPayments?.paySubtitle?.text = resources.getString(R.string.payment_disable_subtitle)
            }
        }

        mBinding.done.setOnClickListener {
            // if state is inactive, just dismiss the bottom sheet.
            if(roomInfo?.registrationDetails?.getOrNull(0)?.state == RegistrationState.INACTIVE.value){
                mContainerFragmentListener?.onDoneClicked()
                return@setOnClickListener
            }

            if (bindingPayments?.paymentSwitch?.isChecked == true) {
                if (bindingPayments?.amountEt?.text.isNullOrEmpty() || bindingPayments?.amountEt?.text.toString().toInt() < 2) {
                    Toast.makeText(
                        requireContext(),
                        "Price Should be minimum ₹2",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                updatePriceInfo(bindingPayments?.amountEt?.text.toString())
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