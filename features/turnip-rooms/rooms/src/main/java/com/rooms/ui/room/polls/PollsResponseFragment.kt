package com.rooms.ui.room.polls

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat.getDrawable
import androidx.core.view.updatePadding
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentPollsResponsesBinding
import com.rooms.firebaseDatabase.data.PollState
import com.rooms.network.data.poll.PollSummary
import com.rooms.network.data.poll.PollSummaryResponse
import com.rooms.network.data.poll.PollUserData
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.polls.response.PollResponseBottomsheet
import com.rooms.util.AudioRoomCommonUtils.dpToPixel
import com.turnipstyle.UiUtil.getScreenWidth
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Success

class PollsResponseFragment : BaseNavFragment() {

    val args: PollsResponseFragmentArgs by navArgs()
    val viewModel: PollsResponseViewModel by viewModels()
    val commonViewModel : PollBottomsheetViewModel by viewModels()

    private val binding : FragmentPollsResponsesBinding by viewBinding(FragmentPollsResponsesBinding::bind)


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_polls_responses, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        wireObservers()
        viewModel.fetchPollsSummary(requireContext(), args.pollId)
    }

    private fun initView() {
        binding.backIcon.setOnClickListener {
            findNavController().popBackStack()
        }

    }

    private fun wireObservers() {
        viewModel.pollDetailsResponse.observe(viewLifecycleOwner, {
            when (it) {
                is Success<PollSummaryResponse> -> {
                    Log.d(TAG, "pollDetailsResponse: ${it.data}")

                    populateData(it.data.data)
                    setUpActionsFloatingView(it.data.data)
                }
                is Error -> {
                    Log.d(TAG, "pollDetailsResponse: error $it")
                }
                else -> {

                }
            }
        })
    }

    private fun setUpActionsFloatingView(data: PollSummary) {
        if (args.isAdmin) {
            binding.pollActions.visibility = View.VISIBLE

            binding.pollActions.visibility = View.VISIBLE
            binding.pollActions.setOnClickListener {
                binding.actionsContainer.visibility = View.VISIBLE
            }

            binding.actionsContainer.setOnClickListener {
                binding.actionsContainer.visibility = View.GONE
            }
            if (data.state != PollState.ENDED.state) {
                binding.endPoll.visibility = View.VISIBLE
                binding.endPoll.setOnClickListener {
                    commonViewModel.endPoll(requireContext(),data._id)
                    binding.actionsContainer.visibility = View.GONE
                    goBack()
                }
            } else {
                binding.endPoll.visibility = View.GONE
            }


            binding.deletePoll.setOnClickListener {
                commonViewModel.deletePoll(requireContext(),data._id)
                binding.actionsContainer.visibility = View.GONE
                goBack()
            }
        }
    }

    private fun goBack() {
        findNavController().popBackStack()
    }

    private fun populateData(data: PollSummary) {
        binding.question.text = data.title
        binding.voteCount.text = getString(R.string.x_votes, data.responseCount.toString())

        binding.answersContainer.removeAllViews()
        binding.answersDetailsContainer.removeAllViews()

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 16, 0, 16)
        }

        val paramsDetails = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 0, 0, 0)
        }

        val maxFillViewWidth : Int= getScreenWidth() - 2* dpToPixel(16,requireContext())

        data.options.forEach {

            val option = ConstraintLayout.inflate(
                context,
                R.layout.item_summary_poll_option,
                null
            ) as ConstraintLayout
            option.layoutParams = params

            val votePercent: Int =
                if (data.responseCount > 0) (it.count * 100) / data.responseCount else 0
            option.findViewById<TextView>(R.id.vote_percent).text = "${votePercent}%"
            option.findViewById<TextView>(R.id.option_text).text = it.text

            val bgView = option.findViewById<View>(R.id.fill_background)
            bgView.layoutParams.width = (maxFillViewWidth * Math.max(votePercent, 2)) / 100
            binding.answersContainer.addView(option)

            if (it.count > 0) {

                val usersView = ConstraintLayout.inflate(
                    context,
                    R.layout.item_summary_poll_users,
                    null
                ) as ConstraintLayout
                usersView.layoutParams = paramsDetails

                usersView.findViewById<TextView>(R.id.vote_count_option).text =
                    getString(R.string.x_votes, it.count.toString())
                usersView.findViewById<TextView>(R.id.option_text).text = it.text


                if (it.userList.isNotEmpty()) {
                    val userToShow = if (it.userList.size > 4) 4 else it.userList.size
                    val imageViewContainer = usersView.findViewById<LinearLayout>(R.id.users_faces)


                    var addNegativePadding = false

                    for (i in 0 until userToShow) {
                        val view = ImageView(requireContext())

                        val vp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(
                            dpToPixel(32, requireContext()),
                            dpToPixel(32, requireContext())
                        ).apply { marginStart = if (addNegativePadding)  -16 else 0 }
                        view.updatePadding(4,4,4,4)
                        addNegativePadding = true
                        view.layoutParams = vp
                        Glide.with(requireContext()).load(it.userList[i].profilePic).circleCrop()
                            .into(view)
                        view.background = getDrawable(requireContext(),R.drawable.image_stroke_circular_black)
                        imageViewContainer.addView(view)
                    }
                    usersView.findViewById<TextView>(R.id.view_all_tv).setOnClickListener { view ->
                        showAllResponses(it.userList, it.text)
                    }
                }
                binding.answersDetailsContainer.addView(usersView)
            }
        }
    }

    private fun showAllResponses(userList: List<PollUserData>, title: String) {
        PollResponseBottomsheet.newInstance(userList, title)
            .show(childFragmentManager, "PollResponseBottomsheet")
    }

    companion object {
        const val TAG = "PollsResponseFragment"
    }
}