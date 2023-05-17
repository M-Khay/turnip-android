package com.rooms.ui.club.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.AddBestieBackBinding
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.ui.club.ClubDetailsFragment

class AddBestieDialog(private val details: ClubDetails) : DialogFragment() {

    lateinit var binding : AddBestieBackBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = AddBestieBackBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog?.window?.let {
            it.setGravity(Gravity.CENTER)
            val params: WindowManager.LayoutParams = it.attributes
            it.attributes = params
        }
        setUpListeners()
    }

    private fun setUpListeners() {
        binding.action.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.onBestieConfirmed(details.isBestie != true)
            dismiss()
        }
        if (details.isBestie == true) {
            binding.desc.text = getString(R.string.you_added_x_as_bff,details.name)
            binding.action.text = getString(R.string.remove_as_bff, details.name)
        } else {
            binding.desc.text = getString(R.string.x_added_you_as_a_bff,details.name)
        }
        Glide.with(requireContext()).asGif()
            .load(R.drawable.ic_doggie)
            .into(binding.icon)
    }

    companion object {

        val TAG = "AddBestieDialog"
        fun newInstance(
            details : ClubDetails
        ): AddBestieDialog {
            return AddBestieDialog(details)
        }
    }
}