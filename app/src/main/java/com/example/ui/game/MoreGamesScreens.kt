package com.example.ui.game

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.random.Random

// Audio, Gestures, and Coroutines imports
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.sin
import kotlin.math.PI
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class MoreGamesType {
    NONE,
    MINESWEEPER,
    PUZZLE,
    BLOCK_BLAST
}

enum class MultiplayerStep {
    HOME,
    PLAYER_SELECT,
    ROUND_SELECT,
    GAME_ARENA
}

@Composable
fun MoreGamesScreen(viewModel: GameViewModel) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    var activeGame by rememberSaveable { mutableStateOf(MoreGamesType.NONE) }

    val accentColor = if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary
    val secondaryAccent = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.secondary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Crossfade(targetState = activeGame, label = "GameCrossfade") { state ->
            when (state) {
                MoreGamesType.NONE -> {
                    MoreGamesPortalMenu(
                        themeMode = themeMode,
                        accentColor = accentColor,
                        secondaryAccent = secondaryAccent,
                        onBack = { viewModel.showMenu() },
                        onSelectGame = { activeGame = it }
                    )
                }
                MoreGamesType.MINESWEEPER -> {
                    MinesweeperScreen(
                        themeMode = themeMode,
                        accentColor = accentColor,
                        onBack = { activeGame = MoreGamesType.NONE }
                    )
                }
                MoreGamesType.PUZZLE -> {
                    SlidePuzzleScreen(
                        themeMode = themeMode,
                        accentColor = accentColor,
                        onBack = { activeGame = MoreGamesType.NONE }
                    )
                }
                MoreGamesType.BLOCK_BLAST -> {
                    BlockBlastScreen(
                        themeMode = themeMode,
                        accentColor = accentColor,
                        onBack = { activeGame = MoreGamesType.NONE }
                    )
                }
            }
        }
    }
}

// ==========================================
// 1. MORE GAMES PORTAL MENU
// ==========================================
@Composable
fun MoreGamesPortalMenu(
    themeMode: ThemeMode,
    accentColor: Color,
    secondaryAccent: Color,
    onBack: () -> Unit,
    onSelectGame: (MoreGamesType) -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(0) } // 0 = SOLO ARCADE, 1 = MULTIPLAYER
    var multiplayerStep by rememberSaveable { mutableStateOf(MultiplayerStep.HOME) }
    var selectedMultiplayerGame by rememberSaveable { mutableStateOf("") }
    var selectedPlayers by rememberSaveable { mutableStateOf(2) }
    var selectedRounds by rememberSaveable { mutableStateOf("1") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top row with context-aware back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    RetroSoundEffects.playClick()
                    if (selectedTab == 1 && multiplayerStep != MultiplayerStep.HOME) {
                        multiplayerStep = when (multiplayerStep) {
                            MultiplayerStep.PLAYER_SELECT -> MultiplayerStep.HOME
                            MultiplayerStep.ROUND_SELECT -> MultiplayerStep.PLAYER_SELECT
                            MultiplayerStep.GAME_ARENA -> MultiplayerStep.ROUND_SELECT
                            else -> MultiplayerStep.HOME
                        }
                    } else {
                        onBack()
                    }
                },
                modifier = Modifier
                    .shadow(if (themeMode == ThemeMode.NEON) 8.dp else 2.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (selectedTab == 1) NeonPink else accentColor
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = if (selectedTab == 1) {
                    when (multiplayerStep) {
                        MultiplayerStep.HOME -> "MULTIPLAYER HOME"
                        MultiplayerStep.PLAYER_SELECT -> "PLAYER SELECT"
                        MultiplayerStep.ROUND_SELECT -> "ROUND SELECT"
                        MultiplayerStep.GAME_ARENA -> "GAME ARENA"
                    }
                } else {
                    "RETRO PORTAL"
                },
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (selectedTab == 1) NeonPink else accentColor
            )
        }

        // Hero Header
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (selectedTab == 1) "MULTIPLAYER" else "MORE GAMES",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                color = if (selectedTab == 1) NeonPink else (if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary),
                textAlign = TextAlign.Center
            )
            Text(
                text = if (selectedTab == 1) "LOCAL DUELS & PARTY MATCHES" else "RETRO ARCADE MINI SUITE",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = secondaryAccent,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Custom High-Polish Tab Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .background(
                    if (themeMode == ThemeMode.NEON) Color.Black.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = if (themeMode == ThemeMode.NEON) {
                        if (selectedTab == 0) NeonCyan.copy(alpha = 0.3f) else NeonPink.copy(alpha = 0.3f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabs = listOf("SOLO ARCADE", "MULTIPLAYER")
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                val tabColor = if (index == 0) NeonCyan else NeonPink
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) {
                                if (themeMode == ThemeMode.NEON) tabColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primaryContainer
                            } else Color.Transparent
                        )
                        .clickable {
                            RetroSoundEffects.playClick()
                            selectedTab = index
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isSelected) {
                            if (themeMode == ThemeMode.NEON) tabColor else MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        }
                    )
                }
            }
        }

        // Main Content Area depending on Active Tab
        if (selectedTab == 0) {
            // Game Selection list
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Minesweeper Card
                PortalCard(
                    title = "MINESWEEPER",
                    desc = "Clear the minefield using tactical logic & radar warnings.",
                    icon = Icons.Default.GridOn,
                    neonColor = NeonCyan,
                    themeMode = themeMode,
                    onClick = { RetroSoundEffects.playClick(); onSelectGame(MoreGamesType.MINESWEEPER) }
                )

                // Slide Puzzle Card
                PortalCard(
                    title = "SLIDE PUZZLE",
                    desc = "Arrange tiles in chronological order. 100% solvable layout.",
                    icon = Icons.Default.Extension,
                    neonColor = NeonPurple,
                    themeMode = themeMode,
                    onClick = { RetroSoundEffects.playClick(); onSelectGame(MoreGamesType.PUZZLE) }
                )

                // Block Blast Card
                PortalCard(
                    title = "BLOCK BLAST",
                    desc = "Tap-to-fit blocks into the grid. Clear full lines to score combo cascades!",
                    icon = Icons.Default.Widgets,
                    neonColor = NeonPink,
                    themeMode = themeMode,
                    onClick = { RetroSoundEffects.playClick(); onSelectGame(MoreGamesType.BLOCK_BLAST) }
                )
            }
        } else {
            // Multiplayer configuration and arena step flow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
            ) {
                when (multiplayerStep) {
                    MultiplayerStep.HOME -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "IZABERI IGRU",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.primary
                                )
                                
                                Button(
                                    onClick = {
                                        RetroSoundEffects.playPowerup()
                                        val games = listOf("Reakcija", "Dodirni prvi", "Placeholder")
                                        selectedMultiplayerGame = games.random()
                                        multiplayerStep = MultiplayerStep.PLAYER_SELECT
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (themeMode == ThemeMode.NEON) NeonPink.copy(alpha = 0.2f) else MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.outline
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shuffle,
                                        contentDescription = "Random",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "RANDOM",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            val mpGames = listOf(
                                Triple("Reakcija", "Testiraj reflekse! Klikni čim se ekran promeni.", NeonCyan),
                                Triple("Dodirni prvi", "Ko prvi dodirne taster na svojoj polovini dobija poen.", NeonGreen),
                                Triple("Placeholder", "Misteriozna igra stiže uskoro u retro kabinet.", NeonPurple)
                            )
                            
                            mpGames.forEach { (name, desc, color) ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            RetroSoundEffects.playClick()
                                            selectedMultiplayerGame = name
                                            multiplayerStep = MultiplayerStep.PLAYER_SELECT
                                        }
                                        .shadow(if (themeMode == ThemeMode.NEON) 8.dp else 1.dp, RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                                    ),
                                    border = CardDefaults.outlinedCardBorder(enabled = true).copy(
                                        width = if (themeMode == ThemeMode.NEON) 2.dp else 1.dp,
                                        brush = SolidColor(if (themeMode == ThemeMode.NEON) color.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(
                                                    if (themeMode == ThemeMode.NEON) color.copy(alpha = 0.12f)
                                                    else MaterialTheme.colorScheme.primaryContainer,
                                                    CircleShape
                                                )
                                                .border(1.dp, color.copy(alpha = 0.4f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when (name) {
                                                    "Reakcija" -> Icons.Default.FlashOn
                                                    "Dodirni prvi" -> Icons.Default.TouchApp
                                                    else -> Icons.Default.VideogameAsset
                                                },
                                                contentDescription = null,
                                                tint = color,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = name,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 15.sp,
                                                color = if (themeMode == ThemeMode.NEON) color else MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = desc,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    MultiplayerStep.PLAYER_SELECT -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "BROJ IGRAČA",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.primary
                            )
                            
                            Text(
                                text = "Izaberi format lokalnog dvoboja na istom ekranu:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            val options = listOf(
                                Triple("1v1 (2)", "Klasičan duel u dvoje", NeonCyan),
                                Triple("1v2 (3)", "Trosmerni haotični meč", NeonGreen),
                                Triple("1v3 (4)", "Maksimalna borba u četvoro", NeonPink)
                            )
                            
                            options.forEach { (label, desc, color) ->
                                val playerCount = when (label) {
                                    "1v1 (2)" -> 2
                                    "1v2 (3)" -> 3
                                    else -> 4
                                }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            RetroSoundEffects.playClick()
                                            selectedPlayers = playerCount
                                            multiplayerStep = MultiplayerStep.ROUND_SELECT
                                        }
                                        .shadow(if (themeMode == ThemeMode.NEON) 8.dp else 1.dp, RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                                    ),
                                    border = CardDefaults.outlinedCardBorder(enabled = true).copy(
                                        width = if (themeMode == ThemeMode.NEON) 2.dp else 1.dp,
                                        brush = SolidColor(if (themeMode == ThemeMode.NEON) color.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(
                                                    if (themeMode == ThemeMode.NEON) color.copy(alpha = 0.12f)
                                                    else MaterialTheme.colorScheme.primaryContainer,
                                                    CircleShape
                                                )
                                                .border(1.dp, color.copy(alpha = 0.4f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when (playerCount) {
                                                    2 -> Icons.Default.Person
                                                    3 -> Icons.Default.People
                                                    else -> Icons.Default.Groups
                                                },
                                                contentDescription = null,
                                                tint = color,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = label,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 16.sp,
                                                color = if (themeMode == ThemeMode.NEON) color else MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = desc,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    MultiplayerStep.ROUND_SELECT -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "BROJ RUNDI",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.primary
                            )
                            
                            Text(
                                text = "Odaberi broj rundi potrebnih za pobedu:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            val roundsList = listOf(
                                Triple("1", "Brza runda za instant pobednika", NeonCyan),
                                Triple("3", "Standardni duel do 2 pobede", NeonGreen),
                                Triple("5", "Ozbiljan duel do 3 pobede", NeonPurple),
                                Triple("Infinite", "Igraj beskonačno bez limita", NeonPink)
                            )
                            
                            roundsList.forEach { (rounds, desc, color) ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            RetroSoundEffects.playClick()
                                            selectedRounds = rounds
                                            multiplayerStep = MultiplayerStep.GAME_ARENA
                                        }
                                        .shadow(if (themeMode == ThemeMode.NEON) 8.dp else 1.dp, RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                                    ),
                                    border = CardDefaults.outlinedCardBorder(enabled = true).copy(
                                        width = if (themeMode == ThemeMode.NEON) 2.dp else 1.dp,
                                        brush = SolidColor(if (themeMode == ThemeMode.NEON) color.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(
                                                    if (themeMode == ThemeMode.NEON) color.copy(alpha = 0.12f)
                                                    else MaterialTheme.colorScheme.primaryContainer,
                                                    CircleShape
                                                )
                                                .border(1.dp, color.copy(alpha = 0.4f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when (rounds) {
                                                    "1" -> Icons.Default.Filter1
                                                    "3" -> Icons.Default.Filter3
                                                    "5" -> Icons.Default.Filter5
                                                    else -> Icons.Default.AllInclusive
                                                },
                                                contentDescription = null,
                                                tint = color,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (rounds == "Infinite") "Beskonačno (Infinite)" else "$rounds Runda",
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 16.sp,
                                                color = if (themeMode == ThemeMode.NEON) color else MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = desc,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    MultiplayerStep.GAME_ARENA -> {
                        val gameColor = when (selectedMultiplayerGame) {
                            "Reakcija" -> NeonCyan
                            "Dodirni prvi" -> NeonGreen
                            "Placeholder" -> NeonPurple
                            else -> NeonPink
                        }
                        
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 12.dp)
                            ) {
                                Text(
                                    text = "ARENA AKTIVNA",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonPink,
                                    modifier = Modifier
                                        .border(1.dp, NeonPink.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Text(
                                    text = selectedMultiplayerGame.uppercase(),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = gameColor,
                                    textAlign = TextAlign.Center
                                )
                                
                                Text(
                                    text = "LOKALNI MULTIPLAYER",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(vertical = 12.dp)
                                    .shadow(if (themeMode == ThemeMode.NEON) 16.dp else 2.dp, RoundedCornerShape(20.dp)),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (themeMode == ThemeMode.NEON) Color.Black.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                ),
                                border = BorderStroke(
                                    width = 2.dp,
                                    color = gameColor
                                )
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val infiniteTransition = rememberInfiniteTransition(label = "pulsing")
                                    val scale by infiniteTransition.animateFloat(
                                        initialValue = 0.92f,
                                        targetValue = 1.08f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(1200, easing = FastOutSlowInEasing),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "pulse_scale"
                                    )
                                    
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val radius = size.minDimension / 3 * scale
                                        drawCircle(
                                            color = gameColor.copy(alpha = 0.05f),
                                            radius = radius
                                        )
                                        drawCircle(
                                            color = gameColor.copy(alpha = 0.1f),
                                            radius = radius * 0.7f
                                        )
                                    }
                                    
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SportsEsports,
                                            contentDescription = null,
                                            tint = gameColor,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Igra u toku: $selectedPlayers igrača, $selectedRounds rundi",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 22.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Uđi u arenu i savladaj protivnike!",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            
                            Button(
                                onClick = {
                                    RetroSoundEffects.playClick()
                                    multiplayerStep = MultiplayerStep.HOME
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (themeMode == ThemeMode.NEON) NeonPink.copy(alpha = 0.15f) else MaterialTheme.colorScheme.errorContainer,
                                    contentColor = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.onErrorContainer
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.ExitToApp, contentDescription = "Exit")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ZAVRŠI IGRU / QUIT GAME",
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Footer copyright info
        Text(
            text = "SYSTEM READY - PORTAL ENVELOPE v1.4",
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@Composable
fun PortalCard(
    title: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    neonColor: Color,
    themeMode: ThemeMode,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(if (themeMode == ThemeMode.NEON) 8.dp else 1.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        ),
        border = CardDefaults.outlinedCardBorder(enabled = true).copy(
            width = if (themeMode == ThemeMode.NEON) 2.dp else 1.dp,
            brush = SolidColor(if (themeMode == ThemeMode.NEON) neonColor.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (themeMode == ThemeMode.NEON) neonColor.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.primaryContainer,
                        CircleShape
                    )
                    .border(1.dp, neonColor.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = neonColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp,
                    color = if (themeMode == ThemeMode.NEON) neonColor else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }

            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = neonColor.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}


// ==========================================
// 2. MINESWEEPER SCREEN
// ==========================================
data class MineCell(
    val row: Int,
    val col: Int,
    var isMine: Boolean = false,
    var isRevealed: Boolean = false,
    var isFlagged: Boolean = false,
    var neighborMines: Int = 0
)

@Composable
fun MinesweeperScreen(
    themeMode: ThemeMode,
    accentColor: Color,
    onBack: () -> Unit
) {
    val size = 8
    val mineCount = 10

    // Board State
    var boardState by remember { mutableStateOf(List(size) { r -> List(size) { c -> MineCell(r, c) } }) }
    var minesPlaced by remember { mutableStateOf(false) }
    var gameStatus by remember { mutableStateOf("PLAYING") } // PLAYING, WON, LOST
    var flagMode by remember { mutableStateOf(false) } // true = flag, false = reveal

    // Derived states
    val totalFlags = boardState.flatten().count { it.isFlagged }
    val minesLeft = (mineCount - totalFlags).coerceAtLeast(0)

    fun initializeBoard(firstRow: Int, firstCol: Int) {
        val r = Random(System.currentTimeMillis())
        val newBoard = List(size) { row -> List(size) { col -> MineCell(row, col) } }

        // Keep putting mines until we have exactly mineCount
        var placed = 0
        while (placed < mineCount) {
            val mr = r.nextInt(size)
            val mc = r.nextInt(size)

            // Don't place mine on the first clicked cell or its immediate neighbors
            val isSafeDistance = kotlin.math.abs(mr - firstRow) > 1 || kotlin.math.abs(mc - firstCol) > 1
            if (!newBoard[mr][mc].isMine && (isSafeDistance || (mr != firstRow && mc != firstCol))) {
                newBoard[mr][mc].isMine = true
                placed++
            }
        }

        // Calculate Neighbor counts
        for (row in 0 until size) {
            for (col in 0 until size) {
                if (newBoard[row][col].isMine) continue
                var count = 0
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        val nr = row + dr
                        val nc = col + dc
                        if (nr in 0 until size && nc in 0 until size && newBoard[nr][nc].isMine) {
                            count++
                        }
                    }
                }
                newBoard[row][col].neighborMines = count
            }
        }

        boardState = newBoard
        minesPlaced = true
    }

    fun checkWinCondition(currentBoard: List<List<MineCell>>): Boolean {
        // Win when all non-mine cells are revealed
        return currentBoard.flatten().all { it.isMine || it.isRevealed }
    }

    fun revealCell(row: Int, col: Int) {
        if (gameStatus != "PLAYING") return
        val current = boardState.map { rList -> rList.map { it.copy() } }

        // Place mines safely if first click
        if (!minesPlaced) {
            initializeBoard(row, col)
            revealCell(row, col)
            return
        }

        val cell = current[row][col]
        if (cell.isRevealed || cell.isFlagged) return

        cell.isRevealed = true

        if (cell.isMine) {
            // Lost game! Reveal all mines
            current.flatten().forEach {
                if (it.isMine) it.isRevealed = true
            }
            boardState = current
            gameStatus = "LOST"
            RetroSoundEffects.playExplosion()
            return
        }

        // Flood fill if neighborMines is 0
        if (cell.neighborMines == 0) {
            val queue = mutableListOf(Pair(row, col))
            while (queue.isNotEmpty()) {
                val (currRow, currCol) = queue.removeAt(0)
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        val nr = currRow + dr
                        val nc = currCol + dc
                        if (nr in 0 until size && nc in 0 until size) {
                            val neighbor = current[nr][nc]
                            if (!neighbor.isRevealed && !neighbor.isMine && !neighbor.isFlagged) {
                                neighbor.isRevealed = true
                                if (neighbor.neighborMines == 0) {
                                    queue.add(Pair(nr, nc))
                                }
                            }
                        }
                    }
                }
            }
        }

        boardState = current
        if (checkWinCondition(current)) {
            gameStatus = "WON"
            RetroSoundEffects.playWin()
        } else {
            RetroSoundEffects.playMinesweeperReveal()
        }
    }

    fun toggleFlag(row: Int, col: Int) {
        if (gameStatus != "PLAYING") return
        if (!minesPlaced) return // Can't flag on first click
        val current = boardState.map { rList -> rList.map { it.copy() } }
        val cell = current[row][col]
        if (cell.isRevealed) return
        cell.isFlagged = !cell.isFlagged
        boardState = current
        RetroSoundEffects.playMinesweeperFlag()
    }

    fun resetGame() {
        boardState = List(size) { r -> List(size) { c -> MineCell(r, c) } }
        minesPlaced = false
        gameStatus = "PLAYING"
    }

    // Colors mapping for neighbor numbers
    fun getNumberColor(count: Int): Color {
        return when (count) {
            1 -> NeonCyan
            2 -> NeonGreen
            3 -> NeonPink
            4 -> NeonPurple
            5 -> Color(0xFFFF5722) // Neon Orange
            else -> Color.Yellow
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { RetroSoundEffects.playClick(); onBack() },
                modifier = Modifier
                    .shadow(if (themeMode == ThemeMode.NEON) 6.dp else 2.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = accentColor)
            }

            Text(
                text = "MINESWEEPER",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary
            )

            // Cute Minesweeper Smile Button
            IconButton(
                onClick = { RetroSoundEffects.playClick(); resetGame() },
                modifier = Modifier
                    .size(40.dp)
                    .shadow(if (themeMode == ThemeMode.NEON) 8.dp else 2.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .border(
                        1.dp,
                        if (themeMode == ThemeMode.NEON) NeonPurple else MaterialTheme.colorScheme.outlineVariant,
                        CircleShape
                    )
            ) {
                Text(
                    text = when (gameStatus) {
                        "WON" -> "😎"
                        "LOST" -> "💀"
                        else -> "😊"
                    },
                    fontSize = 18.sp
                )
            }
        }

        // Hud Panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                .border(
                    1.dp,
                    if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(12.dp)
                )
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Dangerous, contentDescription = null, tint = NeonPink, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "RADAR: $minesLeft",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Mode Selector Toggle
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (!flagMode) accentColor.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { flagMode = false }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (!flagMode) accentColor else Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("DIG", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = if (!flagMode) MaterialTheme.colorScheme.onSurface else Color.Gray)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (flagMode) NeonPink.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { flagMode = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (flagMode) NeonPink else Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("FLAG", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = if (flagMode) MaterialTheme.colorScheme.onSurface else Color.Gray)
                    }
                }
            }
        }

        // Board Area
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                .border(
                    2.dp,
                    if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(12.dp)
                )
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (row in 0 until size) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until size) {
                            val cell = boardState[row][col]

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (cell.isRevealed) {
                                            if (cell.isMine) NeonPink.copy(alpha = 0.4f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                        } else {
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (cell.isRevealed) {
                                            Color.Transparent
                                        } else {
                                            if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.3f)
                                            else MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable {
                                        if (flagMode) {
                                            toggleFlag(row, col)
                                        } else {
                                            revealCell(row, col)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (cell.isRevealed) {
                                    if (cell.isMine) {
                                        Icon(
                                            imageVector = Icons.Default.Dangerous,
                                            contentDescription = "MINE",
                                            tint = Color.Red,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else if (cell.neighborMines > 0) {
                                        Text(
                                            text = cell.neighborMines.toString(),
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            color = getNumberColor(cell.neighborMines)
                                        )
                                    }
                                } else if (cell.isFlagged) {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = "FLAG",
                                        tint = NeonPink,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Win / Lose Banner
        AnimatedVisibility(
            visible = gameStatus != "PLAYING",
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (gameStatus == "WON") NeonGreen.copy(alpha = 0.15f) else NeonPink.copy(alpha = 0.15f)
                ),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder(enabled = true).copy(
                    width = 1.dp,
                    brush = SolidColor(if (gameStatus == "WON") NeonGreen else NeonPink)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (gameStatus == "WON") "VICTORY ACHIEVED" else "RADAR SHUTDOWN",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (gameStatus == "WON") NeonGreen else NeonPink
                    )
                    Text(
                        text = if (gameStatus == "WON") "You swept the field flawlessly!" else "Kaboom! Better luck next run.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}


// ==========================================
// 3. SOLVABLE SLIDE PUZZLE SCREEN
// ==========================================
@Composable
fun SlidePuzzleScreen(
    themeMode: ThemeMode,
    accentColor: Color,
    onBack: () -> Unit
) {
    // 3x3 Slide Puzzle (numbers 1-8 and empty blank space 0)
    var board by remember { mutableStateOf(listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)) }
    var moves by remember { mutableStateOf(0) }
    var gameWon by remember { mutableStateOf(false) }

    fun shuffleBoard() {
        val current = board.toMutableList()
        val random = Random(System.currentTimeMillis())

        // Shuffle by making valid moves from solved state to guarantee solvability
        var movesCount = 0
        while (movesCount < 100) {
            val emptyIndex = current.indexOf(0)
            val emptyRow = emptyIndex / 3
            val emptyCol = emptyIndex % 3

            // Find valid adjacent moves
            val validIndices = mutableListOf<Int>()
            if (emptyRow > 0) validIndices.add(emptyIndex - 3) // Up
            if (emptyRow < 2) validIndices.add(emptyIndex + 3) // Down
            if (emptyCol > 0) validIndices.add(emptyIndex - 1) // Left
            if (emptyCol < 2) validIndices.add(emptyIndex + 1) // Right

            val nextIndex = validIndices[random.nextInt(validIndices.size)]
            current[emptyIndex] = current[nextIndex]
            current[nextIndex] = 0
            movesCount++
        }

        board = current
        moves = 0
        gameWon = false
    }

    // Shuffle once on start
    LaunchedEffect(Unit) {
        shuffleBoard()
    }

    fun makeMove(index: Int) {
        if (gameWon) return

        val emptyIndex = board.indexOf(0)
        val clickedRow = index / 3
        val clickedCol = index % 3
        val emptyRow = emptyIndex / 3
        val emptyCol = emptyIndex % 3

        val isAdjacent = (kotlin.math.abs(clickedRow - emptyRow) + kotlin.math.abs(clickedCol - emptyCol)) == 1

        if (isAdjacent) {
            val nextBoard = board.toMutableList()
            nextBoard[emptyIndex] = board[index]
            nextBoard[index] = 0
            board = nextBoard
            moves++

            // Check solved: [1, 2, 3, 4, 5, 6, 7, 8, 0]
            if (nextBoard == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)) {
                gameWon = true
                RetroSoundEffects.playWin()
            } else {
                RetroSoundEffects.playTileSlide()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { RetroSoundEffects.playClick(); onBack() },
                modifier = Modifier
                    .shadow(if (themeMode == ThemeMode.NEON) 6.dp else 2.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = accentColor)
            }

            Text(
                text = "SLIDE MATRIX",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = if (themeMode == ThemeMode.NEON) NeonPurple else MaterialTheme.colorScheme.primary
            )

            // Restart Button
            IconButton(
                onClick = { RetroSoundEffects.playClick(); shuffleBoard() },
                modifier = Modifier
                    .size(40.dp)
                    .shadow(if (themeMode == ThemeMode.NEON) 8.dp else 2.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = accentColor)
            }
        }

        // Stats panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                .border(
                    1.dp,
                    if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(12.dp)
                )
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DirectionsRun, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "MOVES: $moves",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "TARGET: ORDER (1-8)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (themeMode == ThemeMode.NEON) NeonPurple else MaterialTheme.colorScheme.outline
            )
        }

        // 3x3 Puzzle Grid
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                .border(
                    2.dp,
                    if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(16.dp)
                )
                .padding(12.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val gridSpacing = 8.dp
                val totalWidth = maxWidth
                val cellSize = (totalWidth - (gridSpacing * 2)) / 3

                // Background slots
                for (r in 0 until 3) {
                    for (c in 0 until 3) {
                        Box(
                            modifier = Modifier
                                .size(cellSize)
                                .offset(
                                    x = (cellSize + gridSpacing) * c,
                                    y = (cellSize + gridSpacing) * r
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f))
                                .border(
                                    width = 1.dp,
                                    color = if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.1f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                        )
                    }
                }

                // Foreground active sliding tile cards (Values 1-8, 0 is blank)
                for (value in 1..8) {
                    val index = board.indexOf(value)
                    val row = index / 3
                    val col = index % 3

                    val animatedRow by animateFloatAsState(
                        targetValue = row.toFloat(),
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "Row_$value"
                    )
                    val animatedCol by animateFloatAsState(
                        targetValue = col.toFloat(),
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "Col_$value"
                    )

                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .offset(
                                x = (cellSize + gridSpacing) * animatedCol,
                                y = (cellSize + gridSpacing) * animatedRow
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (themeMode == ThemeMode.NEON) NeonPurple else MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { makeMove(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = value.toString(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Win Banner
        AnimatedVisibility(
            visible = gameWon,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NeonGreen.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder(enabled = true).copy(
                    width = 1.dp,
                    brush = SolidColor(NeonGreen)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MATRIX SOLVED!",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        color = NeonGreen
                    )
                    Text(
                        text = "Completed in $moves moves. Superb algorithm execution!",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}


// ==========================================
// 4. BLOCK BLAST COMPANION GAME SCREEN
// ==========================================
data class BlockShape(
    val id: Int,
    val cells: List<Pair<Int, Int>>, // relative grid offsets from top-left anchor (0,0)
    val color: Color,
    val name: String,
    val colorId: Int = 1
)

data class ExplosionParticle(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val alpha: Float,
    val size: Float
)

@Composable
fun BlockBlastScreen(
    themeMode: ThemeMode,
    accentColor: Color,
    onBack: () -> Unit
) {
    val size = 8
    val scope = rememberCoroutineScope()

    fun getColorForId(id: Int, themeMode: ThemeMode, defaultColor: Color): Color {
        return when (id) {
            1 -> NeonCyan
            2 -> NeonGreen
            3 -> NeonPurple
            4 -> NeonPink
            5 -> Color.Yellow
            6 -> Color(0xFFFFA500) // Orange
            7 -> Color(0xFF3A86FF) // Light Blue
            8 -> Color(0xFFFF0055) // Neon Red
            9 -> Color(0xFFFF5F1F) // Neon Orange
            else -> if (themeMode == ThemeMode.NEON) NeonCyan else defaultColor
        }
    }

    // Board state: 0 = empty, 1 = occupied
    var board by remember { mutableStateOf(List(size) { List(size) { 0 } }) }
    var score by remember { mutableStateOf(0) }
    var combo by remember { mutableStateOf(0) }
    var isGameOver by remember { mutableStateOf(false) }

    // Line clearing animation state
    var clearingCells by remember { mutableStateOf(setOf<Pair<Int, Int>>()) }

    // Particles animation state
    var particles by remember { mutableStateOf(emptyList<ExplosionParticle>()) }

    // Coordinates mapping for drag and drop
    var gridBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
    var screenBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
    val cardPositionsInWindow = remember { mutableStateMapOf<Int, Offset>() }

    var draggedBlockIndex by remember { mutableStateOf(-1) }
    var currentDragPositionInWindow by remember { mutableStateOf(Offset.Zero) }

    // Shape Library
    val shapeLibrary = listOf(
        BlockShape(1, listOf(Pair(0, 0)), NeonCyan, "1x1 Dot", 1),
        BlockShape(2, listOf(Pair(0, 0), Pair(0, 1)), NeonGreen, "2x1 Line", 2),
        BlockShape(3, listOf(Pair(0, 0), Pair(1, 0)), NeonGreen, "1x2 Col", 2),
        BlockShape(4, listOf(Pair(0, 0), Pair(0, 1), Pair(0, 2)), NeonPurple, "3x1 Line", 3),
        BlockShape(5, listOf(Pair(0, 0), Pair(1, 0), Pair(2, 0)), NeonPurple, "1x3 Col", 3),
        BlockShape(6, listOf(Pair(0, 0), Pair(0, 1), Pair(1, 0), Pair(1, 1)), NeonPink, "2x2 Square", 4),
        BlockShape(7, listOf(Pair(0, 0), Pair(1, 0), Pair(1, 1)), Color.Yellow, "L Corner", 5),
        BlockShape(8, listOf(Pair(0, 0), Pair(0, 1), Pair(1, 0)), Color.Yellow, "Corner Inverted", 5),
        
        // 4-Block Shapes (requested by user)
        BlockShape(9, listOf(Pair(0, 0), Pair(0, 1), Pair(0, 2), Pair(1, 1)), Color(0xFFFFA500), "T Shape Flat", 6),
        BlockShape(10, listOf(Pair(0, 1), Pair(1, 0), Pair(1, 1), Pair(1, 2)), Color(0xFFFFA500), "T Shape Up", 6),
        BlockShape(11, listOf(Pair(0, 0), Pair(0, 1), Pair(0, 2), Pair(0, 3)), Color(0xFF3A86FF), "4x1 Line", 7),
        BlockShape(12, listOf(Pair(0, 0), Pair(1, 0), Pair(2, 0), Pair(3, 0)), Color(0xFF3A86FF), "1x4 Col", 7),
        BlockShape(13, listOf(Pair(0, 0), Pair(1, 0), Pair(2, 0), Pair(2, 1)), Color(0xFFFF0055), "L Shape", 8),
        BlockShape(14, listOf(Pair(0, 1), Pair(1, 1), Pair(2, 1), Pair(2, 0)), Color(0xFFFF0055), "J Shape", 8),
        BlockShape(15, listOf(Pair(0, 0), Pair(0, 1), Pair(1, 1), Pair(1, 2)), Color(0xFFFF5F1F), "Z Shape", 9),
        BlockShape(16, listOf(Pair(0, 1), Pair(0, 2), Pair(1, 0), Pair(1, 1)), Color(0xFFFF5F1F), "S Shape", 9)
    )

    // Current Block Options generated for the current round (up to 3)
    var currentBlocks by remember { mutableStateOf<List<BlockShape?>>(emptyList()) }
    var selectedBlockIndex by remember { mutableStateOf(-1) }

    // Generates 3 new random blocks
    fun generateNewRound() {
        val r = Random(System.currentTimeMillis())
        currentBlocks = List(3) { shapeLibrary[r.nextInt(shapeLibrary.size)].copy(id = r.nextInt(1000000)) }
        selectedBlockIndex = -1
    }

    // Shuffles shapes and sets up on launch
    LaunchedEffect(Unit) {
        generateNewRound()
    }

    // Helper checks if a shape can be placed with its anchor at board(r, c)
    fun canPlace(shape: BlockShape, startRow: Int, startCol: Int, currentBoard: List<List<Int>>): Boolean {
        for (offset in shape.cells) {
            val targetRow = startRow + offset.first
            val targetCol = startCol + offset.second

            // Out of bounds
            if (targetRow < 0 || targetRow >= size || targetCol < 0 || targetCol >= size) return false

            // Cell is already occupied
            if (currentBoard[targetRow][targetCol] != 0) return false
        }
        return true
    }

    // Checks game over conditions
    fun verifyGameOver(blocks: List<BlockShape?>, currentBoard: List<List<Int>>) {
        val activeShapes = blocks.filterNotNull()
        if (activeShapes.isEmpty()) return

        // Check if ANY active shape can fit ANYWHERE on the board
        for (shape in activeShapes) {
            for (r in 0 until size) {
                for (c in 0 until size) {
                    if (canPlace(shape, r, c, currentBoard)) {
                        isGameOver = false
                        return
                    }
                }
            }
        }

        // No shapes can be placed anywhere
        isGameOver = true
    }

    // Places block & triggers clearances
    fun placeBlock(startRow: Int, startCol: Int) {
        if (selectedBlockIndex == -1 || isGameOver) return
        val shape = currentBlocks[selectedBlockIndex] ?: return

        if (canPlace(shape, startRow, startCol, board)) {
            val newBoard = board.map { it.toMutableList() }

            // Fill Cells
            for (offset in shape.cells) {
                newBoard[startRow + offset.first][startCol + offset.second] = shape.colorId
            }

            // Check Row/Col clearances
            val rowsToClear = mutableListOf<Int>()
            val colsToClear = mutableListOf<Int>()

            for (r in 0 until size) {
                if (newBoard[r].all { it != 0 }) rowsToClear.add(r)
            }
            for (c in 0 until size) {
                var allFilled = true
                for (r in 0 until size) {
                    if (newBoard[r][c] == 0) {
                        allFilled = false
                        break
                    }
                }
                if (allFilled) colsToClear.add(c)
            }

            // Find all coordinates to clear for visual effects and sfx
            val cellsToClear = mutableSetOf<Pair<Int, Int>>()
            for (r in rowsToClear) {
                for (c in 0 until size) {
                    cellsToClear.add(Pair(r, c))
                }
            }
            for (c in colsToClear) {
                for (r in 0 until size) {
                    cellsToClear.add(Pair(r, c))
                }
            }

            // Play standard placement SFX
            RetroSoundEffects.playPlop()

            // Scoring system
            val placementsScore = shape.cells.size * 10
            val lineClearCount = rowsToClear.size + colsToClear.size
            val clearScore = if (lineClearCount > 0) {
                combo++
                lineClearCount * 100 * combo
            } else {
                combo = 0
                0
            }

            score += (placementsScore + clearScore)

            // Consume block option
            val nextBlocks = currentBlocks.toMutableList()
            nextBlocks[selectedBlockIndex] = null
            currentBlocks = nextBlocks
            selectedBlockIndex = -1

            val nextBlocksAllNull = nextBlocks.all { it == null }

            if (cellsToClear.isNotEmpty()) {
                // Keep board with full rows temporarily so they can flash/explode
                board = newBoard.map { it.toList() }
                clearingCells = cellsToClear
                
                // Play chord clear and retro explosion sound effects!
                RetroSoundEffects.playExplosion()
                RetroSoundEffects.playClear(lineClearCount)

                // Spawn beautiful high-density particle explosions centered at each cleared cell!
                val bounds = gridBoundsInWindow
                if (bounds != null) {
                    val cellWidth = bounds.width / size
                    val cellHeight = bounds.height / size
                    val nextParticles = mutableListOf<ExplosionParticle>()
                    var pId = 0
                    for (pair in cellsToClear) {
                        val cx = (pair.second + 0.5f) * cellWidth
                        val cy = (pair.first + 0.5f) * cellHeight
                        val baseColor = shape.color
                        repeat(12) {
                            val angle = Random.nextDouble(0.0, 2.0 * PI)
                            val speed = Random.nextDouble(100.0, 380.0).toFloat()
                            nextParticles.add(
                                ExplosionParticle(
                                    id = pId++,
                                    x = cx,
                                    y = cy,
                                    vx = (kotlin.math.cos(angle) * speed).toFloat(),
                                    vy = (kotlin.math.sin(angle) * speed).toFloat(),
                                    color = if (Random.nextBoolean()) baseColor else Color.Yellow,
                                    alpha = 1.0f,
                                    size = Random.nextDouble(6.0, 15.0).toFloat()
                                )
                            )
                        }
                    }
                    particles = nextParticles
                    
                    // Animate particles at ~60fps with gravity & scaling
                    scope.launch {
                        val frameDuration = 16L
                        var elapsed = 0L
                        while (elapsed < 450L && particles.isNotEmpty()) {
                            delay(frameDuration)
                            elapsed += frameDuration
                            val dt = frameDuration / 1000f
                            particles = particles.map { p ->
                                p.copy(
                                    x = p.x + p.vx * dt,
                                    y = p.y + p.vy * dt + 150f * dt, // gravity
                                    alpha = (p.alpha - dt * 2.2f).coerceAtLeast(0f),
                                    size = (p.size - dt * 6f).coerceAtLeast(1f)
                                )
                            }.filter { it.alpha > 0 }
                        }
                        particles = emptyList()
                    }
                }

                scope.launch {
                    delay(350) // wait for beautiful flashing clear animation
                    
                    val clearedBoard = board.map { it.toMutableList() }
                    for (pair in cellsToClear) {
                        clearedBoard[pair.first][pair.second] = 0
                    }
                    board = clearedBoard.map { it.toList() }
                    clearingCells = emptySet()

                    if (nextBlocksAllNull) {
                        generateNewRound()
                    }
                    verifyGameOver(currentBlocks, board)
                }
            } else {
                board = newBoard.map { it.toList() }
                if (nextBlocksAllNull) {
                    generateNewRound()
                }
                verifyGameOver(currentBlocks, board)
            }
        }
    }

    fun restartGame() {
        board = List(size) { List(size) { 0 } }
        score = 0
        combo = 0
        isGameOver = false
        clearingCells = emptySet()
        generateNewRound()
    }

    // Compute preview highlighted cells while dragging using closest compatible magnetic snapping
    val draggingShape = if (draggedBlockIndex != -1) currentBlocks[draggedBlockIndex] else null
    val highlightCells = remember(currentDragPositionInWindow, draggedBlockIndex, board, gridBoundsInWindow) {
        val shape = draggingShape
        val bounds = gridBoundsInWindow
        if (shape != null && bounds != null) {
            var bestRow = -1
            var bestCol = -1
            var minDistance = Double.MAX_VALUE

            for (r in 0 until size) {
                for (c in 0 until size) {
                    if (canPlace(shape, r, c, board)) {
                        val cellWidth = bounds.width / size
                        val cellHeight = bounds.height / size
                        val cellCenterX = bounds.left + c * cellWidth + cellWidth / 2
                        val cellCenterY = bounds.top + r * cellHeight + cellHeight / 2
                        
                        val dx = currentDragPositionInWindow.x - cellCenterX
                        val dy = currentDragPositionInWindow.y - cellCenterY
                        val dist = kotlin.math.sqrt((dx * dx + dy * dy).toDouble())
                        
                        if (dist < minDistance) {
                            minDistance = dist
                            bestRow = r
                            bestCol = c
                        }
                    }
                }
            }

            val maxSnapDistance = bounds.width * 1.5f
            if (bestRow != -1 && bestCol != -1 && minDistance < maxSnapDistance) {
                shape.cells.map { Pair(bestRow + it.first, bestCol + it.second) }.toSet()
            } else {
                emptySet()
            }
        } else {
            emptySet()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                screenBoundsInWindow = coords.boundsInWindow()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top row Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { RetroSoundEffects.playClick(); onBack() },
                    modifier = Modifier
                        .shadow(if (themeMode == ThemeMode.NEON) 6.dp else 2.dp, CircleShape)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = accentColor)
                }

                Text(
                    text = "BLOCK BLAST",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.primary
                )

                IconButton(
                    onClick = { RetroSoundEffects.playClick(); restartGame() },
                    modifier = Modifier
                        .size(40.dp)
                        .shadow(if (themeMode == ThemeMode.NEON) 8.dp else 2.dp, CircleShape)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = accentColor)
                }
            }

            // Stats panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                    .border(
                        1.dp,
                        if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SCORE: $score",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (combo > 0) {
                    Text(
                        text = "COMBO x$combo 🔥",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = NeonPink
                    )
                } else {
                    Text(
                        text = "DRAG & DROP BLOCKS",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // 8x8 main Board
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                    .border(
                        2.dp,
                        if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(8.dp)
                    .onGloballyPositioned { coordinates ->
                        gridBoundsInWindow = coordinates.boundsInWindow()
                    }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    for (r in 0 until size) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            for (c in 0 until size) {
                                val isOccupied = board[r][c] != 0
                                val isClearing = clearingCells.contains(Pair(r, c))
                                val isHighlighted = highlightCells.contains(Pair(r, c))

                                val cellBgColor = when {
                                    isClearing -> {
                                        // Rapid neon flash when clearing
                                        if ((System.currentTimeMillis() / 100) % 2 == 0L) Color.White else NeonPink
                                    }
                                    isHighlighted -> {
                                        draggingShape?.color?.copy(alpha = 0.6f) ?: NeonGreen.copy(alpha = 0.5f)
                                    }
                                    isOccupied -> {
                                        getColorForId(board[r][c], themeMode, MaterialTheme.colorScheme.primary)
                                    }
                                    else -> {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                                    }
                                }

                                val cellBorderColor = when {
                                    isClearing -> NeonPink
                                    isHighlighted -> draggingShape?.color ?: NeonGreen
                                    isOccupied -> Color.Transparent
                                    else -> if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.2f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(cellBgColor)
                                        .border(
                                            width = if (isHighlighted || isClearing) 1.5.dp else 0.5.dp,
                                            color = cellBorderColor,
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                )
                            }
                        }
                    }
                }

                // Custom Canvas overlay for the high-performance particle explosions!
                Canvas(modifier = Modifier.fillMaxSize()) {
                    particles.forEach { particle ->
                        drawCircle(
                            color = particle.color.copy(alpha = particle.alpha),
                            radius = particle.size,
                            center = Offset(particle.x, particle.y)
                        )
                    }
                }
            }

            // Trays showing available shapes (horizontal strip)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                currentBlocks.forEachIndexed { index, shape ->
                    val isSelected = selectedBlockIndex == index

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (shape == null) Color.Transparent
                                else if (isSelected) NeonPink.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (shape == null) Color.Transparent
                                else if (isSelected) NeonPink
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .onGloballyPositioned { coords ->
                                if (shape != null) {
                                    cardPositionsInWindow[index] = coords.positionInWindow()
                                }
                            }
                            .pointerInput(shape) {
                                if (shape != null) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            selectedBlockIndex = index
                                            draggedBlockIndex = index
                                            val basePos = cardPositionsInWindow[index] ?: Offset.Zero
                                            currentDragPositionInWindow = basePos + offset
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            currentDragPositionInWindow += dragAmount
                                        },
                                        onDragEnd = {
                                            val bounds = gridBoundsInWindow
                                            if (bounds != null && draggedBlockIndex != -1) {
                                                val shape = currentBlocks[draggedBlockIndex]
                                                if (shape != null) {
                                                    var bestRow = -1
                                                    var bestCol = -1
                                                    var minDistance = Double.MAX_VALUE

                                                    for (r in 0 until size) {
                                                        for (c in 0 until size) {
                                                            if (canPlace(shape, r, c, board)) {
                                                                val cellWidth = bounds.width / size
                                                                val cellHeight = bounds.height / size
                                                                val cellCenterX = bounds.left + c * cellWidth + cellWidth / 2
                                                                val cellCenterY = bounds.top + r * cellHeight + cellHeight / 2
                                                                
                                                                val dx = currentDragPositionInWindow.x - cellCenterX
                                                                val dy = currentDragPositionInWindow.y - cellCenterY
                                                                val dist = kotlin.math.sqrt((dx * dx + dy * dy).toDouble())
                                                                
                                                                if (dist < minDistance) {
                                                                    minDistance = dist
                                                                    bestRow = r
                                                                    bestCol = c
                                                                }
                                                            }
                                                        }
                                                    }

                                                    val maxSnapDistance = bounds.width * 1.5f
                                                    if (bestRow != -1 && bestCol != -1 && minDistance < maxSnapDistance) {
                                                        placeBlock(bestRow, bestCol)
                                                    }
                                                }
                                            }
                                            draggedBlockIndex = -1
                                            selectedBlockIndex = -1
                                        },
                                        onDragCancel = {
                                            draggedBlockIndex = -1
                                            selectedBlockIndex = -1
                                        }
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (shape != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(8.dp)
                            ) {
                                // Mini block grid view
                                MiniBlockGridView(shape = shape)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = shape.name,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isSelected) NeonPink else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Game Over Banner
            AnimatedVisibility(
                visible = isGameOver,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NeonPink.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder(enabled = true).copy(
                        width = 1.dp,
                        brush = SolidColor(NeonPink)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "NO MORE VALID MOVES",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            color = NeonPink
                        )
                        Text(
                            text = "Final score: $score. Fantastic grid assembly!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        // Floating Drag Preview Overlay (Clean, non-obscuring transparent overlay)
        if (draggedBlockIndex != -1) {
            val dShape = currentBlocks[draggedBlockIndex]
            val localOffset = currentDragPositionInWindow - (screenBoundsInWindow?.topLeft ?: Offset.Zero)

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (localOffset.x - 45).toInt(), // slightly offset to align nicely with pointer
                            (localOffset.y - 90).toInt() // float slightly above pointer to avoid obscuring view
                        )
                    }
                    .alpha(0.85f)
            ) {
                dShape?.let { s ->
                    MiniBlockGridView(shape = s, cellSize = 18.dp)
                }
            }
        }
    }
}

@Composable
fun MiniBlockGridView(shape: BlockShape, cellSize: Dp = 10.dp) {
    val maxRow = (shape.cells.maxOfOrNull { it.first } ?: 0).coerceAtLeast(2)
    val maxCol = (shape.cells.maxOfOrNull { it.second } ?: 0).coerceAtLeast(2)
    val rows = maxRow + 1
    val cols = maxCol + 1
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (r in 0 until rows) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (c in 0 until cols) {
                    val filled = shape.cells.any { it.first == r && it.second == c }
                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (filled) shape.color else Color.Transparent)
                            .border(
                                width = 0.25.dp,
                                color = if (filled) Color.Transparent else Color.Gray.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }
            }
        }
    }
}

object RetroSoundEffects {
    fun playClick() {
        thread {
            try {
                val sampleRate = 22050
                val durationMs = 35
                val numSamples = (durationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 1500.0 - (t / (durationMs / 1000.0)) * 600.0
                    val angle = 2.0 * PI * freq * t
                    val envelope = (numSamples - i).toDouble() / numSamples
                    buffer[i] = (sin(angle) * 7000.0 * envelope).toInt().toShort()
                }
                playBuffer(buffer, sampleRate, durationMs)
            } catch (e: Exception) {}
        }
    }

    fun playHit() {
        thread {
            try {
                val sampleRate = 22050
                val durationMs = 70
                val numSamples = (durationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 450.0 + (1.0 - (t / (durationMs / 1000.0))) * 350.0
                    val angle = 2.0 * PI * freq * t
                    val envelope = (numSamples - i).toDouble() / numSamples
                    buffer[i] = (sin(angle) * 11000.0 * envelope).toInt().toShort()
                }
                playBuffer(buffer, sampleRate, durationMs)
            } catch (e: Exception) {}
        }
    }

    fun playPowerup() {
        thread {
            try {
                val sampleRate = 22050
                val notes = doubleArrayOf(440.0, 554.37, 659.25, 880.0, 1108.73, 1318.51)
                for (f in notes) {
                    val durationMs = 70
                    val numSamples = (durationMs * sampleRate) / 1000
                    val buffer = ShortArray(numSamples)
                    for (i in 0 until numSamples) {
                        val t = i.toDouble() / sampleRate
                        val angle = 2.0 * PI * f * t
                        val envelope = (numSamples - i).toDouble() / numSamples
                        buffer[i] = (sin(angle) * 9000.0 * envelope).toInt().toShort()
                    }
                    playBuffer(buffer, sampleRate, durationMs)
                    Thread.sleep(45)
                }
            } catch (e: Exception) {}
        }
    }

    fun playSadGameOver() {
        thread {
            try {
                val sampleRate = 22050
                val notes = doubleArrayOf(392.00, 349.23, 311.13, 261.63)
                for (f in notes) {
                    val durationMs = 200
                    val numSamples = (durationMs * sampleRate) / 1000
                    val buffer = ShortArray(numSamples)
                    for (i in 0 until numSamples) {
                        val t = i.toDouble() / sampleRate
                        val angle = 2.0 * PI * f * t
                        val envelope = (numSamples - i).toDouble() / numSamples
                        buffer[i] = (sin(angle) * 10000.0 * envelope).toInt().toShort()
                    }
                    playBuffer(buffer, sampleRate, durationMs)
                    Thread.sleep(150)
                }
            } catch (e: Exception) {}
        }
    }

    fun playPlop() {
        thread {
            try {
                val sampleRate = 22050
                val durationMs = 45
                val numSamples = (durationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)
                
                // Soft woody tap with exponential decay
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 420.0 - (t / (durationMs / 1000.0)) * 220.0
                    val angle = 2.0 * PI * freq * t
                    val envelope = (numSamples - i).toDouble() / numSamples
                    val decayEnvelope = envelope * envelope // Exponential decay for a clean, short tap
                    buffer[i] = (sin(angle) * 7500.0 * decayEnvelope).toInt().toShort()
                }
                playBuffer(buffer, sampleRate, durationMs)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playClear(lineCount: Int) {
        thread {
            try {
                val sampleRate = 22050
                // Play a sweet ascending chord arpeggio based on clear lines
                val freqs = when (lineCount) {
                    1 -> doubleArrayOf(523.25, 659.25, 783.99) // C5, E5, G5
                    2 -> doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5, E5, G5, C6
                    3 -> doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51) // C5, E5, G5, C6, E6
                    else -> doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51, 1567.98) // C5, E5, G5, C6, E6, G6 (Combo!)
                }

                val noteDurationMs = 80
                val totalDurationMs = noteDurationMs * freqs.size + 60
                val numSamples = (totalDurationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val currentNoteIndex = (i / ((noteDurationMs * sampleRate) / 1000)).coerceAtMost(freqs.size - 1)
                    val freq = freqs[currentNoteIndex]
                    val angle = 2.0 * PI * freq * t
                    
                    // Beautiful clean sine wave chime
                    val rawWave = sin(angle)
                    val envelope = if (i > numSamples * 0.75) {
                        (numSamples - i) / (numSamples * 0.25)
                    } else {
                        1.0
                    }
                    buffer[i] = (rawWave * 10000.0 * envelope).toInt().toShort()
                }
                playBuffer(buffer, sampleRate, totalDurationMs)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playTileSlide() {
        thread {
            try {
                val sampleRate = 22050
                val durationMs = 60
                val numSamples = (durationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 800.0 - (t / (durationMs / 1000.0)) * 400.0
                    val angle = 2.0 * PI * freq * t
                    val envelope = (numSamples - i).toDouble() / numSamples
                    buffer[i] = (sin(angle) * 8000.0 * envelope).toInt().toShort()
                }
                playBuffer(buffer, sampleRate, durationMs)
            } catch (e: Exception) {}
        }
    }

    fun playMinesweeperFlag() {
        thread {
            try {
                val sampleRate = 22050
                val durationMs = 40
                val numSamples = (durationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 1200.0
                    val angle = 2.0 * PI * freq * t
                    val envelope = (numSamples - i).toDouble() / numSamples
                    val noise = (Random.nextDouble(-1.0, 1.0) * 0.3)
                    val value = sin(angle) * 0.7 + noise
                    buffer[i] = (value * 6000.0 * envelope).toInt().toShort()
                }
                playBuffer(buffer, sampleRate, durationMs)
            } catch (e: Exception) {}
        }
    }

    fun playExplosion() {
        thread {
            try {
                val sampleRate = 22050
                val durationMs = 180 // Crisper, snappy block breaking sound
                val numSamples = (durationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)
                
                // Simulated wood/stone cracking sound using crackling white noise & exponential decay
                for (i in 0 until numSamples) {
                    val pct = i.toDouble() / numSamples
                    val envelope = (1.0 - pct) * (1.0 - pct) // Exponential decay for snappy impact
                    
                    // High-frequency texture noise
                    val noise = Random.nextDouble(-1.0, 1.0)
                    
                    // Fast pitch decay sweep
                    val pitchFreq = 650.0 - (pct * 450.0)
                    val sineComp = sin(2.0 * PI * pitchFreq * (i.toDouble() / sampleRate))
                    
                    // Periodic sharp micro-cracks
                    val snapPulse = if (i % 220 < 15 && Random.nextDouble() > 0.45) {
                        if (Random.nextBoolean()) 1.0 else -1.0
                    } else {
                        0.0
                    }
                    
                    val mixed = noise * 0.4 + sineComp * 0.25 + snapPulse * 0.35
                    buffer[i] = (mixed * 10500.0 * envelope).toInt().toShort()
                }
                playBuffer(buffer, sampleRate, durationMs)
            } catch (e: Exception) {}
        }
    }

    fun playScore() {
        thread {
            try {
                val sampleRate = 22050
                val durationMs = 200
                val numSamples = (durationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = if (i < numSamples / 2) 880.0 else 1320.0
                    val angle = 2.0 * PI * freq * t
                    val envelope = (numSamples - i).toDouble() / numSamples
                    buffer[i] = (sin(angle) * 10000.0 * envelope).toInt().toShort()
                }
                playBuffer(buffer, sampleRate, durationMs)
            } catch (e: Exception) {}
        }
    }

    fun playWin() {
        thread {
            try {
                val sampleRate = 22050
                val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51) // C5, E5, G5, C6, E6
                for (f in notes) {
                    val durationMs = 120
                    val numSamples = (durationMs * sampleRate) / 1000
                    val buffer = ShortArray(numSamples)
                    for (i in 0 until numSamples) {
                        val t = i.toDouble() / sampleRate
                        val angle = 2.0 * PI * f * t
                        val envelope = (numSamples - i).toDouble() / numSamples
                        buffer[i] = (sin(angle) * 12000.0 * envelope).toInt().toShort()
                    }
                    playBuffer(buffer, sampleRate, durationMs)
                }
            } catch (e: Exception) {}
        }
    }

    fun playMinesweeperReveal() {
        thread {
            try {
                val sampleRate = 22050
                val durationMs = 80
                val numSamples = (durationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 600.0 + (t / (durationMs / 1000.0)) * 500.0
                    val angle = 2.0 * PI * freq * t
                    val envelope = (numSamples - i).toDouble() / numSamples
                    buffer[i] = (sin(angle) * 9000.0 * envelope).toInt().toShort()
                }
                playBuffer(buffer, sampleRate, durationMs)
            } catch (e: Exception) {}
        }
    }

    private fun playBuffer(buffer: ShortArray, sampleRate: Int, durationMs: Int) {
        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()
        Thread.sleep(durationMs.toLong() + 15)
        audioTrack.release()
    }
}


