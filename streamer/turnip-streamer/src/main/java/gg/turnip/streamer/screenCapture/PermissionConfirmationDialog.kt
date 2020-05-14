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

import android.app.AlertDialog
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.fragment.app.DialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerActivity.Companion.PERMISSIONS
import gg.turnip.streamer.StreamerActivity.Companion.REQUEST_CODE_PERMISSION

/**
 * Shows OK/Cancel confirmation dialog about camera permission.
 */
@RequiresApi(Build.VERSION_CODES.M)
class PermissionConfirmationDialog : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?) =
        AlertDialog.Builder(activity)
            .setMessage(R.string.permission_request)
            .setPositiveButton(android.R.string.ok) { _ , _ ->
                activity?.requestPermissions(
                    PERMISSIONS,
                    REQUEST_CODE_PERMISSION
                )
            }
            .setNegativeButton(android.R.string.cancel) { _, _ ->
                activity?.finish()
            }
            .create()

}
