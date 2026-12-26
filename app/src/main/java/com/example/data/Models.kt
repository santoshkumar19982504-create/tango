package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// --- Firestore Persisted Models ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Mela Star",
    val handle: String = "@melastar",
    val bio: String = "Loving live music, chai chats, and PK battles!",
    val city: String = "Mumbai",
    val language: String = "Hindi",
    val photoUrl: String? = null,
    val coins: Long = 1000L,
    val diamonds: Long = 0L,
    val fanLevel: Long = 1L,
    val totalGifted: Long = 0L,
    val followingCount: Long = 0L,
    val lastDailyClaimDay: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FollowRecord(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val creatorCity: String = "",
    val creatorCategory: String = "",
    val creatorAvatarKey: String = "bollywood",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CoinTransaction(
    @DocumentId val id: String = "",
    val txType: String = "WELCOME_BONUS",
    val title: String = "",
    val coinsAmount: Long = 0L,
    val direction: String = "CREDIT",
    val targetName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LiveStreamDoc(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val title: String = "",
    val category: String = "Music",
    val city: String = "Mumbai",
    val language: String = "Hindi",
    val mode: String = "SOLO",
    val status: String = "live",
    val avatarKey: String = "podcast",
    val viewerCount: Long = 1L,
    val likesCount: Long = 0L,
    val giftCoins: Long = 0L,
    val pkScoreA: Long = 0L,
    val pkScoreB: Long = 0L,
    val pkOpponentName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderLevel: Long = 1L,
    val body: String = "",
    val msgType: String = "CHAT",
    val roomVisibility: String = "public",
    val giftName: String? = null,
    val giftCoins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

// --- Unified UI Models ---

enum class StreamMode(val wireName: String, val label: String) {
    SOLO("SOLO", "Solo Video"),
    PK_BATTLE("PK_BATTLE", "PK Battle"),
    AUDIO_PARTY("AUDIO_PARTY", "Audio Party");

    companion object {
        fun fromWire(value: String): StreamMode =
            entries.firstOrNull { it.wireName == value } ?: SOLO
    }
}

enum class MessageType(val wireName: String) {
    CHAT("CHAT"),
    GIFT("GIFT"),
    SYSTEM("SYSTEM");

    companion object {
        fun fromWire(value: String): MessageType =
            entries.firstOrNull { it.wireName == value } ?: CHAT
    }
}

data class StreamRoomUi(
    val id: String,
    val hostId: String,
    val hostName: String,
    val handle: String,
    val title: String,
    val category: String,
    val city: String,
    val language: String,
    val mode: StreamMode,
    val avatarKey: String,
    val secondaryAvatarKey: String? = null,
    val pkOpponentName: String? = null,
    val viewerCount: Int,
    val likesCount: Int,
    val giftCoins: Int,
    val pkScoreA: Int = 0,
    val pkScoreB: Int = 0,
    val verifiedCreator: Boolean = false,
    val realFirestoreStream: Boolean = false,
    val activeSpeakers: Int = 4,
)

data class GiftItem(
    val id: String,
    val name: String,
    val hindiLabel: String,
    val emoji: String,
    val coins: Int,
    val category: String,
    val highlightHex: Long,
)

data class CoinPack(
    val id: String,
    val coins: Int,
    val bonusCoins: Int,
    val priceInr: Int,
    val badge: String? = null,
)

data class LeaderboardEntry(
    val rank: Int,
    val creatorId: String,
    val name: String,
    val city: String,
    val language: String,
    val avatarKey: String,
    val score: Int,
    val category: String,
    val verified: Boolean = true,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@DrawableRes
fun avatarKeyToDrawable(key: String): Int = when (key) {
    "bollywood" -> R.drawable.img_stream_bollywood_1798270235515
    "pk_dj" -> R.drawable.img_stream_pk_dj_1798270236521
    "dance" -> R.drawable.img_stream_dance_1798270238066
    "podcast" -> R.drawable.img_stream_podcast_1798270236589
    else -> R.drawable.img_stream_bollywood_1798270235515
}

object MelaCatalog {
    val categories = listOf(
        "For You",
        "Popular",
        "PK Battles",
        "Music",
        "Dance",
        "Desi Chat",
        "Audio Party",
        "Nearby",
    )

    val indianCities = listOf(
        "Mumbai",
        "Delhi NCR",
        "Bengaluru",
        "Jaipur",
        "Kolkata",
        "Hyderabad",
        "Pune",
        "Chandigarh",
        "Chennai",
        "Lucknow",
    )

    val indianLanguages = listOf(
        "Hindi",
        "Punjabi",
        "Marathi",
        "Tamil",
        "Telugu",
        "Bengali",
        "Gujarati",
        "Kannada",
        "English",
    )

    val giftCatalog = listOf(
        GiftItem("chai", "Kulhad Chai", "चाय", "☕", 10, "Desi", 0xFFFF8C1A),
        GiftItem("rose", "Rose Bouquet", "गुलाब", "🌹", 25, "Classic", 0xFFFF2E7E),
        GiftItem("garland", "Marigold Haar", "गेंदा हार", "🌼", 50, "Festive", 0xFFFFB462),
        GiftItem("dhol", "Bhangra Dhol", "ढोल", "🥁", 100, "Music", 0xFF00D4B6),
        GiftItem("diya", "Golden Diya", "दीया", "🪔", 150, "Festive", 0xFFFFD166),
        GiftItem("sitar", "Sitar Serenade", "सितार", "🎸", 250, "Music", 0xFFFF6BA3),
        GiftItem("crown", "Peacock Crown", "मोर मुकुट", "👑", 500, "Royal", 0xFF00D4B6),
        GiftItem("auto", "Royal Auto", "ऑटो", "🛺", 1000, "Desi", 0xFFFFD166),
        GiftItem("taj", "Taj Palace", "ताज महल", "🕌", 2500, "Luxury", 0xFFFF8C1A),
        GiftItem("diwali", "Diwali Skyshow", "आतिशबाजी", "🎆", 5000, "Luxury", 0xFFFF2E7E),
    )

    val coinPacks = listOf(
        CoinPack("pack_500", coins = 500, bonusCoins = 50, priceInr = 49, badge = "Starter"),
        CoinPack("pack_1100", coins = 1100, bonusCoins = 150, priceInr = 99, badge = "Popular"),
        CoinPack("pack_3000", coins = 3000, bonusCoins = 500, priceInr = 249, badge = "Best Value"),
        CoinPack("pack_6500", coins = 6500, bonusCoins = 1200, priceInr = 499),
        CoinPack("pack_14000", coins = 14000, bonusCoins = 3000, priceInr = 999, badge = "VIP"),
    )

    val showcaseStreams = listOf(
        StreamRoomUi(
            id = "show_ananya_mumbai",
            hostId = "creator_ananya",
            hostName = "Ananya Verma",
            handle = "@ananyasingh_live",
            title = "Late Night Bollywood Unplugged & Requests",
            category = "Music",
            city = "Mumbai",
            language = "Hindi",
            mode = StreamMode.SOLO,
            avatarKey = "bollywood",
            viewerCount = 4820,
            likesCount = 19400,
            giftCoins = 42800,
            verifiedCreator = true,
        ),
        StreamRoomUi(
            id = "show_pk_arjun_kavya",
            hostId = "creator_arjun",
            hostName = "Arjun Malhotra",
            handle = "@arjunbeats_blr",
            title = "Grand PK Battle: Acoustic vs Classical!",
            category = "PK Battles",
            city = "Bengaluru",
            language = "Hindi",
            mode = StreamMode.PK_BATTLE,
            avatarKey = "pk_dj",
            secondaryAvatarKey = "dance",
            pkOpponentName = "Kavya Nair",
            viewerCount = 6310,
            likesCount = 31200,
            giftCoins = 89500,
            pkScoreA = 14200,
            pkScoreB = 12850,
            verifiedCreator = true,
        ),
        StreamRoomUi(
            id = "show_kavya_jaipur",
            hostId = "creator_kavya",
            hostName = "Kavya Nair",
            handle = "@kavya_ghungroo",
            title = "Festive Semi-Classical Fusion Live Stage",
            category = "Dance",
            city = "Jaipur",
            language = "Hindi",
            mode = StreamMode.SOLO,
            avatarKey = "dance",
            viewerCount = 3190,
            likesCount = 15800,
            giftCoins = 31400,
            verifiedCreator = true,
        ),
        StreamRoomUi(
            id = "show_rohan_delhi",
            hostId = "creator_rohan",
            hostName = "Rohan Kapoor",
            handle = "@chai_with_rohan",
            title = "Delhi Chai & Chill • Real Talk Q&A",
            category = "Desi Chat",
            city = "Delhi NCR",
            language = "Punjabi",
            mode = StreamMode.SOLO,
            avatarKey = "podcast",
            viewerCount = 2470,
            likesCount = 11200,
            giftCoins = 22900,
            verifiedCreator = true,
        ),
        StreamRoomUi(
            id = "show_party_mehfil",
            hostId = "creator_meera",
            hostName = "Meera Joshi",
            handle = "@mehfil_nights",
            title = "Sufi & Ghazal Audio Party • Open Mic",
            category = "Audio Party",
            city = "Pune",
            language = "Marathi",
            mode = StreamMode.AUDIO_PARTY,
            avatarKey = "bollywood",
            viewerCount = 1890,
            likesCount = 8750,
            giftCoins = 18300,
            verifiedCreator = true,
            activeSpeakers = 5,
        ),
        StreamRoomUi(
            id = "show_pk_rohan_ananya",
            hostId = "creator_rohan_pk",
            hostName = "Rohan Kapoor",
            handle = "@chai_with_rohan",
            title = "Rapid Fire PK: Delhi vs Mumbai Fans",
            category = "PK Battles",
            city = "Delhi NCR",
            language = "Hindi",
            mode = StreamMode.PK_BATTLE,
            avatarKey = "podcast",
            secondaryAvatarKey = "bollywood",
            pkOpponentName = "Ananya Verma",
            viewerCount = 3840,
            likesCount = 18600,
            giftCoins = 54100,
            pkScoreA = 9100,
            pkScoreB = 10450,
            verifiedCreator = true,
        ),
        StreamRoomUi(
            id = "show_party_dhol",
            hostId = "creator_kabir",
            hostName = "Kabir Gill",
            handle = "@kabir_dhol_club",
            title = "Punjabi Vibe Room • 8 Seats Open",
            category = "Audio Party",
            city = "Chandigarh",
            language = "Punjabi",
            mode = StreamMode.AUDIO_PARTY,
            avatarKey = "pk_dj",
            viewerCount = 1520,
            likesCount = 6900,
            giftCoins = 14200,
            verifiedCreator = false,
            activeSpeakers = 6,
        ),
        StreamRoomUi(
            id = "show_nearby_devika",
            hostId = "creator_devika",
            hostName = "Devika Rao",
            handle = "@devika_moves",
            title = "Garba & Bollywood Hookstep Jam",
            category = "Dance",
            city = "Hyderabad",
            language = "Telugu",
            mode = StreamMode.SOLO,
            avatarKey = "dance",
            viewerCount = 1280,
            likesCount = 5430,
            giftCoins = 9800,
            verifiedCreator = true,
        ),
    )

    val creatorLeaderboard = listOf(
        LeaderboardEntry(1, "creator_arjun", "Arjun Malhotra", "Bengaluru", "Hindi", "pk_dj", 184200, "PK Battles"),
        LeaderboardEntry(2, "creator_ananya", "Ananya Verma", "Mumbai", "Hindi", "bollywood", 162900, "Music"),
        LeaderboardEntry(3, "creator_kavya", "Kavya Nair", "Jaipur", "Hindi", "dance", 141600, "Dance"),
        LeaderboardEntry(4, "creator_rohan", "Rohan Kapoor", "Delhi NCR", "Punjabi", "podcast", 98400, "Desi Chat"),
        LeaderboardEntry(5, "creator_meera", "Meera Joshi", "Pune", "Marathi", "bollywood", 76500, "Audio Party"),
        LeaderboardEntry(6, "creator_kabir", "Kabir Gill", "Chandigarh", "Punjabi", "pk_dj", 64300, "Audio Party"),
        LeaderboardEntry(7, "creator_devika", "Devika Rao", "Hyderabad", "Telugu", "dance", 53800, "Dance"),
    )

    val gifterLeaderboard = listOf(
        LeaderboardEntry(1, "fan_vikram", "Vikramaditya S.", "Mumbai", "Hindi", "podcast", 95200, "VIP Lv. 42"),
        LeaderboardEntry(2, "fan_neha", "Neha Sharma", "Delhi NCR", "Hindi", "bollywood", 81400, "VIP Lv. 38"),
        LeaderboardEntry(3, "fan_siddharth", "Siddharth K.", "Bengaluru", "English", "pk_dj", 69800, "VIP Lv. 35"),
        LeaderboardEntry(4, "fan_priya", "Priya Menon", "Chennai", "Tamil", "dance", 54100, "Fan Lv. 29"),
        LeaderboardEntry(5, "fan_aditya", "Aditya Kulkarni", "Pune", "Marathi", "podcast", 42600, "Fan Lv. 24"),
    )

    fun starterMessagesFor(room: StreamRoomUi): List<ChatMessageDoc> = listOf(
        ChatMessageDoc(
            id = "seed_1",
            roomId = room.id,
            senderId = "sys",
            senderName = "Mela Live",
            senderLevel = 99L,
            body = "Welcome to ${room.hostName}'s room! Be respectful and enjoy the show.",
            msgType = MessageType.SYSTEM.wireName,
        ),
        ChatMessageDoc(
            id = "seed_2",
            roomId = room.id,
            senderId = "viewer_1",
            senderName = "Priya_Mumbai",
            senderLevel = 14L,
            body = "Namaste from Bandra! Sound quality is super crisp today ✨",
            msgType = MessageType.CHAT.wireName,
        ),
        ChatMessageDoc(
            id = "seed_3",
            roomId = room.id,
            senderId = "viewer_2",
            senderName = "Kabir_BLR",
            senderLevel = 22L,
            body = "sent Kulhad Chai ☕",
            msgType = MessageType.GIFT.wireName,
            giftName = "Kulhad Chai",
            giftCoins = 10L,
        ),
        ChatMessageDoc(
            id = "seed_4",
            roomId = room.id,
            senderId = "viewer_3",
            senderName = "Riya_Jaipur",
            senderLevel = 9L,
            body = if (room.mode == StreamMode.PK_BATTLE) {
                "Go team ${room.hostName}! Drop dhols & diyas! 🔥"
            } else {
                "Can you do one classic 90s Bollywood song next?"
            },
            msgType = MessageType.CHAT.wireName,
        ),
    )

    fun formatCompactCount(value: Int): String = when {
        value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f)
        value >= 1_000 -> String.format("%.1fK", value / 1_000f)
        else -> value.toString()
    }
}
