package com.example.checkoutestimator

enum class Player {
    WHITE, BLACK
}

data class Piece(val player: Player, val type: PieceType)

enum class PieceType {
    KING, QUEEN, ROOK, BISHOP, KNIGHT, PAWN
}

fun getInitialBoard(): Array<Array<Piece?>> {
    return arrayOf(
        arrayOf(Piece(Player.BLACK, PieceType.ROOK), Piece(Player.BLACK, PieceType.KNIGHT), Piece(Player.BLACK, PieceType.BISHOP), Piece(Player.BLACK, PieceType.QUEEN), Piece(Player.BLACK, PieceType.KING), Piece(Player.BLACK, PieceType.BISHOP), Piece(Player.BLACK, PieceType.KNIGHT), Piece(Player.BLACK, PieceType.ROOK)),
        Array(8) { Piece(Player.BLACK, PieceType.PAWN) },
        Array(8) { null },
        Array(8) { null },
        Array(8) { null },
        Array(8) { null },
        Array(8) { Piece(Player.WHITE, PieceType.PAWN) },
        arrayOf(Piece(Player.WHITE, PieceType.ROOK), Piece(Player.WHITE, PieceType.KNIGHT), Piece(Player.WHITE, PieceType.BISHOP), Piece(Player.WHITE, PieceType.QUEEN), Piece(Player.WHITE, PieceType.KING), Piece(Player.WHITE, PieceType.BISHOP), Piece(Player.WHITE, PieceType.KNIGHT), Piece(Player.WHITE, PieceType.ROOK))
    )
}
