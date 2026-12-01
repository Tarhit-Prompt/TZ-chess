package com.tzchess.app.engine

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: String, val baseValue: Int) {
    PAWN("", 100),
    KNIGHT("N", 320),
    BISHOP("B", 330),
    ROOK("R", 500),
    QUEEN("Q", 900),
    KING("K", 20000)
}

data class ChessPiece(
    val id: Int,
    val color: PieceColor,
    val type: PieceType
)

data class Square(val row: Int, val col: Int) {
    init {
        require(row in 0..7 && col in 0..7) { "Square out of bounds: ($row, $col)" }
    }

    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = (8 - row)
        return "$file$rank"
    }

    companion object {
        fun fromAlgebraic(notation: String): Square? {
            if (notation.length != 2) return null
            val col = notation[0] - 'a'
            val rank = notation[1] - '1'
            if (col !in 0..7 || rank !in 0..7) return null
            return Square(row = 7 - rank, col = col)
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val piece: ChessPiece,
    val captured: ChessPiece? = null,
    val promotion: PieceType? = null,
    val isCastlingKingside: Boolean = false,
    val isCastlingQueenside: Boolean = false,
    val isEnPassant: Boolean = false,
    val san: String = ""
)

data class CastlingRights(
    val whiteKingside: Boolean = true,
    val whiteQueenside: Boolean = true,
    val blackKingside: Boolean = true,
    val blackQueenside: Boolean = true
)

enum class GameStatus {
    IN_PROGRESS,
    CHECKMATE_WHITE,
    CHECKMATE_BLACK,
    STALEMATE,
    DRAW_INSUFFICIENT_MATERIAL,
    DRAW_FIFTY_MOVE
}

enum class GameMode {
    VS_AI,
    PASS_AND_PLAY
}

enum class AiDifficulty(val label: String, val depth: Int, val description: String) {
    CASUAL("Casual", 2, "Brisk tactical play suited for warmups"),
    CLUB("Club", 3, "Calculated positional and tactical responses"),
    MASTER("Master", 4, "Deep alpha-beta search with endgame precision")
}

data class GameState(
    val board: Array<Array<ChessPiece?>>,
    val turn: PieceColor = PieceColor.WHITE,
    val castling: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val moveHistory: List<ChessMove> = emptyList(),
    val lastMove: ChessMove? = null,
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val isInCheck: Boolean = false
) {
    fun copyBoard(): Array<Array<ChessPiece?>> =
        Array(8) { r -> Array(8) { c -> board[r][c] } }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as GameState
        return board.contentDeepEquals(other.board) &&
            turn == other.turn &&
            castling == other.castling &&
            enPassantTarget == other.enPassantTarget &&
            halfMoveClock == other.halfMoveClock &&
            fullMoveNumber == other.fullMoveNumber &&
            moveHistory == other.moveHistory &&
            status == other.status
    }

    override fun hashCode(): Int {
        var result = board.contentDeepHashCode()
        result = 31 * result + turn.hashCode()
        result = 31 * result + castling.hashCode()
        result = 31 * result + (enPassantTarget?.hashCode() ?: 0)
        result = 31 * result + halfMoveClock
        result = 31 * result + fullMoveNumber
        result = 31 * result + moveHistory.hashCode()
        result = 31 * result + status.hashCode()
        return result
    }
}
