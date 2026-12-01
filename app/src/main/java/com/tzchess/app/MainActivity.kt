package com.tzchess.app

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.tzchess.app.engine.AiDifficulty
import com.tzchess.app.engine.ChessAi
import com.tzchess.app.engine.ChessEngine
import com.tzchess.app.engine.ChessMove
import com.tzchess.app.engine.GameMode
import com.tzchess.app.engine.GameState
import com.tzchess.app.engine.GameStatus
import com.tzchess.app.engine.PieceColor
import com.tzchess.app.engine.PieceType
import com.tzchess.app.engine.Square
import com.tzchess.app.trophies.PlayerStats
import com.tzchess.app.trophies.Trophy
import com.tzchess.app.trophies.TrophyCatalog
import com.tzchess.app.ui.screens.ChessGameScreen
import com.tzchess.app.ui.screens.TrophiesScreen
import com.tzchess.app.ui.theme.DarkBoardPalette
import com.tzchess.app.ui.theme.LightBoardPalette
import com.tzchess.app.ui.theme.TZChessTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestHighRefreshRate()

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by remember { mutableStateOf(systemDark) }
            var screenRoute by remember { mutableStateOf("game") }

            var gameMode by remember { mutableStateOf(GameMode.VS_AI) }
            var aiDifficulty by remember { mutableStateOf(AiDifficulty.CLUB) }
            val humanColor = PieceColor.WHITE

            val stateHistory = remember { mutableStateListOf<GameState>(ChessEngine.createInitialState()) }
            val gameState = stateHistory.last()

            var selectedSquare by remember { mutableStateOf<Square?>(null) }
            var legalMovesForSelected by remember { mutableStateOf<List<ChessMove>>(emptyList()) }
            var flipBoard by remember { mutableStateOf(false) }
            var isAiThinking by remember { mutableStateOf(false) }
            var pendingPromotion by remember { mutableStateOf<Pair<Square, Square>?>(null) }

            var playerStats by remember { mutableStateOf(PlayerStats()) }
            var recentTrophyBanner by remember { mutableStateOf<Trophy?>(null) }

            val palette = if (darkTheme) DarkBoardPalette else LightBoardPalette
            val trophies = remember(playerStats.unlockedIds) {
                TrophyCatalog.all.map { it.copy(unlocked = it.id in playerStats.unlockedIds) }
            }

            fun commitMove(move: ChessMove) {
                val prev = stateHistory.last()
                val next = ChessEngine.makeMove(prev, move)
                if (next == prev) return

                stateHistory.add(next)
                selectedSquare = null
                legalMovesForSelected = emptyList()

                var statsAfterOutcome = playerStats
                if (prev.moveHistory.isEmpty()) {
                    statsAfterOutcome = statsAfterOutcome.copy(gamesPlayed = statsAfterOutcome.gamesPlayed + 1)
                }

                if (next.status != GameStatus.IN_PROGRESS) {
                    val wonByHuman = when (gameMode) {
                        GameMode.VS_AI -> (next.status == GameStatus.CHECKMATE_WHITE && humanColor == PieceColor.WHITE) ||
                            (next.status == GameStatus.CHECKMATE_BLACK && humanColor == PieceColor.BLACK)
                        GameMode.PASS_AND_PLAY -> next.status == GameStatus.CHECKMATE_WHITE ||
                            next.status == GameStatus.CHECKMATE_BLACK
                    }
                    val lostByHuman = when (gameMode) {
                        GameMode.VS_AI -> (next.status == GameStatus.CHECKMATE_WHITE && humanColor != PieceColor.WHITE) ||
                            (next.status == GameStatus.CHECKMATE_BLACK && humanColor != PieceColor.BLACK)
                        GameMode.PASS_AND_PLAY -> false
                    }
                    val isDraw = next.status == GameStatus.STALEMATE ||
                        next.status == GameStatus.DRAW_FIFTY_MOVE ||
                        next.status == GameStatus.DRAW_INSUFFICIENT_MATERIAL

                    statsAfterOutcome = statsAfterOutcome.copy(
                        wins = statsAfterOutcome.wins + if (wonByHuman) 1 else 0,
                        losses = statsAfterOutcome.losses + if (lostByHuman) 1 else 0,
                        draws = statsAfterOutcome.draws + if (isDraw) 1 else 0,
                        aiCasualWins = statsAfterOutcome.aiCasualWins + if (wonByHuman && gameMode == GameMode.VS_AI && aiDifficulty == AiDifficulty.CASUAL) 1 else 0,
                        aiClubWins = statsAfterOutcome.aiClubWins + if (wonByHuman && gameMode == GameMode.VS_AI && aiDifficulty == AiDifficulty.CLUB) 1 else 0,
                        aiMasterWins = statsAfterOutcome.aiMasterWins + if (wonByHuman && gameMode == GameMode.VS_AI && aiDifficulty == AiDifficulty.MASTER) 1 else 0
                    )
                }

                val (finalStats, unlockedNow) = TrophyCatalog.evaluateUnlocks(
                    stats = statsAfterOutcome,
                    lastMove = next.lastMove,
                    gameState = next,
                    mode = gameMode,
                    aiDifficulty = aiDifficulty,
                    humanColor = humanColor
                )
                playerStats = finalStats
                if (unlockedNow.isNotEmpty()) {
                    recentTrophyBanner = unlockedNow.last()
                }
            }

            // Trigger AI move when it's Black's turn in Solo vs AI mode
            LaunchedEffect(gameState.turn, gameState.status, gameMode, aiDifficulty, stateHistory.size) {
                if (gameMode == GameMode.VS_AI &&
                    gameState.status == GameStatus.IN_PROGRESS &&
                    gameState.turn != humanColor
                ) {
                    isAiThinking = true
                    val aiMove = withContext(Dispatchers.Default) {
                        ChessAi.chooseMove(gameState, aiDifficulty)
                    }
                    isAiThinking = false
                    if (aiMove != null) {
                        commitMove(aiMove)
                    }
                }
            }

            // Auto-hide trophy banner
            LaunchedEffect(recentTrophyBanner) {
                if (recentTrophyBanner != null) {
                    delay(3200)
                    recentTrophyBanner = null
                }
            }

            TZChessTheme(darkTheme = darkTheme) {
                if (screenRoute == "trophies") {
                    TrophiesScreen(
                        stats = playerStats,
                        trophies = trophies,
                        palette = palette,
                        onBack = { screenRoute = "game" }
                    )
                } else {
                    ChessGameScreen(
                        gameState = gameState,
                        selectedSquare = selectedSquare,
                        legalMovesForSelected = legalMovesForSelected,
                        gameMode = gameMode,
                        aiDifficulty = aiDifficulty,
                        isAiThinking = isAiThinking,
                        darkTheme = darkTheme,
                        flipBoard = flipBoard,
                        pendingPromotion = pendingPromotion,
                        recentTrophyBanner = recentTrophyBanner,
                        palette = palette,
                        unlockedTrophyCount = trophies.count { it.unlocked },
                        totalTrophyCount = trophies.size,
                        onSquareTapped = { tapped ->
                            if (isAiThinking || gameState.status != GameStatus.IN_PROGRESS) return@ChessGameScreen
                            if (gameMode == GameMode.VS_AI && gameState.turn != humanColor) return@ChessGameScreen

                            val currentSelected = selectedSquare
                            if (currentSelected != null) {
                                val matchingMoves = legalMovesForSelected.filter { it.to == tapped }
                                if (matchingMoves.isNotEmpty()) {
                                    if (matchingMoves.any { it.promotion != null }) {
                                        pendingPromotion = currentSelected to tapped
                                    } else {
                                        commitMove(matchingMoves.first())
                                    }
                                    return@ChessGameScreen
                                }
                            }

                            val piece = gameState.board[tapped.row][tapped.col]
                            if (piece != null && piece.color == gameState.turn) {
                                selectedSquare = tapped
                                legalMovesForSelected = ChessEngine.getLegalMovesForSquare(gameState, tapped)
                            } else {
                                selectedSquare = null
                                legalMovesForSelected = emptyList()
                            }
                        },
                        onSelectPromotion = { promoType ->
                            val pair = pendingPromotion ?: return@ChessGameScreen
                            pendingPromotion = null
                            val move = legalMovesForSelected.firstOrNull {
                                it.from == pair.first && it.to == pair.second && it.promotion == promoType
                            }
                            if (move != null) {
                                commitMove(move)
                            }
                        },
                        onDismissPromotion = {
                            pendingPromotion = null
                        },
                        onNewGame = {
                            stateHistory.clear()
                            stateHistory.add(ChessEngine.createInitialState())
                            selectedSquare = null
                            legalMovesForSelected = emptyList()
                            pendingPromotion = null
                            isAiThinking = false
                        },
                        onUndo = {
                            if (stateHistory.size > 1 && !isAiThinking) {
                                val stepsToUndo = if (gameMode == GameMode.VS_AI && stateHistory.size >= 3 && gameState.turn == humanColor) 2 else 1
                                repeat(stepsToUndo) {
                                    if (stateHistory.size > 1) {
                                        stateHistory.removeAt(stateHistory.lastIndex)
                                    }
                                }
                                selectedSquare = null
                                legalMovesForSelected = emptyList()
                            }
                        },
                        onToggleFlip = { flipBoard = !flipBoard },
                        onToggleTheme = { darkTheme = !darkTheme },
                        onChangeMode = { mode ->
                            if (mode != gameMode) {
                                gameMode = mode
                                stateHistory.clear()
                                stateHistory.add(ChessEngine.createInitialState())
                                selectedSquare = null
                                legalMovesForSelected = emptyList()
                            }
                        },
                        onChangeDifficulty = { diff ->
                            aiDifficulty = diff
                        },
                        onOpenTrophies = { screenRoute = "trophies" }
                    )
                }
            }
        }
    }

    private fun requestHighRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val modes = display?.supportedModes ?: return
            val maxMode = modes.maxByOrNull { it.refreshRate } ?: return
            if (maxMode.refreshRate >= 90f) {
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = maxMode.modeId
                }
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            @Suppress("DEPRECATION")
            val modes = windowManager.defaultDisplay.supportedModes
            @Suppress("DEPRECATION")
            val maxMode = modes.maxByOrNull { it.refreshRate } ?: return
            if (maxMode.refreshRate >= 90f) {
                @Suppress("DEPRECATION")
                window.attributes = window.attributes.apply {
                    preferredRefreshRate = maxMode.refreshRate
                }
            }
        }
    }
}
