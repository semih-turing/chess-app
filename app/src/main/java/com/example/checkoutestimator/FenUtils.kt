package com.example.checkoutestimator

import android.util.Log

object FenUtils {

    fun fenToBoard(fen: String): Array<Array<Piece?>> {
        val board = Array(8) { Array<Piece?>(8) { null } }
        val parts = fen.split(" ")
        val placement = parts[0]
        var row = 0
        var col = 0

        for (char in placement) {
            when {
                char == '/' -> {
                    row++
                    col = 0
                }
                char.isDigit() -> {
                    col += char.toString().toInt()
                }
                else -> {
                    val player = if (char.isUpperCase()) Player.WHITE else Player.BLACK
                    val type = when (char.lowercaseChar()) {
                        'r' -> PieceType.ROOK
                        'n' -> PieceType.KNIGHT
                        'b' -> PieceType.BISHOP
                        'q' -> PieceType.QUEEN
                        'k' -> PieceType.KING
                        'p' -> PieceType.PAWN
                        else -> throw IllegalArgumentException("Invalid piece type in FEN string")
                    }
                    board[row][col] = Piece(player, type)
                    col++
                }
            }
        }
        return board
    }

    fun fenToGameState(fen: String): GameState {
        try {
            val gameState = GameState()
            val parts = fen.split(" ")

            gameState.board.value = fenToBoard(fen)
            gameState.currentPlayer.value = if (parts[1] == "w") Player.WHITE else Player.BLACK
            // Castling, en passant, halfmove, and fullmove are not implemented in this simplified version
            gameState.status.value = "Normal" // Assume normal status
            
            return gameState
        } catch (e: Exception) {
            Log.e("FenUtils", "Failed to parse FEN string: $fen", e)
            return GameState() // Return a default state to prevent crash
        }
    }
}