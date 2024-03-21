package com.example.turnip_media_creator.view.payments

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.lifecycleScope
import by.kirich1409.viewbindingdelegate.viewBinding
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.ProductDetailsResult
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.consumePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.databinding.FragmentProSubscriptionsBinding
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.turnipstyle.UiUtil.changeUTCDateFormat
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.ui.user.EmailParam
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.RandomUtils.launchURLinChrome
import kotlinx.coroutines.launch
import ly.img.android.pesdk.utils.runOnMainThread

class ProSubscriptionDetailsFragment : BaseNavFragment(R.layout.fragment_pro_subscriptions) {

    val mBinding : FragmentProSubscriptionsBinding by viewBinding(FragmentProSubscriptionsBinding::bind)
    var pageViewTimeStamp : Long? = null

    private var billingClient = lazy {
        BillingClient.newBuilder(requireActivity().baseContext)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases()
            .build()
    }


    private val purchasesUpdatedListener =
        PurchasesUpdatedListener { billingResult, purchases ->
            if (isAdded && isRemoving.not()) {

                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {

                } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED
                    || billingResult.responseCode == BillingClient.BillingResponseCode.BILLING_UNAVAILABLE
                    || billingResult.responseCode == BillingClient.BillingResponseCode.NETWORK_ERROR){
                }
            }
            Log.d("Mukesh", "response code: ${billingResult.responseCode} ")
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pageViewTimeStamp = System.currentTimeMillis()

        mBinding.backButton.setOnClickListener {
            onBackPressed()
        }
        mBinding.writeToUs.setOnClickListener {
            Config.sendEmail(
                requireActivity(),
                EmailParam(gg.turnip.streamer.utils.Constants.TURNIP_SUPPORT_EMAIL, "Write to Us", "")
            )
        }
        mBinding.faq.setOnClickListener {
            launchURLinChrome("https://shard-distance-d3a.notion.site/Turnip-FAQ-v1-a13329c658744097be7decbf578961d5?pvs=4",requireContext())
        }

        mBinding.termsOfUse.setOnClickListener {
            launchURLinChrome("https://turnip.gg/terms",requireContext())
        }

        mBinding.privacyPolicy.setOnClickListener {
            launchURLinChrome("https://turnip.gg/privacy",requireContext())
        }

        initBilling()
        showPlanDetails()

    }

    private fun showPlanDetails() {
        try {
            val planData = Gson().fromJson(Prefs.getString(Constants.AI_PLAN_DETAILS), JsonObject::class.java)
            mBinding.currentPlanValue.text = planData.get("recurrence").asString
            mBinding.nextBillingDate.text = changeUTCDateFormat(planData.get("activeUntil").asString, "yyyy-MM-dd'T'HH:mm:ss", "dd MMM yyyy")
        } catch (e : Exception) {
            Log.e(TAG, "showPlanDetails: ",e )
            mBinding.proPreHeader.visibility = View.VISIBLE
            mBinding.currentPlanValue.text = getString(R.string.no_active_plan)
            mBinding.nextBillingDate.visibility = View.GONE
            mBinding.lastBillingDate.visibility = View.GONE
            mBinding.seperator.visibility = View.GONE
            mBinding.manage.text = getString(R.string.get_pro)
            mBinding.manage.visibility = View.VISIBLE
            mBinding.manage.setOnClickListener {
                GetProDialogFragment(getPageType()).show(requireActivity().supportFragmentManager, TAG)
            }
        }
    }

    private fun initBilling() {
        billingClient.value.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode ==  BillingClient.BillingResponseCode.OK) {
                    lifecycleScope.launch {
                        fetchSubscriptions()
                    }
                }
            }
            override fun onBillingServiceDisconnected() {
                // Try to restart the connection on the next request to
                // Google Play by calling the startConnection() method.
            }
        })
    }

    suspend fun fetchSubscriptions() {
        val result = billingClient.value.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(ProductType.SUBS).build())

        result.purchasesList.firstOrNull()?.let {record ->
            Log.d(TAG, "subscription: $record")
            val product = billingClient.value.queryProductDetails(QueryProductDetailsParams.newBuilder().setProductList(
                listOf(QueryProductDetailsParams.Product.newBuilder().setProductId(record.products.first()).setProductType(ProductType.SUBS).build())
            ).build())
            runOnMainThread {
                showManageSubscription(product)
            }
        }
    }

    private fun showManageSubscription(purchase: ProductDetailsResult) {
        purchase.productDetailsList?.first()?.let { product ->
            mBinding.manage.visibility = if (product.productType == ProductType.SUBS) View.VISIBLE else View.GONE
            mBinding.manage.setOnClickListener {view ->
                launchURLinChrome("https://play.google.com/store/account/subscriptions?sku=${product.productId}&package=gg.turnip.android",requireContext())
            }
        }

    }

    suspend fun fetchInAppProducts() {
        val result = billingClient.value.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(ProductType.INAPP).build())
        result.purchasesList.firstOrNull()?.let {record ->
            Log.d(TAG, "inapp: $record")

            val product = billingClient.value.queryProductDetails(QueryProductDetailsParams.newBuilder().setProductList(
                listOf(QueryProductDetailsParams.Product.newBuilder().setProductId(record.products.first()).setProductType(ProductType.INAPP).build())
            ).build())
            runOnMainThread {
                //showSubscription(product, record, false)
            }

            billingClient.value.consumePurchase(ConsumeParams.newBuilder().setPurchaseToken(record.purchaseToken).build())
        }

    }
    fun showProPurchaseStatus( isCancelled : Boolean) {
        PaymentStatusDialogFragment(isCancelled).show(requireActivity().supportFragmentManager,"PaymentStatusDialogFragment")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        pageViewTimeStamp?.let {
            MediaCreatorEventLogger(requireContext()).trackPageViewDuration("view_subscriptions_page",it,null)
        }
    }

    fun getPageType() = "view_subscriptions_page"

    companion object {
        const val TAG = "ProSubscriptionDetails"
    }
}