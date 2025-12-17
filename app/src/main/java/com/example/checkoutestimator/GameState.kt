package com.example.checkoutestimator

import androidx.compose.runtime.mutableStateOf

data class Position(val row: Int, val col: Int)

class GameState {
    val board = mutableStateOf(getInitialBoard())
    val currentPlayer = mutableStateOf(Player.WHITE)
    val selectedPiece = mutableStateOf<Position?>(null)
    val status = mutableStateOf("Normal")

    fun reset() {
        board.value = getInitialBoard()
        currentPlayer.value = Player.WHITE
        selectedPiece.value = null
        status.value = "Normal"
    }

    fun selectPiece(row: Int, col: Int) {
        val piece = board.value[row][col]
        if (piece != null && piece.player == currentPlayer.value) {
            selectedPiece.value = Position(row, col)
        }
    }

    fun movePiece(from: Position, to: Position) {
        if (!isValidMove(from, to)) {
            selectedPiece.value = null
            return
        }

        val piece = board.value[from.row][from.col]!!
        val capturedPiece = board.value[to.row][to.col]
        board.value[to.row][to.col] = piece
        board.value[from.row][from.col] = null

        if (isCheck(currentPlayer.value)) {
            // Revert the move if it puts the current player in check
            board.value[from.row][from.col] = piece
            board.value[to.row][to.col] = capturedPiece
            selectedPiece.value = null
            return
        }
        
        // Pawn promotion must happen before the player is switched
        if (piece.type == PieceType.PAWN) {
            val promotionRank = if (piece.player == Player.WHITE) 0 else 7
            if (to.row == promotionRank) {
                board.value[to.row][to.col] = piece.copy(type = PieceType.QUEEN)
            }
        }
        
        val nextPlayer = if (currentPlayer.value == Player.WHITE) Player.BLACK else Player.WHITE
        currentPlayer.value = nextPlayer

        if (isCheck(nextPlayer)) {
            if (isCheckmate(nextPlayer)) {
                status.value = "Checkmate"
            } else {
                status.value = "Check"
            }
        } else {
            status.value = "Normal"
        }
        selectedPiece.value = null
    }

    private fun isValidMove(from: Position, to: Position): Boolean {
        if (from.row !in 0..7 || from.col !in 0..7 || to.row !in 0..7 || to.col !in 0..7) {
            return false
        }

        val piece = board.value[from.row][from.col] ?: return false
        if (piece.player != currentPlayer.value) {
            return false
        }

        val destinationPiece = board.value[to.row][to.col]
        if (destinationPiece != null && destinationPiece.player == currentPlayer.value) {
            return false
        }

        return when (piece.type) {
            PieceType.PAWN -> isValidPawnMove(from, to, piece.player)
            PieceType.ROOK -> isValidRookMove(from, to)
            PieceType.KNIGHT -> isValidKnightMove(from, to)
            PieceType.BISHOP -> isValidBishopMove(from, to)
            PieceType.QUEEN -> isValidQueenMove(from, to)
            PieceType.KING -> isValidKingMove(from, to)
        }
    }

    private fun isValidPawnMove(from: Position, to: Position, player: Player): Boolean {
        val direction = if (player == Player.WHITE) -1 else 1
        val startRow = if (player == Player.WHITE) 6 else 1
        val destinationPiece = board.value[to.row][to.col]

        // Move forward
        if (from.col == to.col && destinationPiece == null) {
            if (from.row + direction == to.row) {
                return true
            }
            if (from.row == startRow && from.row + 2 * direction == to.row) {
                return board.value[from.row + direction][from.col] == null
            }
        }

        // Capture
        if (Math.abs(from.col - to.col) == 1 && from.row + direction == to.row && destinationPiece != null) {
            return true
        }

        return false
    }

    private fun isValidRookMove(from: Position, to: Position): Boolean {
        if (from.row != to.row && from.col != to.col) {
            return false
        }
        return isPathClear(from, to)
    }

    private fun isValidKnightMove(from: Position, to: Position): Boolean {
        val rowDiff = Math.abs(from.row - to.row)
        val colDiff = Math.abs(from.col - to.col)
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2)
    }

    private fun isValidBishopMove(from: Position, to: Position): Boolean {
        if (Math.abs(from.row - to.row) != Math.abs(from.col - to.col)) {
            return false
        }
        return isPathClear(from, to)
    }

    private fun isValidQueenMove(from: Position, to: Position): Boolean {
        return isValidRookMove(from, to) || isValidBishopMove(from, to)
    }

    private fun isValidKingMove(from: Position, to: Position): Boolean {
        val rowDiff = Math.abs(from.row - to.row)
        val colDiff = Math.abs(from.col - to.col)
        return rowDiff <= 1 && colDiff <= 1
    }

    private fun isPathClear(from: Position, to: Position): Boolean {
        val rowStep = (to.row - from.row).coerceIn(-1, 1)
        val colStep = (to.col - from.col).coerceIn(-1, 1)
        var currentRow = from.row + rowStep
        var currentCol = from.col + colStep
        while (currentRow != to.row || currentCol != to.col) {
            if (board.value[currentRow][currentCol] != null) {
                return false
            }
            currentRow += rowStep
            currentCol += colStep
        }
        return true
    }
    
    private fun isCheck(player: Player): Boolean {
        val kingPosition = findKing(player) ?: return false
        val opponentPlayer = if (player == Player.WHITE) Player.BLACK else Player.WHITE
        
        val tempGameState = GameState()
        tempGameState.board.value = this.board.value
        tempGameState.currentPlayer.value = opponentPlayer

        for (row in 0..7) {
            for (col in 0..7) {
                val piece = board.value[row][col]
                if (piece != null && piece.player == opponentPlayer) {
                    if (tempGameState.isValidMove(Position(row, col), kingPosition)) {
                        return true
                    }
                }
            }
        }
        return false
    }

    private fun isCheckmate(player: Player): Boolean {
        if (!isCheck(player)) {
            return false
        }
        // Iterate through all pieces of the current player
        for (row in 0..7) {
            for (col in 0..7) {
                val piece = board.value[row][col]
                if (piece != null && piece.player == player) {
                    // Iterate through all possible moves for the piece
                    for (toRow in 0..7) {
                        for (toCol in 0..7) {
                            val from = Position(row, col)
                            val to = Position(toRow, toCol)

                            val tempGameState = GameState()
                            tempGameState.board.value = board.value.map { it.clone() }.toTypedArray()
                            tempGameState.currentPlayer.value = player
                            
                            if(tempGameState.isValidMove(from, to)) {
                                val capturedPiece = tempGameState.board.value[to.row][to.col]
                                tempGameState.board.value[to.row][to.col] = tempGameState.board.value[from.row][from.col]
                                tempGameState.board.value[from.row][from.col] = null

                                if (!tempGameState.isCheck(player)) {
                                    return false // Found a legal move to escape check
                                }
                            }
                        }
                    }
                }
            }
        }
        return true // No legal moves found
    }
    
    private fun findKing(player: Player): Position? {
        for (row in 0..7) {
            for (col in 0..7) {
                val piece = board.value[row][col]
                if (piece != null && piece.player == player && piece.type == PieceType.KING) {
                    return Position(row, col)
                }
            }
        }
        return null
    }
}