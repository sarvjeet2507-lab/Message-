package com.example.sms

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import java.io.File

/**
 * Handles real Android voice audio recording (MediaRecorder -> AAC/M4A in private cache)
 * and playback (MediaPlayer) for outgoing and incoming voice MMS messages.
 */
class VoiceAudioRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMillis: Long = 0L

    fun startRecording(): Result<File> = runCatching {
        stopAndDiscard()
        val dir = File(context.cacheDir, "voice_notes").apply { mkdirs() }
        val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
        val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        mediaRecorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(64_000)
            setAudioSamplingRate(22_050)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        recorder = mediaRecorder
        outputFile = file
        startedAtMillis = System.currentTimeMillis()
        file
    }

    fun stopAndSave(): Result<Pair<Uri, Long>> = runCatching {
        val current = recorder ?: error("Not currently recording.")
        val file = outputFile ?: error("Missing output file.")
        val durationMillis = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(500L)
        runCatching { current.stop() }
        current.release()
        recorder = null
        outputFile = null
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        uri to durationMillis
    }

    fun stopAndDiscard() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        outputFile?.let { runCatching { it.delete() } }
        outputFile = null
    }
}

class VoiceAudioPlayer(private val context: Context) {

    private var player: MediaPlayer? = null
    var currentUri: String? = null
        private set

    fun play(
        uriString: String,
        onPreparedDuration: (Int) -> Unit,
        onCompletion: () -> Unit,
        onError: () -> Unit
    ) {
        stop()
        runCatching {
            val uri = Uri.parse(uriString)
            val mediaPlayer = MediaPlayer().apply {
                setDataSource(context, uri)
                setOnPreparedListener { mp ->
                    onPreparedDuration(mp.duration.coerceAtLeast(1))
                    mp.start()
                }
                setOnCompletionListener {
                    stop()
                    onCompletion()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onError()
                    true
                }
                prepareAsync()
            }
            player = mediaPlayer
            currentUri = uriString
        }.onFailure {
            stop()
            onError()
        }
    }

    fun currentPositionMs(): Int = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0)
    fun isPlaying(): Boolean = runCatching { player?.isPlaying == true }.getOrDefault(false)

    fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        currentUri = null
    }
}

fun createTempCameraPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
    val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

fun formatDurationSeconds(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}
