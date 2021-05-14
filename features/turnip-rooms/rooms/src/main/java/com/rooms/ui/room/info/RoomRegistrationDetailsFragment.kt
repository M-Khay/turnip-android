package com.rooms.ui.room.info

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TableRow
import android.widget.TextView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.rooms_ui.R
import com.rooms.network.data.registration.RegistrationResponse
import com.rooms.network.data.registration.RoomRegistrationResponseDetails
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_room_registration_details.*
import kotlinx.android.synthetic.main.item_registration_response_content.view.*
import kotlinx.android.synthetic.main.item_registration_response_header.view.*

class RoomRegistrationDetailsFragment : BaseNavFragment() {

    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val args: RoomRegistrationDetailsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_room_registration_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initListeners()
        wireObservers()


        roomContainerViewModel.getRoomRegistrationDetails(requireContext(),args.roomId)
    }

    private fun wireObservers() {
        roomContainerViewModel.roomRegistrationDetails.observe(viewLifecycleOwner, Observer {
            when(it) {
                is Success<RoomRegistrationResponseDetails> -> {
                    it.data.data?.let {
                        populateView(it)
                    }
                }
                is Loading -> {
                    //do nothing
                }

                else -> {
                    Log.d(TAG, "wireObservers: response")
                }
            }
        })
    }

    private fun populateView(registrationResponse: RegistrationResponse) {
        if (registrationResponse.headers.isNullOrEmpty() || registrationResponse.values == null) {
            return
        }

        registration_table.removeAllViews()

        registration_table.isStretchAllColumns = true
        val headers = registrationResponse.headers
        val headersLength = headers.size

        val headerRow = TableRow(requireContext())
        headers.forEach {
            val textView = TextView.inflate(requireContext(),R.layout.item_registration_response_header,null)
            textView.header_title.text = it
            headerRow.addView(textView)
        }
        registration_table.addView(headerRow)

        registrationResponse.values.forEach { row ->
            val valueRow = TableRow(requireContext())
            val rowValues = arrayOfNulls<String>(headersLength)

            row.forEach {
                val index = headers.indexOf(it.name)
                if (index > -1 && index < headersLength) {
                    rowValues[index] = it.value
                }
            }
            rowValues.forEach {
                val textView = TextView.inflate(requireContext(),R.layout.item_registration_response_content,null)
                textView.content_text.text = it
                valueRow.addView(textView)
            }
            registration_table.addView(valueRow)
        }
    }

    private fun initListeners() {
        back_icon.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    companion object {
        const val TAG = "RoomRegistrationDetails"
    }
}