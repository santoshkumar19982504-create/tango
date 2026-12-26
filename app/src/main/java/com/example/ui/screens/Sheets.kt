package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.CoinPack
import com.example.data.CoinTransaction
import com.example.data.GiftItem
import com.example.data.MelaCatalog
import com.example.data.StreamMode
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftPickerSheet(
    coinsBalance: Long,
    receiverName: String,
    isBusy: Boolean,
    onSelectGift: (GiftItem) -> Unit,
    onOpenWallet: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NightCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Send a Gift to $receiverName",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Gifts boost creator ranks & PK battle scores",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                Surface(
                    onClick = onOpenWallet,
                    color = NightCardElevated,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, FestiveGold.copy(alpha = 0.55f), RoundedCornerShape(50)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Default.MonetizationOn, null, tint = FestiveGold, modifier = Modifier.size(16.dp))
                        Text("$coinsBalance • +", style = MaterialTheme.typography.labelLarge, color = FestiveGold)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
            ) {
                items(MelaCatalog.giftCatalog, key = { it.id }) { gift ->
                    val canAfford = coinsBalance >= gift.coins.toLong()
                    Surface(
                        onClick = { if (!isBusy) onSelectGift(gift) },
                        color = NightCardElevated,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (canAfford) Color(gift.highlightHex).copy(alpha = 0.45f) else NightOutline,
                                RoundedCornerShape(16.dp),
                            )
                            .testTag("gift_item_${gift.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(text = gift.emoji, fontSize = 30.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = gift.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = gift.hindiLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Icon(Icons.Default.MonetizationOn, null, tint = FestiveGold, modifier = Modifier.size(12.dp))
                                Text(
                                    text = "${gift.coins}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (canAfford) FestiveGold else TextSecondary,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletSheet(
    coinsBalance: Long,
    dailyBonusAvailable: Boolean,
    transactions: List<CoinTransaction>,
    isBusy: Boolean,
    onClaimDaily: () -> Unit,
    onSelectPack: (CoinPack) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NightCard,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(stringResource(R.string.wallet_title), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(stringResource(R.string.wallet_demo_notice), style = MaterialTheme.typography.bodySmall, color = MarigoldSaffron)
                    }
                    Surface(
                        color = NightVoid,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, FestiveGold, RoundedCornerShape(50)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Default.MonetizationOn, null, tint = FestiveGold, modifier = Modifier.size(16.dp))
                            Text("$coinsBalance", style = MaterialTheme.typography.titleSmall, color = FestiveGold)
                        }
                    }
                }
            }

            item {
                Surface(
                    onClick = { if (dailyBonusAvailable && !isBusy) onClaimDaily() },
                    color = NightCardElevated,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, PeacockTeal.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Default.CardGiftcard, null, tint = PeacockTeal, modifier = Modifier.size(26.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Mela Check-In", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = if (dailyBonusAvailable) "Tap to claim +200 free Mela Coins!" else "Already claimed today — come back tomorrow!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Text(
                            text = if (dailyBonusAvailable) "CLAIM" else "DONE",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (dailyBonusAvailable) PeacockTeal else TextSecondary,
                        )
                    }
                }
            }

            item {
                Text("Top-Up Packs (Demo Coins)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }

            items(MelaCatalog.coinPacks, key = { it.id }) { pack ->
                Surface(
                    onClick = { if (!isBusy) onSelectPack(pack) },
                    color = NightCardElevated,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NightOutline, RoundedCornerShape(16.dp))
                        .testTag("coin_pack_${pack.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Default.MonetizationOn, null, tint = FestiveGold, modifier = Modifier.size(28.dp))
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
                                style = MaterialTheme.typography.labelLarge,
                                color = NightVoid,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }

            if (transactions.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Recent Activity", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                items(transactions.take(5), key = { it.id.ifBlank { it.title } }) { tx ->
                    val isCredit = tx.direction == "CREDIT"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(tx.title, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text(
                            text = "${if (isCredit) "+" else "-"}${tx.coinsAmount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCredit) EmeraldLive else MarigoldSaffron,
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun GoLiveStudioOverlay(
    defaultCity: String,
    defaultLanguage: String,
    isBusy: Boolean,
    onStartLive: (title: String, category: String, city: String, language: String, mode: StreamMode, avatarKey: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var useFrontCamera by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf("Desi Vibes & Live Q&A") }
    var selectedCategory by remember { mutableStateOf("Music") }
    var selectedCity by remember { mutableStateOf(defaultCity) }
    var selectedLanguage by remember { mutableStateOf(defaultLanguage) }
    var selectedMode by remember { mutableStateOf(StreamMode.SOLO) }
    var beautyLevel by remember { mutableFloatStateOf(0.45f) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasCameraPermission = grants[Manifest.permission.CAMERA] == true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightVoid),
    ) {
        // Real CameraX Preview when granted, graceful styled preview backdrop otherwise
        if (hasCameraPermission) {
            CameraPreviewSurface(
                useFrontCamera = useFrontCamera,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            MelaDrawableImage(
                avatarKey = "podcast",
                contentDescription = "Broadcast preview backdrop",
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Glow/scrim overlay based on beauty filter slider
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NightVoid.copy(alpha = 0.65f),
                        0.45f to RaniMagenta.copy(alpha = beautyLevel * 0.14f),
                        1.0f to NightVoid.copy(alpha = 0.94f),
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 40.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = NightVoid.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "Go Live Studio",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (hasCameraPermission) {
                        IconButton(
                            onClick = { useFrontCamera = !useFrontCamera },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(NightVoid.copy(alpha = 0.6f)),
                        ) {
                            Icon(Icons.Default.Cameraswitch, "Flip camera", tint = TextPrimary)
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NightVoid.copy(alpha = 0.6f))
                            .testTag("go_live_close_button"),
                    ) {
                        Icon(Icons.Default.Close, "Close Go Live studio", tint = TextPrimary)
                    }
                }
            }

            // Bottom Studio Controls Sheet
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(NightCard.copy(alpha = 0.92f))
                    .border(1.dp, NightOutline, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!hasCameraPermission) {
                    Surface(
                        color = MarigoldSaffron.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.permission_camera_rationale),
                                style = MaterialTheme.typography.bodySmall,
                                color = FestiveGold,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                    )
                                },
                                color = MarigoldSaffron,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "Enable",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NightVoid,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                // Mode selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        Triple(StreamMode.SOLO, "Video", Icons.Default.Videocam),
                        Triple(StreamMode.PK_BATTLE, "PK Battle", Icons.Default.LocalFireDepartment),
                        Triple(StreamMode.AUDIO_PARTY, "Audio", Icons.Default.GraphicEq),
                    ).forEach { (mode, label, icon) ->
                        val active = selectedMode == mode
                        Surface(
                            onClick = { selectedMode = mode },
                            color = if (active) RaniMagenta else NightCardElevated,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, if (active) FestiveGold else NightOutline, RoundedCornerShape(14.dp))
                                .testTag("golive_mode_${mode.wireName.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(icon, null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Stream Title") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RaniMagenta,
                        unfocusedBorderColor = NightOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("go_live_title_input"),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Music", "Dance", "Desi Chat", "PK Battles", "Audio Party")) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MelaCatalog.indianCities.take(6)) { city ->
                        FilterChip(
                            selected = selectedCity == city,
                            onClick = { selectedCity = city },
                            label = { Text(city) },
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Studio Glow", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(Modifier.width(10.dp))
                    Slider(
                        value = beautyLevel,
                        onValueChange = { beautyLevel = it },
                        colors = SliderDefaults.colors(thumbColor = FestiveGold, activeTrackColor = RaniMagenta),
                        modifier = Modifier.weight(1f),
                    )
                }

                Button(
                    onClick = {
                        val avatarKey = when (selectedCategory) {
                            "Music" -> "bollywood"
                            "Dance" -> "dance"
                            "PK Battles" -> "pk_dj"
                            else -> "podcast"
                        }
                        onStartLive(title, selectedCategory, selectedCity, selectedLanguage, selectedMode, avatarKey)
                    },
                    enabled = !isBusy && title.trim().length >= 2,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .background(Brush.horizontalGradient(listOf(RaniMagenta, MarigoldSaffron)), RoundedCornerShape(50))
                        .testTag("start_live_button"),
                ) {
                    Text(
                        text = if (isBusy) "Starting Live..." else "GO LIVE NOW",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewSurface(
    useFrontCamera: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(useFrontCamera, lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        providerFuture.addListener({
            try {
                val cameraProvider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) {
                // Gracefully ignore camera bind errors on emulators without physical lenses
            }
        }, executor)
        onDispose {
            try {
                providerFuture.get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier,
    )
}
