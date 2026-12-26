package com.mustafaajami.tasaly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mustafaajami.tasaly.games.connectfour.ConnectFourScreen
import com.mustafaajami.tasaly.games.flagsquiz.FlagsQuizScreen
import com.mustafaajami.tasaly.games.lettershooter.LetterShooterScreen
import com.mustafaajami.tasaly.games.tictactoe.TicTacToeScreen
import com.mustafaajami.tasaly.hub.HubScreen
import com.mustafaajami.tasaly.hub.MiniGameId
import com.mustafaajami.tasaly.ui.theme.TasalyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            TasalyTheme {
                TasalyPlatformApp()
            }
        }
    }
}

@Composable
private fun TasalyPlatformApp() {
    var activeGame by rememberSaveable { mutableStateOf<MiniGameId?>(null) }

    BackHandler(enabled = activeGame != null) {
        activeGame = null
    }

    Crossfade(
        targetState = activeGame,
        animationSpec = tween(durationMillis = 220),
        label = "MiniGameTransition"
    ) { game ->
        when (game) {
            null -> HubScreen(
                onLaunchGame = { selected -> activeGame = selected }
            )

            MiniGameId.LETTER_SHOOTER -> LetterShooterScreen(
                onBack = { activeGame = null }
            )

            MiniGameId.CONNECT_FOUR -> ConnectFourScreen(
                onBack = { activeGame = null }
            )

            MiniGameId.FLAGS_QUIZ -> FlagsQuizScreen(
                onBack = { activeGame = null }
            )

            MiniGameId.TIC_TAC_TOE -> TicTacToeScreen(
                onBack = { activeGame = null }
            )
        }
    }
}
