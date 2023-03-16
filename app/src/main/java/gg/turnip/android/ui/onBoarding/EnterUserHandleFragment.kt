package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.text.Editable

import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText

import android.widget.TextView
import androidx.annotation.CheckResult
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.rooms.ui.views.listeners.TurnipSingleClickListener
import com.turnipstyle.util.TextUtil
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.CheckUserHandleResponse
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_enter_user_handle.*
import kotlinx.android.synthetic.main.fragment_enter_user_handle.view.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import java.util.regex.Pattern

class EnterUserHandleFragment : Fragment() {

    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })

    var userHandleTv: TextView? = null
//    var userNameTv: TextView? = null
//    var userNameEt: EditText? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_enter_user_handle, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.login_flow.text = TextUtil.getUnderLinedText(
            requireContext(),
            R.string.existing_user_text,
            R.string.existing_user_underline_text
        )
        OnboardingUtils.getUserOnboardedHandleOnlyOnce()?.let {
            if (it.isNotEmpty()) {
                enter_handle_et.setText(it)
                userOnboardingViewModel.setEnteredProfileHandle(it)
                findNavController().navigate(R.id.action_enterUserHandleFragment_to_addProfilePictureFragment)
            }
        }

        OnboardingUtils.getUserOnboardedHandle()?.let {
            enter_handle_et.setText(it)
        }

        userHandleTv = view.enter_handle_tv
//        userNameTv = view.enter_username_tv
//        userNameEt = view.enter_username_et
        wireListener()
        wireObserver()
    }

    override fun onResume() {
        super.onResume()

        enter_handle_et.setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
        checkUserHandle(
            userOnboardingViewModel.getTrimmedUserName(enter_handle_et.text.toString()) ?: ""
        )
    }

    private fun wireObserver() {

        userOnboardingViewModel.userNameAvailabilityResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<CheckUserHandleResponse> -> {
                    if (it.data.data.valid) {
                        setUserHandleState(null, UserHandleState.AVAILABLE)
                        userOnboardingViewModel.setEnteredProfileHandle(it.data.data.username)
                    } else {

                        setUserHandleState(null, UserHandleState.UNAVAILABLE,it.data.data.reason)
                    }
                }
                is Loading -> {
                    continue_button.isEnabled = false
                }
                is Failed -> {
                    setUserHandleState(null, UserHandleState.UNAVAILABLE)
                    continue_button.isEnabled = false
                    handle_available_iv.visibility = View.INVISIBLE

                    userOnboardingViewModel.setEnteredProfileHandle("")
                    Log.d(
                        "Error Message",
                        "api error ${it.apiErrorMessage} , exception ${it.exception}"
                    )
                }
            }
        }
    }

    private fun wireListener() {
        login_flow.setOnClickListener {
            initiateLogin(true)
        }
        back_button.setOnClickListener {
            findNavController().popBackStack()
        }

        enter_handle_et.textChanges().debounce(200)
            .onEach {
                checkUserHandle(userOnboardingViewModel.getTrimmedUserName(it.toString()) ?: "")
            }
            .launchIn(lifecycleScope)

        continue_button.setOnClickListener(object : TurnipSingleClickListener() {
            override fun performClick(v: View?) {
                continue_button.isEnabled = false
                OnboardingUtils.saveUserOnboardedHandle(userOnboardingViewModel.enteredProfileHandle)
                findNavController().navigate(R.id.action_enterUserHandleFragment_to_addProfilePictureFragment)
            }
        })
    }

    private fun isUserHandleValid(userHandleText: String): Boolean {
        if (userHandleText.isEmpty() || userHandleText.length == 1) {
            setUserHandleState(userHandleText, UserHandleState.DEFAULT)
            return false
        }
        if (doesUserHandleContainsInvalidCharacter(userHandleText)) {
            setUserHandleState(userHandleText, UserHandleState.INVALID_CHARACTER)
            return false
        }
        if (userHandleText.length < 4) {
            setUserHandleState(userHandleText, UserHandleState.SIZE_TOO_SMALL)
            return false
        }
        return true
    }


    private fun setUserHandleState(userHandleText: String?, userHandleSate: UserHandleState,reason:String="") {
        var trimmedUserHandleText = userOnboardingViewModel.getTrimmedUserName(userHandleText ?: "")
        when (userHandleSate) {
            UserHandleState.DEFAULT -> {
                continue_button.isEnabled = false
                user_handle_correct.visibility = View.GONE
                user_handle_error.visibility = View.GONE
                handle_character_count.visibility = View.GONE
                handle_available_iv.visibility = View.INVISIBLE
            }
            UserHandleState.SIZE_TOO_SMALL -> {
                continue_button.isEnabled = false
                user_handle_correct.visibility = View.GONE
                user_handle_error.visibility = View.VISIBLE
                handle_character_count.visibility = View.VISIBLE
                handle_available_iv.visibility = View.INVISIBLE
                handle_character_count.text = "${trimmedUserHandleText?.length ?: 1 - 1}/30"
                user_handle_error.text = resources.getString(R.string.handle_text_too_small)
            }
            UserHandleState.INVALID_CHARACTER -> {
                continue_button.isEnabled = false
                user_handle_correct.visibility = View.GONE
                user_handle_error.visibility = View.VISIBLE
                handle_character_count.visibility = View.VISIBLE
                handle_available_iv.visibility = View.INVISIBLE
                handle_character_count.text = "${trimmedUserHandleText?.length ?: 1 - 1}/30"
                user_handle_error.text = resources.getString(R.string.handle_text_invalid_character)
            }
            UserHandleState.CHECKING -> {
                continue_button.isEnabled = false
//                user_handle_correct.visibility = View.GONE
//                user_handle_error.visibility = View.GONE
//                handle_character_count.visibility = View.VISIBLE
//                enter_handle_et.setCompoundDrawables(null, null, null, null)
                handle_character_count.text = "${trimmedUserHandleText?.length ?: 1 - 1}/30"
            }
            UserHandleState.AVAILABLE -> {
                continue_button.isEnabled = true
                user_handle_correct.visibility = View.VISIBLE
                user_handle_error.visibility = View.GONE
                handle_character_count.visibility = View.VISIBLE
                handle_available_iv.visibility = View.VISIBLE


            }
            UserHandleState.UNAVAILABLE -> {
                continue_button.isEnabled = false
                user_handle_correct.visibility = View.GONE
                user_handle_error.visibility = View.VISIBLE
                handle_character_count.visibility = View.VISIBLE
                handle_available_iv.visibility = View.INVISIBLE

                user_handle_error.text = reason
            }
        }
    }

    @ExperimentalCoroutinesApi
    @CheckResult
    fun EditText.textChanges(): Flow<CharSequence?> {
        return callbackFlow<CharSequence?> {
            val listener = object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    if (s?.contains("@") == false) {

                        enter_handle_et?.setText("@${s}")
                        try {
                            enter_handle_et?.setSelection(enter_handle_et.length())
                        }catch (exception:Exception){
                            // do nothing
                        }
                    } else {
                        val newString: StringBuilder = StringBuilder("")
                        var unwantedCharacterFound = false
                        s?.forEachIndexed { index, c ->
                            if (index == 0 || (c.toString() == "@").not()) {
                                newString.append(c)
                            } else {
                                unwantedCharacterFound = true
                            }
                        }
                        if (unwantedCharacterFound) {
                            enter_handle_et.setText("$newString")
                            if (s != null) {

                                try {
                                    enter_handle_et?.setSelection(newString.length)
                                }catch (exception:Exception){
                                    // do nothing
                                }
                            }
                        }
                    }

                    userHandleTv?.text = enter_handle_et.text.toString()
                    val size = userHandleTv?.textSize
                    size?.let {
                        val size = it / 3
                        enter_handle_et.textSize = size
                    }

//                    userNameEt?.setText( enter_handle_et.text.toString())
//
//                    userNameTv?.text = enter_username_et?.text.toString()
//                    var size2 = userNameTv?.textSize
//                    size2?.let {
//                        val size2 = it / 3
//                        userNameEt?.textSize = size2
//                    }
                }

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ): Unit {
                    Log.d("Changed text", "charcter $s, start $start, count $count, after $after")

                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    trySend(s)
                }
            }
            addTextChangedListener(listener)
            awaitClose { removeTextChangedListener(listener) }
        }.onStart { }
    }

    private fun doesUserHandleContainsInvalidCharacter(userHandleText: String): Boolean {
        var isInvalid = true;
        val expression = "^[a-z._A-Z0-9]*$";
        var inputStr = userHandleText
        inputStr = inputStr.replaceFirst("@", "", true)
        val pattern = Pattern.compile(expression);
        val matcher = pattern.matcher(inputStr);
        if (matcher.matches()) {
            isInvalid = false;
        }
        return isInvalid
    }

    fun checkUserHandle(userHandle: String) {
        if (isUserHandleValid(userHandle.toString())) {
            setUserHandleState(
                userOnboardingViewModel.getTrimmedUserName(userHandle),
                UserHandleState.CHECKING
            )
            userOnboardingViewModel.checkUserHandleAvailability(
                requireContext(),
                userHandle.toString().trim()
            )
        }
    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        gg.turnip.android.ui.bottomsheet.SignInDialogFragment(requireActivity()).showDialog(false)
    }

    enum class UserHandleState {
        DEFAULT,
        CHECKING,
        AVAILABLE,
        UNAVAILABLE,
        INVALID_CHARACTER,
        SIZE_TOO_SMALL
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            EnterUserHandleFragment()
    }
}