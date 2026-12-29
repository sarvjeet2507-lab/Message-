package com.example.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mood
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.AttachmentMeta
import com.example.core.ChatShareHelper
import com.example.core.FormatUtils
import com.example.core.PhoneNumberUtils
import com.example.core.PhoneOriginLookup
import com.example.data.model.AppWallpaper
import com.example.data.model.ContactProfile
import com.example.data.model.DarkModeLevel
import com.example.data.model.MessageStatus
import com.example.data.model.SmsMessage
import com.example.sms.VoiceAudioPlayer
import com.example.sms.VoiceAudioRecorder
import com.example.sms.createTempCameraPhotoUri
import com.example.sms.formatDurationSeconds
import com.example.ui.components.ChatAttachmentSheet
import com.example.ui.components.ChatWallpaperPickerDialog
import com.example.ui.components.ContactAvatar
import com.example.ui.components.ContactProfileGlassDialog
import com.example.ui.components.DefaultSmsBanner
import com.example.ui.components.EmojiPickerPanel
import com.example.ui.components.FrostedActionItem
import com.example.ui.components.FrostedConfirmDialog
import com.example.ui.components.FrostedGlassActionMenuDialog
import com.example.ui.components.FrostedMultiSelectBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassScheduleMessageDialog
import com.example.ui.components.GlassSearchBar
import com.example.ui.components.ShareContactPickerSheet
import com.example.ui.components.WallpaperArtwork
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ConversationScreen(
    address: String,
    viewModel: LumiViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val threadKey = remember(address) { PhoneNumberUtils.normalizeKey(address) }
    val messages by remember(address) { viewModel.observeThread(address) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val conversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val simCards by viewModel.simCards.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current
    val coroutineScope = rememberCoroutineScope()

    val conversation = remember(conversations, threadKey) {
        conversations.firstOrNull { it.threadKey == threadKey }
    }
    val displayName = remember(conversation, address) {
        conversation?.displayName ?: viewModel.resolveDisplayName(address)
    }

    var composerText by rememberSaveable(address) { mutableStateOf("") }
    var searchVisible by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showDetailsSheet by remember { mutableStateOf(false) }
    var showProfileMenu by remember { mutableStateOf(false) }
    var showChatWallpaperPicker by remember { mutableStateOf(false) }
    var loadedProfile by remember(address) { mutableStateOf<ContactProfile?>(null) }
    var isLoadingProfile by remember(address) { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showShareContactSheet by remember { mutableStateOf(false) }
    var isFetchingLocation by remember { mutableStateOf(false) }
    var showEmojiPicker by rememberSaveable { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var messageActionTarget by remember { mutableStateOf<SmsMessage?>(null) }
    var selectedMessageKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingBulkDeleteKeys by remember { mutableStateOf<List<String>?>(null) }
    var showDeleteConversationConfirm by remember { mutableStateOf(false) }
    var pendingMediaMeta by remember { mutableStateOf<AttachmentMeta?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var selectedSimId by remember(settings.preferredSimId) {
        mutableIntStateOf(settings.preferredSimId)
    }
    val isSelectionMode = selectedMessageKeys.isNotEmpty()
    BackHandler(enabled = isSelectionMode) {
        selectedMessageKeys = emptySet()
    }

    val customChatWallpaperId = settings.chatWallpapers[threadKey]
    val customChatWallpaper = remember(customChatWallpaperId) {
        customChatWallpaperId?.let { AppWallpaper.fromId(it) }?.takeIf { it != AppWallpaper.DEFAULT }
    }

    // Voice recording & playback state
    val audioRecorder = remember(context) { VoiceAudioRecorder(context) }
    val audioPlayer = remember(context) { VoiceAudioPlayer(context) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingDurationMs by remember { mutableLongStateOf(0L) }
    var playingMessageKey by remember { mutableStateOf<String?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    var playbackDurationMs by remember { mutableIntStateOf(1) }

    val listState = rememberLazyListState()

    DisposableEffect(Unit) {
        onDispose {
            audioRecorder.stopAndDiscard()
            audioPlayer.stop()
        }
    }

    // Live recording timer (500ms cadence cuts CPU/recomposition overhead cleanly)
    LaunchedEffect(isRecording) {
        recordingDurationMs = 0L
        while (isRecording) {
            delay(500L)
            recordingDurationMs += 500L
        }
    }

    // Live playback progress
    LaunchedEffect(playingMessageKey) {
        while (playingMessageKey != null && audioPlayer.isPlaying()) {
            val pos = audioPlayer.currentPositionMs()
            playbackProgress = (pos.toFloat() / playbackDurationMs.coerceAtLeast(1)).coerceIn(0f, 1f)
            delay(150L)
        }
    }

    val attachSelectedUri: (Uri) -> Unit = { uri ->
        pendingMediaMeta = ChatShareHelper.resolveAttachmentMeta(context, uri)
    }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) attachSelectedUri(uri)
    }

    val allMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            attachSelectedUri(uri)
        }
    }

    val systemContactPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        val picked = ChatShareHelper.readPickedContact(context, uri)
        if (picked != null) {
            val formatted = ChatShareHelper.formatContactShareText(picked.first, picked.second)
            composerText = if (composerText.isBlank()) formatted else "$composerText\n$formatted"
            viewModel.emitMessage("Contact added to message.")
        } else {
            viewModel.emitMessage("Could not read selected contact.")
        }
    }

    val fetchAndInsertLocation: () -> Unit = {
        if (!isFetchingLocation) {
            isFetchingLocation = true
            coroutineScope.launch {
                val locResult = ChatShareHelper.fetchCurrentLocation(context)
                isFetchingLocation = false
                locResult.onSuccess { loc ->
                    val shareText = ChatShareHelper.formatLocationShareText(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        accuracyMeters = if (loc.hasAccuracy()) loc.accuracy else null
                    )
                    composerText = if (composerText.isBlank()) shareText else "$composerText\n$shareText"
                    viewModel.emitMessage("Location added to message.")
                }.onFailure { err ->
                    viewModel.emitMessage(err.message ?: "Unable to fetch location.")
                }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grantedMap ->
        val granted = grantedMap[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grantedMap[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchAndInsertLocation()
        } else {
            viewModel.emitMessage("Location permission denied. Enable it in Settings to share your location.")
        }
    }

    val onShareLocationTap: () -> Unit = {
        if (ChatShareHelper.hasLocationPermission(context)) {
            fetchAndInsertLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    val cameraCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let { attachSelectedUri(it) }
        }
        pendingCameraUri = null
    }

    val launchCamera: () -> Unit = {
        runCatching {
            val photoUri = createTempCameraPhotoUri(context)
            pendingCameraUri = photoUri
            cameraCaptureLauncher.launch(photoUri)
        }.onFailure {
            viewModel.emitMessage("Camera is unavailable on this device.")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else viewModel.emitMessage("Camera permission denied. Enable it in Settings to take photos.")
    }

    val startRecordingAction: () -> Unit = {
        audioPlayer.stop()
        playingMessageKey = null
        audioRecorder.startRecording()
            .onSuccess {
                isRecording = true
                showEmojiPicker = false
            }
            .onFailure {
                isRecording = false
                viewModel.emitMessage("Unable to access microphone on this device.")
            }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecordingAction()
        else viewModel.emitMessage("Microphone permission denied. Enable it in Settings to record voice audio.")
    }

    val onCameraTap: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) launchCamera() else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val onMicTap: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) startRecordingAction() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    val onSendRecordedVoice: () -> Unit = {
        isRecording = false
        audioRecorder.stopAndSave()
            .onSuccess { (audioUri, durationMs) ->
                viewModel.saveVoiceAudioMessage(
                    recipient = address,
                    mediaUri = audioUri,
                    durationMillis = durationMs,
                    subscriptionId = selectedSimId
                )
                // Also offer real system MMS audio handoff when supported
                val handoff = Intent(Intent.ACTION_SEND).apply {
                    type = "audio/mp4"
                    putExtra(Intent.EXTRA_STREAM, audioUri)
                    putExtra("address", address)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                if (handoff.resolveActivity(context.packageManager) != null) {
                    viewModel.emitMessage("Voice note saved in chat. Carrier MMS sharing ready.")
                } else {
                    viewModel.emitMessage("Voice note saved locally in chat.")
                }
            }
            .onFailure {
                viewModel.emitMessage("Recording was too short or failed to save.")
            }
    }

    val visibleMessages = remember(messages, searchQuery) {
        if (searchQuery.isBlank()) messages
        else messages.filter { it.body.contains(searchQuery, ignoreCase = true) }
    }

    LaunchedEffect(address) {
        viewModel.markThreadRead(address)
    }

    LaunchedEffect(showDetailsSheet, address) {
        if (showDetailsSheet) {
            isLoadingProfile = true
            loadedProfile = viewModel.loadContactProfile(address)
            isLoadingProfile = false
        }
    }

    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty() && searchQuery.isBlank()) {
            listState.animateScrollToItem(visibleMessages.lastIndex)
        }
    }

    Box(modifier = Modifier.fillMaxSize().clip(androidx.compose.ui.graphics.RectangleShape)) {
        if (customChatWallpaper != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 0.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                WallpaperArtwork(
                    wallpaper = customChatWallpaper,
                    isThumbnail = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(
                        if (glass.isDark) {
                            when (glass.darkLevel) {
                                DarkModeLevel.LOW -> Brush.verticalGradient(
                                    listOf(Color(0x1C000000), Color(0x0D000000), Color(0x20000000))
                                )
                                DarkModeLevel.MEDIUM -> Brush.verticalGradient(
                                    listOf(Color(0x33000000), Color(0x1C000000), Color(0x36000000))
                                )
                                DarkModeLevel.HIGH -> Brush.verticalGradient(
                                    listOf(Color(0x4D000000), Color(0x33000000), Color(0x52000000))
                                )
                            }
                        } else {
                            Brush.verticalGradient(
                                listOf(Color(0x18FFFFFF), Color(0x08FFFFFF), Color(0x1CFFFFFF))
                            )
                        }
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
        ) {
            // Frosted Top App Bar (or multi-select bar when messages are selected)
            if (isSelectionMode) {
                FrostedMultiSelectBar(
                    selectedCount = selectedMessageKeys.size,
                    totalCount = visibleMessages.size,
                    onSelectAllToggle = {
                        selectedMessageKeys = if (selectedMessageKeys.size >= visibleMessages.size) {
                            emptySet()
                        } else {
                            visibleMessages.map { it.dedupKey }.toSet()
                        }
                    },
                    onDeleteSelected = {
                        pendingBulkDeleteKeys = selectedMessageKeys.toList()
                    },
                    onCancel = { selectedMessageKeys = emptySet() },
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    testTag = "conversation_multi_select_bar"
                )
            } else {
                GlassCard(
                    strong = true,
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    padding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("conversation_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showProfileMenu = true }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("conversation_profile_header")
                        ) {
                            ContactAvatar(
                                displayName = displayName,
                                photoUri = conversation?.photoUri,
                                size = 40.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val isUnknownHeader = displayName == address
                                val origin = remember(address, isUnknownHeader) {
                                    if (isUnknownHeader) PhoneOriginLookup.lookup(address, false) else null
                                }
                                Text(
                                    text = if (!isUnknownHeader) address else origin?.summaryLine ?: "Unknown sender • SMS",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.mutedInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = { searchVisible = !searchVisible },
                            modifier = Modifier.testTag("conversation_search_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search conversation",
                                tint = glass.mutedInk
                            )
                        }
                        IconButton(
                            onClick = { showChatWallpaperPicker = true },
                            modifier = Modifier.testTag("conversation_wallpaper_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Wallpaper,
                                contentDescription = "Change chat wallpaper",
                                tint = if (customChatWallpaper != null) MaterialTheme.colorScheme.primary else glass.mutedInk
                            )
                        }
                        IconButton(
                            onClick = { showProfileMenu = true },
                            modifier = Modifier.testTag("conversation_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Profile and chat options",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

        AnimatedVisibility(visible = searchVisible) {
            GlassSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search in this chat",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                testTag = "conversation_search_input"
            )
        }

        if (!permissions.isDefaultSmsApp) {
            DefaultSmsBanner(
                onSetDefault = { viewModel.openDefaultSmsPrompt() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (visibleMessages.isEmpty()) {
                item(key = "empty_thread") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isBlank()) {
                                "No messages in this thread yet."
                            } else {
                                "No messages match \"$searchQuery\"."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.mutedInk
                        )
                    }
                }
            } else {
                itemsIndexed(visibleMessages, key = { idx, m -> "${m.dedupKey}_$idx" }) { index, msg ->
                    val prev = visibleMessages.getOrNull(index - 1)
                    val showDateHeader = prev == null || !FormatUtils.isSameCalendarDay(prev.timestamp, msg.timestamp)
                    if (showDateHeader) {
                        DateSeparatorPill(FormatUtils.formatDateSeparator(msg.timestamp))
                    }
                    val isAudioPlaying = playingMessageKey == msg.dedupKey
                    val isSelected = selectedMessageKeys.contains(msg.dedupKey)
                    MessageBubble(
                        msg = msg,
                        isAudioPlaying = isAudioPlaying,
                        audioProgress = if (isAudioPlaying) playbackProgress else 0f,
                        isSelectionMode = isSelectionMode,
                        isSelected = isSelected,
                        onToggleSelect = {
                            selectedMessageKeys = if (isSelected) selectedMessageKeys - msg.dedupKey else selectedMessageKeys + msg.dedupKey
                        },
                        onToggleAudio = { uri ->
                            if (isAudioPlaying) {
                                audioPlayer.stop()
                                playingMessageKey = null
                                playbackProgress = 0f
                            } else {
                                playingMessageKey = msg.dedupKey
                                playbackProgress = 0f
                                audioPlayer.play(
                                    uriString = uri,
                                    onPreparedDuration = { dur -> playbackDurationMs = dur },
                                    onCompletion = {
                                        playingMessageKey = null
                                        playbackProgress = 0f
                                    },
                                    onError = {
                                        playingMessageKey = null
                                        playbackProgress = 0f
                                        viewModel.emitMessage("Unable to play audio clip.")
                                    }
                                )
                            }
                        },
                        onLongPress = {
                            if (isSelectionMode) {
                                selectedMessageKeys = if (isSelected) selectedMessageKeys - msg.dedupKey else selectedMessageKeys + msg.dedupKey
                            } else {
                                messageActionTarget = msg
                            }
                        }
                    )
                }
            }
        }

        // Live location fetching indicator
        AnimatedVisibility(visible = isFetchingLocation) {
            GlassCard(
                shape = RoundedCornerShape(16.dp),
                padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Getting your current location...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Attachment preview (Camera photo, Photo/Video Picker, or All Media/File SAF)
        AnimatedVisibility(visible = pendingMediaMeta != null) {
            pendingMediaMeta?.let { meta ->
                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    padding = PaddingValues(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (meta.isImage || meta.isVideo) {
                            AsyncImage(
                                model = meta.uri,
                                contentDescription = meta.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.InsertDriveFile,
                                    contentDescription = meta.displayName,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meta.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${meta.mimeType} • Ready to send via MMS/share",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.mutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { pendingMediaMeta = null }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove attachment",
                                tint = glass.mutedInk
                            )
                        }
                    }
                }
            }
        }

        // Composer dock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .let { if (!showEmojiPicker) it.navigationBarsPadding() else it }
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            if (simCards.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    simCards.forEach { sim ->
                        val active = selectedSimId == sim.subscriptionId ||
                            (selectedSimId == -1 && sim.slotIndex == 0)
                        AssistChip(
                            onClick = { selectedSimId = sim.subscriptionId },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.SimCard,
                                    contentDescription = null,
                                    tint = if (active) MaterialTheme.colorScheme.primary else glass.mutedInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "${sim.displayName} (${sim.carrierName})",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.testTag("sim_chip_${sim.slotIndex}")
                        )
                    }
                }
            }

            val isHighDark = glass.isHighDark
            val composerGlassFill = remember(glass.isDark, glass.darkLevel, glass.hasCustomWallpaper, glass.glassFillStrong, glass.glassFill) {
                when {
                    isHighDark -> Brush.verticalGradient(listOf(Color(0xFF0E0E12), Color(0xFF08080B)))
                    glass.isDark && !glass.hasCustomWallpaper -> Brush.verticalGradient(listOf(glass.glassFillStrong, glass.glassFill))
                    glass.isDark -> Brush.verticalGradient(listOf(Color(0x99121216), Color(0xBA06060A)))
                    else -> Brush.verticalGradient(listOf(Color(0xD2FFFFFF), Color(0xA6F2F7FF)))
                }
            }
            val composerGlassBorder = remember(glass.isDark, glass.darkLevel, glass.hasCustomWallpaper, glass.borderTop, glass.borderBottom) {
                Brush.linearGradient(
                    when {
                        isHighDark -> listOf(Color(0xFF2E2E35), Color(0xFF1C1C22), Color(0xFF2E2E35))
                        glass.isDark -> listOf(glass.borderTop, glass.borderBottom, glass.borderTop)
                        else -> listOf(Color.White, Color(0xB3A5C0DF), Color.White)
                    }
                )
            }
            val composerPrimaryInk = if (glass.isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF0F1A2A)
            val composerMutedInk = if (glass.isDark) glass.mutedInk else Color(0xFF475971)
            val composerOrbFill = remember(glass.isDark, glass.darkLevel, glass.hasCustomWallpaper, glass.glassFillStrong) {
                when {
                    isHighDark -> Brush.verticalGradient(listOf(Color(0xFF1A1F2A), Color(0xFF10141B)))
                    glass.isDark -> Brush.verticalGradient(listOf(Color(0xFF252C3B), Color(0xFF171C26)))
                    else -> Brush.verticalGradient(listOf(Color(0xF5FFFFFF), Color(0xD0F0F6FF)))
                }
            }

            if (isRecording) {
                // Live Voice Recording Bar (soft white transparent glass)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (glass.isDark) 14.dp else 10.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = if (glass.isDark) Color(0x66000000) else Color(0x1F1D4E89),
                            spotColor = if (glass.isDark) Color.Transparent else Color(0x1A1D4E89)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(if (glass.isDark) glass.glassFill.copy(alpha = if (isHighDark) 1f else 0.65f) else Color(0x66FFFFFF))
                        .background(composerGlassFill)
                        .border(
                            width = 1.2.dp,
                            color = glass.danger.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("voice_recording_bar"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            isRecording = false
                            audioRecorder.stopAndDiscard()
                        },
                        modifier = Modifier.testTag("voice_cancel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Cancel recording",
                            tint = glass.danger
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(glass.danger)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Recording ${formatDurationSeconds(recordingDurationMs)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = composerPrimaryInk,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onSendRecordedVoice,
                        modifier = Modifier.testTag("voice_stop_send_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(composerOrbFill)
                                .border(
                                    1.1.dp,
                                    if (isHighDark) Color(0xFF33333B) else if (glass.isDark) glass.borderTop else Color.White.copy(alpha = 0.95f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "Stop and save voice message",
                                tint = glass.danger,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            } else {
                // Standard Composer: Camera | Attach | Emoji | Text | Schedule | Send / Mic
                // Soft white transparent glass bar spanning the full input-to-send interface
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (glass.isDark) 16.dp else 12.dp,
                            shape = RoundedCornerShape(30.dp),
                            ambientColor = if (glass.isDark) Color(0x66000000) else Color(0x221D4E89),
                            spotColor = if (glass.isDark) Color.Transparent else Color(0x1C1D4E89)
                        )
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (glass.isDark) glass.glassFill.copy(alpha = if (isHighDark) 1f else 0.65f) else Color(0x59FFFFFF))
                        .background(composerGlassFill)
                        .border(
                            width = 1.2.dp,
                            brush = composerGlassBorder,
                            shape = RoundedCornerShape(30.dp)
                        )
                        .padding(start = 2.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                        .testTag("conversation_composer_glass"),
                    verticalAlignment = Alignment.Bottom
                ) {
                    IconButton(
                        onClick = onCameraTap,
                        modifier = Modifier.testTag("conversation_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = "Open camera",
                            tint = composerMutedInk,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            showEmojiPicker = false
                            showAttachmentSheet = true
                        },
                        modifier = Modifier.testTag("conversation_attach_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AttachFile,
                            contentDescription = "Share media, contact, or location",
                            tint = if (showAttachmentSheet) MaterialTheme.colorScheme.primary else composerMutedInk,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = { showEmojiPicker = !showEmojiPicker },
                        modifier = Modifier.testTag("conversation_emoji_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mood,
                            contentDescription = "Open emoji picker",
                            tint = if (showEmojiPicker) MaterialTheme.colorScheme.primary else composerMutedInk,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 12.dp, horizontal = 2.dp)
                    ) {
                        if (composerText.isEmpty()) {
                            Text(
                                text = if (permissions.isDefaultSmsApp) "Message" else "Set as default",
                                style = MaterialTheme.typography.bodyLarge,
                                color = composerMutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = composerText,
                            onValueChange = { composerText = it },
                            maxLines = 5,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = composerPrimaryInk
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("conversation_message_input")
                        )
                    }

                    val hasContent = composerText.isNotBlank() || pendingMediaMeta != null
                    if (hasContent) {
                        val canSend = permissions.isDefaultSmsApp
                        val sendInteraction = remember { MutableInteractionSource() }
                        val openSchedule = {
                            if (composerText.isBlank()) {
                                viewModel.emitMessage("Enter a message to schedule.")
                            } else {
                                showEmojiPicker = false
                                showScheduleDialog = true
                            }
                        }

                        // Frosted Send orb — Schedule is hidden here and opens on long-press of Send
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .combinedClickable(
                                    enabled = canSend,
                                    role = Role.Button,
                                    interactionSource = sendInteraction,
                                    indication = ripple(bounded = false, radius = 24.dp),
                                    onClickLabel = "Send SMS",
                                    onLongClickLabel = "Schedule message",
                                    onClick = {
                                        val meta = pendingMediaMeta
                                        val media = meta?.uri
                                        if (media != null) {
                                            val caption = composerText.trim().ifBlank { meta.displayName }
                                            viewModel.saveOutgoingMmsMessage(
                                                recipient = address,
                                                mediaUri = media,
                                                caption = caption,
                                                subscriptionId = selectedSimId
                                            )
                                            val intent = viewModel.createMmsHandoffIntent(
                                                listOf(address),
                                                composerText.trim(),
                                                media
                                            )
                                            pendingMediaMeta = null
                                            composerText = ""
                                            runCatching {
                                                context.startActivity(Intent.createChooser(intent, "Send MMS attachment"))
                                            }.onFailure {
                                                viewModel.emitMessage("MMS saved in chat. Carrier handoff unavailable on this device.")
                                            }
                                        } else {
                                            val body = composerText.trim()
                                            viewModel.sendSms(address, body, selectedSimId) { res ->
                                                if (res.isSuccess) composerText = ""
                                            }
                                        }
                                    },
                                    onLongClick = openSchedule
                                )
                                .testTag("conversation_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (canSend) composerOrbFill
                                        else Brush.verticalGradient(
                                            if (glass.isDark) {
                                                listOf(Color(0xFF14171F), Color(0xFF0C0E14))
                                            } else {
                                                listOf(
                                                    Color.White.copy(alpha = 0.22f),
                                                    Color.White.copy(alpha = 0.14f)
                                                )
                                            }
                                        )
                                    )
                                    .border(
                                        width = 1.2.dp,
                                        color = when {
                                            isHighDark -> if (canSend) Color(0xFF283040) else Color(0xFF181C24)
                                            glass.isDark -> if (canSend) Color(0xFF3E485E) else Color(0xFF242A36)
                                            else -> Color.White.copy(alpha = if (canSend) 0.98f else 0.35f)
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send SMS, hold to schedule",
                                    tint = if (canSend) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        composerMutedInk.copy(alpha = 0.6f)
                                    },
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    } else {
                        // Microphone button styled as frosted glass orb
                        IconButton(
                            onClick = onMicTap,
                            modifier = Modifier.testTag("conversation_mic_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(composerOrbFill)
                                    .border(
                                        width = 1.2.dp,
                                        color = when {
                                            isHighDark -> Color(0xFF283040)
                                            glass.isDark -> Color(0xFF3E485E)
                                            else -> Color.White.copy(alpha = 0.96f)
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Record voice message",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Categorized Unicode Emoji Picker Panel (iPhone & Android compatible)
        AnimatedVisibility(visible = showEmojiPicker) {
            EmojiPickerPanel(
                onEmojiSelected = { emoji -> composerText += emoji },
                onBackspace = {
                    if (composerText.isNotEmpty()) {
                        val lastCodePointIdx = composerText.offsetByCodePoints(composerText.length, -1)
                        composerText = composerText.substring(0, lastCodePointIdx)
                    }
                },
                onClose = { showEmojiPicker = false },
                modifier = Modifier.navigationBarsPadding()
            )
        }
        }
    }

    if (showDetailsSheet) {
        val fallbackProfile = remember(displayName, address, conversation) {
            ContactProfile(
                contactId = null,
                displayName = displayName,
                primaryPhone = address,
                phoneNumbers = listOf("Number" to address),
                photoUri = conversation?.photoUri,
                isSavedContact = displayName != address
            )
        }
        val activeProfile = loadedProfile ?: fallbackProfile
        ContactProfileGlassDialog(
            profile = activeProfile,
            isLoading = isLoadingProfile,
            isPinned = conversation?.isPinned == true,
            isSpam = conversation?.isSpam == true,
            isBlocked = conversation?.isBlocked == true,
            onDismiss = { showDetailsSheet = false },
            onCall = { number ->
                showDetailsSheet = false
                viewModel.createDialIntent(number)?.let { intent ->
                    runCatching {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }.onFailure {
                        viewModel.emitMessage("No phone dialer available.")
                    }
                }
            },
            onEditContact = {
                val editIntent = viewModel.createEditContactIntent(activeProfile)
                runCatching {
                    editIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(editIntent)
                }.onFailure {
                    viewModel.emitMessage("No Contacts app available to edit this contact.")
                }
            },
            onShareContact = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "${activeProfile.displayName}\n${activeProfile.primaryPhone}")
                }
                runCatching {
                    context.startActivity(Intent.createChooser(shareIntent, "Share contact"))
                }.onFailure {
                    viewModel.emitMessage("Unable to share contact.")
                }
            },
            onCopyNumber = { textToCopy ->
                val cm = ContextCompat.getSystemService(context, ClipboardManager::class.java)
                cm?.setPrimaryClip(ClipData.newPlainText("Contact info", textToCopy))
                viewModel.emitMessage("Copied $textToCopy")
            },
            chatWallpaperLabel = customChatWallpaper?.title,
            onPickChatWallpaper = {
                showDetailsSheet = false
                showChatWallpaperPicker = true
            },
            onTogglePin = {
                viewModel.togglePin(threadKey)
            },
            onToggleSpam = {
                val currentlySpam = conversation?.isSpam == true
                viewModel.setSpam(threadKey, !currentlySpam)
                showDetailsSheet = false
            },
            onToggleBlock = {
                if (conversation?.isBlocked == true) {
                    viewModel.unblockNumber(threadKey)
                } else {
                    viewModel.blockNumber(address, displayName.takeIf { it != address })
                }
                showDetailsSheet = false
            },
            onDeleteConversation = {
                showDetailsSheet = false
                showDeleteConversationConfirm = true
            }
        )
    }

    if (showChatWallpaperPicker) {
        ChatWallpaperPickerDialog(
            chatName = displayName,
            currentWallpaperId = customChatWallpaperId,
            onSelectWallpaper = { selectedId ->
                viewModel.setChatWallpaper(threadKey, selectedId)
            },
            onDismiss = { showChatWallpaperPicker = false }
        )
    }

    if (showProfileMenu) {
        val isUnknown = displayName == address
        val origin = remember(address, isUnknown) {
            PhoneOriginLookup.lookup(address, !isUnknown)
        }
        val activeProfile = loadedProfile ?: ContactProfile(
            contactId = null,
            displayName = displayName,
            primaryPhone = address,
            phoneNumbers = listOf("Number" to address),
            photoUri = conversation?.photoUri,
            isSavedContact = !isUnknown
        )
        FrostedGlassActionMenuDialog(
            title = displayName,
            subtitle = "${origin.summaryLine} • ${origin.senderKind}",
            headerLeading = {
                ContactAvatar(displayName = displayName, photoUri = conversation?.photoUri, size = 40.dp)
            },
            items = listOf(
                FrostedActionItem(
                    id = "full_profile",
                    label = "Full Profile & Details",
                    subtitle = "Info, origin, phones & notes",
                    icon = Icons.Rounded.Person,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { showDetailsSheet = true }
                ),
                FrostedActionItem(
                    id = "edit_contact",
                    label = if (!isUnknown) "Edit Contact" else "Save to Contacts",
                    icon = Icons.Rounded.Edit,
                    tint = Color(0xFF8B5CF6),
                    onClick = {
                        val editIntent = viewModel.createEditContactIntent(activeProfile)
                        runCatching {
                            editIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(editIntent)
                        }.onFailure {
                            viewModel.emitMessage("No Contacts app available to edit this contact.")
                        }
                    }
                ),
                FrostedActionItem(
                    id = "call",
                    label = "Call",
                    subtitle = address,
                    icon = Icons.Rounded.Call,
                    tint = glass.success,
                    onClick = {
                        viewModel.createDialIntent(address)?.let { intent ->
                            runCatching {
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }.onFailure {
                                viewModel.emitMessage("No phone dialer available.")
                            }
                        }
                    }
                ),
                FrostedActionItem(
                    id = "copy",
                    label = "Copy Number",
                    icon = Icons.Rounded.ContentCopy,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        val cm = ContextCompat.getSystemService(context, ClipboardManager::class.java)
                        cm?.setPrimaryClip(ClipData.newPlainText("Phone number", address))
                        viewModel.emitMessage("Copied $address")
                    }
                ),
                FrostedActionItem(
                    id = "share",
                    label = "Share Contact",
                    icon = Icons.Rounded.Share,
                    tint = Color(0xFF06B6D4),
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "$displayName\n$address")
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, "Share contact"))
                        }.onFailure {
                            viewModel.emitMessage("Unable to share contact.")
                        }
                    }
                ),
                FrostedActionItem(
                    id = "wallpaper",
                    label = "Custom Chat Wallpaper",
                    subtitle = customChatWallpaper?.title ?: "App default",
                    icon = Icons.Rounded.Wallpaper,
                    tint = Color(0xFF0EA5E9),
                    onClick = { showChatWallpaperPicker = true }
                ),
                FrostedActionItem(
                    id = "pin",
                    label = if (conversation?.isPinned == true) "Unpin Conversation" else "Pin Conversation",
                    icon = Icons.Rounded.PushPin,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = { viewModel.togglePin(threadKey) }
                ),
                FrostedActionItem(
                    id = "select_messages",
                    label = "Select Messages",
                    subtitle = "Choose multiple messages to delete",
                    icon = Icons.Rounded.CheckBox,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        if (visibleMessages.isNotEmpty()) {
                            selectedMessageKeys = setOf(visibleMessages.last().dedupKey)
                        } else {
                            viewModel.emitMessage("No messages to select yet.")
                        }
                    }
                ),
                FrostedActionItem(
                    id = "spam",
                    label = if (conversation?.isSpam == true) "Mark as Not Spam" else "Mark as Spam",
                    icon = Icons.Rounded.WarningAmber,
                    tint = glass.warning,
                    onClick = { viewModel.setSpam(threadKey, conversation?.isSpam != true) }
                ),
                FrostedActionItem(
                    id = "block",
                    label = if (conversation?.isBlocked == true) "Unblock Number" else "Block Number",
                    icon = Icons.Rounded.Block,
                    tint = glass.danger,
                    isDestructive = true,
                    onClick = {
                        if (conversation?.isBlocked == true) viewModel.unblockNumber(threadKey)
                        else viewModel.blockNumber(address, displayName.takeIf { it != address })
                    }
                ),
                FrostedActionItem(
                    id = "delete_conv",
                    label = "Delete Conversation",
                    icon = Icons.Rounded.DeleteOutline,
                    tint = glass.danger,
                    isDestructive = true,
                    onClick = { showDeleteConversationConfirm = true }
                )
            ),
            onDismiss = { showProfileMenu = false },
            testTag = "conversation_profile_menu"
        )
    }

    messageActionTarget?.let { msg ->
        FrostedGlassActionMenuDialog(
            title = if (msg.isIncoming) displayName else "You",
            subtitle = msg.body,
            items = listOf(
                FrostedActionItem(
                    id = "copy_msg",
                    label = "Copy Text",
                    icon = Icons.Rounded.ContentCopy,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        val cm = ContextCompat.getSystemService(context, ClipboardManager::class.java)
                        cm?.setPrimaryClip(ClipData.newPlainText("Message", msg.body))
                        viewModel.emitMessage("Message copied.")
                    }
                ),
                FrostedActionItem(
                    id = "select_all_msg",
                    label = "Select All",
                    subtitle = "Select all ${visibleMessages.size} message(s)",
                    icon = Icons.Rounded.SelectAll,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { selectedMessageKeys = visibleMessages.map { it.dedupKey }.toSet() }
                ),
                FrostedActionItem(
                    id = "select_multiple",
                    label = "Select Multiple",
                    subtitle = "Choose multiple messages to delete",
                    icon = Icons.Rounded.CheckBox,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { selectedMessageKeys = setOf(msg.dedupKey) }
                ),
                FrostedActionItem(
                    id = "delete_msg",
                    label = "Delete",
                    subtitle = "Move to Recently Deleted (60 days)",
                    icon = Icons.Rounded.DeleteOutline,
                    tint = glass.danger,
                    isDestructive = true,
                    onClick = { pendingBulkDeleteKeys = listOf(msg.dedupKey) }
                )
            ),
            onDismiss = { messageActionTarget = null },
            testTag = "conversation_message_action_menu"
        )
    }

    pendingBulkDeleteKeys?.let { keys ->
        FrostedConfirmDialog(
            title = if (keys.size == 1) "Delete message?" else "Delete ${keys.size} messages?",
            message = "Selected messages will move to Recently Deleted and stay there for 60 days before permanent deletion.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteMessages(keys)
                pendingBulkDeleteKeys = null
                selectedMessageKeys = emptySet()
            },
            onDismiss = { pendingBulkDeleteKeys = null },
            testTag = "confirm_delete_message_dialog"
        )
    }

    if (showDeleteConversationConfirm) {
        FrostedConfirmDialog(
            title = "Delete conversation?",
            message = "All messages in this chat will move to Recently Deleted and stay there for 60 days before permanent deletion.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                showDeleteConversationConfirm = false
                viewModel.deleteConversation(threadKey)
                onBack()
            },
            onDismiss = { showDeleteConversationConfirm = false },
            testTag = "confirm_delete_conversation_dialog"
        )
    }

    if (showAttachmentSheet) {
        ChatAttachmentSheet(
            onDismiss = { showAttachmentSheet = false },
            onPickPhoto = {
                mediaPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onPickVideo = {
                mediaPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            },
            onPickAllMedia = {
                allMediaPicker.launch(arrayOf("image/*", "video/*", "audio/*", "application/pdf", "*/*"))
            },
            onOpenCamera = onCameraTap,
            onShareContact = { showShareContactSheet = true },
            onShareLocation = onShareLocationTap
        )
    }

    if (showShareContactSheet) {
        ShareContactPickerSheet(
            contacts = contacts,
            onSelectContact = { contact ->
                val formatted = ChatShareHelper.formatContactShareText(contact)
                composerText = if (composerText.isBlank()) formatted else "$composerText\n$formatted"
                viewModel.emitMessage("Contact added to message.")
            },
            onOpenSystemPicker = {
                val pickIntent = Intent(
                    Intent.ACTION_PICK,
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI
                )
                runCatching {
                    systemContactPicker.launch(pickIntent)
                }.onFailure {
                    viewModel.emitMessage("Phonebook picker is unavailable on this device.")
                }
            },
            onDismiss = { showShareContactSheet = false }
        )
    }

    if (showScheduleDialog) {
        GlassScheduleMessageDialog(
            recipientLabel = displayName,
            messagePreview = composerText.trim(),
            onDismiss = { showScheduleDialog = false },
            onConfirm = { scheduledAtMillis, requireConfirmation ->
                val body = composerText.trim()
                if (body.isBlank()) {
                    viewModel.emitMessage("Enter a message to schedule.")
                    return@GlassScheduleMessageDialog
                }
                viewModel.scheduleSms(
                    recipient = address,
                    body = body,
                    scheduledAtMillis = scheduledAtMillis,
                    subscriptionId = selectedSimId,
                    requireConfirmation = requireConfirmation
                ) { res ->
                    if (res.isSuccess) {
                        composerText = ""
                        showScheduleDialog = false
                    }
                }
            }
        )
    }
}

@Composable
private fun DateSeparatorPill(label: String) {
    val glass = LocalLumiGlass.current
    val isHighDark = glass.isHighDark
    val pillShape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.mutedInk,
            modifier = Modifier
                .clip(pillShape)
                .background(
                    when {
                        isHighDark -> Color(0xFF0F0F13)
                        glass.isDark -> glass.glassFillStrong.copy(alpha = 0.86f)
                        else -> Color(0xBAFFFFFF)
                    }
                )
                .border(
                    width = 0.9.dp,
                    color = if (isHighDark) Color(0xFF282830) else glass.borderTop.copy(alpha = 0.78f),
                    shape = pillShape
                )
                .padding(horizontal = 13.dp, vertical = 5.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubble(
    msg: SmsMessage,
    isAudioPlaying: Boolean,
    audioProgress: Float,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onToggleAudio: (String) -> Unit,
    onLongPress: () -> Unit
) {
    val glass = LocalLumiGlass.current
    val isHighDark = glass.isHighDark
    val isOutgoing = !msg.isIncoming
    val isAudioMessage = !msg.mediaUri.isNullOrBlank() && (
        msg.body.startsWith("Voice message", ignoreCase = true) ||
            msg.mediaUri.endsWith(".m4a", ignoreCase = true) ||
            msg.mediaUri.endsWith(".mp3", ignoreCase = true) ||
            msg.mediaUri.endsWith(".amr", ignoreCase = true) ||
            msg.mediaUri.endsWith(".ogg", ignoreCase = true)
        )

    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isOutgoing) 20.dp else 6.dp,
        bottomEnd = if (isOutgoing) 6.dp else 20.dp
    )

    val bubbleBrush = remember(isOutgoing, glass.isDark, glass.darkLevel, glass.hasCustomWallpaper, glass.outgoingBubble, glass.incomingBubble) {
        when {
            isOutgoing && isHighDark -> Brush.verticalGradient(
                listOf(Color(0xFF1A2230), Color(0xFF121822))
            )
            !isOutgoing && isHighDark -> Brush.verticalGradient(
                listOf(Color(0xFF0F1218), Color(0xFF090B0F))
            )
            isOutgoing && glass.isDark -> Brush.verticalGradient(
                listOf(Color(0xD91E2B42), Color(0xE0141D2E))
            )
            !isOutgoing && glass.isDark -> Brush.verticalGradient(
                listOf(Color(0xCC141821), Color(0xD60D1017))
            )
            isOutgoing -> Brush.verticalGradient(
                listOf(Color(0xE02575F2), Color(0xC21D6CE5))
            )
            else -> Brush.verticalGradient(
                listOf(Color(0xCCFFFFFF), Color(0xA6EEF5FF))
            )
        }
    }

    val bubbleBorderBrush = remember(isOutgoing, isSelected, glass.isDark, glass.darkLevel, glass.borderTop, glass.borderBottom) {
        Brush.linearGradient(
            when {
                isSelected -> listOf(Color(0xFF60A5FA), Color(0xFF3B82F6))
                isHighDark && isOutgoing -> listOf(Color(0xFF283447), Color(0xFF1B2330))
                isHighDark -> listOf(Color(0xFF1E2430), Color(0xFF14171F))
                isOutgoing && glass.isDark -> listOf(Color(0xFF374C6D), Color(0xFF25344B))
                isOutgoing -> listOf(Color(0x88FFFFFF), Color(0x3D93C5FD))
                glass.isDark -> listOf(Color(0xFF2E3545), Color(0xFF1E232E))
                else -> listOf(Color.White, glass.borderBottom)
            }
        )
    }

    val topSheenBrush = remember(isOutgoing, isHighDark, glass.isDark) {
        val sheenColor = when {
            isHighDark || glass.isDark -> Color.Transparent
            isOutgoing -> Color.White.copy(alpha = 0.24f)
            else -> Color.White.copy(alpha = 0.58f)
        }
        Brush.verticalGradient(listOf(sheenColor, Color.Transparent))
    }

    val outgoingInk = if (glass.isDark) MaterialTheme.colorScheme.onSurface else Color.White
    val outgoingMutedInk = if (glass.isDark) glass.mutedInk else Color.White.copy(alpha = 0.85f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (isSelectionMode) it.clickable { onToggleSelect() } else it },
        horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelectionMode && !isOutgoing) {
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(
                        1.5.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else glass.mutedInk,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = if (glass.isDark) Color(0xFF0A0D12) else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(bubbleShape)
                    .background(bubbleBrush)
                    .border(
                        width = if (isSelected) 1.6.dp else 1.0.dp,
                        brush = bubbleBorderBrush,
                        shape = bubbleShape
                    )
                    .combinedClickable(
                        onClick = { if (isSelectionMode) onToggleSelect() },
                        onLongClick = onLongPress
                    )
            ) {
                if (!isHighDark && !glass.isDark) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(topSheenBrush)
                    )
                }
                Box(modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                    if (isAudioMessage) {
                        val audioUri = msg.mediaUri
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.widthIn(min = 190.dp, max = 250.dp)
                        ) {
                            IconButton(
                                onClick = { onToggleAudio(audioUri) },
                                modifier = Modifier.testTag("audio_play_toggle")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isOutgoing && !glass.isDark) Color.White.copy(alpha = 0.22f)
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isAudioPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isAudioPlaying) "Pause voice message" else "Play voice message",
                                        tint = if (isOutgoing && !glass.isDark) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = if (isOutgoing) outgoingMutedInk else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = msg.body,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isOutgoing) outgoingInk else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { audioProgress },
                                    color = if (isOutgoing && !glass.isDark) Color.White else MaterialTheme.colorScheme.primary,
                                    trackColor = if (isOutgoing && !glass.isDark) Color.White.copy(alpha = 0.30f) else glass.borderBottom,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                )
                            }
                        }
                    } else {
                        Column {
                            if (!msg.mediaUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = msg.mediaUri,
                                    contentDescription = "MMS media",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .padding(bottom = 6.dp)
                                )
                            }
                            LinkifiedMessageText(
                                text = msg.body,
                                textColor = if (isOutgoing) outgoingInk else MaterialTheme.colorScheme.onSurface,
                                linkColor = if (isOutgoing && !glass.isDark) Color(0xFFE0F2FE) else Color(0xFF38BDF8),
                                isSelectionMode = isSelectionMode,
                                onToggleSelect = onToggleSelect,
                                onLongPress = onLongPress,
                                onOpenLinkError = {
                                    // Handled gracefully inside helper
                                }
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = FormatUtils.formatMessageTime(msg.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.mutedInk
                )
                if (isOutgoing) {
                    val (icon, tint, desc) = when (msg.status) {
                        MessageStatus.DELIVERED -> Triple(Icons.Rounded.DoneAll, glass.success, "Delivered")
                        MessageStatus.SENT -> Triple(Icons.Rounded.Check, glass.mutedInk, "Sent")
                        MessageStatus.PENDING -> Triple(Icons.Rounded.Schedule, glass.warning, "Pending")
                        MessageStatus.FAILED -> Triple(Icons.Rounded.ErrorOutline, glass.danger, "Failed")
                        MessageStatus.RECEIVED -> Triple(Icons.Rounded.Check, glass.mutedInk, "Received")
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = desc,
                        tint = tint,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        if (isSelectionMode && isOutgoing) {
            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(
                        1.5.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else glass.mutedInk,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = if (glass.isDark) Color(0xFF0A0D12) else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

private val CHAT_LINK_REGEX = Regex(
    """(?:https?://|www\.)[^\s<>"{}|\\^`\[\]]+""",
    RegexOption.IGNORE_CASE
)

@Composable
private fun LinkifiedMessageText(
    text: String,
    textColor: Color,
    linkColor: Color,
    isSelectionMode: Boolean,
    onToggleSelect: () -> Unit,
    onLongPress: () -> Unit,
    onOpenLinkError: () -> Unit = {}
) {
    val context = LocalContext.current
    val annotated = remember(text, linkColor) {
        buildAnnotatedString {
            append(text)
            CHAT_LINK_REGEX.findAll(text).forEach { match ->
                val raw = match.value.trimEnd('.', ',', ';', ')', ']', '!', '?')
                if (raw.isNotEmpty()) {
                    val start = match.range.first
                    val end = start + raw.length
                    val normalizedUrl = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) {
                        raw
                    } else {
                        "https://$raw"
                    }
                    addStyle(
                        style = SpanStyle(
                            color = linkColor,
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.Medium
                        ),
                        start = start,
                        end = end
                    )
                    addStringAnnotation(
                        tag = "URL",
                        annotation = normalizedUrl,
                        start = start,
                        end = end
                    )
                }
            }
        }
    }

    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val hasLinks = remember(annotated) {
        annotated.getStringAnnotations(tag = "URL", start = 0, end = annotated.length).isNotEmpty()
    }

    if (!hasLinks) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor
        )
    } else {
        Text(
            text = annotated,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            onTextLayout = { layoutResult = it },
            modifier = Modifier.pointerInput(annotated, isSelectionMode) {
                detectTapGestures(
                    onLongPress = { onLongPress() },
                    onTap = { pos ->
                        if (isSelectionMode) {
                            onToggleSelect()
                            return@detectTapGestures
                        }
                        val layout = layoutResult ?: return@detectTapGestures
                        val offset = layout.getOffsetForPosition(pos)
                        val hit = annotated.getStringAnnotations(tag = "URL", start = offset, end = offset).firstOrNull()
                        if (hit != null) {
                            val parsed = Uri.parse(hit.item)
                            val scheme = parsed.scheme?.lowercase()
                            if (scheme == "http" || scheme == "https") {
                                val browserIntent = Intent(Intent.ACTION_VIEW, parsed).apply {
                                    addCategory(Intent.CATEGORY_BROWSABLE)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                try {
                                    context.startActivity(browserIntent)
                                } catch (_: ActivityNotFoundException) {
                                    onOpenLinkError()
                                } catch (_: SecurityException) {
                                    onOpenLinkError()
                                }
                            }
                        }
                    }
                )
            }
        )
    }
}

