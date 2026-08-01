package com.practicemate.app.feature.tuner

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TunerScreen(
    viewModel: TunerViewModel,
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val mode by viewModel.mode.collectAsStateWithLifecycle()
    val reading by viewModel.reading.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val isReferenceTonePlaying by viewModel.isReferenceTonePlaying.collectAsStateWithLifecycle()
    val referenceToneMidi by viewModel.referenceToneMidi.collectAsStateWithLifecycle()
    val referencePitch by viewModel.referencePitch.collectAsStateWithLifecycle()
    val temperament by viewModel.temperament.collectAsStateWithLifecycle()
    val tonic by viewModel.tonic.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val microphoneAvailable = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
    }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (granted && mode == TunerMode.LISTEN) viewModel.startListening()
    }

    val detectedNote = reading?.let {
        PitchMath.noteFromFrequency(
            frequency = it.frequency,
            referenceA4 = referencePitch.toFloat(),
            temperament = temperament,
            tonic = tonic,
        )
    }
    val referenceNote = PitchMath.noteForMidi(
        midiNote = referenceToneMidi,
        referenceA4 = referencePitch.toFloat(),
        temperament = temperament,
        tonic = tonic,
    )

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) viewModel.stopAll()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopAll()
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TunerModeSelector(mode = mode, onModeChange = viewModel::setMode)
            Spacer(Modifier.height(24.dp))

            when (mode) {
                TunerMode.LISTEN -> ListeningPanel(
                    note = detectedNote,
                    reading = reading,
                    isListening = isListening,
                    microphoneAvailable = microphoneAvailable,
                    hasPermission = hasPermission,
                    onToggleListening = {
                        when {
                            isListening -> viewModel.stopListening()
                            hasPermission -> viewModel.startListening()
                            else -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                )

                TunerMode.REFERENCE_TONE -> ReferenceTonePanel(
                    note = referenceNote,
                    isPlaying = isReferenceTonePlaying,
                    onAdjust = viewModel::adjustReferenceTone,
                    onTogglePlayback = viewModel::toggleReferenceTone,
                    canLowerWholeTone = referenceToneMidi - 2 >= TunerViewModel.MIN_REFERENCE_MIDI,
                    canLowerSemitone = referenceToneMidi - 1 >= TunerViewModel.MIN_REFERENCE_MIDI,
                    canRaiseSemitone = referenceToneMidi + 1 <= TunerViewModel.MAX_REFERENCE_MIDI,
                    canRaiseWholeTone = referenceToneMidi + 2 <= TunerViewModel.MAX_REFERENCE_MIDI,
                )
            }

            Spacer(Modifier.height(28.dp))
            ReferencePitchControl(
                referencePitch = referencePitch,
                onReferencePitchChange = viewModel::setReferencePitch,
            )

            Spacer(Modifier.height(16.dp))
            DropdownSetting(
                label = "律制",
                selected = temperament,
                options = Temperament.entries,
                optionLabel = { it.label },
                onSelected = viewModel::setTemperament,
            )

            if (temperament != Temperament.EQUAL) {
                Spacer(Modifier.height(12.dp))
                DropdownSetting(
                    label = "主音 / 调性",
                    selected = tonic,
                    options = PitchClass.entries,
                    optionLabel = { it.label },
                    onSelected = viewModel::setTonic,
                )
            }

            Spacer(Modifier.height(24.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(contentPadding),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TunerModeSelector(
    mode: TunerMode,
    onModeChange: (TunerMode) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        TunerMode.entries.forEachIndexed { index, option ->
            SegmentedButton(
                selected = mode == option,
                onClick = { onModeChange(option) },
                shape = SegmentedButtonDefaults.itemShape(index, TunerMode.entries.size),
                icon = {},
                label = { Text(option.label) },
            )
        }
    }
}

@Composable
private fun ListeningPanel(
    note: NoteReading?,
    reading: TunerReading?,
    isListening: Boolean,
    microphoneAvailable: Boolean,
    hasPermission: Boolean,
    onToggleListening: () -> Unit,
) {
    TuningMeter(cents = note?.cents ?: 0f, hasReading = note != null)

    Spacer(Modifier.height(22.dp))
    Text(
        text = note?.displayName ?: "--",
        fontSize = 68.sp,
        lineHeight = 74.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    )
    Text(
        text = when {
            !isListening -> "尚未开始"
            note == null -> "等待声音"
            abs(note.cents) <= IN_TUNE_CENTS -> "音准正确"
            note.cents < 0 -> "偏低"
            else -> "偏高"
        },
        style = MaterialTheme.typography.titleMedium,
        color = when {
            note != null && abs(note.cents) <= IN_TUNE_CENTS -> MaterialTheme.colorScheme.primary
            note != null -> MaterialTheme.colorScheme.secondary
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
    )

    Spacer(Modifier.height(12.dp))
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Metric(
            label = "频率",
            value = reading?.let { formatFrequency(it.frequency) } ?: "-- Hz",
        )
        Metric(
            label = "偏差",
            value = note?.let { String.format(Locale.US, "%+.1f 音分", it.cents) } ?: "-- 音分",
        )
    }

    Spacer(Modifier.height(24.dp))
    if (!microphoneAvailable) {
        Icon(
            Icons.Filled.MicOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = "此设备没有可用的麦克风",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    } else {
        Button(
            onClick = onToggleListening,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Icon(
                imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                contentDescription = null,
            )
            Spacer(Modifier.size(8.dp))
            Text(
                when {
                    isListening -> "停止校音"
                    hasPermission -> "开始校音"
                    else -> "允许麦克风并开始"
                },
            )
        }
    }
}

@Composable
private fun ReferenceTonePanel(
    note: NoteReading,
    isPlaying: Boolean,
    onAdjust: (Int) -> Unit,
    onTogglePlayback: () -> Unit,
    canLowerWholeTone: Boolean,
    canLowerSemitone: Boolean,
    canRaiseSemitone: Boolean,
    canRaiseWholeTone: Boolean,
) {
    Text(
        text = note.displayName,
        fontSize = 72.sp,
        lineHeight = 78.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    )
    Text(
        text = formatFrequency(note.targetFrequency),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(Modifier.height(28.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ReferenceStepButton("− 全音", canLowerWholeTone, Modifier.weight(1f)) { onAdjust(-2) }
        ReferenceStepButton("− 半音", canLowerSemitone, Modifier.weight(1f)) { onAdjust(-1) }
    }
    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ReferenceStepButton("+ 半音", canRaiseSemitone, Modifier.weight(1f)) { onAdjust(1) }
        ReferenceStepButton("+ 全音", canRaiseWholeTone, Modifier.weight(1f)) { onAdjust(2) }
    }

    Spacer(Modifier.height(20.dp))
    Button(
        onClick = onTogglePlayback,
        modifier = Modifier.fillMaxWidth().height(52.dp),
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.VolumeUp,
            contentDescription = null,
        )
        Spacer(Modifier.size(8.dp))
        Text(if (isPlaying) "停止播放" else "播放目标音")
    }
}

@Composable
private fun ReferenceStepButton(
    text: String,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
    ) {
        Text(text)
    }
}

@Composable
private fun TuningMeter(
    cents: Float,
    hasReading: Boolean,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val inactive = MaterialTheme.colorScheme.outlineVariant
    val tickColor = MaterialTheme.colorScheme.outline
    val needleColor = if (abs(cents) <= IN_TUNE_CENTS) primary else secondary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .semantics {
                        contentDescription = if (hasReading) {
                            "音高偏差 ${cents.toInt()} 音分"
                        } else {
                            "暂无音高读数"
                        }
                    },
            ) {
                val baselineY = size.height * 0.82f
                drawLine(
                    color = inactive,
                    start = Offset(0f, baselineY),
                    end = Offset(size.width, baselineY),
                    strokeWidth = 2.dp.toPx(),
                )
                for (tick in -50..50 step 10) {
                    val x = (tick + 50) / 100f * size.width
                    val major = tick % 25 == 0
                    drawLine(
                        color = if (tick == 0) primary else tickColor,
                        start = Offset(x, baselineY - if (major) 22.dp.toPx() else 12.dp.toPx()),
                        end = Offset(x, baselineY + 4.dp.toPx()),
                        strokeWidth = if (tick == 0) 3.dp.toPx() else 1.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                if (hasReading) {
                    val needleX = (cents.coerceIn(-50f, 50f) + 50f) / 100f * size.width
                    drawLine(
                        color = needleColor,
                        start = Offset(size.width / 2f, baselineY),
                        end = Offset(needleX, 14.dp.toPx()),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("−50", style = MaterialTheme.typography.bodyMedium)
                Text("0", style = MaterialTheme.typography.bodyMedium)
                Text("+50", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ReferencePitchControl(
    referencePitch: Int,
    onReferencePitchChange: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("A4 基准", style = MaterialTheme.typography.titleMedium)
                Text(
                    "430–450 Hz",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { onReferencePitchChange(referencePitch - 1) }) {
                Icon(Icons.Filled.Remove, contentDescription = "降低基准频率")
            }
            Text(
                text = "$referencePitch Hz",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            IconButton(onClick = { onReferencePitchChange(referencePitch + 1) }) {
                Icon(Icons.Filled.Add, contentDescription = "提高基准频率")
            }
        }
    }
}

@Composable
private fun <T> DropdownSetting(
    label: String,
    selected: T,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.widthIn(min = 150.dp),
                    contentPadding = PaddingValues(start = 14.dp, end = 8.dp),
                ) {
                    Text(
                        text = optionLabel(selected),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "选择$label")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(optionLabel(option)) },
                            onClick = {
                                onSelected(option)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun formatFrequency(frequency: Float): String {
    return String.format(Locale.US, "%.2f Hz", frequency)
}

private const val IN_TUNE_CENTS = 5f
