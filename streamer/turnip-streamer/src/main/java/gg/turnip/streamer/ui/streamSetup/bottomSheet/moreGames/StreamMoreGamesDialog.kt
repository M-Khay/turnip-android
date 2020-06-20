package gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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

    private lateinit var viewModel: StreamMoreGameViewModel
    private lateinit var moreGames: ArrayList<Games>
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

       // viewModel = ViewModelProvider(this).get(StreamMoreGameViewModel::class.java)

        /*    viewModel.streamQualityList.observe(viewLifecycleOwner, Observer {
                if (it != null)
                    showStreamQualities(it)
            })*/
       /* sharedViewModel.sharedGames.observe(viewLifecycleOwner, Observer {
            if (it != null)
                showMoreGames(InstalledAppInfo.getInstalledApps(requireContext()))
        })*/
        showMoreGames(InstalledAppInfo.getInstalledApps(requireContext()))
    }

    private fun showMoreGames(list: ArrayList<StreamInstalledApp>) {

        if (rvMoreGames.adapter == null) {
            rvMoreGames.layoutManager = LinearLayoutManager(
                requireContext()
            )
            rvMoreGames.itemAnimator = null
            rvMoreGames.adapter =
                StreamMoreGamesAdapter(
                    list,
                    requireContext()
                )
            rvMoreGames.isNestedScrollingEnabled = true

            if (list.isNotEmpty()) {
                /**
                 * show network Recommendations
                 * */
            } //else /** empty state*/

        }

    }
}

