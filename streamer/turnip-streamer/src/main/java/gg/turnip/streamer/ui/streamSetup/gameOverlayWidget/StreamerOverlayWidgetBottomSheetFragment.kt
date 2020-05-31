package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget

import android.app.Dialog
import android.os.Bundle
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_stream_overlay_widget_bottom_sheet.*
import kotlinx.android.synthetic.main.fragment_stream_overlay_widget_bottom_sheet.view.*

/**
 *
 * A fragment that shows a list of items as a modal bottom sheet.
 *
 * You can show this modal bottom sheet from your activity like this:
 * <pre>
 *    StreamOverlayWidgetBottomSheetFragmentListDialogFragment.newInstance(30).show(supportFragmentManager, "dialog")
 * </pre>
 */
class StreamOverlayWidgetBottomSheetFragment : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view  = inflater.inflate(
            R.layout.fragment_stream_overlay_widget_bottom_sheet,
            container,
            false
        )
        return view
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog =  super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val dialog = it as BottomSheetDialog
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
                resources.displayMetrics.run{
                    dialog.behavior.peekHeight = (this.heightPixels * .75).toInt()
                }

                this.parent.parent.requestLayout()
//                BottomSheetBehavior.from(this).state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        return dialog
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.view_pager.adapter = StreamOverlayWidgetBottomSheetPagerAdapter(this)
        TabLayoutMediator(view.tab_layout, view.view_pager) { tab, position ->
            tab.text = when (position) {
                0 -> "Info Bar"
                else -> "Widgets"
            }
        }.attach()
    }

    companion object {

        fun newInstance(): StreamOverlayWidgetBottomSheetFragment =
            StreamOverlayWidgetBottomSheetFragment()

    }
}
