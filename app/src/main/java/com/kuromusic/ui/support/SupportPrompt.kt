package com.kuromusic.ui.support

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kuromusic.R
import com.kuromusic.data.settings.AppSettings
import com.kuromusic.playback.PlayerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.random.Random

private const val GithubUrl = "https://github.com/KiritoAPT2/KuroMusic"

/**
 * When the support prompt comes due. Kept apart from the store so the timing
 * can be tested without an Android context.
 */
internal object SupportPromptSchedule {
    const val StepMs = 10_000L
    const val FirstAfterMs = 5L * 60 * 1000
    const val ListenThresholdMs = 30_000L
    const val WeekMs = 7L * 24 * 60 * 60 * 1000
    const val RandomPromptsPerWeek = 3
    const val WindowLeadInMs = 6L * 60 * 60 * 1000
    const val MinGapMs = 12L * 60 * 60 * 1000
    const val AppOpenSettleMs = 2_000L

    fun firstDue(playedMs: Long): Boolean = playedMs >= FirstAfterMs

    fun tooSoon(lastShown: Long, now: Long): Boolean = now - lastShown < MinGapMs

    fun windowRunning(firstShown: Boolean, windowStart: Long, now: Long): Boolean =
        firstShown && windowStart > 0L && now < windowStart + WeekMs

    fun openDue(openAt: Long, now: Long): Boolean = openAt > 0L && now >= openAt

    fun slotDue(slots: List<Long>, now: Long): Boolean = slots.any { it <= now }

    fun randomTime(windowStart: Long, random: Random): Long =
        windowStart + random.nextLong(WindowLeadInMs, WeekMs)
}

/** The few values the prompt needs, in the app's own settings file. */
internal object SupportPromptStore {
    private const val PlayedMsKey = "kuro_support_prompt_played_ms"
    private const val FirstShownKey = "kuro_support_prompt_first_shown"
    private const val LastShownKey = "kuro_support_prompt_last_shown"
    private const val WindowStartKey = "kuro_support_prompt_window_start"
    private const val OpenAtKey = "kuro_support_prompt_open_at"
    private const val SlotsKey = "kuro_support_prompt_slots"

    fun firstShown(context: Context): Boolean = prefs(context).getBoolean(FirstShownKey, false)

    /** Adds one playback step. True when the first five-minute ask comes due. */
    fun addFirstPlaytime(context: Context, now: Long): Boolean {
        val prefs = prefs(context)
        if (prefs.getBoolean(FirstShownKey, false)) return false
        val played = prefs.getLong(PlayedMsKey, 0L) + SupportPromptSchedule.StepMs
        if (!SupportPromptSchedule.firstDue(played)) {
            prefs.edit().putLong(PlayedMsKey, played).apply()
            return false
        }
        val editor = prefs.edit()
            .putLong(PlayedMsKey, played)
            .putBoolean(FirstShownKey, true)
            .putLong(LastShownKey, now)
        addWindow(editor, now)
        editor.apply()
        return true
    }

    /** True when this week's app-open ask is due. Consumes it so it can't repeat. */
    fun appOpenDue(context: Context, now: Long): Boolean {
        val prefs = prefs(context)
        if (!weekRunning(prefs, now)) return false
        if (SupportPromptSchedule.tooSoon(prefs.getLong(LastShownKey, 0L), now)) return false
        if (!SupportPromptSchedule.openDue(prefs.getLong(OpenAtKey, 0L), now)) return false
        prefs.edit().putLong(OpenAtKey, 0L).apply()
        return true
    }

    /** True when one of this week's listening asks is due. Overdue slots collapse into one. */
    fun songListenedDue(context: Context, now: Long): Boolean {
        val prefs = prefs(context)
        if (!weekRunning(prefs, now)) return false
        if (SupportPromptSchedule.tooSoon(prefs.getLong(LastShownKey, 0L), now)) return false
        val slots = slots(prefs)
        if (!SupportPromptSchedule.slotDue(slots, now)) return false
        prefs.edit()
            .putString(SlotsKey, slots.filter { it > now }.joinToString(","))
            .apply()
        return true
    }

    fun markShown(context: Context) {
        prefs(context).edit().putLong(LastShownKey, System.currentTimeMillis()).apply()
    }

    private fun weekRunning(prefs: android.content.SharedPreferences, now: Long): Boolean {
        val shown = prefs.getBoolean(FirstShownKey, false)
        if (
            SupportPromptSchedule.windowRunning(
                firstShown = shown,
                windowStart = prefs.getLong(WindowStartKey, 0L),
                now = now,
            )
        ) {
            return true
        }
        if (shown) prefs.edit().also { addWindow(it, now) }.apply()
        return false
    }

    private fun addWindow(editor: android.content.SharedPreferences.Editor, now: Long) {
        editor.putLong(WindowStartKey, now)
            .putLong(OpenAtKey, SupportPromptSchedule.randomTime(now, Random))
            .putString(
                SlotsKey,
                List(SupportPromptSchedule.RandomPromptsPerWeek) {
                    SupportPromptSchedule.randomTime(now, Random)
                }.sorted().joinToString(","),
            )
    }

    private fun slots(prefs: android.content.SharedPreferences): List<Long> =
        prefs.getString(SlotsKey, null).orEmpty().split(',').mapNotNull { it.toLongOrNull() }

    private fun prefs(context: Context) = AppSettings.openSettingsPrefs(context)
}

/**
 * Asks once after the first five minutes of listening, then up to four
 * times a week: one when the app is opened and three at random moments on
 * listened-to songs. Two asks never land closer than twelve hours apart,
 * and every ask waits for a free screen, so playback never stops.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SupportPromptHost(
    enabled: Boolean,
    blocked: Boolean,
    player: PlayerState,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var pending by rememberSaveable { mutableStateOf(false) }
    var open by rememberSaveable { mutableStateOf(false) }
    var showThanks by rememberSaveable { mutableStateOf(false) }

    // First five minutes of listening, then only songs that played for 30s straight.
    LaunchedEffect(enabled, player.isPlaying, player.song?.videoId) {
        if (!enabled || !player.isPlaying) return@LaunchedEffect
        var playedMs = 0L
        while (true) {
            delay(SupportPromptSchedule.StepMs)
            playedMs += SupportPromptSchedule.StepMs
            val now = System.currentTimeMillis()
            if (!SupportPromptStore.firstShown(context)) {
                if (SupportPromptStore.addFirstPlaytime(context, now)) {
                    pending = true
                    return@LaunchedEffect
                }
            } else if (
                playedMs >= SupportPromptSchedule.ListenThresholdMs &&
                SupportPromptStore.songListenedDue(context, now)
            ) {
                pending = true
                return@LaunchedEffect
            }
        }
    }

    // One ask each week follows an app open, once Home has had time to draw.
    LaunchedEffect(enabled, lifecycle) {
        lifecycle.currentStateFlow
            .map { it.isAtLeast(Lifecycle.State.RESUMED) }
            .distinctUntilChanged()
            .collectLatest { onScreen ->
                if (!onScreen) return@collectLatest
                delay(SupportPromptSchedule.AppOpenSettleMs)
                if (enabled && SupportPromptStore.appOpenDue(context, System.currentTimeMillis())) {
                    pending = true
                }
            }
    }

    LaunchedEffect(pending, blocked, enabled) {
        if (pending && enabled && !blocked) {
            SupportPromptStore.markShown(context)
            pending = false
            open = true
        }
    }

    LaunchedEffect(blocked, enabled) {
        if (blocked || !enabled) open = false
        if (!enabled) pending = false
    }

    if (open) {
        ModalBottomSheet(
            onDismissRequest = { open = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SupportBackground,
            contentColor = Color.White,
            scrimColor = Color.Black.copy(alpha = 0.72f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.35f)) },
        ) {
            SupportSheetContent(
                onKofi = {
                    openUrl(context, KofiUrl)
                    open = false
                    showThanks = true
                },
                onBinance = {
                    openUrl(context, BinanceUrl)
                    open = false
                    showThanks = true
                },
                onStar = {
                    openUrl(context, GithubUrl)
                    open = false
                },
                onDismiss = { open = false },
            )
        }
    }

    if (showThanks) {
        SupportThanksDialog(onDismiss = { showThanks = false })
    }
}

@Composable
private fun SupportSheetContent(
    onKofi: () -> Unit,
    onBinance: () -> Unit,
    onStar: () -> Unit,
    onDismiss: () -> Unit,
) {
    var choosingDonate by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp),
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(SupportPurple.copy(alpha = 0.38f), Color.Transparent),
                            radius = 900f,
                        ),
                    ),
            )
            Image(
                painter = painterResource(R.drawable.kuromusic_estrella),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            1f to SupportBackground,
                        ),
                    ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.support_prompt_enjoying),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = Color.White.copy(alpha = 0.6f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.support_prompt_title),
                fontSize = 34.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.1).sp,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.support_prompt_body),
                fontSize = 14.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { choosingDonate = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SupportPurple,
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.support_prompt_donate),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onStar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.support_prompt_star),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(2.dp))
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.support_prompt_later),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.55f),
                )
            }
            Text(
                text = stringResource(R.string.support_prompt_note),
                fontSize = 10.5.sp,
                color = Color.White.copy(alpha = 0.35f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.support_prompt_disable_hint),
                fontSize = 10.5.sp,
                color = Color.White.copy(alpha = 0.28f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
        }
    }

    if (choosingDonate) {
        DonateOptionsDialog(
            onDismiss = { choosingDonate = false },
            onKofi = {
                choosingDonate = false
                onKofi()
            },
            onBinance = {
                choosingDonate = false
                onBinance()
            },
        )
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}
