package com.tzchess.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tzchess.app.trophies.PlayerStats
import com.tzchess.app.trophies.Trophy
import com.tzchess.app.trophies.TrophyTier
import com.tzchess.app.ui.theme.TzBoardPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrophiesScreen(
    stats: PlayerStats,
    trophies: List<Trophy>,
    palette: TzBoardPalette,
    onBack: () -> Unit
) {
    val unlockedCount = trophies.count { it.unlocked }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trophies", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(1.dp, palette.borderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "COLLECTION PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$unlockedCount of ${trophies.size} Trophies Earned",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatBlock(label = "PLAYED", value = stats.gamesPlayed.toString(), palette = palette)
                            StatBlock(label = "WINS", value = stats.wins.toString(), palette = palette)
                            StatBlock(label = "CAPTURES", value = stats.totalCaptures.toString(), palette = palette)
                            StatBlock(label = "MASTER AI", value = stats.aiMasterWins.toString(), palette = palette)
                        }
                    }
                }
            }

            items(trophies, key = { it.id }) { trophy ->
                TrophyCard(trophy = trophy, palette = palette)
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String, palette: TzBoardPalette) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
    }
}

@Composable
private fun TrophyCard(trophy: Trophy, palette: TzBoardPalette) {
    val tierTint = when (trophy.tier) {
        TrophyTier.BRONZE -> androidx.compose.ui.graphics.Color(0xFF9C6B43)
        TrophyTier.SILVER -> androidx.compose.ui.graphics.Color(0xFF8C96A4)
        TrophyTier.GOLD -> androidx.compose.ui.graphics.Color(0xFFC59B27)
        TrophyTier.PLATINUM -> androidx.compose.ui.graphics.Color(0xFF5A8F9E)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (trophy.unlocked) palette.surfaceElevated else palette.surfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (trophy.unlocked) tierTint.copy(alpha = 0.65f) else palette.borderHairline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (trophy.unlocked) tierTint.copy(alpha = 0.16f) else palette.borderHairline.copy(alpha = 0.45f),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = if (trophy.unlocked) Icons.Filled.EmojiEvents else Icons.Outlined.Lock,
                    contentDescription = trophy.title,
                    tint = if (trophy.unlocked) tierTint else palette.textMuted,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = trophy.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (trophy.unlocked) MaterialTheme.colorScheme.onSurface else palette.textMuted
                    )
                    Text(
                        text = trophy.tier.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (trophy.unlocked) tierTint else palette.textMuted
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = trophy.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted
                )
            }
        }
    }
}
