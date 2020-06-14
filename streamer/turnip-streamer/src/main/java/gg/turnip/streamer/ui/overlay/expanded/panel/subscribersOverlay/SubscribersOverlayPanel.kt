package gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay

import android.util.Log
import android.view.View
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
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayAdapter
import gg.turnip.streamer.utils.ui.MarginItemDecoration

class SubscribersOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val subscriberViewModel: SubscribersOverlayViewModel
) :
    OverlayPanel {

    private var recyclerView: RecyclerView? = null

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
        recyclerView?.adapter.let {
            (it as SubscribersOverlayAdapter).updateSubscriberList(list)
            if (list.isNotEmpty()) {
                /**
                 * show chats down updating
                 * */
            } else {

                /**
                 * Empty State
                 * */
                /*   view.findViewById<RelativeLayout>(R.id.emptyState).run {
                       this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                           this.setImageResource(R.drawable.ic_subscribers_emptystate)
                       }
                       this.findViewById<TextView>(R.id.tvEmptyState).apply {
                           this.text = context.getString(R.string.no_chat_emptystate)
                       }
                       this.visibility = View.VISIBLE
                   }*/
            }
        }
    }

    private fun wireObserver() {
        subscriberViewModel.subscriberEvents.observe(lifecycleOwner, Observer {
            populateSubscribers(it)
        })
    }

    private fun fillContent(view: View): View {
        view!!.run {
            recyclerView = RecyclerView(context)
            recyclerView?.run {
                if (this!!.adapter == null) {
                    this.layoutManager = GridLayoutManager(
                        context, 2
                    )
                    this.itemAnimator = null
                    /*   this.addItemDecoration(
                    MarginItemDecoration(
                        resources.getDimension(R.dimen.twelve_dp).toInt()
                    )
                    )*/
                    this.adapter = SubscribersOverlayAdapter(context)
                    this.isNestedScrollingEnabled = true
                }

            }


        }

        return recyclerView!!
    }


    override fun getView(): View {
        /**
         * Setting Subscribers in overlay
         * */

        Log.e("SubscribersOverlayPanel", "----")
        wireObserver()
        return fillContent(view)
    }
}