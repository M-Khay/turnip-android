package com.example.turnip_media_creator.view.payments

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.core.view.children
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import by.kirich1409.viewbindingdelegate.viewBinding
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.databinding.DialogGetProBinding
import com.example.turnip_media_creator.network.Failed
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.network.data.SKUResponse
import com.example.turnip_media_creator.network.data.SKUResponseData
import com.example.turnip_media_creator.network.data.SubscribeProResponse
import com.example.turnip_media_creator.view.activity.AICoverCreatorActivity
import com.example.turnip_media_creator.view.getTextStringForPeriod
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.JsonParser
import gg.turnip.auth.util.AuthPrefsUtil
import ly.img.android.pesdk.utils.runOnMainThread
import java.text.NumberFormat


class GetProDialogFragment() : DialogFragment(R.layout.dialog_get_pro) {

    private val mBinding : DialogGetProBinding by viewBinding(DialogGetProBinding::bind)

    private var checkedProPlan : String? = null
    private lateinit var product : ProductDetails
    private var skuDetails : SKUResponse? = null

    val viewModel : GetProViewModel by viewModels(ownerProducer = {requireActivity()})

    private val purchasesUpdatedListener =
        PurchasesUpdatedListener { billingResult, purchases ->
            if (isAdded && isRemoving.not()) {

                if (billingResult.responseCode == BillingResponseCode.OK) {
                    purchases?.first()?.let {
                        viewModel.updateProSubscription(
                            requireContext(), JsonParser.parseString(it.originalJson).asJsonObject
                        )
                    }
                } else if (billingResult.responseCode == BillingResponseCode.USER_CANCELED
                    || billingResult.responseCode == BillingResponseCode.BILLING_UNAVAILABLE
                    || billingResult.responseCode == BillingResponseCode.NETWORK_ERROR){
                    PaymentStatusDialogFragment(true).show(requireActivity().supportFragmentManager,"PaymentStatusDialogFragment")
                }
            }
            Log.d("Mukesh", "response code: ${billingResult.responseCode} ")
        }

    private var billingClient = lazy {
        BillingClient.newBuilder(requireActivity().baseContext)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases()
            .build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(BottomSheetDialogFragment.STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        initView()
        initObservers()
    }

    private fun initObservers() {
        viewModel.SkuResponse.observe(viewLifecycleOwner) {
            if (it is Success<SKUResponseData>) {
                skuDetails = it.data.data
                initBilling()
            }
        }
    }


    private fun initView() {
        mBinding.backButton.setOnClickListener {
            dismissDialogFragment()
        }

        mBinding.getProButton.setOnClickListener {
            if (checkedProPlan != null) {
                processBillingForProduct(product,checkedProPlan!!)
            }
        }

        viewModel.updateProSubscription.observe(viewLifecycleOwner) {
            if (it is Success<SubscribeProResponse>) {
                AuthPrefsUtil.setIsPrimaryClubAiSubscribed(true)
                onPaymentFlowCompleted(false)
                mBinding.progress.visibility = View.GONE
            } else if (it is Failed) {
                mBinding.progress.visibility = View.GONE
                onPaymentFlowCompleted(true)
            } else if (it is Loading) {
                mBinding.progress.visibility = View.VISIBLE
            } else {
                mBinding.progress.visibility = View.GONE
            }
        }
    }


    private fun initBilling() {
        billingClient.value.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode ==  BillingResponseCode.OK) {
                    launchBilling()
                }
            }
            override fun onBillingServiceDisconnected() {
                onPaymentFlowCompleted(true)
                // Try to restart the connection on the next request to
                // Google Play by calling the startConnection() method.
            }
        })
    }

    private fun launchBilling() {

        val productList = ArrayList<QueryProductDetailsParams.Product>()
        productList.add(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(skuDetails!!.skus[1].skuId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
        params.setProductList(productList)

        billingClient.value.queryProductDetailsAsync(params.build()
        ) { p0, p1 ->
            product = p1.first()
            runOnMainThread {
            showOptionsForBilling( skuDetails!!)
            }

        }
    }

    private fun showOptionsForBilling( result: SKUResponse) {
        mBinding.offersGroup.removeAllViews()

        val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        //params.setMargins(0,0,0,dpToPx(16f,requireContext()))

        result.skus.forEach {sku ->
            val offerItem = product.subscriptionOfferDetails?.firstOrNull {it.basePlanId == sku.basePlanId  }
            if (offerItem != null) {
                val button = View.inflate(requireContext(), R.layout.item_radio_button_get_pro, null)
                button.layoutParams = params
                val radioBtn = button.findViewById<RadioButton>(R.id.offer_radio_btn)
                button.tag = sku.basePlanId
                val priceData = offerItem.pricingPhases.pricingPhaseList.first()
                val priceValue = priceData.priceAmountMicros/1000000 * sku.multiplierFactor
                button.findViewById<TextView>(R.id.rate).text = NumberFormat.getCurrencyInstance().format(priceValue.toInt())
                if (sku.multiplierFactor != 1.0f) {
                    button.findViewById<TextView>(R.id.extra_details)?.let {
                        it.text = sku.priceSubText.replace("{{price}}",
                            priceData.formattedPrice,true)
                        it.visibility = View.VISIBLE
                    }
                }
                button.findViewById<TextView>(R.id.period).text =
                    getTextStringForPeriod(priceData.billingPeriod)
                button.setOnClickListener { view ->
                    if (radioBtn.isChecked) {
                        checkedProPlan = null
                        radioBtn.isChecked = false
                        updateActionButton()
                    } else {
                        radioBtn.isChecked = true
                        checkedProPlan = offerItem.offerToken
                        unCheckOtherRadioButtons(sku.basePlanId!!)
                        updateActionButton()
                    }
                }
                if (sku.tags.isNullOrEmpty().not()) {
                    button.findViewById<LinearLayout>(R.id.tags_container)?.let {
                        it.removeAllViews()
                        sku.tags?.forEach {skuTag ->
                            val tv = layoutInflater.inflate(R.layout.item_sku_tag,it).findViewById<TextView>(R.id.tag_text)
                            //tv.setBackgroundColor(skuTag.bgColor.toInt())
                            tv.text = skuTag.text
                            tv.setTextColor(Color.parseColor(skuTag.textColor))
                            tv.backgroundTintList = ColorStateList.valueOf(Color.parseColor(skuTag.bgColor))

                        }
                    }
                }
                mBinding.offersGroup.addView(button)
            }
        }
    }

    private fun updateActionButton() {
        mBinding.getProButton.isEnabled = checkedProPlan != null
        mBinding.cancelAnytimeText.isEnabled = checkedProPlan != null
    }

    private fun unCheckOtherRadioButtons(offerToken: String) {
        mBinding.offersGroup.children.forEach {
            if (it.tag != offerToken) {
                it.findViewById<RadioButton>(R.id.offer_radio_btn).isChecked = false
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog
        if (dialog != null) {
            val width = ViewGroup.LayoutParams.MATCH_PARENT
            val height = ViewGroup.LayoutParams.MATCH_PARENT
            dialog.window!!.setLayout(width, height)
        }
    }

    private fun processBillingForProduct(product: ProductDetails, offerToken : String) {
        // An activity reference from which the billing flow will be launched.

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                //.setOfferToken(product.subscriptionOfferDetails!![0].offerToken)
                .setOfferToken(offerToken)
                // retrieve a value for "productDetails" by calling queryProductDetailsAsync()
                .setProductDetails(product)

                // For One-time product, "setOfferToken" method shouldn't be called.
                // For subscriptions, to get an offer token, call ProductDetails.subscriptionOfferDetails()
                // for a list of offers that are available to the user
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .setObfuscatedAccountId(AuthPrefsUtil.getPrimaryClubId())
            .build()


        val billingResult = billingClient.value.launchBillingFlow(requireActivity(), billingFlowParams)
    }

    private fun onPaymentFlowCompleted(isCancelled : Boolean) {
        dismissDialogFragment()
        (requireActivity() as? AICoverCreatorActivity)?.showProPurchaseStatus(isCancelled)
    }

    private fun dismissDialogFragment() {
        if (billingClient.isInitialized()) {
            billingClient.value.endConnection()
        }
        dismiss()
    }

}