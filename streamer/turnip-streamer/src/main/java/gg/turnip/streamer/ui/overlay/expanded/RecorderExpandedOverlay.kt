package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import androidx.lifecycle.LifecycleOwner
import com.facebook.appevents.AppEventsConstants
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.OverlayManager
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import gg.turnip.streamer.utils.Log

class RecorderExpandedOverlay(
    val context: Context,
    val lifecycleOwner: LifecycleOwner,
    val sharedViewModel: OverlaySharedViewModel,
    listener: OverlayManager.RecordingListener?
) : View.OnClickListener {
    private var overlayVisible = false
    private var overlayWrapperVisible = false
        private set

    private var overlayView: View? = null
    private var overlayUIView: ViewGroup? = null
    private var overlayUIViewWrapper: View? = null
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var stopView: ImageView? = null
    private var micView: ImageView? = null
    private var pauseView: ImageView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private lateinit var viewModel:RecorderExpandedOverlayViewModel

    fun inflateWrapperAndListenTouch() {
        if (overlayUIViewWrapper == null) {
            overlayUIViewWrapper = LayoutInflater.from(context)
                .inflate(R.layout.streamer_overlay_recording_expanded_ui_wrapper, null)
            
            overlayUIViewWrapper?.setOnTouchListener(object : View.OnTouchListener{
                override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                    when (event!!.action) {
                        MotionEvent.ACTION_UP -> {
                            if(overlayVisible) {
                                removeOverlayWrapper()
                                removeOverlay()
                            }
                            return true
                        }
                    }
                    return false
                }
            })
        }

        var flag: Int =
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            flag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            flag,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        //Specify the view position
//        params.gravity =
//            Gravity.TOP or Gravity.RIGHT //Initially view will be added to top-left corner
        params.gravity =
            Gravity.TOP or Gravity.LEFT
        params.x = 0
        params.y = 0
        overlayWrapperVisible = true
        windowManager.addView(overlayUIViewWrapper, params)
    }
    fun toggleOverlayView(initialState: InitialState) {
        if (!overlayVisible) {
            drawOverlay(initialState)
        } else {
            removeOverlay()
            removeOverlayWrapper()
        }
    }

    private fun drawOverlay(initialState: InitialState) {
        val displayMetrics = context.resources.displayMetrics
//        val overlayWidth = (displayMetrics.widthPixels * expandedUIScreenPercentage).toInt()
        viewModel = RecorderExpandedOverlayViewModel(
            if (initialState.mic) MicState.UNMUTE else MicState.MUTE,
            initialState.recordingState
        )
        if (overlayView == null) {
            overlayView =
                LayoutInflater.from(context)
                    .inflate(R.layout.streamer_overlay_recording_expanded_ui, null)
            overlayUIView = overlayView?.findViewById(R.id.recorder_ui)
            initializeView()
            overlayView?.setOnTouchListener(object : View.OnTouchListener {
                override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                    event?.let {
                        if (it.action == MotionEvent.ACTION_UP) {
                            removeOverlay()
                            removeOverlayWrapper()
                        }
                    }
                    return true
                }
            })
        }

        inflateWrapperAndListenTouch()
        var flag: Int =
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            flag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            flag,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        //Specify the view position
//        params.gravity =
//            Gravity.TOP or Gravity.RIGHT //Initially view will be added to top-left corner
        params.gravity =
            Gravity.TOP or Gravity.LEFT
        params.x = initialState.bubbleCoordinate.first.toInt() + 5
        params.y = getLayoutYParams (initialState.bubbleCoordinate.second.toInt(), initialState.bubbleSize.second, overlayView?.measuredHeight ?: 0) //initialState.bubbleCoordinate.second.toInt() + initialState.bubbleHeight + 20
        Log.d("Bubble overlay Position", "x: ${params.x} y: ${params.y}")
        windowManager.addView(overlayView, params)
        overlayVisible = true
        layoutParams = params
        wireObserver()
    }

    fun updateOverlayPosition(bubbleCoordinate: Pair<Int, Int>, bubbleSize: Pair<Int, Int>) {
        if (overlayVisible) {
            layoutParams?.let {
                it.x = bubbleCoordinate.first + 5
                it.y = getLayoutYParams(
                    bubbleCoordinate.second.toInt(),
                    bubbleSize.second,
                    overlayView?.measuredHeight ?: 0
                ) //initialState.bubbleCoordinate.second.toInt() + initialState.bubbleHeight + 20
                windowManager.updateViewLayout(overlayView, layoutParams)
            }
        }
    }

    private fun getLayoutYParams(bubbleYcoordinates: Int, bubbleHeight: Int, overlayHeight: Int): Int {
        val displayMetrics = context.resources.displayMetrics
        val availableHeight = displayMetrics.heightPixels - bubbleYcoordinates
        val overlayTotalHeight = overlayHeight + bubbleHeight + 20
        return if (availableHeight > overlayTotalHeight) bubbleYcoordinates + bubbleHeight + 20 else bubbleYcoordinates - (overlayHeight + 20)
    }

    private fun initializeView() {
        stopView = overlayUIView?.findViewById(R.id.stop_icon)
        micView = overlayUIView?.findViewById(R.id.mic_icon)
        pauseView = overlayUIView?.findViewById(R.id.pause_icon)

        stopView?.setOnClickListener(this)
        micView?.setOnClickListener(this)
        pauseView?.setOnClickListener(this)
    }

    fun removeOverlay() {
        if (overlayVisible) {
            overlayVisible = false
            overlayView?.run {
                windowManager.removeView(this)
//                overlayView = null
            }
        }
    }

    fun removeOverlayWrapper() {
        if (overlayWrapperVisible) {
            overlayWrapperVisible = false
            overlayUIViewWrapper?.run {
                windowManager.removeView(this)
            }
        }
    }

    override fun onClick(v: View?) {
        v?.let {
            when(it.id) {
                stopView?.id ->  {
                    viewModel.stopRecording()
                }
                micView?.id -> viewModel.toggleMic()
                pauseView?.id -> viewModel.pauseOrResumeRecording()
            }
        }
    }

    private fun wireObserver() {
        viewModel.controllerEvent.observe(lifecycleOwner) {
            when(it) {
                OverlayFooterPanelViewModel.Controller.RECORDER_STOP -> {
                    removeOverlay()
                    removeOverlayWrapper()
                    AnalyticsApiImpl.trackOnFacebook(context, AppEventsConstants.EVENT_NAME_COMPLETED_TUTORIAL)
                }
                OverlayFooterPanelViewModel.Controller.RECORDER_PAUSE -> pauseView?.setImageResource(R.drawable.resume_icon)
                OverlayFooterPanelViewModel.Controller.RECORDER_RESUME -> pauseView?.setImageResource(R.drawable.pause_icon)
                OverlayFooterPanelViewModel.Controller.RECORDER_UNMUTE_MIC -> micView?.setImageResource(R.drawable.mic_on)
                OverlayFooterPanelViewModel.Controller.RECORDER_MUTE_MIC -> micView?.setImageResource(R.drawable.mic_off)
                else -> {}
            }
            sharedViewModel.handleEvent(it)
        }
    }

    data class InitialState(
        val mic: Boolean,
        val recordingState: RecordingState,
        val timer: Long,
        val bubbleCoordinate: Pair<Float, Float>,
        val bubbleSize: Pair<Int, Int>
    )

    enum class RecordingState {
        RECORDING,
        PAUSE
    }
}