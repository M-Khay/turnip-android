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
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayPanel
import gg.turnip.streamer.utils.Constants
import kotlinx.android.synthetic.main.streamer_overlay_expanded_side_panel_ui.view.*

class OverlaySidePanel(val view: View, private val listener: OverlaySidePanelClickListener) :
    View.OnClickListener {
    interface OverlaySidePanelClickListener {
        fun changePanelView(panel: OverlayPanel?)
    }

    private val panelMap = mutableMapOf<Int, OverlayPanel>()

    init {
        view.apply {
            chat.setOnClickListener(this@OverlaySidePanel)
            subscribers.setOnClickListener(this@OverlaySidePanel)
            donations.setOnClickListener(this@OverlaySidePanel)
            effects.setOnClickListener(this@OverlaySidePanel)
        }
    }

    fun pushOverlayPanelObject(listPanelObject: List<OverlayPanel>) {
        listPanelObject.forEach { panelObject ->
            when (panelObject) {
                is ChatOverlayPanel -> panelMap[R.id.chat] = panelObject
                is SubscribersOverlayPanel -> panelMap[R.id.subscribers] = panelObject
                is DonationOverlayPanel -> panelMap[R.id.donations] = panelObject
                is EffectsOverlayPanel -> panelMap[R.id.effects] = panelObject
            }
        }
    }

    private fun updateSelectedPanelButton(selectedViewId: Int) {
        fun getBackgroundView(id: Int): Int =
            when (id) {
                R.id.chat -> R.id.chat_background
                R.id.subscribers -> R.id.subscribers_background
                R.id.donations -> R.id.donations_background
                R.id.effects -> R.id.effects_background
                else -> -1
            }

        fun getTextView(id: Int): Int =
            when (id) {
                R.id.chat -> R.id.tvChats
                R.id.subscribers -> R.id.tvSubscribers
                R.id.donations -> R.id.tvDonations
                R.id.effects -> R.id.tvEffects
                else -> -1
            }

        val listOfIds = listOf<Int>(R.id.chat, R.id.subscribers, R.id.donations, R.id.effects)
        listOfIds.forEach {
            val backgroundViewId = getBackgroundView(it)
            val textViewId = getTextView(it)
            if (backgroundViewId != -1) {
                view.findViewById<View>(backgroundViewId)?.setBackgroundResource(
                    if (it == selectedViewId) {
                        R.drawable.overlay_section_selected_background
                    } else {
                        R.drawable.overlay_section_background
                    }
                )
                view.findViewById<TextView>(textViewId)?.setTextColor(
                    if (it == selectedViewId) {
                        ContextCompat.getColor(view.context, R.color.colorWhite)
                    } else {
                        ContextCompat.getColor(view.context, R.color.overlaySection)
                    }
                )
            }
        }
    }

    override fun onClick(v: View?) {
        v?.let {
            when (v.id) {
                R.id.chat -> {
                    listener.changePanelView(panelMap[R.id.chat])
                    AnalyticsApiImpl.setScreen(
                        v.context, Constants.STREAMING, Constants.PROP_CHAT_SCREEN
                    )
                    AnalyticsApiImpl.track(v.context, Constants.TRACK_CLICK_CHATS_TILE)
                }

                R.id.subscribers -> {
                    listener.changePanelView(panelMap[R.id.subscribers])
                    AnalyticsApiImpl.setScreen(
                        v.context, Constants.STREAMING, Constants.PROP_SUBSCRIBERS_SCREEN
                    )
                    AnalyticsApiImpl.track(v.context, Constants.TRACK_CLICK_SUBSCRIBERS_TILE)
                }

                R.id.donations -> {
                    listener.changePanelView(panelMap[R.id.donations])
                    AnalyticsApiImpl.setScreen(
                        v.context, Constants.STREAMING, Constants.PROP_DONATIONS_SCREEN
                    )
                    AnalyticsApiImpl.track(v.context, Constants.TRACK_CLICK_DONATION_TILE)
                }

                R.id.effects -> {
                    listener.changePanelView(panelMap[R.id.effects])
                    AnalyticsApiImpl.setScreen(
                        v.context, Constants.STREAMING, Constants.PROP_EFFECTS_SCREEN
                    )
                    AnalyticsApiImpl.track(v.context, Constants.TRACK_CLICK_EFFECTS_TILE)
                }
            }
            updateSelectedPanelButton(v.id)
        }
    }
}