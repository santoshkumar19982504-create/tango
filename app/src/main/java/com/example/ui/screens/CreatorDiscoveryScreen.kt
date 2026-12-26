package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FollowRecord
import com.example.data.LeaderboardEntry
import com.example.data.MelaCatalog
import com.example.data.StreamRoomUi
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MelaDrawableImage
import com.example.ui.components.VerifiedBadge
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
fun CreatorDiscoveryScreen(
    allStreams: List<StreamRoomUi>,
    follows: List<FollowRecord>,
    followedIds: Set<String>,
    onOpenRoom: (StreamRoomUi) -> Unit,
    onToggleFollow: (LeaderboardEntry) -> Unit,
    onUnfollow: (FollowRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("All Cities") }
    val tabs = listOf("Top Creators", "Following (${follows.size})", "Top Gifters")

    val cityOptions = remember { listOf("All Cities") + MelaCatalog.indianCities.take(6) }

    val filteredCreators = remember(searchQuery, selectedCity) {
        MelaCatalog.creatorLeaderboard.filter { entry ->
            val cityMatch = selectedCity == "All Cities" || entry.city.equals(selectedCity, ignoreCase = true)
            val q = searchQuery.trim()
            val queryMatch = q.isEmpty() ||
                entry.name.contains(q, ignoreCase = true) ||
                entry.city.contains(q, ignoreCase = true) ||
                entry.category.contains(q, ignoreCase = true) ||
                entry.language.contains(q, ignoreCase = true)
            cityMatch && queryMatch
        }
    }

    val filteredGifters = remember(searchQuery, selectedCity) {
        MelaCatalog.gifterLeaderboard.filter { entry ->
            val cityMatch = selectedCity == "All Cities" || entry.city.equals(selectedCity, ignoreCase = true)
            val q = searchQuery.trim()
            val queryMatch = q.isEmpty() ||
                entry.name.contains(q, ignoreCase = true) ||
                entry.city.contains(q, ignoreCase = true) ||
                entry.language.contains(q, ignoreCase = true)
            cityMatch && queryMatch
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
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Explore,
                contentDescription = null,
                tint = PeacockTeal,
                modifier = Modifier.size(28.dp),
            )
            Column {
                Text(
                    text = "Creator Discovery",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
                Text(
                    text = "Find rising Indian stars, singers, dancers & VIP fans",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search creators, Mumbai, Punjabi, Dance...") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextSecondary)
                    }
                }
            },
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = NightCard,
                unfocusedContainerColor = NightCard,
                focusedBorderColor = PeacockTeal,
                unfocusedBorderColor = NightOutline,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("creator_search_input"),
        )

        Spacer(Modifier.height(10.dp))

        // Segmented Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(50))
                .background(NightCard)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = selectedTab == idx
                Surface(
                    onClick = { selectedTab = idx },
                    color = Color.Transparent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            brush = if (active) {
                                Brush.horizontalGradient(listOf(RaniMagenta, MarigoldSaffron))
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                            shape = RoundedCornerShape(50),
                        )
                        .testTag("creator_tab_$idx"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 11.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (active) TextPrimary else TextSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // City filter chips (for Top Creators & Top Gifters)
        if (selectedTab != 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(cityOptions) { city ->
                    val selected = city == selectedCity
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCity = city },
                        label = { Text(city) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PeacockTeal.copy(alpha = 0.25f),
                            selectedLabelColor = PeacockTeal,
                            containerColor = NightCard,
                            labelColor = TextSecondary,
                        ),
                    )
                }
            }
        } else {
            Spacer(Modifier.height(10.dp))
        }

        when (selectedTab) {
            0 -> CreatorLeaderboardList(
                entries = filteredCreators,
                allStreams = allStreams,
                followedIds = followedIds,
                showFollowButton = true,
                unitLabel = "pts",
                onOpenRoom = onOpenRoom,
                onToggleFollow = onToggleFollow,
            )
            1 -> FollowingCreatorsList(
                follows = follows,
                allStreams = allStreams,
                onOpenRoom = onOpenRoom,
                onUnfollow = onUnfollow,
                onBrowseCreators = { selectedTab = 0 },
            )
            else -> CreatorLeaderboardList(
                entries = filteredGifters,
                allStreams = allStreams,
                followedIds = followedIds,
                showFollowButton = false,
                unitLabel = "coins",
                onOpenRoom = onOpenRoom,
                onToggleFollow = onToggleFollow,
            )
        }
    }
}

@Composable
private fun CreatorLeaderboardList(
    entries: List<LeaderboardEntry>,
    allStreams: List<StreamRoomUi>,
    followedIds: Set<String>,
    showFollowButton: Boolean,
    unitLabel: String,
    onOpenRoom: (StreamRoomUi) -> Unit,
    onToggleFollow: (LeaderboardEntry) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (entries.size >= 3) {
            item {
                CreatorPodiumRow(
                    topThree = entries.take(3),
                    unitLabel = unitLabel,
                    allStreams = allStreams,
                    onOpenRoom = onOpenRoom,
                )
                Spacer(Modifier.height(4.dp))
            }
        }

        if (entries.isEmpty()) {
            item {
                Surface(
                    color = NightCardElevated,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                ) {
                    Text(
                        text = "No creators match your search or city filter yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            }
        } else {
            val listItems = if (entries.size >= 3) entries.drop(3) else entries
            items(listItems, key = { it.creatorId }) { entry ->
                val isFollowing = followedIds.contains(entry.creatorId)
                val liveRoom = allStreams.firstOrNull {
                    it.hostId == entry.creatorId || it.hostName.equals(entry.name, ignoreCase = true)
                }
                Surface(
                    color = NightCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (liveRoom != null) RaniMagenta.copy(alpha = 0.45f) else NightOutline.copy(alpha = 0.55f),
                            RoundedCornerShape(16.dp),
                        )
                        .clickable(enabled = liveRoom != null) {
                            if (liveRoom != null) onOpenRoom(liveRoom)
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "#${entry.rank}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextSecondary,
                            modifier = Modifier.width(26.dp),
                        )
                        Box {
                            MelaDrawableImage(
                                avatarKey = entry.avatarKey,
                                contentDescription = entry.name,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(
                                        1.5.dp,
                                        if (liveRoom != null) RaniMagenta else NightOutline,
                                        CircleShape,
                                    ),
                            )
                            if (liveRoom != null) {
                                LivePulseBadge(
                                    label = "LIVE",
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = entry.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (entry.verified) VerifiedBadge(13.dp)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "${entry.city} • ${entry.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (showFollowButton) {
                            Surface(
                                onClick = { onToggleFollow(entry) },
                                color = if (isFollowing) NightCardElevated else RaniMagenta,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (isFollowing) PeacockTeal else Color.Transparent,
                                        RoundedCornerShape(50),
                                    )
                                    .testTag("follow_creator_${entry.creatorId}"),
                            ) {
                                Text(
                                    text = if (isFollowing) "Following" else "Follow",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isFollowing) PeacockTeal else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        } else {
                            Text(
                                text = "${MelaCatalog.formatCompactCount(entry.score)} $unitLabel",
                                style = MaterialTheme.typography.labelLarge,
                                color = FestiveGold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatorPodiumRow(
    topThree: List<LeaderboardEntry>,
    unitLabel: String,
    allStreams: List<StreamRoomUi>,
    onOpenRoom: (StreamRoomUi) -> Unit,
) {
    val silver = Color(0xFFD9E2EC)
    val bronze = Color(0xFFE09F67)
    val order = listOf(topThree[1] to silver, topThree[0] to FestiveGold, topThree[2] to bronze)
    Surface(
        color = NightCardElevated,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, FestiveGold.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            order.forEach { (entry, ringColor) ->
                val isFirst = entry.rank == 1
                val liveRoom = allStreams.firstOrNull {
                    it.hostId == entry.creatorId || it.hostName.equals(entry.name, ignoreCase = true)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = liveRoom != null) {
                            if (liveRoom != null) onOpenRoom(liveRoom)
                        },
                ) {
                    Text(
                        text = if (isFirst) "👑 #1" else "#${entry.rank}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ringColor,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box {
                        MelaDrawableImage(
                            avatarKey = entry.avatarKey,
                            contentDescription = entry.name,
                            modifier = Modifier
                                .size(if (isFirst) 74.dp else 58.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, ringColor, CircleShape),
                        )
                        if (liveRoom != null) {
                            LivePulseBadge(
                                label = "LIVE",
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = entry.name.substringBefore(" "),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${MelaCatalog.formatCompactCount(entry.score)} $unitLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = ringColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun FollowingCreatorsList(
    follows: List<FollowRecord>,
    allStreams: List<StreamRoomUi>,
    onOpenRoom: (StreamRoomUi) -> Unit,
    onUnfollow: (FollowRecord) -> Unit,
    onBrowseCreators: () -> Unit,
) {
    if (follows.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = NightCardElevated,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = PeacockTeal,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Not following anyone yet", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Follow Indian singers, dancers, and PK stars to jump right into their live rooms.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        onClick = onBrowseCreators,
                        color = RaniMagenta,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = "Explore Top Creators",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(follows, key = { it.creatorId }) { follow ->
                val liveRoom = allStreams.firstOrNull {
                    it.hostId == follow.creatorId || it.hostName.equals(follow.creatorName, ignoreCase = true)
                }
                Surface(
                    color = NightCard,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (liveRoom != null) RaniMagenta.copy(alpha = 0.5f) else NightOutline.copy(alpha = 0.5f),
                            RoundedCornerShape(18.dp),
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box {
                            MelaDrawableImage(
                                avatarKey = follow.creatorAvatarKey,
                                contentDescription = follow.creatorName,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, if (liveRoom != null) RaniMagenta else NightOutline, CircleShape),
                            )
                            if (liveRoom != null) {
                                LivePulseBadge(label = "LIVE", modifier = Modifier.align(Alignment.BottomCenter))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = follow.creatorName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${follow.creatorCity} • ${follow.creatorCategory}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        if (liveRoom != null) {
                            Surface(
                                onClick = { onOpenRoom(liveRoom) },
                                color = RaniMagenta,
                                shape = RoundedCornerShape(50),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Default.PlayArrow, null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                                    Text("Watch", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                }
                            }
                        } else {
                            Surface(
                                onClick = { onUnfollow(follow) },
                                color = NightCardElevated,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.dp, NightOutline, RoundedCornerShape(50)),
                            ) {
                                Text(
                                    text = "Following",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PeacockTeal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
