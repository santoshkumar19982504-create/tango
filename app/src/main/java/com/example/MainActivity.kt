package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.MelaRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.MelaViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutFromMela
import com.example.ui.screens.BattlesScreen
import com.example.ui.screens.CreatorDiscoveryScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.GoLiveStudioOverlay
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WalletSheet
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.MarigoldSaffron
import com.example.ui.theme.MelaLiveTheme
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightOutline
import com.example.ui.theme.NightStage
import com.example.ui.theme.NightVoid
import com.example.ui.theme.RaniMagenta
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MelaLiveTheme {
                MelaAppRoot()
            }
        }
    }
}

private data class NavDestination(
    val index: Int,
    val label: String,
    val fullTitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val mainDestinations = listOf(
    NavDestination(0, "Live", "Live Streams", Icons.Filled.LiveTv, Icons.Outlined.LiveTv, "nav_live_streams"),
    NavDestination(1, "PK Battles", "PK Battles", Icons.Filled.LocalFireDepartment, Icons.Outlined.LocalFireDepartment, "nav_pk_battles"),
    NavDestination(2, "Creators", "Creator Discovery", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_creator_discovery"),
    NavDestination(3, "Wallet", "User Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_user_wallet"),
)

@Composable
fun MelaAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            MelaAuthenticatedApp(currentUserId = uid)
        }
    }
}

@Composable
private fun MelaAuthenticatedApp(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: MelaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val db = FirebaseFirestore.getInstance(
                    context.applicationContext.getString(R.string.firestore_database_id)
                )
                MelaViewModel(uid = currentUserId, repository = MelaRepository(db))
            }
        },
    )

    val profileState by vm.userProfileState.collectAsStateWithLifecycle()
    val follows by vm.followsState.collectAsStateWithLifecycle()
    val followedIds by vm.followedIds.collectAsStateWithLifecycle()
    val transactions by vm.transactionsState.collectAsStateWithLifecycle()
    val allStreams by vm.allStreams.collectAsStateWithLifecycle()
    val filteredStreams by vm.filteredStreams.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val selectedLanguage by vm.selectedLanguageFilter.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val currentRoom by vm.currentRoomSynced.collectAsStateWithLifecycle()
    val isHost by vm.isCurrentUserHost.collectAsStateWithLifecycle()
    val roomMessages by vm.activeRoomMessages.collectAsStateWithLifecycle()
    val heartBurst by vm.heartBurstCounter.collectAsStateWithLifecycle()
    val giftBanner by vm.activeGiftBanner.collectAsStateWithLifecycle()
    val isBusy by vm.isBusyAction.collectAsStateWithLifecycle()
    val showWalletSheet by vm.showWalletSheet.collectAsStateWithLifecycle()
    val showGoLiveSheet by vm.showGoLiveSheet.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activeProfile = (profileState as? UiState.Success)?.data ?: UserProfile(
        userId = currentUserId,
        displayName = Firebase.auth.currentUser?.displayName ?: "Mela Star",
        handle = "@melastar",
        coins = 1000L,
    )
    val dailyAvailable = vm.isDailyBonusAvailable((profileState as? UiState.Success)?.data)

    Box(modifier = Modifier.fillMaxSize().background(NightVoid)) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 680.dp

            Scaffold(
                containerColor = NightVoid,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!isExpanded) {
                        MelaBottomBar(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it },
                            onGoLive = { vm.setGoLiveSheetVisible(true) },
                        )
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = NightStage,
                            header = {
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    onClick = { vm.setGoLiveSheetVisible(true) },
                                    color = Color.Transparent,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(Brush.linearGradient(listOf(RaniMagenta, MarigoldSaffron)), CircleShape)
                                        .testTag("rail_go_live_button"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Videocam, "Go Live", tint = TextPrimary)
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                            },
                        ) {
                            mainDestinations.forEach { dest ->
                                val selected = selectedTab == dest.index
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { selectedTab = dest.index },
                                    icon = {
                                        Icon(
                                            if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label) },
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Crossfade(targetState = selectedTab, label = "main_tab_crossfade") { tab ->
                            when (tab) {
                                0 -> DiscoverScreen(
                                    streams = filteredStreams,
                                    allStreams = allStreams,
                                    selectedCategory = selectedCategory,
                                    selectedLanguage = selectedLanguage,
                                    searchQuery = searchQuery,
                                    coinsBalance = activeProfile.coins,
                                    onSelectCategory = vm::selectCategory,
                                    onSelectLanguage = vm::selectLanguageFilter,
                                    onSearchChange = vm::updateSearchQuery,
                                    onOpenRoom = { vm.openRoom(it) },
                                    onOpenWallet = { selectedTab = 3 },
                                    onOpenGoLive = { vm.setGoLiveSheetVisible(true) },
                                )
                                1 -> BattlesScreen(
                                    allStreams = allStreams,
                                    onOpenRoom = { vm.openRoom(it) },
                                    onStartPkChallenge = { vm.setGoLiveSheetVisible(true) },
                                )
                                2 -> CreatorDiscoveryScreen(
                                    allStreams = allStreams,
                                    follows = follows,
                                    followedIds = followedIds,
                                    onOpenRoom = { vm.openRoom(it) },
                                    onToggleFollow = { entry ->
                                        vm.toggleFollow(
                                            entry.creatorId,
                                            entry.name,
                                            entry.city,
                                            entry.category,
                                            entry.avatarKey,
                                        )
                                    },
                                    onUnfollow = { f ->
                                        vm.toggleFollow(
                                            f.creatorId,
                                            f.creatorName,
                                            f.creatorCity,
                                            f.creatorCategory,
                                            f.creatorAvatarKey,
                                        )
                                    },
                                )
                                else -> {
                                    if (profileState is UiState.Loading) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(color = RaniMagenta)
                                        }
                                    } else {
                                        WalletScreen(
                                            profile = activeProfile,
                                            followsCount = follows.size,
                                            dailyBonusAvailable = dailyAvailable,
                                            transactions = transactions,
                                            isBusy = isBusy,
                                            onClaimDailyBonus = vm::claimDailyBonus,
                                            onSelectPack = vm::rechargeDemoPack,
                                            onOpenGoLive = { vm.setGoLiveSheetVisible(true) },
                                            onSaveProfile = vm::updateProfile,
                                            onSignOut = {
                                                signOutFromMela(credentialManager, scope)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Full-screen Live Room Overlay
        val room = currentRoom
        if (room != null) {
            LiveRoomScreen(
                room = room,
                messages = roomMessages,
                isFollowing = followedIds.contains(room.hostId),
                isHost = isHost,
                coinsBalance = activeProfile.coins,
                heartBurstCount = heartBurst,
                giftBanner = giftBanner,
                isBusy = isBusy,
                onToggleFollow = {
                    vm.toggleFollow(room.hostId, room.hostName, room.city, room.category, room.avatarKey)
                },
                onSendChat = vm::sendChat,
                onSendLike = { vm.sendLike(room) },
                onSendGift = { gift ->
                    vm.sendGift(gift, onInsufficientCoins = { vm.setWalletSheetVisible(true) })
                },
                onOpenWallet = { vm.setWalletSheetVisible(true) },
                onClose = vm::closeRoom,
            )
        }

        // Full-screen Go Live Broadcast Studio Overlay
        if (showGoLiveSheet) {
            GoLiveStudioOverlay(
                defaultCity = activeProfile.city,
                defaultLanguage = activeProfile.language,
                isBusy = isBusy,
                onStartLive = vm::startBroadcast,
                onDismiss = { vm.setGoLiveSheetVisible(false) },
            )
        }

        // Coin Wallet Bottom Sheet
        if (showWalletSheet) {
            WalletSheet(
                coinsBalance = activeProfile.coins,
                dailyBonusAvailable = dailyAvailable,
                transactions = transactions,
                isBusy = isBusy,
                onClaimDaily = vm::claimDailyBonus,
                onSelectPack = vm::rechargeDemoPack,
                onDismiss = { vm.setWalletSheetVisible(false) },
            )
        }
    }
}

@Composable
private fun MelaBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onGoLive: () -> Unit,
) {
    Surface(
        color = NightStage.copy(alpha = 0.96f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, NightOutline.copy(alpha = 0.4f), RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            // Left two tabs
            mainDestinations.take(2).forEach { dest ->
                MelaBottomNavItem(
                    dest = dest,
                    selected = selectedTab == dest.index,
                    onClick = { onSelectTab(dest.index) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Center Go Live CTA Button (48dp+ accessible touch target)
            Box(
                modifier = Modifier
                    .weight(1.1f),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    onClick = onGoLive,
                    color = Color.Transparent,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            Brush.linearGradient(listOf(RaniMagenta, MarigoldSaffron)),
                            CircleShape,
                        )
                        .border(2.dp, FestiveGold.copy(alpha = 0.8f), CircleShape)
                        .testTag("bottom_go_live_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = "Go Live",
                            tint = TextPrimary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            // Right two tabs
            mainDestinations.drop(2).forEach { dest ->
                MelaBottomNavItem(
                    dest = dest,
                    selected = selectedTab == dest.index,
                    onClick = { onSelectTab(dest.index) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MelaBottomNavItem(
    dest: NavDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .height(54.dp)
            .testTag(dest.testTag),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (selected) RaniMagenta.copy(alpha = 0.2f) else Color.Transparent
                    )
                    .padding(horizontal = 12.dp, vertical = 3.dp),
            ) {
                Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.fullTitle,
                    tint = if (selected) RaniMagenta else TextMuted,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = dest.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) TextPrimary else TextMuted,
                maxLines = 1,
            )
        }
    }
}
