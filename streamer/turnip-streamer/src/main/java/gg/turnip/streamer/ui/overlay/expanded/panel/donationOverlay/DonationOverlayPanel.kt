package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel

class DonationOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val donationViewModel: DonationOverlayViewModel
) :
    OverlayPanel {
    private var recyclerView: RecyclerView? = null
    private var emptyState: View? = null
    private var donationCount = 0

    init {

        fillContent(view)

        /*view.findViewById<TextView>(R.id.tvTitle).apply {
            this.text = context.getString(R.string.donations)
        }
*/

    }

    private fun populateDonation(list: List<DonationOverlayModel>) {
        donationCount = list.size
        if (donationCount == 1) fillContent(view)
        if (list.isNotEmpty()) recyclerView?.adapter.let {
            (it as DonationOverlayAdapter).updateDonationList(list)
            donationCount = list.size
        }
    }

    private fun wireObserver() {
        donationViewModel.donationEvents.observe(lifecycleOwner, Observer {
            populateDonation(it)
        })
    }


    private fun fillContent(view: View): View {
        if (donationCount == 0) {
            view.run {
                emptyState =
                    LayoutInflater.from(context)
                        .inflate(R.layout.overlay_emptystate, null)
                emptyState?.apply {
                    this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                        this.setImageResource(R.drawable.ic_donations_emptystate)
                    }
                    this.findViewById<TextView>(R.id.tvEmptyState).apply {
                        this.text = context.getString(R.string.no_donations_emptystate)
                    }
                    visibility = View.VISIBLE
                }
            }
            return emptyState!!

        } else {
            view.run {
                recyclerView = RecyclerView(context)
                recyclerView.run {
                    if (this!!.adapter == null) {
                        layoutManager = LinearLayoutManager(
                            context
                        ).apply {
                            stackFromEnd = false
                            reverseLayout = true
                        }
                        itemAnimator = null
                        /*   this.addItemDecoration(
                               MarginItemDecoration(
                                   resources.getDimension(R.dimen.twelve_dp).toInt()
                               )
                           )*/
                        adapter =
                            DonationOverlayAdapter(context)
                        isNestedScrollingEnabled = true
                    }
                }

            }
            return recyclerView!!
        }

    }


    override fun getView(): View {
        wireObserver()
        donationViewModel.setupInitialValue()
        return fillContent(view)
    }

}


