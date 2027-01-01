package com.example.data.model

object SirajganjConstants {
    const val OFFICIAL_ADMIN_USER_ID = "4a0a525e-fa03-4572-8254-aea00e57d9d4"
    const val ALL_UPAZILAS = "সব উপজেলা"
    const val DISTRICT_WIDE = "সমগ্র সিরাজগঞ্জ জেলা"

    val UPAZILAS: List<String> = listOf(
        ALL_UPAZILAS,
        "সিরাজগঞ্জ সদর",
        "উল্লাপাড়া",
        "শাহজাদপুর",
        "বেলকুচি",
        "কাজীপুর",
        "রায়গঞ্জ",
        "তাড়াশ",
        "কামারখন্দ",
        "চৌহালী"
    )

    val UPAZILAS_ONLY: List<String> = UPAZILAS.drop(1)

    val POST_UPAZILAS: List<String> = listOf(DISTRICT_WIDE) + UPAZILAS_ONLY

    const val ALL_BLOOD_GROUPS = "সব গ্রুপ"
    val BLOOD_GROUPS: List<String> = listOf(
        ALL_BLOOD_GROUPS,
        "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"
    )

    val BLOOD_GROUPS_ONLY: List<String> = BLOOD_GROUPS.drop(1)
}

enum class BottomNavDestination(val labelBn: String) {
    HOME("হোম"),
    COMMUNITY("কমিউনিটি"),
    BLOOD("ব্লাড"),
    TRANSPORT("যাতায়াত"),
    PROFILE("প্রোফাইল")
}

enum class HomeModuleTab(val labelBn: String) {
    EMERGENCY("জরুরি সেবা"),
    HEALTH("হাসপাতাল ও ডাক্তার"),
    SPORTS("খেলাধুলা"),
    BLOOD("ব্লাড ডোনার"),
    TRANSPORT("যাতায়াত"),
    PLACES("দর্শনীয় স্থান")
}

enum class EmergencyType(val labelBn: String) {
    NATIONAL_HOTLINE("জাতীয় হটলাইন"),
    POLICE("পুলিশ ও থানা"),
    FIRE_SERVICE("ফায়ার সার্ভিস"),
    AMBULANCE("অ্যাম্বুলেন্স"),
    ELECTRICITY("বিদ্যুৎ অফিস")
}

data class EmergencyService(
    val id: String,
    val name: String,
    val type: EmergencyType,
    val phone: String,
    val upazila: String,
    val address: String,
    val isNational: Boolean = false,
    val isVerified: Boolean = true,
    val isDemo: Boolean = true
)

enum class HealthType(val labelBn: String) {
    HOSPITAL("হাসপাতাল"),
    CLINIC("ক্লিনিক"),
    DOCTOR("বিশেষজ্ঞ ডাক্তার")
}

data class HealthService(
    val id: String,
    val name: String,
    val type: HealthType,
    val specialty: String,
    val chamberTime: String,
    val phone: String,
    val upazila: String,
    val address: String,
    val isVerified: Boolean = true,
    val isDemo: Boolean = true
)

data class BloodDonor(
    val id: String,
    val name: String,
    val bloodGroup: String,
    val upazila: String,
    val phone: String,
    val whatsappNumber: String? = null,
    val lastDonatedDate: String,
    val isAvailable: Boolean = true,
    val userId: String? = null,
    val isVerified: Boolean = true,
    val isDemo: Boolean = true
)

enum class TransportMode(val labelBn: String) {
    TRAIN("ট্রেন"),
    BUS("বাস")
}

data class TransportSchedule(
    val id: String,
    val name: String,
    val mode: TransportMode,
    val route: String,
    val departureTime: String,
    val stationOrCounter: String,
    val phone: String,
    val upazila: String,
    val notes: String = "",
    val isVerified: Boolean = true,
    val isDemo: Boolean = true
)

data class HeritagePlace(
    val id: String,
    val name: String,
    val upazila: String,
    val description: String,
    val mapsUrl: String,
    val imageKey: String,
    val categoryTag: String,
    val isVerified: Boolean = true,
    val isDemo: Boolean = true
)

data class CommunityPost(
    val id: String,
    val userId: String,
    val authorName: String,
    val upazila: String,
    val title: String = "",
    val content: String,
    val photoUrl: String? = null,
    val localDrawableKey: String? = null,
    val avatarUrl: String? = null,
    val createdAt: String,
    val reportCount: Int = 0,
    val isHidden: Boolean = false,
    val isVerified: Boolean = false,
    val isOfficial: Boolean = false,
    val isDemo: Boolean = true
)

data class ItemReview(
    val id: String,
    val itemId: String,
    val itemCategory: String,
    val userId: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val avatarUrl: String? = null,
    val createdAt: String,
    val isDemo: Boolean = true
)

data class PostComment(
    val id: String,
    val postId: String,
    val userId: String,
    val authorName: String,
    val avatarUrl: String? = null,
    val comment: String,
    val parentCommentId: String? = null,
    val createdAt: String,
    val isOfficial: Boolean = false
)

data class ProfileSummary(
    val id: String,
    val fullName: String,
    val avatarUrl: String? = null,
    val role: String = "user",
    val bio: String? = null
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val message: String,
    val createdAt: String,
    val isRead: Boolean = false,
    val isDemo: Boolean = false
)

data class ChatConversation(
    val partnerId: String,
    val partnerName: String,
    val partnerAvatarUrl: String? = null,
    val lastMessage: String,
    val lastTimestamp: String,
    val unreadCount: Int = 0,
    val isBloodContext: Boolean = false
)

data class ChatPartnerTarget(
    val userId: String,
    val name: String,
    val avatarUrl: String? = null,
    val isBloodContext: Boolean = false
)

data class AppPopup(
    val id: String,
    val title: String,
    val message: String,
    val imageUrl: String? = null,
    val buttonLabel: String? = null,
    val linkUrl: String? = null,
    val isActive: Boolean = true,
    val createdAt: String = ""
)

data class NoticeItem(
    val id: String,
    val title: String,
    val body: String,
    val linkUrl: String? = null,
    val buttonLabel: String? = null,
    val isActive: Boolean = true,
    val createdAt: String = ""
)

data class HeroSlide(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String? = null,
    val localDrawableKey: String? = null,
    val linkUrl: String? = null,
    val isSponsored: Boolean = false,
    val sortOrder: Int = 0,
    val isActive: Boolean = true,
    val isDemo: Boolean = true
)

enum class SportType(val labelBn: String) {
    FOOTBALL("ফুটবল"),
    CRICKET("ক্রিকেট"),
    BADMINTON("ব্যাডমিন্টন"),
    VOLLEYBALL("ভলিবল"),
    OTHER("অন্যান্য")
}

enum class MatchStatus(val labelBn: String) {
    UPCOMING("আসন্ন"),
    LIVE("চলছে"),
    FINISHED("সমাপ্ত")
}

data class SportsEvent(
    val id: String,
    val title: String,
    val sportType: SportType,
    val status: MatchStatus,
    val teamA: String,
    val teamB: String,
    val venue: String,
    val upazila: String,
    val matchDateTime: String,
    val scoreOrResult: String = "",
    val posterUrl: String? = null,
    val localDrawableKey: String? = null,
    val organizerUserId: String = "",
    val isVerified: Boolean = false,
    val isDemo: Boolean = true,
    val matchTeams: String = "",
    val eventDate: String = "",
    val eventTime: String = "",
    val isHidden: Boolean = false
)

enum class SubmissionCategory(val labelBn: String) {
    EMERGENCY("জরুরি সেবা"),
    HEALTH("হাসপাতাল ও ডাক্তার"),
    TRANSPORT("যাতায়াত"),
    PLACES("দর্শনীয় স্থান")
}

data class PendingSubmission(
    val id: String,
    val category: SubmissionCategory,
    val title: String,
    val subtitle: String,
    val phone: String,
    val upazila: String,
    val addressOrTime: String,
    val submittedByEmail: String,
    val submittedAt: String,
    val isVerified: Boolean = false
)

enum class UserRole(val labelBn: String) {
    GUEST("অতিথি"),
    USER("নিবন্ধিত ব্যবহারকারী"),
    ADMIN("অ্যাডমিন")
}

data class UserSession(
    val id: String,
    val email: String,
    val displayName: String,
    val role: UserRole,
    val accessToken: String = "",
    val refreshToken: String = "",
    val avatarUrl: String? = null,
    val bio: String? = null,
    val isDemoSession: Boolean = false
)
