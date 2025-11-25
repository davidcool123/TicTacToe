package com.example.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TicTacToeApp()
        }
    }
}

@Composable
fun TicTacToeApp() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            TicTacToeGame()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TicTacToeAppPreview() {
    TicTacToeApp()
}

data class TicTacToeState(
    val board: List<Char> = List(9) { ' ' },
    val isHumanTurn: Boolean = true,
    val winner: Char? = null,
    val isDraw: Boolean = false
)

@Composable
fun TicTacToeGame() {
    var state by remember { mutableStateOf(TicTacToeState()) }

    val statusText = when {
        state.winner == 'X' -> "You win! 🎉"
        state.winner == 'O' -> "Computer wins! 🤖"
        state.isDraw        -> "It's a draw. 😐"
        state.isHumanTurn   -> "Your turn (X)."
        else                -> "Computer's turn (O)…"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101020)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tic Tac Toe",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = statusText,
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Board(
                board = state.board,
                enabled = state.winner == null && !state.isDraw && state.isHumanTurn,
                onCellClick = { index ->
                    state = handleHumanMove(state, index)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = {
                state = TicTacToeState()
            }) {
                Text(text = "Restart")
            }
        }
    }
}

@Composable
fun Board(
    board: List<Char>,
    enabled: Boolean,
    onCellClick: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (row in 0 until 3) {
            Row {
                for (col in 0 until 3) {
                    val index = row * 3 + col
                    BoardCell(
                        symbol = board[index],
                        enabled = enabled && board[index] == ' ',
                        onClick = { onCellClick(index) }
                    )
                }
            }
        }
    }
}

@Composable
fun BoardCell(
    symbol: Char,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .border(width = 2.dp, color = Color.White)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (symbol == ' ') "" else symbol.toString(),
            color = Color.White,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// --- Game Logic ---

private val winningLines = listOf(
    listOf(0, 1, 2),
    listOf(3, 4, 5),
    listOf(6, 7, 8),
    listOf(0, 3, 6),
    listOf(1, 4, 7),
    listOf(2, 5, 8),
    listOf(0, 4, 8),
    listOf(2, 4, 6)
)

/**
 * Handles a human (X) click on cell [index] and returns the updated state,
 * including the computer's move (O) if the game continues.
 */
fun handleHumanMove(oldState: TicTacToeState, index: Int): TicTacToeState {
    // 1. If game is over, return current state.
    if (oldState.winner != null || oldState.isDraw) return oldState

    // 2. If not human's turn, ignore tap.
    if (!oldState.isHumanTurn) return oldState

    // 3. If cell already used, ignore.
    if (oldState.board[index] != ' ') return oldState

    // 4. Copy board and place 'X'
    val newBoard = oldState.board.toMutableList()
    newBoard[index] = 'X'

    // 5. Check if human wins.
    val humanWin = checkWinner(newBoard)
    if (humanWin == 'X') {
        return oldState.copy(
            board = newBoard,
            winner = 'X',
            isHumanTurn = false,
            isDraw = false
        )
    }

    // 6. Check for draw after human move.
    if (isBoardFull(newBoard)) {
        return oldState.copy(
            board = newBoard,
            winner = null,
            isHumanTurn = false,
            isDraw = true
        )
    }

    // 7. Computer moves.
    val aiMove = bestMove(newBoard, aiChar = 'O', humanChar = 'X')
    if (aiMove != null) {
        newBoard[aiMove] = 'O'
    }

    // 8. Check if computer wins.
    val computerWin = checkWinner(newBoard)
    if (computerWin == 'O') {
        return oldState.copy(
            board = newBoard,
            winner = 'O',
            isHumanTurn = false,
            isDraw = false
        )
    }

    // 9. Check for draw after computer move.
    if (isBoardFull(newBoard)) {
        return oldState.copy(
            board = newBoard,
            winner = null,
            isHumanTurn = false,
            isDraw = true
        )
    }

    // 10. If still playing, go back to human turn.
    return oldState.copy(
        board = newBoard,
        winner = null,
        isDraw = false,
        isHumanTurn = true
    )
}

/**
 * Checks if there is a winner on the board.
 */
fun checkWinner(board: List<Char>): Char? {
    for (line in winningLines) {
        val (a, b, c) = line
        if (
            board[a] != ' ' &&
            board[a] == board[b] &&
            board[a] == board[c]
        ) {
            return board[a] // 'X' or 'O'
        }
    }
    return null
}

/**
 * Returns true if there are no empty cells left on the board.
 */
fun isBoardFull(board: List<Char>): Boolean {
    return !board.contains(' ')
}

/**
 * Very simple AI:
 * 1. If it can win this move, do it.
 * 2. Else, if it can block human's win, do it.
 * 3. Else, take center if free.
 * 4. Else, take a random corner if available.
 * 5. Else, take any random empty cell.
 */
fun bestMove(board: List<Char>, aiChar: Char, humanChar: Char): Int? {
    // 1. Try to win.
    val winMove = findWinningMove(board, aiChar)
    if (winMove != null) return winMove

    // 2. Try to block.
    val blockMove = findWinningMove(board, humanChar)
    if (blockMove != null) return blockMove

    // 3. Center
    if (board[4] == ' ') return 4

    // 4. Corners
    val corners = listOf(0, 2, 6, 8).filter { board[it] == ' ' }
    if (corners.isNotEmpty()) return corners.random()

    // 5. Any random empty cell.
    val empties = board.withIndex().filter { it.value == ' ' }.map { it.index }
    if (empties.isNotEmpty()) return empties.random()

    // 6. Board full; no move.
    return null
}

/**
 * Finds a move that would let [player] win immediately, if any.
 */
fun findWinningMove(board: List<Char>, player: Char): Int? {
    for (line in winningLines) {
        val cells = line.map { board[it] }
        val playerCount = cells.count { it == player }
        val emptyCount = cells.count { it == ' ' }
        if (playerCount == 2 && emptyCount == 1) {
            val emptyIndex = line[cells.indexOf(' ')]
            return emptyIndex
        }
    }
    return null
}