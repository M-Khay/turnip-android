package gg.turnip.auth.helper

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.Scopes
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.ResultCallback
import com.google.android.gms.common.api.Scope
import com.google.android.gms.common.api.Status
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import gg.turnip.auth.R
import java.util.concurrent.Executor

/**
 * GooglePlusSignInHelper.java
 * This is helper class to use for google sign in.
 * For Error code refer : https://developers.google.com/android/reference/com/google/android/gms/common/ConnectionResult
 */
class GoogleSingleSignInHelper private constructor() {
    private var mGoogleSignInClient: GoogleSignInClient? = null
    private var context: Context? = null
    private var loginResultCallback: OnGoogleSignInListener? = null
    private var logoutResultCallback: ResultCallback<Status>? = null

    /**
     * Interface to listen the Google login
     */
    interface OnGoogleSignInListener {
        fun OnGSignSuccess(googleSignInAccount: GoogleSignInAccount?)
        fun OnGSignError(errorMessage: Exception?)
    }

    fun initialize(
        activity: Activity,
        onGoogleSignInListener: OnGoogleSignInListener?
    ) {
        defaultSignIn(activity)
        loginResultCallback = onGoogleSignInListener
        this.context = activity
        mGoogleSignInClient =
            GoogleSignIn.getClient(activity, gso)
        val acct = GoogleSignIn.getLastSignedInAccount(activity)
        if (acct != null) {
            val personName = acct.displayName
            val personGivenName = acct.givenName
            val personFamilyName = acct.familyName
            val personEmail = acct.email
            val personId = acct.id
            val idToken = acct.idToken
            val personPhoto = acct.photoUrl

            signIn(activity)
            if (loginResultCallback != null) {
                loginResultCallback!!.OnGSignSuccess(acct)
            }
            Log.e(TAG, personEmail + "--" + personId + "--" + idToken)
        }
    }

    fun signIn(activity: Activity) {
        val signInIntent = mGoogleSignInClient!!.signInIntent
        activity.startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    private fun revokeAccess(activity: Activity) {
        mGoogleSignInClient!!.revokeAccess()
            .addOnCompleteListener(
                activity
            ) {
                // ...
            }
    }

    private fun signOut(activity: Activity) {
        mGoogleSignInClient!!.signOut()
            .addOnCompleteListener(
                (activity as Executor),
                OnCompleteListener {
                    // ...
                })
    }

    private fun handleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account = completedTask.getResult(
                ApiException::class.java
            )
            Log.e(
                TAG,
                account!!.idToken
            )
            // Signed in successfully, show authenticated UI.
            if (loginResultCallback != null) {
                loginResultCallback!!.OnGSignSuccess(account)
            }
        } catch (e: ApiException) {
            // The ApiException status code indicates the detailed failure reason.
            // Please refer to the GoogleSignInStatusCodes class reference for more information.
            Log.w(
                TAG,
                "signInResult:failed code=" + e.statusCode
            )
            Log.i(TAG, "Signed out")
            if (loginResultCallback != null) {
                loginResultCallback!!.OnGSignError(e)
            }
        }
    }

    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        // Result returned from launching the Intent from GoogleSignInApi.getSignInIntent(...);
        if (requestCode == RC_SIGN_IN) {
            // The Task returned from this call is always completed, no need to attach
            // a listener.
            val task =
                GoogleSignIn.getSignedInAccountFromIntent(data)
            handleSignInResult(task)
        }
    }

    fun setLogoutResultCallback(callback: ResultCallback<Status>?) {
        logoutResultCallback = callback
    }

    companion object {
        private const val TAG = "GoogleSingleSignIn"
        private const val RC_SIGN_IN = 100
        private lateinit var gso: GoogleSignInOptions
        private var sInstance: GoogleSingleSignInHelper? = null
        private var webClientID: String? = null


        val instance: GoogleSingleSignInHelper?
            get() {
                if (sInstance == null) {
                    sInstance = GoogleSingleSignInHelper()
                }
                return sInstance
            }

    }


    /**
     * This method should be called before calling any instance.
     * This is neccessary to get access token and id of user.
     *
     * @param googleClientId
     */

    fun defaultSignIn(context: Context) {
        // Configure sign-in to request the user's ID, email address, and basic
        // profile. ID and basic profile are included in DEFAULT_SIGN_IN.
        webClientID = context!!.resources.getString(R.string.google_client_id)
        gso =
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestScopes(Scope(Scopes.EMAIL), Scope(Scopes.OPEN_ID), Scope(Scopes.PROFILE))
                .requestProfile() //for profile related info
                .requestEmail() //for email
                .requestIdToken(webClientID) //for accessToken and id*/
                .build()

    }
    /*init {


    }*/
}