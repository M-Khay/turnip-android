package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.ui.FadingEdgeLayout

class DonationOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val donationViewModel: DonationOverlayViewModel
) :
    OverlayPanel {
    private var recyclerView: RecyclerView? = null
    private var emptyState: View? = null
    private var donationCount = 0
    private var parentLayout: FrameLayout? = null
    private var fadeEdgeLayout: FadingEdgeLayout? = null


    init {
        //fillContent(view)
    }

    private fun populateDonation(list: List<DonationOverlayModel>) {
        donationCount = list.size
        if (this.recyclerView != null) {
            when {
                donationCount > 0 -> {
                    fadeEdgeLayout!!.visibility = View.VISIBLE
                    emptyState!!.findViewById<RelativeLayout>(R.id.emptyState).visibility =
                        View.GONE
                }
                else -> {
                    fadeEdgeLayout!!.visibility = View.GONE
                    emptyState!!.findViewById<RelativeLayout>(R.id.emptyState).visibility =
                        View.VISIBLE
                }
            }
        }
        if (list.isNotEmpty()) recyclerView?.adapter.let {
            (it as DonationOverlayAdapter?)?.updateDonationList(list)
            donationCount = list.size
        }
    }

    private fun wireObserver() {
        donationViewModel.donationEvents.observe(lifecycleOwner, Observer {
            populateDonation(it)
        })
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

            fadeEdgeLayout = FadingEdgeLayout(context) // to create a fade effect for recyclerview
            fadeEdgeLayout?.apply {
                val param = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                layoutParams = param
                setFadeEdges(true, false, false, false)
                setFadeSizes(Config.changeDPtoPixels(180f,this.context), 0, 0, 0)
            }


            recyclerView = RecyclerView(context)
            recyclerView.run {

                val recyclerViewParam= RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.MATCH_PARENT
                )
                recyclerViewParam.setMargins(0, 80, 0, 0)
                this!!.layoutParams =recyclerViewParam
                if (this!!.adapter == null) {
                    layoutManager = LinearLayoutManager(
                        context
                    ).apply {
                        stackFromEnd = false
                        reverseLayout = true
                    }
                    itemAnimator = null

                    adapter =
                        DonationOverlayAdapter(context)
                    isNestedScrollingEnabled = true
                }
            }

            emptyState =
                LayoutInflater.from(context)
                    .inflate(R.layout.overlay_chat_controllers_view, null)
            emptyState?.apply {
                this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                    this.setImageResource(R.drawable.ic_donations_emptystate)
                }
                this.findViewById<TextView>(R.id.tvEmptyState).apply {
                    this.text = context.getString(R.string.no_donations_emptystate)
                }
                visibility = View.VISIBLE
                findViewById<RelativeLayout>(R.id.emptyState).visibility = View.VISIBLE
                findViewById<TextView>(R.id.tvTitle).text = resources.getString(R.string.donations)
            }
            fadeEdgeLayout!!.visibility = View.GONE
            fadeEdgeLayout!!.addView(recyclerView)
            parentLayout!!.addView(fadeEdgeLayout)
            parentLayout!!.addView(emptyState)
        }

        return parentLayout!!
    }


    override fun getView(): View {
        if (parentLayout == null) {
            wireObserver()
            donationViewModel.setupInitialValue()
            fillContent(view)
        }
        return parentLayout!!
    }

}


