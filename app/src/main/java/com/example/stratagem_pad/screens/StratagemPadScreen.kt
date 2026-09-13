package com.example.stratagem_pad.screens

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.BatteryManager
import android.view.HapticFeedbackConstants

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.geometry.Offset

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/* ============================================================
   COLOUR CONSTANTS
============================================================ */

private val DefaultYellow = Color(0xFFF4C900)
private val DefensiveGreen = Color(0xFF6B8E55)
private val AlertRed = Color(0xFFFF2222)
private val EquipmentBlue = Color(0xFF4CAFC8)
private val MissionBlue = Color(0xFF1B6093)
private val Panel = Color(0xE00A0B0A)

/* ============================================================
   VIBRATION TYPE
============================================================ */

private enum class VibrationType {
    CLICK, SUCCESS, ERROR
}

/* ============================================================
   STRATAGEM DATA & JSON LOADER
============================================================ */

@Serializable
private data class Stratagem(
    val name: String,
    val code: String,
    val type: String
)

private fun loadStratagemsFromAssets(context: Context): List<Stratagem> {
    return runCatching {
        val jsonString = context.assets.open("stratagems.json")
            .bufferedReader()
            .use { it.readText() }
        Json.decodeFromString<List<Stratagem>>(jsonString)
    }.getOrElse {
        emptyList()
    }
}

/* ============================================================
   DIRECTION
============================================================ */

private enum class Direction(val symbol: String) {
    UP("↑"),
    DOWN("↓"),
    LEFT("←"),
    RIGHT("→")
}

/* ============================================================
   AUDIO HELPER
============================================================ */

private data class SoundEffects(
    val soundPool: SoundPool,
    val inputBeepId: Int,
    val errorBuzzId: Int,
    val eagleVoiceIds: List<Int>,
    val eagleRearmVoiceIds: List<Int>,
    val equipmentVoiceIds: List<Int>,
    val equipmentMissionVoiceIds: List<Int>,
    val sentryVoiceId: Int,
    val autocannonSentryVoiceId: Int,
    val rocketSentryVoiceId: Int,
    val mortarSentryVoiceId: Int,
    val teslaTowerVoiceId: Int,
    val flameSentryVoiceId: Int,
    val resupplyVoiceId: Int,
    val sosVoiceIds: List<Int>,
    val minefieldVoiceId: Int,
    val nonLethalVoiceId: Int,
    val smokeScreenVoiceId: Int,
    val weaponEmplacementVoiceId: Int,
    val orbitalLaserVoiceId: Int,
    val gasStrikeVoiceId: Int,
    val gasStrikeIncomingVoiceId: Int,
    val orbitalBarrageVoiceId: Int,
    val orbitalBarrageIncomingVoiceId: Int,
    val orbitalStrikeVoiceId: Int,
    val orbitalStrikeIncomingVoiceId: Int,
    val hellbombVoiceIds: List<Int>,
    val reinforcementsVoiceIds: List<Int>,
    val hellbombDirectId: Int,
    val extraVoiceId: Int
)

private fun createSoundEffects(context: Context): SoundEffects {
    val soundPool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    val beepResId = context.resources.getIdentifier("stratagem_beep", "raw", context.packageName)
    val errorResId = context.resources.getIdentifier("stratagem_error", "raw", context.packageName)
    val sentryResId = context.resources.getIdentifier("sending_down_sentry", "raw", context.packageName)
    val autocannonSentryResId = context.resources.getIdentifier("sending_down_autocannon_sentry", "raw", context.packageName)
    val rocketSentryResId = context.resources.getIdentifier("sending_down_rocket_sentry", "raw", context.packageName)
    val mortarSentryResId = context.resources.getIdentifier("sending_down_mortar_sentry", "raw", context.packageName)
    val teslaTowerResId = context.resources.getIdentifier("sending_down_tesla_tower", "raw", context.packageName)
    val flameSentryResId = context.resources.getIdentifier("sending_down_flame_sentry", "raw", context.packageName)
    val resupplyResId = context.resources.getIdentifier("going_supply_beacon", "raw", context.packageName)
    val minefieldResId = context.resources.getIdentifier("minefield_deploy", "raw", context.packageName)
    val nonLethalResId = context.resources.getIdentifier("deploying_non_lethal", "raw", context.packageName)
    val smokeScreenResIdVal = context.resources.getIdentifier("deploying_smoke_screen", "raw", context.packageName)
    val weaponEmplacementResIdVal = context.resources.getIdentifier("deploying_weapon_emplacement", "raw", context.packageName)
    val orbitalLaserResIdVal = context.resources.getIdentifier("engaging_orbital_laser", "raw", context.packageName)
    val gasStrikeResIdVal = context.resources.getIdentifier("firing_gas_strike", "raw", context.packageName)
    val gasStrikeIncomingResIdVal = context.resources.getIdentifier("gas_strike_incoming", "raw", context.packageName)
    val orbitalBarrageResIdVal = context.resources.getIdentifier("firing_orbital_barrage", "raw", context.packageName)
    val orbitalBarrageIncomingResIdVal = context.resources.getIdentifier("orbital_barrage_incoming", "raw", context.packageName)
    val orbitalStrikeResIdVal = context.resources.getIdentifier("firing_orbital_strike", "raw", context.packageName)
    val orbitalStrikeIncomingResIdVal = context.resources.getIdentifier("orbital_strike_incoming", "raw", context.packageName)
    val extraResId = context.resources.getIdentifier("extra", "raw", context.packageName)

    val inputBeepId = if (beepResId != 0) soundPool.load(context, beepResId, 1) else 0
    val errorBuzzId = if (errorResId != 0) soundPool.load(context, errorResId, 1) else 0
    val sentryVoiceId = if (sentryResId != 0) soundPool.load(context, sentryResId, 1) else 0
    val autocannonSentryVoiceId = if (autocannonSentryResId != 0) soundPool.load(context, autocannonSentryResId, 1) else 0
    val rocketSentryVoiceId = if (rocketSentryResId != 0) soundPool.load(context, rocketSentryResId, 1) else 0
    val mortarSentryVoiceId = if (mortarSentryResId != 0) soundPool.load(context, mortarSentryResId, 1) else 0
    val teslaTowerVoiceId = if (teslaTowerResId != 0) soundPool.load(context, teslaTowerResId, 1) else 0
    val flameSentryVoiceId = if (flameSentryResId != 0) soundPool.load(context, flameSentryResId, 1) else 0
    val resupplyVoiceId = if (resupplyResId != 0) soundPool.load(context, resupplyResId, 1) else 0
    val minefieldVoiceId = if (minefieldResId != 0) soundPool.load(context, minefieldResId, 1) else 0
    val nonLethalVoiceId = if (nonLethalResId != 0) soundPool.load(context, nonLethalResId, 1) else 0
    val smokeScreenVoiceId = if (smokeScreenResIdVal != 0) soundPool.load(context, smokeScreenResIdVal, 1) else 0
    val weaponEmplacementVoiceId = if (weaponEmplacementResIdVal != 0) soundPool.load(context, weaponEmplacementResIdVal, 1) else 0
    val orbitalLaserVoiceId = if (orbitalLaserResIdVal != 0) soundPool.load(context, orbitalLaserResIdVal, 1) else 0
    val gasStrikeVoiceId = if (gasStrikeResIdVal != 0) soundPool.load(context, gasStrikeResIdVal, 1) else 0
    val gasStrikeIncomingVoiceId = if (gasStrikeIncomingResIdVal != 0) soundPool.load(context, gasStrikeIncomingResIdVal, 1) else 0
    val orbitalBarrageVoiceId = if (orbitalBarrageResIdVal != 0) soundPool.load(context, orbitalBarrageResIdVal, 1) else 0
    val orbitalBarrageIncomingVoiceId = if (orbitalBarrageIncomingResIdVal != 0) soundPool.load(context, orbitalBarrageIncomingResIdVal, 1) else 0
    val orbitalStrikeVoiceId = if (orbitalStrikeResIdVal != 0) soundPool.load(context, orbitalStrikeResIdVal, 1) else 0
    val orbitalStrikeIncomingVoiceId = if (orbitalStrikeIncomingResIdVal != 0) soundPool.load(context, orbitalStrikeIncomingResIdVal, 1) else 0
    val extraVoiceId = if (extraResId != 0) soundPool.load(context, extraResId, 1) else 0

    val sosFileNames = listOf(
        "sos_1",
        "sos_2"
    )

    val sosVoiceIds = sosFileNames.mapNotNull { fileName ->
        val resId = context.resources.getIdentifier(fileName, "raw", context.packageName)
        if (resId != 0) soundPool.load(context, resId, 1) else null
    }

    val reinforcementsFileNames = listOf(
        "request_approved_reinforcments_have_been_launched",
        "request_approved_reinforcments_on_the_way"
    )

    val reinforcementsVoiceIds = reinforcementsFileNames.mapNotNull { fileName ->
        val resId = context.resources.getIdentifier(fileName, "raw", context.packageName)
        if (resId != 0) soundPool.load(context, resId, 1) else null
    }

    val hellbombVoiceIds = listOf(
        soundPool.load(context, com.example.stratagem_pad.R.raw.hellbomb_deploying_now, 1),
        soundPool.load(context, com.example.stratagem_pad.R.raw.hellbomb_on_its_way, 1)
    )

    val hellbombDirectId = soundPool.load(context, com.example.stratagem_pad.R.raw.hellbomb_deploying_now, 1)

    val eagleFileNames = listOf(
        "eagle_attack_underway",
        "eagle_democracy_on_its_way",
        "eagle_unleashing_democracy",
        "eagle_eat_liberty",
        "eagle_coming_in_hot"
    )

    val eagleVoiceIds = eagleFileNames.mapNotNull { fileName ->
        val resId = context.resources.getIdentifier(fileName, "raw", context.packageName)
        if (resId != 0) soundPool.load(context, resId, 1) else null
    }

    val eagleRearmFileNames = listOf(
        "eagle_rearming_be_back_shortly",
        "eagle_leaving_combat_zone_to_resupply",
        "eagle_withdrawing_to_rearm",
        "eagle_returning_to_destroyer_to_resuply"
    )

    val eagleRearmVoiceIds = eagleRearmFileNames.mapNotNull { fileName ->
        val resId = context.resources.getIdentifier(fileName, "raw", context.packageName)
        if (resId != 0) soundPool.load(context, resId, 1) else null
    }

    val equipmentFileNames = listOf(
        "equipment_package_1",
        "equipment_package_2",
        "equipment_support_weapon"
    )

    val equipmentVoiceIds = equipmentFileNames.mapNotNull { fileName ->
        val resId = context.resources.getIdentifier(fileName, "raw", context.packageName)
        if (resId != 0) soundPool.load(context, resId, 1) else null
    }

    val equipmentMissionFileNames = listOf(
        "equipment_package_1",
        "equipment_package_2"
    )

    val equipmentMissionVoiceIds = equipmentMissionFileNames.mapNotNull { fileName ->
        val resId = context.resources.getIdentifier(fileName, "raw", context.packageName)
        if (resId != 0) soundPool.load(context, resId, 1) else null
    }

    return SoundEffects(
        soundPool,
        inputBeepId,
        errorBuzzId,
        eagleVoiceIds,
        eagleRearmVoiceIds,
        equipmentVoiceIds,
        equipmentMissionVoiceIds,
        sentryVoiceId,
        autocannonSentryVoiceId,
        rocketSentryVoiceId,
        mortarSentryVoiceId,
        teslaTowerVoiceId,
        flameSentryVoiceId,
        resupplyVoiceId,
        sosVoiceIds,
        minefieldVoiceId,
        nonLethalVoiceId,
        smokeScreenVoiceId,
        weaponEmplacementVoiceId,
        orbitalLaserVoiceId,
        gasStrikeVoiceId,
        gasStrikeIncomingVoiceId,
        orbitalBarrageVoiceId,
        orbitalBarrageIncomingVoiceId,
        orbitalStrikeVoiceId,
        orbitalStrikeIncomingVoiceId,
        hellbombVoiceIds,
        reinforcementsVoiceIds,
        hellbombDirectId,
        extraVoiceId
    )
}

/* ============================================================
   MAIN SCREEN
============================================================ */

@Composable
fun StratagemPadScreen() {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val allStratagems = remember { loadStratagemsFromAssets(context) }
    val sounds = remember { createSoundEffects(context) }

    // Persistent MediaPlayer reference to manage long tracks/anthems
    var activeMediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var activeNavigationTab by remember { mutableStateOf("STRATAGEMS") }

    DisposableEffect(Unit) {
        onDispose {
            sounds.soundPool.release()
            activeMediaPlayer?.release()
            activeMediaPlayer = null
        }
    }

    fun triggerVibration(type: VibrationType) {
        when (type) {
            VibrationType.CLICK -> view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            VibrationType.SUCCESS -> {
                scope.launch {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    delay(80)
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
            }
            VibrationType.ERROR -> {
                scope.launch {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    delay(50)
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    delay(50)
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
            }
        }
    }

    fun stopLongAudio() {
        runCatching {
            activeMediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
            activeMediaPlayer = null
        }
    }

    fun playBeep() {
        if (sounds.inputBeepId != 0) {
            sounds.soundPool.play(sounds.inputBeepId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun playErrorSound() {
        if (sounds.errorBuzzId != 0) {
            sounds.soundPool.play(sounds.errorBuzzId, 1f, 1f, 2, 0, 1f)
        }
    }

    fun playLongAudio(resName: String) {
        runCatching {
            stopLongAudio()
            val resId = context.resources.getIdentifier(resName, "raw", context.packageName)
            if (resId != 0) {
                val mediaPlayer = MediaPlayer.create(context, resId)
                mediaPlayer?.setOnCompletionListener { mp ->
                    mp.release()
                    if (activeMediaPlayer == mp) {
                        activeMediaPlayer = null
                    }
                }
                activeMediaPlayer = mediaPlayer
                mediaPlayer?.start()
            }
        }
    }

    fun playRandomEagleVoice() {
        if (sounds.eagleVoiceIds.isNotEmpty()) {
            val randomVoiceId = sounds.eagleVoiceIds.random()
            sounds.soundPool.play(randomVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomEagleRearmVoice() {
        if (sounds.eagleRearmVoiceIds.isNotEmpty()) {
            val randomVoiceId = sounds.eagleRearmVoiceIds.random()
            sounds.soundPool.play(randomVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomEquipmentVoice() {
        if (sounds.equipmentVoiceIds.isNotEmpty()) {
            val randomVoiceId = sounds.equipmentVoiceIds.random()
            sounds.soundPool.play(randomVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomMissionEquipmentVoice() {
        if (sounds.equipmentMissionVoiceIds.isNotEmpty()) {
            val randomVoiceId = sounds.equipmentMissionVoiceIds.random()
            sounds.soundPool.play(randomVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playSpecificSentryVoice(nameLower: String) {
        val voiceIdToPlay = when {
            nameLower.contains("autocannon") && sounds.autocannonSentryVoiceId != 0 -> sounds.autocannonSentryVoiceId
            (nameLower.contains("rocket") || nameLower.contains("mls")) && sounds.rocketSentryVoiceId != 0 -> sounds.rocketSentryVoiceId
            nameLower.contains("mortar") && sounds.mortarSentryVoiceId != 0 -> sounds.mortarSentryVoiceId
            nameLower.contains("tesla") && sounds.teslaTowerVoiceId != 0 -> sounds.teslaTowerVoiceId
            (nameLower.contains("flame") || nameLower.contains("flam")) && sounds.flameSentryVoiceId != 0 -> sounds.flameSentryVoiceId
            else -> sounds.sentryVoiceId
        }

        if (voiceIdToPlay != 0) {
            sounds.soundPool.play(voiceIdToPlay, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playResupplyVoice() {
        if (sounds.resupplyVoiceId != 0) {
            sounds.soundPool.play(sounds.resupplyVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomSosVoice() {
        if (sounds.sosVoiceIds.isNotEmpty()) {
            val randomVoiceId = sounds.sosVoiceIds.random()
            sounds.soundPool.play(randomVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playMinefieldVoice() {
        if (sounds.minefieldVoiceId != 0) {
            sounds.soundPool.play(sounds.minefieldVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playNonLethalVoice() {
        if (sounds.nonLethalVoiceId != 0) {
            sounds.soundPool.play(sounds.nonLethalVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomSmokeVoice() {
        val available = listOfNotNull(
            sounds.nonLethalVoiceId.takeIf { it != 0 },
            sounds.smokeScreenVoiceId.takeIf { it != 0 }
        )
        if (available.isNotEmpty()) {
            sounds.soundPool.play(available.random(), 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playWeaponEmplacementVoice() {
        if (sounds.weaponEmplacementVoiceId != 0) {
            sounds.soundPool.play(sounds.weaponEmplacementVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playOrbitalLaserVoice() {
        if (sounds.orbitalLaserVoiceId != 0) {
            sounds.soundPool.play(sounds.orbitalLaserVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomGasVoice() {
        val available = listOfNotNull(
            sounds.gasStrikeVoiceId.takeIf { it != 0 },
            sounds.gasStrikeIncomingVoiceId.takeIf { it != 0 }
        )
        if (available.isNotEmpty()) {
            sounds.soundPool.play(available.random(), 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomBarrageVoice() {
        val available = listOfNotNull(
            sounds.orbitalBarrageVoiceId.takeIf { it != 0 },
            sounds.orbitalBarrageIncomingVoiceId.takeIf { it != 0 }
        )
        if (available.isNotEmpty()) {
            sounds.soundPool.play(available.random(), 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomStrikeVoice() {
        val available = listOfNotNull(
            sounds.orbitalStrikeVoiceId.takeIf { it != 0 },
            sounds.orbitalStrikeIncomingVoiceId.takeIf { it != 0 }
        )
        if (available.isNotEmpty()) {
            sounds.soundPool.play(available.random(), 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomHellbombVoice() {
        if (sounds.hellbombVoiceIds.isNotEmpty()) {
            val randomVoiceId = sounds.hellbombVoiceIds.random()
            sounds.soundPool.play(randomVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    fun playRandomReinforcementsVoice() {
        if (sounds.reinforcementsVoiceIds.isNotEmpty()) {
            val randomVoiceId = sounds.reinforcementsVoiceIds.random()
            android.util.Log.d("SoundTest", "Playing reinforcement SoundPool ID: $randomVoiceId")
            val streamId = sounds.soundPool.play(randomVoiceId, 1.0f, 1.0f, 3, 0, 1f)
            android.util.Log.d("SoundTest", "Reinforcement Stream ID returned: $streamId")
        }
    }

    fun playExtraVoice() {
        if (sounds.extraVoiceId != 0) {
            sounds.soundPool.play(sounds.extraVoiceId, 1.0f, 1.0f, 3, 0, 1f)
        }
    }

    // State
    var batteryLevel by remember { mutableIntStateOf(readBatteryLevel(context)) }
    var currentTime by remember { mutableStateOf(getCurrentTime()) }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var currentInputCode by remember { mutableStateOf("") }

    val targetThemeColor = remember(currentInputCode, allStratagems) {
        val completed = allStratagems.find { it.code == currentInputCode }
        when {
            completed?.type.equals("EAGLE", ignoreCase = true) ||
                    completed?.type.equals("ORBITAL", ignoreCase = true) -> AlertRed

            completed?.type.equals("EQUIPMENT", ignoreCase = true) -> EquipmentBlue

            completed?.type.equals("MISSION", ignoreCase = true) -> MissionBlue

            completed?.type.equals("DEFENSIVE", ignoreCase = true) -> DefensiveGreen

            else -> DefaultYellow
        }
    }

    val activeColor by animateColorAsState(
        targetValue = targetThemeColor,
        animationSpec = tween(durationMillis = 150),
        label = "HudThemeColor"
    )

    val activeMuted = activeColor.copy(alpha = 0.52f)
    val activeLine = activeColor.copy(alpha = 0.72f)
    val activeArrowPanel = activeColor.copy(alpha = 0.08f)

    val shakeOffset = remember { Animatable(0f) }
    val redFlashAlpha = remember { Animatable(0f) }

    val filteredStratagems = remember(selectedFilter, allStratagems) {
        if (selectedFilter == "ALL") {
            allStratagems
        } else {
            allStratagems.filter { it.type.equals(selectedFilter, ignoreCase = true) }
        }
    }

    fun triggerErrorEffect() {
        triggerVibration(VibrationType.ERROR)
        playErrorSound()

        scope.launch {
            launch {
                redFlashAlpha.snapTo(0.45f)
                redFlashAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 350, easing = LinearEasing)
                )
            }

            launch {
                val shakePoints = listOf(-14f, 14f, -10f, 10f, -5f, 5f, 0f)
                for (point in shakePoints) {
                    shakeOffset.animateTo(
                        targetValue = point,
                        animationSpec = tween(durationMillis = 35, easing = LinearEasing)
                    )
                }
            }

            delay(150)
            currentInputCode = ""
        }
    }

    fun handleInput(direction: Direction) {
        // Any new direction input cuts off any currently playing long audio/anthem immediately
        stopLongAudio()

        val newCode = if (currentInputCode.isEmpty()) {
            direction.symbol
        } else {
            "$currentInputCode ${direction.symbol}"
        }

        val isValidPrefix = allStratagems.any { stratagem ->
            stratagem.code.startsWith(newCode)
        }

        if (isValidPrefix) {
            playBeep()
            currentInputCode = newCode
            val completedStratagem = allStratagems.find { it.code == newCode }
            if (completedStratagem != null) {
                triggerVibration(VibrationType.SUCCESS)
                val nameLower = completedStratagem.name.lowercase()

                val isReinforcements = nameLower.contains("reinforce") && !nameLower.contains("pods")
                val isEagleRearm = nameLower.contains("rearm")
                val isSentry = nameLower.contains("sentry") || nameLower.contains("tower")
                val isResupply = nameLower.contains("resupply")
                val isSos = nameLower.contains("sos")
                val isSuperEarthFlag = nameLower.contains("super earth flag")
                val isHellbomb = nameLower.contains("hellbomb")
                val isOrbitalPrecision = nameLower.contains("precision strike") || nameLower.contains("orbital precision")
                val isOrbitalBarrage = nameLower.contains("barrage")
                val isOrbitalGas = nameLower.contains("gas") && !nameLower.contains("mine")
                val isOrbitalLaser = nameLower.contains("orbital laser")
                val isWeaponEmplacement = nameLower.contains("anti-tank emplacement") ||
                        nameLower.contains("hmg emplacement") ||
                        nameLower.contains("grenadier battlement")
                val isMinefield = nameLower.contains("mine") || nameLower.contains("minefield")
                val isSmoke = nameLower.contains("smoke")
                val isEms = nameLower.contains("ems")
                val isMissionEquipment = nameLower.contains("tactical video camera") ||
                        nameLower.contains("seismic probe") ||
                        nameLower.contains("sssd delivery") ||
                        nameLower.contains("tectonic drill") ||
                        nameLower.contains("upload data") ||
                        nameLower.contains("reinforcement pods") ||
                        nameLower.contains("aquifer drill") ||
                        nameLower.contains("portable comms relay") ||
                        nameLower.contains("prospecting drill") ||
                        nameLower.contains("hive breaker drill") ||
                        nameLower.contains("e-711") ||
                        nameLower.contains("dark fluid vessel") ||
                        nameLower.contains("cargo container")
                val isExtraSoundStratagem = nameLower.contains("call in super destroyer") ||
                        nameLower.contains("seaf artillery")

                when {
                    isExtraSoundStratagem -> {
                        playExtraVoice()
                    }
                    isReinforcements -> {
                        playRandomReinforcementsVoice()
                    }
                    isEagleRearm -> {
                        playRandomEagleRearmVoice()
                    }
                    isSentry -> {
                        playSpecificSentryVoice(nameLower)
                    }
                    isResupply -> {
                        playResupplyVoice()
                    }
                    isSos -> {
                        playRandomSosVoice()
                    }
                    isSuperEarthFlag -> {
                        playLongAudio("super_earth_anthem")
                    }
                    isMissionEquipment -> {
                        playRandomMissionEquipmentVoice()
                    }
                    isHellbomb -> {
                        playRandomHellbombVoice()
                    }
                    isOrbitalPrecision -> {
                        playRandomStrikeVoice()
                    }
                    isOrbitalBarrage -> {
                        playRandomBarrageVoice()
                    }
                    isOrbitalGas -> {
                        playRandomGasVoice()
                    }
                    isOrbitalLaser -> {
                        playOrbitalLaserVoice()
                    }
                    isWeaponEmplacement -> {
                        playWeaponEmplacementVoice()
                    }
                    isMinefield -> {
                        playMinefieldVoice()
                    }
                    isSmoke -> {
                        playRandomSmokeVoice()
                    }
                    isEms -> {
                        playNonLethalVoice()
                    }
                    completedStratagem.type.equals("EAGLE", ignoreCase = true) -> {
                        playRandomEagleVoice()
                    }
                    completedStratagem.type.equals("EQUIPMENT", ignoreCase = true) -> {
                        playRandomEquipmentVoice()
                    }
                }

                scope.launch {
                    delay(300)
                    currentInputCode = ""
                }
            } else {
                triggerVibration(VibrationType.CLICK)
            }
        } else {
            currentInputCode = newCode
            triggerErrorEffect()
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = getCurrentTime()
            batteryLevel = readBatteryLevel(context)
            delay(1000)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF171717),
                        Color(0xFF080909),
                        Color(0xFF030303)
                    )
                )
            )
    ) {
        val compact = maxHeight < 500.dp
        val hudPadding = if (compact) 5.dp else 7.dp
        val sectionGap = if (compact) 4.dp else 6.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .padding(hudPadding),
            verticalArrangement = Arrangement.spacedBy(sectionGap)
        ) {
            HudHeader(compact = compact, activeColor = activeColor)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                StratagemMenuPanel(
                    modifier = Modifier
                        .width(215.dp)
                        .fillMaxHeight(),
                    compact = compact,
                    stratagems = filteredStratagems,
                    selectedFilter = selectedFilter,
                    onFilterSelected = { filter ->
                        playBeep()
                        triggerVibration(VibrationType.CLICK)
                        selectedFilter = filter
                    },
                    activeColor = activeColor,
                    activeLine = activeLine
                )

                InputPanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    compact = compact,
                    currentInputCode = currentInputCode,
                    onDirectionClick = { direction -> handleInput(direction) },
                    onBackClick = {
                        playBeep()
                        triggerVibration(VibrationType.CLICK)
                        if (currentInputCode.isNotEmpty()) {
                            currentInputCode = currentInputCode.trim().split(" ")
                                .dropLast(1)
                                .joinToString(" ")
                        }
                    },
                    onClearClick = {
                        playBeep()
                        triggerVibration(VibrationType.CLICK)
                        currentInputCode = ""
                    },
                    activeColor = activeColor,
                    activeLine = activeLine,
                    activeMuted = activeMuted,
                    activeArrowPanel = activeArrowPanel
                )
            }

            BottomSection(
                compact = compact,
                batteryLevel = batteryLevel,
                currentTime = currentTime,
                activeNavigationTab = activeNavigationTab,
                onTabSelected = { tab ->
                    playBeep()
                    triggerVibration(VibrationType.CLICK)
                    activeNavigationTab = tab
                },
                activeColor = activeColor,
                activeLine = activeLine
            )
        }

        HudBackgroundEffects()
        HudCornerBrackets(activeColor = activeColor)

        if (redFlashAlpha.value > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AlertRed.copy(alpha = redFlashAlpha.value))
            )
        }
    }
}

/* ============================================================
   HEADER
============================================================ */

@Composable
private fun HudHeader(compact: Boolean, activeColor: Color) {
    val headerHeight = if (compact) 48.dp else 60.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
            .padding(start = 48.dp, end = 48.dp, top = 2.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "HELLDIVERS",
                    color = activeColor,
                    fontSize = if (compact) 22.sp else 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                )

                Text(
                    text = "STRATAGEM INPUT",
                    color = activeColor,
                    fontSize = if (compact) 8.sp else 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                )
            }

            Text(
                text = "FOR SUPER EARTH",
                color = activeColor,
                fontSize = if (compact) 8.sp else 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(activeColor)
        )
    }
}

/* ============================================================
   STRATAGEM MENU
============================================================ */

@Composable
private fun StratagemMenuPanel(
    modifier: Modifier,
    compact: Boolean,
    stratagems: List<Stratagem>,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    activeColor: Color,
    activeLine: Color
) {
    Column(
        modifier = modifier
            .border(width = 2.dp, color = activeLine)
            .background(Panel)
            .padding(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 25.dp else 29.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "STRATAGEMS (${stratagems.size})",
                color = activeColor,
                fontSize = if (compact) 8.sp else 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(start = 3.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(activeColor)
        )

        Spacer(modifier = Modifier.height(2.dp))

        FilterGrid(
            compact = compact,
            selectedFilter = selectedFilter,
            onFilterSelected = onFilterSelected,
            activeColor = activeColor
        )

        Spacer(modifier = Modifier.height(3.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(items = stratagems, key = { it.name }) { stratagem ->
                StratagemItem(stratagem = stratagem, compact = compact, activeColor = activeColor)
            }
        }
    }
}

/* ============================================================
   FILTER GRID
============================================================ */

@Composable
private fun FilterGrid(
    compact: Boolean,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    activeColor: Color
) {
    val filters = listOf(
        listOf("ALL", "MISSION"),
        listOf("EAGLE", "ORBITAL"),
        listOf("EQUIPMENT", "DEFENSIVE")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        filters.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                row.forEach { filter ->
                    FilterButton(
                        text = filter,
                        active = selectedFilter == filter,
                        onClick = { onFilterSelected(filter) },
                        modifier = Modifier.weight(1f),
                        compact = compact,
                        activeColor = activeColor
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterButton(
    text: String,
    modifier: Modifier,
    active: Boolean = false,
    onClick: () -> Unit,
    compact: Boolean,
    activeColor: Color
) {
    Box(
        modifier = modifier
            .height(if (compact) 18.dp else 20.dp)
            .border(
                width = 1.dp,
                color = if (active) activeColor else activeColor.copy(alpha = 0.42f)
            )
            .background(if (active) activeColor else activeColor.copy(alpha = 0.04f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (active) Color(0xFF080808) else activeColor,
            fontSize = if (compact) 7.sp else 8.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
    }
}

/* ============================================================
   STRATAGEM ITEM
============================================================ */

@Composable
private fun StratagemItem(
    stratagem: Stratagem,
    compact: Boolean,
    activeColor: Color
) {
    val itemHeight = if (compact) 52.dp else 58.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight)
            .border(width = 1.dp, color = activeColor.copy(alpha = 0.48f))
            .background(activeColor.copy(alpha = 0.04f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stratagem.name,
                color = activeColor,
                fontSize = if (compact) 6.sp else 7.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.35.sp,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )

            Spacer(modifier = Modifier.height(if (compact) 4.dp else 5.dp))

            BlockArrowRow(code = stratagem.code, compact = compact, activeColor = activeColor)
        }
    }
}

/* ============================================================
   BLOCK ARROW ROW
============================================================ */

@Composable
private fun BlockArrowRow(code: String, compact: Boolean, activeColor: Color) {
    val directions = code.trim().split(Regex("\\s+")).mapNotNull { symbol ->
        when (symbol) {
            "↑" -> Direction.UP
            "↓" -> Direction.DOWN
            "←" -> Direction.LEFT
            "→" -> Direction.RIGHT
            else -> null
        }
    }

    val arrowSize = if (compact) 13.dp else 15.dp
    val arrowSpacing = if (compact) 3.dp else 4.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        directions.forEachIndexed { index, direction ->
            if (index > 0) Spacer(modifier = Modifier.width(arrowSpacing))
            SmallBlockArrow(direction = direction, modifier = Modifier.width(arrowSize).height(arrowSize), color = activeColor)
        }
    }
}

/* ============================================================
   SHARED BLOCK ARROW PATH (BASE: RIGHT)
============================================================ */

private fun createRightArrowPath(width: Float, height: Float): Path {
    val shaftTop = height * 0.28f
    val shaftBottom = height * 0.72f
    val shoulderX = width * 0.52f
    val tipX = width
    val tipY = height * 0.50f

    return Path().apply {
        moveTo(0f, shaftTop)
        lineTo(shoulderX, shaftTop)
        lineTo(shoulderX, 0f)
        lineTo(tipX, tipY)
        lineTo(shoulderX, height)
        lineTo(shoulderX, shaftBottom)
        lineTo(0f, shaftBottom)
        close()
    }
}

@Composable
private fun SmallBlockArrow(direction: Direction, modifier: Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val degrees = when (direction) {
            Direction.RIGHT -> 0f
            Direction.DOWN -> 90f
            Direction.LEFT -> 180f
            Direction.UP -> 270f
        }

        drawContext.transform.rotate(degrees = degrees, pivot = center)
        drawPath(path = createRightArrowPath(size.width, size.height), color = color)
    }
}

/* ============================================================
   INPUT PANEL
============================================================ */

@Composable
private fun InputPanel(
    modifier: Modifier,
    compact: Boolean,
    currentInputCode: String,
    onDirectionClick: (Direction) -> Unit,
    onBackClick: () -> Unit,
    onClearClick: () -> Unit,
    activeColor: Color,
    activeLine: Color,
    activeMuted: Color,
    activeArrowPanel: Color
) {
    Column(
        modifier = modifier
            .border(width = 2.dp, color = activeLine)
            .background(Panel)
            .padding(if (compact) 6.dp else 7.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 28.dp else 32.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "ENTER STRATAGEM CODE",
                color = activeColor,
                fontSize = if (compact) 9.sp else 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(start = 3.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(activeColor)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            DirectionButton(direction = Direction.UP, onClick = { onDirectionClick(Direction.UP) }, modifier = Modifier.weight(1f), activeColor = activeColor, activeArrowPanel = activeArrowPanel)
            DirectionButton(direction = Direction.DOWN, onClick = { onDirectionClick(Direction.DOWN) }, modifier = Modifier.weight(1f), activeColor = activeColor, activeArrowPanel = activeArrowPanel)
            DirectionButton(direction = Direction.LEFT, onClick = { onDirectionClick(Direction.LEFT) }, modifier = Modifier.weight(1f), activeColor = activeColor, activeArrowPanel = activeArrowPanel)
            DirectionButton(direction = Direction.RIGHT, onClick = { onDirectionClick(Direction.RIGHT) }, modifier = Modifier.weight(1f), activeColor = activeColor, activeArrowPanel = activeArrowPanel)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 42.dp else 48.dp)
                .border(width = 1.dp, color = activeMuted),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = currentInputCode.ifEmpty { "_ _ _ _ _ _ _ _ _ _ _ _" },
                color = activeColor,
                fontSize = if (compact) 18.sp else 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ControlButton(text = "BACK", onClick = onBackClick, compact = compact, activeColor = activeColor)
            ControlButton(text = "CLEAR", onClick = onClearClick, compact = compact, activeColor = activeColor)
        }
    }
}

@Composable
private fun DirectionButton(
    direction: Direction,
    onClick: () -> Unit,
    modifier: Modifier,
    activeColor: Color,
    activeArrowPanel: Color
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .border(width = 2.dp, color = activeColor)
            .background(activeArrowPanel)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.50f)
                .fillMaxHeight(0.50f)
        ) {
            val degrees = when (direction) {
                Direction.RIGHT -> 0f
                Direction.DOWN -> 90f
                Direction.LEFT -> 180f
                Direction.UP -> 270f
            }

            drawContext.transform.rotate(degrees = degrees, pivot = center)
            drawPath(path = createRightArrowPath(size.width, size.height), color = activeColor)
        }
    }
}

@Composable
private fun ControlButton(
    text: String,
    onClick: () -> Unit,
    compact: Boolean,
    activeColor: Color
) {
    Box(
        modifier = Modifier
            .width(if (compact) 68.dp else 78.dp)
            .height(if (compact) 31.dp else 31.dp)
            .border(width = 2.dp, color = activeColor)
            .background(activeColor.copy(alpha = 0.04f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = activeColor,
            fontSize = if (compact) 7.sp else 8.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
    }
}

/* ============================================================
   BOTTOM SECTION & STATUS
============================================================ */

@Composable
private fun BottomSection(
    compact: Boolean,
    batteryLevel: Int,
    currentTime: String,
    activeNavigationTab: String,
    onTabSelected: (String) -> Unit,
    activeColor: Color,
    activeLine: Color
) {
    val bottomHeight = if (compact) 52.dp else 58.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(bottomHeight),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .border(width = 2.dp, color = activeLine)
                .background(Panel)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            NavigationButton(
                text = "STRATAGEMS",
                active = activeNavigationTab == "STRATAGEMS",
                onClick = { onTabSelected("STRATAGEMS") },
                modifier = Modifier.weight(1f),
                compact = compact,
                activeColor = activeColor
            )
            NavigationButton(
                text = "COMS",
                active = activeNavigationTab == "COMS",
                onClick = { onTabSelected("COMS") },
                modifier = Modifier.weight(1f),
                compact = compact,
                activeColor = activeColor
            )
            NavigationButton(
                text = "STRATAGEM HERO",
                active = activeNavigationTab == "STRATAGEM HERO",
                onClick = { onTabSelected("STRATAGEM HERO") },
                modifier = Modifier.weight(1f),
                compact = compact,
                activeColor = activeColor
            )
        }

        StatusPanel(compact = compact, batteryLevel = batteryLevel, currentTime = currentTime, activeColor = activeColor)
    }
}

@Composable
private fun NavigationButton(
    text: String,
    active: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier,
    compact: Boolean,
    activeColor: Color
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .border(width = 2.dp, color = if (active) activeColor else activeColor.copy(alpha = 0.45f))
            .background(if (active) activeColor else activeColor.copy(alpha = 0.04f))
            .then(if (!active) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (active) Color(0xFF080808) else activeColor,
            fontSize = if (compact) 7.sp else 8.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            textAlign = TextAlign.Center,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
    }
}


@Composable
private fun StatusPanel(
    compact: Boolean,
    batteryLevel: Int,
    currentTime: String,
    activeColor: Color
) {
    Column(
        modifier = Modifier
            .width(if (compact) 105.dp else 115.dp)
            .fillMaxHeight()
            .border(width = 2.dp, color = activeColor)
            .background(Panel)
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        StatusRow(label = "STATUS", value = "ACTIVE", compact = compact, activeColor = activeColor)
        StatusRow(label = "POWER", value = "$batteryLevel%", compact = compact, activeColor = activeColor)
        StatusRow(label = "TIME", value = currentTime, compact = compact, activeColor = activeColor)
    }
}

@Composable
private fun StatusRow(
    label: String,
    value: String,
    compact: Boolean,
    activeColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = activeColor,
            fontSize = if (compact) 5.5.sp else 6.5.sp,
            letterSpacing = 0.8.sp,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )

        Text(
            text = value,
            color = activeColor,
            fontSize = if (compact) 5.5.sp else 6.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
            textAlign = TextAlign.End,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
    }
}

/* ============================================================
   BATTERY & TIME HELPERS
============================================================ */

private fun readBatteryLevel(context: Context): Int {
    val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return 0
    val level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    return if (level < 0 || scale <= 0) 0 else (level * 100) / scale
}

private fun getCurrentTime(): String = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))

/* ============================================================
   BACKGROUND EFFECTS & CORNER BRACKETS
============================================================ */

@Composable
private fun HudBackgroundEffects() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val spacing = 4.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color.White.copy(alpha = 0.018f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            y += spacing
        }

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f)),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.maxDimension * 0.72f
            )
        )
    }
}

@Composable
private fun HudCornerBrackets(activeColor: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val bracketWidth = 28.dp.toPx()
        val bracketHeight = 28.dp.toPx()
        val thickness = 3.dp.toPx()
        val left = 7.dp.toPx()
        val right = size.width - 7.dp.toPx()
        val top = 7.dp.toPx()
        val bottom = size.height - 7.dp.toPx()

// Top Left
        drawLine(color = activeColor, start = Offset(left, top), end = Offset(left + bracketWidth, top), strokeWidth = thickness)
        drawLine(color = activeColor, start = Offset(left, top), end = Offset(left, top + bracketHeight), strokeWidth = thickness)

// Top Right
        drawLine(color = activeColor, start = Offset(right, top), end = Offset(right - bracketWidth, top), strokeWidth = thickness)
        drawLine(color = activeColor, start = Offset(right, top), end = Offset(right, top + bracketHeight), strokeWidth = thickness)

// Bottom Left
        drawLine(color = activeColor, start = Offset(left, bottom), end = Offset(left + bracketWidth, bottom), strokeWidth = thickness)
        drawLine(color = activeColor, start = Offset(left, bottom), end = Offset(left, bottom - bracketHeight), strokeWidth = thickness)

// Bottom Right
        drawLine(color = activeColor, start = Offset(right, bottom), end = Offset(right - bracketWidth, bottom), strokeWidth = thickness)
        drawLine(color = activeColor, start = Offset(right, bottom), end = Offset(right, bottom - bracketHeight), strokeWidth = thickness)
    }
}