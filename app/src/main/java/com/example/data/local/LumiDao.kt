package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LumiDao {

    // Conversation metadata
    @Query("SELECT * FROM conversation_meta")
    fun observeAllConversationMeta(): Flow<List<ConversationMetaEntity>>

    @Query("SELECT * FROM conversation_meta")
    suspend fun getAllConversationMetaOnce(): List<ConversationMetaEntity>

    @Query("SELECT * FROM conversation_meta WHERE threadKey = :threadKey LIMIT 1")
    suspend fun getConversationMeta(threadKey: String): ConversationMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversationMeta(meta: ConversationMetaEntity)

    // Blocked numbers
    @Query("SELECT * FROM blocked_numbers ORDER BY blockedAtMillis DESC")
    fun observeBlockedNumbers(): Flow<List<BlockedNumberEntity>>

    @Query("SELECT * FROM blocked_numbers ORDER BY blockedAtMillis DESC")
    suspend fun getBlockedNumbersOnce(): List<BlockedNumberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedNumber(entry: BlockedNumberEntity)

    @Query("DELETE FROM blocked_numbers WHERE normalizedKey = :normalizedKey")
    suspend fun deleteBlockedNumber(normalizedKey: String)

    // Cached messages (unique dedupKey prevents duplicate imports and preserves history)
    @Query("SELECT * FROM cached_messages WHERE deletedAtMillis IS NULL ORDER BY timestamp DESC")
    fun observeAllMessages(): Flow<List<CachedMessageEntity>>

    @Query("SELECT * FROM cached_messages WHERE deletedAtMillis IS NULL ORDER BY timestamp DESC")
    suspend fun getAllMessagesOnce(): List<CachedMessageEntity>

    @Query("SELECT * FROM cached_messages WHERE threadKey = :threadKey AND deletedAtMillis IS NULL ORDER BY timestamp ASC")
    fun observeMessagesForThread(threadKey: String): Flow<List<CachedMessageEntity>>

    @Query("SELECT * FROM cached_messages WHERE deletedAtMillis IS NOT NULL ORDER BY deletedAtMillis DESC")
    fun observeDeletedMessages(): Flow<List<CachedMessageEntity>>

    @Query("SELECT * FROM cached_messages WHERE deletedAtMillis IS NULL AND (body LIKE '%' || :query || '%' OR address LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    suspend fun searchMessages(query: String): List<CachedMessageEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMessagesIgnoreDuplicates(messages: List<CachedMessageEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMessageIgnoreDuplicate(message: CachedMessageEntity): Long

    @Query("UPDATE cached_messages SET status = :status WHERE dedupKey = :dedupKey")
    suspend fun updateMessageStatusByDedupKey(dedupKey: String, status: String)

    @Query("UPDATE cached_messages SET isRead = 1 WHERE threadKey = :threadKey AND deletedAtMillis IS NULL")
    suspend fun markThreadRead(threadKey: String)

    // Recently Deleted (soft delete with 60-day automatic purge)
    @Query("UPDATE cached_messages SET deletedAtMillis = :deletedAt WHERE dedupKey = :dedupKey")
    suspend fun softDeleteMessage(dedupKey: String, deletedAt: Long)

    @Query("UPDATE cached_messages SET deletedAtMillis = :deletedAt WHERE threadKey = :threadKey AND deletedAtMillis IS NULL")
    suspend fun softDeleteThread(threadKey: String, deletedAt: Long)

    @Query("UPDATE cached_messages SET deletedAtMillis = NULL WHERE dedupKey = :dedupKey")
    suspend fun restoreMessage(dedupKey: String)

    @Query("DELETE FROM cached_messages WHERE dedupKey = :dedupKey")
    suspend fun permanentlyDeleteMessage(dedupKey: String)

    @Query("DELETE FROM cached_messages WHERE deletedAtMillis IS NOT NULL")
    suspend fun emptyRecentlyDeleted()

    @Query("DELETE FROM cached_messages WHERE deletedAtMillis IS NOT NULL AND deletedAtMillis <= :cutoffMillis")
    suspend fun purgeExpiredDeletedMessages(cutoffMillis: Long): Int

    @Query("SELECT COUNT(*) FROM cached_messages")
    suspend fun getTotalMessageCount(): Int

    @Query("SELECT MAX(timestamp) FROM cached_messages")
    suspend fun getLatestMessageTimestamp(): Long?

    @Query("SELECT dedupKey FROM cached_messages WHERE deletedAtMillis IS NOT NULL")
    suspend fun getSoftDeletedDedupKeys(): List<String>

    @Query("SELECT dedupKey FROM cached_messages WHERE deletedAtMillis IS NOT NULL AND deletedAtMillis <= :cutoffMillis")
    suspend fun getExpiredDeletedDedupKeys(cutoffMillis: Long): List<String>

    @Query("SELECT dedupKey FROM deleted_message_tombstones")
    suspend fun getAllTombstoneKeys(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTombstone(tombstone: DeletedMessageTombstoneEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTombstones(tombstones: List<DeletedMessageTombstoneEntity>)

    // Scheduled SMS
    @Query("SELECT * FROM scheduled_sms ORDER BY scheduledAtMillis ASC")
    fun observeScheduledSms(): Flow<List<ScheduledSmsEntity>>

    @Query("SELECT * FROM scheduled_sms WHERE id = :id LIMIT 1")
    suspend fun getScheduledSmsById(id: Long): ScheduledSmsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduledSms(item: ScheduledSmsEntity): Long

    @Query("UPDATE scheduled_sms SET status = :status WHERE id = :id")
    suspend fun updateScheduledStatus(id: Long, status: String)

    @Query("DELETE FROM scheduled_sms WHERE id = :id")
    suspend fun deleteScheduledSms(id: Long)
}
