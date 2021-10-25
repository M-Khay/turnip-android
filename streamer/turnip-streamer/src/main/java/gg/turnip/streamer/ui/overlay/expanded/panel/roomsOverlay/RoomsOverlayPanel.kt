package gg.turnip.streamer.ui.overlay.expanded.panel.roomsOverlay

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.turnip_audio.data.RoomData
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel

class RoomsOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val roomViewModel: RoomsOverlayViewModel,
    private val callOnAction: (() -> Unit)?
) :
    OverlayPanel {

    private var parentLayout: FrameLayout? = null
    private var roomContentView: View? = null

    private  var roomNameTV : TextView? = null
    private  var roomImageIV : ImageView? = null
    private  var memberCountTV : TextView? = null
    private var noJoinedRoomView : View? = null
    private var roomView : View? = null

    init {
        fillContent(view)
    }

    private fun fillContent(view: View): View {
        view.run {
            parentLayout = FrameLayout(context)

            var params = parentLayout!!.layoutParams
            if (params == null) ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ).also { params = it }
            parentLayout!!.layoutParams = params

            roomContentView =
                LayoutInflater.from(context).inflate(R.layout.overlay_room_content, null)

            noJoinedRoomView = roomContentView?.findViewById(R.id.no_rooms_joined)
            roomView = roomContentView?.findViewById(R.id.room_info)
            roomNameTV = roomContentView?.findViewById(R.id.room_name)
            memberCountTV = roomContentView?.findViewById(R.id.room_member_count)
            roomImageIV = roomContentView?.findViewById(R.id.room_image)
            roomContentView?.findViewById<TextView>(R.id.start_room_cta)?.setOnClickListener {
                launchJoinRoom()
            }
            roomContentView?.findViewById<TextView>(R.id.open_room_cta)?.setOnClickListener {
                openJoinedRoom()
            }
            context
            updateView()
            parentLayout?.addView(roomContentView)
        }
        return parentLayout!!
    }

    private fun openJoinedRoom() {
        roomViewModel.roomInfo?.let {
            view.context.applicationContext.startActivity(getRoomIntent(it))
        }
        onAction()
    }

    private fun getRoomIntent(roomInfo: RoomData): Intent {
        return Intent(
            view.context.applicationContext,
            Class.forName("gg.turnip.android.ui.home.HomeActivity")
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra("ROOM_ID", roomInfo.roomId)
            putExtra("CHANNEL_NAME", roomInfo.roomName)
            putExtra("CHANNEL_KEY", roomInfo.channelKey)
        }
    }

    private fun launchJoinRoom() {
        view.context.applicationContext.startActivity(getIntent())
        onAction()
    }

    private fun onAction() {
        callOnAction?.let {
            it()
        }
    }

    private fun getIntent(): Intent {
        return Intent(
            view.context.applicationContext,
            Class.forName("gg.turnip.android.ui.home.HomeActivity")
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK }
    }

    override fun getView(): View {
        val view = fillContent(view)
        wireObserver(view)
        wireListener()
        return view
    }

    private fun updateView() {
        roomViewModel.refreshRoomInfo()
        val roomInfo = roomViewModel.roomInfo

        if (roomInfo == null) {
            noJoinedRoomView?.visibility = View.VISIBLE
            roomView?.visibility = View.GONE
        } else {
            noJoinedRoomView?.visibility = View.GONE
            roomView?.visibility = View.VISIBLE
            roomNameTV?.text = roomInfo.roomName
            memberCountTV?.text = roomInfo.memberCount.toString()
            roomImageIV?.let {
                Glide.with(view.context).load(roomInfo.roomImage)
                    .transform(CenterCrop(), RoundedCorners(48))
                    .into(it)
            }
        }
        return
    }

    private fun wireListener() {

    }

    private fun wireObserver(view: View) {
        view.addOnLayoutChangeListener { v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom -> updateView() }
    }
}