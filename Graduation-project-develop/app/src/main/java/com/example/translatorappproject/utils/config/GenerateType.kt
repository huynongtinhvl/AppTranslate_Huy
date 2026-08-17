package com.example.translatorappproject.utils.config

import androidx.annotation.StringRes
import com.example.translatorappproject.R

enum class GenerateType(@param:StringRes val titleGen: Int) {
    IMAGE_TO_IMAGE(R.string.ad_modal_title_image),
    IMAGE_TO_VIDEO(R.string.ad_modal_title_video),
    IMAGE_TO_IMAGE_PROMPT(R.string.ad_modal_title_image),
    IMAGE_TO_VIDEO_PROMPT(R.string.ad_modal_title_video),
}

fun GenerateType.toCategoryType(): CategoryType {
    return when(this){
        GenerateType.IMAGE_TO_IMAGE, GenerateType.IMAGE_TO_IMAGE_PROMPT -> CategoryType.CATEGORY_IMAGE
        else -> CategoryType.CATEGORY_VIDEO
    }
}