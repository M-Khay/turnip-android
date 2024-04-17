package gg.turnip.auth.helper

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.fragment.app.Fragment
import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookAuthorizationException
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.GraphResponse
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.facebook.share.widget.ShareDialog
import gg.turnip.analytics.AnalyticsApiImpl


class FbConnectHelper {
    private val readPermissions: Collection<String> =
        listOf(
            "public_profile",
            "email",
            "pages_show_list",
            "pages_read_engagement",
            "pages_manage_posts"
        )

    private val writePermissions: Collection<String> =
        listOf(
            "publish_video"
        )
    private var callbackManager: CallbackManager? = null
    private var loginManager: LoginManager? = null
    private var shareDialog: ShareDialog? = null
    private var activity: Activity? = null
    private var fragment: Fragment? = null
    private var fbSignInListener: OnFbSignInListener? = null

    /**
     * Interface to listen the Facebook connect
     */
    interface OnFbSignInListener {
        fun OnFbSuccess(graphResponse: GraphResponse?, token: AccessToken)
        fun OnFbError(errorMessage: String?)
    }

    constructor(activity: Activity?, fbSignInListener: OnFbSignInListener?) {
        this.activity = activity
        this.fbSignInListener = fbSignInListener
    }

    constructor(fragment: Fragment?, fbSignInListener: OnFbSignInListener?) {
        this.fragment = fragment
        this.fbSignInListener = fbSignInListener
    }

    constructor(activity: Activity?) {
        shareDialog = activity?.let { ShareDialog(it) }
    }

    constructor(fragment: Fragment?) {
        shareDialog = fragment?.let { ShareDialog(it) }
    }

    fun getContext() : Context? {
        return if (activity != null) activity!!.baseContext else fragment?.requireContext()
    }

    fun connect(takePublishPermission : Boolean) {
        callbackManager = CallbackManager.Factory.create()
        loginManager = LoginManager.getInstance()
        loginManager?.logOut()
        loginManager?.registerCallback(callbackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(loginResult: LoginResult) {
                    if (loginResult != null) {
                        if (!takePublishPermission) {
                            onLoginSuccess(loginResult)
                        } else if (loginResult.recentlyGrantedPermissions.contains("public_profile")) {
                            if (fragment != null) {
                                loginManager?.logInWithPublishPermissions(fragment!!, writePermissions)
                            } else {
                                activity?.let { loginManager?.logInWithPublishPermissions(it,writePermissions) }
                            }
                        } else {// getting publish permission granted here
                            onLoginSuccess(loginResult)
                        }
                    }
                }

                private fun onLoginSuccess(loginResult: LoginResult) {
                    Log.d(TAG, "onLoginSuccess: ${loginResult.accessToken}")
                    getContext()?.let {
                        AnalyticsApiImpl.trackOnFirebase(it,"Login",null)
                        //AnalyticsApiImpl.trackOnFacebook(it, AppEventsConstants.EVENT_NAME_COMPLETED_REGISTRATION)
                    }
                    fbSignInListener!!.OnFbSuccess(null, loginResult.accessToken)
                }

                override fun onCancel() {
                    Log.d(TAG, "onCancel: ")
                    fbSignInListener!!.OnFbError("User cancelled.")
                }

                override fun onError(exception: FacebookException) {
                    Log.d(TAG, "onError: ${exception.localizedMessage } ${exception.stackTrace}")
                    if (exception is FacebookAuthorizationException) {
                        if (AccessToken.getCurrentAccessToken() != null) {
                            LoginManager.getInstance().logOut()
                        }
                    }
                    fbSignInListener!!.OnFbError(exception.message)
                }
            })
        if (activity != null) loginManager?.logInWithReadPermissions(
            activity!!,
            readPermissions
        ) else {
            fragment?.let { loginManager?.logInWithReadPermissions(it, readPermissions) }
            //   loginManager?.logInWithPublishPermissions(fragment, writePermissions)
        }


    }
    fun logout() {
        LoginManager.getInstance().logOut()
    }

    fun connectWithPublishPermissions() {
        fragment?.let { loginManager?.logInWithReadPermissions(it, readPermissions) }
    }



    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (callbackManager != null) callbackManager!!.onActivityResult(
            requestCode,
            resultCode,
            data
        )
    }

    companion object {
        const val TAG = "FbConnectHelper"
    }
}