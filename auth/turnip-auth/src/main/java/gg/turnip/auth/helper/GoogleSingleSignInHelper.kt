package gg.turnip.auth.helper

import android.R.attr.data
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentActivity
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
        activity: FragmentActivity,
        onGoogleSignInListener: OnGoogleSignInListener?
    ) {
        defaultSignIn(activity)
        loginResultCallback = onGoogleSignInListener
        context = activity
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
            val serverAuthCode = acct.serverAuthCode
            val personPhoto = acct.photoUrl

            if (loginResultCallback != null) {
                loginResultCallback!!.OnGSignSuccess(acct)
            }
            Log.e(TAG, personEmail + "--" + personId + "--" + serverAuthCode)
        }  else{
            signIn(activity)

        }
    }

    fun signIn(activity: FragmentActivity) {
        val signInIntent = mGoogleSignInClient!!.signInIntent

       activity.startActivityForResult(signInIntent, RC_SIGN_IN)
     /*   val task =
            GoogleSignIn.getSignedInAccountFromIntent(signInIntent)
        handleSignInResult(task)*/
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
                account!!.serverAuthCode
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
        const val RC_SIGN_IN = 1001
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
                .requestScopes(Scope(Scopes.EMAIL), Scope(Scopes.PROFILE),Scope("https://www.googleapis.com/auth/youtube"))
                .requestProfile() //for profile related info
                .requestEmail() //for email
                .requestServerAuthCode(webClientID) //for server cred
               // .requestIdToken(webClientID) //for accessToken and id*/
                .build()

    }
    /*init {


    }*/
}