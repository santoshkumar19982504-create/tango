package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatMessageDoc
import com.example.data.CoinPack
import com.example.data.CoinTransaction
import com.example.data.FollowRecord
import com.example.data.GiftItem
import com.example.data.LiveStreamDoc
import com.example.data.MelaCatalog
import com.example.data.MelaRepository
import com.example.data.StreamMode
import com.example.data.StreamRoomUi
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GiftBannerEvent(
    val id: Long,
    val senderName: String,
    val gift: GiftItem,
    val receiverName: String,
)

class MelaViewModel(
    private val uid: String,
    private val repository: MelaRepository,
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _selectedCategory = MutableStateFlow("For You")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLanguageFilter = MutableStateFlow("All")
    val selectedLanguageFilter: StateFlow<String> = _selectedLanguageFilter.asStateFlow()

    private val _activeRoom = MutableStateFlow<StreamRoomUi?>(null)
    val activeRoom: StateFlow<StreamRoomUi?> = _activeRoom.asStateFlow()

    private val _isCurrentUserHost = MutableStateFlow(false)
    val isCurrentUserHost: StateFlow<Boolean> = _isCurrentUserHost.asStateFlow()

    private val _activeGiftBanner = MutableStateFlow<GiftBannerEvent?>(null)
    val activeGiftBanner: StateFlow<GiftBannerEvent?> = _activeGiftBanner.asStateFlow()

    private val _heartBurstCounter = MutableStateFlow(0L)
    val heartBurstCounter: StateFlow<Long> = _heartBurstCounter.asStateFlow()

    // Local boosts applied to showcase streams during the current session (persisted user actions live in Firestore!)
    private val _showcaseLikesBoost = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val _showcaseGiftBoost = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val _showcasePkBoost = MutableStateFlow<Map<String, Int>>(emptyMap())

    private val _isBusyAction = MutableStateFlow(false)
    val isBusyAction: StateFlow<Boolean> = _isBusyAction.asStateFlow()

    private val _showWalletSheet = MutableStateFlow(false)
    val showWalletSheet: StateFlow<Boolean> = _showWalletSheet.asStateFlow()

    private val _showGoLiveSheet = MutableStateFlow(false)
    val showGoLiveSheet: StateFlow<Boolean> = _showGoLiveSheet.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists()
                .onFailure { emitSnackbar(it.localizedMessage ?: "Could not load your profile") }
        }
    }

    // Two-tier CancellationException unwrapping for every real-time Flow
    private fun unwrapFirestoreError(error: Throwable, fallback: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return (firestoreError ?: error).localizedMessage ?: fallback
    }

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(uid)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load profile"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val followsState: StateFlow<List<FollowRecord>> = repository.observeFollows(uid)
        .catch { error ->
            unwrapFirestoreError(error, "Failed to load follows")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val followedIds: StateFlow<Set<String>> = followsState
        .map { list -> list.map { it.creatorId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val transactionsState: StateFlow<List<CoinTransaction>> = repository.observeTransactions(uid)
        .catch { error ->
            unwrapFirestoreError(error, "Failed to load transactions")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val realStreamsFlow: StateFlow<List<LiveStreamDoc>> = repository.observeLiveStreams(uid)
        .catch { error ->
            unwrapFirestoreError(error, "Failed to load live streams")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val showcaseMessagesFlow: StateFlow<List<ChatMessageDoc>> = repository.observeShowcaseMessages(uid)
        .catch { error ->
            unwrapFirestoreError(error, "Failed to load saved messages")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allStreams: StateFlow<List<StreamRoomUi>> = combine(
        realStreamsFlow,
        _showcaseLikesBoost,
        _showcaseGiftBoost,
        _showcasePkBoost,
    ) { realDocs, likesBoost, giftBoost, pkBoost ->
        val realUi = realDocs.map { doc ->
            StreamRoomUi(
                id = doc.id,
                hostId = doc.hostId,
                hostName = doc.hostName,
                handle = "@${doc.hostName.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "").take(14)}",
                title = doc.title,
                category = doc.category,
                city = doc.city,
                language = doc.language,
                mode = StreamMode.fromWire(doc.mode),
                avatarKey = doc.avatarKey,
                secondaryAvatarKey = if (doc.mode == StreamMode.PK_BATTLE.wireName) "dance" else null,
                pkOpponentName = doc.pkOpponentName,
                viewerCount = doc.viewerCount.toInt(),
                likesCount = doc.likesCount.toInt(),
                giftCoins = doc.giftCoins.toInt(),
                pkScoreA = doc.pkScoreA.toInt(),
                pkScoreB = doc.pkScoreB.toInt(),
                verifiedCreator = true,
                realFirestoreStream = true,
            )
        }
        val curated = MelaCatalog.showcaseStreams.map { base ->
            base.copy(
                likesCount = base.likesCount + (likesBoost[base.id] ?: 0),
                giftCoins = base.giftCoins + (giftBoost[base.id] ?: 0),
                pkScoreA = base.pkScoreA + (pkBoost[base.id] ?: 0),
            )
        }
        realUi + curated
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MelaCatalog.showcaseStreams)

    val filteredStreams: StateFlow<List<StreamRoomUi>> = combine(
        allStreams,
        _selectedCategory,
        _searchQuery,
        _selectedLanguageFilter,
    ) { streams, category, query, lang ->
        streams.filter { stream ->
            val categoryMatch = when (category) {
                "For You", "Popular" -> true
                "PK Battles" -> stream.mode == StreamMode.PK_BATTLE
                "Audio Party" -> stream.mode == StreamMode.AUDIO_PARTY
                "Nearby" -> true
                else -> stream.category.equals(category, ignoreCase = true)
            }
            val langMatch = lang == "All" || stream.language.equals(lang, ignoreCase = true)
            val q = query.trim()
            val queryMatch = q.isEmpty() ||
                stream.hostName.contains(q, ignoreCase = true) ||
                stream.title.contains(q, ignoreCase = true) ||
                stream.city.contains(q, ignoreCase = true) ||
                stream.language.contains(q, ignoreCase = true)
            categoryMatch && langMatch && queryMatch
        }.let { list ->
            if (category == "Popular") list.sortedByDescending { it.viewerCount } else list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MelaCatalog.showcaseStreams)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomMessages: StateFlow<List<ChatMessageDoc>> = _activeRoom
        .flatMapLatest { room ->
            if (room == null) {
                flowOf(emptyList())
            } else if (room.realFirestoreStream) {
                repository.observeStreamMessages(room.id, uid)
                    .catch { error ->
                        unwrapFirestoreError(error, "Failed to load chat")
                        emit(emptyList())
                    }
            } else {
                showcaseMessagesFlow.map { allMsgs ->
                    MelaCatalog.starterMessagesFor(room) + allMsgs.filter { it.roomId == room.id }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val currentRoomSynced: StateFlow<StreamRoomUi?> = combine(_activeRoom, allStreams) { active, all ->
        if (active == null) null else all.firstOrNull { it.id == active.id } ?: active
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    fun currentUserProfileOrFallback(): UserProfile {
        return (userProfileState.value as? UiState.Success)?.data ?: UserProfile(
            userId = uid,
            displayName = "Mela Star",
            handle = "@melastar",
            coins = 1000L,
        )
    }

    fun isDailyBonusAvailable(profile: UserProfile?): Boolean {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return profile?.lastDailyClaimDay != today
    }

    fun selectCategory(category: String) { _selectedCategory.value = category }
    fun updateSearchQuery(query: String) { _searchQuery.value = query }
    fun selectLanguageFilter(lang: String) { _selectedLanguageFilter.value = lang }
    fun setWalletSheetVisible(visible: Boolean) { _showWalletSheet.value = visible }
    fun setGoLiveSheetVisible(visible: Boolean) { _showGoLiveSheet.value = visible }

    fun openRoom(room: StreamRoomUi, asHost: Boolean = false) {
        _isCurrentUserHost.value = asHost || (room.realFirestoreStream && room.hostId == uid)
        _activeRoom.value = room
    }

    fun closeRoom() {
        val room = _activeRoom.value
        val wasHost = _isCurrentUserHost.value
        _activeRoom.value = null
        _isCurrentUserHost.value = false
        if (room != null && room.realFirestoreStream && wasHost) {
            viewModelScope.launch {
                repository.endBroadcast(room.id)
                    .onSuccess { emitSnackbar("Broadcast ended and saved") }
            }
        }
    }

    fun endLiveBroadcastAndClose() {
        closeRoom()
    }

    fun toggleFollow(creatorId: String, name: String, city: String, category: String, avatarKey: String) {
        val isFollowing = followedIds.value.contains(creatorId)
        val profile = currentUserProfileOrFallback()
        if (isFollowing && profile.followingCount <= 0L) {
            viewModelScope.launch {
                repository.toggleFollow(creatorId, name, city, category, avatarKey, currentlyFollowing = true)
            }
            return
        }
        viewModelScope.launch {
            repository.toggleFollow(creatorId, name, city, category, avatarKey, isFollowing)
                .onSuccess { nowFollowing ->
                    emitSnackbar(if (nowFollowing) "Following $name" else "Unfollowed $name")
                }
                .onFailure {
                    emitSnackbar(it.localizedMessage ?: "Could not update follow status")
                }
        }
    }

    fun sendLike(room: StreamRoomUi) {
        _heartBurstCounter.update { it + 1L }
        if (room.realFirestoreStream) {
            viewModelScope.launch {
                repository.incrementStreamLikes(room.id)
            }
        } else {
            _showcaseLikesBoost.update { map ->
                map + (room.id to ((map[room.id] ?: 0) + 1))
            }
        }
    }

    fun sendChat(text: String) {
        val room = currentRoomSynced.value ?: return
        val profile = currentUserProfileOrFallback()
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendChatMessage(room, profile, text)
                .onFailure { emitSnackbar(it.localizedMessage ?: "Message failed to send") }
        }
    }

    fun sendGift(gift: GiftItem, onInsufficientCoins: () -> Unit) {
        val room = currentRoomSynced.value ?: return
        val profile = currentUserProfileOrFallback()
        if (profile.coins < gift.coins.toLong()) {
            onInsufficientCoins()
            emitSnackbar("Need ${gift.coins} coins for ${gift.name}. Top up your wallet!")
            return
        }
        viewModelScope.launch {
            _isBusyAction.value = true
            repository.sendGift(room, profile, gift)
                .onSuccess {
                    if (!room.realFirestoreStream) {
                        _showcaseGiftBoost.update { map ->
                            map + (room.id to ((map[room.id] ?: 0) + gift.coins))
                        }
                        if (room.mode == StreamMode.PK_BATTLE) {
                            _showcasePkBoost.update { map ->
                                map + (room.id to ((map[room.id] ?: 0) + gift.coins))
                            }
                        }
                    }
                    _heartBurstCounter.update { it + 3L }
                    showGiftBanner(
                        GiftBannerEvent(
                            id = System.currentTimeMillis(),
                            senderName = profile.displayName,
                            gift = gift,
                            receiverName = room.hostName,
                        )
                    )
                }
                .onFailure { emitSnackbar(it.localizedMessage ?: "Could not send gift") }
            _isBusyAction.value = false
        }
    }

    private fun showGiftBanner(event: GiftBannerEvent) {
        viewModelScope.launch {
            _activeGiftBanner.value = event
            delay(3200L)
            if (_activeGiftBanner.value?.id == event.id) {
                _activeGiftBanner.value = null
            }
        }
    }

    fun claimDailyBonus() {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusyAction.value = true
            repository.claimDailyBonus(profile)
                .onSuccess { coins -> emitSnackbar("Claimed +$coins daily Mela Coins!") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "Daily bonus unavailable") }
            _isBusyAction.value = false
        }
    }

    fun rechargeDemoPack(pack: CoinPack) {
        viewModelScope.launch {
            _isBusyAction.value = true
            repository.rechargeDemoPack(pack)
                .onSuccess { coins -> emitSnackbar("Added +$coins demo Mela Coins to your wallet!") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "Could not add demo coins") }
            _isBusyAction.value = false
        }
    }

    fun updateProfile(displayName: String, bio: String, city: String, language: String) {
        viewModelScope.launch {
            _isBusyAction.value = true
            repository.updateProfile(displayName, bio, city, language)
                .onSuccess { emitSnackbar("Profile updated") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "Could not update profile") }
            _isBusyAction.value = false
        }
    }

    fun startBroadcast(
        title: String,
        category: String,
        city: String,
        language: String,
        mode: StreamMode,
        avatarKey: String,
    ) {
        val profile = currentUserProfileOrFallback()
        viewModelScope.launch {
            _isBusyAction.value = true
            repository.startBroadcast(
                title = title,
                category = category,
                city = city,
                language = language,
                mode = mode,
                hostName = profile.displayName,
                avatarKey = avatarKey,
            ).onSuccess { doc ->
                _showGoLiveSheet.value = false
                val room = StreamRoomUi(
                    id = doc.id,
                    hostId = doc.hostId,
                    hostName = doc.hostName,
                    handle = profile.handle,
                    title = doc.title,
                    category = doc.category,
                    city = doc.city,
                    language = doc.language,
                    mode = StreamMode.fromWire(doc.mode),
                    avatarKey = doc.avatarKey,
                    secondaryAvatarKey = if (doc.mode == StreamMode.PK_BATTLE.wireName) "dance" else null,
                    pkOpponentName = doc.pkOpponentName,
                    viewerCount = 1,
                    likesCount = 0,
                    giftCoins = 0,
                    pkScoreA = 0,
                    pkScoreB = if (doc.mode == StreamMode.PK_BATTLE.wireName) 150 else 0,
                    verifiedCreator = true,
                    realFirestoreStream = true,
                )
                openRoom(room, asHost = true)
                emitSnackbar("You are LIVE on Mela Live!")
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "Could not start live stream")
            }
            _isBusyAction.value = false
        }
    }

    private fun emitSnackbar(message: String) {
        _snackbarEvents.tryEmit(message)
    }
}
