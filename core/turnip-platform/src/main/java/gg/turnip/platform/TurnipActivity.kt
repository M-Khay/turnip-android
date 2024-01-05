package gg.turnip.platform


interface TurnipActivity {
    fun toggleBottomNavigationViewVisibility(visibility: Boolean)
    fun switchBottomNaviationTab(tabNumber: Int)

    fun switchToPreviousTab()

    fun startContactSyncWorker()

}