package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.MelaCatalog
import com.example.data.StreamMode
import com.example.data.StreamRoomUi
import com.example.data.avatarKeyToDrawable
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MarigoldSaffron
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightCardElevated
import com.example.ui.theme.NightOutline
import com.example.ui.theme.NightVoid
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.RaniMagenta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MelaDrawableImage(
    avatarKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val resId = avatarKeyToDrawable(avatarKey)
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun LivePulseBadge(
    label: String = "LIVE",
    accentColor: Color = LiveCrimson,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )
    Surface(
        color = accentColor,
        shape = RoundedCornerShape(50),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(pulse)
                    .clip(CircleShape)
                    .background(TextPrimary),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary,
            )
        }
    }
}

@Composable
fun CoinPill(
    coins: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = NightCardElevated,
        shape = RoundedCornerShape(50),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, FestiveGold.copy(alpha = 0.55f), RoundedCornerShape(50))
            .testTag("coin_balance_pill"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Default.MonetizationOn,
                contentDescription = "Mela Coins",
                tint = FestiveGold,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = MelaCatalog.formatCompactCount(coins.toInt()),
                style = MaterialTheme.typography.labelLarge,
                color = FestiveGold,
            )
        }
    }
}

@Composable
fun VerifiedBadge(size: Dp = 14.dp) {
    Icon(
        imageVector = Icons.Default.Verified,
        contentDescription = "Verified creator",
        tint = PeacockTeal,
        modifier = Modifier.size(size),
    )
}

@Composable
fun PkScoreBar(
    scoreA: Int,
    scoreB: Int,
    leftLabel: String,
    rightLabel: String,
    modifier: Modifier = Modifier,
) {
    val total = (scoreA + scoreB).coerceAtLeast(1)
    val ratioA = (scoreA.toFloat() / total.toFloat()).coerceIn(0.12f, 0.88f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(NightVoid),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(ratioA)
                    .background(Brush.horizontalGradient(listOf(RaniMagenta, MarigoldSaffron))),
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f - ratioA)
                    .background(Brush.horizontalGradient(listOf(PeacockTeal, Color(0xFF3E7BFF)))),
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "$leftLabel • ${MelaCatalog.formatCompactCount(scoreA)}",
                style = MaterialTheme.typography.labelSmall,
                color = MarigoldSaffron,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${MelaCatalog.formatCompactCount(scoreB)} • $rightLabel",
                style = MaterialTheme.typography.labelSmall,
                color = PeacockTeal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun FeaturedPkBanner(
    room: StreamRoomUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(212.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(
                1.5.dp,
                Brush.horizontalGradient(listOf(RaniMagenta, MarigoldSaffron, PeacockTeal)),
                RoundedCornerShape(22.dp),
            )
            .clickable(onClick = onClick)
            .testTag("featured_pk_banner"),
    ) {
        // Split-screen dual Indian hosts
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

        // Dark top/bottom scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NightVoid.copy(alpha = 0.65f),
                        0.45f to Color.Transparent,
                        1.0f to NightVoid.copy(alpha = 0.94f),
                    )
                )
        )

        // Top tags
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LivePulseBadge(label = "PK LIVE", accentColor = RaniMagenta)
            Surface(
                color = NightVoid.copy(alpha = 0.7f),
                shape = RoundedCornerShape(50),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = MelaCatalog.formatCompactCount(room.viewerCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                    )
                }
            }
        }

        // Glowing center VS badge
        Surface(
            color = NightVoid.copy(alpha = 0.92f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.Center)
                .size(50.dp)
                .border(
                    2.dp,
                    Brush.linearGradient(listOf(RaniMagenta, FestiveGold, PeacockTeal)),
                    CircleShape,
                ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "VS",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = FestiveGold,
                )
            }
        }

        // Bottom battle bar & info
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Text(
                text = room.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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

@Composable
fun StreamGridCard(
    room: StreamRoomUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.76f)
            .clip(RoundedCornerShape(18.dp))
            .background(NightCard)
            .border(1.dp, NightOutline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("stream_card_${room.id}"),
    ) {
        if (room.mode == StreamMode.PK_BATTLE && room.secondaryAvatarKey != null) {
            Row(modifier = Modifier.fillMaxSize()) {
                MelaDrawableImage(
                    avatarKey = room.avatarKey,
                    contentDescription = room.hostName,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                MelaDrawableImage(
                    avatarKey = room.secondaryAvatarKey,
                    contentDescription = room.pkOpponentName ?: "Opponent",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        } else {
            MelaDrawableImage(
                avatarKey = room.avatarKey,
                contentDescription = room.hostName,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Gradient scrim for legible text overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NightVoid.copy(alpha = 0.52f),
                        0.45f to Color.Transparent,
                        1.0f to NightVoid.copy(alpha = 0.92f),
                    )
                )
        )

        // Top badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val (badgeLabel, badgeColor) = when (room.mode) {
                StreamMode.PK_BATTLE -> "PK" to RaniMagenta
                StreamMode.AUDIO_PARTY -> "PARTY" to PeacockTeal
                StreamMode.SOLO -> "LIVE" to LiveCrimson
            }
            LivePulseBadge(label = badgeLabel, accentColor = badgeColor)

            Surface(
                color = NightVoid.copy(alpha = 0.68f),
                shape = RoundedCornerShape(50),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = MelaCatalog.formatCompactCount(room.viewerCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                    )
                }
            }
        }

        // Bottom host metadata
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MarigoldSaffron.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = room.language,
                        style = MaterialTheme.typography.labelSmall,
                        color = FestiveGold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = room.city,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = room.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    MelaDrawableImage(
                        avatarKey = room.avatarKey,
                        contentDescription = null,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .border(1.dp, FestiveGold, CircleShape),
                    )
                    Text(
                        text = room.hostName,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (room.verifiedCreator) VerifiedBadge(12.dp)
                }
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = MarigoldSaffron,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}

@Composable
fun AudioPartyCard(
    room: StreamRoomUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = NightCardElevated,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .width(236.dp)
            .border(1.dp, PeacockTeal.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .testTag("audio_party_card_${room.id}"),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = PeacockTeal,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "${room.activeSpeakers} speaking",
                        style = MaterialTheme.typography.labelMedium,
                        color = PeacockTeal,
                    )
                }
                Text(
                    text = room.city,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = room.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    listOf("bollywood", "pk_dj", "dance", "podcast").forEachIndexed { idx, key ->
                        MelaDrawableImage(
                            avatarKey = key,
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .border(
                                    1.5.dp,
                                    if (idx == 0) PeacockTeal else NightVoid,
                                    CircleShape,
                                ),
                        )
                    }
                }
                Text(
                    text = "Join →",
                    style = MaterialTheme.typography.labelMedium,
                    color = FestiveGold,
                )
            }
        }
    }
}

@Composable
fun FloatingHeartsCanvas(
    burstCount: Long,
    modifier: Modifier = Modifier,
) {
    if (burstCount <= 0L) return
    val infiniteTransition = rememberInfiniteTransition(label = "heart_float")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "heart_progress",
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val colors = listOf(RaniMagenta, MarigoldSaffron, FestiveGold, PeacockTeal)
        val count = 6
        for (i in 0 until count) {
            val localP = ((progress + i * 0.17f + (burstCount % 5) * 0.05f) % 1f)
            val xOffset = w * (0.25f + (i % 3) * 0.25f) + kotlin.math.sin((localP * 6.28f + i).toDouble()).toFloat() * 18f
            val yOffset = h * (1f - localP)
            val heartSize = 14f + (i % 3) * 6f
            val alpha = (1f - localP).coerceIn(0f, 1f)
            val path = Path().apply {
                moveTo(xOffset, yOffset + heartSize * 0.35f)
                cubicTo(
                    xOffset - heartSize, yOffset - heartSize * 0.4f,
                    xOffset - heartSize * 0.5f, yOffset - heartSize,
                    xOffset, yOffset - heartSize * 0.25f,
                )
                cubicTo(
                    xOffset + heartSize * 0.5f, yOffset - heartSize,
                    xOffset + heartSize, yOffset - heartSize * 0.4f,
                    xOffset, yOffset + heartSize * 0.35f,
                )
                close()
            }
            drawPath(
                path = path,
                color = colors[i % colors.size].copy(alpha = alpha * 0.85f),
            )
            drawCircle(
                color = colors[(i + 1) % colors.size].copy(alpha = alpha * 0.35f),
                radius = 4f,
                center = Offset(xOffset + 12f, yOffset - 10f),
            )
        }
    }
}
