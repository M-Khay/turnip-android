package com.rooms.util

object ClubCommonUtil {

    fun hasDeleteZapPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "deleteAnyZap_club" } != null    }

}