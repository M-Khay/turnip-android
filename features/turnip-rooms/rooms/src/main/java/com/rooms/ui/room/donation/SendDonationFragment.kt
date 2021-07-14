package com.rooms.ui.room.donation

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.donation.SendDonationRequest
import com.rooms.network.data.registration.DoRegistrationResponse
import com.rooms.network.data.registration.RegistrationResponseData
import com.rooms.ui.inAppNotification.DonationSentFloatingNotification
import com.rooms.util.RoomPaymentsUtil
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_send_donation.*

class SendDonationFragment : DialogFragment() {
    private val DONATION_REQUEST_CODE = 9999
    private val viewModel: SendDonationViewModel by viewModels()
    var donationItem: DonationItems? = null
    var listener: DonationSuccessCallback? = null

    interface DonationSuccessCallback{
        fun onDonationSuccess()
    }
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT));

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_send_donation, container, false)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObserver()
        wireListeners()
        setupView()
    }

    private fun setupView() {
        donationItem = arguments?.getParcelable<DonationItems>(DONATION_ITEM)
        donationItem?.let {
            Glide.with(requireContext()).load(it.imageUrl)
                .transform(CenterCrop(), RoundedCorners(80))
                .into(donation_iv)
            if (it.price > 0) {
                proceedToPay.text =
                    resources.getString(R.string.donate_for_price, it.price.toInt())
                proceed_to_pay_subtitle.visibility = View.VISIBLE
            }
        }
    }

    private fun wireListeners() {
        proceedToPay.setOnClickListener {
            donationItem?.let {
                viewModel.sendDonation(SendDonationRequest(it._id), requireContext())
            }
        }
        cancel_donation.setOnClickListener {
            dismiss()
        }
    }

    private fun wireObserver() {
        viewModel.roomRegistrationResponse.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Success<DoRegistrationResponse> -> {
                    Log.d("RoomRegistration", "success")
                    if (it != null) {
                        loading_view.visibility = View.GONE
                        if (!it.data.data.isComplete) {
                            launchPayments(it.data.data)
                        } else {
                            showDonationSuccessView()
                        }
                        viewModel._roomRegistrationResponse.value = null
                    }
                }
                is Loading -> {
                    loading_view.visibility = View.VISIBLE
                }
                is Failed -> {
                    loading_view.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Something went wrong, try again later",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.d("RoomRegistration", "Failed")
                }
            }
        })
    }

    private fun launchPayments(data: RegistrationResponseData) {
        data.payment?.let {
            RoomPaymentsUtil.initiatePayments(
                this,
                it.razorpayOrderId,
                data.price,
                it.razorPayApiKey,
                DONATION_REQUEST_CODE
            )
            return
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            DONATION_REQUEST_CODE -> {

                val donationSentFloatingNotificationView = DonationSentFloatingNotification(
                    requireContext(),
                    resultCode == Activity.RESULT_OK
                )
                val view = donationSentFloatingNotificationView.getView()
                App.getAPI(InAppNotificationApi::class.java)?.setupInAppFloatingNotification(view)
                App.getAPI(InAppNotificationApi::class.java)?.showInAppFloatingNotification(5000)
                if (resultCode == Activity.RESULT_OK) {
                    showDonationSuccessView()
                } else {
                    dismiss()
                }
            }
        }
    }

    private fun showDonationSuccessView() {
        listener?.onDonationSuccess()
        cancel_donation.visibility = View.GONE
        donation_iv.visibility = View.GONE
        proceedToPay.visibility = View.GONE
        proceed_to_pay_subtitle.visibility = View.GONE


        donation_success_tv.visibility = View.VISIBLE
        donation_success_subtitle_tv.visibility = View.VISIBLE
        donation_success_iv.visibility = View.VISIBLE
        donationItem?.let {
            donation_success_tv.text =
                if (it.price.toInt() > 0)
                    resources.getString(R.string.payment_success_text, it.price.toInt())
                else
                    resources.getString(R.string.donation_success_text)

        }
        Handler(Looper.getMainLooper()).postDelayed({
            dismiss()
        }, 3000)
    }

    companion object {
        val DONATION_ITEM = "donation_item"

        @JvmStatic
        fun newInstance(donationItem: DonationItems, donationSuccessCallback: DonationSuccessCallback) =
            SendDonationFragment().apply {
                listener = donationSuccessCallback
                arguments = Bundle().apply {
                    putParcelable(DONATION_ITEM, donationItem)
                }
            }
    }
}