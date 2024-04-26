package com.example.turnip_media_creator.view.payments

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.core.view.children
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import by.kirich1409.viewbindingdelegate.viewBinding
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.appsflyer.AFInAppEventParameterName
import com.appsflyer.AFInAppEventType
import com.appsflyer.AppsFlyerLib
import com.bumptech.glide.Glide
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.databinding.DialogGetProBinding
import com.example.turnip_media_creator.network.Failed
import com.example.turnip_media_creator.network.LiveEvent
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.network.data.SKUItem
import com.example.turnip_media_creator.network.data.SKUResponse
import com.example.turnip_media_creator.network.data.SKUResponseData
import com.example.turnip_media_creator.network.data.SubscribeProResponse
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.view.activity.AICoverCreatorActivity
import com.example.turnip_media_creator.view.activity.SKU_TYPE_AI_COVERS
import com.example.turnip_media_creator.view.getTextStringForPeriod
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.google.gson.JsonParser
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.UserUtil.getUserCountryNameCode
import gg.turnip.streamer.utils.RandomUtils
import ly.img.android.pesdk.utils.runOnMainThread
import java.util.Currency


class GetProDialogFragment(val referrerPage : String?, val analyticsProperties : Map<String,String>? = null) : DialogFragment(R.layout.dialog_get_pro) {

    private val mBinding : DialogGetProBinding by viewBinding(DialogGetProBinding::bind)

    private var checkedProPlan : String? = null
    private val products : MutableList<ProductDetails>  = mutableListOf()
    private var skuDetails : SKUResponse? = null

    val viewModel : GetProViewModel by viewModels(ownerProducer = {requireActivity()})
    var pageViewTimeStamp : Long? = null

    //analytics things :(
    val shownPrice : MutableList<String> = mutableListOf()
    val skuPrice : MutableList<String> = mutableListOf()
    var offerSelectionProperties : MutableMap<String,String>? = null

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
                    MediaCreatorEventLogger(requireContext()).trackViewStatusToast(mutableMapOf<String, String>().apply {
                        put("status_type", "cancelled")
                        put("selected_sku_id",checkedProPlan ?: "")
                        put("list_sku_id",uniqueProducts.toString())
                        put("list_base_plan_id", getSkuList())
                        analyticsProperties?.let { properties ->
                            this.putAll(properties)
                        }
                        offerSelectionProperties?.let { selectedProps ->
                            putAll(selectedProps)
                        }
                        addAdditionalSelectedSKUProperties(checkedProPlan,this)
                    })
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

        if (requireActivity() !is AICoverCreatorActivity) {
            viewModel.getSkuForType(requireContext(),SKU_TYPE_AI_COVERS)
        }
        logPageView()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        initView()
        initObservers()
        pageViewTimeStamp = System.currentTimeMillis()
    }

    private fun initObservers() {
        viewModel.SkuResponse.observe(viewLifecycleOwner) {
            if (it is Success<SKUResponseData>) {
                skuDetails = it.data.data
                Glide.with(requireContext()).load(skuDetails!!.bgImageUrl).into(mBinding.backgroundImageShadow)
                initBilling()
            }
        }
    }

    private fun initView() {
        mBinding.backButton.setOnClickListener {
            MediaCreatorEventLogger(requireContext()).trackClickEvent(getPageType(),"click_dismiss_paywall_page")
            dismissDialogFragment()
        }

        mBinding.faqs.setOnClickListener {
            RandomUtils.launchURLinChrome(
                "https://shard-distance-d3a.notion.site/Turnip-FAQ-v1-a13329c658744097be7decbf578961d5?pvs=4",
                requireContext()
            )
        }

        mBinding.termsOfUse.setOnClickListener {
            RandomUtils.launchURLinChrome("https://turnip.gg/terms", requireContext())
        }

        mBinding.privacyPolicy.setOnClickListener {
            RandomUtils.launchURLinChrome("https://turnip.gg/privacy", requireContext())
        }

        mBinding.getProButton.setOnClickListener {
            if (checkedProPlan != null) {

                if (checkedProPlan!!.contains("inapp")) {
                    val product = products.firstOrNull { it.productType == ProductType.INAPP}
                    processBillingForProduct(product!!,checkedProPlan!!)
                } else {
                    val product = products.firstOrNull { it.productType == ProductType.SUBS}
                    processBillingForProduct(product!!,checkedProPlan!!)
                }
                MediaCreatorEventLogger(requireContext()).trackClickEvent(getPageType(),"click_get_pro" , mutableMapOf<String, String>().apply {
                    put("list_sku_id",uniqueProducts.toString())
                    put("list_base_plan_id", getSkuList())
                    analyticsProperties?.let { properties ->
                        this.putAll(properties)
                    }
                    offerSelectionProperties?.let { selectedProps ->
                        putAll(selectedProps)
                    }
                })

                /*
  * Event parameters for af_initiated_checkout event
  */

                /*
  * Event parameters for af_initiated_checkout event
  */
                AppsFlyerLib.getInstance().logEvent(
                    requireContext(),
                    AFInAppEventType.INITIATED_CHECKOUT,
                    getAppsFlyerEventsParameter()
                )
            }
        }

        viewModel.updateProSubscription.observe(viewLifecycleOwner) {
            if (it is Success<LiveEvent<SubscribeProResponse>>) {
                it.data.getContentIfNotHandled()?.let {
                    AuthPrefsUtil.saveClubsList(it.data.clubs)
                    it.data.clubs.firstOrNull { it._id == AuthPrefsUtil.getPrimaryClubId() }?.let { clubInfo ->
                        AuthPrefsUtil.savePrimaryClub(clubInfo)
                    }
                    AuthPrefsUtil.setIsPrimaryClubAiSubscribed(true)
                    onPaymentFlowCompleted(false)
                    mBinding.progress.visibility = View.GONE
                }
            } else if (it is Failed && skuDetails != null) {
                mBinding.progress.visibility = View.GONE
                onPaymentFlowCompleted(true)
            } else if (it is Loading) {
                mBinding.progress.visibility = View.VISIBLE
            } else {
                mBinding.progress.visibility = View.GONE
            }
        }
    }

    private fun getAppsFlyerEventsParameter(): MutableMap<String, Any> {
        val eventParameters: MutableMap<String, Any> = HashMap()
        val skuItemPriceCode = products.firstOrNull { it.productType == ProductType.SUBS }?.subscriptionOfferDetails?.first()?.pricingPhases?.pricingPhaseList?.first()?.priceCurrencyCode ?: ""
        eventParameters[AFInAppEventParameterName.REVENUE] = analyticsProperties?.get("selected_subscription_sku_price") ?: ""
        eventParameters[AFInAppEventParameterName.CURRENCY] = skuItemPriceCode
        eventParameters[AFInAppEventParameterName.COUNTRY] = getUserCountryNameCode(requireContext()) // Country Code of the user
        eventParameters[AFInAppEventParameterName.CONTENT_TYPE] = analyticsProperties?.get("list_sku_id") ?: "" // Type of plan chosen
        return eventParameters
    }


    private fun initBilling() {
        billingClient.value.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode ==  BillingResponseCode.OK) {
                    fetchProductDetails()
                }
            }
            override fun onBillingServiceDisconnected() {
                onPaymentFlowCompleted(true)
                // Try to restart the connection on the next request to
                // Google Play by calling the startConnection() method.
            }
        })
    }

    val uniqueProducts : MutableSet<String> =  mutableSetOf()

    private fun fetchProductDetails() {
        skuDetails!!.skus.forEach { sku ->
            if (uniqueProducts.contains(sku.skuId).not()) {

                uniqueProducts.add(sku.skuId)
                val productList = ArrayList<QueryProductDetailsParams.Product>()
                productList.add(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(sku.skuId)
                        .setProductType(
                            if (sku.skuId.contains(
                                    "inapp",
                                    true
                                )
                            ) ProductType.INAPP else ProductType.SUBS
                        )
                        .build()
                )
                val params = QueryProductDetailsParams.newBuilder()
                params.setProductList(productList)

                billingClient.value.queryProductDetailsAsync(
                    params.build()
                ) { p0, p1 ->
                    products.add(p1.first())
                    if (products.size == uniqueProducts.size) {
                        runOnMainThread {
                            showOptionsForBilling(skuDetails!!)
                        }
                    }
                }
            }
        }


    }

    private fun showOptionsForBilling( result: SKUResponse) {
        mBinding.offersGroup.removeAllViews()
        shownPrice.clear()
        skuPrice.clear()

        val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        //params.setMargins(0,0,0,dpToPx(16f,requireContext()))

        result.skus.forEach {sku ->
            if (sku.skuId.contains("inapp", true)) {
                val offerItem = findOneTimeOfferItemInApp(sku)
                if (offerItem != null) {
                    val button = View.inflate(requireContext(), R.layout.item_radio_button_get_pro, null)
                    button.layoutParams = params
                    val radioBtn = button.findViewById<RadioButton>(R.id.offer_radio_btn)
                    button.tag = sku.skuId
                    button.findViewById<TextView>(R.id.rate).text = offerItem.formattedPrice
                    shownPrice.add(offerItem.formattedPrice)
                    skuPrice.add(offerItem.formattedPrice)
                    button.findViewById<TextView>(R.id.rate_period).visibility = View.GONE
                    if (sku.multiplierFactor != 1.0f) {
                        button.findViewById<TextView>(R.id.extra_details)?.let {
                            it.text = sku.priceSubText.replace(
                                "{{price}}",
                                offerItem.formattedPrice, true
                            )
                            it.visibility = View.VISIBLE
                        }
                    }
                    val name = getString(R.string.lifetime)

                    button.findViewById<TextView>(R.id.period).text = name
                    val tagString = addTagsToView(sku, button)
                    val analyticsMap = mutableMapOf<String,String>().apply {
                        put("selectedSku",sku.skuId)
                        put("selectedBasePlan",sku.basePlanId ?: "")
                        put("selected_subscription_name", name)
                        put("selected_subscription_tag", tagString)
                        put("selected_subscription_sku_price", offerItem.formattedPrice)
                    }
                    setListenerForOfferView(button, radioBtn, offerId =  sku.skuId, analyticsMap)
                    if (sku.preSelected == true) {
                        radioBtn.isChecked = true
                        button.findViewById<ConstraintLayout>(R.id.item_container).isActivated = true
                        checkedProPlan = sku.skuId
                        updateActionButton()
                    }
                    mBinding.offersGroup.addView(button)
                }
            } else {
                val offerItem = findMatchingOfferItem(sku)
                if (offerItem != null) {
                    val button =
                        View.inflate(requireContext(), R.layout.item_radio_button_get_pro, null)
                    button.layoutParams = params
                    val radioBtn = button.findViewById<RadioButton>(R.id.offer_radio_btn)
                    button.tag = sku.basePlanId
                    val priceData = offerItem.pricingPhases.pricingPhaseList.first()
                    val priceValue = priceData.priceAmountMicros / 1000000 * sku.multiplierFactor
                    val priceToShow = Currency.getInstance(priceData.priceCurrencyCode).symbol + priceValue.toInt()
                    button.findViewById<TextView>(R.id.rate).text = priceToShow
                    shownPrice.add(priceToShow)
                    skuPrice.add(priceData.formattedPrice)

                    if (sku.multiplierFactor != 1.0f) {
                        button.findViewById<TextView>(R.id.extra_details)?.let {
                            it.text = sku.priceSubText.replace(
                                "{{price}}",
                                priceData.formattedPrice, true
                            )
                            it.visibility = View.VISIBLE
                        }
                    }
                    val name  = getTextStringForPeriod(priceData.billingPeriod)
                    button.findViewById<TextView>(R.id.period).text = name

                    val tagString = addTagsToView(sku, button)
                    val analyticsMap = mutableMapOf<String,String>().apply {
                        put("selectedSku",sku.skuId)
                        put("selectedBasePlan",sku.basePlanId ?: "")
                        put("selected_subscription_name", name)
                        put("selected_subscription_tag", tagString)
                        put("selected_subscription_price", priceToShow)
                        put("selected_subscription_sku_price", priceData.formattedPrice)
                    }
                    setListenerForOfferView(
                        button,
                        radioBtn,
                        sku.basePlanId ?: offerItem.basePlanId,
                        analyticsMap
                    )
                    if (sku.preSelected == true) {
                        radioBtn.isChecked = true
                        button.findViewById<ConstraintLayout>(R.id.item_container).isActivated = true
                        checkedProPlan = sku.basePlanId ?: offerItem.basePlanId
                        updateActionButton()
                    }

                    mBinding.offersGroup.addView(button)
                }
            }
        }
    }

    private fun setListenerForOfferView(
        button: View,
        radioBtn: RadioButton,
        offerId: String,
        analyticsMap: MutableMap<String, String>
    ) {
        button.setOnClickListener { view ->
            if (radioBtn.isChecked) {
//                checkedProPlan = null
//                radioBtn.isChecked = false
//                updateActionButton()
            } else {
                radioBtn.isChecked = true
                checkedProPlan = offerId
                unCheckOtherRadioButtons(offerId)
                updateActionButton()
                offerSelectionProperties = analyticsMap
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            button.findViewById<View>(R.id.blur_view).setRenderEffect(
                RenderEffect.createBlurEffect(
                    180.0f, 270.0f, Shader.TileMode.CLAMP
                )
            )
        }

    }

    private fun addTagsToView(
        sku: SKUItem,
        button: View
    ) : String {
        val allTags : MutableList<String> = mutableListOf()
        if (sku.tags.isNullOrEmpty().not()) {
            button.findViewById<LinearLayout>(R.id.tags_container)?.let {
                it.removeAllViews()
                sku.tags?.forEach { skuTag ->
                    val tv = layoutInflater.inflate(R.layout.item_sku_tag, it)
                        .findViewById<TextView>(R.id.tag_text)
                    //tv.setBackgroundColor(skuTag.bgColor.toInt())
                    allTags.add(skuTag.text)
                    tv.text = skuTag.text
                    tv.setTextColor(Color.parseColor(skuTag.textColor))
                    tv.backgroundTintList =
                        ColorStateList.valueOf(Color.parseColor(skuTag.bgColor))

                }
            }
        }
        return Gson().toJson(allTags)
    }

    private fun findMatchingOfferItem(sku: SKUItem): ProductDetails.SubscriptionOfferDetails? {
        products.forEach {p ->
            if (p.productId == sku.skuId) {
                return p.subscriptionOfferDetails?.firstOrNull { it.basePlanId == sku.basePlanId }
            }
        }
        return null
    }

    private fun findOneTimeOfferItemInApp(sku: SKUItem): ProductDetails.OneTimePurchaseOfferDetails? {
        products.forEach {p ->
            if (p.productId == sku.skuId) {
                return p.oneTimePurchaseOfferDetails
            }
        }
        return null
    }

    private fun updateActionButton() {
        mBinding.getProButton.isEnabled = checkedProPlan != null
        mBinding.cancelAnytimeText.isEnabled = checkedProPlan != null
    }

    private fun unCheckOtherRadioButtons(offerToken: String) {
        mBinding.offersGroup.children.forEach {
            if (it.tag != offerToken) {
                it.findViewById<RadioButton>(R.id.offer_radio_btn).isChecked = false
                it.findViewById<ConstraintLayout>(R.id.item_container).isActivated = false
            } else {
                //it.findViewById<RadioButton>(R.id.offer_radio_btn).isChecked = true
                it.findViewById<ConstraintLayout>(R.id.item_container).isActivated = true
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

    private fun processBillingForProduct(product: ProductDetails, basePlanId: String) {
        // An activity reference from which the billing flow will be launched.

        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
                //.setOfferToken(product.subscriptionOfferDetails!![0].offerToken)
                // retrieve a value for "productDetails" by calling queryProductDetailsAsync()
                .setProductDetails(product);
            if (product.productType == ProductType.SUBS) {
                productDetailsParams.setOfferToken(product.subscriptionOfferDetails!!.firstOrNull { it.basePlanId == basePlanId }!!.offerToken)
            }

                // For One-time product, "setOfferToken" method shouldn't be called.
                // For subscriptions, to get an offer token, call ProductDetails.subscriptionOfferDetails()
                // for a list of offers that are available to the user



        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams.build()))
            .setObfuscatedAccountId(AuthPrefsUtil.getPrimaryClubId())
            .build()

        val billingResult = billingClient.value.launchBillingFlow(requireActivity(), billingFlowParams)
    }

    private fun onPaymentFlowCompleted(isCancelled : Boolean) {
        dismissDialogFragment()
        (requireActivity() as? AICoverCreatorActivity)?.showProPurchaseStatus(isCancelled)
        (parentFragment as? ProSubscriptionDetailsFragment)?.showProPurchaseStatus(isCancelled)
        val analyticsProperties = mutableMapOf<String, String>().apply {
            put("list_sku_id",uniqueProducts.toString())
            put("list_base_plan_id", getSkuList())
            put("status_type", if (isCancelled) "cancelled" else "success")
            put("selected_sku_id",checkedProPlan ?: "")
            offerSelectionProperties?.let { selectedProps ->
                putAll(selectedProps)
            }
            analyticsProperties?.let { properties ->
                this.putAll(properties)
            }
        }
        addAdditionalSelectedSKUProperties(checkedProPlan,analyticsProperties)
        MediaCreatorEventLogger(requireContext()).trackViewStatusToast(analyticsProperties)
        AppsFlyerLib.getInstance().logEvent(requireContext(), AFInAppEventType.SUBSCRIBE, getAppsFlyerEventsParameter());

    }

    private fun addAdditionalSelectedSKUProperties(
        checkedProPlan: String?,
        mutableMap: MutableMap<String, String>
    ) {
        mBinding.offersGroup.children.firstOrNull { it.tag == checkedProPlan }?.let {
            it.findViewById<LinearLayout>(R.id.tags_container)?.children?.firstOrNull()?.let { v ->
                mutableMap.put("selected_subscription_tag",v.findViewById<TextView>(R.id.tag_text)?.text?.toString() ?: "")
            }
            mutableMap["selected_subscription_price"] = it.findViewById<TextView>(R.id.rate)?.text?.toString() ?: ""
            mutableMap.put("selected_subscription_sku_price",it.findViewById<TextView>(R.id.extra_details)?.text?.toString()  ?: "")
        }
    }

    private fun dismissDialogFragment() {
        if (billingClient.isInitialized()) {
            billingClient.value.endConnection()
        }
        dismiss()
    }

    private fun logPageView() {
        MediaCreatorEventLogger(requireContext()).trackPageViewEvent(getPageType(), referrerPage = referrerPage)
        AppsFlyerLib.getInstance().logEvent(requireContext(), AFInAppEventType.ADD_TO_WISH_LIST, null);
    }

    override fun onDestroyView() {
        super.onDestroyView()
        pageViewTimeStamp?.let {
            val skuList = getSkuList()
            MediaCreatorEventLogger(requireContext()).trackPageViewDuration("view_paywall_page",it,
                mutableMapOf<String, String>().apply {
                    put("list_sku_id",uniqueProducts.toString())
                    put("visible_subscriptions_id", skuList)
                    put("visible_subscriptions_tag", getSKUTagsList())
                    put("visible_subscriptions_sku_price", Gson().toJson(skuPrice))
                    put("visible_subscriptions_price",Gson().toJson(shownPrice))
                    analyticsProperties?.let { properties ->
                        this.putAll(properties)
                    }
                }
            )
        }
    }

    private fun getSkuList(): String {
        val skuList = mutableListOf<String>().also { list ->
            skuDetails?.skus?.forEach { item ->
                item.basePlanId?.let { basePlan ->
                    list.add(basePlan)
                }
            }
        }
        return Gson().toJson(skuList)
    }

    private fun getSKUTagsList(): String {
        val list = mutableListOf<String>().also {list ->
            skuDetails?.skus?.forEach {
                it.tags?.forEach {item ->
                    list.add(item.text)
                }
            }
        }
        return Gson().toJson(list)
    }

    fun getPageType() = "paywall_page"

}