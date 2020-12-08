package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.material.chip.Chip
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamGameInstallDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames.StreamMoreGamesDialog
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.InstalledAppInfo
import gg.turnip.streamer.utils.ui.MarginItemDecoration
import kotlinx.android.synthetic.main.fragment_stream_game_select.*
import kotlinx.android.synthetic.main.stream_setup_footer_layout.*


/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class StreamerGameSelectFragment : BaseNavFragment() {

    private lateinit var viewModel: StreamerGameSelectViewModel
    private val sharedViewModel: StreamerSharedViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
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

        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.STREAM_SETUP,
            Constants.PROP_GAME_SELECTION
        )

        btnNext.text = resources.getString(R.string.next_stream_info_text)

        configureUI()
        wireListeners()
    }

    private fun configureUI() {
        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.color150)

        showLoadingUI(true)  //loader

        btnNext.setOnClickListener {
            if (InstalledAppInfo.isAppAlreadyInstalled(
                    requireContext(),
                    sharedViewModel.selectedGamePackageName.value.toString()
                )
            ) {// pass to next
                AnalyticsApiImpl.track(
                    requireContext(),
                    Constants.TRACK_CLICK_NEXT + Constants.TRACK_GAME_SELECTION
                )
                sharedViewModel.streamDescParam.postValue(streamDescParam)
                sharedViewModel.streamTitle = null
                sharedViewModel.streamDescription = null
                if (findNavController().currentDestination?.id == R.id.StreamGameSelectFragment)
                    findNavController().navigate(R.id.action_StreamGameSelectFragment_to_StreamDescFragment)
            } else {
                //Game not installed
                sharedViewModel.streamDescParam.postValue(streamDescParam)
                if (!dialogGameNotInstalled.isVisible)
                    findNavController().navigate(R.id.action_StreamGameSelectFragment_to_StreamGameInstallDialog)
                /* dialogGameNotInstalled.show(
                    requireParentFragment().requireParentFragment().childFragmentManager,
                    dialogGameNotInstalled.tag
                )*/
            }

        }

        tvMoreGames.setOnClickListener {
            AnalyticsApiImpl.track(requireContext(), Constants.TRACK_OPEN_MORE_GAMES)

            if (!dialogStreamMoreGames.isVisible)
                findNavController().navigate(R.id.action_StreamGameSelectFragment_to_StreamMoreGamesDialog)
//                dialogStreamMoreGames.show(
//                requireParentFragment().requireParentFragment().childFragmentManager,
//                dialogStreamMoreGames.tag
//            )
        }

        btnBack.setOnClickListener {
            requireActivity().onBackPressed()
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_BACK + Constants.TRACK_GAME_SELECTION
            )
        }


    }

    private fun wireListeners() {
        viewModel = ViewModelProvider(this).get(StreamerGameSelectViewModel::class.java)

        viewModel.moodBeforeGame.observe(viewLifecycleOwner, Observer {
            showLoadingUI(false)
            if (it != null)
                showStreamOptions(it)
        })

        sharedViewModel.selectedGameFromMoreGames.observe(viewLifecycleOwner, Observer {
            when {
                it != null -> {
                    tvMoreGames.text =
                        it.title
                    if (it.drawableImage == null) Glide.with(this)
                        .asBitmap()
                        .load(it.iconUrl)
                        //.centerCrop()
                        .circleCrop()
                        .into(object : CustomTarget<Bitmap>() {
                            override fun onResourceReady(
                                resource: Bitmap,
                                transition: Transition<in Bitmap>?
                            ) {
                                setMoreGameDrawableIconLeft(resource)
                            }

                            override fun onLoadCleared(placeholder: Drawable?) {
                            }
                        }) else {
                        setMoreGameDrawableIconLeft(
                            Config.getCroppedBitmap(Config.getBitmapFromDrawable(it.drawableImage))!!
                        )
                    }
                    streamDescParam.game = it.title
                    sharedViewModel.selectedGamePackageName.postValue(it.packageName)
                    sharedViewModel.selectedGame.postValue(
                        it
                    )
                    streamerGameListAdapter?.unCheckGames()
                    streamerGameListAdapter?.notifyDataSetChanged()
                }
                else -> {
                    tvMoreGames.text =
                        requireContext().resources.getString(R.string.more_games)
                    tvMoreGames.setCompoundDrawablesWithIntrinsicBounds(
                        0,
                        0,
                        R.drawable.ic_down,
                        0
                    )

                }
            }
        })
    }

    private fun setMoodChips(moods: ArrayList<Moods>) {
        for (moodChip in moods) {
            val mChip: Chip =
                layoutInflater.inflate(R.layout.item_chip, null, false) as Chip
            mChip.text = moodChip.emoji + " " + moodChip.text
            val paddingDp = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12f,
                resources.displayMetrics
            ).toInt()
            mChip.run {
                setPadding(paddingDp, 0, paddingDp, 0)
                setOnClickListener {
                    mChip.text.toString().run {
                        streamDescParam.mood = this
                        AnalyticsApiImpl.track(
                            context, Constants.TRACK_MOOD,
                            Property(Constants.MOOD, this)
                        )
                    }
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
                    mChip.text.toString().run {
                        streamDescParam.team = this
                        AnalyticsApiImpl.track(
                            context, Constants.TRACK_SELECT_PLAYING_WITH,
                            Property(Constants.TEAM_OPTIONS, this)
                        )
                    }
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
                    mChip.text.toString().run {
                        streamDescParam.language = this
                        AnalyticsApiImpl.track(
                            context,
                            Constants.TRACK_LANGUAGE,
                            Property(Constants.LANGUAGE, this)
                        )
                    }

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
            var games = streamOptions.data.games
            sharedViewModel.featuredGames = games
            if (games.size > 6) games =
                games.slice(0..5) as ArrayList<Games>

            //setting up more games and installed apps on top
            sharedViewModel.setMoreGamesIntersectionWithInstalledApps()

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
                        sharedViewModel.selectedGameFromMoreGames.postValue(null)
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

    private fun setMoreGameDrawableIconLeft(bitmap: Bitmap) {


        val resizedBitmap = Bitmap.createScaledBitmap(
            bitmap!!, 90, 90, false
        )
        val drawable: Drawable = BitmapDrawable(resources, resizedBitmap)
        val rightArrowIcon =
            ContextCompat.getDrawable(requireContext(), R.drawable.ic_down)
        tvMoreGames.compoundDrawablePadding = 20
        tvMoreGames.setCompoundDrawablesWithIntrinsicBounds(
            drawable,
            null,
            rightArrowIcon,
            null
        )
    }
}
