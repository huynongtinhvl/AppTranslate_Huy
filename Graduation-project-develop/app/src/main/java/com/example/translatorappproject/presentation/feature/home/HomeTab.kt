package com.example.translatorappproject.presentation.feature.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.translatorappproject.R

enum class HomeTab(
    @param:DrawableRes val iconRes: Int,
    @param:DrawableRes val iconFillRes: Int,
    @param:StringRes val labelRes: Int
) {
    TextTranslator(
        iconRes = R.drawable.ic_translate,
        iconFillRes = R.drawable.ic_translate_fill,
        labelRes = R.string.tab_translate
    ),
    CameraTranslator(
        iconRes = R.drawable.ic_camera,
        iconFillRes = R.drawable.ic_camera_fill,
        labelRes = R.string.tab_camera
    ),
    Conversation(
        iconRes = R.drawable.ic_conversation,
        iconFillRes = R.drawable.ic_conversation_fill,
        labelRes = R.string.tab_conversation
    ),
    History(
        iconRes = R.drawable.ic_history,
        iconFillRes = R.drawable.ic_history,
        labelRes = R.string.tab_history
    ),
    Favorite(
        iconRes = R.drawable.ic_favorite_disable,
        iconFillRes = R.drawable.ic_favorite_enable,
        labelRes = R.string.tab_favorite
    )
}

enum class DrawerItem(
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val labelRes: Int
) {
    Rate(R.drawable.ic_rate_fill, R.string.drawer_rate),
    Share(R.drawable.ic_share, R.string.drawer_share),
    Privacy(R.drawable.ic_check_round, R.string.drawer_privacy),
    Terms(R.drawable.ic_menu, R.string.drawer_terms)
}
