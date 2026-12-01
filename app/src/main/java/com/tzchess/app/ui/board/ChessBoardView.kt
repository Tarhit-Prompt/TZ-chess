package com.tzchess.app.ui.board

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import com.tzchess.app.engine.ChessEngine
import com.tzchess.app.engine.ChessMove
import com.tzchess.app.engine.GameState
import com.tzchess.app.engine.PieceColor
import com.tzchess.app.engine.Square
import com.tzchess.app.ui.theme.TzBoardPalette
import kotlin.math.exp

private data class PieceAnim(
    var currentX: Float,
    var currentY: Float,
    var targetX: Float,
    var targetY: Float
)

/**
 * High-refresh-rate (up to 120 FPS) chess board driven directly by `withFrameNanos`
 * exponential frame-rate-independent interpolation and `graphicsLayer` hardware compositing.
 */
@Composable
fun ChessBoardView(
    gameState: GameState,
    selectedSquare: Square?,
    legalMovesForSelected: List<ChessMove>,
    palette: TzBoardPalette,
    flipBoard: Boolean = false,
    onSquareTapped: (Square) -> Unit,
    modifier: Modifier = Modifier
) {
    val animMap = remember { mutableStateMapOf<Int, PieceAnim>() }
    val lastFrameNanos = remember { LongArray(1) { 0L } }

    // Sync target coordinates whenever board changes
    LaunchedEffect(gameState.board, gameState.moveHistory.size, flipBoard) {
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = gameState.board[r][c] ?: continue
                val tx = if (flipBoard) (7 - c).toFloat() else c.toFloat()
                val ty = if (flipBoard) (7 - r).toFloat() else r.toFloat()
                val existing = animMap[piece.id]
                if (existing == null) {
                    animMap[piece.id] = PieceAnim(tx, ty, tx, ty)
                } else {
                    existing.targetX = tx
                    existing.targetY = ty
                }
            }
        }
        val activeIds = buildSet {
            for (r in 0..7) for (c in 0..7) {
                gameState.board[r][c]?.let { add(it.id) }
            }
        }
        val toRemove = animMap.keys.filter { it !in activeIds }
        toRemove.forEach { animMap.remove(it) }
    }

    // 120 FPS continuous frame loop while pieces are in transit
    val tickState = remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    LaunchedEffect(gameState.board, gameState.moveHistory.size) {
        lastFrameNanos[0] = 0L
        while (true) {
            withFrameNanos { frameTimeNanos ->
                val prev = lastFrameNanos[0]
                lastFrameNanos[0] = frameTimeNanos
                val dtSeconds = if (prev == 0L) 0.00833f else ((frameTimeNanos - prev) / 1_000_000_000f).coerceIn(0.0005f, 0.05f)
                val speed = 22f // Snappy, crisp 120Hz motion
                val alpha = 1f - exp(-speed * dtSeconds)
                var moving = false
                for (anim in animMap.values) {
                    val dx = anim.targetX - anim.currentX
                    val dy = anim.targetY - anim.currentY
                    if (kotlin.math.abs(dx) > 0.001f || kotlin.math.abs(dy) > 0.001f) {
                        anim.currentX += dx * alpha
                        anim.currentY += dy * alpha
                        moving = true
                    } else {
                        anim.currentX = anim.targetX
                        anim.currentY = anim.targetY
                    }
                }
                if (moving) {
                    tickState.longValue = frameTimeNanos
                }
            }
        }
    }

    val legalTargets = remember(legalMovesForSelected) {
        legalMovesForSelected.map { it.to }.toSet()
    }
    val kingInCheckSq = remember(gameState.board, gameState.turn, gameState.isInCheck) {
        if (gameState.isInCheck) ChessEngine.findKing(gameState.board, gameState.turn) else null
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .graphicsLayer {
                clip = true
            }
            .pointerInput(flipBoard, gameState) {
                detectTapGestures { offset ->
                    val cell = size.width / 8f
                    if (cell <= 0f) return@detectTapGestures
                    val visCol = (offset.x / cell).toInt().coerceIn(0, 7)
                    val visRow = (offset.y / cell).toInt().coerceIn(0, 7)
                    val boardRow = if (flipBoard) 7 - visRow else visRow
                    val boardCol = if (flipBoard) 7 - visCol else visCol
                    onSquareTapped(Square(boardRow, boardCol))
                }
            }
    ) {
        // Read tickState so Compose redraws smoothly on every active 120Hz frame
        @Suppress("UNUSED_EXPRESSION")
        tickState.longValue

        val boardSize = size.minDimension
        val cell = boardSize / 8f

        for (visRow in 0..7) {
            for (visCol in 0..7) {
                val boardRow = if (flipBoard) 7 - visRow else visRow
                val boardCol = if (flipBoard) 7 - visCol else visCol
                val sq = Square(boardRow, boardCol)
                val isLight = (boardRow + boardCol) % 2 == 0
                var sqColor = if (isLight) palette.lightSquare else palette.darkSquare

                if (gameState.lastMove != null && (sq == gameState.lastMove.from || sq == gameState.lastMove.to)) {
                    sqColor = palette.lastMoveSquare
                }
                if (sq == selectedSquare) {
                    sqColor = palette.selectedSquare
                }
                if (sq == kingInCheckSq) {
                    sqColor = palette.checkSquare
                }

                drawRect(
                    color = sqColor,
                    topLeft = Offset(visCol * cell, visRow * cell),
                    size = Size(cell, cell)
                )
            }
        }

        // Draw legal move indicators
        for (target in legalTargets) {
            val visCol = if (flipBoard) 7 - target.col else target.col
            val visRow = if (flipBoard) 7 - target.row else target.row
            val center = Offset((visCol + 0.5f) * cell, (visRow + 0.5f) * cell)
            val hasPiece = gameState.board[target.row][target.col] != null ||
                (selectedSquare != null && gameState.enPassantTarget == target)

            if (hasPiece) {
                drawCircle(
                    color = palette.legalRing,
                    radius = cell * 0.42f,
                    center = center,
                    style = Stroke(width = cell * 0.06f)
                )
            } else {
                drawCircle(
                    color = palette.legalDot,
                    radius = cell * 0.14f,
                    center = center
                )
            }
        }

        // Draw pieces using interpolated positions
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = gameState.board[r][c] ?: continue
                val anim = animMap[piece.id]
                val drawX = (anim?.currentX ?: if (flipBoard) (7 - c).toFloat() else c.toFloat()) * cell
                val drawY = (anim?.currentY ?: if (flipBoard) (7 - r).toFloat() else r.toFloat()) * cell

                val fill = if (piece.color == PieceColor.WHITE) palette.whitePieceFill else palette.blackPieceFill
                val stroke = if (piece.color == PieceColor.WHITE) palette.whitePieceStroke else palette.blackPieceStroke

                drawMinimalistPiece(
                    piece = piece,
                    topLeft = Offset(drawX, drawY),
                    cellSize = cell,
                    fillColor = fill,
                    strokeColor = stroke
                )
            }
        }
    }
}
