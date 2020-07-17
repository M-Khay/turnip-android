package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayout
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamGameInstallDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames.StreamMoreGamesDialog
import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.InstalledAppInfo
import gg.turnip.streamer.utils.ui.MarginItemDecoration
import kotlinx.android.synthetic.main.bottom_buttons_layout.*
import kotlinx.android.synthetic.main.fragment_stream_game_select.*
import kotlinx.android.synthetic.main.fragment_streamer_overlay_widget.*


/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class StreamerGameSelectFragment : Fragment() {

    private lateinit var viewModel: StreamerGameSelectViewModel
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private var streamDescParam = StreamDescParam()

    private val dialogStreamMoreGames =
        StreamMoreGamesDialog()
    private val dialogGameNotInstalled =
        StreamGameInstallDialog()
    private var streamerGameListAdapter: StreamerGameListAdapter? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stream_game_select, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //changing status bar color
        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.color150)

        viewModel = ViewModelProvider(this).get(StreamerGameSelectViewModel::class.java)

        showLoadingUI(true)  //loader

        viewModel.moodBeforeGame.observe(viewLifecycleOwner, Observer {
            showLoadingUI(false)
            if (it != null)
                showStreamOptions(it)
        })

        sharedViewModel.gamePackageNameFromInstalledApps.observe(viewLifecycleOwner, Observer {
            when {
                it != null -> {
                    val selectedGames = InstalledAppInfo.getInstallGameInfo(requireContext(), it)
                    if (selectedGames.isNotEmpty())
                        tvMoreGames.text =
                            selectedGames[0].name
                    streamDescParam.game = selectedGames[0].name
                    sharedViewModel.selectedGamePackageName.postValue(selectedGames[0].packageName)
                    sharedViewModel.selectedGame.postValue(
                        Games(
                            null,
                            selectedGames[0].name,
                            null,
                            null,
                            selectedGames[0].packageName,
                            null
                        )
                    )
                    streamerGameListAdapter?.unCheckGames()
                    streamerGameListAdapter?.notifyDataSetChanged()
                }
                else -> tvMoreGames.text =
                    requireContext().resources.getString(R.string.more_games)
            }
        })

        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            if (InstalledAppInfo.isAppAlreadyInstalled(
                    requireContext(),
                    sharedViewModel.selectedGamePackageName.value.toString()
                )
            ) {// pass to next
                sharedViewModel.streamDescParam.postValue(streamDescParam)
                sharedViewModel.streamTitle = null
                sharedViewModel.streamDescription = null
                findNavController().navigate(R.id.action_StreamGameSelectFragment_to_StreamDescFragment)
            } else {
                //Game not installed
                sharedViewModel.streamDescParam.postValue(streamDescParam)
                if (!dialogGameNotInstalled.isVisible) dialogGameNotInstalled.show(
                    requireActivity().supportFragmentManager,
                    dialogGameNotInstalled.tag
                )
            }

        }

        tvMoreGames.setOnClickListener {
            if (!dialogStreamMoreGames.isVisible) dialogStreamMoreGames.show(
                requireActivity().supportFragmentManager,
                dialogStreamMoreGames.tag
            )
        }
        btnBack.setOnClickListener {
            requireActivity().onBackPressed()
        }
        /**
         * request for medata and save it to shared viewmodel
         * */
        if (AuthUtils.isUserTokenPresent()) {
            sharedViewModel.meData(AuthUtils.getAccessToken())
        }

    }

    private fun setMoodChips(moods: ArrayList<Moods>) {
        for (moodChip in moods) {
            val mChip: Chip =
                layoutInflater.inflate(R.layout.item_chip, null, false) as Chip
            mChip.text = moodChip?.emoji + " " + moodChip?.text
            val paddingDp = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12f,
                resources.displayMetrics
            ).toInt()
            mChip.run {
                setPadding(paddingDp, 0, paddingDp, 0)
                setOnClickListener {
                    streamDescParam.mood = mChip.text.toString()
                }
            }
            chipsMood.addView(mChip)

            when {
                sharedViewModel.streamDescParam.value != null -> {
                    when (sharedViewModel.streamDescParam.value!!.mood) {
                        mChip.text.toString() -> {
                            mChip.isChecked = true
                            streamDescParam.mood = mChip.text.toString()
                        }
                    }
                }
                else -> {
                    when (moodChip) {
                        moods[0] -> {
                            mChip.isChecked = true
                            streamDescParam.mood = mChip.text.toString()
                        }
                    }
                }
            }

        }
    }

    private fun setTeamOptionsChips(teamOptions: ArrayList<String>) {
        for (teamOption in teamOptions) {
            val mChip: Chip =
                layoutInflater.inflate(R.layout.item_chip, null, false) as Chip
            mChip.text = teamOption
            val paddingDp = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12f,
                resources.displayMetrics
            ).toInt()
            mChip.run {
                setPadding(paddingDp, 0, paddingDp, 0)
                setOnClickListener {
                    streamDescParam.team = mChip.text.toString()
                }
            }
            chipsTeamOptions.addView(mChip)


            when {
                sharedViewModel.streamDescParam.value != null -> {
                    when (sharedViewModel.streamDescParam.value!!.team) {
                        mChip.text.toString() -> {
                            mChip.isChecked = true
                            streamDescParam.team = mChip.text.toString()
                        }
                    }
                }
                else -> {
                    when (teamOption) {
                        teamOptions[0] -> {
                            mChip.isChecked = true
                            streamDescParam.team = mChip.text.toString()
                        }
                    }
                }
            }

        }
    }

    private fun setLanguages(languages: ArrayList<String>) {
        for (language in languages) {
            val mChip: Chip =
                layoutInflater.inflate(R.layout.item_chip, null, false) as Chip
            mChip.text = language
            val paddingDp = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12f,
                resources.displayMetrics
            ).toInt()
            mChip.run {
                setPadding(paddingDp, 0, paddingDp, 0)
                setOnClickListener {
                    streamDescParam.language = mChip.text.toString()
                }
            }
            chipsLanguages.addView(mChip)

            when {
                sharedViewModel.streamDescParam.value != null -> {
                    when (sharedViewModel.streamDescParam.value!!.language) {
                        mChip.text.toString() -> {
                            mChip.isChecked = true
                            streamDescParam.language = mChip.text.toString()
                        }
                    }
                }
                else -> {
                    when (language) {
                        languages[0] -> {
                            mChip.isChecked = true
                            streamDescParam.language = mChip.text.toString()
                        }
                    }
                }
            }

        }
    }

    private fun showStreamOptions(streamOptions: GameSetupStreamOptionsResponse) {
        try {
            showLoadingUI(false)  //loader
            /**
             * mood - Mood setup
             * */
            val moods = streamOptions.data.moods
            setMoodChips(moods)

            /**
             * Team Options setup
             * */
            val teamOptions = streamOptions.data.teamOptions
            setTeamOptionsChips(teamOptions)

            /**
             * Language setup
             * */
            val languages = streamOptions.data.languages
            setLanguages(languages)

            /**
             * Games Grid
             * */
            val games = streamOptions.data.games
            sharedViewModel.featuredGames = games
            if (games.size > 6) sharedViewModel.featuredGames =
                games.slice(0..5) as ArrayList<Games>
            /**
             * sharing game list so more games bottomsheet could access it
             * */
            if (rvGameList.adapter == null) {
                this.rvGameList.layoutManager = GridLayoutManager(
                    requireContext(),
                    3
                )
                rvGameList.itemAnimator = null
                rvGameList.addItemDecoration(
                    MarginItemDecoration(
                        resources.getDimension(R.dimen.eight_dp).toInt(), true
                    )
                )
                var positionToSelect = 0
                if (sharedViewModel.selectedGame.value != null) {
                    positionToSelect = games.indexOf(sharedViewModel.selectedGame.value!!)
                }
                streamerGameListAdapter = StreamerGameListAdapter(
                    games,
                    requireContext(),
                    positionToSelect
                )
                rvGameList.adapter = streamerGameListAdapter
                streamerGameListAdapter?.setListener(object : StreamerGameListAdapter.GameListener {
                    override fun onClick(game: Games) {
                        //selected game
                        streamDescParam.game = game.title
                        sharedViewModel.selectedGamePackageName.postValue(game.packageName)
                        sharedViewModel.gamePackageNameFromInstalledApps.postValue(null)
                        sharedViewModel.selectedGame.postValue(game)

                    }
                })
                rvGameList.isNestedScrollingEnabled = true

                if (games.isNotEmpty()) {
                    /**
                     * show games
                     * */
                } //else /** empty state*/

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showLoadingUI(isLoading: Boolean) {
        if (isLoading) {
            llProgressBar.visibility = View.VISIBLE
            nestedScrollView.visibility = View.GONE
            btnNext.visibility = View.GONE
            btnBack.visibility = View.GONE
        } else {
            llProgressBar.visibility = View.GONE
            nestedScrollView.visibility = View.VISIBLE
            btnBack.visibility = View.VISIBLE
            btnNext.visibility = View.VISIBLE
        }

    }
}
