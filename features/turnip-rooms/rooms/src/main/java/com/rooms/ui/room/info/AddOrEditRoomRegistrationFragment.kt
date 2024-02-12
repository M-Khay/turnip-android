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
import com.example.rooms_ui.databinding.FragmentAddOrEditRegistrationBinding
import com.rooms.network.data.registration.AllRegistrationFieldsResponse
import com.rooms.network.data.registration.CreateRoomRegistration
import com.rooms.network.data.registration.CreateRoomRegistrationRequest
import com.rooms.network.data.roomdetails.Fields
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.network.data.roomdetails.RegistrationTemplate
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.bottomSheetDialog.ConfirmationDialogFragment
import com.rooms.ui.room.info.adapter.RegistrationItemClickListener
import com.rooms.ui.room.info.adapter.RegistrationSelectedItemAdapter
import com.rooms.ui.room.info.adapter.RegistrationUnselectedItemAdapter
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log

class AddOrEditRoomRegistrationFragment(containerFragmentListener: ContainerFragmentListener?) :
    InfoContainerBaseFragment(containerFragmentListener), RegistrationItemClickListener,
    ConfirmationDialogFragment.PositiveNegativeConfirmationListener {

    val ROOM_INFO = "room_info"
    var roomInfo: RoomInfo? = null

    val viewModel: RoomRegistrationDetailsViewModel by viewModels({ requireParentFragment().requireParentFragment() })
    val allRegistrationItems = mutableListOf<Fields>()
    val usedRegistrationItems = mutableListOf<Fields>()
    val unUsedRegistrationItems = mutableListOf<Fields>()

    private val mbinding : FragmentAddOrEditRegistrationBinding by viewBinding(FragmentAddOrEditRegistrationBinding::bind)


    constructor() : this(null)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mbinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.getAllRegistrationFields(requireContext())
        mbinding.unselectedRegistrationItem.layoutManager = GridLayoutManager(requireContext(), 2)
        mbinding.selectedRegistrationItem.layoutManager = LinearLayoutManager(requireContext())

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
                mbinding.registrationClosedView.root.visibility = View.VISIBLE
                mbinding.registrationViewContainer.visibility = View.GONE
                return
            }
            mbinding.registrationSwitch.isChecked = it.registrationRequired
            if (it.registrationTemplate != null && it.registrationTemplate.fields.isNotEmpty()) {
                it.registrationTemplate.fields.forEach {
                    getFieldItemWithIdexFrom(it)?.let {
                        usedRegistrationItems.add(it)
                    }
                }
            }
            if (it.limitedInventory) {
                mbinding.slotSwitch.isChecked = it.limitedInventory
                mbinding.slotEt.setText(it.totalInventory.toString())
            }
        }

        if (usedRegistrationItems.isEmpty()) {
//            for (i in 0..1) {
                usedRegistrationItems.add(allRegistrationItems.elementAt(0))
//            }
        }

        unUsedRegistrationItems.addAll(
            allRegistrationItems.minus(usedRegistrationItems) { it.name })
        mbinding.unselectedRegistrationItem.adapter =
            RegistrationUnselectedItemAdapter(
                unUsedRegistrationItems, this
            )
        mbinding.selectedRegistrationItem.adapter =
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

                    else -> {}
                }
            })

        viewModel.allRegistrationFields.observe(
            viewLifecycleOwner,
            { state ->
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

                    else -> {}
                }
            })

    }

    private fun wireListeners() {
        mbinding.registrationSwitch.setOnCheckedChangeListener { _, isChecked ->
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
                mbinding.registrationDetailsView.visibility = if (isChecked) View.VISIBLE else View.GONE
        }
        mbinding.slotSwitch.setOnCheckedChangeListener { _, isChecked ->
            mbinding.slotDetailsView.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        mbinding.done.setOnClickListener {
            // if state is inactive, just dismiss the bottom sheet.
            val registrationItem = getRoomItemFromItems()
            if (registrationItem?.state == RegistrationState.INACTIVE.value) {
                mContainerFragmentListener?.onDoneClicked()
                return@setOnClickListener
            }

            if (mbinding.registrationSwitch.isChecked.not() && mbinding.slotSwitch.isChecked.not() && roomInfo?.hasRegistration == false) {
                mContainerFragmentListener?.onDoneClicked()
                return@setOnClickListener
            }
            if (validateInput()) {
                val limitedInventory = mbinding.slotSwitch.isChecked
                val registrationRequired = mbinding.registrationSwitch.isChecked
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
                    totalInventory = mbinding.slotEt.text.toString().toInt()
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
        if (mbinding.slotSwitch.isChecked && mbinding.slotEt.text.toString().isNullOrEmpty()) {
            Toast.makeText(context, "Please enter total slots", Toast.LENGTH_SHORT).show()
            return false
        }
        if (mbinding.registrationSwitch.isChecked && usedRegistrationItems.size == 0) {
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
            mbinding.selectedRegistrationItem.adapter?.notifyDataSetChanged()
            mbinding.unselectedRegistrationItem.adapter?.notifyDataSetChanged()
        } else {
            val item = usedRegistrationItems.elementAt(position)
            usedRegistrationItems.removeAt(position)
            usedRegistrationItems.sortBy { it.index }
            unUsedRegistrationItems.add(item)
            unUsedRegistrationItems.sortBy { it.index }
            mbinding.selectedRegistrationItem.adapter?.notifyDataSetChanged()
            mbinding.unselectedRegistrationItem.adapter?.notifyDataSetChanged()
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
        mbinding.registrationSwitch.isChecked = false
        mbinding.registrationDetailsView.visibility = View.GONE


    }

    override fun onNegativeButtonClicked() {
        mbinding.registrationSwitch.isChecked = true
        mbinding.registrationDetailsView.visibility = View.VISIBLE
    }
}