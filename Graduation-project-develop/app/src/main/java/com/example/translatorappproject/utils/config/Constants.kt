package com.example.translatorappproject.utils.config

object Key {
    const val ADJUST_KEY = " cji6dc4ceh34"

    const val REV_KEY = "se8mkl"
    const val PUBLIC_KEY = "-----BEGIN PUBLIC KEY-----MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA5z8DrSdxAFy5ju27JzxUDGD5OdPRnKVrXPypiBVT7NK4ltgbcud3+Li3H1DiAFNvaSDPumZMEbAkfGWZ6s3KtiI7TRmZwQ2yyH6mug6GhrCLD6CZJUQ2CPmhO3JYTYOgN53E6hwm/Teb9I156S04qHjLLLBxk9Mklu5X06kdhMBYwHFAZ3oByeoWUryrQC0Mv9C5ZahKzoQNuJNL2sv+ws2e5Zaj8Rid4AjhvqB6dYhWP4QM+0IiNjs/j08aRgcyOrenbQEIieU+XF6mQWF2Jfg317e0KjWnpru+uPVVgrEn9rNvQeXu2u4SZhT6rnLQzBLbJrngNcNw3gXfxxsoowIDAQAB\n" +
            "-----END PUBLIC KEY-----"

    const val PURCHASE_KEY = "kr3aex"

    const val HASH_KEY = "z1XLff3EoA3y4nd0QrrhP6MNodE="
    const val REMOTE_API_KEY = "api_key"
    const val API_ADS_KEY = "BnWKNckWsLUbwCcoinGDNPzZhtzW7Nd28OZTMFSOA9LFwLgj0iMNrHdGuITUm5MIscCPzbQkDcn9wYqgJHOQuJQ6c1myhiN/6oWkMl43850OGqKiZcoKWG744VhKJxOyymkvVEeJ00yr4OV0lNX0TXwUYC2YMMtZ5tmYNlfEgHw="
}

object Url {
    const val ANDROID_STORE = "https://play.google.com/store/account/subscriptions"

    const val PRIVACY_POLICY = "https://sites.google.com/view/sorapix-privacy-policy/home"
    const val TERM_OF_SERVICE = "https://sites.google.com/view/sorapix-terms-of-service/home "
}

object MetaDataNavEntryKey {
    const val FULLSCREEN_KEY = "FULLSCREEN_KEY"
    const val DARK_ICON_STATUS_KEY = "DARK_ICON_KEY"
}

object Subscriptions {
    const val SETTING = "setting"
    const val GENERATE_CLICK = "generate_click"
    const val STYLE_CLICK = "style_click"
    const val HOME_CLICK = "home"
}

object CategoryConstant {
    const val HOT = "hot"
    const val TRENDING = "trending"
    const val IS_PREMIUM = "true"
    const val STATUS_INACTIVE = "false"
}

enum class CategoryType{
    CATEGORY_VIDEO, CATEGORY_IMAGE
}

object StyleMode {
    const val IMAGE_EDITING = "IMAGE_EDITING"
    const val COMBINE_IMAGES = "COMBINE_IMAGES"

    fun toImageLimit(styleMode: String?): Int {
        return when (styleMode) {
            COMBINE_IMAGES -> 2
            else -> 1
        }
    }
}

object RestoreArguments{
    const val PHOTO_PICKER = "PHOTO_PICKER"
}


object WorkerUniqueId {
    const val DOWNLOAD_MEDIA_WORKER = "download_media_worker"
}
object NativePreloadKey{
    const val NATIVE_AD_LOADING_PRELOAD_KEY = "native_ad_loading_preload_key"
    const val NATIVE_AD_REASON_PRELOAD_KEY = "native_ad_reason_preload_key"
    const val NATIVE_AD_THANKS_PRELOAD_KEY = "native_ad_thanks_preload_key"
    const val NATIVE_ADS_UPLOAD_PRELOAD_KEY = "native_ad_library_preload_key"
    const val NATIVE_ADS_GENERATE_PRELOAD_KEY = "native_ad_generate_preload_key"

    const val NATIVE_ADS_RESULT_PRELOAD_KEY = "native_ad_result_preload_key"
}

object BannerPreloadKey {
    const val BANNER_AD_HOME_PRELOAD_KEY = "banner_ad_home_preload_key"
}

object RewardPreloadKey {
    const val REWARD_AD_HOME_PRELOAD_KEY = "reward_ad_home_preload_key"
}

object AppConstant{
    const val REPORT_TITLE = "[AIP894]  Generated Image/Video "
    const val REPORT_EMAIL = "aso.nxl@gmail.com"
}


object CmsConfig {
    const val CMS_BASE_URL = "https://cms-ads-proxy.aperogroup.ai/api/v1/vsl"
    const val WORKFLOW_SERVICE_URL = "https://api-img-gen-wrapper.apero.vn"
}

object WorkflowConstants {
    const val WORKFLOW_ID_QWEN = "24cf8a72-e4b7-4130-997d-1f594d28d894"
    const val WORKFLOW_ID_INHOUSE = "b8c9535d-1d12-488f-8033-deeef515f332"

    fun isQwenWorkflow(workflowId: String?): Boolean = workflowId == WORKFLOW_ID_QWEN
    fun isInhouseWorkflow(workflowId: String?): Boolean = workflowId == WORKFLOW_ID_INHOUSE
}

object CmsScreenCode {
    const val HOME = "Home"
    const val CREATE_IMAGE = "Image Studio"
    const val CREATE_VIDEO = "Video Studio"
    const val TEXT_TO_IMAGE = "Text to Image"
}

object ImageToVideoMode{
    const val FUSION = "fusion"
    const val MUSCLE = "muscle"
    const val KISSING = "kissing"
    const val PASSIONATE_KISSING = "passionateKissing"
    const val HUGGING = "hugging"
    const val IMAGE_TO_VIDEO_PREMIUM = "i2vp"
    const val IMAGE_TO_VIDEO = "i2v"

    private val VALID_MODES = setOf(
        FUSION,
        MUSCLE,
        KISSING,
        PASSIONATE_KISSING,
        HUGGING,
        IMAGE_TO_VIDEO_PREMIUM,
        IMAGE_TO_VIDEO
    )

    fun isValidMode(mode: String?): Boolean {
        return mode != null && mode in VALID_MODES
    }
}
