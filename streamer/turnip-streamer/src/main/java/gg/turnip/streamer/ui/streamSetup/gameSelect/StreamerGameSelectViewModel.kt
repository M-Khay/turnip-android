package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.lang.reflect.Type
import kotlin.coroutines.CoroutineContext


class StreamerGameSelectViewModel(private val context: Application) : AndroidViewModel(context) {
    private val TAG = StreamerGameSelectViewModel::class.java.simpleName

    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)
    val gamesList = MutableLiveData<ArrayList<StreamerGamesListResponse>>()
    val MoodBeforeGame = MutableLiveData<GameSetupStreamOptionsResponse>()

    init {
        getGameStreamOptions()
    }

    private fun getGames() {
        Log.e(TAG, "-------")

        scope.launch(ApiConstant.context) {
            val gson = Gson()
            val gamesListType: Type = object : TypeToken<ArrayList<StreamerGamesListResponse?>?>() {}.type
            val data: ArrayList<StreamerGamesListResponse> =
                gson.fromJson(getListOfGamesJson, gamesListType)
            if (data != null) {
                gamesList.postValue(data)
            }
        }
    }

    private fun getGameStreamOptions() {
        Log.e(TAG, "--getGameStreamOptions")

        scope.launch(ApiConstant.context) {
            val data = ResponseHandler(repository.getStreamOptions()).handleResponse(context)
            if (data != null) {
                MoodBeforeGame.postValue(data)
                Log.e(TAG, data.toString())

            }
        }
    }


    companion object {
        const val getListOfGamesJson = """
    [{
        "id": 1296269,
        "package_name": "com.tencent.ig",
        "name": "PubG",
        "img_url": "https://i.ibb.co/ckp8QdM/pubg.jpg"
        },{
        "id": 1296269,
        "package_name": "com.tencent.ig",
        "name": "Zelda",
        "img_url": "https://i.ibb.co/1qVKr7K/zelda.jpg"
        },{
        "id": 1296269,
        "package_name": "com.tencent.ig",
        "name": "Fortnite",
        "img_url": "https://i.ibb.co/M1Kg1Zy/fortnite.jpg"
        },{
        "id": 1296269,
        "package_name": "com.tencent.ig",
        "name": "PES",
        "img_url": "https://i.ibb.co/vBwGxbf/pes.jpg"
        },{
        "id": 1296269,
        "package_name": "com.tencent.ig",
        "name": "AngryBirds",
        "img_url": "https://i.ibb.co/tCsqYYr/angrybirds.jpg"
        },{
        "id": 1296269,
        "package_name": "com.tencent.ig",
        "name": "Pokemon Go",
        "img_url": "https://i.ibb.co/25n5cvB/pokemon.jpg"
        },{
        "id": 1296269,
        "package_name": "com.tencent.ig",
        "name": "Clash Of Clans",
        "img_url": "https://i.ibb.co/0cLHwpb/clashofclans.jpg"
        },{
        "id": 1296269,
        "package_name": "com.tencent.ig",
        "name": "Call Of Duty",
        "img_url": "https://i.ibb.co/TbxxFQX/callofduty.jpg"
        }]
    """
    }
}