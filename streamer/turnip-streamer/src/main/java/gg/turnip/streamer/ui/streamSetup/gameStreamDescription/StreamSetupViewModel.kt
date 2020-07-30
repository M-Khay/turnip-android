package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.Manifest
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlin.coroutines.CoroutineContext

class StreamSetupViewModel(private val context: Application) : AndroidViewModel(context) {
    private val TAG = StreamSetupViewModel::class.java.simpleName

    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default


    var fbAuthToken = MutableLiveData<String>()
    val permissionsToAsk = listOf<String>(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    )


}