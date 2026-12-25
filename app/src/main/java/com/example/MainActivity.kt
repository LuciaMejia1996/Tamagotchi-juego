package com.example

import android.Manifest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppTab
import com.example.notifications.PetNotificationHelper
import com.example.ui.screens.EvolutionDexScreen
import com.example.ui.screens.HandheldPetScreen
import com.example.ui.screens.MemorialScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.LocalHandheldPalette
import com.example.ui.theme.PixoPetTheme
import com.example.ui.theme.ShellStyle
import com.example.viewmodel.PixoPetViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: PixoPetViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val shell = remember(state.settings.shellStyleId) {
                ShellStyle.entries.firstOrNull { it.id == state.settings.shellStyleId } ?: ShellStyle.CREAM_SOLAR
            }

            PixoPetTheme(shellStyle = shell) {
                PixoPetRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun PixoPetRoot(viewModel: PixoPetViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalHandheldPalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasNotifPermission by remember {
        mutableStateOf(PetNotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) viewModel.setNotificationsEnabled(true) else viewModel.dismissNotifPrompt()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    hasNotifPermission = PetNotificationHelper.hasNotificationPermission(context)
                    viewModel.onAppResumed()
                }
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppPaused()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (state.currentTab != AppTab.PET) {
        BackHandler { viewModel.selectTab(AppTab.PET) }
    }

    val requestNotif: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotifPermission = true
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.screenBackdropTop, palette.screenBackdropBottom))),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                containerColor = palette.cardSurface.copy(alpha = 0.96f),
                tonalElevation = 0.dp
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = state.currentTab == tab
                    val icon = when (tab) {
                        AppTab.PET -> if (selected) Icons.Rounded.Pets else Icons.Outlined.Pets
                        AppTab.SHOP -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
                        AppTab.DEX -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
                        AppTab.MEMORIAL -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
                        AppTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.label, modifier = Modifier.size(21.dp)) },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = palette.accent,
                            selectedTextColor = palette.accent,
                            indicatorColor = palette.accentSoft,
                            unselectedIconColor = palette.inkMuted,
                            unselectedTextColor = palette.inkMuted
                        ),
                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            val pet = state.pet
            if (state.isLoading || pet == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.accent)
                }
            } else {
                when (state.currentTab) {
                    AppTab.PET -> HandheldPetScreen(
                        state = state,
                        showNotifPrompt = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !hasNotifPermission && !state.settings.notifPromptDismissed,
                        onGrantNotifPermission = requestNotif,
                        onDismissNotifPrompt = { viewModel.dismissNotifPrompt() },
                        onTapScreen = { viewModel.onPetScreenTapped() },
                        onMoveStarLane = { viewModel.moveStarLane(it) },
                        onJumpRunner = { viewModel.jumpRunner() },
                        onTapMemoryTile = { viewModel.tapMemoryTile(it) },
                        onSelectAction = { viewModel.selectCareAction(it) },
                        onOpenStats = { viewModel.openStatsDialog() },
                        onFeed = { viewModel.feedPet(it) },
                        onStartMiniGame = { viewModel.startMiniGame(it) },
                        onGuessDirection = { viewModel.submitGuess(it) },
                        onDismissOverlay = { viewModel.dismissOverlay() },
                        onToggleSound = { viewModel.setSoundEnabled(!state.settings.soundEnabled) },
                        onOpenRename = { viewModel.openRenameDialog() },
                        onRenameConfirm = { viewModel.renamePet(it) },
                        onNewEgg = { viewModel.startNewEgg() }
                    )
                    AppTab.SHOP -> ShopScreen(
                        pet = pet,
                        onBuyOrToggleFurniture = { viewModel.buyOrToggleFurniture(it) },
                        onBuyOrSelectTheme = { viewModel.buyOrSelectRoomTheme(it) }
                    )
                    AppTab.DEX -> EvolutionDexScreen(state = state)
                    AppTab.MEMORIAL -> MemorialScreen(
                        memorials = state.memorials,
                        animTick = state.animTick,
                        onDeleteMemorial = { viewModel.deleteMemorial(it) }
                    )
                    AppTab.SETTINGS -> SettingsScreen(
                        settings = state.settings,
                        hasNotifPermission = hasNotifPermission,
                        onRequestNotifPermission = requestNotif,
                        onSelectShell = { viewModel.setShellStyle(it) },
                        onSelectSpeed = { viewModel.setCareSpeed(it) },
                        onToggleNotifs = { viewModel.setNotificationsEnabled(it) },
                        onToggleSound = { viewModel.setSoundEnabled(it) },
                        onTestSound = { viewModel.testSound() },
                        onToggleVibration = { viewModel.setVibrationEnabled(it) },
                        onTestNotification = { viewModel.sendTestNotification() },
                        onNewEgg = { viewModel.startNewEgg() }
                    )
                }
            }
        }
    }
}
