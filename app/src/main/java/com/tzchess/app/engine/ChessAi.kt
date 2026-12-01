package com.tzchess.app.engine

object ChessAi {

    private val pawnTable = arrayOf(
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0),
        intArrayOf(50, 50, 50, 50, 50, 50, 50, 50),
        intArrayOf(10, 10, 20, 30, 30, 20, 10, 10),
        intArrayOf(5, 5, 10, 25, 25, 10, 5, 5),
        intArrayOf(0, 0, 0, 20, 20, 0, 0, 0),
        intArrayOf(5, -5, -10, 0, 0, -10, -5, 5),
        intArrayOf(5, 10, 10, -20, -20, 10, 10, 5),
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0)
    )

    private val knightTable = arrayOf(
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50),
        intArrayOf(-40, -20, 0, 0, 0, 0, -20, -40),
        intArrayOf(-30, 0, 10, 15, 15, 10, 0, -30),
        intArrayOf(-30, 5, 15, 20, 20, 15, 5, -30),
        intArrayOf(-30, 0, 15, 20, 20, 15, 0, -30),
        intArrayOf(-30, 5, 10, 15, 15, 10, 5, -30),
        intArrayOf(-40, -20, 0, 5, 5, 0, -20, -40),
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50)
    )

    private val bishopTable = arrayOf(
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20),
        intArrayOf(-10, 0, 0, 0, 0, 0, 0, -10),
        intArrayOf(-10, 0, 5, 10, 10, 5, 0, -10),
        intArrayOf(-10, 5, 5, 10, 10, 5, 5, -10),
        intArrayOf(-10, 0, 10, 10, 10, 10, 0, -10),
        intArrayOf(-10, 10, 10, 10, 10, 10, 10, -10),
        intArrayOf(-10, 5, 0, 0, 0, 0, 5, -10),
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20)
    )

    fun chooseMove(state: GameState, difficulty: AiDifficulty): ChessMove? {
        val legalMoves = ChessEngine.getAllLegalMoves(state)
        if (legalMoves.isEmpty()) return null

        val maximizing = state.turn == PieceColor.WHITE
        val ordered = legalMoves.sortedByDescending { scoreMoveOrdering(it) }

        var bestMove = ordered.first()
        var bestScore = if (maximizing) Int.MIN_VALUE / 2 else Int.MAX_VALUE / 2
        val alphaInit = Int.MIN_VALUE / 2
        val betaInit = Int.MAX_VALUE / 2

        for (move in ordered) {
            val nextState = ChessEngine.makeMove(state, move)
            val score = alphaBeta(
                state = nextState,
                depth = difficulty.depth - 1,
                alpha = alphaInit,
                beta = betaInit,
                maximizingPlayer = !maximizing
            )
            if (maximizing) {
                if (score > bestScore) {
                    bestScore = score
                    bestMove = move
                }
            } else {
                if (score < bestScore) {
                    bestScore = score
                    bestMove = move
                }
            }
        }
        return bestMove
    }

    private fun scoreMoveOrdering(move: ChessMove): Int {
        var score = 0
        if (move.captured != null) {
            score += 10 * move.captured.type.baseValue - move.piece.type.baseValue
        }
        if (move.promotion != null) {
            score += move.promotion.baseValue
        }
        if (move.isCastlingKingside || move.isCastlingQueenside) {
            score += 60
        }
        return score
    }

    private fun alphaBeta(
        state: GameState,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizingPlayer: Boolean
    ): Int {
        when (state.status) {
            GameStatus.CHECKMATE_WHITE -> return 100000 + depth * 100
            GameStatus.CHECKMATE_BLACK -> return -100000 - depth * 100
            GameStatus.STALEMATE,
            GameStatus.DRAW_FIFTY_MOVE,
            GameStatus.DRAW_INSUFFICIENT_MATERIAL -> return 0
            GameStatus.IN_PROGRESS -> Unit
        }

        if (depth <= 0) {
            return evaluateBoard(state.board)
        }

        var a = alpha
        var b = beta
        val moves = ChessEngine.getAllLegalMoves(state).sortedByDescending { scoreMoveOrdering(it) }

        if (maximizingPlayer) {
            var maxEval = Int.MIN_VALUE / 2
            for (move in moves) {
                val next = ChessEngine.makeMove(state, move)
                val eval = alphaBeta(next, depth - 1, a, b, false)
                if (eval > maxEval) maxEval = eval
                if (eval > a) a = eval
                if (b <= a) break
            }
            return maxEval
        } else {
            var minEval = Int.MAX_VALUE / 2
            for (move in moves) {
                val next = ChessEngine.makeMove(state, move)
                val eval = alphaBeta(next, depth - 1, a, b, true)
                if (eval < minEval) minEval = eval
                if (eval < b) b = eval
                if (b <= a) break
            }
            return minEval
        }
    }

    fun evaluateBoard(board: Array<Array<ChessPiece?>>): Int {
        var total = 0
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c] ?: continue
                val positional = positionalBonus(p, r, c)
                val value = p.type.baseValue + positional
                if (p.color == PieceColor.WHITE) {
                    total += value
                } else {
                    total -= value
                }
            }
        }
        return total
    }

    private fun positionalBonus(piece: ChessPiece, row: Int, col: Int): Int {
        val r = if (piece.color == PieceColor.WHITE) row else 7 - row
        return when (piece.type) {
            PieceType.PAWN -> pawnTable[r][col]
            PieceType.KNIGHT -> knightTable[r][col]
            PieceType.BISHOP -> bishopTable[r][col]
            PieceType.ROOK -> if (r == 1) 15 else 0
            PieceType.QUEEN -> -((kotlin.math.abs(r - 3) + kotlin.math.abs(col - 3)) * 2)
            PieceType.KING -> if (r >= 6) 15 else -15
        }
    }
}
