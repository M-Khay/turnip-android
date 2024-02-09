package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details

import android.content.Context
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import gg.turnip.streamer.R
import gg.turnip.streamer.db.StreamerDatabaseClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class StreamerOverlayPaymentDetailsListAdapter(
    val context: Context,
    val widgetList: List<WidgetInfoType>,
    private val onDataChanged: (dataChanged: Boolean) -> Unit
) :
    RecyclerView.Adapter<InfoViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InfoViewHolder {
        return InfoViewHolder(
            LayoutInflater.from(context).inflate(
                R.layout.fragment_streamer_overlay_payment_details_item,
                parent,
                false
            )
        ) {
            onDataChanged(it)
        }
    }

    override fun getItemCount(): Int {
        return widgetList.size
    }

    override fun onBindViewHolder(holder: InfoViewHolder, position: Int) {
        holder.bind(widgetList[position], position, widgetList.size)

    }
}

class InfoViewHolder(itemView: View, val onDataChanged: (dataChanged: Boolean) -> Unit) :
    RecyclerView.ViewHolder(itemView) {
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private fun getInputType(widgetInfo: WidgetInfoType) =
        when (widgetInfo) {
            WidgetInfoType.PAYTM -> InputType.TYPE_CLASS_PHONE
            else -> InputType.TYPE_CLASS_TEXT
        }

    fun bind(widgetInfo: WidgetInfoType, position: Int, size: Int) {
        itemView.findViewById<TextView>(R.id.infoTitle).text = widgetInfo.title
        itemView.findViewById<TextInputEditText>(R.id.infoValue).apply {
            isFocusable = true
            inputType = getInputType(widgetInfo)
            scope.launch {
                val result = StreamerDatabaseClient.instance.infoBarDao()
                    .getValueForInfoType(widgetInfo)
                launch(Dispatchers.Main) {
                    result.let {
                        return@let when (it) {
                            null -> {
                                hint = widgetInfo.hint
                                onDataChanged(false)
                            }
                            else -> {
                                setText(it)
                                onDataChanged(true)
                            }
                        }
                    }
                }
            }
            if (position == size - 1) imeOptions = EditorInfo.IME_ACTION_DONE
            val textBeforeChange = text.toString()
            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                }

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    //sharing this for the the SAVE button enable disable
                    if (textBeforeChange == s.toString()) onDataChanged(false)
                    else onDataChanged(
                        true
                    )
                }

            })
        }

    }
}

enum class WidgetInfoType(val title: String, val hint: String) {
    PAYTM("PayTM/GPay/PhonePe Number", "Ex. 9876543210"),
    UPI_HANDLE("UPI Handle", "Ex. xyz@upi"),
    TWITTER_HANDLE("Twitter Handle", "Ex. twitter_handle"),
    FACEBOOK_HANDLE("Facebook Handle", "Ex. facebook_handle"),
    INSTAGRAM_HANDLER("Instagram Handle", "Ex. instagram_handle")
}