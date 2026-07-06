package com.example.ui.game

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.LeaderboardRepository
import com.example.data.LeaderboardScore
import com.example.ui.theme.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class GameState {
    MENU,
    PLAYING,
    PAUSED,
    GAME_OVER,
    LEADERBOARD,
    MORE_GAMES
}

enum class GameMode {
    VS_AI,
    SURVIVAL,
    PVP
}

enum class PowerupType {
    MULTI_BALL,
    PADDLE_EXPAND,
    SLOW_MO,
    SHIELD,
    SPEED_BOOST
}

data class Ball(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val size: Float = 10f,
    var lastHitBy: Int = 0 // 1 for P1, 2 for P2/AI
)

data class Powerup(
    val x: Float,
    val y: Float,
    val type: PowerupType,
    val radius: Float = 16f,
    val color: Color
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    var alpha: Float = 1f,
    val size: Float = 6f,
    val lifeTimeMs: Long = 600L,
    var remainingLifeMs: Long = 600L
)

data class TrailPoint(
    val x: Float,
    val y: Float,
    val color: Color,
    val alpha: Float
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = LeaderboardRepository(db.leaderboardDao())

    // Flow for leaderboard
    val topScores: StateFlow<List<LeaderboardScore>> = repository.getTopScores(15)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Sound Generator
    private var toneGenerator: ToneGenerator? = null
    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Sound triggers
    private fun playSound(type: String) {
        try {
            when (type) {
                "hit" -> RetroSoundEffects.playHit()
                "score" -> RetroSoundEffects.playScore()
                "powerup" -> RetroSoundEffects.playPowerup()
                "gameover" -> RetroSoundEffects.playSadGameOver()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- GAME CONSTANTS (Virtual resolution 800x500) ---
    val virtualWidth = 800f
    val virtualHeight = 500f
    private val defaultPaddleHeight = 90f
    private val paddleWidth = 15f
    private val maxBallSpeed = 16f
    private val minBallSpeed = 6f

    // --- IMMUTABLE STATE FLOWS ---
    private val _gameState = MutableStateFlow(GameState.MENU)
    val gameState = _gameState.asStateFlow()

    private val _gameMode = MutableStateFlow(GameMode.VS_AI)
    val gameMode = _gameMode.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.NEON)
    val themeMode = _themeMode.asStateFlow()

    // Player details
    private val _player1Name = MutableStateFlow("Player 1")
    val player1Name = _player1Name.asStateFlow()

    private val _player2Name = MutableStateFlow("Player 2")
    val player2Name = _player2Name.asStateFlow()

    // Scores & Lives
    private val _scoreP1 = MutableStateFlow(0)
    val scoreP1 = _scoreP1.asStateFlow()

    private val _scoreP2 = MutableStateFlow(0)
    val scoreP2 = _scoreP2.asStateFlow()

    private val _lives = MutableStateFlow(3) // For survival mode
    val lives = _lives.asStateFlow()

    // Paddle Positions (Y centers)
    private val _paddleP1Y = MutableStateFlow(250f)
    val paddleP1Y = _paddleP1Y.asStateFlow()

    private val _paddleP2Y = MutableStateFlow(250f)
    val paddleP2Y = _paddleP2Y.asStateFlow()

    // Dynamic Heights
    private val _paddleP1Height = MutableStateFlow(90f)
    val paddleP1Height = _paddleP1Height.asStateFlow()

    private val _paddleP2Height = MutableStateFlow(90f)
    val paddleP2Height = _paddleP2Height.asStateFlow()

    // Active Elements
    private val _balls = MutableStateFlow<List<Ball>>(emptyList())
    val balls = _balls.asStateFlow()

    private val _powerups = MutableStateFlow<List<Powerup>>(emptyList())
    val powerups = _powerups.asStateFlow()

    // Active buffs with remaining time in Ms
    private val _p1Buffs = MutableStateFlow<Map<PowerupType, Long>>(emptyMap())
    val p1Buffs = _p1Buffs.asStateFlow()

    private val _p2Buffs = MutableStateFlow<Map<PowerupType, Long>>(emptyMap())
    val p2Buffs = _p2Buffs.asStateFlow()

    // Shields (Energy walls active behind paddles)
    private val _p1ShieldActive = MutableStateFlow(false)
    val p1ShieldActive = _p1ShieldActive.asStateFlow()

    private val _p2ShieldActive = MutableStateFlow(false)
    val p2ShieldActive = _p2ShieldActive.asStateFlow()

    // Particles and Trails
    private val _particles = MutableStateFlow<List<Particle>>(emptyList())
    val particles = _particles.asStateFlow()

    private val _ballTrails = MutableStateFlow<Map<Int, List<TrailPoint>>>(emptyMap()) // Key: Ball index/id
    val ballTrails = _ballTrails.asStateFlow()

    // Visual Juice
    private val _screenShake = MutableStateFlow(0f)
    val screenShake = _screenShake.asStateFlow()

    private var gameLoopJob: Job? = null
    private var powerupSpawnTimer = 0L

    fun setTheme(theme: ThemeMode) {
        _themeMode.value = theme
    }

    fun setGameMode(mode: GameMode) {
        _gameMode.value = mode
        if (mode == GameMode.VS_AI) {
            _player2Name.value = "AI Bot"
        } else if (mode == GameMode.SURVIVAL) {
            _player2Name.value = "Survival Wall"
        } else {
            _player2Name.value = "Player 2"
        }
    }

    fun setPlayer1Name(name: String) {
        if (name.isNotBlank()) _player1Name.value = name
    }

    fun setPlayer2Name(name: String) {
        if (name.isNotBlank()) _player2Name.value = name
    }

    fun showLeaderboard() {
        _gameState.value = GameState.LEADERBOARD
    }

    fun showMenu() {
        stopGame()
        _gameState.value = GameState.MENU
    }

    fun showMoreGames() {
        stopGame()
        _gameState.value = GameState.MORE_GAMES
    }

    fun pauseGame() {
        if (_gameState.value == GameState.PLAYING) {
            _gameState.value = GameState.PAUSED
        }
    }

    fun resumeGame() {
        if (_gameState.value == GameState.PAUSED) {
            _gameState.value = GameState.PLAYING
        }
    }

    fun startGame() {
        stopGame()
        _gameState.value = GameState.PLAYING
        _scoreP1.value = 0
        _scoreP2.value = 0
        _lives.value = if (_gameMode.value == GameMode.SURVIVAL) 3 else 0

        _paddleP1Y.value = 250f
        _paddleP2Y.value = 250f
        _paddleP1Height.value = defaultPaddleHeight
        _paddleP2Height.value = defaultPaddleHeight

        _p1Buffs.value = emptyMap()
        _p2Buffs.value = emptyMap()
        _p1ShieldActive.value = false
        _p2ShieldActive.value = false

        _balls.value = listOf(spawnBall(toRight = Random.nextBoolean()))
        _powerups.value = emptyList()
        _particles.value = emptyList()
        _ballTrails.value = emptyMap()
        _screenShake.value = 0f
        powerupSpawnTimer = 0L

        runGameLoop()
    }

    fun stopGame() {
        gameLoopJob?.cancel()
        gameLoopJob = null
    }

    // Input: Moves player paddle Y. Ratio is touch Y relative to Canvas height.
    fun movePaddleP1(ratio: Float) {
        val targetY = ratio * virtualHeight
        val h = _paddleP1Height.value
        _paddleP1Y.value = targetY.coerceIn(h / 2f, virtualHeight - h / 2f)
    }

    fun movePaddleP2(ratio: Float) {
        if (_gameMode.value == GameMode.PVP) {
            val targetY = ratio * virtualHeight
            val h = _paddleP2Height.value
            _paddleP2Y.value = targetY.coerceIn(h / 2f, virtualHeight - h / 2f)
        }
    }

    private fun spawnBall(toRight: Boolean, startX: Float = 400f, startY: Float = 250f): Ball {
        val angleRange = 40f // degrees
        val angleRad = Math.toRadians((Random.nextDouble(-angleRange.toDouble(), angleRange.toDouble())).toDouble()).toFloat()
        val speed = 8f
        val dir = if (toRight) 1f else -1f
        return Ball(
            x = startX,
            y = startY,
            vx = speed * cos(angleRad) * dir,
            vy = speed * sin(angleRad)
        )
    }

    private fun spawnPowerup() {
        val type = PowerupType.values().random()
        val px = Random.nextFloat() * (virtualWidth - 300f) + 150f
        val py = Random.nextFloat() * (virtualHeight - 100f) + 50f
        val color = when (type) {
            PowerupType.MULTI_BALL -> NeonGreen
            PowerupType.PADDLE_EXPAND -> NeonCyan
            PowerupType.SLOW_MO -> Color.Yellow
            PowerupType.SHIELD -> NeonPurple
            PowerupType.SPEED_BOOST -> NeonPink
        }
        _powerups.value = _powerups.value + Powerup(px, py, type, color = color)
        playSound("powerup")
        triggerScreenShake(3f)
        spawnExplosion(px, py, color, count = 12)
    }

    private fun triggerScreenShake(magnitude: Float) {
        _screenShake.value = (_screenShake.value + magnitude).coerceAtMost(15f)
    }

    private fun spawnExplosion(x: Float, y: Float, color: Color, count: Int = 10) {
        val newParticles = List(count) {
            val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
            val speed = Random.nextFloat() * 6f + 2f
            Particle(
                x = x,
                y = y,
                vx = speed * cos(angle),
                vy = speed * sin(angle),
                color = color
            )
        }
        _particles.value = _particles.value + newParticles
    }

    private fun runGameLoop() {
        gameLoopJob = viewModelScope.launch {
            val dt = 16L // ~60 FPS
            while (true) {
                if (_gameState.value == GameState.PLAYING) {
                    updateGame(dt)
                }
                delay(dt)
            }
        }
    }

    private fun updateGame(dt: Long) {
        // 1. Update Buff Timers
        updateBuffs(dt)

        // 2. Spawn Powerups Periodically (e.g. every 12 seconds)
        powerupSpawnTimer += dt
        if (powerupSpawnTimer >= 10000L) {
            powerupSpawnTimer = 0
            if (_powerups.value.size < 2) {
                spawnPowerup()
            }
        }

        // 3. AI Intelligence
        if (_gameMode.value == GameMode.VS_AI) {
            runAI()
        }

        // 4. Update Particles
        val currentParticles = _particles.value.map { p ->
            p.remainingLifeMs -= dt
            p.x += p.vx
            p.y += p.vy
            p.alpha = (p.remainingLifeMs.toFloat() / p.lifeTimeMs.toFloat()).coerceIn(0f, 1f)
            p
        }.filter { p -> p.remainingLifeMs > 0 }
        _particles.value = currentParticles

        // Decay screen shake
        _screenShake.value = (_screenShake.value - 0.4f).coerceAtLeast(0f)

        // 5. Update Balls and Trails
        val currentBalls = _balls.value.toMutableList()
        val nextBalls = mutableListOf<Ball>()
        val nextTrails = _ballTrails.value.toMutableMap()

        val p1H = _paddleP1Height.value
        val p2H = _paddleP2Height.value
        val p1Y = _paddleP1Y.value
        val p2Y = _paddleP2Y.value

        for (idx in currentBalls.indices) {
            val ball = currentBalls[idx]

            // Apply slow mo if active
            val speedMultiplier = if (_p1Buffs.value.containsKey(PowerupType.SLOW_MO) || _p2Buffs.value.containsKey(PowerupType.SLOW_MO)) 0.5f else 1f
            ball.x += ball.vx * speedMultiplier
            ball.y += ball.vy * speedMultiplier

            // Add Trail points
            val trailColor = when (_themeMode.value) {
                ThemeMode.NEON -> if (ball.lastHitBy == 1) NeonCyan else if (ball.lastHitBy == 2) NeonPink else NeonGreen
                ThemeMode.DARK -> DarkSecondary
                ThemeMode.LIGHT -> LightSecondary
            }
            val trailList = nextTrails[idx]?.toMutableList() ?: mutableListOf()
            trailList.add(0, TrailPoint(ball.x, ball.y, trailColor, 1f))
            if (trailList.size > 8) {
                trailList.removeAt(trailList.size - 1)
            }
            nextTrails[idx] = trailList.mapIndexed { tIdx, pt ->
                pt.copy(alpha = (1f - tIdx.toFloat() / 8f) * 0.7f)
            }

            // Wall Collisions (Top / Bottom)
            if (ball.y - ball.size <= 0) {
                ball.y = ball.size
                ball.vy = -ball.vy
                playSound("hit")
                triggerScreenShake(2f)
                spawnExplosion(ball.x, ball.y, NeonPurple, count = 4)
            } else if (ball.y + ball.size >= virtualHeight) {
                ball.y = virtualHeight - ball.size
                ball.vy = -ball.vy
                playSound("hit")
                triggerScreenShake(2f)
                spawnExplosion(ball.x, ball.y, NeonPurple, count = 4)
            }

            // Paddle 1 Collision (Left side)
            if (ball.vx < 0) {
                val pLeftEdge = 20f + paddleWidth
                if (ball.x - ball.size <= pLeftEdge && ball.x + ball.size >= 20f) {
                    if (ball.y >= p1Y - p1H / 2f && ball.y <= p1Y + p1H / 2f) {
                        ball.x = pLeftEdge + ball.size
                        // Angle based on hit location
                        val relativeIntersectY = (p1Y - ball.y) / (p1H / 2f)
                        val bounceAngleRad = relativeIntersectY * Math.toRadians(50.0).toFloat()
                        val currentSpeed = Math.sqrt((ball.vx * ball.vx + ball.vy * ball.vy).toDouble()).toFloat()
                        val newSpeed = (currentSpeed * 1.05f).coerceIn(minBallSpeed, maxBallSpeed)

                        // Boost ball if P1 speed boost active
                        val speedFactor = if (_p1Buffs.value.containsKey(PowerupType.SPEED_BOOST)) 1.25f else 1f

                        ball.vx = newSpeed * cos(bounceAngleRad) * speedFactor
                        ball.vy = -newSpeed * sin(bounceAngleRad) * speedFactor
                        ball.lastHitBy = 1

                        playSound("hit")
                        triggerScreenShake(4f)
                        spawnExplosion(ball.x, ball.y, NeonCyan, count = 10)

                        if (_gameMode.value == GameMode.SURVIVAL) {
                            _scoreP1.value += 1
                        }
                    }
                }
            }

            // Paddle 2 Collision (Right side)
            if (ball.vx > 0 && _gameMode.value != GameMode.SURVIVAL) {
                val pRightEdge = virtualWidth - 20f - paddleWidth
                if (ball.x + ball.size >= pRightEdge && ball.x - ball.size <= virtualWidth - 20f) {
                    if (ball.y >= p2Y - p2H / 2f && ball.y <= p2Y + p2H / 2f) {
                        ball.x = pRightEdge - ball.size
                        // Angle based on hit location
                        val relativeIntersectY = (p2Y - ball.y) / (p2H / 2f)
                        val bounceAngleRad = relativeIntersectY * Math.toRadians(50.0).toFloat()
                        val currentSpeed = Math.sqrt((ball.vx * ball.vx + ball.vy * ball.vy).toDouble()).toFloat()
                        val newSpeed = (currentSpeed * 1.05f).coerceIn(minBallSpeed, maxBallSpeed)

                        val speedFactor = if (_p2Buffs.value.containsKey(PowerupType.SPEED_BOOST)) 1.25f else 1f

                        ball.vx = -newSpeed * cos(bounceAngleRad) * speedFactor
                        ball.vy = -newSpeed * sin(bounceAngleRad) * speedFactor
                        ball.lastHitBy = 2

                        playSound("hit")
                        triggerScreenShake(4f)
                        spawnExplosion(ball.x, ball.y, NeonPink, count = 10)
                    }
                }
            }

            // Survival Wall Collision (In Survival mode, the right side is a bouncing wall!)
            if (ball.vx > 0 && _gameMode.value == GameMode.SURVIVAL) {
                if (ball.x + ball.size >= virtualWidth - 10f) {
                    ball.x = virtualWidth - 10f - ball.size
                    ball.vx = -ball.vx
                    playSound("hit")
                    triggerScreenShake(3f)
                    spawnExplosion(ball.x, ball.y, NeonPink, count = 6)
                }
            }

            // Powerup bubble collisions
            val activePuList = _powerups.value.toMutableList()
            val puIter = activePuList.iterator()
            while (puIter.hasNext()) {
                val pu = puIter.next()
                val distSq = (ball.x - pu.x) * (ball.x - pu.x) + (ball.y - pu.y) * (ball.y - pu.y)
                val minDist = ball.size + pu.radius
                if (distSq <= minDist * minDist) {
                    // Collect powerup! Trigger for last hitter
                    applyPowerupEffect(pu.type, ball.lastHitBy)
                    puIter.remove()
                    playSound("powerup")
                    triggerScreenShake(6f)
                    spawnExplosion(pu.x, pu.y, pu.color, count = 18)
                }
            }
            _powerups.value = activePuList

            // Shield collision (rebound if ball passes paddle but shield is active)
            if (_p1ShieldActive.value && ball.vx < 0 && ball.x <= 20f && ball.x >= 5f) {
                // Bounce ball
                ball.vx = abs(ball.vx)
                ball.x = 22f
                _p1ShieldActive.value = false // Consume shield
                playSound("hit")
                triggerScreenShake(6f)
                spawnExplosion(ball.x, ball.y, NeonPurple, count = 15)
            }

            if (_p2ShieldActive.value && ball.vx > 0 && ball.x >= virtualWidth - 20f && ball.x <= virtualWidth - 5f) {
                ball.vx = -abs(ball.vx)
                ball.x = virtualWidth - 22f
                _p2ShieldActive.value = false // Consume shield
                playSound("hit")
                triggerScreenShake(6f)
                spawnExplosion(ball.x, ball.y, NeonPurple, count = 15)
            }

            // Goal detection (Out of bounds)
            var ballDead = false
            if (ball.x < 0) {
                // P2 scores
                ballDead = true
                if (_gameMode.value == GameMode.SURVIVAL) {
                    _lives.value -= 1
                    if (_lives.value <= 0) {
                        endGame()
                    } else {
                        // Spawn new ball
                        nextBalls.add(spawnBall(toRight = true))
                    }
                } else {
                    _scoreP2.value += 1
                    playSound("score")
                    triggerScreenShake(8f)
                    spawnExplosion(50f, ball.y, NeonPink, count = 25)
                    if (_scoreP2.value >= 10) {
                        endGame()
                    } else {
                        nextBalls.add(spawnBall(toRight = true))
                    }
                }
            } else if (ball.x > virtualWidth) {
                // P1 scores
                ballDead = true
                if (_gameMode.value == GameMode.SURVIVAL) {
                    // Won't naturally pass right in survival as there is a wall, but in case
                } else {
                    _scoreP1.value += 1
                    playSound("score")
                    triggerScreenShake(8f)
                    spawnExplosion(virtualWidth - 50f, ball.y, NeonCyan, count = 25)
                    if (_scoreP1.value >= 10) {
                        endGame()
                    } else {
                        nextBalls.add(spawnBall(toRight = false))
                    }
                }
            }

            if (!ballDead) {
                nextBalls.add(ball)
            }
        }

        // If all balls are dead and we are still playing, spawn one
        if (nextBalls.isEmpty() && _gameState.value == GameState.PLAYING) {
            nextBalls.add(spawnBall(toRight = Random.nextBoolean()))
        }

        _balls.value = nextBalls
        _ballTrails.value = nextTrails
    }

    private fun updateBuffs(dt: Long) {
        // P1 Buffs
        val p1Updated = _p1Buffs.value.mapValues { it.value - dt }.filter { it.value > 0 }
        _p1Buffs.value = p1Updated
        _paddleP1Height.value = if (p1Updated.containsKey(PowerupType.PADDLE_EXPAND)) defaultPaddleHeight * 1.6f else defaultPaddleHeight
        if (!p1Updated.containsKey(PowerupType.SHIELD)) {
            // Keep shield visual in sync if consumed, but shield timer expires
        }

        // P2 Buffs
        val p2Updated = _p2Buffs.value.mapValues { it.value - dt }.filter { it.value > 0 }
        _p2Buffs.value = p2Updated
        _paddleP2Height.value = if (p2Updated.containsKey(PowerupType.PADDLE_EXPAND)) defaultPaddleHeight * 1.6f else defaultPaddleHeight
    }

    private fun applyPowerupEffect(type: PowerupType, lastHitter: Int) {
        // Decide which player gets the buff. If no last hitter, give it randomly or to Player 1.
        val target = if (lastHitter == 1) 1 else if (lastHitter == 2) 2 else 1

        val duration = 8000L // 8 seconds buff

        if (target == 1) {
            val current = _p1Buffs.value.toMutableMap()
            current[type] = duration
            _p1Buffs.value = current

            if (type == PowerupType.SHIELD) {
                _p1ShieldActive.value = true
            } else if (type == PowerupType.MULTI_BALL) {
                // Spawn 2 extra balls
                val bList = _balls.value.toMutableList()
                val leadBall = bList.firstOrNull() ?: spawnBall(toRight = true)
                bList.add(Ball(leadBall.x, leadBall.y, leadBall.vx, -leadBall.vy * 0.8f, lastHitBy = 1))
                bList.add(Ball(leadBall.x, leadBall.y, -leadBall.vx * 0.8f, leadBall.vy, lastHitBy = 1))
                _balls.value = bList
            }
        } else {
            val current = _p2Buffs.value.toMutableMap()
            current[type] = duration
            _p2Buffs.value = current

            if (type == PowerupType.SHIELD) {
                _p2ShieldActive.value = true
            } else if (type == PowerupType.MULTI_BALL) {
                val bList = _balls.value.toMutableList()
                val leadBall = bList.firstOrNull() ?: spawnBall(toRight = false)
                bList.add(Ball(leadBall.x, leadBall.y, leadBall.vx, -leadBall.vy * 0.8f, lastHitBy = 2))
                bList.add(Ball(leadBall.x, leadBall.y, -leadBall.vx * 0.8f, leadBall.vy, lastHitBy = 2))
                _balls.value = bList
            }
        }
    }

    private fun runAI() {
        val targetBall = _balls.value.minByOrNull { b ->
            // Chase ball moving towards the AI paddle
            if (b.vx > 0) virtualWidth - b.x else 9999f
        } ?: _balls.value.firstOrNull()

        targetBall?.let { b ->
            val aiY = _paddleP2Y.value
            val diff = b.y - aiY
            val speedLimit = if (_p2Buffs.value.containsKey(PowerupType.SPEED_BOOST)) 12f else 6.5f
            if (abs(diff) > 10f) {
                val moveAmount = (if (diff > 0) speedLimit else -speedLimit)
                val nextAIY = aiY + moveAmount
                val h = _paddleP2Height.value
                _paddleP2Y.value = nextAIY.coerceIn(h / 2f, virtualHeight - h / 2f)
            }
        }
    }

    private fun endGame() {
        playSound("gameover")
        _gameState.value = GameState.GAME_OVER
        stopGame()
    }

    fun submitScore(playerName: String) {
        val finalScore = if (_gameMode.value == GameMode.SURVIVAL) _scoreP1.value else _scoreP1.value
        val modeStr = when (_gameMode.value) {
            GameMode.VS_AI -> "vs AI"
            GameMode.SURVIVAL -> "Survival Mode"
            GameMode.PVP -> "Local PvP"
        }

        viewModelScope.launch {
            repository.insertScore(
                LeaderboardScore(
                    playerName = if (playerName.isNotBlank()) playerName else "Anonymous Player",
                    score = finalScore,
                    gameMode = modeStr
                )
            )
            _gameState.value = GameState.LEADERBOARD
        }
    }

    fun clearScores() {
        viewModelScope.launch {
            repository.clearAllScores()
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopGame()
        toneGenerator?.release()
    }
}
