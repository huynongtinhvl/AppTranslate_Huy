package com.example.translatorappproject.presentation.feature.home

import android.content.Intent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.translatorappproject.R
import com.example.translatorappproject.data.ads.AdSlots
import com.example.translatorappproject.data.ads.AdState
import com.example.translatorappproject.presentation.components.AppHeaderView
import com.example.translatorappproject.presentation.components.ads.BannerAdContainer
import com.example.translatorappproject.presentation.components.ads.RewardAdDialog
import com.example.translatorappproject.presentation.feature.cameratranslator.CameraTranslatorScreen
import com.example.translatorappproject.presentation.feature.conversation.ConversationScreen
import com.example.translatorappproject.presentation.feature.favorite.FavoriteScreen
import com.example.translatorappproject.presentation.feature.history.HistoryScreen
import com.example.translatorappproject.presentation.feature.texttranslator.TextTranslatorScreen
import com.example.translatorappproject.presentation.theme.TranslatorBgHeader
import com.example.translatorappproject.presentation.theme.TranslatorHintText
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.example.translatorappproject.presentation.theme.TranslatorTextPrimary
import com.example.translatorappproject.presentation.theme.TranslatorTextTitle
import com.example.translatorappproject.data.ads.RewardAdsManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    onNavigateCameraPreview: (String) -> Unit,
    onNavigateChecklist: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // preload khi config thay đổi hoặc lần đầu render
    LaunchedEffect(state.rewardAdId, state.isAdsBlocked) {
        val rewardAdId = state.rewardAdId
        if (!state.isAdsBlocked && rewardAdId != null) {
            RewardAdsManager.preload(context, rewardAdId, AdSlots.HOME_REWARD.preloadKey)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HomeContract.Effect.OpenUrl -> {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, effect.url.toUri()).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }
                }

                HomeContract.Effect.RateOnPlayStore -> {
                    val playStoreUri = "market://details?id=${context.packageName}".toUri()
                    val webFallback =
                        "https://play.google.com/store/apps/details?id=${context.packageName}".toUri()
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, playStoreUri).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }.onFailure {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, webFallback).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        }
                    }
                }

                HomeContract.Effect.ShareApp -> {
                    val shareText = context.getString(
                        R.string.share_app_message,
                        "https://play.google.com/store/apps/details?id=${context.packageName}"
                    )
                    runCatching {
                        context.startActivity(
                            Intent.createChooser(
                                Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                },
                                null
                            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        )
                    }
                }

                HomeContract.Effect.ShowRewardAd -> {
                    val activity = context as? ComponentActivity ?: return@collectLatest
                    val adUnitId = state.rewardAdId ?: return@collectLatest
                    RewardAdsManager.show(
                        activity = activity,
                        key = AdSlots.HOME_REWARD.preloadKey,
                        adUnitId = adUnitId,
                    ) { adState ->
                        when (adState) {
                            AdState.Loading -> viewModel.handleEvent(HomeContract.Event.OnRewardAdLoading(true))
                            AdState.Idle -> viewModel.handleEvent(HomeContract.Event.OnRewardAdLoading(false))
                            AdState.Earned -> viewModel.handleEvent(HomeContract.Event.OnRewardEarned)
                            AdState.Dismissed -> viewModel.handleEvent(HomeContract.Event.OnRewardAdClosed)
                            is AdState.Failed -> viewModel.handleEvent(HomeContract.Event.OnRewardAdFailed)
                        }
                    }
                }

                HomeContract.Effect.PreloadRewardAd -> {
                    val adUnitId = state.rewardAdId ?: return@collectLatest
                    RewardAdsManager.preload(context, adUnitId, AdSlots.HOME_REWARD.preloadKey)
                }

                is HomeContract.Effect.ShowToast ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }

            scope.launch { drawerState.close() }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(280.dp),
                drawerContainerColor = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TranslatorBgHeader)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_app),
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        color = TranslatorTextTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(Modifier.height(12.dp))
                DrawerItem.entries.forEach { item ->
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                painter = painterResource(item.iconRes),
                                contentDescription = null,
                                tint = TranslatorPrimary
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(item.labelRes),
                                color = TranslatorTextPrimary
                            )
                        },
                        selected = false,
                        onClick = {
                            viewModel.handleEvent(HomeContract.Event.OnDrawerItemClick(item))
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                AppHeaderView(
                    title = stringResource(state.selectedTab.labelRes),
                    onMenuClick = { scope.launch { drawerState.open() } },
                    showCrownIcon = !state.isAdsBlocked,
                    isAdsBlocked = state.isAdsBlocked,
                    onCrownClick = { viewModel.handleEvent(HomeContract.Event.OnCrownClick) },
                    actions = {
                        IconButton(onClick = onNavigateChecklist) {
                            Icon(
                                imageVector = Icons.Default.TaskAlt,
                                contentDescription = "Checklist",
                                tint = TranslatorTextTitle
                            )
                        }
                    }
                )
            },
            bottomBar = {
                Column {
                    NavigationBar(
                        containerColor = Color.White,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                    ) {
                        HomeTab.entries.forEach { tab ->
                            val isSelected = state.selectedTab == tab
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        painter = painterResource(
                                            if (isSelected) tab.iconFillRes else tab.iconRes
                                        ),
                                        contentDescription = null,
                                        tint = if (isSelected) TranslatorPrimary else TranslatorHintText
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        color = if (isSelected) TranslatorPrimary else TranslatorHintText,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                selected = isSelected,
                                onClick = {
                                    viewModel.handleEvent(HomeContract.Event.OnTabSelected(tab))
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = Color(0xFFEAF0FF)
                                )
                            )
                        }
                    }

                    BannerAdContainer(
                        adUnitId = if (state.adsBlockLoaded && !state.isAdsBlocked) state.bannerAdId else null,
                        modifier = Modifier.fillMaxWidth(),
                        reloadIntervalMs = 5_000L,
                    )

                    Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                when (state.selectedTab) {
                    HomeTab.TextTranslator -> TextTranslatorScreen()
                    HomeTab.CameraTranslator -> CameraTranslatorScreen(
                        onNavigateToPreview = onNavigateCameraPreview,
                        onBack = { /* camera là tab, k có back */ }
                    )
                    HomeTab.Conversation -> ConversationScreen()
                    HomeTab.History -> HistoryScreen()
                    HomeTab.Favorite -> FavoriteScreen()
                }
            }
        }
    }

    if (state.showRewardDialog) {
        RewardAdDialog(
            isLoading = state.isRewardAdLoading,
            isAdsBlocked = state.isAdsBlocked,
            remainingMs = state.adsRemainingMs,
            watchedCount = state.rewardWatchedCount,
            requiredCount = state.rewardAdsRequiredCount,
            blockDays = state.rewardBlockDays,
            onWatchAds = { viewModel.handleEvent(HomeContract.Event.OnWatchAdsClick) },
            onDismiss = { viewModel.handleEvent(HomeContract.Event.OnDismissRewardDialog) },
        )
    }
}

@Composable
private fun HomePreviewContent(
    state: HomeContract.State,
    onEvent: (HomeContract.Event) -> Unit = {}
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(280.dp),
                drawerContainerColor = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TranslatorBgHeader)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_app),
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        color = TranslatorTextTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(Modifier.height(12.dp))
                DrawerItem.entries.forEach { item ->
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                painter = painterResource(item.iconRes),
                                contentDescription = null,
                                tint = TranslatorPrimary
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(item.labelRes),
                                color = TranslatorTextPrimary
                            )
                        },
                        selected = false,
                        onClick = { onEvent(HomeContract.Event.OnDrawerItemClick(item)) },
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                AppHeaderView(
                    title = stringResource(state.selectedTab.labelRes),
                    onMenuClick = {},
                    showCrownIcon = !state.isAdsBlocked,
                    isAdsBlocked = state.isAdsBlocked,
                    onCrownClick = { onEvent(HomeContract.Event.OnCrownClick) },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.Default.TaskAlt,
                                contentDescription = "Checklist",
                                tint = TranslatorTextTitle
                            )
                        }
                    }
                )
            },
            bottomBar = {
                Column {
                    NavigationBar(
                        containerColor = Color.White,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                    ) {
                        HomeTab.entries.forEach { tab ->
                            val isSelected = state.selectedTab == tab
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        painter = painterResource(
                                            if (isSelected) tab.iconFillRes else tab.iconRes
                                        ),
                                        contentDescription = null,
                                        tint = if (isSelected) TranslatorPrimary else TranslatorHintText
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        color = if (isSelected) TranslatorPrimary else TranslatorHintText,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                selected = isSelected,
                                onClick = { onEvent(HomeContract.Event.OnTabSelected(tab)) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = Color(0xFFEAF0FF)
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(state.selectedTab.labelRes),
                    color = TranslatorTextPrimary,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Home - Text Translator Tab")
@Composable
private fun HomePreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        HomePreviewContent(
            state = HomeContract.State(
                selectedTab = HomeTab.TextTranslator,
                isAdsBlocked = false
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Home - History Tab (Ads Blocked)")
@Composable
private fun HomeHistoryTabPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        HomePreviewContent(
            state = HomeContract.State(
                selectedTab = HomeTab.History,
                isAdsBlocked = true
            )
        )
    }
}
