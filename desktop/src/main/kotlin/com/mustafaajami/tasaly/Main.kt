package com.mustafaajami.tasaly

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.mustafaajami.tasaly.games.connectfour.ConnectFourScreen
import com.mustafaajami.tasaly.games.flagsquiz.FlagsQuizScreen
import com.mustafaajami.tasaly.games.lettershooter.LetterShooterScreen
import com.mustafaajami.tasaly.games.tictactoe.TicTacToeScreen
import com.mustafaajami.tasaly.hub.HubScreen
import com.mustafaajami.tasaly.hub.MiniGameId
import com.mustafaajami.tasaly.ui.theme.TasalyTheme
import org.jetbrains.skia.Image

fun main() = application {
    var activeGame by remember { mutableStateOf<MiniGameId?>(null) }

    val windowIcon = remember {
        try {
            val bytes = Thread.currentThread().contextClassLoader
                .getResourceAsStream("icon.png")?.readBytes()
            if (bytes != null) BitmapPainter(Image.makeFromEncoded(bytes).toComposeImageBitmap()) else null
        } catch (_: Exception) {
            null
        }
    }

    val state = rememberWindowState(
        size = DpSize(480.dp, 840.dp),
        position = WindowPosition.Aligned(Alignment.Center)
    )

    Window(
        onCloseRequest = ::exitApplication,
        title = "تسالي — منصة الألعاب العربية الصغيرة",
        state = state,
        icon = windowIcon,
        onPreviewKeyEvent = { ev ->
            if (ev.type == KeyEventType.KeyDown && ev.key == Key.Escape && activeGame != null) {
                activeGame = null
                true
            } else {
                false
            }
        }
    ) {
        TasalyTheme {
            TasalyDesktopApp(
                activeGame = activeGame,
                onSelectGame = { activeGame = it }
            )
        }
    }
}

@Composable
private fun TasalyDesktopApp(
    activeGame: MiniGameId?,
    onSelectGame: (MiniGameId?) -> Unit
) {
    Crossfade(
        targetState = activeGame,
        animationSpec = tween(durationMillis = 220),
        label = "MiniGameTransition"
    ) { game ->
        when (game) {
            null -> HubScreen(
                onLaunchGame = { selected -> onSelectGame(selected) }
            )

            MiniGameId.LETTER_SHOOTER -> LetterShooterScreen(
                onBack = { onSelectGame(null) }
            )

            MiniGameId.CONNECT_FOUR -> ConnectFourScreen(
                onBack = { onSelectGame(null) }
            )

            MiniGameId.FLAGS_QUIZ -> FlagsQuizScreen(
                onBack = { onSelectGame(null) }
            )

            MiniGameId.TIC_TAC_TOE -> TicTacToeScreen(
                onBack = { onSelectGame(null) }
            )
        }
    }
}
