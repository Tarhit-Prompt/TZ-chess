package com.tzchess.app.engine

import kotlin.math.abs

object ChessEngine {

    private var nextPieceId = 1

    fun createInitialState(): GameState {
        nextPieceId = 1
        val board = Array(8) { arrayOfNulls<ChessPiece>(8) }
        val backRank = listOf(
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        )

        for (col in 0..7) {
            board[0][col] = ChessPiece(nextPieceId++, PieceColor.BLACK, backRank[col])
            board[1][col] = ChessPiece(nextPieceId++, PieceColor.BLACK, PieceType.PAWN)
            board[6][col] = ChessPiece(nextPieceId++, PieceColor.WHITE, PieceType.PAWN)
            board[7][col] = ChessPiece(nextPieceId++, PieceColor.WHITE, backRank[col])
        }

        return GameState(
            board = board,
            turn = PieceColor.WHITE,
            castling = CastlingRights(),
            enPassantTarget = null,
            halfMoveClock = 0,
            fullMoveNumber = 1,
            moveHistory = emptyList(),
            lastMove = null,
            status = GameStatus.IN_PROGRESS,
            isInCheck = false
        )
    }

    fun findKing(board: Array<Array<ChessPiece?>>, color: PieceColor): Square? {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == color && p.type == PieceType.KING) {
                    return Square(r, c)
                }
            }
        }
        return null
    }

    fun isSquareAttacked(
        board: Array<Array<ChessPiece?>>,
        target: Square,
        byColor: PieceColor
    ): Boolean {
        // Pawn attacks
        val pawnDir = if (byColor == PieceColor.WHITE) 1 else -1
        val pawnRow = target.row + pawnDir
        if (pawnRow in 0..7) {
            for (dc in listOf(-1, 1)) {
                val c = target.col + dc
                if (c in 0..7) {
                    val p = board[pawnRow][c]
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) {
                        return true
                    }
                }
            }
        }

        // Knight attacks
        val knightOffsets = listOf(
            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
            1 to -2, 1 to 2, 2 to -1, 2 to 1
        )
        for ((dr, dc) in knightOffsets) {
            val r = target.row + dr
            val c = target.col + dc
            if (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) {
                    return true
                }
            }
        }

        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = target.row + dr
                val c = target.col + dc
                if (r in 0..7 && c in 0..7) {
                    val p = board[r][c]
                    if (p != null && p.color == byColor && p.type == PieceType.KING) {
                        return true
                    }
                }
            }
        }

        // Orthogonal rays: Rook / Queen
        val orthoDirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in orthoDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        // Diagonal rays: Bishop / Queen
        val diagDirs = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        for ((dr, dc) in diagDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        return false
    }

    fun isInCheck(board: Array<Array<ChessPiece?>>, color: PieceColor): Boolean {
        val kingSq = findKing(board, color) ?: return false
        return isSquareAttacked(board, kingSq, color.opposite())
    }

    fun generatePseudoLegalMoves(state: GameState, from: Square): List<ChessMove> {
        val piece = state.board[from.row][from.col] ?: return emptyList()
        if (piece.color != state.turn) return emptyList()

        val moves = mutableListOf<ChessMove>()
        val color = piece.color
        val opponent = color.opposite()

        when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (color == PieceColor.WHITE) -1 else 1
                val startRow = if (color == PieceColor.WHITE) 6 else 1
                val promoRow = if (color == PieceColor.WHITE) 0 else 7

                val oneStepRow = from.row + dir
                if (oneStepRow in 0..7 && state.board[oneStepRow][from.col] == null) {
                    addPawnMoves(moves, from, Square(oneStepRow, from.col), piece, null, promoRow)
                    val twoStepRow = from.row + 2 * dir
                    if (from.row == startRow && state.board[twoStepRow][from.col] == null) {
                        moves.add(ChessMove(from, Square(twoStepRow, from.col), piece))
                    }
                }

                for (dc in listOf(-1, 1)) {
                    val tc = from.col + dc
                    if (oneStepRow in 0..7 && tc in 0..7) {
                        val targetSq = Square(oneStepRow, tc)
                        val targetPiece = state.board[oneStepRow][tc]
                        if (targetPiece != null && targetPiece.color == opponent) {
                            addPawnMoves(moves, from, targetSq, piece, targetPiece, promoRow)
                        } else if (state.enPassantTarget == targetSq) {
                            val capturedPawn = state.board[from.row][tc]
                            if (capturedPawn != null && capturedPawn.color == opponent) {
                                moves.add(
                                    ChessMove(
                                        from = from,
                                        to = targetSq,
                                        piece = piece,
                                        captured = capturedPawn,
                                        isEnPassant = true
                                    )
                                )
                            }
                        }
                    }
                }
            }

            PieceType.KNIGHT -> {
                val offsets = listOf(
                    -2 to -1, -2 to 1, -1 to -2, -1 to 2,
                    1 to -2, 1 to 2, 2 to -1, 2 to 1
                )
                for ((dr, dc) in offsets) {
                    val r = from.row + dr
                    val c = from.col + dc
                    if (r in 0..7 && c in 0..7) {
                        val occupant = state.board[r][c]
                        if (occupant == null || occupant.color == opponent) {
                            moves.add(ChessMove(from, Square(r, c), piece, captured = occupant))
                        }
                    }
                }
            }

            PieceType.BISHOP -> {
                addSlidingMoves(moves, state.board, from, piece, opponent, listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
            }

            PieceType.ROOK -> {
                addSlidingMoves(moves, state.board, from, piece, opponent, listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
            }

            PieceType.QUEEN -> {
                addSlidingMoves(
                    moves, state.board, from, piece, opponent,
                    listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1, -1 to 0, 1 to 0, 0 to -1, 0 to 1)
                )
            }

            PieceType.KING -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val r = from.row + dr
                        val c = from.col + dc
                        if (r in 0..7 && c in 0..7) {
                            val occupant = state.board[r][c]
                            if (occupant == null || occupant.color == opponent) {
                                moves.add(ChessMove(from, Square(r, c), piece, captured = occupant))
                            }
                        }
                    }
                }

                // Castling
                val homeRow = if (color == PieceColor.WHITE) 7 else 0
                if (from == Square(homeRow, 4) && !isInCheck(state.board, color)) {
                    val canKingSide = if (color == PieceColor.WHITE) state.castling.whiteKingside else state.castling.blackKingside
                    if (canKingSide &&
                        state.board[homeRow][5] == null &&
                        state.board[homeRow][6] == null &&
                        state.board[homeRow][7]?.type == PieceType.ROOK &&
                        state.board[homeRow][7]?.color == color &&
                        !isSquareAttacked(state.board, Square(homeRow, 5), opponent) &&
                        !isSquareAttacked(state.board, Square(homeRow, 6), opponent)
                    ) {
                        moves.add(
                            ChessMove(
                                from = from,
                                to = Square(homeRow, 6),
                                piece = piece,
                                isCastlingKingside = true
                            )
                        )
                    }

                    val canQueenSide = if (color == PieceColor.WHITE) state.castling.whiteQueenside else state.castling.blackQueenside
                    if (canQueenSide &&
                        state.board[homeRow][3] == null &&
                        state.board[homeRow][2] == null &&
                        state.board[homeRow][1] == null &&
                        state.board[homeRow][0]?.type == PieceType.ROOK &&
                        state.board[homeRow][0]?.color == color &&
                        !isSquareAttacked(state.board, Square(homeRow, 3), opponent) &&
                        !isSquareAttacked(state.board, Square(homeRow, 2), opponent)
                    ) {
                        moves.add(
                            ChessMove(
                                from = from,
                                to = Square(homeRow, 2),
                                piece = piece,
                                isCastlingQueenside = true
                            )
                        )
                    }
                }
            }
        }

        return moves
    }

    private fun addPawnMoves(
        moves: MutableList<ChessMove>,
        from: Square,
        to: Square,
        piece: ChessPiece,
        captured: ChessPiece?,
        promoRow: Int
    ) {
        if (to.row == promoRow) {
            for (promoType in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                moves.add(ChessMove(from, to, piece, captured = captured, promotion = promoType))
            }
        } else {
            moves.add(ChessMove(from, to, piece, captured = captured))
        }
    }

    private fun addSlidingMoves(
        moves: MutableList<ChessMove>,
        board: Array<Array<ChessPiece?>>,
        from: Square,
        piece: ChessPiece,
        opponent: PieceColor,
        dirs: List<Pair<Int, Int>>
    ) {
        for ((dr, dc) in dirs) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val occupant = board[r][c]
                if (occupant == null) {
                    moves.add(ChessMove(from, Square(r, c), piece))
                } else {
                    if (occupant.color == opponent) {
                        moves.add(ChessMove(from, Square(r, c), piece, captured = occupant))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }

    fun getLegalMovesForSquare(state: GameState, from: Square): List<ChessMove> {
        if (state.status != GameStatus.IN_PROGRESS) return emptyList()
        return generatePseudoLegalMoves(state, from).filter { move ->
            val nextBoard = applyMoveToBoard(state.board, move)
            !isInCheck(nextBoard, state.turn)
        }
    }

    fun getAllLegalMoves(state: GameState): List<ChessMove> {
        if (state.status != GameStatus.IN_PROGRESS) return emptyList()
        val all = mutableListOf<ChessMove>()
        for (r in 0..7) {
            for (c in 0..7) {
                val p = state.board[r][c]
                if (p != null && p.color == state.turn) {
                    all.addAll(getLegalMovesForSquare(state, Square(r, c)))
                }
            }
        }
        return all
    }

    private fun applyMoveToBoard(board: Array<Array<ChessPiece?>>, move: ChessMove): Array<Array<ChessPiece?>> {
        val next = Array(8) { r -> Array(8) { c -> board[r][c] } }
        val moving = next[move.from.row][move.from.col]
        next[move.from.row][move.from.col] = null

        if (move.isEnPassant) {
            next[move.from.row][move.to.col] = null
        }

        val finalPiece = if (move.promotion != null && moving != null) {
            moving.copy(type = move.promotion)
        } else {
            moving
        }
        next[move.to.row][move.to.col] = finalPiece

        if (move.isCastlingKingside) {
            val row = move.from.row
            val rook = next[row][7]
            next[row][7] = null
            next[row][5] = rook
        } else if (move.isCastlingQueenside) {
            val row = move.from.row
            val rook = next[row][0]
            next[row][0] = null
            next[row][3] = rook
        }

        return next
    }

    fun makeMove(state: GameState, move: ChessMove): GameState {
        val legal = getLegalMovesForSquare(state, move.from)
        val matched = legal.firstOrNull {
            it.to == move.to && it.promotion == move.promotion
        } ?: return state

        val nextBoard = applyMoveToBoard(state.board, matched)
        val moverColor = state.turn
        val nextTurn = moverColor.opposite()

        // Update castling rights
        var wk = state.castling.whiteKingside
        var wq = state.castling.whiteQueenside
        var bk = state.castling.blackKingside
        var bq = state.castling.blackQueenside

        if (matched.piece.type == PieceType.KING) {
            if (moverColor == PieceColor.WHITE) {
                wk = false; wq = false
            } else {
                bk = false; bq = false
            }
        }
        if (matched.from == Square(7, 7) || matched.to == Square(7, 7)) wk = false
        if (matched.from == Square(7, 0) || matched.to == Square(7, 0)) wq = false
        if (matched.from == Square(0, 7) || matched.to == Square(0, 7)) bk = false
        if (matched.from == Square(0, 0) || matched.to == Square(0, 0)) bq = false

        val nextCastling = CastlingRights(wk, wq, bk, bq)

        // En passant square
        val nextEnPassant = if (matched.piece.type == PieceType.PAWN && abs(matched.to.row - matched.from.row) == 2) {
            Square((matched.from.row + matched.to.row) / 2, matched.from.col)
        } else {
            null
        }

        val isCapture = matched.captured != null || matched.isEnPassant
        val nextHalfMove = if (matched.piece.type == PieceType.PAWN || isCapture) 0 else state.halfMoveClock + 1
        val nextFullMove = if (moverColor == PieceColor.BLACK) state.fullMoveNumber + 1 else state.fullMoveNumber

        val opponentInCheck = isInCheck(nextBoard, nextTurn)

        val candidateState = GameState(
            board = nextBoard,
            turn = nextTurn,
            castling = nextCastling,
            enPassantTarget = nextEnPassant,
            halfMoveClock = nextHalfMove,
            fullMoveNumber = nextFullMove,
            moveHistory = state.moveHistory,
            lastMove = matched,
            status = GameStatus.IN_PROGRESS,
            isInCheck = opponentInCheck
        )

        val hasAnyLegalMove = hasAnyLegalMove(candidateState)
        val status = when {
            !hasAnyLegalMove && opponentInCheck -> {
                if (moverColor == PieceColor.WHITE) GameStatus.CHECKMATE_WHITE else GameStatus.CHECKMATE_BLACK
            }
            !hasAnyLegalMove -> GameStatus.STALEMATE
            nextHalfMove >= 100 -> GameStatus.DRAW_FIFTY_MOVE
            isInsufficientMaterial(nextBoard) -> GameStatus.DRAW_INSUFFICIENT_MATERIAL
            else -> GameStatus.IN_PROGRESS
        }

        val sanSuffix = when (status) {
            GameStatus.CHECKMATE_WHITE, GameStatus.CHECKMATE_BLACK -> "#"
            else -> if (opponentInCheck) "+" else ""
        }
        val san = buildSan(state, matched) + sanSuffix
        val finalizedMove = matched.copy(san = san)

        return candidateState.copy(
            moveHistory = state.moveHistory + finalizedMove,
            lastMove = finalizedMove,
            status = status
        )
    }

    private fun hasAnyLegalMove(state: GameState): Boolean {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = state.board[r][c]
                if (p != null && p.color == state.turn) {
                    if (getLegalMovesForSquare(state, Square(r, c)).isNotEmpty()) {
                        return true
                    }
                }
            }
        }
        return false
    }

    private fun isInsufficientMaterial(board: Array<Array<ChessPiece?>>): Boolean {
        val minorOrMajor = mutableListOf<ChessPiece>()
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c] ?: continue
                if (p.type == PieceType.PAWN || p.type == PieceType.ROOK || p.type == PieceType.QUEEN) {
                    return false
                }
                if (p.type != PieceType.KING) {
                    minorOrMajor.add(p)
                }
            }
        }
        if (minorOrMajor.isEmpty()) return true
        if (minorOrMajor.size == 1) {
            val single = minorOrMajor.first().type
            if (single == PieceType.BISHOP || single == PieceType.KNIGHT) return true
        }
        return false
    }

    private fun buildSan(beforeState: GameState, move: ChessMove): String {
        if (move.isCastlingKingside) return "O-O"
        if (move.isCastlingQueenside) return "O-O-O"

        val isCapture = move.captured != null || move.isEnPassant
        val sb = StringBuilder()

        if (move.piece.type == PieceType.PAWN) {
            if (isCapture) {
                sb.append('a' + move.from.col)
                sb.append('x')
            }
            sb.append(move.to.toAlgebraic())
            if (move.promotion != null) {
                sb.append('=')
                sb.append(move.promotion.symbol)
            }
        } else {
            sb.append(move.piece.type.symbol)
            // Disambiguation if another same-type piece can reach move.to
            val ambig = mutableListOf<Square>()
            for (r in 0..7) {
                for (c in 0..7) {
                    val sq = Square(r, c)
                    if (sq == move.from) continue
                    val p = beforeState.board[r][c]
                    if (p != null && p.color == move.piece.color && p.type == move.piece.type) {
                        if (getLegalMovesForSquare(beforeState, sq).any { it.to == move.to }) {
                            ambig.add(sq)
                        }
                    }
                }
            }
            if (ambig.isNotEmpty()) {
                val sameFile = ambig.any { it.col == move.from.col }
                val sameRank = ambig.any { it.row == move.from.row }
                if (!sameFile) {
                    sb.append('a' + move.from.col)
                } else if (!sameRank) {
                    sb.append(8 - move.from.row)
                } else {
                    sb.append(move.from.toAlgebraic())
                }
            }
            if (isCapture) sb.append('x')
            sb.append(move.to.toAlgebraic())
        }

        return sb.toString()
    }
}
