package com.example.translatorappproject.utils.config

sealed interface DataKey<T> {
    val key: String
    val default: T

    data class StringKey(
        override val key: String,
        override val default: String = ""
    ) : DataKey<String>

    data class BooleanKey(
        override val key: String,
        override val default: Boolean = false
    ) : DataKey<Boolean>

    data class IntKey(
        override val key: String,
        override val default: Int = 0
    ) : DataKey<Int>

    data class LongKey(
        override val key: String,
        override val default: Long = 0L
    ) : DataKey<Long>
}

object RemoteConfigKeys {
    val EMAIL_FEEDBACK = DataKey.StringKey(
        "email_feedback",
        default = AppConstant.REPORT_EMAIL.trim()
    )

    // Banner ads — home screen
    val SHOW_HOME_BANNER_HIGH =
        DataKey.BooleanKey("show_home_banner_high", default = true)

    val SHOW_HOME_BANNER =
        DataKey.BooleanKey("show_home_banner", default = true)

    // Reward ads — home screen
    val SHOW_HOME_REWARD_HIGH =
        DataKey.BooleanKey("show_home_reward_high", default = true)

    val SHOW_HOME_REWARD =
        DataKey.BooleanKey("show_home_reward", default = true)

    // Reward-to-block-ads config
    val REWARD_ADS_WATCH_COUNT =
        DataKey.IntKey("reward_ads_watch_count", default = 2)

    val REWARD_BLOCK_DAYS =
        DataKey.IntKey("reward_block_days", default = 1)

    // Splash native ads
    val SHOW_SPL_NATIVE_HIGH =
        DataKey.BooleanKey("show_spl_native_high", default = true)

    val SHOW_SPL_NATIVE =
        DataKey.BooleanKey("show_spl_native", default = true)

    // Splash interstitial ads
    val SHOW_SPL_INTER_HIGH =
        DataKey.BooleanKey("show_spl_inter_high", default = true)

    val SHOW_SPL_INTER =
        DataKey.BooleanKey("show_spl_inter", default = true)

    // Onboarding native ads
    val SHOW_OB_NATIVE_SMALL_HIGH =
        DataKey.BooleanKey("show_ob_native_small_high", default = true)

    val SHOW_OB_NATIVE_SMALL =
        DataKey.BooleanKey("show_ob_native_small", default = true)

    val SHOW_OB_NATIVE_FULL_HIGH =
        DataKey.BooleanKey("show_ob_native_full_high", default = true)

    val SHOW_OB_NATIVE_FULL =
        DataKey.BooleanKey("show_ob_native_full", default = true)

    val ONBOARDING_CONFIG = DataKey.StringKey(
        key = "onboarding_config",
        default = """
            [
              {
                "title": "Create Stunning AI Images",
                "description": "Transform your ideas into beautiful visuals with just a few words",
                "image_url": "https://i.imgur.com/Q3xIwUz_d.webp?maxwidth=520&shape=thumb&fidelity=high"
              },
              {
                "title": "Choose Your Style",
                "description": "Explore dozens of artistic styles to make every image uniquely yours",
                "image_url": "https://i.imgur.com/Q3xIwUz_d.webp?maxwidth=520&shape=thumb&fidelity=high"
              },
              {
                "title": "àasfasfasfasf",
                "description": "jwsahsdfgasdgagsdg",
                "image_url": "https://i.imgur.com/Q3xIwUz_d.webp?maxwidth=520&shape=thumb&fidelity=high"
              },
              {
                "title": "Save & Share",
                "description": "Export your masterpiece and share it with the world instantly",
                "image_url": "https://i.imgur.com/Q3xIwUz_d.webp?maxwidth=520&shape=thumb&fidelity=high"
              }
            ]
        """.trimIndent()
    )

    val all = listOf(
        EMAIL_FEEDBACK,
        // splash
        SHOW_SPL_NATIVE_HIGH,
        SHOW_SPL_NATIVE,
        SHOW_SPL_INTER_HIGH,
        SHOW_SPL_INTER,
        // home banner + reward block
        SHOW_HOME_BANNER_HIGH,
        SHOW_HOME_BANNER,
        SHOW_HOME_REWARD_HIGH,
        SHOW_HOME_REWARD,
        REWARD_ADS_WATCH_COUNT,
        REWARD_BLOCK_DAYS,
        // onboarding native
        SHOW_OB_NATIVE_SMALL_HIGH,
        SHOW_OB_NATIVE_SMALL,
        SHOW_OB_NATIVE_FULL_HIGH,
        SHOW_OB_NATIVE_FULL,
        ONBOARDING_CONFIG,
    )
}
object LocalDataKeys {

}
