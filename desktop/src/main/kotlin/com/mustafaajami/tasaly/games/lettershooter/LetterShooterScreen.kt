package com.mustafaajami.tasaly.games.lettershooter

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mustafaajami.tasaly.DesktopPrefs
import com.mustafaajami.tasaly.ui.theme.CoralRed
import com.mustafaajami.tasaly.ui.theme.ElectricCyan
import com.mustafaajami.tasaly.ui.theme.EmeraldGreen
import com.mustafaajami.tasaly.ui.theme.GoldAccent
import com.mustafaajami.tasaly.ui.theme.VibrantPurple
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private enum class ShooterPhase {
    READY,
    PLAYING,
    PAUSED,
    GAME_OVER
}

private data class FallingOrb(
    val id: Long,
    val letter: ArabicLetter,
    var x: Float,
    var y: Float,
    val radius: Float,
    val speedY: Float,
    val swayPhase: Float,
    val swayAmplitude: Float
)

private data class LaserBeam(
    val start: Offset,
    val end: Offset,
    val color: Color,
    var life: Float = 1f
)

private data class SparkParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val color: Color,
    var life: Float = 1f
)

private data class Shockwave(
    val center: Offset,
    val maxRadius: Float,
    val color: Color,
    var life: Float = 1f
)

private data class ScorePopup(
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    var life: Float = 1f
)

private data class StarDot(
    val xFraction: Float,
    val yFraction: Float,
    val radius: Float,
    val phase: Float
)

private const val MAX_LIVES = 4
private const val SYNC_WINDOW_SECONDS = 2.8f
private const val REPEAT_REMINDER_SECONDS = 4.2f
private const val PREFS_NAME = "tasaly_scores"
private const val KEY_SHOOTER_BEST = "letter_shooter_best"

@Composable
fun LetterShooterScreen(
    onBack: () -> Unit
) {
    val prefs = DesktopPrefs
    val audioEngine = remember { ArabicAudioEngine() }

    DisposableEffect(Unit) {
        onDispose { audioEngine.release() }
    }

    val isArabicVoiceReady by audioEngine.isArabicVoiceAvailable.collectAsState()
    val isTtsInit by audioEngine.isTtsInitialized.collectAsState()

    var phase by remember { mutableStateOf(ShooterPhase.READY) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(prefs.getInt(KEY_SHOOTER_BEST, 0)) }
    var lives by remember { mutableIntStateOf(MAX_LIVES) }
    var combo by remember { mutableIntStateOf(0) }
    var hitsCount by remember { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var showVisualHint by remember { mutableStateOf(false) }
    var userToggledHint by remember { mutableStateOf(false) }

    // If the device lacks an Arabic TTS engine, automatically enable visual hint so gameplay remains 100% playable
    LaunchedEffect(isTtsInit, isArabicVoiceReady) {
        if (isTtsInit && !isArabicVoiceReady && !userToggledHint) {
            showVisualHint = true
        }
    }

    var targetLetter by remember { mutableStateOf<ArabicLetter?>(null) }
    var syncTimer by remember { mutableFloatStateOf(0f) }
    var timeSinceSpoken by remember { mutableFloatStateOf(0f) }
    var reSpokenOnce by remember { mutableStateOf(false) }
    var cannonAngleRad by remember { mutableFloatStateOf((-PI / 2.0).toFloat()) }
    var screenShake by remember { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var playfieldSize by remember { mutableStateOf(IntSize.Zero) }

    val orbs = remember { mutableStateListOf<FallingOrb>() }
    val lasers = remember { mutableStateListOf<LaserBeam>() }
    val sparks = remember { mutableStateListOf<SparkParticle>() }
    val shockwaves = remember { mutableStateListOf<Shockwave>() }
    val popups = remember { mutableStateListOf<ScorePopup>() }

    var nextOrbId by remember { mutableLongStateOf(1L) }
    var spawnAccumulator by remember { mutableFloatStateOf(0f) }

    val stars = remember {
        val r = Random(42)
        List(45) {
            StarDot(
                xFraction = r.nextFloat(),
                yFraction = r.nextFloat(),
                radius = 1.5f + r.nextFloat() * 2.5f,
                phase = r.nextFloat() * 6.28f
            )
        }
    }

    fun saveBestIfNeeded(newScore: Int) {
        if (newScore > bestScore) {
            bestScore = newScore
            prefs.putInt(KEY_SHOOTER_BEST, newScore)
        }
    }

    fun spawnOrb(forceLetter: ArabicLetter? = null, startYOverride: Float? = null): FallingOrb? {
        val w = playfieldSize.width.toFloat()
        if (w <= 0f) return null

        val radius = (w * 0.095f).coerceIn(58f, 94f)
        val usedGlyphs = orbs.map { it.letter.glyph }.toSet()
        val chosen = forceLetter ?: ArabicAlphabet.letters
            .filter { it.glyph !in usedGlyphs }
            .randomOrNull()
            ?: ArabicAlphabet.letters.random()

        val margin = radius + 24f
        var bestX = Random.nextFloat() * (w - margin * 2f).coerceAtLeast(1f) + margin
        // Try to avoid spawning directly on top of another high orb
        repeat(6) {
            val candidateX = Random.nextFloat() * (w - margin * 2f).coerceAtLeast(1f) + margin
            val tooClose = orbs.any { it.y < radius * 3.5f && kotlin.math.abs(it.x - candidateX) < radius * 2.15f }
            if (!tooClose) {
                bestX = candidateX
                return@repeat
            }
        }

        val speedScale = 1f + (score / 400f).coerceAtMost(1.35f)
        val baseSpeed = (playfieldSize.height.toFloat() * 0.115f).coerceIn(110f, 230f)
        val orb = FallingOrb(
            id = nextOrbId++,
            letter = chosen,
            x = bestX,
            y = startYOverride ?: (-radius * 0.7f),
            radius = radius,
            speedY = baseSpeed * speedScale * (0.88f + Random.nextFloat() * 0.25f),
            swayPhase = Random.nextFloat() * 6.28f,
            swayAmplitude = 14f + Random.nextFloat() * 18f
        )
        orbs.add(orb)
        return orb
    }

    fun announceTarget(letter: ArabicLetter) {
        targetLetter = letter
        syncTimer = SYNC_WINDOW_SECONDS
        timeSinceSpoken = 0f
        reSpokenOnce = false
        audioEngine.speakLetter(letter)
    }

    fun pickNextTarget() {
        val h = playfieldSize.height.toFloat()
        val goodCandidates = orbs.filter { it.y < h * 0.56f }
        val chosenOrb = goodCandidates.randomOrNull() ?: spawnOrb(startYOverride = 65f)
        if (chosenOrb != null) {
            announceTarget(chosenOrb.letter)
        }
    }

    fun startNewGame() {
        orbs.clear()
        lasers.clear()
        sparks.clear()
        shockwaves.clear()
        popups.clear()
        score = 0
        lives = MAX_LIVES
        combo = 0
        hitsCount = 0
        spawnAccumulator = 0f
        screenShake = 0f
        targetLetter = null
        phase = ShooterPhase.PLAYING

        if (playfieldSize.width > 0 && playfieldSize.height > 0) {
            val initialCount = 4
            repeat(initialCount) { idx ->
                spawnOrb(startYOverride = 80f + idx * 95f)
            }
            pickNextTarget()
        }
    }

    fun spawnExplosion(x: Float, y: Float, orbColor: Color, perfectSync: Boolean) {
        val particleCount = if (perfectSync) 34 else 24
        repeat(particleCount) {
            val angle = Random.nextFloat() * (2f * PI.toFloat())
            val speed = 150f + Random.nextFloat() * (if (perfectSync) 520f else 380f)
            val color = when (it % 3) {
                0 -> orbColor
                1 -> GoldAccent
                else -> Color.White
            }
            sparks.add(
                SparkParticle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    radius = 5f + Random.nextFloat() * 8f,
                    color = color,
                    life = 1f
                )
            )
        }
        shockwaves.add(
            Shockwave(
                center = Offset(x, y),
                maxRadius = if (perfectSync) 190f else 145f,
                color = if (perfectSync) GoldAccent else orbColor,
                life = 1f
            )
        )
    }

    fun triggerLossOfLife(reasonX: Float, reasonY: Float, label: String) {
        combo = 0
        lives = (lives - 1).coerceAtLeast(0)
        screenShake = 14f
        popups.add(ScorePopup(reasonX, reasonY, label, CoralRed))
        if (lives <= 0) {
            phase = ShooterPhase.GAME_OVER
            saveBestIfNeeded(score)
            audioEngine.playGameOver()
        } else {
            audioEngine.playWrongHit()
        }
    }

    fun handleTap(tapOffset: Offset) {
        if (phase != ShooterPhase.PLAYING) return
        val w = playfieldSize.width.toFloat()
        val h = playfieldSize.height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cannonOrigin = Offset(w / 2f, h - 56f)
        cannonAngleRad = atan2(tapOffset.y - cannonOrigin.y, tapOffset.x - cannonOrigin.x)

        // Find tapped orb (generous hit radius for snappy touch gameplay)
        val hitOrb = orbs.minByOrNull { orb ->
            hypot(orb.x - tapOffset.x, orb.y - tapOffset.y)
        }?.takeIf { orb ->
            hypot(orb.x - tapOffset.x, orb.y - tapOffset.y) <= orb.radius * 1.48f
        }

        if (hitOrb == null) {
            // Missed open space shot (pure visual laser)
            lasers.add(LaserBeam(cannonOrigin, tapOffset, ElectricCyan.copy(alpha = 0.65f)))
            return
        }

        val currentTarget = targetLetter
        if (currentTarget != null && hitOrb.letter.glyph == currentTarget.glyph) {
            val perfectSync = syncTimer > 0f
            lasers.add(
                LaserBeam(
                    start = cannonOrigin,
                    end = Offset(hitOrb.x, hitOrb.y),
                    color = if (perfectSync) GoldAccent else ElectricCyan
                )
            )
            spawnExplosion(hitOrb.x, hitOrb.y, hitOrb.letter.orbColor, perfectSync)
            orbs.remove(hitOrb)

            combo += 1
            hitsCount += 1
            val basePoints = if (perfectSync) 25 else 15
            val comboBonus = ((combo - 1) * 5).coerceAtMost(30)
            val totalGain = basePoints + comboBonus
            score += totalGain
            saveBestIfNeeded(score)

            val label = if (perfectSync) "تزامن مثالي! +$totalGain" else "+$totalGain"
            popups.add(
                ScorePopup(
                    x = hitOrb.x,
                    y = hitOrb.y - 20f,
                    text = label,
                    color = if (perfectSync) GoldAccent else EmeraldGreen
                )
            )
            audioEngine.playLaserAndExplosion(perfectSync)

            // Ensure field stays populated, then pick & speak next letter
            while (orbs.size < 4) {
                spawnOrb()
            }
            pickNextTarget()
        } else {
            // Shot the wrong Arabic letter
            lasers.add(
                LaserBeam(
                    start = cannonOrigin,
                    end = Offset(hitOrb.x, hitOrb.y),
                    color = CoralRed
                )
            )
            repeat(10) {
                val a = Random.nextFloat() * 6.28f
                sparks.add(
                    SparkParticle(
                        x = hitOrb.x,
                        y = hitOrb.y,
                        vx = cos(a) * 180f,
                        vy = sin(a) * 180f,
                        radius = 5f,
                        color = CoralRed
                    )
                )
            }
            triggerLossOfLife(hitOrb.x, hitOrb.y - 24f, "حرف خاطئ!")
            // Re-announce the target letter so the player hears it again
            if (phase == ShooterPhase.PLAYING) {
                targetLetter?.let {
                    syncTimer = SYNC_WINDOW_SECONDS
                    timeSinceSpoken = 0f
                    audioEngine.speakLetter(it)
                }
            }
        }
    }

    // Main 60fps simulation loop
    LaunchedEffect(phase) {
        if (phase != ShooterPhase.PLAYING) return@LaunchedEffect

        var lastFrameNanos = 0L
        while (phase == ShooterPhase.PLAYING) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos == 0L) {
                    lastFrameNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastFrameNanos = frameNanos

                val w = playfieldSize.width.toFloat()
                val h = playfieldSize.height.toFloat()
                if (w <= 0f || h <= 0f) return@withFrameNanos

                // Seed initial letters if game started before layout measured
                if (orbs.isEmpty() && targetLetter == null) {
                    repeat(4) { idx ->
                        spawnOrb(startYOverride = 80f + idx * 95f)
                    }
                    pickNextTarget()
                }

                // Sync window & auto re-speak timer
                if (syncTimer > 0f) {
                    syncTimer = (syncTimer - dt).coerceAtLeast(0f)
                }
                timeSinceSpoken += dt
                if (timeSinceSpoken >= REPEAT_REMINDER_SECONDS && !reSpokenOnce) {
                    reSpokenOnce = true
                    targetLetter?.let {
                        syncTimer = SYNC_WINDOW_SECONDS
                        audioEngine.speakLetter(it)
                    }
                }

                // Spawn new letters to keep 5..6 on screen
                val desiredCount = (5 + (score / 250)).coerceAtMost(7)
                spawnAccumulator += dt
                if (orbs.size < desiredCount && spawnAccumulator >= 0.72f) {
                    spawnAccumulator = 0f
                    spawnOrb()
                }

                // Move falling orbs
                val bottomLimit = h - 105f
                val escapedOrbs = mutableListOf<FallingOrb>()
                val timeSec = frameNanos / 1_000_000_000f
                for (orb in orbs) {
                    orb.y += orb.speedY * dt
                    orb.x = (orb.x + sin(timeSec * 1.9f + orb.swayPhase) * orb.swayAmplitude * dt)
                        .coerceIn(orb.radius + 12f, w - orb.radius - 12f)
                    if (orb.y - orb.radius > bottomLimit) {
                        escapedOrbs.add(orb)
                    }
                }

                if (escapedOrbs.isNotEmpty()) {
                    for (escaped in escapedOrbs) {
                        orbs.remove(escaped)
                        if (targetLetter?.glyph == escaped.letter.glyph) {
                            triggerLossOfLife(escaped.x, bottomLimit - 40f, "فاتك الحرف!")
                            if (phase == ShooterPhase.PLAYING) {
                                pickNextTarget()
                            }
                        }
                    }
                }

                // Make sure target letter still exists on screen
                val currentTarget = targetLetter
                if (phase == ShooterPhase.PLAYING && (currentTarget == null || orbs.none { it.letter.glyph == currentTarget.glyph })) {
                    pickNextTarget()
                }

                // Update laser beams
                val laserIter = lasers.iterator()
                while (laserIter.hasNext()) {
                    val beam = laserIter.next()
                    beam.life -= dt * 5.2f
                    if (beam.life <= 0f) laserIter.remove()
                }

                // Update explosion sparks
                val sparkIter = sparks.iterator()
                while (sparkIter.hasNext()) {
                    val p = sparkIter.next()
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    p.vy += 320f * dt // gravity
                    p.life -= dt * 1.65f
                    if (p.life <= 0f) sparkIter.remove()
                }

                // Update shockwaves
                val waveIter = shockwaves.iterator()
                while (waveIter.hasNext()) {
                    val sw = waveIter.next()
                    sw.life -= dt * 2.5f
                    if (sw.life <= 0f) waveIter.remove()
                }

                // Update floating score popups
                val popupIter = popups.iterator()
                while (popupIter.hasNext()) {
                    val pop = popupIter.next()
                    pop.y -= 75f * dt
                    pop.life -= dt * 1.15f
                    if (pop.life <= 0f) popupIter.remove()
                }

                if (screenShake > 0f) {
                    screenShake = (screenShake - dt * 55f).coerceAtLeast(0f)
                }

                frameTick = frameNanos
            }
        }
    }

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val pulseTransition = rememberInfiniteTransition(label = "audioPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1026), Color(0xFF10193A), Color(0xFF070B1A))
                )
            )
            .safeDrawingPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top HUD Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "العودة للرئيسية",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "صائد الحروف",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "النقاط: $score  •  الأعلى: $bestScore",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Lives hearts
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(MAX_LIVES) { idx ->
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = if (idx < lives) CoralRed else Color(0xFF334155),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            userToggledHint = true
                            showVisualHint = !showVisualHint
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (showVisualHint) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "إظهار أو إخفاء الحرف",
                            tint = if (showVisualHint) GoldAccent else Color(0xFF94A3B8)
                        )
                    }

                    IconButton(
                        onClick = {
                            isMuted = !isMuted
                            audioEngine.isMuted = isMuted
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "كتم الصوت",
                            tint = if (isMuted) CoralRed else Color.White
                        )
                    }

                    if (phase == ShooterPhase.PLAYING || phase == ShooterPhase.PAUSED) {
                        IconButton(
                            onClick = {
                                phase = if (phase == ShooterPhase.PLAYING) ShooterPhase.PAUSED else ShooterPhase.PLAYING
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (phase == ShooterPhase.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = "إيقاف مؤقت",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Audio Sync Indicator & Repeat Sound Bar
            if (phase == ShooterPhase.PLAYING || phase == ShooterPhase.PAUSED) {
                val syncRatio = (syncTimer / SYNC_WINDOW_SECONDS).coerceIn(0f, 1f)
                val inSync = syncRatio > 0f
                Surface(
                    color = Color(0xFF162142),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .border(
                            width = 1.2.dp,
                            color = if (inSync) GoldAccent.copy(alpha = 0.7f) else ElectricCyan.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable {
                            targetLetter?.let {
                                syncTimer = SYNC_WINDOW_SECONDS
                                timeSinceSpoken = 0f
                                audioEngine.speakLetter(it)
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (inSync) GoldAccent.copy(alpha = 0.22f)
                                            else ElectricCyan.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = if (inSync) GoldAccent else ElectricCyan,
                                        modifier = Modifier.size((20f * if (inSync) pulseScale else 1f).dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (showVisualHint && targetLetter != null) {
                                            "أطلق على الحرف: ${targetLetter!!.glyph} (${targetLetter!!.name})"
                                        } else {
                                            "استمع للحرف وأطلق عليه الآن!"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (combo >= 2) "سلسلة متتالية ×$combo 🔥  •  اضغط لإعادة الصوت" else "اضغط هنا لإعادة سماع الحرف",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = 11.sp,
                                        color = if (combo >= 2) GoldAccent else Color(0xFF94A3B8)
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "إعادة السماع",
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        // Sync window progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF0C1329))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(syncRatio)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(ElectricCyan, GoldAccent)
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            // Main Interactive Playfield Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onSizeChanged { playfieldSize = it }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            handleTap(offset)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Read frameTick so Compose redraws on every simulation frame
                    val currentTimeSec = frameTick / 1_000_000_000f

                    val shakeX = if (screenShake > 0f) (Random.nextFloat() - 0.5f) * screenShake else 0f
                    val shakeY = if (screenShake > 0f) (Random.nextFloat() - 0.5f) * screenShake else 0f

                    // Twinkling space stars
                    for (star in stars) {
                        val alpha = 0.25f + 0.55f * ((sin(currentTimeSec * 2.2f + star.phase) + 1f) / 2f)
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = star.radius,
                            center = Offset(star.xFraction * size.width, star.yFraction * size.height)
                        )
                    }

                    // Danger horizon line near cannon
                    val dangerY = size.height - 102f
                    drawLine(
                        color = CoralRed.copy(alpha = 0.28f),
                        start = Offset(0f, dangerY),
                        end = Offset(size.width, dangerY),
                        strokeWidth = 2.dp.toPx()
                    )

                    // Draw Laser Beams
                    for (beam in lasers) {
                        val s = Offset(beam.start.x + shakeX, beam.start.y + shakeY)
                        val e = Offset(beam.end.x + shakeX, beam.end.y + shakeY)
                        drawLine(
                            color = beam.color.copy(alpha = beam.life * 0.45f),
                            start = s,
                            end = e,
                            strokeWidth = 18f * beam.life,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White.copy(alpha = beam.life),
                            start = s,
                            end = e,
                            strokeWidth = 6f * beam.life,
                            cap = StrokeCap.Round
                        )
                    }

                    // Draw Falling Arabic Letter Orbs
                    for (orb in orbs) {
                        val center = Offset(orb.x + shakeX, orb.y + shakeY)
                        // Outer aura
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orb.letter.orbColor.copy(alpha = 0.45f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = orb.radius * 1.38f
                            ),
                            radius = orb.radius * 1.38f,
                            center = center
                        )
                        // Orb body
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orb.letter.orbColor.copy(alpha = 0.95f),
                                    orb.letter.orbColor.copy(alpha = 0.55f),
                                    Color(0xFF0F172A)
                                ),
                                center = Offset(center.x - orb.radius * 0.25f, center.y - orb.radius * 0.25f),
                                radius = orb.radius * 1.15f
                            ),
                            radius = orb.radius,
                            center = center
                        )
                        // Crisp rim
                        drawCircle(
                            color = Color.White.copy(alpha = 0.65f),
                            radius = orb.radius,
                            center = center,
                            style = Stroke(width = 2.5f)
                        )
                        // Arabic letter glyph
                        val glyphSp = with(density) { (orb.radius * 1.08f).toSp() }
                        val glyphLayout = textMeasurer.measure(
                            text = orb.letter.glyph,
                            style = TextStyle(
                                color = Color.White,
                                fontSize = glyphSp,
                                fontWeight = FontWeight.Bold,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.67f),
                                    offset = Offset(0f, 3f),
                                    blurRadius = 8f
                                )
                            )
                        )
                        drawText(
                            textLayoutResult = glyphLayout,
                            topLeft = Offset(
                                center.x - glyphLayout.size.width / 2f,
                                center.y - glyphLayout.size.height / 2f
                            )
                        )
                    }

                    // Draw Shockwaves
                    for (sw in shockwaves) {
                        val progress = 1f - sw.life
                        val currentRadius = sw.maxRadius * progress
                        drawCircle(
                            color = sw.color.copy(alpha = sw.life * 0.85f),
                            radius = currentRadius,
                            center = Offset(sw.center.x + shakeX, sw.center.y + shakeY),
                            style = Stroke(width = (8f * sw.life).coerceAtLeast(1f))
                        )
                    }

                    // Draw Explosion Sparks
                    for (p in sparks) {
                        drawCircle(
                            color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                            radius = p.radius * p.life,
                            center = Offset(p.x + shakeX, p.y + shakeY)
                        )
                    }

                    // Draw Floating Score Popups
                    for (pop in popups) {
                        val popSp = with(density) { 36f.toSp() }
                        val popLayout = textMeasurer.measure(
                            text = pop.text,
                            style = TextStyle(
                                color = pop.color.copy(alpha = pop.life.coerceIn(0f, 1f)),
                                fontSize = popSp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        drawText(
                            textLayoutResult = popLayout,
                            topLeft = Offset(
                                pop.x + shakeX - popLayout.size.width / 2f,
                                pop.y + shakeY - popLayout.size.height / 2f
                            )
                        )
                    }

                    // Draw Arcade Cannon at Bottom Center
                    val cannonCenter = Offset(size.width / 2f + shakeX, size.height - 52f + shakeY)
                    val barrelLen = 62f
                    val barrelEnd = Offset(
                        x = cannonCenter.x + cos(cannonAngleRad) * barrelLen,
                        y = cannonCenter.y + sin(cannonAngleRad) * barrelLen
                    )
                    drawLine(
                        color = ElectricCyan,
                        start = cannonCenter,
                        end = barrelEnd,
                        strokeWidth = 18f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White,
                        start = cannonCenter,
                        end = barrelEnd,
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                    // Cannon base dome
                    val basePath = Path().apply {
                        moveTo(cannonCenter.x - 44f, size.height)
                        lineTo(cannonCenter.x - 32f, cannonCenter.y)
                        lineTo(cannonCenter.x + 32f, cannonCenter.y)
                        lineTo(cannonCenter.x + 44f, size.height)
                        close()
                    }
                    drawPath(basePath, color = Color(0xFF1E293B))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(VibrantPurple, Color(0xFF1E1B4B)),
                            center = cannonCenter,
                            radius = 34f
                        ),
                        radius = 32f,
                        center = cannonCenter
                    )
                    drawCircle(
                        color = ElectricCyan,
                        radius = 12f,
                        center = cannonCenter
                    )
                }

                // Ready / Pause / Game Over Overlays
                if (phase != ShooterPhase.PLAYING) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xCC060A17)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = Color(0xFF151E3B),
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth()
                                .border(
                                    width = 1.5.dp,
                                    color = ElectricCyan.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(28.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                when (phase) {
                                    ShooterPhase.READY -> {
                                        Text(
                                            text = "🎯 صائد الحروف",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "استمع لصوت الحرف العربي ثم اضغط عليه أثناء سقوطه لتطلق النار وتفجّره! الإصابة المتزامنة مع الصوت تمنحك نقاطاً إضافية.",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color(0xFFCBD5E1),
                                            textAlign = TextAlign.Center
                                        )
                                        if (isTtsInit && !isArabicVoiceReady) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = "ملاحظة: الصوت العربي غير مثبت على هذا الجهاز، تم تفعيل إظهار الحرف تلقائياً.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = GoldAccent,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(22.dp))
                                        Button(
                                            onClick = { startNewGame() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ElectricCyan,
                                                contentColor = Color(0xFF041D29)
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp)
                                        ) {
                                            Text(
                                                text = "ابدأ اللعب",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    ShooterPhase.PAUSED -> {
                                        Text(
                                            text = "اللعبة متوقفة مؤقتاً",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(18.dp))
                                        Button(
                                            onClick = { phase = ShooterPhase.PLAYING },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ElectricCyan,
                                                contentColor = Color(0xFF041D29)
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                        ) {
                                            Text("متابعة اللعب", fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = { startNewGame() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF24325B),
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                        ) {
                                            Text("إعادة من البداية")
                                        }
                                    }

                                    ShooterPhase.GAME_OVER -> {
                                        Text(
                                            text = "انتهت الجولة! 💥",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            StatPill("النقاط", "$score", ElectricCyan)
                                            StatPill("الأحرف المصابة", "$hitsCount", EmeraldGreen)
                                            StatPill("أعلى نتيجة", "$bestScore", GoldAccent)
                                        }
                                        Spacer(modifier = Modifier.height(22.dp))
                                        Button(
                                            onClick = { startNewGame() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ElectricCyan,
                                                contentColor = Color(0xFF041D29)
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp)
                                        ) {
                                            Text(
                                                text = "العب مجدداً",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    ShooterPhase.PLAYING -> Unit
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            color = Color(0xFF94A3B8)
        )
    }
}
