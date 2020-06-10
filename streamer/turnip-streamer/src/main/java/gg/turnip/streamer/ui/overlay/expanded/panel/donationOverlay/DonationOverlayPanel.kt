package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel

class DonationOverlayPanel(
    private val view: View,
    private val donations: ArrayList<DonationOverlayModel>
) :
    OverlayPanel {
    init {
        view.findViewById<TextView>(R.id.tvTitle).apply {
            this.text = context.getString(R.string.donations)
        }

        view.findViewById<RecyclerView>(R.id.recyclerView).run {
            if (this!!.adapter == null) {
                this.layoutManager = LinearLayoutManager(
                    context
                )
                this.itemAnimator = null
                /*   this.addItemDecoration(
                       MarginItemDecoration(
                           resources.getDimension(R.dimen.twelve_dp).toInt()
                       )
                   )*/
                this.adapter =
                    DonationOverlayAdapter(
                        donations,
                        context
                    )
                this.isNestedScrollingEnabled = true

                if (donations.isNotEmpty()) {
                    /**
                     * show chats down updating
                     * */
                } else {
                    /**
                     * Empty State
                     * */
                    view.findViewById<RelativeLayout>(R.id.emptyState).run {
                        this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                            this.setImageResource(R.drawable.ic_donations_emptystate)
                        }
                        this.findViewById<TextView>(R.id.tvEmptyState).apply {
                            this.text = context.getString(R.string.no_donations_emptystate)
                        }
                        this.visibility = View.VISIBLE
                    }
                }

            }

        }

    }

    override fun getView(): View {
        /**
         * Setting Donations in overlay
         * */
        Log.e("DonationOverlayPanel", "----")

        return view
    }
}