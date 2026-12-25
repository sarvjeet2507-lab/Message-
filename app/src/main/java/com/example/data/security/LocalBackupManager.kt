package com.example.data.security

import android.content.Context
import android.net.Uri
import com.example.core.PhoneNumberUtils
import com.example.data.local.BlockedNumberEntity
import com.example.data.local.CachedMessageEntity
import com.example.data.local.ConversationMetaEntity
import com.example.data.local.LumiDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BackupSummary(
    val messagesProcessed: Int,
    val newMessagesAdded: Int,
    val blockedCount: Int,
    val metaCount: Int,
    val wasEncrypted: Boolean
)

/**
 * User-initiated local backup and restore via Storage Access Framework (zero storage permissions).
 * Never deletes existing SMS messages during import and uses unique dedup keys to avoid duplicates.
 */
class LocalBackupManager(
    private val context: Context,
    private val dao: LumiDao,
    private val crypto: KeystoreCrypto
) {

    suspend fun exportToUri(uri: Uri, encryptWithKeystore: Boolean = true): Result<BackupSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val messages = dao.getAllMessagesOnce()
                val blocked = dao.getBlockedNumbersOnce()
                val metas = dao.getAllConversationMetaOnce()

                val root = JSONObject().apply {
                    put("app", "Messages")
                    put("formatVersion", 1)
                    put("exportedAt", System.currentTimeMillis())
                    put("messages", JSONArray().apply {
                        messages.forEach { msg ->
                            put(JSONObject().apply {
                                put("dedupKey", msg.dedupKey)
                                put("threadKey", msg.threadKey)
                                put("address", msg.address)
                                put("body", msg.body)
                                put("timestamp", msg.timestamp)
                                put("isIncoming", msg.isIncoming)
                                put("isRead", msg.isRead)
                                put("status", msg.status)
                                put("subscriptionId", msg.subscriptionId)
                                put("isMms", msg.isMms)
                            })
                        }
                    })
                    put("blockedNumbers", JSONArray().apply {
                        blocked.forEach { item ->
                            put(JSONObject().apply {
                                put("normalizedKey", item.normalizedKey)
                                put("displayNumber", item.displayNumber)
                                put("label", item.label ?: "")
                                put("blockedAtMillis", item.blockedAtMillis)
                            })
                        }
                    })
                    put("conversationMeta", JSONArray().apply {
                        metas.forEach { meta ->
                            put(JSONObject().apply {
                                put("threadKey", meta.threadKey)
                                put("isPinned", meta.isPinned)
                                put("isSpam", meta.isSpam)
                                put("spamReasonsCsv", meta.spamReasonsCsv)
                            })
                        }
                    })
                }

                val jsonString = root.toString()
                val payload = if (encryptWithKeystore && crypto.isKeystoreAvailable()) {
                    crypto.encrypt(jsonString).getOrElse { jsonString }
                } else {
                    jsonString
                }
                val isEncrypted = payload.startsWith("LUMI_ENC_V1:")

                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(payload.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open destination file for writing.")

                BackupSummary(
                    messagesProcessed = messages.size,
                    newMessagesAdded = messages.size,
                    blockedCount = blocked.size,
                    metaCount = metas.size,
                    wasEncrypted = isEncrypted
                )
            }
        }

    suspend fun importFromUri(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            } ?: error("Unable to read selected backup file.")

            val isEncrypted = raw.trim().startsWith("LUMI_ENC_V1:")
            val jsonString = if (isEncrypted) {
                crypto.decrypt(raw).getOrElse {
                    error("This backup was encrypted with a different device Keystore key and cannot be decrypted here.")
                }
            } else {
                raw
            }

            val root = JSONObject(jsonString)
            val messagesJson = root.optJSONArray("messages") ?: JSONArray()
            val toInsert = mutableListOf<CachedMessageEntity>()
            for (i in 0 until messagesJson.length()) {
                val obj = messagesJson.getJSONObject(i)
                val address = obj.optString("address")
                val body = obj.optString("body")
                val timestamp = obj.optLong("timestamp")
                val isIncoming = obj.optBoolean("isIncoming", true)
                val threadKey = obj.optString("threadKey").ifBlank { PhoneNumberUtils.normalizeKey(address) }
                val dedupKey = obj.optString("dedupKey").ifBlank {
                    PhoneNumberUtils.buildMessageDedupKey(threadKey, body, timestamp, isIncoming)
                }
                toInsert.add(
                    CachedMessageEntity(
                        dedupKey = dedupKey,
                        threadKey = threadKey,
                        address = address,
                        body = body,
                        timestamp = timestamp,
                        isIncoming = isIncoming,
                        isRead = obj.optBoolean("isRead", true),
                        status = obj.optString("status", if (isIncoming) "RECEIVED" else "SENT"),
                        subscriptionId = obj.optInt("subscriptionId", -1),
                        isMms = obj.optBoolean("isMms", false)
                    )
                )
            }

            // IGNORE strategy guarantees zero duplicates and never deletes existing messages.
            val rowIds = dao.insertMessagesIgnoreDuplicates(toInsert)
            val addedCount = rowIds.count { it != -1L }

            val blockedJson = root.optJSONArray("blockedNumbers") ?: JSONArray()
            for (i in 0 until blockedJson.length()) {
                val obj = blockedJson.getJSONObject(i)
                val key = obj.optString("normalizedKey")
                if (key.isNotBlank()) {
                    dao.insertBlockedNumber(
                        BlockedNumberEntity(
                            normalizedKey = key,
                            displayNumber = obj.optString("displayNumber", key),
                            label = obj.optString("label").takeIf { it.isNotBlank() },
                            blockedAtMillis = obj.optLong("blockedAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            val metaJson = root.optJSONArray("conversationMeta") ?: JSONArray()
            for (i in 0 until metaJson.length()) {
                val obj = metaJson.getJSONObject(i)
                val threadKey = obj.optString("threadKey")
                if (threadKey.isNotBlank()) {
                    val existing = dao.getConversationMeta(threadKey)
                    dao.upsertConversationMeta(
                        ConversationMetaEntity(
                            threadKey = threadKey,
                            isPinned = obj.optBoolean("isPinned", existing?.isPinned ?: false),
                            isSpam = obj.optBoolean("isSpam", existing?.isSpam ?: false),
                            manualSpamOverride = existing?.manualSpamOverride,
                            spamReasonsCsv = obj.optString("spamReasonsCsv", existing?.spamReasonsCsv ?: "")
                        )
                    )
                }
            }

            BackupSummary(
                messagesProcessed = toInsert.size,
                newMessagesAdded = addedCount,
                blockedCount = blockedJson.length(),
                metaCount = metaJson.length(),
                wasEncrypted = isEncrypted
            )
        }
    }
}
