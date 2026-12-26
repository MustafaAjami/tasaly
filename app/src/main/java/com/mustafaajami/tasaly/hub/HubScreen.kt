package com.mustafaajami.tasaly.hub

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mustafaajami.tasaly.ui.theme.ElectricCyan
import com.mustafaajami.tasaly.ui.theme.GoldAccent
import com.mustafaajami.tasaly.ui.theme.MidnightBg
import com.mustafaajami.tasaly.ui.theme.TasalyTheme
import com.mustafaajami.tasaly.ui.theme.VibrantPurple

@Composable
fun HubScreen(
    games: List<MiniGameDescriptor> = MiniGamesCatalog.games,
    onLaunchGame: (MiniGameId) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0E1630),
                        MidnightBg,
                        Color(0xFF080C18)
                    )
                )
            )
    ) {
        // Subtle decorative background glow orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VibrantPurple.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.15f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.78f),
                    radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.88f, size.height * 0.78f)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                PlatformHeader()
            }

            item {
                Text(
                    text = "اختر لعبتك للبدء",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            items(games, key = { it.id }) { game ->
                MiniGameLauncherCard(
                    game = game,
                    onClick = { onLaunchGame(game.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun PlatformHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(VibrantPurple, ElectricCyan)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "تسالي",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    text = "منصة الألعاب الصغيرة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }
        }

        Surface(
            color = Color(0xFF1E294A),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.border(
                width = 1.dp,
                color = ElectricCyan.copy(alpha = 0.3f),
                shape = RoundedCornerShape(14.dp)
            )
        ) {
            Text(
                text = "3 ألعاب",
                style = MaterialTheme.typography.labelLarge,
                color = ElectricCyan,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun MiniGameLauncherCard(
    game: MiniGameDescriptor,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        game.gradientStart.copy(alpha = 0.92f),
                        game.gradientEnd.copy(alpha = 0.88f)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                color = Color.White.copy(alpha = 0.22f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniGameAppIcon(
                gameId = game.id,
                modifier = Modifier.size(74.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = Color.Black.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = game.badge,
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.95f),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = game.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f),
                    lineHeight = 19.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "افتح ${game.title}",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniGameAppIcon(
    gameId: MiniGameId,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0F172A).copy(alpha = 0.35f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.3f),
                shape = RoundedCornerShape(20.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        when (gameId) {
            MiniGameId.LETTER_SHOOTER -> {
                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val c = center
                    val r = size.minDimension * 0.45f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.28f),
                        radius = r,
                        center = c,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                    drawLine(
                        color = GoldAccent,
                        start = Offset(c.x, 0f),
                        end = Offset(c.x, size.height * 0.14f),
                        strokeWidth = 2.5.dp.toPx()
                    )
                    drawLine(
                        color = GoldAccent,
                        start = Offset(c.x, size.height * 0.86f),
                        end = Offset(c.x, size.height),
                        strokeWidth = 2.5.dp.toPx()
                    )
                    drawLine(
                        color = GoldAccent,
                        start = Offset(0f, c.y),
                        end = Offset(size.width * 0.14f, c.y),
                        strokeWidth = 2.5.dp.toPx()
                    )
                    drawLine(
                        color = GoldAccent,
                        start = Offset(size.width * 0.86f, c.y),
                        end = Offset(size.width, c.y),
                        strokeWidth = 2.5.dp.toPx()
                    )
                }
                Text(
                    text = "أ",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            MiniGameId.CONNECT_FOUR -> {
                Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    val cols = 3
                    val rows = 3
                    val stepX = size.width / cols
                    val stepY = size.height / rows
                    val radius = minOf(stepX, stepY) * 0.34f
                    val pattern = listOf(
                        listOf(Color(0xFFEF4444), Color.White.copy(alpha = 0.25f), Color(0xFFFACC15)),
                        listOf(Color(0xFFFACC15), Color(0xFFEF4444), Color(0xFFFACC15)),
                        listOf(Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFFEF4444))
                    )
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val center = Offset(
                                x = stepX * (c + 0.5f),
                                y = stepY * (r + 0.5f)
                            )
                            drawCircle(
                                color = pattern[r][c],
                                radius = radius,
                                center = center
                            )
                        }
                    }
                }
            }

            MiniGameId.FLAGS_QUIZ -> {
                Text(
                    text = "🌍",
                    fontSize = 36.sp
                )
            }
        }
    }
}

@Preview(name = "Tasaly Hub")
@Composable
private fun HubScreenPreview() {
    TasalyTheme {
        HubScreen(onLaunchGame = {})
    }
}
