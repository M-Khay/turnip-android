package gg.turnip.auth.helper

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import com.facebook.*
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.facebook.share.model.ShareLinkContent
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
        shareDialog = ShareDialog(activity)
    }

    constructor(fragment: Fragment?) {
        shareDialog = ShareDialog(fragment)
    }

    fun getContext() : Context? {
        return if (activity != null) activity!!.baseContext else fragment?.requireContext()
    }

    fun connect(takePublishPermission : Boolean) {
        callbackManager = CallbackManager.Factory.create()
        loginManager = LoginManager.getInstance()
        if (activity != null) loginManager?.logInWithReadPermissions(
            activity,
            readPermissions
        ) else {
            loginManager?.logInWithReadPermissions(fragment, readPermissions)
            //   loginManager?.logInWithPublishPermissions(fragment, writePermissions)
        }

        loginManager?.registerCallback(callbackManager,
            object : FacebookCallback<LoginResult?> {
                override fun onSuccess(loginResult: LoginResult?) {
                    if (loginResult != null) {
                        if (!takePublishPermission) {
                            onLoginSuccess(loginResult)
                        } else if (loginResult.recentlyGrantedPermissions.contains("public_profile")) {
                            if (fragment != null) {
                                loginManager?.logInWithPublishPermissions(fragment , writePermissions)
                            } else {
                                loginManager?.logInWithPublishPermissions(activity,writePermissions)
                            }
                        } else {// getting publish permission granted here
                            onLoginSuccess(loginResult)
                        }
                    }
                }

                private fun onLoginSuccess(loginResult: LoginResult) {
                    getContext()?.let {
                        AnalyticsApiImpl.trackOnFirebase(it,"Login",null)
                    }
                    fbSignInListener!!.OnFbSuccess(null, loginResult.accessToken)
                }

                override fun onCancel() {
                    fbSignInListener!!.OnFbError("User cancelled.")
                }

                override fun onError(exception: FacebookException) {
                    if (exception is FacebookAuthorizationException) {
                        if (AccessToken.getCurrentAccessToken() != null) {
                            LoginManager.getInstance().logOut()
                        }
                    }
                    fbSignInListener!!.OnFbError(exception.message)
                }
            })
    }
    fun logout() {
        LoginManager.getInstance().logOut()
    }

    fun connectWithPublishPermissions() {
        loginManager?.logInWithReadPermissions(fragment, readPermissions)
    }

    private fun callGraphAPI(accessToken: AccessToken) {
        val request = GraphRequest.newMeRequest(
            accessToken
        ) { _, response ->
            Log.e("FB", response.toString())

        }
        val parameters = Bundle()
        //Explicitly we need to specify the fields to get values else some values will be null.
        parameters.putString(
            "fields",
            "id,birthday,email,first_name,gender,last_name,link,location,name"
        )
        request.parameters = parameters
        request.executeAsync()
    }


    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (callbackManager != null) callbackManager!!.onActivityResult(
            requestCode,
            resultCode,
            data
        )
    }
}