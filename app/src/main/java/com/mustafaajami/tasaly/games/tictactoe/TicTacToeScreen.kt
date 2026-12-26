package com.mustafaajami.tasaly.games.tictactoe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.mustafaajami.tasaly.ui.theme.VibrantPurple
import kotlinx.coroutines.delay

private val MarkXColor = Color(0xFF22D3EE)
private val MarkOColor = Color(0xFFFB7185)

@Composable
fun TicTacToeScreen(
    onBack: () -> Unit
) {
    var mode by remember { mutableStateOf(XoMode.VS_AI) }
    var difficulty by remember { mutableStateOf(XoDifficulty.MEDIUM) }
    var board by remember { mutableStateOf(TicTacToeEngine.emptyBoard()) }
    var currentTurn by remember { mutableStateOf(Mark.X) }
    var winLine by remember { mutableStateOf<XoWinLine?>(null) }
    var isDraw by remember { mutableStateOf(false) }
    var isAiThinking by remember { mutableStateOf(false) }

    var xWins by remember { mutableIntStateOf(0) }
    var oWins by remember { mutableIntStateOf(0) }
    var draws by remember { mutableIntStateOf(0) }

    val strikeProgress = remember { Animatable(0f) }

    fun resetRound() {
        board = TicTacToeEngine.emptyBoard()
        currentTurn = Mark.X
        winLine = null
        isDraw = false
        isAiThinking = false
    }

    fun applyMove(index: Int, mark: Mark) {
        if (board[index] != Mark.EMPTY || winLine != null || isDraw) return
        val updated = board.toMutableList()
        updated[index] = mark
        board = updated

        val win = TicTacToeEngine.findWinner(updated)
        if (win != null) {
            winLine = win
            if (win.winner == Mark.X) xWins++ else oWins++
        } else if (TicTacToeEngine.isDraw(updated)) {
            isDraw = true
            draws++
        } else {
            currentTurn = mark.opponent()
        }
    }

    // Animate winning strike-through line when a win occurs
    LaunchedEffect(winLine) {
        if (winLine != null) {
            strikeProgress.snapTo(0f)
            strikeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        } else {
            strikeProgress.snapTo(0f)
        }
    }

    // AI Turn
    LaunchedEffect(currentTurn, mode, winLine, isDraw) {
        if (mode == XoMode.VS_AI && currentTurn == Mark.O && winLine == null && !isDraw) {
            isAiThinking = true
            delay(320L)
            val move = TicTacToeEngine.chooseAiMove(board, Mark.O, difficulty)
            isAiThinking = false
            if (move in 0..8) {
                applyMove(move, Mark.O)
            }
        }
    }

    val xLabel = if (mode == XoMode.VS_AI) "أنت (X)" else "اللاعب X"
    val oLabel = if (mode == XoMode.VS_AI) "الذكاء (O)" else "اللاعب O"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF171133), MidnightBg, Color(0xFF080C1A))
                )
            )
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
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
                    text = "إكس أو (XO)",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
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

        Spacer(modifier = Modifier.height(8.dp))

        // Mode selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            XoMode.entries.forEach { m ->
                val selected = mode == m
                Surface(
                    color = if (selected) VibrantPurple else CardSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (mode != m) {
                                mode = m
                                xWins = 0
                                oWins = 0
                                draws = 0
                                resetRound()
                            }
                        }
                ) {
                    Text(
                        text = m.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color.White else Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }

        if (mode == XoMode.VS_AI) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                XoDifficulty.entries.forEach { diff ->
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

        Spacer(modifier = Modifier.height(16.dp))

        // Scoreboard
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            XoScoreBadge(
                label = xLabel,
                score = xWins,
                accent = MarkXColor,
                isActive = winLine == null && !isDraw && currentTurn == Mark.X,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "تعادل", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Text(
                        text = "$draws",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
            XoScoreBadge(
                label = oLabel,
                score = oWins,
                accent = MarkOColor,
                isActive = winLine == null && !isDraw && currentTurn == Mark.O,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Status banner
        val statusText = when {
            winLine != null -> {
                val name = if (winLine!!.winner == Mark.X) xLabel else oLabel
                "🏆 فاز $name!"
            }
            isDraw -> "🤝 تعادل!"
            isAiThinking -> "🤖 الذكاء الاصطناعي يفكر..."
            else -> "دور ${if (currentTurn == Mark.X) xLabel else oLabel}"
        }
        val statusColor = when {
            winLine?.winner == Mark.X -> MarkXColor
            winLine?.winner == Mark.O -> MarkOColor
            isDraw -> GoldAccent
            currentTurn == Mark.X -> MarkXColor
            else -> MarkOColor
        }

        Surface(
            color = statusColor.copy(alpha = 0.16f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 3x3 Game Board
        val winningIndices = winLine?.indices?.toSet().orEmpty()
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF141B36))
                    .border(1.5.dp, VibrantPurple.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (row in 0 until 3) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (col in 0 until 3) {
                                val index = row * 3 + col
                                val mark = board[index]
                                val isWinningCell = index in winningIndices
                                val canTap = mark == Mark.EMPTY && winLine == null && !isDraw && !isAiThinking &&
                                    !(mode == XoMode.VS_AI && currentTurn == Mark.O)

                                XoCell(
                                    mark = mark,
                                    isWinningCell = isWinningCell,
                                    enabled = canTap,
                                    onClick = { applyMove(index, currentTurn) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // Animated Winning Strike-Through Line Overlay
                val activeWin = winLine
                if (activeWin != null && strikeProgress.value > 0f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val firstIdx = activeWin.indices.first()
                        val lastIdx = activeWin.indices.last()
                        val startRow = firstIdx / 3
                        val startCol = firstIdx % 3
                        val endRow = lastIdx / 3
                        val endCol = lastIdx % 3

                        val cellW = size.width / 3f
                        val cellH = size.height / 3f
                        val startOffset = Offset(cellW * (startCol + 0.5f), cellH * (startRow + 0.5f))
                        val endOffset = Offset(cellW * (endCol + 0.5f), cellH * (endRow + 0.5f))
                        val currentEnd = Offset(
                            x = startOffset.x + (endOffset.x - startOffset.x) * strikeProgress.value,
                            y = startOffset.y + (endOffset.y - startOffset.y) * strikeProgress.value
                        )

                        drawLine(
                            color = GoldAccent.copy(alpha = 0.4f),
                            start = startOffset,
                            end = currentEnd,
                            strokeWidth = 18.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = GoldAccent,
                            start = startOffset,
                            end = currentEnd,
                            strokeWidth = 7.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (winLine != null || isDraw) {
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

@Composable
private fun XoCell(
    mark: Mark,
    isWinningCell: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawProgress = remember(mark) { Animatable(0f) }
    LaunchedEffect(mark) {
        if (mark != Mark.EMPTY) {
            drawProgress.snapTo(0f)
            drawProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
        }
    }

    val shape = RoundedCornerShape(18.dp)
    val bgColor = when {
        isWinningCell -> GoldAccent.copy(alpha = 0.22f)
        else -> Color(0xFF1D274C)
    }
    val borderColor = when {
        isWinningCell -> GoldAccent
        mark == Mark.X -> MarkXColor.copy(alpha = 0.45f)
        mark == Mark.O -> MarkOColor.copy(alpha = 0.45f)
        else -> Color.White.copy(alpha = 0.1f)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.4.dp, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (mark != Mark.EMPTY) {
            Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                val p = drawProgress.value
                val strokeWidth = 10.dp.toPx()
                when (mark) {
                    Mark.X -> {
                        val firstStroke = (p * 2f).coerceIn(0f, 1f)
                        val secondStroke = ((p - 0.5f) * 2f).coerceIn(0f, 1f)
                        if (firstStroke > 0f) {
                            drawLine(
                                color = MarkXColor,
                                start = Offset(0f, 0f),
                                end = Offset(size.width * firstStroke, size.height * firstStroke),
                                strokeWidth = strokeWidth,
                                cap = StrokeCap.Round
                            )
                        }
                        if (secondStroke > 0f) {
                            drawLine(
                                color = MarkXColor,
                                start = Offset(size.width, 0f),
                                end = Offset(size.width * (1f - secondStroke), size.height * secondStroke),
                                strokeWidth = strokeWidth,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    Mark.O -> {
                        drawArc(
                            color = MarkOColor,
                            startAngle = -90f,
                            sweepAngle = 360f * p,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    Mark.EMPTY -> Unit
                }
            }
        }
    }
}

@Composable
private fun XoScoreBadge(
    label: String,
    score: Int,
    accent: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        color = if (isActive) accent.copy(alpha = 0.18f) else CardSurface,
        shape = shape,
        modifier = modifier.border(
            width = if (isActive) 1.6.dp else 1.dp,
            color = if (isActive) accent else Color.White.copy(alpha = 0.08f),
            shape = shape
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )
        }
    }
}
