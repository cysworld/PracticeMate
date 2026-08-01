package com.practicemate.app.feature.metronome

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetronomeScreen(
    viewModel: MetronomeViewModel,
    contentPadding: PaddingValues,
) {
    val bpm by viewModel.bpm.collectAsStateWithLifecycle()
    val beatsPerMeasure by viewModel.beatsPerMeasure.collectAsStateWithLifecycle()
    val beatUnit by viewModel.beatUnit.collectAsStateWithLifecycle()
    val rhythmPattern by viewModel.rhythmPattern.collectAsStateWithLifecycle()
    val soundSet by viewModel.soundSet.collectAsStateWithLifecycle()
    val currentBeat by viewModel.currentBeat.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) viewModel.stopPlayback()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopPlayback()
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
            BeatIndicator(beatsPerMeasure, currentBeat, isPlaying)

            Spacer(Modifier.height(24.dp))

            Text(
                text = bpm.toString(),
                fontSize = 68.sp,
                lineHeight = 74.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
                modifier = Modifier.semantics { contentDescription = "每分钟 $bpm 拍" },
            )
            Text(
                text = "BPM · ${tempoName(bpm)} · $beatsPerMeasure/${beatUnit.denominator}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconButton(onClick = { viewModel.adjustBpm(-1) }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Remove, contentDescription = "减慢一拍")
                }
                Slider(
                    value = bpm.toFloat(),
                    onValueChange = { viewModel.setBpm(it.toInt()) },
                    valueRange = MetronomeEngine.MIN_BPM.toFloat()..MetronomeEngine.MAX_BPM.toFloat(),
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { viewModel.adjustBpm(1) }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = "加快一拍")
                }
            }

            Spacer(Modifier.height(16.dp))
            SectionLabel("音色")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                MetronomeSoundSet.entries.forEachIndexed { index, option ->
                    SegmentedButton(
                        selected = soundSet == option,
                        onClick = { viewModel.setSoundSet(option) },
                        shape = SegmentedButtonDefaults.itemShape(index, MetronomeSoundSet.entries.size),
                        icon = {},
                        label = { Text(option.label) },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel("每小节拍数")
            BeatCountControl(
                beatsPerMeasure = beatsPerMeasure,
                onChange = viewModel::setBeatsPerMeasure,
            )
            Spacer(Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                commonBeatCounts.forEachIndexed { index, beatCount ->
                    SegmentedButton(
                        selected = beatsPerMeasure == beatCount,
                        onClick = { viewModel.setBeatsPerMeasure(beatCount) },
                        shape = SegmentedButtonDefaults.itemShape(index, commonBeatCounts.size),
                        icon = {},
                        label = { Text(beatCount.toString()) },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel("每拍音符")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                BeatUnit.entries.forEachIndexed { index, option ->
                    SegmentedButton(
                        selected = beatUnit == option,
                        onClick = { viewModel.setBeatUnit(option) },
                        shape = SegmentedButtonDefaults.itemShape(index, BeatUnit.entries.size),
                        icon = {},
                        label = { Text(option.label) },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel("节奏型")
            RhythmPatternMenu(
                selected = rhythmPattern,
                onSelected = viewModel::setRhythmPattern,
            )

            Spacer(Modifier.height(28.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                OutlinedButton(onClick = viewModel::tapTempo, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Filled.TouchApp, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("点按测速")
                }

                FilledIconButton(
                    onClick = viewModel::togglePlayback,
                    modifier = Modifier.size(72.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isPlaying) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    ),
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "停止节拍器" else "启动节拍器",
                        modifier = Modifier.size(34.dp),
                    )
                }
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

@Composable
private fun BeatIndicator(
    beatsPerMeasure: Int,
    currentBeat: Int,
    isPlaying: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface,
    ) {
        LazyRow(
            modifier = Modifier.height(62.dp),
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items((0 until beatsPerMeasure).toList()) { index ->
                val active = isPlaying && currentBeat == index
                Box(
                    modifier = Modifier
                        .size(if (index == 0) 22.dp else 16.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                active && index == 0 -> MaterialTheme.colorScheme.secondary
                                active -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                        )
                        .semantics { contentDescription = "第 ${index + 1} 拍" },
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
    )
}

@Composable
private fun BeatCountControl(
    beatsPerMeasure: Int,
    onChange: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            IconButton(onClick = { onChange(beatsPerMeasure - 1) }) {
                Icon(Icons.Filled.Remove, contentDescription = "减少每小节拍数")
            }
            Text(
                text = beatsPerMeasure.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
            IconButton(onClick = { onChange(beatsPerMeasure + 1) }) {
                Icon(Icons.Filled.Add, contentDescription = "增加每小节拍数")
            }
        }
    }
}

@Composable
private fun RhythmPatternMenu(
    selected: RhythmPattern,
    onSelected: (RhythmPattern) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text(selected.label, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ArrowDropDown, contentDescription = "选择节奏型")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            RhythmPattern.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

private fun tempoName(bpm: Int): String = when (bpm) {
    in 30..49 -> "广板"
    in 50..65 -> "柔板"
    in 66..83 -> "行板"
    in 84..109 -> "中板"
    in 110..139 -> "快板"
    in 140..179 -> "甚快板"
    else -> "急板"
}

private val commonBeatCounts = listOf(2, 3, 4, 6)
