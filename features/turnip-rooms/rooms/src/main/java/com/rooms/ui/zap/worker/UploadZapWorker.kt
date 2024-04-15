package com.rooms.ui.zap.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.lifecycle.*
import androidx.work.*
import com.example.rooms_ui.R
import com.example.turnip_media_creator.data.CustomLinkStickerMetaData
import com.example.turnip_media_creator.network.data.TaggedProfile
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.Metadata
import com.rooms.network.data.zap.upload.NewProgressRequestBody
import com.rooms.network.remote.ApiClient
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.RoomMediaUtil
import com.rooms.worker.FileDownloadWorker
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.*
import java.io.File
import java.io.IOException


const val FETCH_URL_WEIGHTAGE = 20
const val POLLING_WEIGHTAGE = 20

class UploadZapWorker(
    val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params), LifecycleOwner {

    companion object {
        const val TAG = "UploadZapWorker"
        const val ARG_PROGRESS = "zap_upload_progress"
        const val POSTED_ZAP_ID = "posted_zap_id"
        const val FILE_URI = "file_uri"
        const val ARG_WORK_TYPE = "work_type"
        const val CLUB_ID = "club_id"
        const val PARENT_ZAP_ID = "parent_zap_id"
        const val CONTENT_TYPE = "content_type"
        const val POST_ZAP_BACK = "post_zap_back"
        const val METADATA_FILE_PATH = "metadata_file_path"
        const val ATTRIBUTES = "attributes"
        const val COVER_ID = "coverId"
        const val CATEGORY_ID = "categoryId"
        const val COVER_TYPE = "coverType"
        const val SOURCE_ZAP = "source_zap"
        const val CTA_SUBTYPE = "cta_subtype"
        const val TEXTS = "texts"
    }

    private var baseMetaDataFinal: BaseMetadataFinal? = null

    private var finalWorkUpdate: Data? = null
    var clubId: String? = null
    var parentZapId: String? = null
    var workType: String? = null
    var contentType: String? = null
    var attributes : String? = null
    var coverId : String? = null
    var categoryId : String? = null
    var coverType : String? = null
    var fileUri: String? = null
    var metadataFilePath: String? = null
    var zapId: String? = null
    var startTimestamp: Long? = null
    var sourceZapId : String? = null
    var sourceCtaSubType : String? = null
    var texts : Array<String>? = null

    private lateinit var repository: ApiClient
    private val scope = CoroutineScope(coroutineContext)
    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null

    var retryAttempts = 2

    val getUploadUrlForzap: LiveData<ZapImageUploadUrlResponse>
        get() = _getUploadUrlForzap
    private val _getUploadUrlForzap =
        MutableLiveData<ZapImageUploadUrlResponse>()
    private lateinit var lifecycleRegistry: LifecycleRegistry

    private val notificationBuilder =
        NotificationCompat.Builder(applicationContext, FileDownloadWorker.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_image_upload_icon)
            .setContentTitle("Uploading Zap")

    override suspend fun doWork(): Result {

        createNotificationChannel()
        repository = ApiClient(appContext.applicationContext)
        zapEventTrackerHelper = ZapEventTrackerHelper(appContext)
        clubId = inputData.getString("club_id")
        fileUri = inputData.getString(FILE_URI)
        parentZapId = inputData.getString(PARENT_ZAP_ID)
        workType = inputData.getString(ARG_WORK_TYPE)
        contentType = inputData.getString(CONTENT_TYPE)
        coverId = inputData.getString(COVER_ID)
        categoryId = inputData.getString(CATEGORY_ID)
        coverType = inputData.getString(COVER_TYPE)
        attributes = inputData.getString(ATTRIBUTES)
        sourceZapId = inputData.getString(SOURCE_ZAP)
        sourceCtaSubType = inputData.getString(CTA_SUBTYPE)
        texts = inputData.getStringArray(TEXTS)

        metadataFilePath = inputData.getString(METADATA_FILE_PATH)
        notificationBuilder.setContentTitle("Uploading Zap")
        val notification = notificationBuilder.build()
        val foregroundInfo = ForegroundInfo(FileDownloadWorker.NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)

        return getUploadUrlForZap(
            appContext,
            ZapBackUploadUrlRequest(
                RoomMediaUtil.getFileMimeType(fileUri, appContext),
                RoomMediaUtil.getFileSize(fileUri?.toUri(), appContext),
                "zap",
                clubId!!
            )
        )
    }

    suspend fun getUploadUrlForZap(
        context: Context,
        zapBackUploadRequest: ZapBackUploadUrlRequest?
    ): Result {
        Log.d(TAG, "getUploadUrlForZap: ")
        try {
            startTimestamp = System.currentTimeMillis()
            postUploadStatus(0)
            zapBackUploadRequest?.let {
                val response = ResponseHandler(
                    repository.getUploadUrlForZapBack(zapBackUploadRequest)
                ).handleResponse(context)?.data

                if (response == null) {
                    if (retryAttempts > 0) {
                        retryAttempts--
                        return getUploadUrlForZap(context, zapBackUploadRequest)
                    } else {
                        return getFailureResultData()
                    }
                } else {
                    postUploadStatus(FETCH_URL_WEIGHTAGE)
                }
                val imageMetadata = StringBuilder()
                var finalMetaData = BaseMetadataFinal(mutableListOf())

                val taggedProfiles = emptyList<TaggedProfile>().toMutableList()
                val taggedLinks = emptyList<CustomLinkStickerMetaData>().toMutableList()

                try {
                    val file = File(metadataFilePath)
                    file.forEachLine {
                        imageMetadata.append(it)
                    }

//                    baseMetaData = Gson().fromJson(
//                        imageMetadata.toString(), BaseMetadata::class.java
//                    )
                    baseMetaDataFinal= Gson().fromJson(
                        imageMetadata.toString(), BaseMetadataFinal::class.java
                    )
                    finalMetaData= Gson().fromJson(
                        imageMetadata.toString(), BaseMetadataFinal::class.java
                    )
                    var result: JsonObject? = null
                    var result2: String? = null
                    var result3 : AnyOperationFinal? = null

                    var result4 : LinkStickerOptions?  = null
                    finalMetaData.operations.clear()

                    val imageMetadataJson: JsonObject = JsonParser().parse(imageMetadata.toString()).asJsonObject

                    imageMetadataJson.getAsJsonArray("operations").forEach { operation ->
                        when(operation.asJsonObject.get("type").asString){
                            "sprite"->{
                                val options = operation.asJsonObject.get("options").asJsonObject
                                val spriteArray = options.get("sprites").asJsonArray
                                val anyStickerOption1 = AnyStickerOption1(emptyList<Any>().toMutableList())

                                spriteArray.forEach {
                                    val isSticker = (it.asJsonObject.get("type").asString == "sticker")
                                    if (isSticker) {

                                        val spriteObject = it.asJsonObject.get("options").asJsonObject
                                        val metadata = spriteObject.get("metadata")?.asJsonObject
                                        if (metadata?.get("link")?.asString.isNullOrEmpty().not()) {
                                            try {
                                                val linkStickerSprite = Gson().fromJson(
                                                    Gson().toJson(spriteObject),
                                                    LinkStickerOptions::class.java
                                                )
                                                anyStickerOption1.sprites.add(
                                                    LinkStickerSprites(
                                                        "sticker",
                                                        linkStickerSprite
                                                    )
                                                )
                                                taggedLinks.add(
                                                    CustomLinkStickerMetaData(
                                                        linkStickerSprite?.metadata?.link ?: "",
                                                        linkStickerSprite?.metadata?.customText
                                                            ?: "",
                                                    )
                                                )
                                            }catch (exception:Exception){
                                                // do nothing
                                            }
                                        } else if (metadata?.get("profileId")?.asString.isNullOrEmpty().not()) {
                                            try {
                                                val taggingStickerSprite = Gson().fromJson(
                                                    Gson().toJson(spriteObject),
                                                    TaggingStickerOptions::class.java
                                                )
                                                anyStickerOption1.sprites.add(
                                                    TaggingStickerSprites(
                                                        "sticker",
                                                        taggingStickerSprite,
                                                        null
                                                    )
                                                )
                                                taggedProfiles.add(
                                                    TaggedProfile(
                                                        taggingStickerSprite.metadata.profileId,
                                                        taggingStickerSprite.metadata.username,
                                                        taggingStickerSprite.metadata.name,
                                                        taggingStickerSprite.metadata.thumbnailUrl,
                                                        taggingStickerSprite.metadata.source
                                                    )
                                                )
                                            }catch (exception:Exception){
                                                // do nothing
                                            }
                                        }
                                    }

                                }
                                finalMetaData.operations.add(AnyOperationFinal(anyStickerOption1,"sprite"))
                            }
                            "transform"->{
                                finalMetaData.operations.add(AnyOperationFinal(Gson().fromJson(Gson().toJson(operation.asJsonObject.get("options").asJsonObject),TransformationOption::class.java),"transform")
                                )
                            }
                        }
                    }

                    /*baseMetaDataFinal?.operations?.forEach {
                        when (it.type) {
                            "transform" -> {
                                finalMetaData.operations.add( AnyOperationFinal(Gson().fromJson(Gson().toJson(it.options),TransformationOption::class.java),"transform"))
                            }
                            "sprite" -> {
                                finalMetaData.operations.add(AnyOperationFinal(Gson().fromJson(Gson().toJson(it.options),AnyStickerOption1::class.java),"sprite"))

                                val resp: JsonObject = JsonParser().parse(it.toString()).asJsonObject
                                val jsonObject = JsonObject()



                              /*  finalMetaData.operations.add(AnyOperationFinal(Gson().fromJson(Gson().toJson(it.options),LinkStickerOption1::class.java),"sprite"))

                                finalMetaData.operations.forEach {operation->
                                    val positionFound = mutableListOf<Int>()
                                    var position = 0
                                    if(operation.options is TaggingStickerOption1){
                                        (operation.options as TaggingStickerOption1).sprites.forEach {sprite->
                                            if (sprite.options.metadata.profileId==null){
                                                positionFound.add(position)
                                            }
                                            position=+1
                                        }
                                    positionFound.forEach {
                                        (operation.options as TaggingStickerOption1).sprites.removeAt(it)

                                    }
                                    }

                                    positionFound.clear()
                                     position = 0

                                    if(it.options is LinkStickerOption1){
                                        (it.options as LinkStickerOption1).sprites.forEach {sprite->
                                            if (sprite.options.metadata.link==null){
                                                positionFound.add(position)
                                                (it.options as LinkStickerOption1).sprites.remove(sprite)
                                            }
                                            position=+1

                                        }
                                    positionFound.forEach {
                                        (operation.options as LinkStickerOption1).sprites.removeAt(it)

                                    }
                                    }

                                }
*/                            }
                            else -> {
                                it.options = null

                            }
                        }
                    }*/

//                    if (imageMetadata.contains("profileId")) {
//                        val data = Gson().fromJson(
//                            imageMetadata.toString(), TaggingStickerMetadata::class.java
//                        )
//                        data.operations.forEach { operation ->
//                            if (operation.type == ZapImageMetadataOperationsType.SPRITE.type) {
//                                operation.options.sprites.forEach { sprite ->
//                                    sprite.options.metadata.let {
//                                        if (it?.profileId?.isNullOrEmpty().not()) {
//
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
//                    if (imageMetadata.contains("customText")) {
//                        val data = Gson().fromJson(
//                            imageMetadata.toString(), LinkStickerMetadata::class.java
//                        )
//                        data.operations.forEach { operation ->
//                            if (operation.type == ZapImageMetadataOperationsType.SPRITE.type) {
//                                operation.options.sprites.forEach { sprite ->
//                                    sprite.options.metadata.let {
//                                        if (it?.link?.isNullOrEmpty().not())
//                                            taggedLinks.add(
//                                                CustomLinkStickerMetaData(
//                                                    it.link,
//                                                    it.customText,
//                                                )
//                                            )
//                                    }
//
//                                }
//                            }
//                        }
//                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
                imageMetadata.clear()
                imageMetadata.append( Gson().toJson(finalMetaData).toString())

                val postResponse: Result = if (workType == POST_ZAP_BACK) {
                    postZapBack(
                        PostZapBackRequest(
                            PostZapBackRequestBody(
                                contentType ?: "",
                                response.uploadUrl?.split("?")?.get(0),
                                response.uploadUrlThumbnail?.split("?")?.get(0),
                                parentZapId = parentZapId,
                                metadata = Metadata(Gson().toJson(finalMetaData).toString()),
                                taggedProfiles = taggedProfiles,
                                taggedLinks = taggedLinks,
                                coverId = coverId,
                                coverCategoryId= categoryId,
                                attributes = if (attributes.isNullOrEmpty()) null else Gson().fromJson(attributes,JsonObject::class.java),
                                coverType = coverType,
                                sourceZapId = sourceZapId,
                                sourceCtaSubType = sourceCtaSubType,
                                texts = texts
                            )
                        ), appContext
                    )
                } else {
                    postNewZap(
                        PostNewZapRequest(
                            PostNewZapRequestBody(
                                contentType ?: "",
                                fileUrl = response.uploadUrl?.split("?")?.get(0),
                                fileThumbnailUrl = response.uploadUrlThumbnail?.split("?")?.get(0),
                                metadata = Metadata(imageMetadata.toString()),
                                taggedProfiles = taggedProfiles,
                                taggedLinks = taggedLinks,
                                coverId = coverId,
                                coverCategoryId= categoryId,
                                attributes = if (attributes.isNullOrEmpty()) null else Gson().fromJson(attributes,JsonObject::class.java) ,
                                coverType = coverType,
                                sourceZapId = sourceZapId,
                                sourceCtaSubType = sourceCtaSubType,
                                texts = texts
                            )
                        ), appContext
                    )
                }

                if (postResponse == getFailureResultData()) {
                    return getFailureResultData()
                }

                val result = uploadImage(
                    response.uploadUrl ?: "",
                    File(RoomMediaUtil.getRealPathFromUri(Uri.parse(fileUri), appContext)!!),
                    appContext
                )
                return result

            }
        } catch (e: Exception) {
            Log.d(TAG, "${e.message}")
        }
        return getFailureResultData()
    }

    private suspend fun postZapBack(
        postZapBackRequest: PostZapBackRequest,
        context: Context
    ): Result {
        val zapBackResponse = ResponseHandler(
            repository.postZapBack(
                postZapBackRequest
            )
        ).handleResponse(context)
        if (zapBackResponse is PostZapBackResponse) {
            val zapBackDetails = zapBackResponse.data
            zapId = zapBackDetails._id
//            startTimestamp?.let {
//                zapEventTrackerHelper?.trackPostNewZap(zapId ?: "", it, parentZapId,coverId,coverType,attributes,sourceCtaSubType, zapBackDetails.analytics)
//            }
            postUploadStatus(FETCH_URL_WEIGHTAGE)
            return Result.success()
        } else {
            return if (retryAttempts > 0) {
                retryAttempts--
                postZapBack(postZapBackRequest, context)
            } else {
                getFailureResultData()
            }
        }

    }

    private suspend fun postNewZap(
        postNewZapRequest: PostNewZapRequest,
        context: Context
    ): Result {
        Log.d(TAG, "postNewZap: ")
        val postZapResponse = ResponseHandler(
            repository.postNewZap(
                postNewZapRequest
            )
        ).handleResponse(context)
        if (postZapResponse is PostNewZapResponse) {

            zapId = postZapResponse.data._id
//            startTimestamp?.let {
//                zapEventTrackerHelper?.trackPostNewZap(zapId ?: "", it, parentZapId,coverId,coverType,attributes,sourceCtaSubType, postZapResponse.data.analytics)
//            }
            return Result.success()
        } else {
            return if (retryAttempts > 0) {
                retryAttempts--
                postNewZap(postNewZapRequest, context)
            } else {
                getFailureResultData()
            }
        }

    }

    private fun getFailureResultData() =
        Result.failure(workDataOf(ARG_PROGRESS to 0, FILE_URI to fileUri))

    suspend fun postUploadStatus(completion: Int) {
        finalWorkUpdate = workDataOf(ARG_PROGRESS to completion, POSTED_ZAP_ID to zapId)
        finalWorkUpdate?.let {
            setProgress(it)
        }
    }

    suspend fun uploadImage(uploadUrl: String, imageFile: File, context: Context): Result {
        Log.d(TAG, "uploadImage: ")
        var success = true
        repository.uploadImage(
            uploadUrl,
            NewProgressRequestBody(
                imageFile,
                RoomMediaUtil.getFileMimeType(fileUri, appContext),
                object : NewProgressRequestBody.UploadCallbacks {
                    override fun onProgressUpdate(percentage: Int) {
                        scope.launch {
                            withContext(Dispatchers.Main) {
                                postUploadStatus(percentage)
                            }
                        }
                    }

                    override fun onError() {
                        success = false
                    }

                    override fun onFinish() {
                        success = false
                    }

                },
                false)
        )
        return if (success) Result.success(workDataOf(POSTED_ZAP_ID to zapId)) else getFailureResultData()
    }

    fun getRequestBodyForZapUpload(
        context: Context,
        imageUri: Uri?,
        reason: String,
        clubId: String
    ): ZapBackUploadUrlRequest? {
        try {
            imageUri?.let {

                return ZapBackUploadUrlRequest(
                    RoomMediaUtil.getFileMimeType(
                        fileUri,
                        appContext
                    ), RoomMediaUtil.getFileSize(fileUri?.toUri(), appContext), reason, clubId
                )
            }
        } catch (e: Exception) {
            gg.turnip.streamer.utils.Log.e(
                "ImageUtil",
                "getRequestBodyForUpload: ${e.localizedMessage}",
                e
            )
        }
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = notificationManager?.getNotificationChannel(
                FileDownloadWorker.CHANNEL_ID
            )
            if (notificationChannel == null) {
                notificationManager?.createNotificationChannel(
                    NotificationChannel(
                        FileDownloadWorker.CHANNEL_ID,
                        FileDownloadWorker.TAG,
                        NotificationManager.IMPORTANCE_LOW
                    )
                )
            }
        }
    }

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

}