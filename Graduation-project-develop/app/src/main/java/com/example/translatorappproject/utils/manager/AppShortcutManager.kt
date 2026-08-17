package com.example.translatorappproject.utils.manager

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.activity.main.AIP885AIPhotoVideoMakerMainActivity

object AppShortcutManager {
    const val SHORTCUT_ACTION_KEY = "shortcut_action"
    const val ACTION_CREATE_IMAGE = "create_image"
    const val ACTION_UNINSTALL = "uninstall"

    private const val SHORTCUT_ID_CREATE_IMAGE = "create_image"
    private const val SHORTCUT_ID_UNINSTALL = "uninstall"

    var pendingShortcutAction: String? = null

    fun setupShortcuts(context: Context, enableUninstall: Boolean = true) {
        val shortcutManager = context.getSystemService(ShortcutManager::class.java) ?: return

        val shortcuts = mutableListOf<ShortcutInfo>()

        if (enableUninstall) {
            shortcuts.add(buildUninstallShortcut(context))
            shortcuts.add(buildCreateImageShortcut(context))
        } else {
            shortcutManager.removeDynamicShortcuts(listOf(SHORTCUT_ID_UNINSTALL))
            shortcutManager.removeDynamicShortcuts(listOf(SHORTCUT_ID_CREATE_IMAGE))
        }

        shortcutManager.dynamicShortcuts = shortcuts
    }

    fun saveShortcutAction(activity: Activity) {
        val action = activity.intent?.getStringExtra(SHORTCUT_ACTION_KEY)
        if (action != null) {
            pendingShortcutAction = action
        }
    }

    fun consumePendingAction(): String? {
        val action = pendingShortcutAction
        pendingShortcutAction = null
        return action
    }

    fun Activity?.hasUninstallAction(): Boolean {
        val action = this?.intent?.getStringExtra(SHORTCUT_ACTION_KEY)
        return action == ACTION_UNINSTALL
    }

    private fun buildUninstallShortcut(context: Context): ShortcutInfo {
        val intent = Intent(context, AIP885AIPhotoVideoMakerMainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(SHORTCUT_ACTION_KEY, ACTION_UNINSTALL)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return ShortcutInfo.Builder(context, SHORTCUT_ID_UNINSTALL)
            .setShortLabel(context.getString(R.string.shortcut_uninstall))
            .setLongLabel(context.getString(R.string.shortcut_uninstall))
            .setIcon(Icon.createWithResource(context, R.drawable.ic_shortcut_uninstall))
            .setIntent(intent)
            .setRank(1)
            .build()
    }

    private fun buildCreateImageShortcut(context: Context): ShortcutInfo {
        val intent = Intent(context, AIP885AIPhotoVideoMakerMainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(SHORTCUT_ACTION_KEY, ACTION_CREATE_IMAGE)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return ShortcutInfo.Builder(context, SHORTCUT_ID_CREATE_IMAGE)
            .setShortLabel(context.getString(R.string.shortcut_create_image))
            .setLongLabel(context.getString(R.string.shortcut_create_image))
            .setIcon(Icon.createWithResource(context, R.drawable.ic_shortcut_create_image))
            .setIntent(intent)
            .setRank(0)
            .build()
    }
}
