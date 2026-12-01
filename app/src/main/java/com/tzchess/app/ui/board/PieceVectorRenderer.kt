package com.tzchess.app.ui.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.tzchess.app.engine.ChessPiece
import com.tzchess.app.engine.PieceColor
import com.tzchess.app.engine.PieceType

/**
 * Crisp geometric vector chess pieces drawn on Canvas with zero emojis.
 * Scaled cleanly inside a cell of size `cellSize` with padding.
 */
fun DrawScope.drawMinimalistPiece(
    piece: ChessPiece,
    topLeft: Offset,
    cellSize: Float,
    fillColor: Color,
    strokeColor: Color,
    alpha: Float = 1f
) {
    val pad = cellSize * 0.14f
    val w = cellSize - 2f * pad
    val h = cellSize - 2f * pad
    val ox = topLeft.x + pad
    val oy = topLeft.y + pad
    val strokeWidth = (cellSize * 0.036f).coerceIn(1.5f, 4.5f)
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

    val effectiveFill = fillColor.copy(alpha = fillColor.alpha * alpha)
    val effectiveStroke = strokeColor.copy(alpha = strokeColor.alpha * alpha)

    // Base plinth for every piece
    val baseRect = Rect(
        left = ox + w * 0.16f,
        top = oy + h * 0.80f,
        right = ox + w * 0.84f,
        bottom = oy + h * 0.92f
    )
    drawRoundRect(
        color = effectiveFill,
        topLeft = baseRect.topLeft,
        size = baseRect.size,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f, w * 0.05f)
    )
    drawRoundRect(
        color = effectiveStroke,
        topLeft = baseRect.topLeft,
        size = baseRect.size,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f, w * 0.05f),
        style = stroke
    )

    when (piece.type) {
        PieceType.PAWN -> {
            val headR = w * 0.17f
            val headCenter = Offset(ox + w * 0.5f, oy + h * 0.34f)
            val collar = Path().apply {
                moveTo(ox + w * 0.30f, oy + h * 0.80f)
                quadraticTo(ox + w * 0.36f, oy + h * 0.54f, ox + w * 0.5f, oy + h * 0.50f)
                quadraticTo(ox + w * 0.64f, oy + h * 0.54f, ox + w * 0.70f, oy + h * 0.80f)
                close()
            }
            drawPath(collar, color = effectiveFill)
            drawPath(collar, color = effectiveStroke, style = stroke)
            drawCircle(color = effectiveFill, radius = headR, center = headCenter)
            drawCircle(color = effectiveStroke, radius = headR, center = headCenter, style = stroke)
        }

        PieceType.ROOK -> {
            val body = Path().apply {
                moveTo(ox + w * 0.24f, oy + h * 0.80f)
                lineTo(ox + w * 0.28f, oy + h * 0.34f)
                lineTo(ox + w * 0.72f, oy + h * 0.34f)
                lineTo(ox + w * 0.76f, oy + h * 0.80f)
                close()
            }
            val crown = Path().apply {
                moveTo(ox + w * 0.22f, oy + h * 0.16f)
                lineTo(ox + w * 0.34f, oy + h * 0.16f)
                lineTo(ox + w * 0.34f, oy + h * 0.24f)
                lineTo(ox + w * 0.44f, oy + h * 0.24f)
                lineTo(ox + w * 0.44f, oy + h * 0.16f)
                lineTo(ox + w * 0.56f, oy + h * 0.16f)
                lineTo(ox + w * 0.56f, oy + h * 0.24f)
                lineTo(ox + w * 0.66f, oy + h * 0.24f)
                lineTo(ox + w * 0.66f, oy + h * 0.16f)
                lineTo(ox + w * 0.78f, oy + h * 0.16f)
                lineTo(ox + w * 0.78f, oy + h * 0.34f)
                lineTo(ox + w * 0.22f, oy + h * 0.34f)
                close()
            }
            drawPath(body, color = effectiveFill)
            drawPath(body, color = effectiveStroke, style = stroke)
            drawPath(crown, color = effectiveFill)
            drawPath(crown, color = effectiveStroke, style = stroke)
        }

        PieceType.KNIGHT -> {
            val silhouette = Path().apply {
                moveTo(ox + w * 0.24f, oy + h * 0.80f)
                lineTo(ox + w * 0.28f, oy + h * 0.56f)
                lineTo(ox + w * 0.44f, oy + h * 0.42f)
                lineTo(ox + w * 0.24f, oy + h * 0.38f)
                lineTo(ox + w * 0.34f, oy + h * 0.20f)
                lineTo(ox + w * 0.46f, oy + h * 0.23f)
                lineTo(ox + w * 0.54f, oy + h * 0.14f)
                quadraticTo(ox + w * 0.76f, oy + h * 0.22f, ox + w * 0.72f, oy + h * 0.80f)
                close()
            }
            drawPath(silhouette, color = effectiveFill)
            drawPath(silhouette, color = effectiveStroke, style = stroke)
            // Minimalist eye slit
            val eyeColor = if (piece.color == PieceColor.WHITE) effectiveStroke else effectiveFill
            drawCircle(
                color = eyeColor,
                radius = w * 0.035f,
                center = Offset(ox + w * 0.42f, oy + h * 0.28f)
            )
        }

        PieceType.BISHOP -> {
            val miter = Path().apply {
                moveTo(ox + w * 0.26f, oy + h * 0.80f)
                quadraticTo(ox + w * 0.22f, oy + h * 0.44f, ox + w * 0.50f, oy + h * 0.18f)
                quadraticTo(ox + w * 0.78f, oy + h * 0.44f, ox + w * 0.74f, oy + h * 0.80f)
                close()
            }
            drawPath(miter, color = effectiveFill)
            drawPath(miter, color = effectiveStroke, style = stroke)
            // Diagonal bishop slash
            drawLine(
                color = effectiveStroke,
                start = Offset(ox + w * 0.42f, oy + h * 0.48f),
                end = Offset(ox + w * 0.58f, oy + h * 0.34f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = effectiveFill,
                radius = w * 0.06f,
                center = Offset(ox + w * 0.50f, oy + h * 0.13f)
            )
            drawCircle(
                color = effectiveStroke,
                radius = w * 0.06f,
                center = Offset(ox + w * 0.50f, oy + h * 0.13f),
                style = stroke
            )
        }

        PieceType.QUEEN -> {
            val crown = Path().apply {
                moveTo(ox + w * 0.22f, oy + h * 0.80f)
                lineTo(ox + w * 0.16f, oy + h * 0.28f)
                lineTo(ox + w * 0.34f, oy + h * 0.48f)
                lineTo(ox + w * 0.50f, oy + h * 0.20f)
                lineTo(ox + w * 0.66f, oy + h * 0.48f)
                lineTo(ox + w * 0.84f, oy + h * 0.28f)
                lineTo(ox + w * 0.78f, oy + h * 0.80f)
                close()
            }
            drawPath(crown, color = effectiveFill)
            drawPath(crown, color = effectiveStroke, style = stroke)
            val tips = listOf(
                Offset(ox + w * 0.16f, oy + h * 0.24f),
                Offset(ox + w * 0.50f, oy + h * 0.15f),
                Offset(ox + w * 0.84f, oy + h * 0.24f)
            )
            for (pt in tips) {
                drawCircle(color = effectiveFill, radius = w * 0.045f, center = pt)
                drawCircle(color = effectiveStroke, radius = w * 0.045f, center = pt, style = stroke)
            }
        }

        PieceType.KING -> {
            val body = Path().apply {
                moveTo(ox + w * 0.24f, oy + h * 0.80f)
                lineTo(ox + w * 0.26f, oy + h * 0.38f)
                lineTo(ox + w * 0.74f, oy + h * 0.38f)
                lineTo(ox + w * 0.76f, oy + h * 0.80f)
                close()
            }
            drawPath(body, color = effectiveFill)
            drawPath(body, color = effectiveStroke, style = stroke)

            // Cross finial
            val cx = ox + w * 0.50f
            drawLine(
                color = effectiveStroke,
                start = Offset(cx, oy + h * 0.10f),
                end = Offset(cx, oy + h * 0.38f),
                strokeWidth = strokeWidth * 1.15f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = effectiveStroke,
                start = Offset(cx - w * 0.12f, oy + h * 0.20f),
                end = Offset(cx + w * 0.12f, oy + h * 0.20f),
                strokeWidth = strokeWidth * 1.15f,
                cap = StrokeCap.Round
            )
        }
    }
}
