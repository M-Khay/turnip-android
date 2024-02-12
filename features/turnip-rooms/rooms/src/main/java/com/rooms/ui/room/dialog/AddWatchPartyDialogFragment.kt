package com.rooms.ui.room.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R
import com.rooms.ui.room.details.RoomAudioLobbyFragment

class AddWatchPartyDialogFragment : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_add_watch_party, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupView()
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog?.window?.let {
            it.setGravity(Gravity.CENTER)
            val params: WindowManager.LayoutParams = it.attributes
            it.attributes = params
        }
    }

    private fun setupView() {
        view?.findViewById<View>(R.id.play_button)?.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.addWatchParty(view?.findViewById<EditText>(R.id.watch_party_et)?.text.toString())
            dismiss()
        }
    }
}