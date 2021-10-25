package com.rooms.ui.room.info

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.registration.AllRegistrationFieldsResponse
import com.rooms.network.data.registration.CreateRoomRegistration
import com.rooms.network.data.registration.CreateRoomRegistrationRequest
import com.rooms.network.data.roomdetails.*
import com.rooms.ui.bottomSheetDialog.ConfirmationDialogFragment
import com.rooms.ui.room.info.adapter.RegistrationItemClickListener
import com.rooms.ui.room.info.adapter.RegistrationSelectedItemAdapter
import com.rooms.ui.room.info.adapter.RegistrationUnselectedItemAdapter
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_add_or_edit_registration.*

class AddOrEditRoomRegistrationFragment(containerFragmentListener: ContainerFragmentListener?) :
    InfoContainerBaseFragment(containerFragmentListener), RegistrationItemClickListener,
    ConfirmationDialogFragment.PositiveNegativeConfirmationListener {

    val ROOM_INFO = "room_info"
    var roomInfo: RoomInfo? = null

    val viewModel: RoomRegistrationDetailsViewModel by viewModels({ requireParentFragment().requireParentFragment() })
    val allRegistrationItems = mutableListOf<Fields>()
    val usedRegistrationItems = mutableListOf<Fields>()
    val unUsedRegistrationItems = mutableListOf<Fields>()

    constructor() : this(null)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_or_edit_registration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.getAllRegistrationFields(requireContext())
        unselectedRegistrationItem.layoutManager = GridLayoutManager(requireContext(), 2)
        selectedRegistrationItem.layoutManager = LinearLayoutManager(requireContext())

        roomInfo = arguments?.getSerializable(ROOM_INFO)?.let {
            it as RoomInfo
        }

        wireListeners()
        wireObservers()

    }

    private fun setupView() {

        unUsedRegistrationItems.clear()
        usedRegistrationItems.clear()
        getRoomItemFromItems()?.let {
            if (it.state == RegistrationState.INACTIVE.value) {
                registration_closed_view.visibility = View.VISIBLE
                registration_view_container.visibility = View.GONE
                return
            }
            registrationSwitch.isChecked = it.registrationRequired
            if (it.registrationTemplate != null && it.registrationTemplate.fields.isNotEmpty()) {
                it.registrationTemplate.fields.forEach {
                    getFieldItemWithIdexFrom(it)?.let {
                        usedRegistrationItems.add(it)
                    }
                }
            }
            if (it.limitedInventory) {
                slotSwitch.isChecked = it.limitedInventory
                slot_et.setText(it.totalInventory.toString())
            }
        }

        if (usedRegistrationItems.isEmpty()) {
//            for (i in 0..1) {
                usedRegistrationItems.add(allRegistrationItems.elementAt(0))
//            }
        }

        unUsedRegistrationItems.addAll(
            allRegistrationItems.minus(usedRegistrationItems) { it.name })
        unselectedRegistrationItem.adapter =
            RegistrationUnselectedItemAdapter(
                unUsedRegistrationItems, this
            )
        selectedRegistrationItem.adapter =
            RegistrationSelectedItemAdapter(
                usedRegistrationItems, this, requireContext()
            )

    }

    private fun getFieldItemWithIdexFrom(field: Fields): Fields? {
        allRegistrationItems.forEach {
            if (it.name == field.name) {
                field.index = it.index
                return field
            }
        }
        return null
    }

    private fun wireObservers() {
        viewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        Log.d("RoomRegistrationSuccess", state.data.toString())
                        if (state.data.data != null)
                            mContainerFragmentListener?.onDoneClicked()
                        viewModel._roomDetails.value = null
                    }
                    is Failed -> {
                        Log.d("RoomRegistrationFailed", "FAILED")
                        Toast.makeText(
                            requireContext(),
                            "Something went wrong, Please try again.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            })

        viewModel.allRegistrationFields.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<AllRegistrationFieldsResponse>> { state ->
                when (state) {
                    is Success<AllRegistrationFieldsResponse> -> {
                        Log.d("RegistrationField", state.data.toString())
                        allRegistrationItems.clear()
                        state.data.data.registrationTemplate?.fields?.forEachIndexed { index, field ->
                            field.index = index
                            allRegistrationItems.add(field)
                        }
                        allRegistrationItems.sortBy { it.index }
                        setupView()
                    }
                    is Loading -> {

                    }
                    is Failed -> {
                        Log.d("RoomRegistration", "FAILED")
                    }
                }
            })

    }

    private fun wireListeners() {
        registrationSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!isChecked && getRoomItemFromItems()?.registrationRequired == true) {
                val data = ConfirmationDialogFragment.ConfirmationDialogData(
                    resources.getString(R.string.disable_registration_title),
                    resources.getString(R.string.disable_registration_desc),
                    resources.getString(R.string.disable_button_text),
                    resources.getString(R.string.cancel_text)
                )
                val confirmationDialogFragment = ConfirmationDialogFragment.newInstance(this, data)
                confirmationDialogFragment.isCancelable = false
                confirmationDialogFragment.show(childFragmentManager, tag)
            } else
                registration_details_view.visibility = if (isChecked) View.VISIBLE else View.GONE
        }
        slotSwitch.setOnCheckedChangeListener { _, isChecked ->
            slot_details_view.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        done.setOnClickListener {
            // if state is inactive, just dismiss the bottom sheet.
            val registrationItem = getRoomItemFromItems()
            if (registrationItem?.state == RegistrationState.INACTIVE.value) {
                mContainerFragmentListener?.onDoneClicked()
                return@setOnClickListener
            }

            if (registrationSwitch.isChecked.not() && slotSwitch.isChecked.not() && roomInfo?.hasRegistration == false) {
                mContainerFragmentListener?.onDoneClicked()
                return@setOnClickListener
            }
            if (validateInput()) {
                val limitedInventory = slotSwitch.isChecked
                val registrationRequired = registrationSwitch.isChecked
                val price = getRoomItemFromItems()?.price?.toInt() ?: 0
                var totalInventory: Int? = null
                val fields = mutableListOf<Fields>()
                var registrationTemplate: RegistrationTemplate? = null
                if (registrationRequired) {
                    usedRegistrationItems.forEach {
                        fields.add(it)
                    }
                    registrationTemplate = RegistrationTemplate(fields)
                }
                if (limitedInventory) {
                    totalInventory = slot_et.text.toString().toInt()
                }
                val createRoomRegistrationRequest = CreateRoomRegistrationRequest(
                    CreateRoomRegistration(
                        limitedInventory,
                        totalInventory,
                        price,
                        registrationRequired,
                        registrationTemplate
                    )
                )
                viewModel.createRoomRegistration(
                    roomInfo?._id,
                    createRoomRegistrationRequest,
                    requireContext()
                )


            }

        }
    }

    private fun getRoomItemFromItems() = roomInfo?.registrationDetails?.firstOrNull { it.type == "roomEntry" }

    private fun validateInput(): Boolean {
        if (slotSwitch.isChecked && slot_et.text.toString().isNullOrEmpty()) {
            Toast.makeText(context, "Please enter total slots", Toast.LENGTH_SHORT).show()
            return false
        }
        if (registrationSwitch.isChecked && usedRegistrationItems.size == 0) {
            Toast.makeText(
                context,
                "Please select at least on registration field",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        return true
    }


    override fun onItemClicked(position: Int, selected: Boolean) {
        if (selected) {
            val item = unUsedRegistrationItems.elementAt(position)
            unUsedRegistrationItems.removeAt(position)
            unUsedRegistrationItems.sortBy { it.index }
            usedRegistrationItems.add(item)
            usedRegistrationItems.sortBy { it.index }
            selectedRegistrationItem.adapter?.notifyDataSetChanged()
            unselectedRegistrationItem.adapter?.notifyDataSetChanged()
        } else {
            val item = usedRegistrationItems.elementAt(position)
            usedRegistrationItems.removeAt(position)
            usedRegistrationItems.sortBy { it.index }
            unUsedRegistrationItems.add(item)
            unUsedRegistrationItems.sortBy { it.index }
            selectedRegistrationItem.adapter?.notifyDataSetChanged()
            unselectedRegistrationItem.adapter?.notifyDataSetChanged()
        }
    }

    companion object {
        fun newInstance(
            roomInfo: RoomInfo?,
            containerFragmentListener: ContainerFragmentListener
        ): AddOrEditRoomRegistrationFragment =
            AddOrEditRoomRegistrationFragment(containerFragmentListener).apply {
                arguments = Bundle().apply {
                    putSerializable(ROOM_INFO, roomInfo)
                }
            }
    }

    fun <T, R> Collection<T>.minus(elements: Collection<T>, selector: (T) -> R?) =
        filter { t -> elements.none { selector(it) == selector(t) } }

    override fun onPositiveButtonClicked() {
        registrationSwitch.isChecked = false
        registration_details_view.visibility = View.GONE


    }

    override fun onNegativeButtonClicked() {
        registrationSwitch.isChecked = true
        registration_details_view.visibility = View.VISIBLE
    }
}