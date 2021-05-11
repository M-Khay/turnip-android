package com.rooms.ui.room.hostnote

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.discussion.RoomChatFragment
import kotlinx.android.synthetic.main.bottomsheet_host_note.*

class RoomHostNoteBottomSheet : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetAboveKeyboard)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_host_note,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        message_note.doOnTextChanged { text, start, before, count ->
            add_note_button.isEnabled = !text.isNullOrEmpty()
        }

        add_note_button.setOnClickListener {
            (parentFragment as? RoomChatFragment)?.addTextNoteFromHost(message_note.text.toString())
            dismiss()
        }
    }

    companion object {
        fun newInstance() : RoomHostNoteBottomSheet {
            return RoomHostNoteBottomSheet()
        }
    }

}