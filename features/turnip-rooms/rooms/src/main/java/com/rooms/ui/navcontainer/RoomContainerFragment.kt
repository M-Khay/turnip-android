package com.rooms.ui.navcontainer

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import com.example.rooms_ui.R
import com.rooms.appState.RoomLifecycleObserver
import com.rooms.service.RoomService
import com.rooms.ui.main.RoomsListFragment
import com.rooms.ui.main.RoomsListFragmentDirections
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.AudioRoomCommonUtils
import gg.turnip.auth.helper.TwitchBrandSignInHelper
import gg.turnip.auth.helper.YoutubeBrandSignInHelper
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGoogleAuthParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerSetupGameDescriptionViewModel
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerTwitchAuthParam
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper

class RoomContainerFragment : Fragment(), ActivityCompat.OnRequestPermissionsResultCallback {

    private val viewModel: StreamerSharedViewModel by activityViewModels()
    private var mNavController: NavController? = null
    var navHostFragment : NavHostFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(RoomLifecycleObserver(requireContext()))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_room_container, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // val toolbar = view.findViewById<Toolbar>(R.id.room_toolbar)

        navHostFragment =
            childFragmentManager.findFragmentById(R.id.room_nav_host_container) as NavHostFragment?
                ?: return

        mNavController = navHostFragment?.navController


        //val appBarConfig = AppBarConfiguration(navController.graph)


        //toolbar.setupWithNavController(navController, appBarConfig)
        wireNavControllerListener(mNavController)
    }

    private fun wireNavControllerListener(navController: NavController?) {
        navController?.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.roomsListFragment -> {
                 if( navHostFragment?.childFragmentManager?.fragments?.get(0)?.isVisible == true)
                    (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                        true
                    )
                }
                else -> {(requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                    false
                )
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            YoutubeBrandSignInHelper.CHROME_CUSTOM_TAB_YOUTUBE_REQUEST_CODE -> {//check if chrome custom tab is closed without selecting any acc
                viewModel.isChromeCustomTabClosed.postValue(Pair(StreamerSharedViewModel.StreamingPlatform.YOUTUBE,false))
            }
            TwitchBrandSignInHelper.CHROME_CUSTOM_TAB_TWITCH_REQUEST_CODE -> {//check if chrome custom tab is closed without selecting any acc
                viewModel.isChromeCustomTabClosed.postValue(Pair(StreamerSharedViewModel.StreamingPlatform.TWITCH,false))
            }
        }
    }

    fun launchDeepLink(deepLink: String?) {
        deepLink?.let {
            if (it.contains("turnipgg://profiles/")) {
                val profile = deepLink.split("/")
                mNavController?.navigate(R.id.clubDetailsFragment, bundleOf("clubId" to profile.last(), "referrerPageType" to "deeplink","referrerZapId" to ""))
            }
        }
    }


    fun onNewIntent(intent: Intent?) {
        if (isFromRoomNotification(intent)) {
            return
        }
        if (isRoomDeeplink(intent)) {
            return
        }
        val code = intent?.data?.getQueryParameter("code")
        when(intent?.data?.path){
            Constants.TWITCH_URI_PATH->{
                if (code != null) {
                    Log.e("Code", code)
                    viewModel.twitchAuth(StreamerTwitchAuthParam(code), requireActivity())
                    viewModel.twitchAuthToken.postValue(code)
                    viewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.TWITCH)
                    viewModel.isChromeCustomTabClosed.postValue(Pair(StreamerSharedViewModel.StreamingPlatform.TWITCH,true))
                } else {
                    val error = intent.data?.getQueryParameter("error")
                    viewModel.isChromeCustomTabClosed.postValue(Pair(StreamerSharedViewModel.StreamingPlatform.TWITCH,false))
                    if (error != null) Config.showErrorBottomSheet(
                        ErrorParam(
                            "Twitch Error",
                            error,
                            "OK",
                            null
                        ), requireActivity()
                    )
                }
            }
            Constants.YT_URI_PATH->{
                if (code != null) {
                    Log.e("Code", code)
                    viewModel.googleAuth(StreamerGoogleAuthParam(code), requireActivity())
                    viewModel.googleAuthToken.postValue(code)
                    viewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                    viewModel.isChromeCustomTabClosed.postValue(Pair(StreamerSharedViewModel.StreamingPlatform.YOUTUBE,true))
                } else {
                    val error = intent.data?.getQueryParameter("error")
                    viewModel.isChromeCustomTabClosed.postValue(Pair(StreamerSharedViewModel.StreamingPlatform.YOUTUBE,false))
                    if (error != null) Config.showErrorBottomSheet(
                        ErrorParam(
                            "Youtube Error",
                            error,
                            "OK",
                            null
                        ), requireActivity()
                    )
                }
            }
        }

    }

    private fun isRoomDeeplink(intent: Intent?): Boolean {
        if (AudioRoomCommonUtils.isRoomDeeplink(intent)) {
            try {
                // hardcoded for fest, to be revisited
                if (mNavController?.currentDestination?.id == R.id.roomsListFragment) {
                val fragment = childFragmentManager.findFragmentById(R.id.room_nav_host_container)!!.childFragmentManager.findFragmentById(R.id.room_nav_host_container)
                if (fragment is RoomsListFragment) {
                    fragment.onNewIntent(intent)
                }
            } else {
                //mNavController?.navigateUp()
            }
            return true
        } catch (e : Exception) {
                Log.e(TAG, "isRoomDeeplink: ",e )

            }
        }
        return false
    }

    private fun isFromRoomNotification(intent: Intent?): Boolean {
        if (intent?.getStringExtra(RoomService.ROOM_ID)?.isBlank() == false) {

            while (mNavController?.currentDestination?.id != R.id.roomsListFragment){
                mNavController?.navigateUp()
            }
                if (mNavController?.currentDestination?.id == R.id.roomsListFragment) {
                    val action =
                        RoomsListFragmentDirections.actionRoomsListFragmentToRoomDetailsContainerFragment(
                            intent.getStringExtra(RoomService.ROOM_ID) ?: "",
                            intent.getStringExtra(RoomService.CHANNEL_NAME) ?: "",
                            intent.getStringExtra(RoomService.CHANNEL_KEY) ?:"",
                            intent.getStringExtra(RoomService.THUMBNAIL) ?: "",
                            false,
                            intent.getStringExtra(RoomService.CLUB_ID) ?: ""

                        )
                    mNavController?.navigate(action)
                    return true
                }
        }
        return false
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        var allPermissionsGranted = true

        when (requestCode) {
            PermissionHelper.REQUEST_CODE_PERMISSION -> {
                if (grantResults.size == viewModel.permissionRequested.size) {
                    for (result in grantResults) {
                        if (result != PackageManager.PERMISSION_GRANTED) {
                            allPermissionsGranted = false
                            break
                        }
                    }

                    viewModel.allPermissionsGranted(allPermissionsGranted)
                } /*else {
                    AlertDialog.Builder(this)
                        .setTitle("Error")
                        .setMessage("All Permissions are not requested. Please restart.")
                        .setNeutralButton(android.R.string.ok, null)
                        .show()
                }*/
            }
            PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE -> {
                val gameDescriptionViewModel: StreamerSetupGameDescriptionViewModel by viewModels()
                gameDescriptionViewModel._readInternalStorageGranted.value = true
            }
            else -> super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    companion object {
        const val TAG = "RoomContainerFragment"
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}