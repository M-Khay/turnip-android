package com.rooms.ui.room.polls

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.*
import androidx.core.view.children
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.rooms_ui.R
import com.rooms.network.data.poll.PollOption
import com.rooms.ui.BaseNavFragment
import com.turnipstyle.util.RandomUtils.hideKeyboard
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_create_poll.*
import kotlinx.android.synthetic.main.fragment_room_members.back_icon

class CreatePollsFragment : BaseNavFragment() {

    var optionsCount : Int = 1
    val viewModel : AddPollViewModel by viewModels()
    val args : CreatePollsFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_create_poll, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        back_icon.setOnClickListener { findNavController().popBackStack() }
        options_container.removeAllViews()
        setUpDefaultState()
        add_option_container.setOnClickListener {
            addPollOptionView()
        }
        add_Poll_button.setOnClickListener {
            add_Poll_button.isClickable = false
            addPoll()
        }

        question_text.onFocusChangeListener = focusChangeListener
        wireObservers()

    }

    val focusChangeListener = View.OnFocusChangeListener { v, hasFocus -> if (!hasFocus)hideKeyboard(requireContext(),v) }

    private fun addPoll() {
        viewModel.addPoll(requireContext(),args.roomId,args.clubId,question_text.text.toString(),"",getAllPollOptions())
    }

    private fun getAllPollOptions(): List<PollOption> {
        val pollOptions : MutableList<PollOption> = mutableListOf()
        options_container.children.forEach {
            val text = it.findViewById<EditText>(R.id.option_text).text.toString()
            if (text.isNotEmpty()) {
                pollOptions.add(PollOption(text))
            }
        }
        return pollOptions
    }

    private fun setUpDefaultState() {
        addPollOptionView()
        addPollOptionView()
    }

    private fun checkEnableDoneButton() {
        add_Poll_button.isEnabled = question_text.text.isNotEmpty() && atLeastTwoOptionsFilled()
    }

    private fun atLeastTwoOptionsFilled(): Boolean {
        var optionsFilled = 0
        if (options_container.childCount > 0) {
            options_container.children.forEach {
                if (it.findViewById<EditText>(R.id.option_text).text.isNullOrEmpty()) {
                    return false
                } else {
                    optionsFilled++
                }
                if (optionsFilled > 1) {
                    return true
                }
            }
        }
        return true
    }

    private fun addPollOptionView() {
        val option =
            FrameLayout.inflate(requireContext(), R.layout.item_add_poll_option, null) as FrameLayout
        val params = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0,8,0,8)
        }

        val optionsET = option.findViewById<TextView>(R.id.option_text) as EditText
        optionsET.hint = getString(R.string.option_x,optionsCount.toString())
        val optionsCharacters = option.findViewById(R.id.options_charactors) as TextView

        optionsET.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                checkEnableDoneButton()
                val length : Int= s?.length  ?: 0
                optionsCharacters.text = "${length}/25"
            }

        })
        optionsET.onFocusChangeListener = focusChangeListener

        if (optionsCount > 3) {
            add_option_container.visibility = View.GONE
        }
        option.layoutParams = params
        if (optionsCount > 2) {
            option.requestFocus()
        }
        options_container.addView(option)
        optionsCount++
    }

    private fun wireObservers() {
        viewModel.addPollResponse.observe(viewLifecycleOwner, {
            when (it) {
                is Success<Any> -> {
                    Toast.makeText(
                        requireContext(),
                        "Poll Successfully Created",
                        Toast.LENGTH_SHORT
                    ).show()
                    findNavController().popBackStack()
                }
                is Error -> {

                }
                else -> {

                }
            }
        })

        question_text.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val length : Int = s?.length ?:0
                question_charactors.text = "${length}/100"
                checkEnableDoneButton()
            }

        })
    }


}