package gg.turnip.streamer.appState

//TODO refactor to make it event based
object UserStateManager {

    private val eventListeners : MutableList<AppEventListener> = mutableListOf()

    fun registerAppStateListener(listener: AppEventListener) {
        eventListeners.add(listener)
    }

    fun removeAppStateListener(listener: AppEventListener) {
        eventListeners.remove(listener)
    }

    fun onLoginStateChanged() {
        eventListeners.forEach {
            it.onLoginStateChanged()
        }
    }

}

