package com.example.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import com.example.data.spam.SpamDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URLEncoder
import java.util.Locale
import javax.net.ssl.HttpsURLConnection

enum class NetworkStatus(val label: String) {
    ONLINE("Online"),
    LIMITED("Limited"),
    OFFLINE("Offline")
}

enum class LookupSource(val label: String) {
    ONLINE_VERIFIED("Online Verified"),
    CACHED_OFFLINE("Cached • Offline"),
    LIMITED_FALLBACK("Limited Network • Offline Rules"),
    OFFLINE_RULES("Offline Rules")
}

data class SkipCallsVerdict(
    val isSpam: Boolean,
    val statusCode: String? = null,
    val statusDescription: String? = null
)

data class PhoneIntelligenceResult(
    val query: String,
    val origin: PhoneOriginInfo,
    val savedContactName: String?,
    val isSpam: Boolean,
    val spamScore: Int,
    val spamReasons: List<String>,
    val source: LookupSource,
    val networkStatus: NetworkStatus,
    val checkedAtMillis: Long,
    val onlineStatusDetail: String? = null
)

/**
 * Hybrid online + offline unknown-number & spam intelligence engine.
 *
 * - Instant baseline: saved contacts + offline [PhoneOriginLookup] + on-device [SpamDetector].
 * - Online check (keyless HTTPS, digits/domain only — never sends SMS bodies or contacts):
 *   1. Phone reputation via SkipCalls (`https://spam.skipcalls.com/check/{digits}`).
 *   2. Optional link-domain threat check via Cloudflare Security DoH
 *      (`https://security.cloudflare-dns.com/dns-query?name={host}&type=A`).
 * - Limited / offline resilience: short timeouts + persistent on-device cache (24h TTL)
 *   + transparent source badges so detection always remains effective.
 */
class OnlinePhoneIntelligence(
    private val context: Context,
    private val spamDetector: SpamDetector
) {
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private data class CachedEntry(
        val isSpam: Boolean,
        val detail: String?,
        val checkedAtMillis: Long
    )

    private val memoryCache = LinkedHashMap<String, CachedEntry>(32, 0.75f, true)

    fun currentNetworkStatus(): NetworkStatus {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return NetworkStatus.OFFLINE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val activeNetwork = cm.activeNetwork ?: return NetworkStatus.OFFLINE
                val caps = cm.getNetworkCapabilities(activeNetwork) ?: return NetworkStatus.OFFLINE
                val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                if (!hasInternet) return NetworkStatus.OFFLINE
                val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                val isLowBandwidth = caps.linkDownstreamBandwidthKbps in 1..250
                when {
                    isValidated && !isLowBandwidth -> NetworkStatus.ONLINE
                    else -> NetworkStatus.LIMITED
                }
            } else {
                @Suppress("DEPRECATION")
                val info = cm.activeNetworkInfo
                @Suppress("DEPRECATION")
                if (info != null && info.isConnected) NetworkStatus.ONLINE else NetworkStatus.OFFLINE
            }
        } catch (_: Exception) {
            NetworkStatus.OFFLINE
        }
    }

    suspend fun lookup(
        rawAddress: String,
        savedContactName: String? = null,
        bodyForLinks: String? = null,
        forceRefresh: Boolean = false
    ): PhoneIntelligenceResult = withContext(Dispatchers.IO) {
        val trimmed = rawAddress.trim()
        val now = System.currentTimeMillis()
        val isSaved = !savedContactName.isNullOrBlank()
        val origin = PhoneOriginLookup.lookup(trimmed, isSavedContact = isSaved)
        val localSpam = spamDetector.analyze(
            sender = trimmed,
            body = bodyForLinks.orEmpty(),
            isKnownContact = isSaved
        )
        val networkStatus = currentNetworkStatus()
        val digits = sanitizePhoneDigits(trimmed)
        val canQueryPhoneOnline = !isSaved && digits.length >= 7

        val reasons = localSpam.reasons.toMutableList()
        var score = localSpam.score
        var isSpam = localSpam.isSuspicious
        var onlineDetail: String? = null
        var source = resolveFallbackSource(networkStatus = networkStatus, hasCachedResult = false)

        if (!isSaved && canQueryPhoneOnline) {
            val cached = readCache(digits, now)
            if (cached != null && !forceRefresh && isFresh(cached.checkedAtMillis, now)) {
                source = if (networkStatus == NetworkStatus.OFFLINE) {
                    LookupSource.CACHED_OFFLINE
                } else {
                    LookupSource.ONLINE_VERIFIED
                }
                onlineDetail = cached.detail
                if (cached.isSpam) {
                    isSpam = true
                    score = maxOf(score, 85)
                    reasons.add(0, "Reported as spam by cached online reputation")
                }
            } else if (networkStatus != NetworkStatus.OFFLINE) {
                val timeoutMs = if (networkStatus == NetworkStatus.LIMITED) LIMITED_CONNECT_TIMEOUT_MS else CONNECT_TIMEOUT_MS
                val readTimeoutMs = if (networkStatus == NetworkStatus.LIMITED) LIMITED_READ_TIMEOUT_MS else READ_TIMEOUT_MS
                val onlineVerdict = querySkipCalls(digits, timeoutMs, readTimeoutMs)
                if (onlineVerdict != null) {
                    val detail = onlineVerdict.statusDescription
                        ?: if (onlineVerdict.isSpam) "Flagged by online spam database" else "No spam reports found online"
                    writeCache(digits, CachedEntry(onlineVerdict.isSpam, detail, now))
                    onlineDetail = detail
                    source = LookupSource.ONLINE_VERIFIED
                    if (onlineVerdict.isSpam) {
                        isSpam = true
                        score = maxOf(score, 90)
                        reasons.add(0, "Online spam database: $detail")
                    }
                } else if (cached != null) {
                    // Preserve stale cache gracefully when connectivity is flaky or rate-limited
                    source = LookupSource.CACHED_OFFLINE
                    onlineDetail = cached.detail ?: "Using last verified online result"
                    if (cached.isSpam) {
                        isSpam = true
                        score = maxOf(score, 85)
                        reasons.add(0, "Reported as spam (last verified online)")
                    }
                } else {
                    source = resolveFallbackSource(networkStatus = networkStatus, hasCachedResult = false)
                }
            } else if (cached != null) {
                source = LookupSource.CACHED_OFFLINE
                onlineDetail = cached.detail ?: "Using last verified online result"
                if (cached.isSpam) {
                    isSpam = true
                    score = maxOf(score, 85)
                    reasons.add(0, "Reported as spam (cached offline)")
                }
            }
        } else if (isSaved) {
            source = LookupSource.OFFLINE_RULES
            onlineDetail = "Trusted saved contact"
            isSpam = false
            score = 0
            reasons.clear()
        }

        // Optional link-domain malware/phishing check when SMS body contains URLs (never sends full body)
        if (!isSaved && !bodyForLinks.isNullOrBlank() && networkStatus != NetworkStatus.OFFLINE) {
            val hosts = extractUrlHosts(bodyForLinks).take(2)
            for (host in hosts) {
                val blocked = queryCloudflareSecurityDns(host)
                if (blocked) {
                    isSpam = true
                    score = maxOf(score, 95)
                    reasons.add(0, "Link domain blocked for phishing/malware: $host")
                    source = LookupSource.ONLINE_VERIFIED
                }
            }
        }

        if (reasons.isEmpty() && !isSaved && source == LookupSource.ONLINE_VERIFIED && !isSpam) {
            onlineDetail = onlineDetail ?: "Checked online — no spam reports found"
        }

        PhoneIntelligenceResult(
            query = trimmed,
            origin = origin,
            savedContactName = savedContactName,
            isSpam = isSpam,
            spamScore = score.coerceIn(0, 100),
            spamReasons = reasons.distinct(),
            source = source,
            networkStatus = networkStatus,
            checkedAtMillis = now,
            onlineStatusDetail = onlineDetail
        )
    }

    private fun querySkipCalls(
        digits: String,
        connectTimeoutMs: Int,
        readTimeoutMs: Int
    ): SkipCallsVerdict? {
        var connection: HttpsURLConnection? = null
        return try {
            val encoded = URLEncoder.encode(digits, "UTF-8")
            val url = java.net.URL("https://spam.skipcalls.com/check/$encoded")
            connection = (url.openConnection() as? HttpsURLConnection) ?: return null
            connection.requestMethod = "GET"
            connection.connectTimeout = connectTimeoutMs
            connection.readTimeout = readTimeoutMs
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/json")
            val code = connection.responseCode
            if (code !in 200..299) return null
            val body = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
            parseSkipCallsJson(body)
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun queryCloudflareSecurityDns(host: String): Boolean {
        var connection: HttpsURLConnection? = null
        return try {
            val encoded = URLEncoder.encode(host, "UTF-8")
            val url = java.net.URL("https://security.cloudflare-dns.com/dns-query?name=$encoded&type=A")
            connection = (url.openConnection() as? HttpsURLConnection) ?: return false
            connection.requestMethod = "GET"
            connection.connectTimeout = LIMITED_CONNECT_TIMEOUT_MS
            connection.readTimeout = LIMITED_READ_TIMEOUT_MS
            connection.setRequestProperty("Accept", "application/dns-json")
            if (connection.responseCode !in 200..299) return false
            val body = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
            parseCloudflareSecurityDnsJson(body)
        } catch (_: Exception) {
            false
        } finally {
            connection?.disconnect()
        }
    }

    private fun isFresh(checkedAtMillis: Long, nowMillis: Long): Boolean {
        return (nowMillis - checkedAtMillis) in 0L..CACHE_TTL_MS
    }

    private fun readCache(key: String, nowMillis: Long): CachedEntry? {
        synchronized(memoryCache) {
            memoryCache[key]?.let { return it }
        }
        val raw = prefs.getString("entry_$key", null) ?: return null
        val parts = raw.split('\u001F', limit = 3)
        if (parts.size < 3) return null
        val ts = parts[0].toLongOrNull() ?: return null
        val spam = parts[1] == "1"
        val detail = parts[2].takeIf { it.isNotBlank() }
        // Drop extremely old entries (> 30 days)
        if (nowMillis - ts > MAX_STALE_CACHE_MS) {
            prefs.edit().remove("entry_$key").apply()
            return null
        }
        val entry = CachedEntry(isSpam = spam, detail = detail, checkedAtMillis = ts)
        synchronized(memoryCache) {
            memoryCache[key] = entry
        }
        return entry
    }

    private fun writeCache(key: String, entry: CachedEntry) {
        synchronized(memoryCache) {
            memoryCache[key] = entry
            while (memoryCache.size > MAX_MEMORY_ENTRIES) {
                val eldest = memoryCache.entries.iterator()
                if (eldest.hasNext()) {
                    eldest.next()
                    eldest.remove()
                } else {
                    break
                }
            }
        }
        val sanitizedDetail = entry.detail.orEmpty().replace('\u001F', ' ').take(160)
        val encoded = "${entry.checkedAtMillis}\u001F${if (entry.isSpam) "1" else "0"}\u001F$sanitizedDetail"
        val editor = prefs.edit().putString("entry_$key", encoded)
        val allKeys = prefs.all.keys.filter { it.startsWith("entry_") }
        if (allKeys.size >= MAX_PERSISTED_ENTRIES) {
            val oldestKey = allKeys.minByOrNull { k ->
                prefs.getString(k, null)?.substringBefore('\u001F')?.toLongOrNull() ?: 0L
            }
            if (oldestKey != null && oldestKey != "entry_$key") {
                editor.remove(oldestKey)
            }
        }
        editor.apply()
    }

    companion object {
        private const val PREFS_NAME = "lumi_phone_intel_cache"
        private const val CONNECT_TIMEOUT_MS = 2_500
        private const val READ_TIMEOUT_MS = 3_000
        private const val LIMITED_CONNECT_TIMEOUT_MS = 1_500
        private const val LIMITED_READ_TIMEOUT_MS = 2_000
        private const val CACHE_TTL_MS = 24L * 60L * 60L * 1_000L
        private const val MAX_STALE_CACHE_MS = 30L * 24L * 60L * 60L * 1_000L
        private const val MAX_MEMORY_ENTRIES = 64
        private const val MAX_PERSISTED_ENTRIES = 120

        private val IS_SPAM_REGEX = Regex(""""is_spam"\s*:\s*(true|false)""", RegexOption.IGNORE_CASE)
        private val STATUS_CODE_REGEX = Regex(""""status_code"\s*:\s*"?([A-Za-z0-9_-]+)"?""")
        private val STATUS_DESC_REGEX = Regex(""""status_description"\s*:\s*"([^"\\]*(?:\\.[^"\\]*)*)"""")
        private val DNS_BLOCKED_IP_REGEX = Regex(""""data"\s*:\s*"(?:0\.0\.0\.0|::)"""")
        private val URL_HOST_REGEX = Regex(
            """(?:https?://)?((?:[a-zA-Z0-9-]+\.)+[a-zA-Z]{2,24})(?::\d+)?(?:/[^\s]*)?""",
            RegexOption.IGNORE_CASE
        )

        fun sanitizePhoneDigits(raw: String): String {
            return raw.filter { it.isDigit() }
        }

        fun parseSkipCallsJson(json: String): SkipCallsVerdict? {
            val spamMatch = IS_SPAM_REGEX.find(json) ?: return null
            val isSpam = spamMatch.groupValues[1].equals("true", ignoreCase = true)
            val statusCode = STATUS_CODE_REGEX.find(json)?.groupValues?.getOrNull(1)
            val statusDesc = STATUS_DESC_REGEX.find(json)?.groupValues?.getOrNull(1)
                ?.replace("\\\"", "\"")
                ?.replace("\\\\", "\\")
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
            return SkipCallsVerdict(
                isSpam = isSpam,
                statusCode = statusCode,
                statusDescription = statusDesc
            )
        }

        fun parseCloudflareSecurityDnsJson(json: String): Boolean {
            return DNS_BLOCKED_IP_REGEX.containsMatchIn(json)
        }

        fun extractUrlHosts(text: String): List<String> {
            return URL_HOST_REGEX.findAll(text)
                .map { it.groupValues[1].lowercase(Locale.US) }
                .filter { host ->
                    host.contains('.') &&
                        !host.startsWith("localhost") &&
                        host.length in 4..120
                }
                .distinct()
                .toList()
        }

        fun resolveFallbackSource(
            networkStatus: NetworkStatus,
            hasCachedResult: Boolean
        ): LookupSource {
            return when {
                hasCachedResult -> LookupSource.CACHED_OFFLINE
                networkStatus == NetworkStatus.LIMITED -> LookupSource.LIMITED_FALLBACK
                else -> LookupSource.OFFLINE_RULES
            }
        }
    }
}
