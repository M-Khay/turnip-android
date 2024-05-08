/*
 * Copyright 2017 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package gg.turnip.streamer.screenCapture

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_PERMISSION


/**
 * Shows OK/Cancel confirmation dialog about camera permission.
 */
@RequiresApi(Build.VERSION_CODES.M)
class PermissionConfirmationDialog : DialogFragment() {
    
    companion object {
        const val MESSAGE = "message"
        const val PERMISSIONS = "permissions"
        const val SHOW_GO_TO_SETTINGS = "show_go_to_settings"
        fun getInstance(message: String, permissions: List<String>): PermissionConfirmationDialog {
            return PermissionConfirmationDialog().apply {
                arguments = Bundle().apply {
                    putString(MESSAGE, message)
                    putStringArrayList(PERMISSIONS, ArrayList(permissions))
                }
            }
            
        }
        
        fun getInstance(
            message: String,
            permissions: List<String>,
            showGotoSettings: Boolean,
            gotoSettingsFunction: () -> Unit
        ): PermissionConfirmationDialog {
            return PermissionConfirmationDialog().apply {
                arguments = Bundle().apply {
                    putString(MESSAGE, message)
                    putStringArrayList(PERMISSIONS, ArrayList(permissions))
                    putBoolean(SHOW_GO_TO_SETTINGS, showGotoSettings)
                    
                }
            }
            
        }
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): AlertDialog {
        //   return super.onCreateDialog(savedInstanceState)
        val showGotoSettings:Boolean = arguments?.getBoolean(SHOW_GO_TO_SETTINGS, false)?:false
        val dialog = AlertDialog.Builder(
            requireContext(), android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
        )
            .setTitle("Permissions Required")
            .setMessage(arguments?.getString(MESSAGE) ?: "Permission required to stream")
            .setPositiveButton(if(showGotoSettings)  R.string.goto_settings else android.R.string.ok) { _, _ ->
              if(showGotoSettings){
                  val i = Intent(
                      Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                      Uri.parse("package:" + requireContext().packageName)
                  )
                  startActivity(i)
              }else {
                  arguments?.getStringArrayList(PERMISSIONS)?.let {
                      requireParentFragment()?.requestPermissions(
                          it.toTypedArray(),
                          REQUEST_CODE_PERMISSION
                      )
                  }
              }
            }
        
            .setNegativeButton(android.R.string.cancel) { _, _ ->
                dismiss()
            }
            .create()
        
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.transparent))
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.transparent))
        }
        return dialog
    }
    
}
