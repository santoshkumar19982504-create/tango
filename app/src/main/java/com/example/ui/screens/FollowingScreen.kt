package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CoinTransaction
import com.example.data.FollowRecord
import com.example.data.StreamRoomUi
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MelaDrawableImage
import com.example.ui.theme.EmeraldLive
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
fun FollowingScreen(
    follows: List<FollowRecord>,
    allStreams: List<StreamRoomUi>,
    transactions: List<CoinTransaction>,
    onOpenRoom: (StreamRoomUi) -> Unit,
    onUnfollow: (FollowRecord) -> Unit,
    onExploreLive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Following (${follows.size})", "Activity (${transactions.size})")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightVoid),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = "Following & Inbox",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
            Text(
                text = "Your favorite creators, live alerts, and gifts",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }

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
                        .testTag("following_tab_$idx"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 12.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) TextPrimary else TextSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (selectedTab == 0) {
            if (follows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        color = NightCardElevated,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = RaniMagenta,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "No followed creators yet",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Follow singers, dancers, and PK stars to jump right into their live rooms.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                            Spacer(Modifier.height(18.dp))
                            Surface(
                                onClick = onExploreLive,
                                color = RaniMagenta,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "Discover Live Stars",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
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
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .border(
                                                2.dp,
                                                if (liveRoom != null) RaniMagenta else NightOutline,
                                                CircleShape,
                                            ),
                                    )
                                    if (liveRoom != null) {
                                        LivePulseBadge(
                                            label = "LIVE",
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter),
                                        )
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
                                            Icon(
                                                Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = TextPrimary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "Watch",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextPrimary,
                                            )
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
        } else {
            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Your gifts, daily bonuses, and coin updates will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(transactions, key = { it.id.ifBlank { it.title + it.createdAt?.seconds } }) { tx ->
                        val isCredit = tx.direction == "CREDIT"
                        Surface(
                            color = NightCard,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, NightOutline.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCredit) EmeraldLive.copy(alpha = 0.16f)
                                            else RaniMagenta.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (isCredit) Icons.Default.MonetizationOn else Icons.Default.CardGiftcard,
                                        contentDescription = null,
                                        tint = if (isCredit) FestiveGold else RaniMagenta,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tx.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!tx.targetName.isNullOrBlank()) {
                                        Text(
                                            text = "To ${tx.targetName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                                Text(
                                    text = "${if (isCredit) "+" else "-"}${tx.coinsAmount}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCredit) EmeraldLive else MarigoldSaffron,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
