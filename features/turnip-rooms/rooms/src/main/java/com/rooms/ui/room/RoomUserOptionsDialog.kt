package com.rooms.ui.room

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import android.widget.ImageView
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.ui.room.details.RoomAudioLobbyFragment

class RoomUserOptionsDialog(
    val user: RoomMemberInfo,
    private val xPos: Int,
    private val yPos: Int,
    private val peekLeft: Boolean,
    val isMuted: Boolean
) : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(if (peekLeft) R.layout.room_menu_peek_left else R.layout.room_menu_peek_right , container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog?.window?.let {
            it.setGravity(Gravity.TOP or Gravity.START)
            val params: WindowManager.LayoutParams = it.attributes
            params.x = xPos
            params.y = yPos
            it.attributes= params
        }
        val muteImageView = view.findViewById<ImageView>(R.id.mute_user)
        muteImageView.isActivated = isMuted.not()
        muteImageView.setOnClickListener {
//            if (isMuted.not()) {
                (parentFragment as? RoomAudioLobbyFragment)?.changeUserRole(userId = user.id,
                    isPublisher = user.publisher.not()
                )
//            }
            dismiss()
        }
        view.findViewById<ImageView>(R.id.kick_user).setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.kickUser(userId = user.id)
            dismiss()
        }
    }

    companion object {
        fun newInstance(
            user: RoomMemberInfo,
            xPos: Int,
            yPos: Int,
            peekLeft: Boolean,
            isMuted: Boolean
        ): RoomUserOptionsDialog {
            return RoomUserOptionsDialog(user,xPos,yPos, peekLeft,isMuted)
        }
    }
}