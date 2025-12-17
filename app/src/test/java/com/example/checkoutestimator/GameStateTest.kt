package com.example.checkoutestimator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class GameStateTest {

    @Test
    fun initialBoard_isCorrect() {
        val gameState = GameState()
        assertEquals(Player.WHITE, gameState.currentPlayer.value)
        assertEquals("Normal", gameState.status.value)
        // Check a few pieces
        assertEquals(Piece(Player.WHITE, PieceType.ROOK), gameState.board.value[7][0])
        assertEquals(Piece(Player.BLACK, PieceType.KNIGHT), gameState.board.value[0][1])
        assertEquals(Piece(Player.WHITE, PieceType.PAWN), gameState.board.value[6][4])
        assertNull(gameState.board.value[4][4])
    }

    @Test
    fun movePawn_updatesBoardAndPlayer() {
        val gameState = GameState()
        val from = Position(6, 4)
        val to = Position(4, 4)

        gameState.selectPiece(from.row, from.col)
        gameState.movePiece(from, to)

        assertNull(gameState.board.value[from.row][from.col])
        assertEquals(Piece(Player.WHITE, PieceType.PAWN), gameState.board.value[to.row][to.col])
        assertEquals(Player.BLACK, gameState.currentPlayer.value)
    }

    @Test
    fun moveOpponentPiece_isInvalid() {
        val gameState = GameState()
        val from = Position(1, 4) // Black Pawn
        val to = Position(3, 4)

        gameState.selectPiece(from.row, from.col)
        gameState.movePiece(from, to) // This move should not be allowed

        assertNotNull(gameState.board.value[from.row][from.col]) // Piece should still be there
        assertNull(gameState.board.value[to.row][to.col])       // Destination should be empty
        assertEquals(Player.WHITE, gameState.currentPlayer.value) // Player should not change
    }
    
    @Test
    fun puttingOwnKingInCheck_isInvalid() {
        val gameState = GameState()
        val board = getInitialBoard()
        // Manually create a check situation for white king
        board[4][4] = Piece(Player.WHITE, PieceType.KING)
        board[4][0] = Piece(Player.BLACK, PieceType.ROOK)
        board[7][4] = null // remove original king
        gameState.board.value = board

        // Try to move another piece, which would leave the king in check
        val from = Position(6, 0) // White pawn
        val to = Position(5, 0)
        gameState.selectPiece(from.row, from.col)
        gameState.movePiece(from, to)

        // The move should be reverted
        assertNotNull(gameState.board.value[from.row][from.col])
        assertNull(gameState.board.value[to.row][to.col])
        assertEquals(Player.WHITE, gameState.currentPlayer.value)
    }

    @Test
    fun foolsMate_isCheckmate() {
        val gameState = GameState()
        // f3
        gameState.movePiece(Position(6, 5), Position(5, 5))
        // e5
        gameState.movePiece(Position(1, 4), Position(3, 4))
        // g4
        gameState.movePiece(Position(6, 6), Position(4, 6))
        // Qh4#
        gameState.movePiece(Position(0, 3), Position(4, 7))

        assertEquals("Checkmate", gameState.status.value)
        assertEquals(Player.WHITE, gameState.currentPlayer.value)
    }
}