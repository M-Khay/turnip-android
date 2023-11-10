package com.rooms.appState

//TODO refactor to make it event based
object UserStateManager {

    private val eventListeners : MutableList<AppEventListener> = mutableListOf()
    private val logoutEventListeners : MutableList<AppEventListener> = mutableListOf()

    fun registerAppStateListener(listener: AppEventListener) {
        eventListeners.add(listener)
        logoutEventListeners.add(listener)
    }

    fun removeAppStateListener(listener: AppEventListener) {
        eventListeners.remove(listener)
        logoutEventListeners.remove(listener)
    }

    fun onLoginStateChanged() {
        eventListeners.forEach {
            it.onLoginStateChanged()
        }
    }

    fun onUserLogout(){
        logoutEventListeners.forEach {
            it.onUserLogout()
        }
    }

}

