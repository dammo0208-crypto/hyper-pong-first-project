package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LeaderboardScore
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HyperPongApp(viewModel: GameViewModel) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()

    MyApplicationTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background Gradient visual polish
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val bgBrush = if (themeMode == ThemeMode.NEON) {
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF0C0720),
                                        Color(0xFF030206)
                                    ),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.width.coerceAtLeast(size.height) * 0.8f
                                )
                            } else if (themeMode == ThemeMode.DARK) {
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF141419), Color(0xFF08080A))
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFF0F2F5), Color(0xFFE2E6EA))
                                )
                            }
                            drawRect(brush = bgBrush)
                        }
                )

                // Main Navigation Routing
                when (gameState) {
                    GameState.MENU -> MainMenuScreen(viewModel)
                    GameState.PLAYING, GameState.PAUSED -> GameplayScreen(viewModel)
                    GameState.GAME_OVER -> GameOverScreen(viewModel)
                    GameState.LEADERBOARD -> LeaderboardScreen(viewModel)
                    GameState.MORE_GAMES -> MoreGamesScreen(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(viewModel: GameViewModel) {
    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val p1Name by viewModel.player1Name.collectAsStateWithLifecycle()
    val p2Name by viewModel.player2Name.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    var p1Input by remember { mutableStateOf(p1Name) }
    var p2Input by remember { mutableStateOf(p2Name) }
    var showThemeMenu by remember { mutableStateOf(false) }

    val accentColor = if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary
    val secondaryAccent = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP HEADER with Options Hamburger
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { RetroSoundEffects.playClick(); showThemeMenu = true },
                modifier = Modifier
                    .shadow(if (themeMode == ThemeMode.NEON) 8.dp else 2.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Options Menu",
                    tint = accentColor
                )
            }

            Text(
                text = "SYSTEM READY",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                fontSize = 12.sp,
                modifier = Modifier
                    .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // HERO TITLE ON STEROIDS
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        ) {
            Text(
                text = "HYPER PONG",
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                color = if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    if (themeMode == ThemeMode.NEON) {
                        shadowElevation = 12f
                    }
                }
            )
            Text(
                text = "by Damian",
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = secondaryAccent,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // CONTROL PANEL (Names & Mode selection)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                .border(
                    width = if (themeMode == ThemeMode.NEON) 2.dp else 1.dp,
                    color = if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "GAME CONFIGURATION",
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )

            // Players Inputs
            OutlinedTextField(
                value = p1Input,
                onValueChange = {
                    p1Input = it
                    viewModel.setPlayer1Name(it)
                },
                label = { Text("Player 1 Name") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NeonCyan) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    focusedLabelColor = accentColor
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                modifier = Modifier.fillMaxWidth()
            )

            if (gameMode == GameMode.PVP) {
                OutlinedTextField(
                    value = p2Input,
                    onValueChange = {
                        p2Input = it
                        viewModel.setPlayer2Name(it)
                    },
                    label = { Text("Player 2 Name") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NeonPink) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = secondaryAccent,
                        focusedLabelColor = secondaryAccent
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Mode Selector
            Text(
                text = "SELECT BATTLE GRID",
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val modes = listOf(
                    Triple(GameMode.VS_AI, "VS AI", Icons.Default.SmartToy),
                    Triple(GameMode.SURVIVAL, "SURVIVAL", Icons.Default.Favorite),
                    Triple(GameMode.PVP, "LOCAL PVP", Icons.Default.Group)
                )

                modes.forEach { (mode, label, icon) ->
                    val isSelected = gameMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) accentColor.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) accentColor else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { RetroSoundEffects.playClick(); viewModel.setGameMode(mode) }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // LAUNCH ACTIONS
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { RetroSoundEffects.playClick(); viewModel.startGame() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary,
                    contentColor = if (themeMode == ThemeMode.NEON) Color.Black else MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(if (themeMode == ThemeMode.NEON) 12.dp else 0.dp, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "INITIALIZE MATCH",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            OutlinedButton(
                onClick = { RetroSoundEffects.playClick(); viewModel.showLeaderboard() },
                shape = RoundedCornerShape(12.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 1.5.dp,
                    brush = SolidColor(if (themeMode == ThemeMode.NEON) NeonPurple else MaterialTheme.colorScheme.outline)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Leaderboard, contentDescription = null, tint = secondaryAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "HALL OF FAME",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            OutlinedButton(
                onClick = { RetroSoundEffects.playClick(); viewModel.showMoreGames() },
                shape = RoundedCornerShape(12.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 1.5.dp,
                    brush = SolidColor(if (themeMode == ThemeMode.NEON) NeonGreen else MaterialTheme.colorScheme.outline)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.SportsEsports, contentDescription = null, tint = if (themeMode == ThemeMode.NEON) NeonGreen else MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MORE GAMES",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    // THEME SELECTION DIALOG (Tap Options)
    if (showThemeMenu) {
        ThemeSelectionDialog(
            currentTheme = themeMode,
            onThemeSelect = {
                viewModel.setTheme(it)
                showThemeMenu = false
            },
            onDismiss = { showThemeMenu = false }
        )
    }
}

@Composable
fun ThemeSelectionDialog(
    currentTheme: ThemeMode,
    onThemeSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "SELECT RE-THEME SKIN",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                // Theme Options
                val themesList = listOf(
                    Triple(ThemeMode.LIGHT, "LIGHT MODE", LightPrimary),
                    Triple(ThemeMode.DARK, "DARK MODE", DarkPrimary),
                    Triple(ThemeMode.NEON, "GLOWING NEON", NeonCyan)
                )

                themesList.forEach { (theme, label, color) ->
                    val isSelected = currentTheme == theme
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) color.copy(alpha = 0.15f) else Color.Transparent)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) color else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { RetroSoundEffects.playClick(); onThemeSelect(theme) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) color else MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                    }
                }

                Button(
                    onClick = { RetroSoundEffects.playClick(); onDismiss() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("CLOSE SETTINGS", fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
fun GameplayScreen(viewModel: GameViewModel) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val p1Name by viewModel.player1Name.collectAsStateWithLifecycle()
    val p2Name by viewModel.player2Name.collectAsStateWithLifecycle()

    val score1 by viewModel.scoreP1.collectAsStateWithLifecycle()
    val score2 by viewModel.scoreP2.collectAsStateWithLifecycle()
    val lives by viewModel.lives.collectAsStateWithLifecycle()

    // Buffs
    val p1Buffs by viewModel.p1Buffs.collectAsStateWithLifecycle()
    val p2Buffs by viewModel.p2Buffs.collectAsStateWithLifecycle()

    // Custom Options Overlay Trigger
    var showInGameSettings by remember { mutableStateOf(false) }

    val accentColor = if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. TOP STATS HEADER HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Options Hamburger Button (Satisfies the top-left menu instruction!)
            IconButton(
                onClick = { RetroSoundEffects.playClick(); showInGameSettings = true },
                modifier = Modifier
                    .shadow(if (themeMode == ThemeMode.NEON) 6.dp else 1.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "In-game settings",
                    tint = accentColor
                )
            }

            // Real-time HUD Status Indicators
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when (gameMode) {
                        GameMode.VS_AI -> "VS AI BOT"
                        GameMode.SURVIVAL -> "ENDLESS SURVIVAL"
                        GameMode.PVP -> "LOCAL PVP"
                    },
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    if (gameMode == GameMode.SURVIVAL) {
                        // Lives icons representing survival status
                        Row {
                            repeat(3) { index ->
                                val active = index < lives
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = if (active) NeonPink else Color.DarkGray.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(horizontal = 1.dp)
                                )
                            }
                        }
                    } else {
                        // Regular match indicators
                        Text(
                            text = p1Name.take(8),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "VS",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            fontSize = 10.sp
                        )
                        Text(
                            text = p2Name.take(8),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = NeonPink,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Quick Status Pill
            Text(
                text = if (gameState == GameState.PAUSED) "PAUSED" else "LIVE",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = if (gameState == GameState.PAUSED) Color.Yellow else NeonGreen,
                modifier = Modifier
                    .border(
                        1.dp,
                        if (gameState == GameState.PAUSED) Color.Yellow else NeonGreen,
                        RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        // 2. LARGE SCORING PANEL (Center HUD)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (gameMode == GameMode.SURVIVAL) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format("%03d", score1),
                        fontSize = 52.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = NeonGreen,
                        modifier = Modifier.shadow(if (themeMode == ThemeMode.NEON) 8.dp else 0.dp)
                    )
                    Text(
                        text = "TOTAL DEFLECTS",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                Text(
                    text = score1.toString(),
                    fontSize = 48.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    color = NeonCyan
                )
                Text(
                    text = ":",
                    fontSize = 42.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Text(
                    text = score2.toString(),
                    fontSize = 48.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    color = NeonPink
                )
            }
        }

        // 3. THE CORE GAME PLAYING COURT CANVAS (With 1.6:1 Aspect Ratio)
        GameCourt(viewModel = viewModel)

        // 4. POWERUPS AND ACTIVE BUFF PANEL
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // P1 Buffs Indicators
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${p1Name.take(6)} POWER",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (p1Buffs.isEmpty()) {
                    Text("NO POWERUPS", fontSize = 9.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        p1Buffs.forEach { (type, time) ->
                            Text(
                                text = "${type.name.take(5)} (${time / 1000}s)",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = NeonCyan,
                                modifier = Modifier
                                    .background(NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(2.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            VerticalDivider(modifier = Modifier.height(30.dp).padding(horizontal = 8.dp))

            // P2 Buffs Indicators (Ignore in survival)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                if (gameMode != GameMode.SURVIVAL) {
                    Text(
                        text = "${p2Name.take(6)} POWER",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = NeonPink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (p2Buffs.isEmpty()) {
                        Text("NO POWERUPS", fontSize = 9.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            p2Buffs.forEach { (type, time) ->
                                Text(
                                    text = "${type.name.take(5)} (${time / 1000}s)",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonPink,
                                    modifier = Modifier
                                        .background(NeonPink.copy(alpha = 0.15f), RoundedCornerShape(2.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "WALL BOUNCE ACTIVE",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = NeonPink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "AUTO-REFLECT WALL",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = NeonPink.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // 5. TOUCH ZONE INSTRUCTIONS / HINTS
        Text(
            text = if (gameMode == GameMode.PVP) "DRAG VERTICALLY: LEFT HALF FOR PLAYER 1 | RIGHT HALF FOR PLAYER 2"
                   else "DRAG VERTICALLY ANYWHERE ON SCREEN TO DEFLECT",
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
    }

    // IN-GAME OPTIONS SCREEN (Tap Options Hamburger)
    if (showInGameSettings) {
        InGameMenuDialog(
            viewModel = viewModel,
            currentTheme = themeMode,
            onDismiss = { showInGameSettings = false }
        )
    }
}

@Composable
fun GameCourt(viewModel: GameViewModel) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val balls by viewModel.balls.collectAsStateWithLifecycle()
    val powerups by viewModel.powerups.collectAsStateWithLifecycle()
    val particles by viewModel.particles.collectAsStateWithLifecycle()
    val trails by viewModel.ballTrails.collectAsStateWithLifecycle()

    val p1Y by viewModel.paddleP1Y.collectAsStateWithLifecycle()
    val p2Y by viewModel.paddleP2Y.collectAsStateWithLifecycle()
    val p1Height by viewModel.paddleP1Height.collectAsStateWithLifecycle()
    val p2Height by viewModel.paddleP2Height.collectAsStateWithLifecycle()

    val p1ShieldActive by viewModel.p1ShieldActive.collectAsStateWithLifecycle()
    val p2ShieldActive by viewModel.p2ShieldActive.collectAsStateWithLifecycle()

    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val shake by viewModel.screenShake.collectAsStateWithLifecycle()

    val courtBorderColor = if (themeMode == ThemeMode.NEON) NeonPurple else MaterialTheme.colorScheme.outline
    val gridColor = if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
    val themePrimary = MaterialTheme.colorScheme.primary
    val themeSecondary = MaterialTheme.colorScheme.secondary

    // Apply Screen Shake using graphicsLayer
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.6f) // Locks aspect ratio matching 800:500 virtual screen
            .graphicsLayer {
                if (shake > 0.1f) {
                    val shakeX = (kotlin.random.Random.nextFloat() * 2f - 1f) * shake * 4f
                    val shakeY = (kotlin.random.Random.nextFloat() * 2f - 1f) * shake * 4f
                    translationX = shakeX
                    translationY = shakeY
                }
            }
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (themeMode == ThemeMode.NEON) Color(0xFF020104)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
            )
            .border(
                width = if (themeMode == ThemeMode.NEON) 2.5.dp else 1.5.dp,
                color = courtBorderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .pointerInput(gameMode) {
                // MULTI-TOUCH DETECTOR FOR INDEPENDENT CONTROLS
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val h = size.height.toFloat()
                        val w = size.width.toFloat()
                        event.changes.forEach { change ->
                            if (change.pressed) {
                                val touchPos = change.position
                                val ratio = touchPos.y / h
                                val sideRatio = touchPos.x / w

                                if (gameMode == GameMode.PVP) {
                                    // Split screen controls
                                    if (sideRatio < 0.5f) {
                                        viewModel.movePaddleP1(ratio)
                                    } else {
                                        viewModel.movePaddleP2(ratio)
                                    }
                                } else {
                                    // Single player can drag anywhere
                                    viewModel.movePaddleP1(ratio)
                                }
                                change.consume()
                            }
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleX = size.width / viewModel.virtualWidth
            val scaleY = size.height / viewModel.virtualHeight

            // A. DRAW COURT ACCENTS (Center Line, Grid Net)
            val netColor = if (themeMode == ThemeMode.NEON) NeonPurple.copy(alpha = 0.4f) else gridColor
            val centerSegmentWidth = 4f * scaleX
            val centerSegmentHeight = 15f * scaleY
            val gap = 12f * scaleY
            var netY = 0f
            while (netY < size.height) {
                drawRect(
                    color = netColor,
                    topLeft = Offset((size.width / 2f) - (centerSegmentWidth / 2f), netY),
                    size = Size(centerSegmentWidth, centerSegmentHeight)
                )
                netY += centerSegmentHeight + gap
            }

            // B. DRAW SHIELD WALLS IF ACTIVE
            if (p1ShieldActive) {
                // Drawing energy wall on the left
                val shieldColor = NeonPurple
                drawRect(
                    color = shieldColor.copy(alpha = 0.25f),
                    topLeft = Offset(2f * scaleX, 0f),
                    size = Size(10f * scaleX, size.height)
                )
                drawLine(
                    color = shieldColor,
                    start = Offset(12f * scaleX, 0f),
                    end = Offset(12f * scaleX, size.height),
                    strokeWidth = 3f * scaleX
                )
            }

            if (p2ShieldActive && gameMode != GameMode.SURVIVAL) {
                val shieldColor = NeonPurple
                drawRect(
                    color = shieldColor.copy(alpha = 0.25f),
                    topLeft = Offset(size.width - 12f * scaleX, 0f),
                    size = Size(10f * scaleX, size.height)
                )
                drawLine(
                    color = shieldColor,
                    start = Offset(size.width - 12f * scaleX, 0f),
                    end = Offset(size.width - 12f * scaleX, size.height),
                    strokeWidth = 3f * scaleX
                )
            }

            // C. DRAW SURVIVAL WALL IF SURVIVAL MODE
            if (gameMode == GameMode.SURVIVAL) {
                val survivalWallColor = if (themeMode == ThemeMode.NEON) NeonPink else themeSecondary
                drawRect(
                    color = survivalWallColor.copy(alpha = 0.15f),
                    topLeft = Offset(size.width - 12f * scaleX, 0f),
                    size = Size(12f * scaleX, size.height)
                )
                drawRect(
                    color = survivalWallColor,
                    topLeft = Offset(size.width - 6f * scaleX, 0f),
                    size = Size(6f * scaleX, size.height)
                )
            }

            // D. DRAW TRAILS FOR EACH ACTIVE BALL
            trails.forEach { (_, trailPoints) ->
                trailPoints.forEach { pt ->
                    val tRadius = 7f * scaleX * pt.alpha
                    drawCircle(
                        color = pt.color.copy(alpha = pt.alpha),
                        center = Offset(pt.x * scaleX, pt.y * scaleY),
                        radius = tRadius
                    )
                }
            }

            // E. DRAW PADDLES
            // P1 Paddle (Cyan glowing Neon)
            val p1Color = if (themeMode == ThemeMode.NEON) NeonCyan else themePrimary
            val p1TopLeft = Offset(20f * scaleX, (p1Y - p1Height / 2f) * scaleY)
            val pPaddleSize = Size(15f * scaleX, p1Height * scaleY)

            if (themeMode == ThemeMode.NEON) {
                // Outer glow drawing
                drawRoundRect(
                    color = p1Color.copy(alpha = 0.25f),
                    topLeft = Offset(p1TopLeft.x - 3f * scaleX, p1TopLeft.y - 3f * scaleY),
                    size = Size(pPaddleSize.width + 6f * scaleX, pPaddleSize.height + 6f * scaleY),
                    cornerRadius = CornerRadius(5f * scaleX, 5f * scaleY)
                )
            }
            drawRoundRect(
                color = p1Color,
                topLeft = p1TopLeft,
                size = pPaddleSize,
                cornerRadius = CornerRadius(4f * scaleX, 4f * scaleY)
            )

            // P2 Paddle (Pink glowing Neon) - Ignore in Survival
            if (gameMode != GameMode.SURVIVAL) {
                val p2Color = if (themeMode == ThemeMode.NEON) NeonPink else themeSecondary
                val p2TopLeft = Offset((viewModel.virtualWidth - 20f - 15f) * scaleX, (p2Y - p2Height / 2f) * scaleY)
                val p2PaddleSize = Size(15f * scaleX, p2Height * scaleY)

                if (themeMode == ThemeMode.NEON) {
                    drawRoundRect(
                        color = p2Color.copy(alpha = 0.25f),
                        topLeft = Offset(p2TopLeft.x - 3f * scaleX, p2TopLeft.y - 3f * scaleY),
                        size = Size(p2PaddleSize.width + 6f * scaleX, p2PaddleSize.height + 6f * scaleY),
                        cornerRadius = CornerRadius(5f * scaleX, 5f * scaleY)
                    )
                }
                drawRoundRect(
                    color = p2Color,
                    topLeft = p2TopLeft,
                    size = p2PaddleSize,
                    cornerRadius = CornerRadius(4f * scaleX, 4f * scaleY)
                )
            }

            // F. DRAW ACTIVE POWERUP BUBBLES
            powerups.forEach { pu ->
                val puColor = pu.color
                val bubbleCenter = Offset(pu.x * scaleX, pu.y * scaleY)
                val bubbleRadius = pu.radius * scaleX

                // Pulse factor
                val pulse = 1f

                drawCircle(
                    color = puColor.copy(alpha = 0.2f),
                    center = bubbleCenter,
                    radius = bubbleRadius * 1.3f * pulse
                )
                drawCircle(
                    color = puColor,
                    center = bubbleCenter,
                    radius = bubbleRadius,
                    style = Stroke(width = 2f * scaleX)
                )
                // Draw Inner Core representation
                val iconSymbol = when (pu.type) {
                    PowerupType.MULTI_BALL -> "x3"
                    PowerupType.PADDLE_EXPAND -> "+"
                    PowerupType.SLOW_MO -> "S"
                    PowerupType.SHIELD -> "[ ]"
                    PowerupType.SPEED_BOOST -> ">>"
                }
                // Small visual circle inside
                drawCircle(
                    color = puColor,
                    center = bubbleCenter,
                    radius = bubbleRadius * 0.4f
                )
            }

            // G. DRAW BALLS
            balls.forEach { ball ->
                val ballCenter = Offset(ball.x * scaleX, ball.y * scaleY)
                val ballRadius = ball.size * scaleX
                val ballColor = when (themeMode) {
                    ThemeMode.NEON -> if (ball.lastHitBy == 1) NeonCyan else if (ball.lastHitBy == 2) NeonPink else NeonGreen
                    ThemeMode.DARK -> DarkSecondary
                    ThemeMode.LIGHT -> LightSecondary
                }

                if (themeMode == ThemeMode.NEON) {
                    drawCircle(
                        color = ballColor.copy(alpha = 0.3f),
                        center = ballCenter,
                        radius = ballRadius * 1.5f
                    )
                }
                drawCircle(
                    color = ballColor,
                    center = ballCenter,
                    radius = ballRadius
                )
            }

            // H. DRAW EXPLOSION PARTICLES
            particles.forEach { p ->
                drawCircle(
                    color = p.color.copy(alpha = p.alpha),
                    center = Offset(p.x * scaleX, p.y * scaleY),
                    radius = p.size * scaleX * p.alpha
                )
            }
        }
    }
}

@Composable
fun InGameMenuDialog(
    viewModel: GameViewModel,
    currentTheme: ThemeMode,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "BATTLE PAUSED",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = if (currentTheme == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Theme Changing Options
                Text(
                    text = "HOT-SWAP ENVIRONMENT SKIN",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val skins = listOf(
                        Triple(ThemeMode.LIGHT, "LIGHT", LightPrimary),
                        Triple(ThemeMode.DARK, "DARK", DarkPrimary),
                        Triple(ThemeMode.NEON, "NEON", NeonCyan)
                    )

                    skins.forEach { (mode, label, col) ->
                        val active = currentTheme == mode
                        Button(
                            onClick = { RetroSoundEffects.playClick(); viewModel.setTheme(mode) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) col else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (active) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(label, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Control Actions
                Button(
                    onClick = { RetroSoundEffects.playClick(); onDismiss() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("RESUME ACTION", fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        RetroSoundEffects.playClick()
                        viewModel.startGame()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("RESTART MATCH", fontFamily = FontFamily.Monospace)
                }

                Button(
                    onClick = {
                        RetroSoundEffects.playClick()
                        viewModel.showMenu()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("QUIT TO MAIN MENU", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameOverScreen(viewModel: GameViewModel) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val scoreP1 by viewModel.scoreP1.collectAsStateWithLifecycle()
    val scoreP2 by viewModel.scoreP2.collectAsStateWithLifecycle()
    val p1Name by viewModel.player1Name.collectAsStateWithLifecycle()
    val p2Name by viewModel.player2Name.collectAsStateWithLifecycle()

    var userNameInput by remember { mutableStateOf(p1Name) }
    var scoreSubmitted by remember { mutableStateOf(false) }

    val accentColor = if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary
    val secondaryAccent = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "MATCH TERMINATED",
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            color = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )

        // SCORE DETAILS SUMMARY CARD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                .border(
                    width = if (themeMode == ThemeMode.NEON) 2.dp else 1.dp,
                    color = if (themeMode == ThemeMode.NEON) NeonPurple else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "GRID BATTLE RESULTS",
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            if (gameMode == GameMode.SURVIVAL) {
                Text(
                    text = "TOTAL SURVIVED DEFLECTS",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = scoreP1.toString(),
                    fontSize = 64.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    color = NeonGreen
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(p1Name, fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 14.sp)
                        Text(scoreP1.toString(), fontSize = 48.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                    }
                    Text("vs", fontSize = 18.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(p2Name, fontWeight = FontWeight.Bold, color = NeonPink, fontSize = 14.sp)
                        Text(scoreP2.toString(), fontSize = 48.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                    }
                }

                // Announce Winner
                val winnerName = if (scoreP1 > scoreP2) p1Name else p2Name
                val winnerColor = if (scoreP1 > scoreP2) NeonCyan else NeonPink
                Text(
                    text = "${winnerName.uppercase()} VICTORIOUS!",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    color = winnerColor,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // LEADERBOARD RECORD REGISTRATION
            if (!scoreSubmitted) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "SUBMIT RECORD TO HALL OF FAME",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = accentColor
                )

                OutlinedTextField(
                    value = userNameInput,
                    onValueChange = { userNameInput = it },
                    label = { Text("Fighter Signature Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        focusedLabelColor = accentColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        RetroSoundEffects.playClick()
                        viewModel.submitScore(userNameInput)
                        scoreSubmitted = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("REGISTER HIGH SCORE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = "RECORD REGISTERED SUCCESSFULLY",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = NeonGreen,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        // CONTROL TRIGGERS
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { RetroSoundEffects.playClick(); viewModel.startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("RESTART MATCH", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
            }

            OutlinedButton(
                onClick = { RetroSoundEffects.playClick(); viewModel.showMenu() },
                shape = RoundedCornerShape(12.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 1.5.dp,
                    brush = SolidColor(if (themeMode == ThemeMode.NEON) NeonPurple else MaterialTheme.colorScheme.outline)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Home, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("RETURN TO DECK", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun LeaderboardScreen(viewModel: GameViewModel) {
    val topScores by viewModel.topScores.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    val accentColor = if (themeMode == ThemeMode.NEON) NeonCyan else MaterialTheme.colorScheme.primary
    val secondaryAccent = if (themeMode == ThemeMode.NEON) NeonPink else MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { RetroSoundEffects.playClick(); viewModel.showMenu() },
                modifier = Modifier
                    .shadow(1.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = accentColor)
            }

            Text(
                text = "HALL OF FAME leaderboard",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = accentColor,
                modifier = Modifier
                    .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // LEADERBOARD CYBER CONTAINER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                .border(
                    width = if (themeMode == ThemeMode.NEON) 2.dp else 1.dp,
                    color = if (themeMode == ThemeMode.NEON) NeonPurple else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {
            Text(
                text = "HIGH SCORE MATRIX",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Table Header Rows
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("#", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = secondaryAccent, modifier = Modifier.width(24.dp), fontFamily = FontFamily.Monospace)
                Text("NAME", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = secondaryAccent, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace)
                Text("MODE", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = secondaryAccent, modifier = Modifier.width(90.dp), fontFamily = FontFamily.Monospace)
                Text("SCORE", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = secondaryAccent, modifier = Modifier.width(60.dp), textAlign = TextAlign.End, fontFamily = FontFamily.Monospace)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (topScores.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NO RECORDS REGISTERED YET",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    itemsIndexed(topScores) { index, item ->
                        val itemColor = when (index) {
                            0 -> NeonCyan
                            1 -> NeonPink
                            2 -> NeonGreen
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (index < 3) itemColor.copy(alpha = 0.05f) else Color.Transparent)
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                fontWeight = FontWeight.Bold,
                                color = itemColor,
                                fontSize = 13.sp,
                                modifier = Modifier.width(24.dp),
                                fontFamily = FontFamily.Monospace
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.playerName,
                                    fontWeight = FontWeight.Bold,
                                    color = itemColor,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = dateFormat.format(Date(item.timestamp)),
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            }
                            Text(
                                text = item.gameMode,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                modifier = Modifier.width(90.dp),
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = item.score.toString(),
                                fontWeight = FontWeight.Black,
                                color = itemColor,
                                fontSize = 14.sp,
                                modifier = Modifier.width(60.dp),
                                textAlign = TextAlign.End,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // Wipe action
            TextButton(
                onClick = { RetroSoundEffects.playClick(); viewModel.clearScores() },
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(4.dp))
                Text("RESET HALL", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        }

        // CONTROL DECK
        Button(
            onClick = { RetroSoundEffects.playClick(); viewModel.showMenu() },
            colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text("BACK TO GRID SELECTION", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
    }
}
