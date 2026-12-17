package org3.sport.timemarker.v1.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FlagCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org3.sport.timemarker.v1.AppSettings
import org3.sport.timemarker.v1.ClockEngine
import org3.sport.timemarker.v1.ClockSync
import org3.sport.timemarker.v1.DateFormats
import org3.sport.timemarker.v1.Flag
import org3.sport.timemarker.v1.Marker
import org3.sport.timemarker.v1.R
import org3.sport.timemarker.v1.SyncSource
import java.util.Date
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    engine: ClockEngine,
    settings: AppSettings,
    markers: List<Marker>,
    onMark: () -> Unit,
    onSecond: () -> Unit,
    onShareAll: () -> Unit,
    onShareOne: (Marker) -> Unit,
    onFlag: (Marker, Flag) -> Unit,
    onDelete: (Marker) -> Unit,
    onOpenSettings: () -> Unit,
) {
    var sheetFor by remember { mutableStateOf<Marker?>(null) }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
        ClockHero(
            engine = engine,
            settings = settings,
            hasMarkers = markers.isNotEmpty(),
            onMark = onMark,
            onSecond = onSecond,
            onShareAll = onShareAll,
            onOpenSettings = onOpenSettings,
        )

        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                stringResource(R.string.markers_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (markers.isNotEmpty()) {
                Text(
                    stringResource(R.string.markers_count, markers.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Box(Modifier.weight(1f)) {
            if (markers.isEmpty()) {
                EmptyState(Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("markers"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(markers, key = { _, m -> m.timestamp }) { index, marker ->
                        MarkerRow(
                            number = markers.size - index,
                            marker = marker,
                            previous = markers.getOrNull(index + 1),
                            onClick = { onShareOne(marker) },
                            onLongClick = { sheetFor = marker },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }

        MarkButton(onMark = onMark, showVolumeHint = settings.volumeMark)
    }
    }

    sheetFor?.let { marker ->
        val current = markers.firstOrNull { it.timestamp == marker.timestamp } ?: marker
        MarkerSheet(
            marker = current,
            onDismiss = { sheetFor = null },
            onFlag = { onFlag(current, it); sheetFor = null },
            onShare = { onShareOne(current); sheetFor = null },
            onDelete = { onDelete(current); sheetFor = null },
        )
    }
}

/** Fires [action] as soon as the finger touches down: every millisecond counts. */
private fun Modifier.onPressDown(action: () -> Unit, onRelease: () -> Unit = {}, pressed: (Boolean) -> Unit = {}) =
    pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            action()
            pressed(true)
            waitForUpOrCancellation()
            pressed(false)
            onRelease()
        }
    }

@Composable
private fun ClockHero(
    engine: ClockEngine,
    settings: AppSettings,
    hasMarkers: Boolean,
    onMark: () -> Unit,
    onSecond: () -> Unit,
    onShareAll: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val view = LocalView.current
    val currentOnMark by rememberUpdatedState(onMark)
    val currentOnSecond by rememberUpdatedState(onSecond)
    val currentSync by rememberUpdatedState(settings.clockSync)
    var pressed by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(engine.preciseNow().time) }
    var precision by remember { mutableLongStateOf(0L) }
    val pulse = remember { Animatable(0f) }

    LaunchedEffect(engine) {
        var lastSecond = -1L
        while (true) {
            withFrameMillis { }
            val now = engine.preciseNow()
            nowMs = now.time
            precision = if (engine.isPrecisionAccurate(currentSync)) now.precision else 0
            val second = now.time / 1000
            if (second != lastSecond) {
                if (lastSecond != -1L) currentOnSecond()
                lastSecond = second
                launch {
                    pulse.snapTo(1f)
                    pulse.animateTo(0f, tween(600))
                }
            }
        }
    }

    val date = Date(nowMs)
    val shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
    val markLabel = stringResource(R.string.mark)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (pressed) Brand.heroGradientPressed else Brand.heroGradient)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 8.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.app_name),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (hasMarkers) {
                IconButton(onClick = onShareAll) {
                    Icon(Icons.Outlined.Share, stringResource(R.string.share), tint = Color.White)
                }
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Outlined.Settings, stringResource(R.string.settings), tint = Color.White)
            }
        }

        // The clock itself is a big mark button (the toolbar above is not).
        Column(
            Modifier
                .fillMaxWidth()
                .onPressDown(
                    action = {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        currentOnMark()
                    },
                    pressed = { pressed = it },
                )
                .semantics {
                    role = Role.Button
                    contentDescription = markLabel
                    onClick { currentOnMark(); true }
                }
                .padding(top = 12.dp, bottom = 24.dp),
        ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PulsePin(pulse.value, Modifier.size(14.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                DateFormats.clockDayOfWeek().format(date).uppercase(),
                color = Brand.Ice,
                style = MaterialTheme.typography.labelLarge,
                letterSpacing = 2.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                DateFormats.clockMonthDate().format(date),
                color = Brand.Ice,
                style = MaterialTheme.typography.labelLarge,
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                DateFormats.clockHhMm().format(date) + ":" + DateFormats.clockSs().format(date),
                color = Color.White,
                style = ClockTextStyle,
                maxLines = 1,
            )
            Text(
                "." + DateFormats.clockMs().format(date),
                color = Brand.Ice.copy(alpha = 0.85f),
                style = ClockTextStyle.copy(fontSize = 30.sp, letterSpacing = 0.sp),
                maxLines = 1,
                modifier = Modifier.padding(start = 2.dp, bottom = 9.dp),
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            HeroChip(
                label = stringResource(R.string.precision),
                value = if (precision > 0) "± $precision ms" else stringResource(R.string.not_available),
            )
            SyncChip(engine, settings.clockSync, nowMs)
        }
        }
    }
}

@Composable
private fun PulsePin(pulse: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .scale(1f + pulse * 0.35f)
            .drawBehind {
                drawCircle(Brand.Ice.copy(alpha = 0.35f + 0.5f * pulse), style = Stroke(width = 2.dp.toPx()))
                drawCircle(Color.White.copy(alpha = 0.6f + 0.4f * pulse), radius = size.minDimension / 4f, center = Offset(size.width / 2, size.height / 2))
            }
    )
}

@Composable
private fun HeroChip(label: String, value: String, dot: Color? = null) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dot != null) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(6.dp))
        }
        if (label.isNotEmpty()) {
            Text(label, color = Brand.Ice.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(6.dp))
        }
        Text(
            value,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge.merge(TabularNumbers),
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun SyncChip(engine: ClockEngine, sync: ClockSync, nowMs: Long) {
    // nowMs is passed in so that the chip refreshes together with the clock.
    if (nowMs < 0) return
    val since = engine.timeFromLastSync()
    val source = engine.lastSyncSource
    val (dot, text) = when {
        sync == ClockSync.OFF -> Color(0xFF9AA4B5) to stringResource(R.string.sync_off)
        since == null || source == SyncSource.NONE -> Color(0xFFF2C230) to stringResource(R.string.sync_waiting)
        else -> {
            val name = stringResource(if (source == SyncSource.GPS) R.string.sync_gps else R.string.sync_ntp)
            val fresh = since <= ClockEngine.ALLOWED_TIME_FROM_LAST_SYNC
            (if (fresh) Color(0xFF34D399) else Color(0xFFF2C230)) to
                stringResource(R.string.sync_ago, name, (since / 1000).toInt())
        }
    }
    HeroChip(label = "", value = text, dot = dot)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MarkerRow(
    number: Int,
    marker: Marker,
    previous: Marker?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    onLongClick()
                },
            ),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val flagged = marker.flag != Flag.NONE
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (flagged) marker.flag.color else MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$number",
                    style = MaterialTheme.typography.labelLarge.merge(TabularNumbers),
                    fontWeight = FontWeight.Bold,
                    color = if (flagged) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    DateFormats.listTime().format(marker.date),
                    style = MaterialTheme.typography.titleLarge.merge(TabularNumbers),
                    fontWeight = FontWeight.Medium,
                )
                Row {
                    Text(
                        DateFormats.listDate().format(marker.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (previous != null) {
                        Text(
                            "  ·  +" + formatSplit(marker.timestamp - previous.timestamp),
                            style = MaterialTheme.typography.bodySmall.merge(TabularNumbers),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                if (flagged) {
                    Icon(
                        Icons.Filled.Flag,
                        contentDescription = stringResource(marker.flag.label),
                        tint = marker.flag.color,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    Marker.formatPrecision(marker.precision),
                    style = MaterialTheme.typography.labelMedium.merge(TabularNumbers),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Formats an interval between two markers as [h:]mm:ss.SSS. */
internal fun formatSplit(deltaMs: Long): String {
    val ms = abs(deltaMs)
    val h = ms / 3_600_000
    val m = ms / 60_000 % 60
    val s = ms / 1000 % 60
    val milli = ms % 1000
    return if (h > 0) "%d:%02d:%02d.%03d".format(h, m, s, milli)
    else "%02d:%02d.%03d".format(m, s, milli)
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier.padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.Timer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.empty_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun MarkButton(onMark: () -> Unit, showVolumeHint: Boolean) {
    val view = LocalView.current
    val currentOnMark by rememberUpdatedState(onMark)
    var pressed by remember { mutableStateOf(false) }
    val label = stringResource(R.string.mark)
    Column(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp)
            .animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(76.dp)
                .scale(if (pressed) 0.97f else 1f)
                .clip(MaterialTheme.shapes.large)
                .background(if (pressed) Brand.heroGradientPressed else Brand.buttonGradient)
                .onPressDown(
                    action = {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        currentOnMark()
                    },
                    pressed = { pressed = it },
                )
                .semantics {
                    role = Role.Button
                    contentDescription = label
                    onClick { currentOnMark(); true }
                }
                .testTag("mark"),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulsePin(0f, Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    label.uppercase(),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 4.sp,
                )
            }
        }
        if (showVolumeHint) {
            Text(
                stringResource(R.string.mark_hint_volume),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MarkerSheet(
    marker: Marker,
    onDismiss: () -> Unit,
    onFlag: (Flag) -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
    ) {
        Column(Modifier.padding(bottom = 16.dp)) {
            Text(
                DateFormats.listTime().format(marker.date),
                style = MaterialTheme.typography.headlineSmall.merge(TabularNumbers),
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Text(
                stringResource(R.string.flag_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 8.dp),
            )
            Flag.entries.forEach { flag ->
                ListItem(
                    selected = marker.flag == flag,
                    onClick = { onFlag(flag) },
                    leadingContent = {
                        if (flag == Flag.NONE) {
                            Icon(Icons.Outlined.FlagCircle, null, tint = MaterialTheme.colorScheme.outline)
                        } else {
                            Icon(Icons.Filled.Flag, null, tint = flag.color)
                        }
                    },
                    trailingContent = { RadioButton(selected = marker.flag == flag, onClick = null) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                ) { Text(stringResource(flag.label)) }
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp, horizontal = 24.dp))
            ListItem(
                onClick = onShare,
                leadingContent = { Icon(Icons.AutoMirrored.Outlined.Send, null) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            ) { Text(stringResource(R.string.share_marker)) }
            ListItem(
                onClick = onDelete,
                leadingContent = { Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            ) { Text(stringResource(R.string.delete_marker), color = MaterialTheme.colorScheme.error) }
        }
    }
}
