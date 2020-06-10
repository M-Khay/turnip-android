package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel

class DonationOverlayPanel(view: View, donations: ArrayList<DonationOverlayModel>) :
    OverlayPanel {

    init {
        /**
         * Setting Donations in overlay
         * */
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
                } //else /** empty state*/

            }

        }

    }

    override fun getView(): View {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }
}