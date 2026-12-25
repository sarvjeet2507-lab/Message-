package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.PhoneNumberUtils
import com.example.data.local.BlockedNumberEntity
import com.example.data.local.CachedMessageEntity
import com.example.data.local.ConversationMetaEntity
import com.example.data.local.LumiDatabase
import com.example.data.local.ScheduledSmsEntity
import com.example.data.model.AppTab
import com.example.data.model.ThemeMode
import com.example.ui.components.DefaultSmsPromptDialog
import com.example.ui.components.FloatingLiquidDock
import com.example.ui.theme.LumiTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LumiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: LumiDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, LumiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `manifest enforces local-only privacy without INTERNET permission`() {
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val perms = pkgInfo.requestedPermissions.orEmpty().toSet()
        assertFalse("LUMI must not request INTERNET permission", "android.permission.INTERNET" in perms)
        assertTrue("android.permission.READ_SMS" in perms)
        assertTrue("android.permission.SEND_SMS" in perms)
        assertTrue("android.permission.READ_CONTACTS" in perms)
    }

    @Test
    fun `app name matches Messages`() {
        assertEquals("Messages", context.getString(R.string.app_name))
    }

    @Test
    fun `database prevents duplicate message inserts and preserves history`() = runTest {
        val dao = db.lumiDao()
        val dedup = PhoneNumberUtils.buildMessageDedupKey("9876543210", "Hey!", 50_000L, true)
        val m1 = CachedMessageEntity(
            dedupKey = dedup,
            threadKey = "9876543210",
            address = "+91 9876543210",
            body = "Hey!",
            timestamp = 50_000L,
            isIncoming = true,
            isRead = false,
            status = "RECEIVED"
        )
        val firstIds = dao.insertMessagesIgnoreDuplicates(listOf(m1))
        val secondIds = dao.insertMessagesIgnoreDuplicates(listOf(m1))

        assertTrue(firstIds.single() != -1L)
        assertEquals(-1L, secondIds.single())
        assertEquals(1, dao.getAllMessagesOnce().size)
    }

    @Test
    fun `database supports pin spam block and scheduled SMS operations`() = runTest {
        val dao = db.lumiDao()
        dao.upsertConversationMeta(
            ConversationMetaEntity(threadKey = "9998887776", isPinned = true, isSpam = true, manualSpamOverride = true)
        )
        val meta = dao.getConversationMeta("9998887776")
        assertEquals(true, meta?.isPinned)
        assertEquals(true, meta?.isSpam)

        dao.insertBlockedNumber(
            BlockedNumberEntity(normalizedKey = "1112223334", displayNumber = "1112223334", label = "Spam")
        )
        assertEquals(1, dao.getBlockedNumbersOnce().size)
        dao.deleteBlockedNumber("1112223334")
        assertEquals(0, dao.getBlockedNumbersOnce().size)

        val scheduledId = dao.insertScheduledSms(
            ScheduledSmsEntity(
                recipient = "9876543210",
                displayName = "Riya",
                body = "Happy birthday!",
                scheduledAtMillis = System.currentTimeMillis() + 600_000L
            )
        )
        assertEquals(1, dao.observeScheduledSms().first().size)
        dao.deleteScheduledSms(scheduledId)
        assertEquals(0, dao.observeScheduledSms().first().size)
    }

    @Test
    fun `recently deleted soft-deletes restores and purges after 60 days`() = runTest {
        val dao = db.lumiDao()
        val now = 10_000_000_000L
        val sixtyOneDaysAgo = now - (61L * 24L * 60L * 60L * 1000L)
        val tenDaysAgo = now - (10L * 24L * 60L * 60L * 1000L)
        val cutoff = now - (60L * 24L * 60L * 60L * 1000L)

        val recent = CachedMessageEntity(
            dedupKey = "msg_recent",
            threadKey = "9876543210",
            address = "9876543210",
            body = "Keep me for 60 days",
            timestamp = now,
            isIncoming = true,
            isRead = true,
            status = "RECEIVED"
        )
        val expired = CachedMessageEntity(
            dedupKey = "msg_expired",
            threadKey = "9876543210",
            address = "9876543210",
            body = "Old deleted msg",
            timestamp = sixtyOneDaysAgo,
            isIncoming = true,
            isRead = true,
            status = "RECEIVED"
        )
        dao.insertMessagesIgnoreDuplicates(listOf(recent, expired))

        // Soft delete both
        dao.softDeleteMessage("msg_recent", tenDaysAgo)
        dao.softDeleteMessage("msg_expired", sixtyOneDaysAgo)

        assertEquals(0, dao.getAllMessagesOnce().size)
        assertEquals(2, dao.observeDeletedMessages().first().size)

        // Purge expired (> 60 days)
        val purged = dao.purgeExpiredDeletedMessages(cutoff)
        assertEquals(1, purged)
        assertEquals(1, dao.observeDeletedMessages().first().size)
        assertEquals("msg_recent", dao.observeDeletedMessages().first().single().dedupKey)

        // Restore remaining
        dao.restoreMessage("msg_recent")
        assertEquals(0, dao.observeDeletedMessages().first().size)
        assertEquals(1, dao.getAllMessagesOnce().size)
    }

    @Test
    fun `dialer intent uses tel URI without auto-calling`() {
        val number = PhoneNumberUtils.sanitizeForDialer("+91 98765 43210")
        val intent = Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:$number"))
        assertEquals(Intent.ACTION_DIAL, intent.action)
        assertEquals("tel:+919876543210", intent.dataString)
    }

    @Test
    fun `floating liquid dock switches between all four tabs and themes`() {
        var selected by mutableStateOf(AppTab.INBOX)
        var mode by mutableStateOf(ThemeMode.LIGHT)

        composeRule.setContent {
            LumiTheme(themeMode = mode) {
                FloatingLiquidDock(
                    selectedTab = selected,
                    unreadInboxCount = 3,
                    onSelectTab = { selected = it }
                )
            }
        }

        composeRule.onNodeWithTag("tab_inbox").assertIsDisplayed()
        composeRule.onNodeWithTag("tab_chats").performClick()
        composeRule.waitForIdle()
        assertEquals(AppTab.CHATS, selected)

        composeRule.onNodeWithTag("tab_contacts").performClick()
        composeRule.waitForIdle()
        assertEquals(AppTab.CONTACTS, selected)

        composeRule.onNodeWithTag("tab_settings").performClick()
        composeRule.waitForIdle()
        assertEquals(AppTab.SETTINGS, selected)

        mode = ThemeMode.DARK
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_settings").assertIsDisplayed()
    }

    @Test
    fun `default SMS prompt shows exact title description and actions`() {
        var confirmed = false
        var dismissed = false

        composeRule.setContent {
            LumiTheme(themeMode = ThemeMode.LIGHT) {
                DefaultSmsPromptDialog(
                    onConfirm = { confirmed = true },
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.onNodeWithText("Set as Default SMS App").assertIsDisplayed()
        composeRule.onNodeWithText("Set as default").assertIsDisplayed()
        composeRule.onNodeWithText("Not now").assertIsDisplayed()

        composeRule.onNodeWithTag("default_sms_confirm_button").performClick()
        composeRule.waitForIdle()
        assertTrue(confirmed)

        composeRule.onNodeWithTag("default_sms_dismiss_button").performClick()
        composeRule.waitForIdle()
        assertTrue(dismissed)
    }

    @Test
    fun `emoji picker panel renders categories and inserts emoji`() {
        var text by mutableStateOf("")
        composeRule.setContent {
            LumiTheme(themeMode = ThemeMode.LIGHT) {
                com.example.ui.components.EmojiPickerPanel(
                    onEmojiSelected = { text += it },
                    onBackspace = { if (text.isNotEmpty()) text = text.dropLast(1) },
                    onClose = {}
                )
            }
        }

        composeRule.onNodeWithTag("emoji_picker_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("emoji_tab_hearts").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Hearts").assertIsDisplayed()
        composeRule.onNodeWithText("💙").performClick()
        composeRule.waitForIdle()
        assertTrue(text.contains("💙"))
    }

    @Test
    fun `chat share helper formats location and contact cards cleanly`() {
        val locText = com.example.core.ChatShareHelper.formatLocationShareText(
            latitude = 28.61394,
            longitude = 77.20902,
            accuracyMeters = 12.6f
        )
        assertTrue(locText.contains("28.61394, 77.20902"))
        assertTrue(locText.contains("±12m"))
        assertTrue(locText.contains("https://maps.google.com/?q=28.61394,77.20902"))

        val contactText = com.example.core.ChatShareHelper.formatContactShareText("Riya", "+91 98765 43210")
        assertEquals("Contact: Riya\nPhone: +91 98765 43210", contactText)
    }

    @Test
    fun `chat attachment sheet exposes photos videos all media contact location and camera`() {
        composeRule.setContent {
            LumiTheme(themeMode = ThemeMode.LIGHT) {
                com.example.ui.components.ChatAttachmentSheet(
                    onDismiss = {},
                    onPickPhoto = {},
                    onPickVideo = {},
                    onPickAllMedia = {},
                    onOpenCamera = {},
                    onShareContact = {},
                    onShareLocation = {}
                )
            }
        }

        composeRule.onNodeWithTag("attach_photos_option").assertIsDisplayed()
        composeRule.onNodeWithTag("attach_videos_option").assertIsDisplayed()
        composeRule.onNodeWithTag("attach_all_media_option").assertIsDisplayed()
        composeRule.onNodeWithTag("attach_contact_option").assertIsDisplayed()
        composeRule.onNodeWithTag("attach_location_option").assertIsDisplayed()
        composeRule.onNodeWithTag("attach_camera_option").assertIsDisplayed()
    }
}
