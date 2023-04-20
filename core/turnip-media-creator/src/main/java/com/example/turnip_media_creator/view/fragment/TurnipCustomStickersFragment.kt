package com.example.turnip_media_creator.view.fragment

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.view.SmartLinkTextSticker0
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.adapter.CustomStickersAdapter
import com.example.turnip_media_creator.view.adapter.OnStickerSelected
import kotlinx.android.synthetic.main.fragment_custom_stickers.*
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.ui.sticker.custom.CustomStickersFragment

class TurnipCustomStickersFragment : CustomStickersFragment() {

    var adapter: CustomStickersAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_custom_stickers, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        //super.onViewCreated(view, savedInstanceState)

        initView()
    }

    private fun initView() {
        ImglyConfigManager.stickers?.let {
            adapter = CustomStickersAdapter(requireContext(), it, object : OnStickerSelected {
                override fun onStickerClicked(sticker: CustomZapAsset) {
                    val metadata = mapOf(Pair("text", "kush"), Pair("profielurl", "kushprofiel"))

                    val originalImageStickerAsset = ImageStickerAsset(
                        "imgly_smart_sticker_custom_text_0",
                        ImageSource.create(SmartLinkTextSticker0::class.java)
                    )
                    stickerSelectedListener.onStickerSelected(
                        ImageStickerAsset.createWithMetadata(
                            originalImageStickerAsset,
                            metadata
                        ).stickerSource
                    )

//                        ImageSource.create(Uri.parse(sticker.url)) )
                }

                override fun addCustomSticker() {
                }
            })
            stickers_rv.layoutManager = GridLayoutManager(requireContext(), 4)
            stickers_rv.adapter = adapter
        }
    }

}