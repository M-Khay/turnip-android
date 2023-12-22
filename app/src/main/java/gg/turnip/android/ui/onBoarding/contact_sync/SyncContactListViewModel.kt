package gg.turnip.android.ui.onBoarding.contact_sync

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.GetOnboardedUsersForUniversityResponse
import gg.turnip.android.util.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class SyncContactListViewModel (val app: Application) : AndroidViewModel(app) {
    private val repository = ApiClient(app)
    private val coroutineContext: CoroutineContext get() = SupervisorJob() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val _onboardedUsersForUniversit : MutableLiveData<StatefulResult<GetOnboardedUsersForUniversityResponse>> = MutableLiveData()
    val onboardedUsersForUniversity: LiveData<StatefulResult<GetOnboardedUsersForUniversityResponse>> get() = _onboardedUsersForUniversit


    data class OnboardedUsersForInstitute(val institute: OnboardedUsersForInstituteBody)
    data class OnboardedUsersForInstituteBody(val instituteId: String, val name:String)

    fun getOnboardedUsersForInstitute( context: Context){

        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_onboardedUsersForUniversit) {
                repository.getOnboardedUsersForInstitute()
            }.handleResponse(context)
        }
    }
}