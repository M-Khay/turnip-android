package com.rooms.ui.room.hostnote

import android.os.Bundle
import android.view.View
import androidx.core.widget.doOnTextChanged
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetHostNoteBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.chat.RoomChatFragment

class RoomHostNoteBottomSheet(val presetText: String?) : BottomSheetDialogFragment(R.layout.bottomsheet_host_note) {

    private val binding : BottomsheetHostNoteBinding by viewBinding(BottomsheetHostNoteBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetAboveKeyboard)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.messageNote.doOnTextChanged { text, start, before, count ->
            binding.addNoteButton.isEnabled = !text.isNullOrEmpty()
        }

        binding.addNoteButton.setOnClickListener {
            (parentFragment as? RoomChatFragment)?.addTextNoteFromHost(binding.messageNote.text.toString())
            dismiss()
        }

        presetText?.let {

            binding.messageNote.setText("")
            binding.messageNote.append(it)
            binding.addNoteText.text = getString(R.string.edit_note)
            binding.addNoteButton.text = getString(R.string.save)
        }
    }

    companion object {
        fun newInstance(presetText : String?) : RoomHostNoteBottomSheet {
            return RoomHostNoteBottomSheet(presetText)
        }
    }

}