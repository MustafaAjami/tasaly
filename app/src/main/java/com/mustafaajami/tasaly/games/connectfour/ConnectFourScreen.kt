package com.mustafaajami.tasaly.games.connectfour

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBounce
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mustafaajami.tasaly.ui.theme.CardSurface
import com.mustafaajami.tasaly.ui.theme.ElectricCyan
import com.mustafaajami.tasaly.ui.theme.GoldAccent
import com.mustafaajami.tasaly.ui.theme.MidnightBg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val DiscRedLight = Color(0xFFFF6B6B)
private val DiscRedMain = Color(0xFFEF4444)
private val DiscRedDark = Color(0xFF991B1B)

private val DiscYellowLight = Color(0xFFFEF08A)
private val DiscYellowMain = Color(0xFFFACC15)
private val DiscYellowDark = Color(0xFFA16207)

private val BoardBlueTop = Color(0xFF2563EB)
private val BoardBlueBottom = Color(0xFF1D4ED8)
private val SlotEmptyBg = Color(0xFF0C152B)

private data class DroppingDisc(
    val col: Int,
    val targetRow: Int,
    val disc: Disc
)

@Composable
fun ConnectFourScreen(
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(ConnectFourMode.VS_AI) }
    var difficulty by remember { mutableStateOf(AiDifficulty.MEDIUM) }
    var board by remember { mutableStateOf(ConnectFourEngine.emptyBoard()) }
    var currentTurn by remember { mutableStateOf(Disc.RED) }
    var winResult by remember { mutableStateOf<WinResult?>(null) }
    var isDraw by remember { mutableStateOf(false) }
    var isAiThinking by remember { mutableStateOf(false) }
    var isAnimatingDrop by remember { mutableStateOf(false) }
    var droppingDisc by remember { mutableStateOf<DroppingDisc?>(null) }
    var lastMove by remember { mutableStateOf<BoardCell?>(null) }

    var redWins by remember { mutableIntStateOf(0) }
    var yellowWins by remember { mutableIntStateOf(0) }
    var drawsCount by remember { mutableIntStateOf(0) }
    val history = remember { mutableStateListOf<MoveRecord>() }

    val dropRowAnim = remember { Animatable(-1f) }

    val pulseTransition = rememberInfiniteTransition(label = "winPulse")
    val winGlowAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "winGlowAlpha"
    )

    fun resetRound() {
        board = ConnectFourEngine.emptyBoard()
        currentTurn = Disc.RED
        winResult = null
        isDraw = false
        isAiThinking = false
        isAnimatingDrop = false
        droppingDisc = null
        lastMove = null
        history.clear()
    }

    fun performDrop(col: Int, disc: Disc) {
        if (isAnimatingDrop || winResult != null || isDraw) return
        val targetRow = ConnectFourEngine.findLowestEmptyRow(board, col) ?: return

        scope.launch {
            isAnimatingDrop = true
            droppingDisc = DroppingDisc(col = col, targetRow = targetRow, disc = disc)
            dropRowAnim.snapTo(-0.85f)
            val duration = (220 + targetRow * 55).coerceAtMost(540)
            dropRowAnim.animateTo(
                targetValue = targetRow.toFloat(),
                animationSpec = tween(durationMillis = duration, easing = EaseOutBounce)
            )

            val updated = ConnectFourEngine.cloneBoard(board)
            updated[targetRow][col] = disc
            board = updated
            lastMove = BoardCell(targetRow, col)
            history.add(MoveRecord(targetRow, col, disc))
            droppingDisc = null
            isAnimatingDrop = false

            val win = ConnectFourEngine.findWinner(updated)
            if (win != null) {
                winResult = win
                if (win.winner == Disc.RED) redWins++ else yellowWins++
            } else if (ConnectFourEngine.isBoardFull(updated)) {
                isDraw = true
                drawsCount++
            } else {
                currentTurn = disc.opponent()
            }
        }
    }

    fun undoLastMove() {
        if (isAnimatingDrop || isAiThinking || history.isEmpty()) return
        val stepsToUndo = if (mode == ConnectFourMode.VS_AI && history.size >= 2 && currentTurn == Disc.RED) 2 else 1
        val updated = ConnectFourEngine.cloneBoard(board)
        repeat(stepsToUndo) {
            if (history.isNotEmpty()) {
                val rec = history.removeAt(history.lastIndex)
                updated[rec.row][rec.col] = Disc.EMPTY
                currentTurn = rec.disc
            }
        }
        board = updated
        winResult = null
        isDraw = false
        lastMove = history.lastOrNull()?.let { BoardCell(it.row, it.col) }
    }

    // Trigger AI move automatically when it's Yellow's turn in VS_AI mode
    LaunchedEffect(currentTurn, mode, winResult, isDraw, isAnimatingDrop) {
        if (mode == ConnectFourMode.VS_AI &&
            currentTurn == Disc.YELLOW &&
            winResult == null &&
            !isDraw &&
            !isAnimatingDrop
        ) {
            isAiThinking = true
            delay(280)
            val boardSnapshot = ConnectFourEngine.cloneBoard(board)
            val aiCol = withContext(Dispatchers.Default) {
                ConnectFourEngine.chooseAiColumn(boardSnapshot, Disc.YELLOW, difficulty)
            }
            isAiThinking = false
            if (aiCol >= 0) {
                performDrop(aiCol, Disc.YELLOW)
            }
        }
    }

    val redLabel = if (mode == ConnectFourMode.VS_AI) "أنت" else "اللاعب ١"
    val yellowLabel = if (mode == ConnectFourMode.VS_AI) "الذكاء" else "اللاعب ٢"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0E1734), MidnightBg, Color(0xFF070C1A))
                )
            )
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "العودة",
                        tint = Color.White
                    )
                }
                Text(
                    text = "الأربعة تربح",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { undoLastMove() },
                    enabled = history.isNotEmpty() && !isAnimatingDrop && !isAiThinking && winResult == null && !isDraw
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "تراجع",
                        tint = if (history.isNotEmpty() && winResult == null && !isDraw) Color.White else Color(0xFF475569)
                    )
                }
                IconButton(onClick = { resetRound() }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "جولة جديدة",
                        tint = ElectricCyan
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Mode & Difficulty Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConnectFourMode.entries.forEach { m ->
                val selected = mode == m
                Surface(
                    color = if (selected) ElectricCyan else CardSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (mode != m) {
                                mode = m
                                redWins = 0
                                yellowWins = 0
                                drawsCount = 0
                                resetRound()
                            }
                        }
                ) {
                    Text(
                        text = m.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color(0xFF042029) else Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }

        if (mode == ConnectFourMode.VS_AI) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiDifficulty.entries.forEach { diff ->
                    val selected = difficulty == diff
                    Surface(
                        color = if (selected) GoldAccent.copy(alpha = 0.22f) else CardSurface.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = 1.dp,
                                color = if (selected) GoldAccent else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (difficulty != diff) {
                                    difficulty = diff
                                    resetRound()
                                }
                            }
                    ) {
                        Text(
                            text = diff.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 13.sp,
                            color = if (selected) GoldAccent else Color(0xFF94A3B8),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 7.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Scoreboard & Turn Indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PlayerScoreCard(
                name = redLabel,
                score = redWins,
                discColor = DiscRedMain,
                isActive = winResult == null && !isDraw && currentTurn == Disc.RED,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "تعادل",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Text(
                        text = "$drawsCount",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
            PlayerScoreCard(
                name = yellowLabel,
                score = yellowWins,
                discColor = DiscYellowMain,
                isActive = winResult == null && !isDraw && currentTurn == Disc.YELLOW,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Status Banner
        val statusText = when {
            winResult != null -> {
                val winnerName = if (winResult!!.winner == Disc.RED) redLabel else yellowLabel
                "🏆 فاز $winnerName!"
            }
            isDraw -> "🤝 تعادل! امتلأت اللوحة"
            isAiThinking -> "🤖 الذكاء الاصطناعي يفكر..."
            else -> {
                val turnName = if (currentTurn == Disc.RED) redLabel else yellowLabel
                "دور $turnName — اضغط على أي عمود"
            }
        }

        val statusAccent = when {
            winResult?.winner == Disc.RED -> DiscRedMain
            winResult?.winner == Disc.YELLOW -> DiscYellowMain
            isDraw -> ElectricCyan
            currentTurn == Disc.RED -> DiscRedLight
            else -> DiscYellowMain
        }

        Surface(
            color = statusAccent.copy(alpha = 0.16f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, statusAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Column Drop Arrows + Board (LTR for deterministic 0..6 column coordinate alignment)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (c in 0 until CONNECT_COLS) {
                    val canPlay = board[0][c] == Disc.EMPTY && winResult == null && !isDraw && !isAiThinking && !isAnimatingDrop
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = canPlay) {
                                performDrop(c, currentTurn)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "إسقاط في العمود ${c + 1}",
                            tint = if (canPlay) {
                                if (currentTurn == Disc.RED) DiscRedLight else DiscYellowMain
                            } else {
                                Color(0xFF334155)
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val winningSet = winResult?.cells?.toSet().orEmpty()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(7f / 6.15f)
                    .clip(RoundedCornerShape(22.dp))
                    .pointerInput(mode, currentTurn, winResult, isDraw, isAiThinking, isAnimatingDrop) {
                        detectTapGestures { offset ->
                            if (winResult != null || isDraw || isAiThinking || isAnimatingDrop) return@detectTapGestures
                            if (mode == ConnectFourMode.VS_AI && currentTurn == Disc.YELLOW) return@detectTapGestures
                            val col = ((offset.x / size.width) * CONNECT_COLS)
                                .toInt()
                                .coerceIn(0, CONNECT_COLS - 1)
                            performDrop(col, currentTurn)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val padding = 10.dp.toPx()
                    val gridWidth = size.width - padding * 2f
                    val gridHeight = size.height - padding * 2f
                    val cellW = gridWidth / CONNECT_COLS
                    val cellH = gridHeight / CONNECT_ROWS
                    val discRadius = minOf(cellW, cellH) * 0.40f

                    // Board Frame
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(BoardBlueTop, BoardBlueBottom)
                        ),
                        cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx())
                    )

                    // Inner subtle highlight border
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.2f),
                        cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Draw slots & placed discs
                    for (r in 0 until CONNECT_ROWS) {
                        for (c in 0 until CONNECT_COLS) {
                            val center = Offset(
                                x = padding + cellW * (c + 0.5f),
                                y = padding + cellH * (r + 0.5f)
                            )
                            // Empty socket cavity
                            drawCircle(
                                color = SlotEmptyBg,
                                radius = discRadius * 1.04f,
                                center = center
                            )

                            val disc = board[r][c]
                            if (disc != Disc.EMPTY) {
                                drawGameDisc(center, discRadius, disc)

                                val cell = BoardCell(r, c)
                                if (cell in winningSet) {
                                    drawCircle(
                                        color = Color.White.copy(alpha = winGlowAlpha),
                                        radius = discRadius * 0.92f,
                                        center = center,
                                        style = Stroke(width = 4.dp.toPx())
                                    )
                                } else if (cell == lastMove) {
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.65f),
                                        radius = discRadius * 0.22f,
                                        center = center
                                    )
                                }
                            }
                        }
                    }

                    // Draw falling animated disc on top
                    val activeDrop = droppingDisc
                    if (activeDrop != null) {
                        val animY = padding + cellH * (dropRowAnim.value + 0.5f)
                        val animX = padding + cellW * (activeDrop.col + 0.5f)
                        drawGameDisc(Offset(animX, animY), discRadius, activeDrop.disc)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (winResult != null || isDraw) {
            Button(
                onClick = { resetRound() },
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
                    text = "جولة جديدة",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

private fun DrawScope.drawGameDisc(center: Offset, radius: Float, disc: Disc) {
    val (light, main, dark) = when (disc) {
        Disc.RED -> Triple(DiscRedLight, DiscRedMain, DiscRedDark)
        Disc.YELLOW -> Triple(DiscYellowLight, DiscYellowMain, DiscYellowDark)
        Disc.EMPTY -> return
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(light, main, dark),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
            radius = radius * 1.25f
        ),
        radius = radius,
        center = center
    )
    // Inner engraved ring
    drawCircle(
        color = dark.copy(alpha = 0.35f),
        radius = radius * 0.72f,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )
}

@Composable
private fun PlayerScoreCard(
    name: String,
    score: Int,
    discColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = if (isActive) discColor.copy(alpha = 0.18f) else CardSurface,
        shape = shape,
        modifier = modifier.border(
            width = if (isActive) 1.8.dp else 1.dp,
            color = if (isActive) discColor else Color.White.copy(alpha = 0.08f),
            shape = shape
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(discColor)
                        .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleLarge,
                color = discColor
            )
        }
    }
}
