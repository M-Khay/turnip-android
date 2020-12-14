package gg.turnip.streamer

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

open class BaseNavFragment : Fragment() {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // TODO
        // @yashodhan, why are we calling super.onCreate() here inside onViewCreated().
        super.onCreate(savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    onBackPressed()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
    }

    protected fun onBackPressed() {
        if (!findNavController().popBackStack()) {
            // Call finish() on your Activity
            requireActivity().finish()
        }else {
            findNavController().navigateUp()
        }
    }
}