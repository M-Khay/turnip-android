package com.example.turnip_media_creator.view.activity

import android.app.Activity
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.view.AssetUtil.getFilterPackWithoutFolders
import com.example.turnip_media_creator.view.AssetUtil.getFonts
import com.example.turnip_media_creator.view.AssetUtil.getToolsList
import com.example.turnip_media_creator.view.AssetUtil.getTurnipCustomStickers
import ly.img.android.pesdk.PhotoEditorSettingsList
import ly.img.android.pesdk.assets.font.basic.FontPackBasic
import ly.img.android.pesdk.assets.sticker.emoticons.StickerPackEmoticons
import ly.img.android.pesdk.assets.sticker.shapes.StickerPackShapes
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.layer.TextGlLayer
import ly.img.android.pesdk.backend.model.EditorSDKResult
import ly.img.android.pesdk.backend.model.config.CropAspectAsset
import ly.img.android.pesdk.backend.model.config.OverlayAsset
import ly.img.android.pesdk.backend.model.constant.BlendMode
import ly.img.android.pesdk.backend.model.state.PhotoEditorSaveSettings
import ly.img.android.pesdk.ui.activity.CameraPreviewBuilder
import ly.img.android.pesdk.ui.model.state.*
import ly.img.android.pesdk.ui.panels.item.*
import ly.img.android.pesdk.ui.utils.PermissionRequest


class MediaCreatorActivity : Activity(), PermissionRequest.Response {

    // Important permission request for Android 6.0 and above, don't forget to add this!
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        PermissionRequest.onRequestPermissionsResult(requestCode, permissions, grantResults)
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun permissionGranted() {}

    override fun permissionDenied() {
        /* TODO: The Permission was rejected by the user. The Editor was not opened,
         * Show a hint to the user and try again. */
    }

    // Create a empty new SettingsList and apply the changes on this reference.
    // If you have included our asset Packs and you want to use our default UI you also need to add them to the UI config,
    // otherwise they are only available for the backend link serialisation.
    // See the specific feature sections of our guides if you want to know how to add your own assets.
    private fun createPESDKSettingsList(): PhotoEditorSettingsList {

        val settings = PhotoEditorSettingsList(true)
            .configure<UiConfigText> {
                it.setFontList(FontPackBasic.getFontPack())
            }
            .configure<UiConfigSticker> {
                it.setStickerLists(
                    StickerPackEmoticons.getStickerCategory(),
                    StickerPackShapes.getStickerCategory()
                )
            }
            .configure<UiConfigText> {
                it.setFontList(getFonts())
            }
            .configure<PhotoEditorSaveSettings> {
                it.setOutputToGallery(Environment.DIRECTORY_PICTURES)
            }
            .configure<UiConfigFilter> {
                it.setFilterList(getFilterPackWithoutFolders())
            }
            .configure<UiConfigMainMenu> {
                it.setToolList(getToolsList())
            }

        configureOverlay(settings)
        configureStickers(settings)
        settings.config.getAssetMap(CropAspectAsset::class.java).clear().add(
            // For this example, free crop is not added to ensure that the image has a suitable ratio.
            // CropAspectAsset.FREE_CROP,
            CropAspectAsset("my_crop_4_5", 3, 4, false)
        )
        TextGlLayer.ALLOW_SYSTEM_EMOJI = true
        TextGlLayer.BOUNDING_BOX_WIDTH_AUTO_FIT = false
        return settings
    }

    private fun configureStickers(settings: PhotoEditorSettingsList) {

        val customStickerCategory = StickerCategoryItem(
            "custom_sticker_category",
            "Custom",
            ImageSource.create(R.drawable.sticker_icon),
            getTurnipCustomStickers(settings))

        settings.configure<UiConfigSticker> {
            it.setStickerLists(PersonalStickerAddItem(),customStickerCategory)
        }
    }

    private fun configureOverlay(settings: PhotoEditorSettingsList) {
        settings.config.addAsset(OverlayAsset("overlay_dizzy_frame", R.drawable.overlay_dizzy_frames, BlendMode.NORMAL, 1f))
        settings.config.addAsset(OverlayAsset("turnip_overlay_game_mode_on", R.drawable.overlay_game_mode_on, BlendMode.NORMAL, 1f))
        settings.config.addAsset(OverlayAsset("overlay_now_playing", R.drawable.overlay_now_playing, BlendMode.NORMAL, 1f))
        settings.config.addAsset(OverlayAsset("turnip_overlay_pets_pastel", R.drawable.overlay_pets_pastel, BlendMode.NORMAL, 1f))
        settings.config.addAsset(OverlayAsset("overlay_sunset", R.drawable.overlay_sunset, BlendMode.NORMAL, 1f))
        settings.config.addAsset(OverlayAsset("overlay_sweat_it_out", R.drawable.overlay_sweat_it_out, BlendMode.NORMAL, 1f))
        settings.config.addAsset(OverlayAsset("overlay_view_of_the_day", R.drawable.overlay_view_for_the_day, BlendMode.NORMAL, 1f))
        settings.config.addAsset(OverlayAsset("overlay_now_watching", R.drawable.overlay_watching_now, BlendMode.NORMAL, 1f))
        settings.config.addAsset(OverlayAsset("turnip_overlay_zap_it", R.drawable.overlay_zap_it, BlendMode.NORMAL, 1f))

        settings.configure<UiConfigOverlay> {
            it.setOverlayList(arrayListOf(
                OverlayItem("overlay_dizzy_frame", "new", ImageSource.create(R.drawable.overlay_dizzy_frames)),
                OverlayItem("turnip_overlay_game_mode_on", "new", ImageSource.create(R.drawable.overlay_game_mode_on)),
                OverlayItem("overlay_now_playing", "new", ImageSource.create(R.drawable.overlay_now_playing)),
                OverlayItem("turnip_overlay_pets_pastel", "new", ImageSource.create(R.drawable.overlay_pets_pastel)),
                OverlayItem("overlay_sunset", "new", ImageSource.create(R.drawable.overlay_sunset)),
                OverlayItem("overlay_sweat_it_out", "new", ImageSource.create(R.drawable.overlay_sweat_it_out)),
                OverlayItem("overlay_view_of_the_day", "new", ImageSource.create(R.drawable.overlay_view_for_the_day)),
                OverlayItem("overlay_now_watching", "new", ImageSource.create(R.drawable.overlay_watching_now)),
                OverlayItem("turnip_overlay_zap_it", "new", ImageSource.create(R.drawable.overlay_zap_it)),
            ))
        }
    }


    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: ")
    }


    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart: ")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: ")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_media_creator)
        openCamera()
        Log.d(TAG, "onCreate: ")
    }

    private fun openCamera() {
        val settingsList = createPESDKSettingsList()

        CameraPreviewBuilder(this)
            .setSettingsList(settingsList)
            .startActivityForResult(this, PESDK_RESULT)

        settingsList.release()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {

        super.onActivityResult(requestCode, resultCode, intent)

        if (resultCode == RESULT_OK && requestCode == PESDK_RESULT) {
            // Editor has saved an Image.
            val data = EditorSDKResult(intent!!)


            // TODO: Do something with the result image

            // OPTIONAL: read the latest state to save it as a serialisation
//            val lastState = data.settingsList
//            try {
//                IMGLYFileWriter(lastState).writeJson(
//                    File(
//                    getExternalFilesDir(Environment.DIRECTORY_PICTURES),
//                    "serialisationReadyToReadWithPESDKFileReader.json"
//                )
//                )
//
//            } catch (e: IOException) {
//                e.printStackTrace()
//            }
//
//            lastState.release()


            Log.i("PESDK", "Result image is located here ${data.resultUri}")

            setResult(RESULT_OK,Intent().apply {
                putExtra(MEDIA_PATH,data.resultUri!!.path)
            })
            finish()

        } else if (resultCode == RESULT_CANCELED && requestCode == PESDK_RESULT) {
            finish()
            Log.d(TAG, "onActivityResult: ")
        }
    }

    private fun getRealPathFromUri(contentUri: Uri): String? {
        var cursor: Cursor? = null
         try {
            val proj = arrayOf(MediaStore.Images.Media.DATA)
            cursor = contentResolver.query(contentUri, proj, null, null, null)
            val column_index: Int = cursor!!.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            cursor.moveToFirst()
            return cursor.getString(column_index)
        } catch (e : Exception) {
            Log.e(TAG, "getRealPathFromUri: ", e)
        }  finally {
             cursor?.close()
         }
        return contentUri.path
    }

    companion object {
        const val TAG = "MediaCreatorActivity"
        const val PESDK_RESULT = 1
        const val MEDIA_FROM_CAMERA = 12321
        const val MEDIA_PATH = "uri"
    }

    override fun onBackPressed() {
        Log.d(TAG, "onBackPressed: ")
        super.onBackPressed()
        setResult(RESULT_CANCELED)
        finish()
    }


}