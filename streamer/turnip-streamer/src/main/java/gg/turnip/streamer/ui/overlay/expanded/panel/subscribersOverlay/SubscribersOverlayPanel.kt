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
import java.lang.Exception

class SubscribersOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val subscriberViewModel: SubscribersOverlayViewModel
) :
    OverlayPanel {

    private var recyclerView: RecyclerView? = null
    private var parentLayout: FrameLayout? = null
    private var emptyState: View? = null
    private var subscribersCount = 0

    init {
        fillContent(view)
        /*   view.findViewById<TextView>(R.id.tvTitle).apply {
               this.text = context.getString(R.string.subscribers)
           }
           view.findViewById<RecyclerView>(R.id.recyclerView).run {
               if (this!!.adapter == null) {
                   this.layoutManager = GridLayoutManager(
                       context, 2
                   )
                   this.itemAnimator = null
                   *//*   this.addItemDecoration(
                       MarginItemDecoration(
                           resources.getDimension(R.dimen.twelve_dp).toInt()
                       )
                   )*//*
                this.adapter =
                    SubscribersOverlayAdapter(
                        subscribers,
                        context
                    )
                this.isNestedScrollingEnabled = true

                if (subscribers.isNotEmpty()) {
                    */
        /**
         * show chats down updating
         * *//*
                } else {

                    */
        /**
         * Empty State
         * *//*
                    view.findViewById<RelativeLayout>(R.id.emptyState).run {
                        this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                            this.setImageResource(R.drawable.ic_subscribers_emptystate)
                        }
                        this.findViewById<TextView>(R.id.tvEmptyState).apply {
                            this.text = context.getString(R.string.no_chat_emptystate)
                        }
                        this.visibility = View.VISIBLE
                    }
                }

            }

        }*/
    }

    private fun populateSubscribers(list: List<SubscribersOverlayModel>) {
        subscribersCount = list.size
        if (this.recyclerView != null) {
            when {
                subscribersCount > 0 -> {
                    recyclerView!!.visibility = View.VISIBLE
                    emptyState!!.visibility = View.GONE
                }
                else -> {
                    recyclerView!!.visibility = View.GONE
                    emptyState!!.visibility = View.VISIBLE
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
            recyclerView = RecyclerView(context)
            recyclerView?.run {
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
                    .inflate(R.layout.overlay_emptystate, null)
            emptyState?.apply {
                this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                    setImageResource(R.drawable.ic_subscribers_emptystate)
                }
                this.findViewById<TextView>(R.id.tvEmptyState).apply {
                    text = context.getString(R.string.no_subscribers_emptystate)
                }
                visibility = View.VISIBLE
            }
            emptyState!!.visibility = View.VISIBLE
            recyclerView!!.visibility = View.GONE
            parentLayout!!.addView(recyclerView)
            parentLayout!!.addView(emptyState)

        }
        return parentLayout!!

    }


    override fun getView(): View {
        /**
         * Setting Subscribers in overlay
         * */

        Log.e("SubscribersOverlayPanel", "----")
        wireObserver()
        subscriberViewModel.setupInitialValue()

        return fillContent(view)
    }
}