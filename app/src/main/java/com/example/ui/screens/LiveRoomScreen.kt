package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessageDoc
import com.example.data.GiftItem
import com.example.data.MelaCatalog
import com.example.data.MessageType
import com.example.data.StreamMode
import com.example.data.StreamRoomUi
import com.example.ui.GiftBannerEvent
import com.example.ui.components.FloatingHeartsCanvas
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MelaDrawableImage
import com.example.ui.components.PkScoreBar
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MarigoldSaffron
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightVoid
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.RaniMagenta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LiveRoomScreen(
    room: StreamRoomUi,
    messages: List<ChatMessageDoc>,
    isFollowing: Boolean,
    isHost: Boolean,
    coinsBalance: Long,
    heartBurstCount: Long,
    giftBanner: GiftBannerEvent?,
    isBusy: Boolean,
    onToggleFollow: () -> Unit,
    onSendChat: (String) -> Unit,
    onSendLike: () -> Unit,
    onSendGift: (GiftItem) -> Unit,
    onOpenWallet: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    var chatInput by remember { mutableStateOf("") }
    var showGiftSheet by remember { mutableStateOf(false) }
    var micMuted by remember { mutableStateOf(false) }
    var joinedSeatIndex by remember { mutableIntStateOf(-1) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightVoid),
    ) {
        // Stage Background by Stream Mode
        when (room.mode) {
            StreamMode.PK_BATTLE -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    MelaDrawableImage(
                        avatarKey = room.avatarKey,
                        contentDescription = room.hostName,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(FestiveGold),
                    )
                    MelaDrawableImage(
                        avatarKey = room.secondaryAvatarKey ?: "dance",
                        contentDescription = room.pkOpponentName ?: "Challenger",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
            StreamMode.AUDIO_PARTY -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1F0C38), Color(0xFF0E1B2A), NightVoid)
                            )
                        )
                )
            }
            StreamMode.SOLO -> {
                MelaDrawableImage(
                    avatarKey = room.avatarKey,
                    contentDescription = room.hostName,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Top & Bottom Dark Scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NightVoid.copy(alpha = 0.72f),
                        0.28f to Color.Transparent,
                        0.58f to NightVoid.copy(alpha = 0.3f),
                        1.0f to NightVoid.copy(alpha = 0.92f),
                    )
                )
        )

        // Floating Hearts Overlay (right edge)
        FloatingHeartsCanvas(
            burstCount = heartBurstCount,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(120.dp)
                .height(340.dp)
                .padding(bottom = 84.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Host & Viewer Bar
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Host Pill
                    Surface(
                        color = NightVoid.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f, fill = false),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MelaDrawableImage(
                                avatarKey = room.avatarKey,
                                contentDescription = room.hostName,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, FestiveGold, CircleShape),
                            )
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = room.hostName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (room.verifiedCreator) VerifiedBadge(12.dp)
                                }
                                Text(
                                    text = "${room.city} • ${MelaCatalog.formatCompactCount(room.likesCount)} ❤",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FestiveGold,
                                )
                            }
                            if (!isHost) {
                                Surface(
                                    onClick = onToggleFollow,
                                    color = if (isFollowing) NightCard else RaniMagenta,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("room_follow_button"),
                                ) {
                                    Text(
                                        text = if (isFollowing) "✓" else "Follow",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            color = NightVoid.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Default.Visibility, null, tint = TextPrimary, modifier = Modifier.size(13.dp))
                                Text(
                                    text = MelaCatalog.formatCompactCount(room.viewerCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                )
                            }
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(NightVoid.copy(alpha = 0.6f))
                                .testTag("live_room_close_button"),
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close live room", tint = TextPrimary)
                        }
                    }
                }

                // Secondary Status Strip (Gift Coins / Host Badge / Live Tag)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LivePulseBadge(
                        label = if (isHost) "HOST LIVE" else if (room.mode == StreamMode.PK_BATTLE) "PK BATTLE" else "LIVE",
                        accentColor = if (isHost) PeacockTeal else RaniMagenta,
                    )
                    Surface(
                        color = NightVoid.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = "🎁 ${MelaCatalog.formatCompactCount(room.giftCoins)} coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = FestiveGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = NightVoid.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = room.language,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                // PK Scoreboard if PK Battle Mode
                if (room.mode == StreamMode.PK_BATTLE) {
                    Surface(
                        color = NightVoid.copy(alpha = 0.68f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, FestiveGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("⚔ PK BATTLE", style = MaterialTheme.typography.labelMedium, color = FestiveGold)
                                Text("Gift to boost ${room.hostName.substringBefore(" ")}!", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Spacer(Modifier.height(6.dp))
                            PkScoreBar(
                                scoreA = room.pkScoreA,
                                scoreB = room.pkScoreB,
                                leftLabel = room.hostName.substringBefore(" "),
                                rightLabel = (room.pkOpponentName ?: "Rival").substringBefore(" "),
                            )
                        }
                    }
                }

                // Animated Gift Celebration Banner
                AnimatedVisibility(
                    visible = giftBanner != null,
                    enter = slideInHorizontally { -it } + fadeIn(),
                    exit = slideOutHorizontally { it } + fadeOut(),
                ) {
                    if (giftBanner != null) {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(RaniMagenta.copy(alpha = 0.92f), MarigoldSaffron.copy(alpha = 0.85f), Color.Transparent)
                                    ),
                                    RoundedCornerShape(50),
                                )
                                .border(1.dp, FestiveGold, RoundedCornerShape(50)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(text = giftBanner.gift.emoji, fontSize = 26.sp)
                                Column {
                                    Text(
                                        text = "${giftBanner.senderName} sent ${giftBanner.gift.name}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = "+${giftBanner.gift.coins} coins to ${giftBanner.receiverName}!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FestiveGold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Center 8-seat Audio Party Grid (only in AUDIO_PARTY mode)
            if (room.mode == StreamMode.AUDIO_PARTY) {
                AudioPartySeatsGrid(
                    hostName = room.hostName,
                    joinedSeatIndex = joinedSeatIndex,
                    onSeatClick = { idx ->
                        joinedSeatIndex = if (joinedSeatIndex == idx) -1 else idx
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Bottom Chat & Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Live Chat List
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(190.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(messages, key = { it.id.ifBlank { it.body + it.senderName + (it.createdAt?.seconds ?: 0L) } }) { msg ->
                        ChatBubbleRow(msg)
                    }
                }

                // Quick Reaction Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf("Namaste 🙏", "Waah! 🔥", "Superb! 👏", "❤️❤️").forEach { reaction ->
                        Surface(
                            onClick = { onSendChat(reaction) },
                            color = NightVoid.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, TextPrimary.copy(alpha = 0.2f), RoundedCornerShape(50)),
                        ) {
                            Text(
                                text = reaction,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                // Input & Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it.take(300) },
                        placeholder = { Text("Say something nice...", color = TextSecondary, maxLines = 1) },
                        singleLine = true,
                        trailingIcon = {
                            if (chatInput.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        onSendChat(chatInput)
                                        chatInput = ""
                                    },
                                    modifier = Modifier.testTag("room_send_chat_button"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, "Send message", tint = FestiveGold)
                                }
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NightVoid.copy(alpha = 0.72f),
                            unfocusedContainerColor = NightVoid.copy(alpha = 0.62f),
                            focusedBorderColor = RaniMagenta,
                            unfocusedBorderColor = TextPrimary.copy(alpha = 0.25f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("room_chat_input"),
                    )

                    if (isHost) {
                        IconButton(
                            onClick = { micMuted = !micMuted },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (micMuted) LiveCrimson else PeacockTeal),
                        ) {
                            Icon(
                                imageVector = if (micMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Toggle microphone",
                                tint = NightVoid,
                            )
                        }
                    }

                    // Gift Button
                    IconButton(
                        onClick = { showGiftSheet = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RaniMagenta, MarigoldSaffron)))
                            .testTag("open_gift_picker_button"),
                    ) {
                        Icon(Icons.Default.CardGiftcard, "Send virtual gift", tint = TextPrimary)
                    }

                    // Like / Heart Burst Button
                    IconButton(
                        onClick = onSendLike,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NightVoid.copy(alpha = 0.72f))
                            .border(1.dp, RaniMagenta, CircleShape)
                            .testTag("room_like_button"),
                    ) {
                        Icon(Icons.Default.Favorite, "Send heart", tint = RaniMagenta)
                    }

                    // Share Button
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Watch ${room.hostName} live on Mela Live: \"${room.title}\" (${room.city})",
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Live Stream"))
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NightVoid.copy(alpha = 0.72f)),
                    ) {
                        Icon(Icons.Default.Share, "Share live stream", tint = TextPrimary)
                    }
                }
            }
        }
    }

    if (showGiftSheet) {
        GiftPickerSheet(
            coinsBalance = coinsBalance,
            receiverName = room.hostName,
            isBusy = isBusy,
            onSelectGift = { gift ->
                onSendGift(gift)
                showGiftSheet = false
            },
            onOpenWallet = {
                showGiftSheet = false
                onOpenWallet()
            },
            onDismiss = { showGiftSheet = false },
        )
    }
}

@Composable
private fun ChatBubbleRow(msg: ChatMessageDoc) {
    val type = MessageType.fromWire(msg.msgType)
    val bgColor = when (type) {
        MessageType.GIFT -> MarigoldSaffron.copy(alpha = 0.28f)
        MessageType.SYSTEM -> PeacockTeal.copy(alpha = 0.22f)
        MessageType.CHAT -> NightVoid.copy(alpha = 0.56f)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        modifier = if (type == MessageType.GIFT) {
            Modifier.border(1.dp, FestiveGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        } else {
            Modifier
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (type != MessageType.SYSTEM) {
                Surface(
                    color = RaniMagenta.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = "${msg.senderLevel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }
            Text(
                text = if (type == MessageType.SYSTEM) msg.body else "${msg.senderName}: ${msg.body}",
                style = MaterialTheme.typography.bodySmall,
                color = if (type == MessageType.GIFT) FestiveGold else TextPrimary,
            )
        }
    }
}

@Composable
private fun AudioPartySeatsGrid(
    hostName: String,
    joinedSeatIndex: Int,
    onSeatClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val seats = listOf(
        Triple(hostName.substringBefore(" "), "bollywood", true),
        Triple("Riya", "dance", true),
        Triple("Kabir", "pk_dj", true),
        Triple("Aman", "podcast", false),
        Triple("Meera", "bollywood", true),
        Triple("Seat 6", "", false),
        Triple("Seat 7", "", false),
        Triple("Seat 8", "", false),
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(NightVoid.copy(alpha = 0.45f))
            .border(1.dp, PeacockTeal.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.GraphicEq, null, tint = PeacockTeal, modifier = Modifier.size(18.dp))
                Text("Live Audio Party • 8 Seats", style = MaterialTheme.typography.titleSmall, color = PeacockTeal)
            }
            Text("Tap open seat", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        seats.chunked(4).forEachIndexed { rowIdx, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                row.forEachIndexed { colIdx, (name, avatarKey, speaking) ->
                    val seatIdx = rowIdx * 4 + colIdx
                    val isUserHere = seatIdx == joinedSeatIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = avatarKey.isEmpty() || isUserHere) { onSeatClick(seatIdx) },
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(NightCard)
                                .border(
                                    2.dp,
                                    when {
                                        isUserHere -> FestiveGold
                                        speaking -> PeacockTeal
                                        else -> Color.White.copy(alpha = 0.25f)
                                    },
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (avatarKey.isNotEmpty()) {
                                MelaDrawableImage(
                                    avatarKey = avatarKey,
                                    contentDescription = name,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = if (isUserHere) "Your seat" else "Join seat",
                                    tint = if (isUserHere) FestiveGold else TextSecondary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isUserHere) "You" else name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUserHere) FestiveGold else TextPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
