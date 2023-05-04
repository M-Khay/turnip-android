package gg.turnip.android.ui.onBoarding.add_bestie

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import contacts.core.BroadQuery
import contacts.core.Contacts
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.AddBestiesRequest
import gg.turnip.android.util.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class AddBestieViewModel (val app: Application) : AndroidViewModel(app) {
    private val _addBestieResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val addBestieResponse: LiveData<StatefulResult<ResponseBody>> get() = _addBestieResponse

    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val repository = ApiClient(app)

    fun addBesties(addBestieRequest:AddBestiesRequest,context: Context) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_addBestieResponse) {
                repository.addBesties(addBestieRequest)
            }.handleResponse(context)
        }
    }

    fun getContactForSearchText(searchName: String,context: Context) : BroadQuery.Result {
        return  Contacts(context)
            .broadQuery()
            .wherePartiallyMatches(searchName)
            .find()
    }
}