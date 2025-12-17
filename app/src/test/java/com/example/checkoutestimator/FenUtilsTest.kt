package com.example.checkoutestimator

import org.junit.Assert.*
import org.junit.Test

class FenUtilsTest {

    @Test
    fun fenToBoard_startingPosition() {
        val fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
        val board = FenUtils.fenToBoard(fen)
        assertEquals(Piece(Player.BLACK, PieceType.ROOK), board[0][0])
        assertEquals(Piece(Player.WHITE, PieceType.PAWN), board[6][3])
        assertNull(board[4][4])
    }

    @Test
    fun fenToBoard_afterE4() {
        val fen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1"
        val board = FenUtils.fenToBoard(fen)
         assertEquals(Piece(Player.WHITE, PieceType.PAWN), board[4][4]) // e4
         assertNull(board[6][4])
    }

    @Test
    fun fenToGameState_activePlayer() {
        val fenWhite = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
        val gameStateWhite = FenUtils.fenToGameState(fenWhite)
        assertEquals(Player.WHITE, gameStateWhite.currentPlayer.value)

        val fenBlack = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1"
        val gameStateBlack = FenUtils.fenToGameState(fenBlack)
        assertEquals(Player.BLACK, gameStateBlack.currentPlayer.value)
    }

    @Test
    fun fenToBoard_handlesEmptyRanks() {
        val fen = "rnbqkbnr/8/8/8/8/8/8/RNBQKBNR w - - 0 1" // Middle is all empty
        val board = FenUtils.fenToBoard(fen)
        assertNotNull(board[0][0]) // Black Rook
        assertNull(board[3][4])    // Middle square
        assertNotNull(board[7][7]) // White Rook
    }

    @Test
    fun fenToGameState_checkStatus() {
        // Position where white rook can move to check the black king
        val fen = "4k3/8/8/8/8/8/3R4/4K3 w - - 0 1"
        val gameState = FenUtils.fenToGameState(fen)

        // White Rook at d2 (row 6, col 3) moves to e2 (row 6, col 4)
        val from = Position(6, 3)
        val to = Position(6, 4)

        gameState.selectPiece(from.row, from.col)
        gameState.movePiece(from, to)

        assertEquals("Check", gameState.status.value)
    }
}
