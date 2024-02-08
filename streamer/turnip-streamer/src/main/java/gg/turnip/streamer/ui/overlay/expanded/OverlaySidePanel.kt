package gg.turnip.streamer.ui.overlay.expanded

import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.roomsOverlay.RoomsOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayPanel
import gg.turnip.streamer.utils.Constants

class OverlaySidePanel(val view: View, private val listener: OverlaySidePanelClickListener) :
    View.OnClickListener {
    interface OverlaySidePanelClickListener {
        fun changePanelView(panel: OverlayPanel?)
    }

    private val panelMap = mutableMapOf<Int, OverlayPanel>()

    init {
        view.apply {
            findViewById<View>(R.id.payments).setOnClickListener(this@OverlaySidePanel)
            findViewById<View>(R.id.subscribers).setOnClickListener(this@OverlaySidePanel)
            findViewById<View>(R.id.donations).setOnClickListener(this@OverlaySidePanel)
            findViewById<View>(R.id.effects).setOnClickListener(this@OverlaySidePanel)
            findViewById<View>(R.id.rooms).setOnClickListener(this@OverlaySidePanel)
        }
    }

    fun pushOverlayPanelObject(listPanelObject: List<OverlayPanel>) {
        listPanelObject.forEach { panelObject ->
            when (panelObject) {
                is ChatOverlayPanel -> panelMap[R.id.payments] = panelObject
                is SubscribersOverlayPanel -> panelMap[R.id.subscribers] = panelObject
                is DonationOverlayPanel -> panelMap[R.id.donations] = panelObject
                is EffectsOverlayPanel -> panelMap[R.id.effects] = panelObject
                is RoomsOverlayPanel -> panelMap[R.id.rooms] = panelObject
            }
        }
    }

    private fun updateSelectedPanelButton(selectedViewId: Int) {
        fun getBackgroundView(id: Int): Int =
            when (id) {
                R.id.payments -> R.id.chat_background
                R.id.subscribers -> R.id.subscribers_background
                R.id.donations -> R.id.donations_background
                R.id.effects -> R.id.effects_background
                R.id.rooms -> R.id.rooms_background
                else -> -1
            }

        fun getTextView(id: Int): Int =
            when (id) {
                R.id.payments -> R.id.tvChats
                R.id.subscribers -> R.id.tvSubscribers
                R.id.donations -> R.id.tvDonations
                R.id.effects -> R.id.tvEffects
                R.id.rooms -> R.id.tv_rooms
                else -> -1
            }

        val listOfIds = listOf(R.id.payments, R.id.subscribers, R.id.donations, R.id.effects, R.id.rooms)
        listOfIds.forEach {
            val backgroundViewId = getBackgroundView(it)
            val textViewId = getTextView(it)
            if (backgroundViewId != -1) {
                view.findViewById<View>(backgroundViewId)?.setBackgroundResource(
                    if (it == selectedViewId) {
                        R.drawable.background_round_corner_accent_18dp
                    } else {
                        R.drawable.background_rounded_corner_gray_18dp
                    }
                )
                view.findViewById<TextView>(textViewId)?.setTextColor(
                    if (it == selectedViewId) {
                        ContextCompat.getColor(view.context, R.color.colorWhite)
                    } else {
                        ContextCompat.getColor(view.context, R.color.turnipGreyMedium)
                    }
                )
            }
        }
    }

    override fun onClick(v: View?) {
        v?.let {
            when (v.id) {
                R.id.payments -> {
                    listener.changePanelView(panelMap[R.id.payments])
                    AnalyticsApiImpl.setScreen(
                        v.context, Constants.STREAMING, Constants.PROP_CHAT_SCREEN
                    )
                }

                R.id.subscribers -> {
                    listener.changePanelView(panelMap[R.id.subscribers])
                    AnalyticsApiImpl.setScreen(
                        v.context, Constants.STREAMING, Constants.PROP_SUBSCRIBERS_SCREEN
                    )
                }

                R.id.donations -> {
                    listener.changePanelView(panelMap[R.id.donations])
                    AnalyticsApiImpl.setScreen(
                        v.context, Constants.STREAMING, Constants.PROP_DONATIONS_SCREEN
                    )
                }

                R.id.effects -> {
                    listener.changePanelView(panelMap[R.id.effects])
                    AnalyticsApiImpl.setScreen(
                        v.context, Constants.STREAMING, Constants.PROP_EFFECTS_SCREEN
                    )
                }

                R.id.rooms -> {
                    listener.changePanelView(panelMap[R.id.rooms])
                    AnalyticsApiImpl.setScreen(
                        v.context, Constants.STREAMING, Constants.PROP_ROOMS_SCREEN
                    )
                }
            }
            updateSelectedPanelButton(v.id)
        }
    }
}