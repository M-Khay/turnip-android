package gg.turnip.android.streamSetup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import gg.turnip.android.R
import gg.turnip.android.streamSetup.gameSelect.GameListAdapter
import gg.turnip.android.streamSetup.gameSelect.GamesListResponse
import gg.turnip.android.streamSetup.gameSelect.StreamGameSelectViewModel
import gg.turnip.android.util.ui.MarginItemDecoration
import kotlinx.android.synthetic.main.fragment_stream_game_select.*

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class StreamGameSelectFragment : Fragment() {

    private lateinit var viewModel: StreamGameSelectViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stream_game_select, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(StreamGameSelectViewModel::class.java)
        viewModel.gamesList.observe(viewLifecycleOwner, Observer {
            if (it.isEmpty())
            /**
             * inco-operate empty state
             * */
            else showGames(it)
        })

        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            findNavController().navigate(R.id.action_StreamSelectFragment_to_StreamSetupFragment)
        }
    }

    private fun showGames(gamesList: ArrayList<GamesListResponse>) {
        try {
            if (rvGameList.adapter == null) {
                this.rvGameList.layoutManager = GridLayoutManager(
                    requireContext(),
                    2
                )
                rvGameList.itemAnimator = null
                rvGameList.addItemDecoration(
                    MarginItemDecoration(
                        resources.getDimension(R.dimen.twelve_dp).toInt()
                    )
                )
                rvGameList.adapter =
                    GameListAdapter(
                        gamesList,
                        requireContext()
                    )
                rvGameList.isNestedScrollingEnabled = true

                if (gamesList.isNotEmpty()) {
                    /**
                     * show games
                     * */
                } //else /** empty state*/
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
