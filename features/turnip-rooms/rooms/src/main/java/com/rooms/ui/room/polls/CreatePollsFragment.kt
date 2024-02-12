package com.rooms.ui.room.polls

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.children
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentCreatePollBinding
import com.rooms.network.data.poll.PollOption
import com.rooms.ui.BaseNavFragment
import com.turnipstyle.util.RandomUtils.hideKeyboard
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Success

class CreatePollsFragment : BaseNavFragment() {

    var optionsCount : Int = 1
    val viewModel : AddPollViewModel by viewModels()
    val args : CreatePollsFragmentArgs by navArgs()

    private val binding : FragmentCreatePollBinding by viewBinding(FragmentCreatePollBinding::bind)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backIcon.setOnClickListener { findNavController().popBackStack() }
        binding.optionsContainer.removeAllViews()
        setUpDefaultState()
        binding.addOptionContainer.setOnClickListener {
            addPollOptionView()
        }
        binding.addPollButton.setOnClickListener {
            binding.addPollButton.isClickable = false
            addPoll()
        }

        binding.questionText.onFocusChangeListener = focusChangeListener
        wireObservers()

    }

    val focusChangeListener = View.OnFocusChangeListener { v, hasFocus -> if (!hasFocus)hideKeyboard(requireContext(),v) }

    private fun addPoll() {
        viewModel.addPoll(requireContext(),args.roomId,args.clubId,binding.questionText.text.toString(),"",getAllPollOptions())
    }

    private fun getAllPollOptions(): List<PollOption> {
        val pollOptions : MutableList<PollOption> = mutableListOf()
        binding.optionsContainer.children.forEach {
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
        binding.addPollButton.isEnabled = binding.questionText.text.isNotEmpty() && atLeastTwoOptionsFilled()
    }

    private fun atLeastTwoOptionsFilled(): Boolean {
        var optionsFilled = 0
        if (binding.optionsContainer.childCount > 0) {
            binding.optionsContainer.children.forEach {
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
            binding.addOptionContainer.visibility = View.GONE
        }
        option.layoutParams = params
        if (optionsCount > 2) {
            option.requestFocus()
        }
        binding.optionsContainer.addView(option)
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

        binding.questionText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val length : Int = s?.length ?:0
                binding.questionCharactors.text = "${length}/100"
                checkEnableDoneButton()
            }

        })
    }


}