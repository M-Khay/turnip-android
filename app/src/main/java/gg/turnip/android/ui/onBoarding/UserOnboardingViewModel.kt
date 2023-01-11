package gg.turnip.android.ui.onBoarding

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.onboarding.*
import gg.turnip.android.util.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class UserOnboardingViewModel(val app: Application) : AndroidViewModel(app) {
     var verifyingOtp: Boolean = false

    private val repository = ApiClient(app)
    private val homeRepository = gg.turnip.android.network.ApiClient(app)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    var job: Job? = null

    private val _generateOtpResponse: MutableLiveData<StatefulResult<LiveEvent<GenerateOtpResponse>>> =
        MutableLiveData()
    val generateOtpResponse: LiveData<StatefulResult<LiveEvent<GenerateOtpResponse>>> get() = _generateOtpResponse

    private val _resendOtpResponse: MutableLiveData<StatefulResult<LiveEvent<ResendOtpResponse>>> =
        MutableLiveData()
    val resendOtpResponse: LiveData<StatefulResult<LiveEvent<ResendOtpResponse>>> get() = _resendOtpResponse

    val _verifyOtpResponse: MutableLiveData<StatefulResult<VerifyOtpResponse>> =
        MutableLiveData()
    val verifyOtpResponse: LiveData<StatefulResult<VerifyOtpResponse>> get() = _verifyOtpResponse

    private val _onboardUserResponse: MutableLiveData<StatefulResult<OnboardUserResponse>> =
        MutableLiveData()
    val onboardUserResponse: LiveData<StatefulResult<OnboardUserResponse>> get() = _onboardUserResponse

    private val _userNameAvailabilityResponse: MutableLiveData<StatefulResult<CheckUserHandleResponse>> =
        MutableLiveData()
    val userNameAvailabilityResponse: LiveData<StatefulResult<CheckUserHandleResponse>> get() = _userNameAvailabilityResponse

    private var _enteredOtpValue: String = ""
    val enteredOtpValue: String get() = _enteredOtpValue

    private var _enteredProfileName: String = ""
    val enteredProfileName: String get() = _enteredProfileName

    private var _enteredProfileHandle: String = ""
    val enteredProfileHandle: String get() = _enteredProfileHandle


    fun requestOtp(generateOtpRequest: OtpRequest, context: Context) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandlerWithLiveEvent(_generateOtpResponse) {
                repository.generateOtpRequest(generateOtpRequest)
            }.handleResponse(context)
        }
    }

    fun resentOptRequest(generateOtpRequest: OtpRequest, context: Context) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandlerWithLiveEvent(_resendOtpResponse) {
                repository.resendOtpRequest(generateOtpRequest)
            }.handleResponse(context)
        }
    }

    fun verifyOtp(verifyOtpRequest: VerifyOtpRequest, context: Context) {
        if(!verifyingOtp) {
            verifyingOtp = true
            scope.launch(ApiConstant.context) {
                StatefulResponseHandler(_verifyOtpResponse) {
                    repository.verifyOtp(verifyOtpRequest)
                }.handleResponse(context)
            }
        }
    }

    fun onboardUser(context: Context) {
        val onboardUserRequest = OnboardUserRequest(enteredProfileName, enteredProfileHandle)
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_onboardUserResponse) {
                repository.onboardUser(onboardUserRequest)
            }.handleResponse(context)
        }
    }

    fun checkUserHandleAvailability(context: Context, userNameToCheck: String) {
        val trimmedUserNameToCheck = getTrimmedUserName(userNameToCheck)
        job?.cancel()
        job = scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_userNameAvailabilityResponse) {
                repository.checkUserHandleAvailability(trimmedUserNameToCheck?:"")
            }.handleResponse(context)
        }
    }

    fun getTrimmedUserName(userHandleText: String):String?{
        var trimmedUserHandleText = userHandleText
        trimmedUserHandleText =
            trimmedUserHandleText?.replaceFirst("@", "", true)
        return trimmedUserHandleText

    }
    fun setEnteredOtpValue(enteredOtpValue: String) {
        _enteredOtpValue = enteredOtpValue
    }

    fun setEnteredProfileName(enteredUserName: String) {
        _enteredProfileName = enteredUserName
    }

    fun setEnteredProfileHandle(enteredUserHandle: String) {
        _enteredProfileHandle = enteredUserHandle
    }

}