package com.example.core

import android.app.Activity
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.PowerManager
import android.view.Display
import android.view.Surface
import android.view.Window
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

enum class RefreshDemand {
    /** Static reading/idle screen: allow LTPO hardware to drop down to minimum (1 Hz). */
    IDLE,
    /** Light interactive transitions / typing / short taps. */
    INTERACTIVE,
    /** Fast scrolling/flinging: ramp up to highest supported rate (capped at 185 Hz). */
    HIGH_MOTION
}

data class DisplayOptimizationStatus(
    val minSupportedHz: Float = 60f,
    val maxSupportedHz: Float = 60f,
    val currentTargetHz: Float = 60f,
    val isBatterySaverActive: Boolean = false,
    val isThermalThrottling: Boolean = false,
    val supportedModesSummary: String = "60 Hz"
)

/**
 * Hardware-aware Adaptive 1–185 Hz Refresh Rate & Thermal/Battery Governor.
 *
 * Uses Android's DisplayManager (never deprecated WindowManager.defaultDisplay) and
 * PowerManager thermal/power-save signals so the UI stays ultra-fluid during motion
 * while letting LTPO panels idle down toward 1 Hz when static, cutting GPU/DPU power
 * and preventing device heating.
 */
class AdaptiveRefreshRateController(context: Context) {

    private val appContext = context.applicationContext
    private val displayManager = ContextCompat.getSystemService(appContext, DisplayManager::class.java)
    private val powerManager = ContextCompat.getSystemService(appContext, PowerManager::class.java)

    private var cachedCapabilities: DisplayOptimizationStatus = readDisplayCapabilities()
    private val _status = MutableStateFlow(cachedCapabilities)
    val status: StateFlow<DisplayOptimizationStatus> = _status.asStateFlow()

    private var thermalListener: Any? = null
    private var currentThermalStatus: Int = 0
    private var activeDemand: RefreshDemand = RefreshDemand.IDLE
    private var adaptiveEnabled: Boolean = true
    private var thermalGuardEnabled: Boolean = true
    private var lastAppliedModeId: Int = -1
    private var lastAppliedRate: Float = -1f
    private var lastBatterySaverActive: Boolean = false
    private var lastWarmActive: Boolean = false

    fun startMonitoring(onStateChanged: () -> Unit) {
        cachedCapabilities = readDisplayCapabilities()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && thermalListener == null) {
            val listener = PowerManager.OnThermalStatusChangedListener { level ->
                currentThermalStatus = level
                cachedCapabilities = readDisplayCapabilities()
                updateStatusSnapshot()
                onStateChanged()
            }
            thermalListener = listener
            runCatching { powerManager?.addThermalStatusListener(listener) }
        }
        updateStatusSnapshot()
    }

    fun stopMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            (thermalListener as? PowerManager.OnThermalStatusChangedListener)?.let { listener ->
                runCatching { powerManager?.removeThermalStatusListener(listener) }
            }
            thermalListener = null
        }
    }

    fun setPolicies(adaptiveRefresh: Boolean, thermalBatteryGuard: Boolean, activity: Activity?) {
        if (adaptiveEnabled == adaptiveRefresh && thermalGuardEnabled == thermalBatteryGuard && lastAppliedRate > 0f) {
            return
        }
        adaptiveEnabled = adaptiveRefresh
        thermalGuardEnabled = thermalBatteryGuard
        applyToWindow(activity, activeDemand, force = true)
    }

    fun setDemand(activity: Activity?, demand: RefreshDemand) {
        if (demand == activeDemand && lastAppliedRate > 0f) return
        activeDemand = demand
        applyToWindow(activity, demand)
    }

    fun applyToWindow(
        activity: Activity?,
        demand: RefreshDemand = activeDemand,
        force: Boolean = false
    ) {
        val window: Window = activity?.window ?: return
        val caps = cachedCapabilities

        val batterySaver = powerManager?.isPowerSaveMode == true
        val warm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            currentThermalStatus >= PowerManager.THERMAL_STATUS_MODERATE
        val ecoCapActive = thermalGuardEnabled && (batterySaver || warm)

        val targetHz = resolveTargetHz(
            demand = demand,
            minSupportedHz = caps.minSupportedHz,
            maxSupportedHz = caps.maxSupportedHz,
            adaptiveEnabled = adaptiveEnabled,
            ecoCapActive = ecoCapActive
        )

        if (!force &&
            targetHz == lastAppliedRate &&
            batterySaver == lastBatterySaverActive &&
            warm == lastWarmActive
        ) {
            return
        }

        val display = getDefaultDisplay()
        val modeId = if (display != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            selectClosestDisplayModeId(display, targetHz)
        } else {
            0
        }
        if (modeId != lastAppliedModeId || targetHz != lastAppliedRate) {
            val params = window.attributes
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                params.preferredDisplayModeId = modeId
            }
            params.preferredRefreshRate = targetHz
            window.attributes = params
            lastAppliedModeId = modeId
            lastAppliedRate = targetHz

            // Keep screen timeout active so reading static SMS doesn't drain battery.
            window.decorView.keepScreenOn = false
        }

        val next = caps.copy(
            currentTargetHz = targetHz,
            isBatterySaverActive = batterySaver,
            isThermalThrottling = warm
        )
        if (next != _status.value) {
            lastBatterySaverActive = batterySaver
            lastWarmActive = warm
            _status.value = next
        }
    }

    private fun updateStatusSnapshot() {
        val caps = cachedCapabilities
        val batterySaver = powerManager?.isPowerSaveMode == true
        val warm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            currentThermalStatus >= PowerManager.THERMAL_STATUS_MODERATE
        val next = caps.copy(
            currentTargetHz = if (lastAppliedRate > 0f) lastAppliedRate else caps.currentTargetHz,
            isBatterySaverActive = batterySaver,
            isThermalThrottling = warm
        )
        if (next != _status.value) {
            lastBatterySaverActive = batterySaver
            lastWarmActive = warm
            _status.value = next
        }
    }

    private fun getDefaultDisplay(): Display? = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)

    private fun readDisplayCapabilities(): DisplayOptimizationStatus {
        val display = getDefaultDisplay() ?: return DisplayOptimizationStatus()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            val hz = display.refreshRate.coerceIn(1f, MAX_TARGET_HZ)
            return DisplayOptimizationStatus(
                minSupportedHz = hz,
                maxSupportedHz = hz,
                currentTargetHz = hz,
                supportedModesSummary = "${hz.roundToInt()} Hz"
            )
        }
        val modes = display.supportedModes.orEmpty()
        if (modes.isEmpty()) {
            val hz = display.refreshRate.coerceIn(1f, MAX_TARGET_HZ)
            return DisplayOptimizationStatus(
                minSupportedHz = hz,
                maxSupportedHz = hz,
                currentTargetHz = hz,
                supportedModesSummary = "${hz.roundToInt()} Hz"
            )
        }
        val minHz = modes.minOf { it.refreshRate }.coerceAtLeast(MIN_LTPO_HZ)
        val maxHz = modes.maxOf { it.refreshRate }.coerceAtMost(MAX_TARGET_HZ)
        val distinctRates = modes
            .map { it.refreshRate.roundToInt() }
            .filter { it in 1..MAX_TARGET_HZ.roundToInt() }
            .distinct()
            .sorted()
        val summary = if (distinctRates.size <= 1) {
            "${maxHz.roundToInt()} Hz"
        } else {
            "${distinctRates.first()}–${distinctRates.last()} Hz"
        }
        return DisplayOptimizationStatus(
            minSupportedHz = minHz,
            maxSupportedHz = maxHz,
            currentTargetHz = maxHz,
            supportedModesSummary = summary
        )
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.M)
    private fun selectClosestDisplayModeId(display: Display, targetHz: Float): Int {
        val currentMode = display.mode ?: return 0
        val sameResolutionModes = display.supportedModes
            .orEmpty()
            .filter {
                it.physicalWidth == currentMode.physicalWidth &&
                    it.physicalHeight == currentMode.physicalHeight &&
                    it.refreshRate <= MAX_TARGET_HZ + 0.5f
            }
        if (sameResolutionModes.isEmpty()) return currentMode.modeId
        return (sameResolutionModes.minByOrNull { kotlin.math.abs(it.refreshRate - targetHz) }
            ?: currentMode).modeId
    }

    companion object {
        const val MIN_LTPO_HZ = 1f
        const val ECO_CAP_HZ = 60f
        const val MAX_TARGET_HZ = 185f

        /**
         * Pure resolution logic (unit-testable on JVM without Android hardware):
         * - Maps idle screens to the lowest supported mode (allowing LTPO 1 Hz).
         * - Caps peak Hz to 60 Hz under thermal throttling or Battery Saver.
         * - Caps peak Hz to 185 Hz max on ultra-high-refresh gaming displays.
         */
        fun resolveTargetHz(
            demand: RefreshDemand,
            minSupportedHz: Float,
            maxSupportedHz: Float,
            adaptiveEnabled: Boolean,
            ecoCapActive: Boolean
        ): Float {
            val safeMin = minSupportedHz.coerceIn(MIN_LTPO_HZ, MAX_TARGET_HZ)
            val safeMax = maxSupportedHz.coerceIn(safeMin, MAX_TARGET_HZ)
            val cappedMax = if (ecoCapActive) safeMax.coerceAtMost(ECO_CAP_HZ) else safeMax

            if (!adaptiveEnabled) return cappedMax

            return when (demand) {
                RefreshDemand.IDLE -> safeMin.coerceAtMost(cappedMax)
                RefreshDemand.INTERACTIVE -> {
                    val mid = if (cappedMax > 90f) 90f else cappedMax
                    mid.coerceIn(safeMin, cappedMax)
                }
                RefreshDemand.HIGH_MOTION -> cappedMax
            }
        }
    }
}
