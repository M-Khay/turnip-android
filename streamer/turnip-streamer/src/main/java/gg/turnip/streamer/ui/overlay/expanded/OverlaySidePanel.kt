package gg.turnip.streamer.ui.overlay.expanded

import android.view.View
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.*
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayPanel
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

        val listOfIds = listOf<Int>(R.id.chat, R.id.subscribers, R.id.donations, R.id.effects)
        listOfIds.forEach {
            val backgroundViewId = getBackgroundView(it)
            if (backgroundViewId != -1) {
                view.findViewById<View>(backgroundViewId)?.setBackgroundResource(
                    if (it == selectedViewId) {
                        R.drawable.overlay_section_selected_background
                    } else {
                        R.drawable.overlay_section_background
                    }
                )
            }
        }
    }

    override fun onClick(v: View?) {
        v?.let {
            when (v.id) {
                R.id.chat -> listener.changePanelView(panelMap[R.id.chat])
                R.id.subscribers -> listener.changePanelView(panelMap[R.id.subscribers])
                R.id.donations -> listener.changePanelView(panelMap[R.id.donations])
                R.id.effects -> listener.changePanelView(panelMap[R.id.effects])
            }
            updateSelectedPanelButton(v.id)
        }
    }
}