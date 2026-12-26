package com.mustafaajami.tasaly

import com.mustafaajami.tasaly.games.connectfour.AiDifficulty
import com.mustafaajami.tasaly.games.connectfour.ConnectFourEngine
import com.mustafaajami.tasaly.games.connectfour.Disc
import com.mustafaajami.tasaly.games.flagsquiz.QuestionKind
import com.mustafaajami.tasaly.games.flagsquiz.QuizMode
import com.mustafaajami.tasaly.games.flagsquiz.QuizQuestionGenerator
import com.mustafaajami.tasaly.games.flagsquiz.WorldCountriesCatalog
import com.mustafaajami.tasaly.games.lettershooter.ArabicAlphabet
import com.mustafaajami.tasaly.games.tictactoe.Mark
import com.mustafaajami.tasaly.games.tictactoe.TicTacToeEngine
import com.mustafaajami.tasaly.games.tictactoe.XoDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MiniGamesLogicTest {

    @Test
    fun arabicAlphabet_hasAll28UniqueLetters() {
        assertEquals(28, ArabicAlphabet.letters.size)
        assertEquals(28, ArabicAlphabet.letters.map { it.glyph }.distinct().size)
    }

    @Test
    fun connectFour_detectsHorizontalAndDiagonalWins() {
        val board = ConnectFourEngine.emptyBoard()
        for (c in 1..4) {
            board[5][c] = Disc.RED
        }
        val win = ConnectFourEngine.findWinner(board)
        assertNotNull(win)
        assertEquals(Disc.RED, win?.winner)
        assertEquals(4, win?.cells?.size)

        val diagBoard = ConnectFourEngine.emptyBoard()
        for (i in 0..3) {
            diagBoard[5 - i][i] = Disc.YELLOW
        }
        val diagWin = ConnectFourEngine.findWinner(diagBoard)
        assertNotNull(diagWin)
        assertEquals(Disc.YELLOW, diagWin?.winner)
    }

    @Test
    fun connectFour_aiTakesImmediateWinAndBlocksOpponent() {
        // AI has 3 in a row at bottom and can win in col 3
        val winBoard = ConnectFourEngine.emptyBoard()
        winBoard[5][0] = Disc.YELLOW
        winBoard[5][1] = Disc.YELLOW
        winBoard[5][2] = Disc.YELLOW
        val chosenWin = ConnectFourEngine.chooseAiColumn(winBoard, Disc.YELLOW, AiDifficulty.HARD)
        assertEquals(3, chosenWin)

        // Human has 3 in a vertical column (col 4) and AI must block
        val blockBoard = ConnectFourEngine.emptyBoard()
        blockBoard[5][4] = Disc.RED
        blockBoard[4][4] = Disc.RED
        blockBoard[3][4] = Disc.RED
        val chosenBlock = ConnectFourEngine.chooseAiColumn(blockBoard, Disc.YELLOW, AiDifficulty.MEDIUM)
        assertEquals(4, chosenBlock)
    }

    @Test
    fun flagsQuiz_generatesValidUnambiguousQuestionsForAllModes() {
        for (mode in QuizMode.entries) {
            val questions = QuizQuestionGenerator.generateRound(mode, totalQuestions = 10)
            assertEquals(10, questions.size)
            for (q in questions) {
                assertEquals(4, q.options.size)
                assertEquals(4, q.options.map { it.id }.distinct().size)
                assertTrue(q.options.any { it.id == q.correctOptionId })
                if (q.kind == QuestionKind.LANGUAGE_TO_COUNTRY) {
                    val targetLang = q.country.languageAr
                    val matchingCountries = q.options.count { opt ->
                        WorldCountriesCatalog.countries.first { it.code == opt.id }.languageAr == targetLang
                    }
                    assertEquals(1, matchingCountries)
                }
            }
        }
    }

    @Test
    fun ticTacToe_detectsWinsDrawsAndOptimalAiMoves() {
        val diagWinBoard = listOf(
            Mark.X, Mark.O, Mark.EMPTY,
            Mark.O, Mark.X, Mark.EMPTY,
            Mark.EMPTY, Mark.EMPTY, Mark.X
        )
        val win = TicTacToeEngine.findWinner(diagWinBoard)
        assertNotNull(win)
        assertEquals(Mark.X, win?.winner)
        assertEquals(listOf(0, 4, 8), win?.indices)

        // AI (O) must take winning cell 2
        val aiWinBoard = listOf(
            Mark.O, Mark.O, Mark.EMPTY,
            Mark.X, Mark.X, Mark.EMPTY,
            Mark.EMPTY, Mark.EMPTY, Mark.EMPTY
        )
        assertEquals(2, TicTacToeEngine.chooseAiMove(aiWinBoard, Mark.O, XoDifficulty.HARD))

        // AI (O) must block human (X) at cell 6
        val blockBoard = listOf(
            Mark.X, Mark.O, Mark.EMPTY,
            Mark.X, Mark.EMPTY, Mark.EMPTY,
            Mark.EMPTY, Mark.EMPTY, Mark.EMPTY
        )
        assertEquals(6, TicTacToeEngine.chooseAiMove(blockBoard, Mark.O, XoDifficulty.HARD))
    }
}
