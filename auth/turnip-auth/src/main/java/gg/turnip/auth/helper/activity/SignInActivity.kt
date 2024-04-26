package gg.turnip.auth.helper.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.facebook.AccessToken
import com.facebook.GraphResponse
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.auth.R
import gg.turnip.auth.helper.FbConnectHelper


class SignInActivity : Activity(), FbConnectHelper.OnFbSignInListener {

    private lateinit var mGoogleSignInClient : GoogleSignInClient
    private lateinit var fbConnectHelper : FbConnectHelper


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        if (isGoogleSignIn()) {
            beginGoogleAuth()
        } else {
            beginFacebookAuth()
        }
    }

    private fun isGoogleSignIn() = intent?.getStringExtra("type").equals(GOOGLE_SIGN_IN)

    private fun isFaceBookSignIn() = intent?.getStringExtra("type").equals(FB_SIGN_IN)

    // Default value is true, since to keep it backward compatiable when user sign in our app using social login we always create account if it does not exist.
    // But Not anymore, in the new onboarding. So send it as false if this is the required behaviour.
    private fun createAccountIfNotExist() = intent.getBooleanExtra(CREATE_ACCOUNT_IF_NOT_EXIST,true)

    private fun beginGoogleAuth() {
        // Configure sign-in to request the user's ID, email address, and basic profile. ID and basic profile are included in DEFAULT_SIGN_IN.
        val gso: GoogleSignInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail().requestProfile()
            .requestServerAuthCode(getString(R.string.google_client_id)).build()
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso)
        val signInIntent: Intent = mGoogleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    private fun beginFacebookAuth() {
        fbConnectHelper = FbConnectHelper(this, this)
        fbConnectHelper.connect(false)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            // The Task returned from this call is always completed, no need to attach a listener.
            val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
            handleSignInResult(task)
        } else if (isFaceBookSignIn()) {
            fbConnectHelper.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun handleSignInResult(task: Task<GoogleSignInAccount>) {
        try {
            val account: GoogleSignInAccount? = task.getResult(ApiException::class.java)
            onGoogleSignInSuccess(account!!)
        } catch (e: ApiException) {
            // The ApiException status code indicates the detailed failure reason.
            // Please refer to the GoogleSignInStatusCodes class reference for more information.
            Log.w(TAG, "signInResult:failed code=" + e.statusCode)
            Toast.makeText(this,"Google SignIn Failed!!", Toast.LENGTH_SHORT).show()
            setResult(RESULT_CANCELED)
            finish()
        }
    }

    private fun onGoogleSignInSuccess(account: GoogleSignInAccount) {
        Log.d(TAG, "google sign in success $account")
        AnalyticsApiImpl.trackOnFirebase(baseContext,"Login",null)
        //AnalyticsApiImpl.trackOnFacebook(baseContext, AppEventsConstants.EVENT_NAME_COMPLETED_REGISTRATION)
        //mGoogleSignInClient.signOut()
        setResult(RESULT_OK,getIntentData(account.serverAuthCode, GOOGLE_SIGN_IN,createAccountIfNotExist()))
        finish()
    }


    companion object {
        const val TAG = "SignInActivity"
        const val RC_SIGN_IN: Int = 1212
        const val GOOGLE_SIGN_IN = "google_sign_in"
        const val FB_SIGN_IN = "fb_sign_in"
        const val ACCESS_TOKEN = "access_token"
        const val CREATE_ACCOUNT_IF_NOT_EXIST = "create_account_if_not_exist"
    }

    override fun OnFbSuccess(graphResponse: GraphResponse?, token: AccessToken) {
        Log.d(TAG, "facebook sign in success $token")
        setResult(RESULT_OK,getIntentData(token.token, FB_SIGN_IN,createAccountIfNotExist()))
        finish()
    }

    private fun getIntentData(token: String?, type : String,createAccountIfNotExist: Boolean): Intent {
        val intent = Intent()
        intent.putExtra(ACCESS_TOKEN,token)
        intent.putExtra("type",type)
        intent.putExtra(CREATE_ACCOUNT_IF_NOT_EXIST,createAccountIfNotExist)
        return intent
    }

    override fun OnFbError(errorMessage: String?) {
        Log.w(TAG, "FB signInResult:failed $errorMessage"  )
        Toast.makeText(this,"Facebook SignIn Failed!!", Toast.LENGTH_SHORT).show()
        setResult(RESULT_CANCELED)
        finish()
    }

    override fun onPause() {
        super.onPause()
        AnalyticsApiImpl.mixpanelLogger.flushAllEvents()
    }

}