package com.saksham.inclusive

enum class ThemeMode {
    WARM_ORANGE,
    ROYAL_BLUE,
    DARK,
    HIGH_CONTRAST
}

enum class ExperienceMode {
    STANDARD,
    ACCESSIBLE
}

enum class MainTab {
    SHOWCASE,
    WORKSHOPS,
    SEARCH,
    MESSAGES
}

enum class UserRole {
    GUEST,
    CUSTOMER,
    CREATOR
}

data class UserAccount(
    val name: String,
    val contact: String,
    val role: UserRole,
    val id: String = ""
)

data class Offering(
    val id: String,
    val title: String,
    val type: String, // "Service" or "Product"
    val priceLabel: String,
    val description: String
)

data class CreatorProfile(
    val id: String,
    val name: String,
    val handle: String,
    val role: String,
    val location: String,
    val bio: String,
    val skills: List<String>,
    val accessibilityTags: List<String>,
    val initials: String,
    val avatarColorHex: Long,
    val avatarUrl: String = "",
    val offerings: List<Offering>
)

data class ShowcasePost(
    val id: String,
    val creatorId: String,
    val title: String,
    val caption: String,
    val categoryTag: String,
    val audioDescription: String,
    val videoUrl: String,
    val likesCount: Int,
    val durationLabel: String
)

data class WorkshopItem(
    val id: String,
    val title: String,
    val hostName: String,
    val creatorId: String,
    val dateLabel: String,
    val format: String,
    val summary: String,
    val isFree: Boolean
)

data class ChatMessage(
    val id: String,
    val fromMe: Boolean,
    val text: String,
    val timeLabel: String
)

data class ChatThread(
    val creatorId: String,
    val messages: List<ChatMessage>
)

data class PostComment(
    val id: String,
    val postId: String,
    val authorName: String,
    val body: String,
    val timeLabel: String
)

data class WelfareScheme(
    val id: String,
    val title: String,
    val organisation: String,
    val summary: String,
    val eligibility: String,
    val url: String = "",
    val phone: String = ""
)

data class OrderRequest(
    val id: String,
    val buyerId: String,
    val sellerId: String,
    val offeringTitle: String,
    val priceLabel: String,
    val notes: String,
    val status: String, // "Pending", "Accepted", "Completed"
    val timeLabel: String
)
