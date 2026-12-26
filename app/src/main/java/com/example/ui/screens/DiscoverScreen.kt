package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MelaCatalog
import com.example.data.StreamMode
import com.example.data.StreamRoomUi
import com.example.ui.components.AudioPartyCard
import com.example.ui.components.CoinPill
import com.example.ui.components.FeaturedPkBanner
import com.example.ui.components.StreamGridCard
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.MarigoldSaffron
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightCardElevated
import com.example.ui.theme.NightOutline
import com.example.ui.theme.NightVoid
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.RaniMagenta
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DiscoverScreen(
    streams: List<StreamRoomUi>,
    allStreams: List<StreamRoomUi>,
    selectedCategory: String,
    selectedLanguage: String,
    searchQuery: String,
    coinsBalance: Long,
    onSelectCategory: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenRoom: (StreamRoomUi) -> Unit,
    onOpenWallet: () -> Unit,
    onOpenGoLive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchExpanded by remember { mutableStateOf(false) }
    var langExpanded by remember { mutableStateOf(false) }

    val featuredPk = remember(allStreams) {
        allStreams.firstOrNull { it.mode == StreamMode.PK_BATTLE }
    }
    val audioParties = remember(allStreams) {
        allStreams.filter { it.mode == StreamMode.AUDIO_PARTY }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightVoid),
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(RaniMagenta, MarigoldSaffron))),
                )
                Text(
                    text = "Mela Live",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                CoinPill(coins = coinsBalance, onClick = onOpenWallet)
                IconButton(
                    onClick = { langExpanded = !langExpanded },
                    modifier = Modifier.testTag("language_filter_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = "Filter by Indian language",
                        tint = if (selectedLanguage != "All") PeacockTeal else TextSecondary,
                    )
                }
                IconButton(
                    onClick = {
                        searchExpanded = !searchExpanded
                        if (!searchExpanded) onSearchChange("")
                    },
                    modifier = Modifier.testTag("discover_search_button"),
                ) {
                    Icon(
                        imageVector = if (searchExpanded) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Search live streams",
                        tint = TextPrimary,
                    )
                }
            }
        }

        // Expandable Search Bar
        AnimatedVisibility(visible = searchExpanded) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search creators, cities, Hindi, Punjabi...") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = NightCard,
                    unfocusedContainerColor = NightCard,
                    focusedBorderColor = RaniMagenta,
                    unfocusedBorderColor = NightOutline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("discover_search_input"),
            )
        }

        // Expandable Language Filter Row
        AnimatedVisibility(visible = langExpanded) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(listOf("All") + MelaCatalog.indianLanguages) { lang ->
                    val selected = lang == selectedLanguage
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLanguage(lang) },
                        label = { Text(lang) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PeacockTeal.copy(alpha = 0.25f),
                            selectedLabelColor = PeacockTeal,
                            containerColor = NightCard,
                            labelColor = TextSecondary,
                        ),
                    )
                }
            }
        }

        // Category Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(MelaCatalog.categories) { category ->
                val isSelected = category == selectedCategory
                Surface(
                    onClick = { onSelectCategory(category) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) Color.Transparent else NightCard,
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (isSelected) Color.Transparent else NightOutline.copy(alpha = 0.7f),
                            RoundedCornerShape(50),
                        )
                        .background(
                            brush = if (isSelected) {
                                Brush.horizontalGradient(listOf(RaniMagenta, MarigoldSaffron))
                            } else {
                                Brush.horizontalGradient(listOf(NightCard, NightCard))
                            },
                            shape = RoundedCornerShape(50),
                        )
                        .testTag("category_chip_${category.lowercase().replace(" ", "_")}"),
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) TextPrimary else TextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }
        }

        // Main Discovery Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 164.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (featuredPk != null && selectedCategory in listOf("For You", "Popular", "PK Battles") && searchQuery.isBlank()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    FeaturedPkBanner(
                        room = featuredPk,
                        onClick = { onOpenRoom(featuredPk) },
                    )
                }
            }

            if (audioParties.isNotEmpty() && selectedCategory in listOf("For You", "Audio Party") && searchQuery.isBlank()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Audio Party Rooms",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Open Mic",
                                style = MaterialTheme.typography.labelMedium,
                                color = PeacockTeal,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(audioParties) { party ->
                                AudioPartyCard(room = party, onClick = { onOpenRoom(party) })
                            }
                        }
                    }
                }
            }

            // Section Heading
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (selectedLanguage == "All") "$selectedCategory Live" else "$selectedLanguage Streams",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "${streams.size} live now",
                        style = MaterialTheme.typography.labelMedium,
                        color = FestiveGold,
                    )
                }
            }

            if (streams.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        color = NightCardElevated,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = null,
                                tint = RaniMagenta,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "No matching streams live right now",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Try clearing filters or start your own live show!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                            )
                            Spacer(Modifier.height(16.dp))
                            Surface(
                                onClick = onOpenGoLive,
                                color = RaniMagenta,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "Start Going Live",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                items(streams, key = { it.id }) { room ->
                    StreamGridCard(
                        room = room,
                        onClick = { onOpenRoom(room) },
                    )
                }
            }
        }
    }
}
