package com.example.audio

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import android.os.Handler
import android.os.Looper
import com.example.model.AudioEffectsCapabilities
import com.example.model.AudioEffectsState
import com.example.model.AudioOutputRoute
import com.example.model.EqBandUi
import com.example.model.EqPresetCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

class AudioEffectsController(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    private var attachedSessionId: Int = 0
    private var pendingCustomBandLevels: List<Int> = emptyList()

    private val _effectsState = MutableStateFlow(
        AudioEffectsState(
            deviceVolumePercent = readDeviceVolumePercent(),
            volumeBoostPercent = readDeviceVolumePercent()
        )
    )
    val effectsState: StateFlow<AudioEffectsState> = _effectsState.asStateFlow()

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            refreshOutputRoutes()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            refreshOutputRoutes()
        }
    }

    init {
        refreshOutputRoutes()
        audioManager.registerAudioDeviceCallback(deviceCallback, Handler(Looper.getMainLooper()))
    }

    fun attachToSession(sessionId: Int) {
        if (sessionId <= 0) return
        if (sessionId == attachedSessionId && equalizer != null) {
            applyCurrentEffectsToHardware()
            return
        }

        releaseEffects()
        attachedSessionId = sessionId

        var eqSupported = false
        var bands = emptyList<EqBandUi>()
        var bassSupported = false
        var virtSupported = false
        var loudnessSupported = false

        try {
            val eq = Equalizer(0, sessionId)
            equalizer = eq
            eqSupported = true
            val count = eq.numberOfBands.toInt().coerceAtLeast(0)
            val range = eq.bandLevelRange
            val minMb = range.getOrElse(0) { -1500 }.toInt()
            val maxMb = range.getOrElse(1) { 1500 }.toInt()

            bands = (0 until count).map { idx ->
                val centerHz = (eq.getCenterFreq(idx.toShort()) / 1000).coerceAtLeast(1)
                val savedLevel = pendingCustomBandLevels.getOrNull(idx)?.coerceIn(minMb, maxMb)
                    ?: eq.getBandLevel(idx.toShort()).toInt().coerceIn(minMb, maxMb)
                EqBandUi(
                    index = idx,
                    centerFreqHz = centerHz,
                    label = formatFrequencyLabel(centerHz),
                    levelMb = savedLevel,
                    minMb = minMb,
                    maxMb = maxMb
                )
            }
        } catch (_: Throwable) {
            eqSupported = false
        }

        try {
            val bb = BassBoost(0, sessionId)
            if (bb.strengthSupported) {
                bassBoost = bb
                bassSupported = true
            } else {
                bb.release()
            }
        } catch (_: Throwable) {
            bassSupported = false
        }

        try {
            val virt = Virtualizer(0, sessionId)
            if (virt.strengthSupported) {
                virtualizer = virt
                virtSupported = true
            } else {
                virt.release()
            }
        } catch (_: Throwable) {
            virtSupported = false
        }

        try {
            val le = LoudnessEnhancer(sessionId)
            loudnessEnhancer = le
            loudnessSupported = true
        } catch (_: Throwable) {
            loudnessSupported = false
        }

        val note = buildStatusNote(eqSupported, bassSupported, virtSupported, loudnessSupported)

        _effectsState.update { current ->
            val resolvedBands = if (bands.isNotEmpty()) bands else current.bands
            val clampedBoost = if (!loudnessSupported && current.volumeBoostPercent > 100) {
                100
            } else {
                current.volumeBoostPercent
            }
            current.copy(
                bands = resolvedBands,
                volumeBoostPercent = clampedBoost,
                capabilities = AudioEffectsCapabilities(
                    sessionId = sessionId,
                    equalizerSupported = eqSupported,
                    equalizerBandCount = bands.size,
                    bassBoostSupported = bassSupported,
                    virtualizerSupported = virtSupported,
                    loudnessEnhancerSupported = loudnessSupported,
                    independentPitchSupported = true,
                    statusNote = note
                )
            )
        }

        applyCurrentEffectsToHardware()
    }

    fun restorePersistedProfile(
        masterEnabled: Boolean,
        presetName: String,
        bassPercent: Int,
        surroundPercent: Int,
        deepBassEnabled: Boolean,
        volumeBoostPercent: Int,
        customBands: List<Int>
    ) {
        pendingCustomBandLevels = customBands
        _effectsState.update { state ->
            val updatedBands = if (state.bands.isNotEmpty() && customBands.isNotEmpty()) {
                state.bands.mapIndexed { idx, band ->
                    val level = customBands.getOrNull(idx)?.coerceIn(band.minMb, band.maxMb) ?: band.levelMb
                    band.copy(levelMb = level)
                }
            } else {
                state.bands
            }
            state.copy(
                masterEnabled = masterEnabled,
                selectedPresetName = presetName,
                bassStrengthPercent = bassPercent.coerceIn(0, 100),
                surroundStrengthPercent = surroundPercent.coerceIn(0, 100),
                deepBassEnabled = deepBassEnabled,
                volumeBoostPercent = volumeBoostPercent.coerceIn(0, 200),
                bands = updatedBands
            )
        }
        applyCurrentEffectsToHardware()
    }

    fun setMasterEnabled(enabled: Boolean) {
        _effectsState.update { it.copy(masterEnabled = enabled) }
        applyCurrentEffectsToHardware()
    }

    fun setVolumeBoostPercent(percent: Int) {
        val target = percent.coerceIn(0, 200)
        val maxIdx = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        if (target <= 100) {
            val streamVol = ((target / 100f) * maxIdx).roundToInt().coerceIn(0, maxIdx)
            runCatching { audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, streamVol, 0) }
            runCatching {
                loudnessEnhancer?.setTargetGain(0)
                loudnessEnhancer?.enabled = false
            }
            _effectsState.update {
                it.copy(
                    volumeBoostPercent = target,
                    deviceVolumePercent = readDeviceVolumePercent()
                )
            }
        } else {
            runCatching { audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxIdx, 0) }
            val loudnessAvailable = _effectsState.value.capabilities.loudnessEnhancerSupported
            val effectiveTarget = if (loudnessAvailable || attachedSessionId == 0) target else 100
            if (loudnessAvailable) {
                val gainMb = (((effectiveTarget - 100) / 100f) * MAX_SAFE_LOUDNESS_GAIN_MB).roundToInt()
                runCatching {
                    loudnessEnhancer?.setTargetGain(gainMb)
                    loudnessEnhancer?.enabled = true
                }
            }
            _effectsState.update {
                it.copy(
                    volumeBoostPercent = effectiveTarget,
                    deviceVolumePercent = 100
                )
            }
        }
    }

    fun syncSystemVolumeFromDevice() {
        val devicePct = readDeviceVolumePercent()
        _effectsState.update { state ->
            val updatedBoost = if (state.volumeBoostPercent <= 100) devicePct else state.volumeBoostPercent
            state.copy(
                deviceVolumePercent = devicePct,
                volumeBoostPercent = updatedBoost
            )
        }
        refreshOutputRoutes()
    }

    fun setBassStrengthPercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        _effectsState.update { it.copy(bassStrengthPercent = clamped) }
        applyCurrentEffectsToHardware()
    }

    fun setSurroundStrengthPercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        _effectsState.update { it.copy(surroundStrengthPercent = clamped) }
        applyCurrentEffectsToHardware()
    }

    fun toggleDeepBass() {
        val current = _effectsState.value
        val nextDeep = !current.deepBassEnabled
        val updatedBands = current.bands.mapIndexed { idx, band ->
            if (idx <= 1) {
                val target = if (nextDeep) (band.maxMb * 0.85f).roundToInt() else 0
                band.copy(levelMb = target.coerceIn(band.minMb, band.maxMb))
            } else {
                band
            }
        }
        val nextBass = if (nextDeep) maxOf(current.bassStrengthPercent, 85) else 25
        _effectsState.update {
            it.copy(
                deepBassEnabled = nextDeep,
                bassStrengthPercent = nextBass,
                selectedPresetName = if (nextDeep) "Sub Deep" else "Custom",
                bands = updatedBands
            )
        }
        applyCurrentEffectsToHardware()
    }

    fun setBandLevel(bandIndex: Int, levelMb: Int) {
        _effectsState.update { state ->
            val updated = state.bands.map { band ->
                if (band.index == bandIndex) {
                    band.copy(levelMb = levelMb.coerceIn(band.minMb, band.maxMb))
                } else {
                    band
                }
            }
            state.copy(
                bands = updated,
                selectedPresetName = "Custom",
                deepBassEnabled = false
            )
        }
        applyCurrentEffectsToHardware()
    }

    fun applyPreset(presetName: String) {
        val def = EqPresetCatalog.allPresets.firstOrNull { it.name == presetName } ?: return
        _effectsState.update { state ->
            val minMb = state.bands.firstOrNull()?.minMb ?: -1500
            val maxMb = state.bands.firstOrNull()?.maxMb ?: 1500
            val mappedLevels = EqPresetCatalog.mapCurveToBandCount(
                curve = def.curve,
                bandCount = state.bands.size,
                minMb = minMb,
                maxMb = maxMb
            )
            val updatedBands = state.bands.mapIndexed { idx, band ->
                band.copy(levelMb = mappedLevels.getOrElse(idx) { 0 })
            }
            state.copy(
                selectedPresetName = def.name,
                bands = updatedBands,
                bassStrengthPercent = if (state.capabilities.bassBoostSupported) def.suggestedBass else state.bassStrengthPercent,
                surroundStrengthPercent = if (state.capabilities.virtualizerSupported) def.suggestedSurround else state.surroundStrengthPercent,
                deepBassEnabled = def.name == "Sub Deep" || def.name == "Bass"
            )
        }
        applyCurrentEffectsToHardware()
    }

    fun resetEqualizer() {
        _effectsState.update { state ->
            state.copy(
                selectedPresetName = "Normal",
                bassStrengthPercent = 0,
                surroundStrengthPercent = 0,
                deepBassEnabled = false,
                bands = state.bands.map { it.copy(levelMb = 0) }
            )
        }
        applyCurrentEffectsToHardware()
    }

    fun refreshOutputRoutes() {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val connected = mutableSetOf(AudioOutputRoute.SPEAKER)
        var active = AudioOutputRoute.SPEAKER

        for (device in outputs) {
            when (device.type) {
                AudioDeviceInfo.TYPE_WIRED_HEADSET,
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                AudioDeviceInfo.TYPE_USB_HEADSET,
                AudioDeviceInfo.TYPE_USB_DEVICE -> {
                    connected.add(AudioOutputRoute.WIRED)
                    active = AudioOutputRoute.WIRED
                }
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLE_HEADSET,
                AudioDeviceInfo.TYPE_BLE_SPEAKER,
                AudioDeviceInfo.TYPE_HEARING_AID -> {
                    connected.add(AudioOutputRoute.BLUETOOTH)
                    if (active != AudioOutputRoute.WIRED) {
                        active = AudioOutputRoute.BLUETOOTH
                    }
                }
            }
        }

        _effectsState.update {
            it.copy(
                activeRoute = active,
                connectedRoutes = connected
            )
        }
    }

    private fun applyCurrentEffectsToHardware() {
        val state = _effectsState.value
        val enabled = state.masterEnabled

        runCatching {
            equalizer?.let { eq ->
                eq.enabled = enabled
                if (enabled) {
                    state.bands.forEach { band ->
                        if (band.index < eq.numberOfBands) {
                            eq.setBandLevel(band.index.toShort(), band.levelMb.toShort())
                        }
                    }
                }
            }
        }

        runCatching {
            bassBoost?.let { bb ->
                bb.enabled = enabled && state.bassStrengthPercent > 0
                if (enabled) {
                    bb.setStrength((state.bassStrengthPercent * 10).coerceIn(0, 1000).toShort())
                }
            }
        }

        runCatching {
            virtualizer?.let { virt ->
                virt.enabled = enabled && state.surroundStrengthPercent > 0
                if (enabled) {
                    virt.setStrength((state.surroundStrengthPercent * 10).coerceIn(0, 1000).toShort())
                }
            }
        }

        runCatching {
            loudnessEnhancer?.let { le ->
                val boostOver100 = (state.volumeBoostPercent - 100).coerceAtLeast(0)
                if (boostOver100 > 0) {
                    val gainMb = ((boostOver100 / 100f) * MAX_SAFE_LOUDNESS_GAIN_MB).roundToInt()
                    le.setTargetGain(gainMb)
                    le.enabled = true
                } else {
                    le.setTargetGain(0)
                    le.enabled = false
                }
            }
        }
    }

    private fun readDeviceVolumePercent(): Int {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        return ((current.toFloat() / max.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }

    private fun formatFrequencyLabel(hz: Int): String {
        return when {
            hz >= 1000 -> {
                val k = hz / 1000f
                if (k == k.toInt().toFloat()) "${k.toInt()}K" else String.format("%.1fK", k)
            }
            else -> "$hz"
        }
    }

    private fun buildStatusNote(
        eq: Boolean,
        bass: Boolean,
        virt: Boolean,
        loud: Boolean
    ): String {
        val supported = buildList {
            if (eq) add("Equalizer")
            if (bass) add("BassBoost")
            if (virt) add("Surround")
            if (loud) add("Loudness Boost")
        }
        val unsupported = buildList {
            if (!eq) add("Equalizer")
            if (!bass) add("BassBoost")
            if (!virt) add("Surround")
            if (!loud) add("Loudness Boost")
        }
        return if (unsupported.isEmpty()) {
            "All hardware DSP effects active on session #$attachedSessionId."
        } else if (supported.isEmpty()) {
            "Hardware audio effects are unavailable on this device's audio driver."
        } else {
            "Active: ${supported.joinToString(", ")}. Unsupported by device DSP: ${unsupported.joinToString(", ")}."
        }
    }

    fun releaseEffects() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        runCatching { loudnessEnhancer?.release() }
        equalizer = null
        bassBoost = null
        virtualizer = null
        loudnessEnhancer = null
    }

    fun shutdown() {
        runCatching { audioManager.unregisterAudioDeviceCallback(deviceCallback) }
        releaseEffects()
    }

    companion object {
        private const val MAX_SAFE_LOUDNESS_GAIN_MB = 1200 // +12 dB cap to protect speakers/hearing
    }
}
