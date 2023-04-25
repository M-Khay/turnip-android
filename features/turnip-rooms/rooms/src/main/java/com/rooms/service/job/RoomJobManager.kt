package com.rooms.service.job

import android.content.Context
import android.util.Log
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.tunrip_mqtt.data.HeartBeatData
import com.example.tunrip_mqtt.data.ProfileData
import com.example.tunrip_mqtt.data.RoomData
import com.rooms.appState.RoomLifecycleObserver
import com.rooms.appState.RoomObjectPool
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.util.HAND_RAISED_MAX_COUNT
import com.rooms.util.ROOM_HEARTBEAT_INTERVAL
import com.rooms.util.RoomRemoteConfigHelper
import com.turnipstyle.util.RandomUtils.getUniqueDeviceId
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthPrefsUtil.getPrimaryClubId
import gg.turnip.auth.util.AuthPrefsUtil.getPrimaryClubName
import gg.turnip.auth.util.AuthPrefsUtil.getUserId
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.utils.Config
import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

object RoomJobManager {
    val TAG: String = RoomJobManager.javaClass.canonicalName
    enum class JOB_TYPE {
        HEART_BEAT
    }

    private val parentJob = Job()
    private val scope =
        CoroutineScope(Executors.newSingleThreadExecutor().asCoroutineDispatcher() + parentJob)
    private val jobMap = ConcurrentHashMap<JOB_TYPE, Job>()

    private val HEARTBEAT_INTERVAL = RoomRemoteConfigHelper.getLong(ROOM_HEARTBEAT_INTERVAL)?.takeIf { it > 0 } ?:  5000L

    fun closeAllJobs() {
        Log.d(TAG, "emitRoomHeartBeat canceled")
        /*for(job in jobMap.values) {
            job.cancel("Cancelled voluntarily")
        }*/
        jobMap.clear()
        scope.coroutineContext.cancelChildren()
//        parentJob.cancel("Cancelled voluntarily")
//        scope.cancel()
    }

    fun emitRoomHeartBeat(context: Context) {
        Log.d(TAG, "emitRoomHeartBeat called")
        if (!isJobActive(JOB_TYPE.HEART_BEAT)) {
            Log.d(TAG, "emitRoomHeartBeat job not present starting coroutine")
            //start the coroutine
            val job = scope.launch {
                Log.d(TAG, "emitRoomHeartBeat started with delay interval:$HEARTBEAT_INTERVAL")
                while (isActive) {
                    Log.d(TAG, "emitRoomHeartBeat iteration")
                    val roomEvent = getCurrentJoinedRoomInfo()

                    TurnipPlatformApiImpl.getApp().getAPI(TurnipMqttAPI::class.java)?.emitHeartBeat(context = context,
                        userName = AuthPrefsUtil.getPrimaryClubName(),
                        token = AuthPrefsUtil.getUserToken(),
                        HeartBeatData(
                            view = if (RoomObjectPool.getRoomInfo() != null) "room" else "home",
                            userId = getUserId(),
                            ProfileData(
                                profileId = getPrimaryClubId(),
                                profileName = getPrimaryClubName(),
                                profileHandle = null
                            ),
                            deviceId = getUniqueDeviceId(context),
                            room = RoomObjectPool.getRoomInfo()?.let {
                                    RoomData(
                                        roomId = it._id,
                                        type = it.roomType,
                                        role = it.role
                                    )
                                }
                        )
                    )

                    delay(HEARTBEAT_INTERVAL)
                }
            }
            jobMap[JOB_TYPE.HEART_BEAT] = job

        } else {
            Log.d(TAG, "emitRoomHeartBeat Job already running")
        }
    }

    private fun getCurrentJoinedRoomInfo(): RoomEvent? {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent && roomEvent.isJoined) {
            return roomEvent
        }
        return null
    }

    private fun isJobActive(jobType: JOB_TYPE) = jobMap[jobType]?.isActive ?: false
}