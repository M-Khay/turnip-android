package gg.turnip.android.ui.onBoarding

import android.app.Activity
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.clubsettings.UpdateClubInfoRequest
import com.rooms.network.data.clubsettings.UpdateClubRequestBody
import com.rooms.network.data.clubsettings.UpdateGenderRequest
import com.rooms.network.data.clubsettings.UpdateGenderRequestBody
import com.rooms.network.remote.data.MeResponse
import com.rooms.util.Constants
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.onboarding.CheckUserHandleResponse
import gg.turnip.android.network.data.onboarding.GenerateOtpResponse
import gg.turnip.android.network.data.onboarding.InstitutionListResponse
import gg.turnip.android.network.data.onboarding.OnboardUserRequest
import gg.turnip.android.network.data.onboarding.OtpRequest
import gg.turnip.android.network.data.onboarding.ResendOtpResponse
import gg.turnip.android.network.data.onboarding.VerifyOtpRequest
import gg.turnip.android.network.data.onboarding.VerifyOtpResponse
import gg.turnip.android.util.ApiConstant
import gg.turnip.auth.network.data.GraduationStatus
import gg.turnip.auth.network.data.Institute
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Prefs
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.coroutines.CoroutineContext

class UserOnboardingViewModel(val app: Application) : AndroidViewModel(app) {

    var verifyingOtp: Boolean = false

    private val repository = ApiClient(app)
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

    private val _onboardUserResponse: MutableLiveData<StatefulResult<MeResponse>> =
        MutableLiveData()
    val onboardUserResponse: LiveData<StatefulResult<MeResponse>> get() = _onboardUserResponse

    private val _userNameAvailabilityResponse: MutableLiveData<StatefulResult<CheckUserHandleResponse>> =
        MutableLiveData()
    val userNameAvailabilityResponse: LiveData<StatefulResult<CheckUserHandleResponse>> get() = _userNameAvailabilityResponse

    private val _logoutResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val logoutResponse: LiveData<StatefulResult<ResponseBody>> get() = _logoutResponse

    val uploadImageUrl: LiveData<StatefulResult<GetOverlayUrlResponse>> get() = _uploadImageUrl
    private val _uploadImageUrl: MutableLiveData<StatefulResult<GetOverlayUrlResponse>> =
        MutableLiveData()
    var uploadedImageUrl: String? = null
    var userselectedImage: Boolean = false

    val imageUploadResult: LiveData<StatefulResult<Boolean>> get() = _imageUploadResult
    private val _imageUploadResult: MutableLiveData<StatefulResult<Boolean>> = MutableLiveData()

    private var _enteredOtpValue: String = ""
    val enteredOtpValue: String get() = _enteredOtpValue

    private var _enteredProfileName: String = ""
    val enteredProfileName: String get() = _enteredProfileName

//    private var _enteredProfileHandle: String = ""
//    val enteredProfileHandle: String get() = _enteredProfileHandle

    private var _selectedProfileImage: String = ""
    val selectedProfileImage: String get() = _selectedProfileImage

    private var _graduationStatus: GraduationStatus = GraduationStatus.GRADUATED
    val graduationStatus: GraduationStatus get() = _graduationStatus

    private var _selectedInstitute: Institute? = null
    val selectedInstitute: Institute? get() = _selectedInstitute

    private var _birthdate: Long = getAverageUserDate().time
    val birthdate: Long get() = _birthdate

    var genderSelected: String = Prefs.getString(gg.turnip.auth.util.Constants.HAS_UPDATED_GENDER)

    private val _instituteListResponse: MutableLiveData<StatefulResult<LiveEvent<InstitutionListResponse>>> =
        MutableLiveData()
    val instituteListResponse: LiveData<StatefulResult<LiveEvent<InstitutionListResponse>>> get() = _instituteListResponse


    private var otpResendCount : Int  = 0
    private var otpResendRequestStartTimeStamp : Long  = 0
     var otpErrorCount : Int  = 0
     var profilePictureUploadErrorCount : Int  = 0
     var defaultBirthdateUsed : Boolean  = true
     var addCustomInstitute : Boolean  = false

    fun getOtpResendCountClick():Int {
        return otpResendCount
    }
    
    fun getOtpResendRequestStartTimeStamp() = otpResendRequestStartTimeStamp
//    fun getProfilePictureUploadErrorCount() = profilePictureUploadErrorCount


    fun requestOtp(generateOtpRequest: OtpRequest, context: Context) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandlerWithLiveEvent(_generateOtpResponse) {
                repository.generateOtpRequest(generateOtpRequest)
            }.handleResponse(context)
        }
    }

    fun resentOptRequest(generateOtpRequest: OtpRequest, context: Context) {
        otpResendCount += 1
        otpResendRequestStartTimeStamp = System.currentTimeMillis()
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

    fun onboardUser(context: Activity) {
        val aquisitionDataString =
            Prefs.getString(gg.turnip.streamer.utils.Constants.CONVERSION_DATA)
        var map: Map<String, Any>? = HashMap()
        val conversionDataMap : Map<String, String> = HashMap()
        if(aquisitionDataString.isNullOrEmpty().not())
            map = Gson().fromJson(aquisitionDataString, map?.javaClass)

        map?.map { (key,value)->
            (conversionDataMap as HashMap).put(key,"$value")
        }
        val onboardUserRequest = OnboardUserRequest(
            enteredProfileName,
            selectedProfileImage,
            graduationStatus.value,
            selectedInstitute,
            birthdate,
            Prefs.getString(Constants.REFERRER_USER),
            genderSelected.ifEmpty { null },
            conversionDataMap
        )

        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_onboardUserResponse) {
                repository.onboardUser(onboardUserRequest)
            }.handleResponse(context)
        }
    }

    fun updateUserGender() {
        val onboardUserRequest = UpdateGenderRequest(UpdateGenderRequestBody(genderSelected, "Club"))
        scope.launch(ApiConstant.context) {
            repository.updateUserGender(AuthPrefsUtil.getPrimaryClubId(),onboardUserRequest)
        }
    }

    fun checkUserHandleAvailability(context: Activity, userNameToCheck: String) {
        val trimmedUserNameToCheck = getTrimmedUserName(userNameToCheck)
        job?.cancel()
        job = scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_userNameAvailabilityResponse) {
                repository.checkUserHandleAvailability(trimmedUserNameToCheck ?: "")
            }.handleResponse(context)
        }
    }

    fun getProfileImageUploadUrl(context: Activity, uploadUrlRequest: GetOverlayUrlRequestBody) {
        scope.launch(ApiConstant.context) {
            try {
                val result = StatefulResponseHandler(_uploadImageUrl) {
                    repository.getUploadUrl(uploadUrlRequest)
                }.handleResponse(context)
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/streams/thumbnails")

            }
        }
    }

    fun getInstituteList(context: Activity, searchText: String) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandlerWithLiveEvent(_instituteListResponse) {
                repository.getInstituteList(searchText)
            }.handleResponse(context)
        }
    }

    //update room info
    private val _clubDetailsUpdateResponse: MutableLiveData<StatefulResult<ClubDetailsResponse>> =
        MutableLiveData()
    val clubDetailsUpdateResponse: LiveData<StatefulResult<ClubDetailsResponse>> get() = _clubDetailsUpdateResponse


    fun updateClubDetails(context: Context, clubId: String) {
        scope.launch(gg.turnip.streamer.network.remote.ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_clubDetailsUpdateResponse) {
                        repository.addBirthdayAndUniversity(
                            clubId,
                            UpdateClubInfoRequest(
                                UpdateClubRequestBody(
                                    "Club",
                                    null,
                                    null,
                                    null,
                                    birthdate,
                                    graduationStatus?.value,
                                    selectedInstitute
                                )
                            )
                        )
                    }.handleResponse(
                        context
                    )
                Log.d("updateRoomDetails", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/clubs/{clubId}")

            }
        }
    }

    fun uploadProfileImage(context: Context, profilePicUploadUrl: String?, profilePic: File) {
        scope.launch(ApiConstant.context) {
            try {
                ResponseHandler(
                    repository.uploadImage(
                        profilePicUploadUrl ?: "",
                        profilePic
                    )
                ).handleResponse(context)?.let {
                    _imageUploadResult.postValue(Success<Boolean>(data = true, isLoading = false))
                }
            } catch (e: Exception) {
                _imageUploadResult.postValue(
                    Failed(
                        java.lang.Exception(),
                        "Could not upload image",
                        false
                    )
                )
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/streams/thumbnails")

            }
        }
    }


    fun logoutUser(context: Context) {
        scope.launch {
            StatefulResponseHandler(_logoutResponse) {
                repository.logoutUser()
            }.handleResponse(
                context
            )
        }
    }


    fun addBesties(context: Context) {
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
            trimmedUserHandleText.replaceFirst("@", "", true)
        return trimmedUserHandleText

    }

    fun setEnteredOtpValue(enteredOtpValue: String) {
        _enteredOtpValue = enteredOtpValue
    }

    fun setEnteredProfileName(enteredUserName: String) {
        _enteredProfileName = enteredUserName
    }

    fun setEnteredProfileHandle(enteredUserHandle: String) {
//        _enteredProfileHandle = enteredUserHandle
    }

    fun setSelectedProfileImage(selectedProfileImage: String) {
        val trimmedProfilePicUrl = selectedProfileImage.split("?").get(0)
        _selectedProfileImage = trimmedProfilePicUrl
    }


    fun getUserSelectedProfileImage(): String {
        return selectedProfileImage
    }

    fun setSelectedGraduationStatus(status: GraduationStatus) {
        _graduationStatus = status
    }

    fun getSelectedGraduationStatus(): GraduationStatus? {
        return graduationStatus
    }

    fun setSelectedInstituteName(instituteName: Institute?) {
        _selectedInstitute = instituteName
    }

    fun getSelectedInstituteName() = selectedInstitute

    fun setBirthdate(birthdate: String) {
        val b = "$birthdate, 12:30 AM"
        _birthdate = try {
            val format = "dd MMM yyyy, hh:mm a"
            SimpleDateFormat(format, Locale.US).parse(b)?.time ?: 0L
        } catch (exception: java.lang.Exception) {
            val format = "dd MM yyyy, hh:mm a"
            SimpleDateFormat(format, Locale.US).parse(b)?.time ?: 0L
        }

    }

    fun setBirthdate(epochBirthdate: Long) {
        _birthdate = epochBirthdate
    }

    fun getBirthdateInDateFormat(): Date {
        val date = Date((_birthdate / 1000) * 1000L)
//        val birthdate = SimpleDateFormat("dd MMM yyyy HH:mm").format(d)
        return date
    }

    fun getBirthdateInEpochFormat(): Long {
        return birthdate
    }


    fun getMinimumYearDate(): Date {
        val cal = Calendar.getInstance()
        cal.time = Date() //current date
        cal.add(Calendar.YEAR, -100)
        return cal.time
    }

    fun getMaximumYearDate(): Date {
        val cal = Calendar.getInstance()
        cal.time = Date() //current date
        cal.add(Calendar.YEAR, -13)
        return cal.time
    }

    fun getAverageUserDate(): Date {
        val cal = Calendar.getInstance()
        cal.time = Date() //current date
        cal.add(Calendar.YEAR, -18)
        return cal.time
    }


}