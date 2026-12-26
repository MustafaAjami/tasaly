package com.mustafaajami.tasaly.games.connectfour

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

const val CONNECT_ROWS = 6
const val CONNECT_COLS = 7

enum class Disc {
    EMPTY,
    RED,
    YELLOW;

    fun opponent(): Disc = when (this) {
        RED -> YELLOW
        YELLOW -> RED
        EMPTY -> EMPTY
    }
}

enum class ConnectFourMode(val label: String) {
    VS_AI("ضد الذكاء"),
    TWO_PLAYERS("لاعبان")
}

enum class AiDifficulty(val label: String, val depth: Int) {
    EASY("سهل", 1),
    MEDIUM("متوسط", 3),
    HARD("صعب", 5)
}

data class BoardCell(val row: Int, val col: Int)

data class MoveRecord(val row: Int, val col: Int, val disc: Disc)

data class WinResult(val winner: Disc, val cells: List<BoardCell>)

object ConnectFourEngine {

    private val columnSearchOrder = intArrayOf(3, 2, 4, 1, 5, 0, 6)

    fun emptyBoard(): Array<Array<Disc>> =
        Array(CONNECT_ROWS) { Array(CONNECT_COLS) { Disc.EMPTY } }

    fun cloneBoard(board: Array<Array<Disc>>): Array<Array<Disc>> =
        Array(CONNECT_ROWS) { r -> board[r].copyOf() }

    fun findLowestEmptyRow(board: Array<Array<Disc>>, col: Int): Int? {
        if (col !in 0 until CONNECT_COLS) return null
        for (r in CONNECT_ROWS - 1 downTo 0) {
            if (board[r][col] == Disc.EMPTY) return r
        }
        return null
    }

    fun validColumns(board: Array<Array<Disc>>): List<Int> =
        columnSearchOrder.filter { board[0][it] == Disc.EMPTY }

    fun isBoardFull(board: Array<Array<Disc>>): Boolean =
        (0 until CONNECT_COLS).all { board[0][it] != Disc.EMPTY }

    fun findWinner(board: Array<Array<Disc>>): WinResult? {
        val directions = arrayOf(
            intArrayOf(0, 1),  // Horizontal
            intArrayOf(1, 0),  // Vertical
            intArrayOf(1, 1),  // Diagonal down-right
            intArrayOf(1, -1)  // Diagonal down-left
        )
        for (r in 0 until CONNECT_ROWS) {
            for (c in 0 until CONNECT_COLS) {
                val disc = board[r][c]
                if (disc == Disc.EMPTY) continue
                for (dir in directions) {
                    val dr = dir[0]
                    val dc = dir[1]
                    val endR = r + 3 * dr
                    val endC = c + 3 * dc
                    if (endR !in 0 until CONNECT_ROWS || endC !in 0 until CONNECT_COLS) continue
                    if (board[r + dr][c + dc] == disc &&
                        board[r + 2 * dr][c + 2 * dc] == disc &&
                        board[endR][endC] == disc
                    ) {
                        return WinResult(
                            winner = disc,
                            cells = listOf(
                                BoardCell(r, c),
                                BoardCell(r + dr, c + dc),
                                BoardCell(r + 2 * dr, c + 2 * dc),
                                BoardCell(endR, endC)
                            )
                        )
                    }
                }
            }
        }
        return null
    }

    fun chooseAiColumn(
        board: Array<Array<Disc>>,
        aiDisc: Disc,
        difficulty: AiDifficulty
    ): Int {
        val valid = validColumns(board)
        if (valid.isEmpty()) return -1
        if (valid.size == 1) return valid.first()

        // Always take an immediate winning move
        for (col in valid) {
            val row = findLowestEmptyRow(board, col) ?: continue
            board[row][col] = aiDisc
            val won = findWinner(board)?.winner == aiDisc
            board[row][col] = Disc.EMPTY
            if (won) return col
        }

        // Easy mode occasionally plays playfully instead of blocking every threat
        val humanDisc = aiDisc.opponent()
        if (difficulty == AiDifficulty.EASY && Random.nextFloat() < 0.42f) {
            return valid.random()
        }

        // Block immediate opponent win
        for (col in valid) {
            val row = findLowestEmptyRow(board, col) ?: continue
            board[row][col] = humanDisc
            val humanWins = findWinner(board)?.winner == humanDisc
            board[row][col] = Disc.EMPTY
            if (humanWins) return col
        }

        if (difficulty == AiDifficulty.EASY) {
            return valid.random()
        }

        val working = cloneBoard(board)
        var bestCol = valid.first()
        var bestScore = Int.MIN_VALUE

        for (col in valid) {
            val row = findLowestEmptyRow(working, col) ?: continue
            working[row][col] = aiDisc
            val score = minimax(
                board = working,
                depth = difficulty.depth - 1,
                alpha = Int.MIN_VALUE / 2,
                beta = Int.MAX_VALUE / 2,
                maximizing = false,
                aiDisc = aiDisc
            )
            working[row][col] = Disc.EMPTY
            if (score > bestScore) {
                bestScore = score
                bestCol = col
            }
        }
        return bestCol
    }

    private fun minimax(
        board: Array<Array<Disc>>,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizing: Boolean,
        aiDisc: Disc
    ): Int {
        val win = findWinner(board)
        if (win != null) {
            return if (win.winner == aiDisc) 100_000 + depth else -100_000 - depth
        }
        val valid = validColumns(board)
        if (valid.isEmpty()) return 0
        if (depth == 0) return evaluateBoard(board, aiDisc)

        var a = alpha
        var b = beta

        return if (maximizing) {
            var value = Int.MIN_VALUE
            for (col in valid) {
                val row = findLowestEmptyRow(board, col) ?: continue
                board[row][col] = aiDisc
                value = max(value, minimax(board, depth - 1, a, b, false, aiDisc))
                board[row][col] = Disc.EMPTY
                a = max(a, value)
                if (a >= b) break
            }
            value
        } else {
            var value = Int.MAX_VALUE
            val opp = aiDisc.opponent()
            for (col in valid) {
                val row = findLowestEmptyRow(board, col) ?: continue
                board[row][col] = opp
                value = min(value, minimax(board, depth - 1, a, b, true, aiDisc))
                board[row][col] = Disc.EMPTY
                b = min(b, value)
                if (a >= b) break
            }
            value
        }
    }

    private fun evaluateBoard(board: Array<Array<Disc>>, aiDisc: Disc): Int {
        var score = 0
        val centerCol = CONNECT_COLS / 2
        var centerCount = 0
        for (r in 0 until CONNECT_ROWS) {
            if (board[r][centerCol] == aiDisc) centerCount++
        }
        score += centerCount * 4

        // Horizontal windows
        for (r in 0 until CONNECT_ROWS) {
            for (c in 0..CONNECT_COLS - 4) {
                score += scoreWindow(
                    board[r][c], board[r][c + 1], board[r][c + 2], board[r][c + 3],
                    aiDisc
                )
            }
        }
        // Vertical windows
        for (c in 0 until CONNECT_COLS) {
            for (r in 0..CONNECT_ROWS - 4) {
                score += scoreWindow(
                    board[r][c], board[r + 1][c], board[r + 2][c], board[r + 3][c],
                    aiDisc
                )
            }
        }
        // Positive diagonals
        for (r in 0..CONNECT_ROWS - 4) {
            for (c in 0..CONNECT_COLS - 4) {
                score += scoreWindow(
                    board[r][c], board[r + 1][c + 1], board[r + 2][c + 2], board[r + 3][c + 3],
                    aiDisc
                )
            }
        }
        // Negative diagonals
        for (r in 0..CONNECT_ROWS - 4) {
            for (c in 3 until CONNECT_COLS) {
                score += scoreWindow(
                    board[r][c], board[r + 1][c - 1], board[r + 2][c - 2], board[r + 3][c - 3],
                    aiDisc
                )
            }
        }
        return score
    }

    private fun scoreWindow(d1: Disc, d2: Disc, d3: Disc, d4: Disc, aiDisc: Disc): Int {
        val opp = aiDisc.opponent()
        var aiCount = 0
        var oppCount = 0
        var emptyCount = 0

        val arr = arrayOf(d1, d2, d3, d4)
        for (d in arr) {
            if (d == aiDisc) {
                aiCount++
            } else if (d == opp) {
                oppCount++
            } else {
                emptyCount++
            }
        }

        return when {
            aiCount == 4 -> 500
            aiCount == 3 && emptyCount == 1 -> 12
            aiCount == 2 && emptyCount == 2 -> 3
            oppCount == 3 && emptyCount == 1 -> -14
            oppCount == 2 && emptyCount == 2 -> -3
            else -> 0
        }
    }
}
