package gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamMoreGameViewModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.Games
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamInstalledApp
import gg.turnip.streamer.utils.InstalledAppInfo
import kotlinx.android.synthetic.main.bottomsheet_more_games.*

class StreamMoreGamesDialog : BottomSheetDialogFragment() {
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_more_games, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val featuredGames = sharedViewModel.featuredGames
        val installedApps = InstalledAppInfo.getInstalledApps(requireContext())
        val streamInstalledAppIterator = installedApps.iterator()


        for (games in featuredGames) {
            while (streamInstalledAppIterator.hasNext()) {
                val installedGame = streamInstalledAppIterator.next()
                if (installedGame.packageName == games.packageName) {
                    streamInstalledAppIterator.remove()
                }
            }
            // android N minimum supported for below
            // installedApps.removeIf { t: StreamInstalledApp -> t.packageName!! == games.packageName }
        }


        if (installedApps.isNotEmpty()) showMoreGames(installedApps) else emptyState.visibility =
            View.VISIBLE

    }


    private fun showMoreGames(list: ArrayList<StreamInstalledApp>) {
        Log.e("-----", list.toString())
        if (rvMoreGames.adapter == null) {
            rvMoreGames.layoutManager = LinearLayoutManager(
                requireContext()
            )
            rvMoreGames.itemAnimator = null
            rvMoreGames.adapter =
                StreamMoreGamesAdapter(
                    list,
                    requireContext()
                ) {
                    sharedViewModel.selectedGamePackageName.postValue(it.packageName)
                    // to show at more games
                    sharedViewModel.gamePackageNameFromInstalledApps.postValue(it.packageName)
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
}

