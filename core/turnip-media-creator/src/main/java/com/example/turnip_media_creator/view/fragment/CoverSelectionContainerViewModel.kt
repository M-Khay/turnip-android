package com.example.turnip_media_creator.view.fragment

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.turnip_media_creator.data.CategoryListForCoverClassResponse
import com.example.turnip_media_creator.data.CoverClassListBody
import com.example.turnip_media_creator.data.CoverListForCategoryResponse
import com.example.turnip_media_creator.database.MediaCreatorDatabaseClient
import com.example.turnip_media_creator.network.ApiClient
import com.example.turnip_media_creator.network.StatefulResponseHandler
import com.example.turnip_media_creator.network.StatefulResult
import com.example.turnip_media_creator.network.Success
import gg.turnip.streamer.network.remote.DownloadResponseHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream
import java.lang.Long
import kotlin.ByteArray
import kotlin.Exception
import kotlin.Int
import kotlin.String
import kotlin.also
import kotlin.coroutines.CoroutineContext
import kotlin.let

class CoverSelectionContainerViewModel(private val context: Application) :
    AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    var selectedCoverClassId: String? = null
    var selectedCoverCategoryId: String = ""
    var _categoryListForCoverClassResponse: MutableLiveData<StatefulResult<CategoryListForCoverClassResponse>> =
        MutableLiveData()
    val categoryListForCoverClassResponse: LiveData<StatefulResult<CategoryListForCoverClassResponse>> get() = _categoryListForCoverClassResponse

    var _categoryListForCoverClassResponseNextPage: MutableLiveData<StatefulResult<CategoryListForCoverClassResponse>> =
        MutableLiveData()
    val categoryListForCoverClassResponseNextPage: LiveData<StatefulResult<CategoryListForCoverClassResponse>> get() = _categoryListForCoverClassResponseNextPage

    var _coverListForCategoryResponse: MutableLiveData<StatefulResult<CoverListForCategoryResponse>> =
        MutableLiveData()
    val coverListForCategoryResponse: LiveData<StatefulResult<CoverListForCategoryResponse>> get() = _coverListForCategoryResponse
   
    var _coverClassInfo: MutableLiveData<CoverClassListBody?> = MutableLiveData()
    val coverClassInfo: LiveData<CoverClassListBody?> get() = _coverClassInfo

    var _coverListForCategoryResponseNextPage: MutableLiveData<StatefulResult<CoverListForCategoryResponse>> =
        MutableLiveData()
    val coverListForCategoryResponseNextPage: LiveData<StatefulResult<CoverListForCategoryResponse>> get() = _coverListForCategoryResponseNextPage

    var _coverClassListBody: MutableLiveData<StatefulResult<List<CoverClassListBody>>> =
        MutableLiveData()
    val coverClassListBody: LiveData<StatefulResult<List<CoverClassListBody>>> get() = _coverClassListBody
    var _downloadedCoverFile : MutableLiveData<File> = MutableLiveData()
    private var _nextTokenForCoverList: String? = null
    private var _nextTokenForCategoryList: String? = null

    fun setNextTokenForCategoryList(nextToken: String?) {
        _nextTokenForCategoryList = nextToken
    }

    fun getNextTokenForCategoryList(): String? {
        return _nextTokenForCategoryList
    }

    fun setNextTokenForCoverList(nextToken: String?) {
        _nextTokenForCoverList = nextToken
    }

    fun getNextTokenForCoverList(): String? {
        return _nextTokenForCoverList
    }

    fun getCoverCategoryListForCoverClass(coverClassId: String) {
        scope.launch {
            StatefulResponseHandler(_categoryListForCoverClassResponse) {
                repository.getCoverCategoryListForCoverClass(coverClassId, "")
            }.handleResponse(
                context
            )
        }
    }

    fun getCoverCategoryListForCoverClassNextPage(coverClassId: String) {
        scope.launch {
            StatefulResponseHandler(_categoryListForCoverClassResponseNextPage) {
                repository.getCoverCategoryListForCoverClass(
                    coverClassId,
                    _nextTokenForCategoryList ?: ""
                )
            }.handleResponse(
                context
            )
        }
    }

    fun getCoverListForCoverCategory(categoryId: String, pageSize : Int = 10) {
        scope.launch {
            StatefulResponseHandler(_coverListForCategoryResponse) {
                repository.getCoverListForCoverCategory(categoryId, _nextTokenForCoverList ?: "", pageSize)
            }.handleResponse(
                context
            )
        }
    }
    
    
    fun getCoverClassInfoFor(coverId:String) {
        scope.launch {
           val coverClassList =  MediaCreatorDatabaseClient.instance.coverClassListDao()
                .getAllAvailableCoverClassList()
            val coverClassForSelectedId = coverClassList.firstOrNull { it.id == coverId }
            _coverClassInfo.postValue(coverClassForSelectedId)
        }
    }

    fun getCoverListForCoverCategoryNextPage(categoryId: String) {
        scope.launch {
            StatefulResponseHandler(_coverListForCategoryResponseNextPage) {
                repository.getCoverListForCoverCategory(categoryId, _nextTokenForCoverList ?: "", 10)
            }.handleResponse(
                context
            )
        }
    }

    fun getAllAvailableCoverClassList() {
        scope.launch {
            val result = MediaCreatorDatabaseClient.instance.coverClassListDao()
                .getAllAvailableCoverClassList()
            _coverClassListBody.postValue(Success(result, false))
        }
    }

    fun downloadSelectedOverlay(url: String, appContext: Context) {
        scope.launch {
            DownloadResponseHandler(repository.downloadFile(url)).handleResponse(
                appContext
            )?.let {
                _downloadedCoverFile.postValue(saveImageToDevice(it))
            }
        }
    }

    private fun saveImageToDevice(body: ResponseBody): File {
        val outputFile = File(
            context.filesDir, "Turnip-zap-" +
                    Long.toHexString(System.currentTimeMillis()) + ".jpeg"
        )

        if (!outputFile.parentFile.exists()) {
            outputFile.parentFile.mkdirs()
        }
        return try {
            //Convert bitmap to byte array
            val inputStream = body.byteStream()
            val fileOut = FileOutputStream(outputFile)
            fileOut.use { output ->
                val buffer = ByteArray(4 * 1024)
                var read: Int
                while (inputStream.read(buffer).also { read = it } != -1) {
                    output.write(buffer, 0, read)
                }
                output.flush()
            }
            outputFile
        } catch (e: Exception) {
            e.printStackTrace()
            outputFile // it will return null
        }

    }
}