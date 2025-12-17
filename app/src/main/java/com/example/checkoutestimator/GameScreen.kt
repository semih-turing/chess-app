package com.example.checkoutestimator

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlin.math.roundToInt

@Composable
fun GameScreen(navController: NavController, gameState: GameState) {
    val selectedPieceName = remember { mutableStateOf("None") }
    val squareSize = ChessConstants.SQUARE_SIZE
    val squareSizePx = with(LocalDensity.current) { ChessConstants.SQUARE_SIZE.toPx() }

    var dragStartPosition by remember { mutableStateOf<Position?>(null) }
    var currentDragOffset by remember { mutableStateOf(Offset.Zero) }
    var draggedPiece by remember { mutableStateOf<Piece?>(null) }
    var initialTouchOffsetInSquare by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(onClick = { navController.popBackStack() }) {
            Text("Back to Menu")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = { offset ->
                            val col = (offset.x / squareSizePx).toInt().coerceIn(0, 7)
                            val row = (offset.y / squareSizePx).toInt().coerceIn(0, 7)
                            val piece = gameState.board.value[row][col]
                            if (piece != null) {
                                selectedPieceName.value = "${piece.player.name.replaceFirstChar { it.uppercase() }} ${piece.type.name}"
                            } else {
                                selectedPieceName.value = "Empty"
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { pressOffset ->
                            val col = (pressOffset.x / squareSizePx).toInt().coerceIn(0, 7)
                            val row = (pressOffset.y / squareSizePx).toInt().coerceIn(0, 7)
                            Log.d("GameScreen", "onDragStart: start=$row,$col")
                            val piece = gameState.board.value[row][col]
                            if (piece != null && piece.player == gameState.currentPlayer.value) {
                                dragStartPosition = Position(row, col)
                                draggedPiece = piece
                                initialTouchOffsetInSquare = Offset(pressOffset.x % squareSizePx, pressOffset.y % squareSizePx)
                                currentDragOffset = pressOffset
                            }
                        },
                        onDrag = { change, dragAmount ->
                            if (draggedPiece != null) {
                                change.consume()
                                currentDragOffset += dragAmount
                                Log.d("GameScreen", "onDrag: offset=$currentDragOffset")
                            }
                        },
                        onDragEnd = {
                            dragStartPosition?.let { start ->
                                val endCol = (currentDragOffset.x / squareSizePx).toInt().coerceIn(0, 7)
                                val endRow = (currentDragOffset.y / squareSizePx).toInt().coerceIn(0, 7)
                                Log.d("GameScreen", "onDragEnd: end=$endRow,$endCol")
                                gameState.selectPiece(start.row, start.col)
                                gameState.movePiece(start, Position(endRow, endCol))
                            }
                            dragStartPosition = null
                            draggedPiece = null
                        }
                    )
                }
        ) {
            Chessboard(gameState.board.value, squareSize, dragStartPosition)
            draggedPiece?.let { piece ->
                val startOffset = dragStartPosition?.let { Offset(it.col * squareSizePx, it.row * squareSizePx) } ?: Offset.Zero
                val dragRelativeToStart = currentDragOffset - (startOffset + initialTouchOffsetInSquare)
                val pieceX = startOffset.x + dragRelativeToStart.x
                val pieceY = startOffset.y + dragRelativeToStart.y

                Text(
                    text = getPieceSymbol(piece),
                    fontSize = 32.sp,
                    color = if (piece.player == Player.WHITE) Color.Black else Color.DarkGray,
                    modifier = Modifier.offset { IntOffset(pieceX.roundToInt(), pieceY.roundToInt()) }
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Status: ${gameState.status.value}")
        Text("Selected: ${selectedPieceName.value}")
    }
}

@Composable
fun Chessboard(board: Array<Array<Piece?>>, squareSize: androidx.compose.ui.unit.Dp, draggedPiecePosition: Position?) {
    Column {
        (0..7).forEach { row ->
            Row {
                (0..7).forEach { col ->
                    val piece = board[row][col]
                    val isDragged = draggedPiecePosition?.let { it.row == row && it.col == col } == true
                    val backgroundColor = if ((row + col) % 2 == 0) Color.White else Color.LightGray
                    Box(
                        modifier = Modifier
                            .size(squareSize)
                            .background(backgroundColor)
                            .semantics {
                                if (piece != null) {
                                    contentDescription = "${piece.player.name.replaceFirstChar { it.uppercase() }} ${piece.type.name} at ($row,$col)"
                                } else {
                                    contentDescription = "Empty square at ($row,$col)"
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (piece != null) {
                            Text(
                                text = getPieceSymbol(piece),
                                fontSize = 32.sp,
                                color = if (piece.player == Player.WHITE) Color.Black else Color.DarkGray,
                                modifier = Modifier.alpha(if (isDragged) 0f else 1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getPieceSymbol(piece: Piece): String {
    return when (piece.type) {
        PieceType.KING -> if (piece.player == Player.WHITE) "♔" else "♚"
        PieceType.QUEEN -> if (piece.player == Player.WHITE) "♕" else "♛"
        PieceType.ROOK -> if (piece.player == Player.WHITE) "♖" else "♜"
        PieceType.BISHOP -> if (piece.player == Player.WHITE) "♗" else "♝"
        PieceType.KNIGHT -> if (piece.player == Player.WHITE) "♘" else "♞"
        PieceType.PAWN -> if (piece.player == Player.WHITE) "♙" else "♟"
    }
}