package gg.turnip.android.ui.onBoarding

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.onboarding.*
import gg.turnip.android.util.ApiConstant
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.*
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

import okhttp3.ResponseBody
import java.io.File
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


    private val _logoutResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val logoutResponse: LiveData<StatefulResult<ResponseBody>> get() = _logoutResponse

    val uploadImageUrl : LiveData<StatefulResult<GetOverlayUrlResponse>> get() = _uploadImageUrl
    private val _uploadImageUrl : MutableLiveData<StatefulResult<GetOverlayUrlResponse>> = MutableLiveData()
    var uploadedImageUrl : String? =null
    var userselectedImage : Boolean = false

    val imageUploadResult : LiveData<StatefulResult<Boolean>>get() = _imageUploadResult
    private val _imageUploadResult : MutableLiveData<StatefulResult<Boolean>> = MutableLiveData()

    private var _enteredOtpValue: String = ""
    val enteredOtpValue: String get() = _enteredOtpValue

    private var _enteredProfileName: String = ""
    val enteredProfileName: String get() = _enteredProfileName

    private var _enteredProfileHandle: String = ""
    val enteredProfileHandle: String get() = _enteredProfileHandle

    private var _selectedProfileImage: String = ""
    val selectedProfileImage: String get() = _selectedProfileImage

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
        if (!verifyingOtp) {
            verifyingOtp = true
            scope.launch(ApiConstant.context) {
                StatefulResponseHandler(_verifyOtpResponse) {
                    repository.verifyOtp(verifyOtpRequest)
                }.handleResponse(context)
            }
        }
    }

    fun onboardUser(context: Context) {
        val onboardUserRequest = OnboardUserRequest(enteredProfileName, enteredProfileHandle, selectedProfileImage)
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
                repository.checkUserHandleAvailability(trimmedUserNameToCheck ?: "")
            }.handleResponse(context)
        }
    }

    fun getProfileImageUploadUrl(context: Context,uploadUrlRequest: GetOverlayUrlRequestBody) {
        scope.launch(ApiConstant.context) {
            try {
                val result= StatefulResponseHandler(_uploadImageUrl) {
                    repository.getUploadUrl(uploadUrlRequest)}.handleResponse(context)
            }catch (e :Exception){
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

            }
        }
    }
    fun uploadProfileImage(context: Context,profilePicUploadUrl : String?, profilePic: File){
        scope.launch(ApiConstant.context) {
            try {
                ResponseHandler(repository.uploadImage(profilePicUploadUrl?:"",profilePic)).handleResponse(context)?.let {
                    _imageUploadResult.postValue( Success<Boolean>(data = true, isLoading = false))
                }
            }catch (e :Exception){
                _imageUploadResult.postValue(Failed(java.lang.Exception(),"Could not upload image",false))
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

            }
        }
    }

    fun logoutUser(context:Context) {
        scope.launch {
            StatefulResponseHandler(_logoutResponse) {
                repository.logoutUser()
            }.handleResponse(
                context
            )
        }
    }

    fun getTrimmedUserName(userHandleText: String): String? {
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

    fun setSelectedProfileImage(selectedProfileImage : String) {
       val trimmedProfilePicUrl =  selectedProfileImage?.split("?")?.get(0)
        _selectedProfileImage = trimmedProfilePicUrl
    }


}