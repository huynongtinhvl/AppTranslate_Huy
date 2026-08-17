package com.example.translatorappproject.presentation.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.translatorappproject.presentation.eventbus.AIPhotoEvent
import com.example.translatorappproject.presentation.eventbus.EventBus
import com.example.translatorappproject.utils.notification.ChecklistNotificationManager.NAVIGATE_TO_CHECKLIST
import com.example.translatorappproject.presentation.feature.cameratranslator.preview.PreviewScreen
import com.example.translatorappproject.presentation.feature.checklist.ChecklistScreen
import com.example.translatorappproject.presentation.feature.home.HomeScreen
import com.example.translatorappproject.presentation.navigation.decorators.SafePaddingDecorator
import com.example.translatorappproject.utils.ext.safeRemoveLast
import com.example.translatorappproject.utils.manager.LocaleAwareComposable
import com.example.translatorappproject.utils.toast.AppToastHost
import com.example.translatorappproject.utils.toast.LocalToastController
import com.example.translatorappproject.utils.toast.rememberToastController

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    deepLinkTarget: String? = null,
) {
    val backStack = rememberNavBackStack(Destination.Home)
    val toastController = rememberToastController()

    // deep link từ notif → nav tới Checklist
    LaunchedEffect(deepLinkTarget) {
        if (deepLinkTarget == NAVIGATE_TO_CHECKLIST) {
            // push nếu Checklist chưa ở top
            if (backStack.lastOrNull() !is Destination.Checklist) {
                backStack.add(Destination.Checklist)
            }
        }
    }

    LaunchedEffect(Unit) {
        EventBus.eventsOf<AIPhotoEvent.Global>().collect { event ->
            when (event) {
                is AIPhotoEvent.Global.ShowToast -> {
                    toastController.showToast(
                        message = event.message,
                        variant = event.variant
                    )
                }
            }
        }
    }

    LocaleAwareComposable {
        CompositionLocalProvider(LocalToastController provides toastController) {
            Box {
                NavDisplay(
                    backStack = backStack,
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                        remember { SafePaddingDecorator() }
                    ),
                    transitionSpec = {
                        ContentTransform(
                            targetContentEnter = EnterTransition.None,
                            initialContentExit = ExitTransition.None,
                            sizeTransform = null
                        )
                    },
                    popTransitionSpec = {
                        ContentTransform(
                            targetContentEnter = EnterTransition.None,
                            initialContentExit = ExitTransition.None,
                            sizeTransform = null
                        )
                    },
                    predictivePopTransitionSpec = {
                        ContentTransform(
                            targetContentEnter = EnterTransition.None,
                            initialContentExit = ExitTransition.None,
                            sizeTransform = null
                        )
                    },
                    sizeTransform = null,
                    entryProvider = entryProvider {

                        entry<Destination.Home> {
                            HomeScreen(
                                onNavigateCameraPreview = { uri ->
                                    backStack.add(Destination.CameraPreview(uri))
                                },
                                onNavigateChecklist = {
                                    backStack.add(Destination.Checklist)
                                }
                            )
                        }

                        entry<Destination.CameraPreview> { dest ->
                            PreviewScreen(
                                imageUri = dest.imageUri,
                                onBack = { backStack.safeRemoveLast() }
                            )
                        }

                        entry<Destination.Checklist> {
                            ChecklistScreen(
                                onBack = { backStack.safeRemoveLast() }
                            )
                        }
                    },
                    modifier = modifier
                )
                AppToastHost(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .systemBarsPadding()
                )
            }
        }
    }
}
