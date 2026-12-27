package com.example.core

import android.content.Context
import com.example.data.local.LumiDatabase
import com.example.data.preferences.LumiPreferences
import com.example.data.repository.ContactsRepository
import com.example.data.repository.MessageRepository
import com.example.data.security.KeystoreCrypto
import com.example.data.security.LocalBackupManager
import com.example.data.spam.SpamDetector
import com.example.sms.DefaultSmsRoleManager
import com.example.sms.TelephonySmsEngine

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: LumiDatabase by lazy { LumiDatabase.getInstance(appContext) }
    val preferences: LumiPreferences by lazy { LumiPreferences(appContext) }
    val keystoreCrypto: KeystoreCrypto by lazy { KeystoreCrypto() }
    val spamDetector: SpamDetector by lazy { SpamDetector() }
    val phoneIntelligence: OnlinePhoneIntelligence by lazy {
        OnlinePhoneIntelligence(appContext, spamDetector)
    }
    val roleManager: DefaultSmsRoleManager by lazy { DefaultSmsRoleManager(appContext) }
    val smsEngine: TelephonySmsEngine by lazy { TelephonySmsEngine(appContext) }
    val contactsRepository: ContactsRepository by lazy { ContactsRepository(appContext) }
    val refreshController: AdaptiveRefreshRateController by lazy { AdaptiveRefreshRateController(appContext) }
    val backupManager: LocalBackupManager by lazy {
        LocalBackupManager(appContext, database.lumiDao(), keystoreCrypto)
    }
    val messageRepository: MessageRepository by lazy {
        MessageRepository(
            context = appContext,
            dao = database.lumiDao(),
            smsEngine = smsEngine,
            roleManager = roleManager,
            spamDetector = spamDetector
        )
    }
}
