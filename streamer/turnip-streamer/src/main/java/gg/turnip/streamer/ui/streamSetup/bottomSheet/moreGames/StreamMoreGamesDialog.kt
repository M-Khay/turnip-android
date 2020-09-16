package gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.Games
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.InstalledAppInfo
import kotlinx.android.synthetic.main.bottomsheet_more_games.*

class StreamMoreGamesDialog : BottomSheetDialogFragment() {
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_more_games, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (sharedViewModel.moreGames != null) {
            val list =
                sharedViewModel.moreGames
            if (list.isNotEmpty()) showMoreGames(list) else emptyState.visibility =
                View.VISIBLE
        }

    }

    private fun showMoreGames(list: ArrayList<Games>) {
        if (rvMoreGames.adapter == null) {
            rvMoreGames.layoutManager = LinearLayoutManager(
                requireContext()
            )
            rvMoreGames.itemAnimator = null

            rvMoreGames.adapter =
                StreamMoreGamesAdapter(
                    list,
                    requireContext(),
                    sharedViewModel.selectedGameFromMoreGames.value
                ) {
                    sharedViewModel.selectedGamePackageName.postValue(it.packageName)
                    sharedViewModel.selectedGameFromMoreGames.postValue(it)
                    dismiss()
                }
            rvMoreGames.isNestedScrollingEnabled = true

            if (list.isNotEmpty()) {
                /**
                 * show network Recommendations
                 * */
            } //else /** empty state*/

        }

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        AnalyticsApiImpl.track(requireContext(),Constants.TRACK_CLOSE_MORE_GAMES)
    }

}

