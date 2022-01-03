package gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay

import gg.turnip.streamer.utils.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.ui.FadingEdgeLayout

class SubscribersOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val subscriberViewModel: SubscribersOverlayViewModel
) :
    OverlayPanel {

    private var recyclerView: RecyclerView? = null
    private var parentLayout: FrameLayout? = null
    private var fadeEdgeLayout: FadingEdgeLayout? = null
    private var emptyState: View? = null
    private var subscribersCount = 0

    init {
        //fillContent(view)
    }

    private fun populateSubscribers(list: List<SubscribersOverlayModel>) {
        subscribersCount = list.size
        if (this.recyclerView != null) {
            when {
                subscribersCount > 0 -> {
              /*      if (subscribersCount == 6) recyclerView?.apply {
                        isVerticalFadingEdgeEnabled = true
                        setFadingEdgeLength(Config.changeDPtoPixels(150F, this.context))
                    }*/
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
            (it as SubscribersOverlayAdapter).updateSubscriberList(list)
            subscribersCount =
                list.size
        }
    }

    private fun wireObserver() {
        subscriberViewModel.subscriberEvents.observe(lifecycleOwner, Observer {
            populateSubscribers(it)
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
            recyclerView?.run {
                val recyclerViewParam= RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.MATCH_PARENT
                )
                recyclerViewParam.setMargins(0, 80, 0, 0)
                layoutParams =recyclerViewParam
                if (this.adapter == null) {
                    this.layoutManager = GridLayoutManager(
                        context, 2
                    ).apply {
                        stackFromEnd = false
                        reverseLayout = true
                    }
                    this.itemAnimator = null
                    this.adapter = SubscribersOverlayAdapter(context)
                    this.isNestedScrollingEnabled = true

                }
            }
            emptyState =
                LayoutInflater.from(context)
                    .inflate(R.layout.overlay_chat_controllers_view, null)
            emptyState?.apply {
                this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                    setImageResource(R.drawable.ic_subscribers_emptystate)
                }
                this.findViewById<TextView>(R.id.tvEmptyState).apply {
                    text = context.getString(R.string.no_subscribers_emptystate)
                }
                visibility = View.VISIBLE
                findViewById<RelativeLayout>(R.id.emptyState).visibility = View.VISIBLE
                findViewById<TextView>(R.id.tvTitle).text = resources.getString(R.string.subscribers)
            }
            fadeEdgeLayout!!.visibility = View.GONE
            fadeEdgeLayout!!.addView(recyclerView)
            parentLayout!!.addView(fadeEdgeLayout)
            parentLayout!!.addView(emptyState)

        }
        return parentLayout!!

    }


    override fun getView(): View {
        /**
         * Setting Subscribers in overlay
         * */

        Log.e("SubscribersOverlayPanel", "----")
        if (parentLayout == null) {
            wireObserver()
            subscriberViewModel.setupInitialValue()
            fillContent(view)
        }
        return parentLayout!!
    }
}