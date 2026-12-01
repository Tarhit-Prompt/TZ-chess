package com.tzchess.app.trophies

import androidx.compose.runtime.Immutable
import com.tzchess.app.engine.AiDifficulty
import com.tzchess.app.engine.ChessMove
import com.tzchess.app.engine.GameMode
import com.tzchess.app.engine.GameState
import com.tzchess.app.engine.PieceColor

@Immutable
data class Trophy(
    val id: String,
    val title: String,
    val subtitle: String,
    val tier: TrophyTier,
    val unlocked: Boolean = false
)

enum class TrophyTier(val label: String) {
    BRONZE("Bronze"),
    SILVER("Silver"),
    GOLD("Gold"),
    PLATINUM("Platinum")
}

@Immutable
data class PlayerStats(
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val aiCasualWins: Int = 0,
    val aiClubWins: Int = 0,
    val aiMasterWins: Int = 0,
    val totalCaptures: Int = 0,
    val totalCastles: Int = 0,
    val totalPromotions: Int = 0,
    val unlockedIds: Set<String> = emptySet()
)

object TrophyCatalog {
    val all: List<Trophy> = listOf(
        Trophy(
            id = "first_move",
            title = "Opening Gambit",
            subtitle = "Complete your first recorded move in TZ Chess.",
            tier = TrophyTier.BRONZE
        ),
        Trophy(
            id = "first_victory",
            title = "First Crown",
            subtitle = "Win a match by checkmate.",
            tier = TrophyTier.BRONZE
        ),
        Trophy(
            id = "castle_craft",
            title = "Fortress Protocol",
            subtitle = "Execute a castling maneuver in any game.",
            tier = TrophyTier.BRONZE
        ),
        Trophy(
            id = "promotion_ace",
            title = "Ascension",
            subtitle = "Promote a pawn to a higher rank piece.",
            tier = TrophyTier.SILVER
        ),
        Trophy(
            id = "club_victor",
            title = "Club Standard",
            subtitle = "Defeat the Club AI opponent.",
            tier = TrophyTier.SILVER
        ),
        Trophy(
            id = "tactician_ten",
            title = "Precision Striker",
            subtitle = "Capture 10 opposing pieces across matches.",
            tier = TrophyTier.SILVER
        ),
        Trophy(
            id = "five_wins",
            title = "Steady Hand",
            subtitle = "Win 5 total games.",
            tier = TrophyTier.GOLD
        ),
        Trophy(
            id = "master_victor",
            title = "Grand Minimalist",
            subtitle = "Defeat the Master AI opponent.",
            tier = TrophyTier.PLATINUM
        )
    )

    fun evaluateUnlocks(
        stats: PlayerStats,
        lastMove: ChessMove?,
        gameState: GameState,
        mode: GameMode,
        aiDifficulty: AiDifficulty,
        humanColor: PieceColor
    ): Pair<PlayerStats, List<Trophy>> {
        var updatedCaptures = stats.totalCaptures
        var updatedCastles = stats.totalCastles
        var updatedPromotions = stats.totalPromotions

        if (lastMove != null) {
            if (lastMove.captured != null || lastMove.isEnPassant) updatedCaptures += 1
            if (lastMove.isCastlingKingside || lastMove.isCastlingQueenside) updatedCastles += 1
            if (lastMove.promotion != null) updatedPromotions += 1
        }

        val unlocked = stats.unlockedIds.toMutableSet()
        if (stats.gamesPlayed >= 1 || gameState.moveHistory.isNotEmpty()) {
            unlocked.add("first_move")
        }
        if (updatedCastles >= 1) unlocked.add("castle_craft")
        if (updatedPromotions >= 1) unlocked.add("promotion_ace")
        if (updatedCaptures >= 10) unlocked.add("tactician_ten")
        if (stats.wins >= 1) unlocked.add("first_victory")
        if (stats.wins >= 5) unlocked.add("five_wins")
        if (stats.aiClubWins >= 1) unlocked.add("club_victor")
        if (stats.aiMasterWins >= 1) unlocked.add("master_victor")

        val newlyUnlocked = all.filter { it.id !in stats.unlockedIds && it.id in unlocked }

        val updatedStats = stats.copy(
            totalCaptures = updatedCaptures,
            totalCastles = updatedCastles,
            totalPromotions = updatedPromotions,
            unlockedIds = unlocked
        )
        return updatedStats to newlyUnlocked
    }
}
