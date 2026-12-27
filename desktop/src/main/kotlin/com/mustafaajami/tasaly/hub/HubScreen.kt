package com.mustafaajami.tasaly.hub

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mustafaajami.tasaly.ui.theme.ElectricCyan
import com.mustafaajami.tasaly.ui.theme.GoldAccent
import com.mustafaajami.tasaly.ui.theme.MidnightBg
import com.mustafaajami.tasaly.ui.theme.VibrantPurple
import org.jetbrains.skia.Image as SkiaImage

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

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                PlatformHeader(gamesCount = games.size)
            }

            item(span = { GridItemSpan(2) }) {
                Text(
                    text = "اختر لعبتك للبدء",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            items(games, key = { it.id }) { game ->
                MiniGameGridButton(
                    game = game,
                    onClick = { onLaunchGame(game.id) }
                )
            }
        }
    }
}

@Composable
private fun PlatformHeader(gamesCount: Int) {
    val iconBitmap = remember {
        try {
            val bytes = Thread.currentThread().contextClassLoader
                .getResourceAsStream("icon.png")?.readBytes()
            if (bytes != null) SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap() else null
        } catch (_: Exception) {
            null
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E294A))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = "أيقونة تسالي",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(text = "🎮", fontSize = 26.sp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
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
                text = "$gamesCount ألعاب",
                style = MaterialTheme.typography.labelLarge,
                color = ElectricCyan,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun MiniGameGridButton(
    game: MiniGameDescriptor,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        game.gradientStart.copy(alpha = 0.94f),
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
            .padding(horizontal = 12.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            MiniGameAppIcon(
                gameId = game.id,
                modifier = Modifier.size(54.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = game.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = game.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.86f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = Color.Black.copy(alpha = 0.22f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = game.badge,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.95f),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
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
            .clip(RoundedCornerShape(15.dp))
            .background(Color(0xFF0F172A).copy(alpha = 0.34f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = RoundedCornerShape(15.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        when (gameId) {
            MiniGameId.LETTER_SHOOTER -> {
                Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                    val c = center
                    val r = size.minDimension * 0.45f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.28f),
                        radius = r,
                        center = c,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawLine(GoldAccent, Offset(c.x, 0f), Offset(c.x, size.height * 0.14f), 2.dp.toPx())
                    drawLine(GoldAccent, Offset(c.x, size.height * 0.86f), Offset(c.x, size.height), 2.dp.toPx())
                    drawLine(GoldAccent, Offset(0f, c.y), Offset(size.width * 0.14f, c.y), 2.dp.toPx())
                    drawLine(GoldAccent, Offset(size.width * 0.86f, c.y), Offset(size.width, c.y), 2.dp.toPx())
                }
                Text(
                    text = "أ",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            MiniGameId.CONNECT_FOUR -> {
                Canvas(modifier = Modifier.fillMaxSize().padding(9.dp)) {
                    val stepX = size.width / 3
                    val stepY = size.height / 3
                    val radius = minOf(stepX, stepY) * 0.34f
                    val pattern = listOf(
                        listOf(Color(0xFFEF4444), Color.White.copy(alpha = 0.25f), Color(0xFFFACC15)),
                        listOf(Color(0xFFFACC15), Color(0xFFEF4444), Color(0xFFFACC15)),
                        listOf(Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFFEF4444))
                    )
                    for (r in 0 until 3) {
                        for (c in 0 until 3) {
                            drawCircle(
                                color = pattern[r][c],
                                radius = radius,
                                center = Offset(stepX * (c + 0.5f), stepY * (r + 0.5f))
                            )
                        }
                    }
                }
            }

            MiniGameId.FLAGS_QUIZ -> {
                Text(text = "🌍", fontSize = 26.sp)
            }

            MiniGameId.TIC_TAC_TOE -> {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    val stroke = 3.dp.toPx()
                    val halfW = size.width * 0.42f
                    val halfH = size.height * 0.42f
                    drawLine(Color.White.copy(alpha = 0.22f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 1.5.dp.toPx())
                    drawLine(Color.White.copy(alpha = 0.22f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1.5.dp.toPx())
                    val xPad = 2.dp.toPx()
                    drawLine(ElectricCyan, Offset(xPad, xPad), Offset(halfW - xPad, halfH - xPad), stroke, cap = StrokeCap.Round)
                    drawLine(ElectricCyan, Offset(halfW - xPad, xPad), Offset(xPad, halfH - xPad), stroke, cap = StrokeCap.Round)
                    drawCircle(GoldAccent, size.minDimension * 0.17f, Offset(size.width * 0.76f, size.height * 0.76f), style = Stroke(width = stroke))
                }
            }
        }
    }
}
