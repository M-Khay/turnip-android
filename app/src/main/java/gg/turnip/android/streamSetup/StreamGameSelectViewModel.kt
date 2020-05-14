package gg.turnip.android.streamSetup

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlin.coroutines.CoroutineContext

class StreamGameSelectViewModel(private val context: Application) : AndroidViewModel(context) {
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
  //  private val repository = ApiClient(context)
    val gamesList = MutableLiveData<ArrayList<GamesListResponse>>()

}