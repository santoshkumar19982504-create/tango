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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CoinPack
import com.example.data.CoinTransaction
import com.example.data.MelaCatalog
import com.example.data.UserProfile
import com.example.ui.components.MelaDrawableImage
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.LiveCrimson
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
fun WalletScreen(
    profile: UserProfile,
    followsCount: Int,
    dailyBonusAvailable: Boolean,
    transactions: List<CoinTransaction>,
    isBusy: Boolean,
    onClaimDailyBonus: () -> Unit,
    onSelectPack: (CoinPack) -> Unit,
    onOpenGoLive: () -> Unit,
    onSaveProfile: (displayName: String, bio: String, city: String, language: String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NightVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Screen Title & Compact Account Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = FestiveGold,
                        modifier = Modifier.size(28.dp),
                    )
                    Column {
                        Text(
                            text = "User Wallet",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = stringResource(R.string.wallet_demo_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MarigoldSaffron,
                        )
                    }
                }
            }
        }

        // Balance Hero Card (Mela Coins + Diamonds)
        item {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF421754), Color(0xFF5E271A))),
                        RoundedCornerShape(24.dp),
                    )
                    .border(1.dp, FestiveGold.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(NightVoid.copy(alpha = 0.45f))
                                .padding(14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Default.MonetizationOn, null, tint = FestiveGold, modifier = Modifier.size(18.dp))
                                Text("Mela Coins", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = profile.coins.toString(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = FestiveGold,
                                modifier = Modifier.testTag("wallet_coins_balance"),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(NightVoid.copy(alpha = 0.45f))
                                .padding(14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Default.Diamond, null, tint = PeacockTeal, modifier = Modifier.size(18.dp))
                                Text("Diamonds", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = profile.diamonds.toString(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = PeacockTeal,
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Compact Profile strip inside Wallet hero
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (!profile.photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = profile.photoUrl,
                                contentDescription = profile.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, FestiveGold, CircleShape),
                            )
                        } else {
                            MelaDrawableImage(
                                avatarKey = "podcast",
                                contentDescription = profile.displayName,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, FestiveGold, CircleShape),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${profile.displayName} • Lv.${profile.fanLevel}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${profile.city} • ${profile.language} • $followsCount following",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("wallet_edit_profile_button"),
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit profile", tint = FestiveGold)
                        }
                    }
                }
            }
        }

        // Daily Free Bonus Card
        item {
            Surface(
                onClick = { if (dailyBonusAvailable && !isBusy) onClaimDailyBonus() },
                color = NightCardElevated,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PeacockTeal.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    .testTag("wallet_daily_bonus_card"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PeacockTeal.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.CardGiftcard, null, tint = PeacockTeal, modifier = Modifier.size(24.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily Mela Check-In", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = if (dailyBonusAvailable) "Claim +200 free Mela Coins today!" else "Already claimed today — come back tomorrow!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Surface(
                        color = if (dailyBonusAvailable) PeacockTeal else NightCard,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = if (dailyBonusAvailable) "CLAIM" else "DONE",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (dailyBonusAvailable) NightVoid else TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // Demo Coin Recharge Packs
        item {
            Text(
                text = "Recharge Packs (Demo Coins)",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        }

        items(MelaCatalog.coinPacks, key = { it.id }) { pack ->
            Surface(
                onClick = { if (!isBusy) onSelectPack(pack) },
                color = NightCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NightOutline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .testTag("wallet_pack_${pack.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Default.MonetizationOn, null, tint = FestiveGold, modifier = Modifier.size(30.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text("${pack.coins} Coins", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            if (pack.badge != null) {
                                Surface(color = RaniMagenta.copy(alpha = 0.25f), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = pack.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RaniMagenta,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = "+${pack.bonusCoins} bonus coins included",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldLive,
                        )
                    }
                    Surface(
                        color = FestiveGold,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = "₹${pack.priceInr}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = NightVoid,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }

        // Go Live Creator Studio Shortcut
        item {
            Surface(
                onClick = onOpenGoLive,
                color = NightCardElevated,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, RaniMagenta.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RaniMagenta, MarigoldSaffron))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Videocam, null, tint = TextPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Earn Diamonds Live", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "Host music, chat, or PK battles to collect virtual gifts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        // Transaction History
        item {
            Text(
                text = "Transaction History (${transactions.size})",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        }

        if (transactions.isEmpty()) {
            item {
                Text(
                    text = "Your gifts, daily bonuses, and recharges will appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            }
        } else {
            items(transactions, key = { it.id.ifBlank { it.title + (it.createdAt?.seconds ?: 0L) } }) { tx ->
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
                                .size(38.dp)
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
                                modifier = Modifier.size(18.dp),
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

        // Account Sign Out
        item {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("wallet_sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = LiveCrimson, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign out of Mela Live", style = MaterialTheme.typography.labelLarge, color = LiveCrimson)
            }
        }
    }

    if (showEditDialog) {
        WalletEditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { name, bio, city, lang ->
                onSaveProfile(name, bio, city, lang)
                showEditDialog = false
            },
        )
    }
}

@Composable
private fun WalletEditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf(profile.displayName) }
    var bio by remember { mutableStateOf(profile.bio) }
    var city by remember { mutableStateOf(profile.city) }
    var language by remember { mutableStateOf(profile.language) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightCardElevated,
        title = { Text("Edit Profile", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(200) },
                    label = { Text("Bio") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("City", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MelaCatalog.indianCities) { option ->
                        FilterChip(selected = city == option, onClick = { city = option }, label = { Text(option) })
                    }
                }
                Text("Language", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MelaCatalog.indianLanguages) { option ->
                        FilterChip(selected = language == option, onClick = { language = option }, label = { Text(option) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name, bio, city, language) },
                enabled = name.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
