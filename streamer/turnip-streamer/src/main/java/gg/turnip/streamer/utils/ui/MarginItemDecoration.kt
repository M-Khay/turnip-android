package gg.turnip.streamer.utils.ui

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class MarginItemDecoration(private val spaceHeight: Int, private val evenSpacing: Boolean) :
    RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
        outRect: Rect, view: View,
        parent: RecyclerView, state: RecyclerView.State
    ) {
        with(outRect) {

            if (!evenSpacing) {
                if (parent.getChildAdapterPosition(view) % 2 == 0) {
                    top = 0
                    left = 0
                    right = spaceHeight
                    bottom = spaceHeight * 2
                } else {
                    top = 0
                    left = spaceHeight
                    right = 0
                    bottom = spaceHeight * 2
                }
            }
            else{
                top =spaceHeight
                left =spaceHeight
                right =spaceHeight
                bottom =spaceHeight
            }

        }
    }
}