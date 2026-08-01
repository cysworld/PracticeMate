package com.practicemate.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.practicemate.app.feature.glossary.GlossaryScreen
import com.practicemate.app.feature.metronome.MetronomeScreen
import com.practicemate.app.feature.metronome.MetronomeViewModel
import com.practicemate.app.feature.tuner.TunerScreen
import com.practicemate.app.feature.tuner.TunerViewModel

private data class AppDestination(
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

private val destinations = listOf(
    AppDestination("节拍器", Icons.Outlined.Timer, Icons.Filled.Timer),
    AppDestination("校音器", Icons.Outlined.GraphicEq, Icons.Filled.GraphicEq),
    AppDestination("术语", Icons.Outlined.MenuBook, Icons.Filled.MenuBook),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeMateApp(
    metronomeViewModel: MetronomeViewModel = viewModel(),
    tunerViewModel: TunerViewModel = viewModel(),
) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(destinations[selectedIndex].title) },
            )
        },
        bottomBar = {
            NavigationBar(tonalElevation = 0.dp) {
                destinations.forEachIndexed { index, destination ->
                    val selected = selectedIndex == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedIndex = index },
                        icon = {
                            Icon(
                                imageVector = if (selected) destination.selectedIcon else destination.icon,
                                contentDescription = destination.title,
                            )
                        },
                        label = { Text(destination.title) },
                    )
                }
            }
        },
    ) { contentPadding ->
        when (selectedIndex) {
            0 -> MetronomeScreen(
                viewModel = metronomeViewModel,
                contentPadding = contentPadding,
            )

            1 -> TunerScreen(
                viewModel = tunerViewModel,
                contentPadding = contentPadding,
            )

            else -> GlossaryScreen(contentPadding = contentPadding)
        }
    }
}

