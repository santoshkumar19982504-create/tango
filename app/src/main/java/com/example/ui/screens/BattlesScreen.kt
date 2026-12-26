package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MelaCatalog
import com.example.data.StreamMode
import com.example.data.StreamRoomUi
import com.example.ui.components.FeaturedPkBanner
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.MarigoldSaffron
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightCardElevated
import com.example.ui.theme.NightVoid
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.RaniMagenta
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BattlesScreen(
    allStreams: List<StreamRoomUi>,
    onOpenRoom: (StreamRoomUi) -> Unit,
    onStartPkChallenge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by remember { mutableStateOf("All Battles") }
    val filters = listOf("All Battles", "Trending", "Hindi", "Punjabi", "Close Match")

    val pkStreams = remember(allStreams, selectedFilter) {
        val base = allStreams.filter { it.mode == StreamMode.PK_BATTLE }
        when (selectedFilter) {
            "Trending" -> base.sortedByDescending { it.viewerCount }
            "Hindi", "Punjabi" -> base.filter { it.language.equals(selectedFilter, ignoreCase = true) }
            "Close Match" -> base.sortedBy { kotlin.math.abs(it.pkScoreA - it.pkScoreB) }
            else -> base
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightVoid),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = MarigoldSaffron,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(
                        text = "PK Battles",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Live head-to-head creator face-offs",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
            Surface(
                onClick = onStartPkChallenge,
                color = Color.Transparent,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(RaniMagenta, MarigoldSaffron)), RoundedCornerShape(50))
                    .testTag("start_pk_challenge_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Default.Videocam, null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                    Text("Battle", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }
        }

        // Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filters) { filter ->
                val selected = filter == selectedFilter
                FilterChip(
                    selected = selected,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RaniMagenta.copy(alpha = 0.25f),
                        selectedLabelColor = FestiveGold,
                        containerColor = NightCard,
                        labelColor = TextSecondary,
                    ),
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Surface(
                    color = NightCardElevated,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MarigoldSaffron.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Live PK Championship",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = FestiveGold,
                            )
                            Text(
                                text = "Send virtual gifts in any battle room to swing the live score bar and crown the winner!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Surface(
                            color = PeacockTeal.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = "${pkStreams.size}\nLIVE",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PeacockTeal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            if (pkStreams.isEmpty()) {
                item {
                    Surface(
                        color = NightCardElevated,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "No PK battles match \"$selectedFilter\" right now. Tap Battle above to host one!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            modifier = Modifier.padding(24.dp),
                        )
                    }
                }
            } else {
                items(pkStreams, key = { it.id }) { stream ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FeaturedPkBanner(room = stream, onClick = { onOpenRoom(stream) })
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${stream.city} • ${stream.language}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                            Text(
                                text = "🎁 ${MelaCatalog.formatCompactCount(stream.giftCoins)} battle coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = FestiveGold,
                            )
                        }
                    }
                }
            }
        }
    }
}
