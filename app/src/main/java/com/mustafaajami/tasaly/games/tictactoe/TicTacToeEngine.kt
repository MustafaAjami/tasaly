package com.mustafaajami.tasaly.games.tictactoe

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class Mark {
    EMPTY,
    X,
    O;

    fun opponent(): Mark = when (this) {
        X -> O
        O -> X
        EMPTY -> EMPTY
    }
}

enum class XoMode(val label: String) {
    VS_AI("ضد الذكاء"),
    TWO_PLAYERS("لاعبان")
}

enum class XoDifficulty(val label: String) {
    EASY("سهل"),
    MEDIUM("متوسط"),
    HARD("صعب")
}

data class XoWinLine(
    val winner: Mark,
    val indices: List<Int>
)

object TicTacToeEngine {

    private val winningCombos = listOf(
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        listOf(0, 4, 8),
        listOf(2, 4, 6)
    )

    fun emptyBoard(): List<Mark> = List(9) { Mark.EMPTY }

    fun findWinner(board: List<Mark>): XoWinLine? {
        for (combo in winningCombos) {
            val first = board[combo[0]]
            if (first != Mark.EMPTY &&
                board[combo[1]] == first &&
                board[combo[2]] == first
            ) {
                return XoWinLine(winner = first, indices = combo)
            }
        }
        return null
    }

    fun isDraw(board: List<Mark>): Boolean =
        findWinner(board) == null && board.none { it == Mark.EMPTY }

    fun chooseAiMove(
        board: List<Mark>,
        aiMark: Mark,
        difficulty: XoDifficulty
    ): Int {
        val emptyIndices = board.indices.filter { board[it] == Mark.EMPTY }
        if (emptyIndices.isEmpty()) return -1

        val mutable = board.toMutableList()

        // Always take an immediate winning move
        for (idx in emptyIndices) {
            mutable[idx] = aiMark
            val won = findWinner(mutable)?.winner == aiMark
            mutable[idx] = Mark.EMPTY
            if (won) return idx
        }

        // Easy mode plays mostly randomly
        if (difficulty == XoDifficulty.EASY && Random.nextFloat() < 0.65f) {
            return emptyIndices.random()
        }

        // Block immediate opponent win
        val human = aiMark.opponent()
        for (idx in emptyIndices) {
            mutable[idx] = human
            val humanWins = findWinner(mutable)?.winner == human
            mutable[idx] = Mark.EMPTY
            if (humanWins) return idx
        }

        if (difficulty == XoDifficulty.EASY) {
            return emptyIndices.random()
        }

        if (difficulty == XoDifficulty.MEDIUM && Random.nextFloat() < 0.35f) {
            return emptyIndices.random()
        }

        // Hard (or remaining Medium): optimal Minimax
        var bestScore = Int.MIN_VALUE
        var bestMoves = mutableListOf<Int>()
        for (idx in emptyIndices) {
            mutable[idx] = aiMark
            val score = minimax(mutable, depth = 0, isMaximizing = false, aiMark = aiMark)
            mutable[idx] = Mark.EMPTY
            if (score > bestScore) {
                bestScore = score
                bestMoves = mutableListOf(idx)
            } else if (score == bestScore) {
                bestMoves.add(idx)
            }
        }
        return bestMoves.random()
    }

    private fun minimax(
        board: MutableList<Mark>,
        depth: Int,
        isMaximizing: Boolean,
        aiMark: Mark
    ): Int {
        val win = findWinner(board)
        if (win != null) {
            return if (win.winner == aiMark) 10 - depth else depth - 10
        }
        if (board.none { it == Mark.EMPTY }) return 0

        val opp = aiMark.opponent()
        return if (isMaximizing) {
            var best = Int.MIN_VALUE
            for (i in board.indices) {
                if (board[i] == Mark.EMPTY) {
                    board[i] = aiMark
                    best = max(best, minimax(board, depth + 1, false, aiMark))
                    board[i] = Mark.EMPTY
                }
            }
            best
        } else {
            var best = Int.MAX_VALUE
            for (i in board.indices) {
                if (board[i] == Mark.EMPTY) {
                    board[i] = opp
                    best = min(best, minimax(board, depth + 1, true, aiMark))
                    board[i] = Mark.EMPTY
                }
            }
            best
        }
    }
}
