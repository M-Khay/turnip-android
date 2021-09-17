package gg.turnip.streamer.ui.user

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.network.data.UpdateUserRequest
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.ui.streamSetup.gameSelect.MeData
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamMeDataResponse
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_edit_profile.*

class EditProfileFragment : BaseNavFragment() {

    val editProfileViewModel: EditProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
        wireObservers()
        setupInitialView()
    }

    private fun wireObservers() {

        editProfileViewModel.updatedUser.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Success<StreamMeDataResponse> -> {
                    udpateUserDataInPrefs(it.data.data)
                    loading_view.visibility = View.GONE
                    Log.d("EditProfileFragment","User Name: " + Prefs.getString(Constants.USER_NAME))
                    findNavController().navigateUp()
                }
                is Loading -> {
                    loading_view.visibility = View.VISIBLE
                }
                is Failed -> {
                    loading_view.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Something went wrong, Please try again later",
                        Toast.LENGTH_LONG
                    ).show()

                }
            }
        })
    }

    private fun udpateUserDataInPrefs(userData: MeData) {
        userData.firstName?.let {
          val firstNameStored =  Prefs.putStringSynchronously(Constants.USER_NAME, userData.firstName + " " + userData.lastName)
        }
        Prefs.putString(Constants.ACCESS_TOKEN, userData.accessToken)
    }

    private fun wireListeners() {
        ivBack.setOnClickListener { view ->
            ivBack.hideKeyboard()
            updateUserAndGoBack()
        }
    }


    override fun onBackPressed() {
        updateUserAndGoBack()
    }

    private fun updateUserAndGoBack() {
        if (tvUserName.text?.trim().isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Name field Cannot be empty", Toast.LENGTH_SHORT)
                .show()
            return
        }
        val enteredUserName = tvUserName.text?.trim().toString().split(" ")


        var firstName = ""
        var lastName = ""

        if (enteredUserName.size == 1) {
            firstName = enteredUserName[0]
        } else {
            for (i in enteredUserName.indices) {
                if (i == enteredUserName.size - 1) {
                    lastName = enteredUserName[i]
                } else {
                    if (i == 0)
                        firstName += enteredUserName[i]
                    else {
                        firstName += " " + enteredUserName[i]

                    }
                }
            }
        }
        editProfileViewModel.updateUserProfile(UpdateUserRequest(firstName, lastName))
    }


    private fun setupInitialView() {
        val userName =
            Prefs.getString(Constants.USER_NAME, "")
        userName?.trim()
        val profilePicUrl = Prefs.getString(Constants.PROFILE_PIC)
        tvUserName.setText(userName)
        Glide.with(requireContext()).load(profilePicUrl)
            .fitCenter()
            .error(R.drawable.ic_profile_placeholder)
            .transform(CenterCrop(), RoundedCorners(72))
            .placeholder(R.drawable.ic_profile_placeholder)
            .into(ivProfilePic as ImageView)
    }

    companion object {
        @JvmStatic
        fun newInstance() = EditProfileFragment()
    }

    private fun ImageView.hideKeyboard(
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
            context,
            Constants.Analytics.REPLY_TO_CHAT
        )
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as
                InputMethodManager
        imm.hideSoftInputFromWindow(this.windowToken, 0)
    }
}