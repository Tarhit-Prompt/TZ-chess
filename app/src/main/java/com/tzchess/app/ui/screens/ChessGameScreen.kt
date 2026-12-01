package com.tzchess.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tzchess.app.R
import com.tzchess.app.engine.AiDifficulty
import com.tzchess.app.engine.ChessMove
import com.tzchess.app.engine.GameMode
import com.tzchess.app.engine.GameState
import com.tzchess.app.engine.GameStatus
import com.tzchess.app.engine.PieceColor
import com.tzchess.app.engine.PieceType
import com.tzchess.app.engine.Square
import com.tzchess.app.trophies.Trophy
import com.tzchess.app.ui.board.ChessBoardView
import com.tzchess.app.ui.theme.TzBoardPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChessGameScreen(
    gameState: GameState,
    selectedSquare: Square?,
    legalMovesForSelected: List<ChessMove>,
    gameMode: GameMode,
    aiDifficulty: AiDifficulty,
    isAiThinking: Boolean,
    darkTheme: Boolean,
    flipBoard: Boolean,
    pendingPromotion: Pair<Square, Square>?,
    recentTrophyBanner: Trophy?,
    palette: TzBoardPalette,
    unlockedTrophyCount: Int,
    totalTrophyCount: Int,
    onSquareTapped: (Square) -> Unit,
    onSelectPromotion: (PieceType) -> Unit,
    onDismissPromotion: () -> Unit,
    onNewGame: () -> Unit,
    onUndo: () -> Unit,
    onToggleFlip: () -> Unit,
    onToggleTheme: () -> Unit,
    onChangeMode: (GameMode) -> Unit,
    onChangeDifficulty: (AiDifficulty) -> Unit,
    onOpenTrophies: () -> Unit
) {
    val historyListState = rememberLazyListState()
    LaunchedEffect(gameState.moveHistory.size) {
        if (gameState.moveHistory.isNotEmpty()) {
            historyListState.animateScrollToItem(gameState.moveHistory.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_tz_mark),
                            contentDescription = "TZ Chess Mark",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "TZ CHESS",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenTrophies) {
                        Icon(
                            imageVector = Icons.Outlined.EmojiEvents,
                            contentDescription = "Trophies ($unlockedTrophyCount/$totalTrophyCount)"
                        )
                    }
                    IconButton(onClick = onToggleFlip) {
                        Icon(
                            imageVector = Icons.Outlined.SwapVert,
                            contentDescription = "Flip Board"
                        )
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Mode & Difficulty selector strip
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = gameMode == GameMode.VS_AI,
                        onClick = { onChangeMode(GameMode.VS_AI) },
                        label = { Text("Solo vs AI") }
                    )
                    FilterChip(
                        selected = gameMode == GameMode.PASS_AND_PLAY,
                        onClick = { onChangeMode(GameMode.PASS_AND_PLAY) },
                        label = { Text("Two Players") }
                    )
                }

                if (gameMode == GameMode.VS_AI) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AiDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = aiDifficulty == diff,
                                onClick = { onChangeDifficulty(diff) },
                                label = { Text(diff.label) }
                            )
                        }
                    }
                }

                // Trophy unlock toast banner (minimalist, zero emojis)
                if (recentTrophyBanner != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EmojiEvents,
                                contentDescription = "Trophy Unlocked",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Trophy Unlocked: ${recentTrophyBanner.title}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            // Center Board + Status
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StatusHeaderRow(
                    gameState = gameState,
                    isAiThinking = isAiThinking,
                    palette = palette
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.borderHairline),
                    color = palette.surfaceCard
                ) {
                    ChessBoardView(
                        gameState = gameState,
                        selectedSquare = selectedSquare,
                        legalMovesForSelected = legalMovesForSelected,
                        palette = palette,
                        flipBoard = flipBoard,
                        onSquareTapped = onSquareTapped
                    )
                }
            }

            // Move History + Action Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(1.dp, palette.borderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (gameState.moveHistory.isEmpty()) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = "Move log ready — White to move",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textMuted
                            )
                        }
                    } else {
                        LazyRow(
                            state = historyListState,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(gameState.moveHistory) { idx, move ->
                                val moveNum = (idx / 2) + 1
                                val prefix = if (idx % 2 == 0) "$moveNum. " else ""
                                Text(
                                    text = "$prefix${move.san}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (idx == gameState.moveHistory.lastIndex) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        palette.textMuted
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onUndo,
                        enabled = gameState.moveHistory.isNotEmpty() && !isAiThinking,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Undo,
                            contentDescription = "Undo Move",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Undo")
                    }

                    Button(
                        onClick = onNewGame,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "New Game",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Game")
                    }
                }
            }
        }
    }

    // Pawn Promotion Dialog
    if (pendingPromotion != null) {
        AlertDialog(
            onDismissRequest = onDismissPromotion,
            title = { Text("Promote Pawn", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        PieceType.QUEEN to "Queen",
                        PieceType.ROOK to "Rook",
                        PieceType.BISHOP to "Bishop",
                        PieceType.KNIGHT to "Knight"
                    ).forEach { (type, label) ->
                        OutlinedButton(
                            onClick = { onSelectPromotion(type) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onDismissPromotion) {
                    Text("Cancel")
                }
            }
        )
    }

    // Game Over Summary Dialog
    if (gameState.status != GameStatus.IN_PROGRESS) {
        val outcomeTitle = when (gameState.status) {
            GameStatus.CHECKMATE_WHITE -> "Checkmate — White Wins"
            GameStatus.CHECKMATE_BLACK -> "Checkmate — Black Wins"
            GameStatus.STALEMATE -> "Draw by Stalemate"
            GameStatus.DRAW_FIFTY_MOVE -> "Draw — Fifty-Move Rule"
            GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "Draw — Insufficient Material"
            GameStatus.IN_PROGRESS -> ""
        }
        AlertDialog(
            onDismissRequest = {},
            title = { Text(outcomeTitle, style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "Completed in ${gameState.fullMoveNumber} full moves. Start a fresh match or review your trophies.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = onNewGame) {
                    Text("Play Again")
                }
            },
            dismissButton = {
                TextButton(onClick = onOpenTrophies) {
                    Text("View Trophies")
                }
            }
        )
    }
}

@Composable
private fun StatusHeaderRow(
    gameState: GameState,
    isAiThinking: Boolean,
    palette: TzBoardPalette
) {
    val turnLabel = if (gameState.turn == PieceColor.WHITE) "WHITE TO MOVE" else "BLACK TO MOVE"
    val statusDetail = when {
        isAiThinking -> "AI CALCULATING"
        gameState.isInCheck && gameState.status == GameStatus.IN_PROGRESS -> "CHECK"
        else -> "MOVE ${gameState.fullMoveNumber}"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = turnLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = statusDetail,
            style = MaterialTheme.typography.labelMedium,
            color = if (gameState.isInCheck) androidx.compose.ui.graphics.Color(0xFFC62828) else palette.textMuted
        )
    }
}
