package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import com.example.core.RefreshDemand
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.MessageCategoryClassifier
import com.example.data.model.AppTab
import com.example.data.model.AppWallpaper
import com.example.sms.NotificationHelper
import com.example.ui.components.DefaultSmsPromptDialog
import com.example.ui.components.FloatingLiquidDock
import com.example.ui.components.LiquidBackdrop
import com.example.ui.navigation.Routes
import com.example.ui.screens.AboutLumiScreen
import com.example.ui.screens.ArchivedMessagesScreen
import com.example.ui.screens.BackupRestoreScreen
import com.example.ui.screens.BlockedNumbersScreen
import com.example.ui.screens.ChatsScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.NewMessageScreen
import com.example.ui.screens.RecentlyDeletedScreen
import com.example.ui.screens.ScheduledMessagesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpamFolderScreen
import com.example.ui.theme.LumiTheme
import com.example.ui.viewmodel.LumiViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val idleHandler = Handler(Looper.getMainLooper())
    private var idleDropScheduled = false
    private val enterIdleRunnable = Runnable {
        idleDropScheduled = false
        val app = application as? LumiApplication ?: return@Runnable
        app.container.refreshController.setDemand(this, RefreshDemand.IDLE)
    }

    private val pendingDeepLinkAddress = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        val app = application as LumiApplication
        pendingDeepLinkAddress.value = extractTargetAddress(intent)
        app.container.refreshController.applyToWindow(this, RefreshDemand.INTERACTIVE)
        scheduleIdleDrop()

        setContent {
            val viewModel: LumiViewModel = viewModel(
                factory = LumiViewModel.Factory(app.container, applicationContext)
            )
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val deepLinkAddress by pendingDeepLinkAddress.collectAsStateWithLifecycle()

            // Push live user power/display settings into the hardware refresh governor.
            LaunchedEffect(settings.adaptiveRefreshEnabled, settings.ecoThermalGuardEnabled) {
                app.container.refreshController.setPolicies(
                    adaptiveRefresh = settings.adaptiveRefreshEnabled,
                    thermalBatteryGuard = settings.ecoThermalGuardEnabled,
                    activity = this@MainActivity
                )
            }

            LumiTheme(
                themeMode = settings.themeMode,
                darkModeLevel = settings.darkModeLevel,
                wallpaper = AppWallpaper.fromId(settings.wallpaperId)
            ) {
                LumiAppRoot(
                    viewModel = viewModel,
                    initialDeepLinkAddress = deepLinkAddress,
                    onDeepLinkConsumed = { pendingDeepLinkAddress.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractTargetAddress(intent)?.let { target ->
            pendingDeepLinkAddress.value = target
        }
    }

    override fun onResume() {
        super.onResume()
        val app = application as? LumiApplication ?: return
        app.container.refreshController.startMonitoring {
            app.container.refreshController.applyToWindow(this)
        }
        app.container.refreshController.setDemand(this, RefreshDemand.INTERACTIVE)
        scheduleIdleDrop()
    }

    override fun onPause() {
        super.onPause()
        cancelIdleDrop()
        val app = application as? LumiApplication ?: return
        app.container.refreshController.setDemand(this, RefreshDemand.IDLE)
        app.container.refreshController.stopMonitoring()
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        val app = application as? LumiApplication
        if (app != null && ev != null) {
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    cancelIdleDrop()
                    app.container.refreshController.setDemand(this, RefreshDemand.HIGH_MOTION)
                }
                MotionEvent.ACTION_MOVE -> {
                    if (idleDropScheduled) cancelIdleDrop()
                    app.container.refreshController.setDemand(this, RefreshDemand.HIGH_MOTION)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    scheduleIdleDrop()
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun cancelIdleDrop() {
        if (idleDropScheduled) {
            idleHandler.removeCallbacks(enterIdleRunnable)
            idleDropScheduled = false
        }
    }

    private fun scheduleIdleDrop() {
        idleHandler.removeCallbacks(enterIdleRunnable)
        idleDropScheduled = true
        idleHandler.postDelayed(enterIdleRunnable, IDLE_REFRESH_DELAY_MS)
    }

    private fun extractTargetAddress(intent: Intent?): String? {
        if (intent == null) return null
        intent.getStringExtra(NotificationHelper.EXTRA_OPEN_ADDRESS)?.takeIf { it.isNotBlank() }?.let {
            return it
        }
        val scheme = intent.data?.scheme?.lowercase()
        if (scheme == "sms" || scheme == "smsto" || scheme == "mms" || scheme == "mmsto") {
            return intent.data?.schemeSpecificPart?.substringBefore('?')?.trim()?.takeIf { it.isNotBlank() }
        }
        return null
    }

    companion object {
        private const val IDLE_REFRESH_DELAY_MS = 2200L
    }
}

@Composable
fun LumiAppRoot(
    viewModel: LumiViewModel,
    initialDeepLinkAddress: String? = null,
    onDeepLinkConsumed: () -> Unit = {}
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val conversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val showDefaultPrompt by viewModel.showDefaultSmsPrompt.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val unreadInboxCount = remember(conversations) {
        conversations.sumOf { conv ->
            if (!conv.isBlocked && !conv.isArchived && !conv.isSpam && conv.hasIncomingMessage &&
                MessageCategoryClassifier.isServiceInboxConversation(conv)
            ) {
                conv.unreadCount
            } else {
                0
            }
        }
    }
    val unreadChatsCount = remember(conversations) {
        conversations.sumOf { conv ->
            if (!conv.isBlocked && !conv.isArchived && !conv.isSpam && conv.hasIncomingMessage &&
                !MessageCategoryClassifier.isServiceInboxConversation(conv)
            ) {
                conv.unreadCount
            } else {
                0
            }
        }
    }

    val selectedTab = remember(currentRoute) {
        AppTab.entries.firstOrNull { it.route == currentRoute } ?: AppTab.INBOX
    }

    val showDock = remember(currentRoute) {
        currentRoute == Routes.INBOX ||
            currentRoute == Routes.CHATS ||
            currentRoute == Routes.CONTACTS ||
            currentRoute == Routes.SETTINGS
    }

    // Official Android RoleManager.ROLE_SMS launcher
    val defaultSmsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemState(promptIfFirstLaunch = false)
        viewModel.dismissDefaultSmsPrompt(declined = !viewModel.permissions.value.isDefaultSmsApp)
    }

    // Separate runtime permissions launcher (requested cleanly when user acts)
    val smsPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshSystemState(promptIfFirstLaunch = false)
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshSystemState(promptIfFirstLaunch = false)
    }

    val requestCoreSmsPermissions: () -> Unit = {
        val list = buildList {
            add(Manifest.permission.READ_SMS)
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.SEND_SMS)
            add(Manifest.permission.READ_CONTACTS)
            add(Manifest.permission.READ_PHONE_STATE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        smsPermissionsLauncher.launch(list.toTypedArray())
    }

    // Refresh permissions & SMS provider whenever returning to foreground
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemState(promptIfFirstLaunch = false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Snackbar feedback stream
    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Deep link handling (notification tap or sms:/smsto: intent)
    LaunchedEffect(initialDeepLinkAddress) {
        if (!initialDeepLinkAddress.isNullOrBlank()) {
            navController.navigate(Routes.conversation(initialDeepLinkAddress)) {
                launchSingleTop = true
            }
            onDeepLinkConsumed()
        }
    }

    LiquidBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.INBOX,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Routes.INBOX) {
                    InboxScreen(
                        viewModel = viewModel,
                        onOpenConversation = { addr -> navController.navigate(Routes.conversation(addr)) },
                        onComposeNew = { navController.navigate(Routes.composeWithRecipient()) },
                        onOpenSpamFolder = { navController.navigate(Routes.SPAM_FOLDER) },
                        onOpenPrivacy = { navController.navigate(Routes.BACKUP_RESTORE) },
                        onRequestPermissions = requestCoreSmsPermissions
                    )
                }

                composable(Routes.CHATS) {
                    ChatsScreen(
                        viewModel = viewModel,
                        onOpenConversation = { addr -> navController.navigate(Routes.conversation(addr)) },
                        onOpenArchived = { navController.navigate(Routes.ARCHIVED) }
                    )
                }

                composable(Routes.CONTACTS) {
                    ContactsScreen(
                        viewModel = viewModel,
                        onOpenConversation = { addr -> navController.navigate(Routes.conversation(addr)) },
                        onRequestContactsPermission = {
                            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                        }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onOpenSpamFolder = { navController.navigate(Routes.SPAM_FOLDER) },
                        onOpenBlockedNumbers = { navController.navigate(Routes.BLOCKED_NUMBERS) },
                        onOpenScheduled = { navController.navigate(Routes.SCHEDULED_MESSAGES) },
                        onOpenBackupRestore = { navController.navigate(Routes.BACKUP_RESTORE) },
                        onOpenRecentlyDeleted = { navController.navigate(Routes.RECENTLY_DELETED) },
                        onOpenArchived = { navController.navigate(Routes.ARCHIVED) },
                        onOpenAbout = { navController.navigate(Routes.ABOUT) }
                    )
                }

                composable(
                    route = Routes.CONVERSATION,
                    arguments = listOf(navArgument("address") { type = NavType.StringType })
                ) { entry ->
                    val encoded = entry.arguments?.getString("address").orEmpty()
                    val decoded = Uri.decode(encoded)
                    ConversationScreen(
                        address = decoded,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Routes.COMPOSE_PATTERN,
                    arguments = listOf(
                        navArgument("recipient") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { entry ->
                    val recipient = entry.arguments?.getString("recipient")?.let { Uri.decode(it) }
                    NewMessageScreen(
                        initialRecipient = recipient,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenConversation = { addr ->
                            navController.popBackStack()
                            navController.navigate(Routes.conversation(addr))
                        }
                    )
                }

                composable(Routes.SPAM_FOLDER) {
                    SpamFolderScreen(
                        viewModel = viewModel,
                        onOpenConversation = { addr -> navController.navigate(Routes.conversation(addr)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.BLOCKED_NUMBERS) {
                    BlockedNumbersScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.SCHEDULED_MESSAGES) {
                    ScheduledMessagesScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.BACKUP_RESTORE) {
                    BackupRestoreScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.RECENTLY_DELETED) {
                    RecentlyDeletedScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ARCHIVED) {
                    ArchivedMessagesScreen(
                        viewModel = viewModel,
                        onOpenConversation = { addr -> navController.navigate(Routes.conversation(addr)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ABOUT) {
                    AboutLumiScreen(onBack = { navController.popBackStack() })
                }
            }

            // Floating 4-tab Liquid Glass Bottom Dock (preserving tab back stack state!)
            AnimatedVisibility(
                visible = showDock,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                FloatingLiquidDock(
                    selectedTab = selectedTab,
                    unreadInboxCount = unreadInboxCount,
                    unreadChatsCount = unreadChatsCount,
                    onSelectTab = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (showDock) 92.dp else 16.dp, start = 16.dp, end = 16.dp)
            )
        }
    }

    if (showDefaultPrompt) {
        DefaultSmsPromptDialog(
            onConfirm = {
                val intent = viewModel.createDefaultSmsRoleIntent()
                if (intent != null) {
                    runCatching {
                        defaultSmsLauncher.launch(intent)
                    }.onFailure {
                        viewModel.dismissDefaultSmsPrompt(declined = true)
                        viewModel.emitMessage("Default SMS role dialog is unavailable on this device.")
                    }
                } else {
                    viewModel.dismissDefaultSmsPrompt(declined = true)
                    viewModel.emitMessage("Default SMS role is not available on this device.")
                }
            },
            onDismiss = {
                viewModel.dismissDefaultSmsPrompt(declined = true)
            }
        )
    }
}
