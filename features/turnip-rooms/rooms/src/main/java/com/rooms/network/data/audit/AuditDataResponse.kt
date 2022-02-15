package com.rooms.network.data.audit

import androidx.annotation.Keep

@Keep
data class AuditDataResponse(val data : AuditData)

@Keep
data class AuditData(val activityLogs : List<ActivityLogItem>, val hasNextPage : Boolean, val hasPrevPage : Boolean,
                     val page : Int, val pagingCounter : Int,val totalDocs : Int, val totalPages : Int)

@Keep
data class ActivityLogItem(val action : String,val clubId : String, val updatedAt : String,
                        val message : String, val roomId : String, val targetedByUserFirstName : String,
                        val targetedByUserId : String, val targetedByUserProfilePic : String)