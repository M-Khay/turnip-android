package com.rooms.appState

interface AppEventListener {
    fun onLoginStateChanged()
    fun onUserLogout()
}