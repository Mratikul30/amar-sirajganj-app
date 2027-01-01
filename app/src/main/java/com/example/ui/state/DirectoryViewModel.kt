package com.example.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalSessionStore
import com.example.data.model.AppPopup
import com.example.data.model.BloodDonor
import com.example.data.model.BottomNavDestination
import com.example.data.model.ChatConversation
import com.example.data.model.ChatMessage
import com.example.data.model.ChatPartnerTarget
import com.example.data.model.CommunityPost
import com.example.data.model.EmergencyService
import com.example.data.model.EmergencyType
import com.example.data.model.HealthService
import com.example.data.model.HealthType
import com.example.data.model.HeritagePlace
import com.example.data.model.HeroSlide
import com.example.data.model.HomeModuleTab
import com.example.data.model.ItemReview
import com.example.data.model.MatchStatus
import com.example.data.model.NoticeItem
import com.example.data.model.PendingSubmission
import com.example.data.model.PostComment
import com.example.data.model.ProfileSummary
import com.example.data.model.SirajganjConstants
import com.example.data.model.SportType
import com.example.data.model.SportsEvent
import com.example.data.model.SubmissionCategory
import com.example.data.model.TransportMode
import com.example.data.model.TransportSchedule
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.remote.DirectoryApi
import com.example.data.remote.SupabaseRealtimeClient
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.ThemeMode
import com.example.ui.util.compressImageForUpload
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class ReviewTarget(
    val itemId: String,
    val itemName: String,
    val itemCategory: String
)

enum class PendingAction {
    OPEN_DONOR_FORM,
    OPEN_SUBMIT_SERVICE,
    OPEN_POST_COMPOSER,
    OPEN_SPORTS_FORM,
    OPEN_INBOX,
    OPEN_CHAT
}

data class DirectoryUiState(
    val isLoading: Boolean = true,
    val isDemoMode: Boolean = true,
    val isAuthenticating: Boolean = false,
    val isPublishingPost: Boolean = false,
    val isPublishingMatch: Boolean = false,
    val isUploadingSlide: Boolean = false,
    val authError: String? = null,
    val language: AppLanguage = AppLanguage.BN,
    val themePalette: AppThemePalette = AppThemePalette.JAMUNA_TEAL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedBottomTab: BottomNavDestination = BottomNavDestination.HOME,
    val selectedHomeTab: HomeModuleTab = HomeModuleTab.EMERGENCY,
    val searchQuery: String = "",
    val selectedUpazila: String = SirajganjConstants.ALL_UPAZILAS,
    val selectedBloodGroup: String = SirajganjConstants.ALL_BLOOD_GROUPS,
    val onlyAvailableDonors: Boolean = false,
    val selectedEmergencyType: EmergencyType? = null,
    val selectedHealthType: HealthType? = null,
    val selectedTransportMode: TransportMode? = null,
    val selectedSportType: SportType? = null,
    val selectedMatchStatus: MatchStatus? = null,
    val emergencyServices: List<EmergencyService> = emptyList(),
    val healthServices: List<HealthService> = emptyList(),
    val bloodDonors: List<BloodDonor> = emptyList(),
    val transportSchedules: List<TransportSchedule> = emptyList(),
    val heritagePlaces: List<HeritagePlace> = emptyList(),
    val heroSlides: List<HeroSlide> = emptyList(),
    val sportsEvents: List<SportsEvent> = emptyList(),
    val communityPosts: List<CommunityPost> = emptyList(),
    val reportedPostIds: Set<String> = emptySet(),
    val postComments: List<PostComment> = emptyList(),
    val postLikesByPost: Map<String, Set<String>> = emptyMap(),
    val savedPostIds: Set<String> = emptySet(),
    val activePostDetail: CommunityPost? = null,
    val activeUserProfile: ChatPartnerTarget? = null,
    val activeCommentsPost: CommunityPost? = null,
    val isLoadingComments: Boolean = false,
    val isSubmittingComment: Boolean = false,
    val notices: List<NoticeItem> = emptyList(),
    val itemReviews: List<ItemReview> = emptyList(),
    val pendingSubmissions: List<PendingSubmission> = emptyList(),
    val session: UserSession? = null,
    val showAuthDialog: Boolean = false,
    val showDonorFormSheet: Boolean = false,
    val showSubmitServiceSheet: Boolean = false,
    val showPostComposerSheet: Boolean = false,
    val showSportsFormSheet: Boolean = false,
    val editingSportsEvent: SportsEvent? = null,
    val showAddSlideSheet: Boolean = false,
    val activeReviewTarget: ReviewTarget? = null,
    val pendingActionAfterAuth: PendingAction? = null,
    val pendingChatPartner: ChatPartnerTarget? = null,
    val profilesById: Map<String, ProfileSummary> = emptyMap(),
    val isUpdatingProfile: Boolean = false,
    val showEditNameDialog: Boolean = false,
    val activePopup: AppPopup? = null,
    val popupDismissedThisSession: Boolean = false,
    val chatMessages: List<ChatMessage> = emptyList(),
    val showInboxSheet: Boolean = false,
    val activeChatPartner: ChatPartnerTarget? = null,
    val isSendingMessage: Boolean = false,
    val snackbarMessage: String? = null
) {
    val isAdmin: Boolean get() = session?.role == UserRole.ADMIN
    val isLoggedIn: Boolean get() = session != null

    val myDonorProfile: BloodDonor?
        get() = session?.let { s -> bloodDonors.find { it.userId == s.id } }

    fun avatarUrlFor(userId: String?, fallback: String? = null): String? {
        if (!userId.isNullOrBlank()) {
            val fromProfile = profilesById[userId]?.avatarUrl
            if (!fromProfile.isNullOrBlank()) return fromProfile
            if (session?.id == userId && !session.avatarUrl.isNullOrBlank()) {
                return session.avatarUrl
            }
        }
        return fallback?.takeIf { it.isNotBlank() && it != "null" }
    }

    fun isAdminUser(userId: String?): Boolean {
        if (userId.isNullOrBlank()) return false
        if (userId == SirajganjConstants.OFFICIAL_ADMIN_USER_ID) return true
        if (session?.id == userId && session.role == UserRole.ADMIN) return true
        return profilesById[userId]?.role.equals("admin", ignoreCase = true)
    }

    fun isOfficialDonor(donor: BloodDonor): Boolean {
        val hasWhatsapp = !donor.whatsappNumber.isNullOrBlank() &&
            !donor.whatsappNumber.equals("null", ignoreCase = true)
        return donor.userId == SirajganjConstants.OFFICIAL_ADMIN_USER_ID ||
            hasWhatsapp ||
            isAdminUser(donor.userId)
    }

    fun likeCountFor(postId: String): Int = postLikesByPost[postId]?.size ?: 0

    fun isPostLikedByMe(postId: String): Boolean {
        val myId = session?.id ?: return false
        return postLikesByPost[postId]?.contains(myId) == true
    }

    fun isPostSaved(postId: String): Boolean = postId in savedPostIds

    val savedPosts: List<CommunityPost>
        get() = communityPosts.filter { !it.isHidden && it.id in savedPostIds }

    val unreadMessageCount: Int
        get() {
            val myId = session?.id ?: return 0
            return chatMessages.count { it.receiverId == myId && !it.isRead }
        }

    val conversations: List<ChatConversation>
        get() {
            val myId = session?.id ?: return emptyList()
            val grouped = chatMessages.groupBy { msg ->
                if (msg.senderId == myId) msg.receiverId else msg.senderId
            }
            return grouped.entries.mapNotNull { (partnerId, msgs) ->
                val last = msgs.maxByOrNull { it.createdAt } ?: return@mapNotNull null
                val donorMatch = bloodDonors.find { it.userId == partnerId }
                val postMatch = communityPosts.find { it.userId == partnerId }
                val profile = profilesById[partnerId]
                val name = profile?.fullName?.takeIf { it.isNotBlank() }
                    ?: donorMatch?.name?.takeIf { it.isNotBlank() }
                    ?: postMatch?.authorName?.takeIf { it.isNotBlank() }
                    ?: if (language == AppLanguage.BN) "নাগরিক" else "Member"
                val unread = msgs.count { it.receiverId == myId && !it.isRead }
                ChatConversation(
                    partnerId = partnerId,
                    partnerName = name,
                    partnerAvatarUrl = profile?.avatarUrl ?: postMatch?.avatarUrl,
                    lastMessage = last.message,
                    lastTimestamp = last.createdAt,
                    unreadCount = unread,
                    isBloodContext = donorMatch != null
                )
            }.sortedByDescending { it.lastTimestamp }
        }

    fun messagesForPartner(partnerId: String): List<ChatMessage> {
        val myId = session?.id ?: return emptyList()
        return chatMessages.filter {
            (it.senderId == myId && it.receiverId == partnerId) ||
                (it.senderId == partnerId && it.receiverId == myId)
        }.sortedBy { it.createdAt }
    }

    fun reviewsFor(itemId: String): List<ItemReview> =
        itemReviews.filter { it.itemId == itemId }

    fun averageRatingFor(itemId: String): Float? {
        val list = reviewsFor(itemId)
        if (list.isEmpty()) return null
        return list.map { it.rating }.average().toFloat()
    }

    private fun matchesUpazilaFilter(itemUpazila: String): Boolean {
        val trimmed = itemUpazila.trim()
        return selectedUpazila == SirajganjConstants.ALL_UPAZILAS ||
            trimmed == SirajganjConstants.DISTRICT_WIDE ||
            trimmed == selectedUpazila
    }

    val filteredEmergencyServices: List<EmergencyService>
        get() = emergencyServices
            .filter { item ->
                val matchUpazila = item.isNational || matchesUpazilaFilter(item.upazila)
                val matchType = selectedEmergencyType == null || item.type == selectedEmergencyType
                val matchQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.address.contains(searchQuery, ignoreCase = true) ||
                    item.phone.contains(searchQuery, ignoreCase = true) ||
                    item.upazila.contains(searchQuery, ignoreCase = true) ||
                    item.type.labelBn.contains(searchQuery, ignoreCase = true)
                matchUpazila && matchType && matchQuery
            }
            .sortedByDescending { it.isVerified }

    val filteredHealthServices: List<HealthService>
        get() = healthServices
            .filter { item ->
                val matchUpazila = matchesUpazilaFilter(item.upazila)
                val matchType = selectedHealthType == null || item.type == selectedHealthType
                val matchQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.specialty.contains(searchQuery, ignoreCase = true) ||
                    item.address.contains(searchQuery, ignoreCase = true) ||
                    item.upazila.contains(searchQuery, ignoreCase = true) ||
                    item.phone.contains(searchQuery, ignoreCase = true)
                matchUpazila && matchType && matchQuery
            }
            .sortedByDescending { it.isVerified }

    val filteredBloodDonors: List<BloodDonor>
        get() = bloodDonors
            .filter { item ->
                val matchUpazila = matchesUpazilaFilter(item.upazila)
                val matchGroup = selectedBloodGroup == SirajganjConstants.ALL_BLOOD_GROUPS ||
                    item.bloodGroup == selectedBloodGroup
                val matchAvailability = !onlyAvailableDonors || item.isAvailable
                val matchQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.bloodGroup.contains(searchQuery, ignoreCase = true) ||
                    item.upazila.contains(searchQuery, ignoreCase = true) ||
                    item.phone.contains(searchQuery, ignoreCase = true)
                matchUpazila && matchGroup && matchAvailability && matchQuery
            }
            .sortedByDescending { it.isVerified }

    val filteredTransportSchedules: List<TransportSchedule>
        get() = transportSchedules
            .filter { item ->
                val matchUpazila = matchesUpazilaFilter(item.upazila)
                val matchMode = selectedTransportMode == null || item.mode == selectedTransportMode
                val matchQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.route.contains(searchQuery, ignoreCase = true) ||
                    item.stationOrCounter.contains(searchQuery, ignoreCase = true) ||
                    item.upazila.contains(searchQuery, ignoreCase = true) ||
                    item.notes.contains(searchQuery, ignoreCase = true)
                matchUpazila && matchMode && matchQuery
            }
            .sortedByDescending { it.isVerified }

    val filteredHeritagePlaces: List<HeritagePlace>
        get() = heritagePlaces
            .filter { item ->
                val matchUpazila = matchesUpazilaFilter(item.upazila)
                val matchQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.description.contains(searchQuery, ignoreCase = true) ||
                    item.upazila.contains(searchQuery, ignoreCase = true) ||
                    item.categoryTag.contains(searchQuery, ignoreCase = true)
                matchUpazila && matchQuery
            }
            .sortedByDescending { it.isVerified }

    val activeHeroSlides: List<HeroSlide>
        get() = heroSlides
            .filter { it.isActive }
            .sortedBy { it.sortOrder }

    val sortedHeroSlides: List<HeroSlide>
        get() = heroSlides.sortedBy { it.sortOrder }

    val filteredSportsEvents: List<SportsEvent>
        get() = sportsEvents
            .filter { event ->
                val matchSport = selectedSportType == null || event.sportType == selectedSportType
                val matchStatus = selectedMatchStatus == null || event.status == selectedMatchStatus
                val matchUpazila = matchesUpazilaFilter(event.upazila)
                val matchQuery = searchQuery.isBlank() ||
                    event.title.contains(searchQuery, ignoreCase = true) ||
                    event.teamA.contains(searchQuery, ignoreCase = true) ||
                    event.teamB.contains(searchQuery, ignoreCase = true) ||
                    event.venue.contains(searchQuery, ignoreCase = true) ||
                    event.upazila.contains(searchQuery, ignoreCase = true) ||
                    event.sportType.labelBn.contains(searchQuery, ignoreCase = true)
                matchSport && matchStatus && matchUpazila && matchQuery
            }
            .sortedByDescending { it.isVerified }

    fun commentsFor(postId: String): List<PostComment> =
        postComments.filter { it.postId == postId }

    fun commentCountFor(postId: String): Int =
        postComments.count { it.postId == postId }

    val filteredCommunityPosts: List<CommunityPost>
        get() = communityPosts.filter { post ->
            if (post.isHidden) return@filter false
            val isDistrictWide = post.upazila.trim() == SirajganjConstants.DISTRICT_WIDE
            val matchUpazila = selectedUpazila == SirajganjConstants.ALL_UPAZILAS ||
                isDistrictWide ||
                post.upazila == selectedUpazila
            val matchQuery = searchQuery.isBlank() ||
                post.title.contains(searchQuery, ignoreCase = true) ||
                post.content.contains(searchQuery, ignoreCase = true) ||
                post.authorName.contains(searchQuery, ignoreCase = true) ||
                post.upazila.contains(searchQuery, ignoreCase = true)
            matchUpazila && matchQuery
        }
}

class DirectoryViewModel(application: Application) : AndroidViewModel(application) {
    private val api = DirectoryApi()
    private val realtimeClient = SupabaseRealtimeClient()
    private val sessionStore = LocalSessionStore(application.applicationContext)
    private var chatPollingJob: Job? = null

    private val _uiState = MutableStateFlow(DirectoryUiState())
    val uiState: StateFlow<DirectoryUiState> = _uiState.asStateFlow()

    init {
        api.setTokenRefreshListener { newAccess, newRefresh ->
            val current = _uiState.value.session ?: return@setTokenRefreshListener
            val updated = current.copy(accessToken = newAccess, refreshToken = newRefresh)
            sessionStore.saveSession(updated)
            _uiState.update { state ->
                if (state.session?.id == current.id) state.copy(session = updated) else state
            }
            realtimeClient.connect(newAccess)
        }
        observeRealtimeMessages()
        initialize()
    }

    private fun observeRealtimeMessages() {
        viewModelScope.launch {
            realtimeClient.incomingMessages.collect { incoming ->
                val session = _uiState.value.session ?: return@collect
                val isForMe = incoming.senderId == session.id || incoming.receiverId == session.id
                if (!isForMe) return@collect

                val openPartnerId = _uiState.value.activeChatPartner?.userId
                val shouldMarkRead = incoming.receiverId == session.id && incoming.senderId == openPartnerId

                _uiState.update { current ->
                    if (current.chatMessages.any { it.id == incoming.id }) {
                        current
                    } else {
                        val cleaned = if (incoming.senderId == session.id) {
                            current.chatMessages.filterNot {
                                it.id.startsWith("tmp-") && it.message == incoming.message && it.receiverId == incoming.receiverId
                            }
                        } else {
                            current.chatMessages
                        }
                        val nextMsg = if (shouldMarkRead) incoming.copy(isRead = true) else incoming
                        current.copy(chatMessages = cleaned + nextMsg)
                    }
                }

                if (shouldMarkRead && session.accessToken.isNotBlank()) {
                    api.markChatMessagesRead(incoming.senderId, session.id, session.accessToken)
                }
            }
        }
    }

    private fun connectRealtimeAndLoadChat(session: UserSession?) {
        if (session == null || !api.isLiveBackendConnected || session.accessToken.isBlank()) {
            realtimeClient.disconnect()
            return
        }
        realtimeClient.connect(session.accessToken)
        viewModelScope.launch {
            api.fetchChatMessages(session.id, session.accessToken).onSuccess { msgs ->
                _uiState.update { it.copy(chatMessages = msgs) }
            }
        }
    }

    private fun updateChatPollingLoop() {
        val shouldPoll = _uiState.value.showInboxSheet || _uiState.value.activeChatPartner != null
        if (!shouldPoll) {
            chatPollingJob?.cancel()
            chatPollingJob = null
            return
        }
        if (chatPollingJob?.isActive == true) return
        chatPollingJob = viewModelScope.launch {
            while (isActive) {
                delay(4_000L)
                val session = _uiState.value.session ?: continue
                if (session.accessToken.isBlank() || !api.isLiveBackendConnected) continue
                api.fetchChatMessages(session.id, session.accessToken).onSuccess { msgs ->
                    val openPartnerId = _uiState.value.activeChatPartner?.userId
                    val adjusted = if (openPartnerId != null) {
                        msgs.map {
                            if (it.senderId == openPartnerId && it.receiverId == session.id && !it.isRead) {
                                it.copy(isRead = true)
                            } else it
                        }
                    } else msgs
                    _uiState.update { it.copy(chatMessages = adjusted) }
                }
            }
        }
    }

    override fun onCleared() {
        chatPollingJob?.cancel()
        realtimeClient.disconnect()
        super.onCleared()
    }

    private fun initialize() {
        viewModelScope.launch {
            val rawSession = sessionStore.sessionFlow.first()
            // Clear any legacy demo session from previous app versions
            val savedSession = if (rawSession != null && (rawSession.isDemoSession || rawSession.accessToken.isBlank())) {
                sessionStore.clearSession()
                null
            } else {
                rawSession
            }
            val prefs = sessionStore.preferencesFlow.first()
            _uiState.update {
                it.copy(
                    session = savedSession,
                    language = prefs.language,
                    themePalette = prefs.palette,
                    themeMode = prefs.themeMode,
                    selectedUpazila = prefs.selectedUpazila ?: SirajganjConstants.ALL_UPAZILAS,
                    savedPostIds = prefs.savedPostIds,
                    isLoading = true
                )
            }
            delay(320)

            // Seed Supabase client with saved tokens BEFORE any authenticated request
            if (savedSession != null && savedSession.accessToken.isNotBlank()) {
                api.setSessionTokens(savedSession.accessToken, savedSession.refreshToken)
            } else {
                api.clearSessionTokens()
            }

            // Refresh role, name, avatar & bio silently in background
            val verifiedSession = if (savedSession != null && api.isLiveBackendConnected && savedSession.accessToken.isNotBlank()) {
                val fresh = api.refreshProfileFullDetails(savedSession.id, savedSession.accessToken)
                val latestAccess = api.currentAccessToken.ifBlank { savedSession.accessToken }
                val latestRefresh = api.currentRefreshToken.ifBlank { savedSession.refreshToken }
                savedSession.copy(
                    role = fresh.role,
                    displayName = fresh.fullName.ifBlank { savedSession.displayName },
                    avatarUrl = fresh.avatarUrl ?: savedSession.avatarUrl,
                    bio = fresh.bio ?: savedSession.bio,
                    accessToken = latestAccess,
                    refreshToken = latestRefresh
                ).also { sessionStore.saveSession(it) }
            } else {
                savedSession
            }

            val bundle = api.loadDirectoryBundle(verifiedSession)
            _uiState.update {
                it.copy(
                    session = verifiedSession,
                    isLoading = false,
                    isDemoMode = bundle.isDemoMode,
                    emergencyServices = bundle.emergencyServices,
                    healthServices = bundle.healthServices,
                    bloodDonors = bundle.bloodDonors,
                    transportSchedules = bundle.transportSchedules,
                    heritagePlaces = bundle.heritagePlaces,
                    heroSlides = bundle.heroSlides,
                    sportsEvents = bundle.sportsEvents,
                    communityPosts = bundle.communityPosts,
                    postComments = bundle.postComments,
                    postLikesByPost = bundle.postLikesByPost,
                    itemReviews = bundle.itemReviews,
                    pendingSubmissions = bundle.pendingSubmissions,
                    profilesById = bundle.profilesById,
                    notices = bundle.notices,
                    activePopup = bundle.activePopup
                )
            }
            connectRealtimeAndLoadChat(verifiedSession)
        }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch { sessionStore.saveLanguage(language) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        setLanguage(next)
    }

    fun setThemePalette(palette: AppThemePalette) {
        _uiState.update { it.copy(themePalette = palette) }
        viewModelScope.launch { sessionStore.saveThemePalette(palette) }
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch { sessionStore.saveThemeMode(mode) }
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(350)
            val currentSession = _uiState.value.session
            val refreshedSession = if (currentSession != null && api.isLiveBackendConnected && currentSession.accessToken.isNotBlank()) {
                val fresh = api.refreshProfileFullDetails(currentSession.id, currentSession.accessToken)
                currentSession.copy(
                    role = fresh.role,
                    displayName = fresh.fullName.ifBlank { currentSession.displayName },
                    avatarUrl = fresh.avatarUrl ?: currentSession.avatarUrl,
                    bio = fresh.bio ?: currentSession.bio
                ).also { sessionStore.saveSession(it) }
            } else currentSession

            val bundle = api.loadDirectoryBundle(refreshedSession)
            _uiState.update { current ->
                current.copy(
                    session = refreshedSession,
                    isLoading = false,
                    isDemoMode = bundle.isDemoMode,
                    emergencyServices = bundle.emergencyServices,
                    healthServices = bundle.healthServices,
                    bloodDonors = bundle.bloodDonors,
                    transportSchedules = bundle.transportSchedules,
                    heritagePlaces = bundle.heritagePlaces,
                    heroSlides = bundle.heroSlides,
                    sportsEvents = bundle.sportsEvents,
                    communityPosts = bundle.communityPosts,
                    postComments = bundle.postComments,
                    postLikesByPost = bundle.postLikesByPost,
                    itemReviews = bundle.itemReviews,
                    pendingSubmissions = bundle.pendingSubmissions,
                    profilesById = bundle.profilesById,
                    notices = bundle.notices,
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        "তথ্য হালনাগাদ হয়েছে"
                    } else {
                        "Information updated"
                    }
                )
            }
            if (refreshedSession != null && refreshedSession.accessToken.isNotBlank()) {
                api.fetchChatMessages(refreshedSession.id, refreshedSession.accessToken).onSuccess { msgs ->
                    _uiState.update { it.copy(chatMessages = msgs) }
                }
            }
        }
    }

    fun selectBottomTab(tab: BottomNavDestination) {
        _uiState.update { it.copy(selectedBottomTab = tab) }
    }

    fun selectHomeTab(tab: HomeModuleTab) {
        _uiState.update { it.copy(selectedHomeTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectUpazila(upazila: String) {
        _uiState.update { it.copy(selectedUpazila = upazila) }
        viewModelScope.launch { sessionStore.saveSelectedUpazila(upazila) }
    }

    fun selectBloodGroup(group: String) {
        _uiState.update { it.copy(selectedBloodGroup = group) }
    }

    fun toggleOnlyAvailableDonors() {
        _uiState.update { it.copy(onlyAvailableDonors = !it.onlyAvailableDonors) }
    }

    fun selectEmergencyType(type: EmergencyType?) {
        _uiState.update { it.copy(selectedEmergencyType = type) }
    }

    fun selectHealthType(type: HealthType?) {
        _uiState.update { it.copy(selectedHealthType = type) }
    }

    fun selectTransportMode(mode: TransportMode?) {
        _uiState.update { it.copy(selectedTransportMode = mode) }
    }

    fun selectSportType(type: SportType?) {
        _uiState.update { it.copy(selectedSportType = type) }
    }

    fun selectMatchStatus(status: MatchStatus?) {
        _uiState.update { it.copy(selectedMatchStatus = status) }
    }

    fun openAuthDialog() {
        _uiState.update { it.copy(showAuthDialog = true, authError = null) }
    }

    fun dismissAuthDialog() {
        _uiState.update {
            it.copy(showAuthDialog = false, authError = null, pendingActionAfterAuth = null)
        }
    }

    fun requestDonorRegistration() {
        if (_uiState.value.isLoggedIn) {
            _uiState.update { it.copy(showDonorFormSheet = true) }
        } else {
            _uiState.update {
                it.copy(
                    showAuthDialog = true,
                    authError = null,
                    pendingActionAfterAuth = PendingAction.OPEN_DONOR_FORM
                )
            }
        }
    }

    fun dismissDonorForm() {
        _uiState.update { it.copy(showDonorFormSheet = false) }
    }

    fun requestSubmitService() {
        if (_uiState.value.isLoggedIn) {
            _uiState.update { it.copy(showSubmitServiceSheet = true) }
        } else {
            _uiState.update {
                it.copy(
                    showAuthDialog = true,
                    authError = null,
                    pendingActionAfterAuth = PendingAction.OPEN_SUBMIT_SERVICE
                )
            }
        }
    }

    fun dismissSubmitServiceForm() {
        _uiState.update { it.copy(showSubmitServiceSheet = false) }
    }

    fun requestPostComposer() {
        if (_uiState.value.isLoggedIn) {
            _uiState.update { it.copy(showPostComposerSheet = true) }
        } else {
            _uiState.update {
                it.copy(
                    showAuthDialog = true,
                    authError = null,
                    pendingActionAfterAuth = PendingAction.OPEN_POST_COMPOSER
                )
            }
        }
    }

    fun dismissPostComposer() {
        _uiState.update { it.copy(showPostComposerSheet = false) }
    }

    fun requestAddSportsEvent() {
        if (_uiState.value.isLoggedIn) {
            _uiState.update { it.copy(showSportsFormSheet = true, editingSportsEvent = null) }
        } else {
            _uiState.update {
                it.copy(
                    showAuthDialog = true,
                    authError = null,
                    pendingActionAfterAuth = PendingAction.OPEN_SPORTS_FORM
                )
            }
        }
    }

    fun openEditSportsEvent(event: SportsEvent) {
        val session = _uiState.value.session ?: return
        val canEdit = session.role == UserRole.ADMIN || event.organizerUserId == session.id
        if (!canEdit) return
        _uiState.update { it.copy(showSportsFormSheet = true, editingSportsEvent = event) }
    }

    fun dismissSportsForm() {
        _uiState.update { it.copy(showSportsFormSheet = false, editingSportsEvent = null) }
    }

    fun openAddSlideSheet() {
        if (!_uiState.value.isAdmin) return
        _uiState.update { it.copy(showAddSlideSheet = true) }
    }

    fun dismissAddSlideSheet() {
        _uiState.update { it.copy(showAddSlideSheet = false) }
    }

    fun openReviewsSheet(target: ReviewTarget) {
        _uiState.update { it.copy(activeReviewTarget = target) }
    }

    fun dismissReviewsSheet() {
        _uiState.update { it.copy(activeReviewTarget = null) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun signInWithEmail(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            _uiState.update {
                it.copy(
                    authError = if (it.language == AppLanguage.BN) {
                        "সঠিক ইমেইল ও কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড দিন।"
                    } else {
                        "Enter a valid email and a password of at least 6 characters."
                    }
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthenticating = true, authError = null) }
            api.signInWithEmail(email.trim(), password)
                .onSuccess { completeSignIn(it) }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthenticating = false,
                            authError = err.message ?: "Login failed"
                        )
                    }
                }
        }
    }

    fun signUpWithEmail(fullName: String, email: String, password: String) {
        if (fullName.isBlank() || email.isBlank() || password.length < 6) {
            _uiState.update {
                it.copy(
                    authError = if (it.language == AppLanguage.BN) {
                        "নাম, সঠিক ইমেইল ও পাসওয়ার্ড (৬+ অক্ষর) পূরণ করুন।"
                    } else {
                        "Please fill in name, valid email, and password (6+ chars)."
                    }
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthenticating = true, authError = null) }
            api.signUpWithEmail(email.trim(), password, fullName.trim())
                .onSuccess { completeSignIn(it) }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthenticating = false,
                            authError = err.message ?: "Sign up failed"
                        )
                    }
                }
        }
    }

    fun googleAuthUrl(): String = api.googleAuthUrl()
    fun isLiveBackendConnected(): Boolean = api.isLiveBackendConnected

    private suspend fun completeSignIn(session: UserSession) {
        api.setSessionTokens(session.accessToken, session.refreshToken)
        sessionStore.saveSession(session)
        var chatTargetToOpen: ChatPartnerTarget? = null
        var shouldOpenInbox = false
        _uiState.update { current ->
            val nextAction = current.pendingActionAfterAuth
            if (nextAction == PendingAction.OPEN_INBOX) shouldOpenInbox = true
            if (nextAction == PendingAction.OPEN_CHAT) chatTargetToOpen = current.pendingChatPartner
            val updatedProfiles = current.profilesById + (
                session.id to ProfileSummary(
                    id = session.id,
                    fullName = session.displayName,
                    avatarUrl = session.avatarUrl,
                    role = if (session.role == UserRole.ADMIN) "admin" else "user",
                    bio = session.bio
                )
            )
            current.copy(
                session = session,
                profilesById = updatedProfiles,
                isAuthenticating = false,
                authError = null,
                showAuthDialog = false,
                pendingActionAfterAuth = null,
                pendingChatPartner = null,
                showDonorFormSheet = nextAction == PendingAction.OPEN_DONOR_FORM,
                showSubmitServiceSheet = nextAction == PendingAction.OPEN_SUBMIT_SERVICE,
                showPostComposerSheet = nextAction == PendingAction.OPEN_POST_COMPOSER,
                showSportsFormSheet = nextAction == PendingAction.OPEN_SPORTS_FORM,
                showInboxSheet = shouldOpenInbox,
                activeChatPartner = chatTargetToOpen,
                editingSportsEvent = null,
                snackbarMessage = if (current.language == AppLanguage.BN) {
                    "স্বাগতম, ${session.displayName}"
                } else {
                    "Welcome, ${session.displayName}"
                }
            )
        }
        connectRealtimeAndLoadChat(session)
        if (shouldOpenInbox || chatTargetToOpen != null) {
            updateChatPollingLoop()
        }
    }

    fun signOut() {
        api.clearSessionTokens()
        realtimeClient.disconnect()
        chatPollingJob?.cancel()
        chatPollingJob = null
        viewModelScope.launch {
            sessionStore.clearSession()
            _uiState.update {
                it.copy(
                    session = null,
                    chatMessages = emptyList(),
                    showInboxSheet = false,
                    activeChatPartner = null,
                    showEditNameDialog = false,
                    snackbarMessage = if (it.language == AppLanguage.BN) "সফলভাবে লগআউট হয়েছে" else "Signed out"
                )
            }
        }
    }

    // ---------- Post-Splash Popup ----------

    fun dismissAppPopup() {
        _uiState.update { it.copy(popupDismissedThisSession = true) }
    }

    // ---------- Profile Photo & Edit Name (never modifies role) ----------

    fun openEditNameDialog() {
        if (!_uiState.value.isLoggedIn) return
        _uiState.update { it.copy(showEditNameDialog = true) }
    }

    fun dismissEditNameDialog() {
        _uiState.update { it.copy(showEditNameDialog = false) }
    }

    fun updateDisplayName(newName: String) {
        updateProfileNameAndBio(newName, _uiState.value.session?.bio.orEmpty())
    }

    fun updateProfileNameAndBio(newName: String, newBio: String) {
        val session = _uiState.value.session ?: return
        val trimmedName = newName.trim()
        if (trimmedName.isBlank()) return
        val trimmedBio = newBio.trim().take(600)
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingProfile = true) }
            val result = api.updateProfile(
                userId = session.id,
                fullName = trimmedName,
                avatarUrl = null,
                bio = trimmedBio,
                accessToken = session.accessToken
            )
            if (result.isSuccess) {
                val serverProfile = result.getOrNull()
                val latestSession = _uiState.value.session ?: session
                val updated = latestSession.copy(
                    displayName = serverProfile?.fullName?.takeIf { it.isNotBlank() } ?: trimmedName,
                    bio = if (serverProfile != null) serverProfile.bio else trimmedBio.ifBlank { null },
                    avatarUrl = serverProfile?.avatarUrl ?: latestSession.avatarUrl,
                    accessToken = api.currentAccessToken.ifBlank { latestSession.accessToken },
                    refreshToken = api.currentRefreshToken.ifBlank { latestSession.refreshToken }
                )
                sessionStore.saveSession(updated)
                val refreshedProfiles = runCatching {
                    api.fetchProfilesMap(updated.accessToken)
                }.getOrDefault(emptyMap())
                _uiState.update { current ->
                    val mergedProfiles = current.profilesById + refreshedProfiles + (
                        updated.id to ProfileSummary(
                            id = updated.id,
                            fullName = updated.displayName,
                            avatarUrl = updated.avatarUrl,
                            role = if (updated.role == UserRole.ADMIN) "admin" else "user",
                            bio = updated.bio
                        )
                    )
                    current.copy(
                        session = updated,
                        profilesById = mergedProfiles,
                        isUpdatingProfile = false,
                        showEditNameDialog = false,
                        snackbarMessage = if (current.language == AppLanguage.BN) {
                            "প্রোফাইল হালনাগাদ হয়েছে"
                        } else {
                            "Profile updated"
                        }
                    )
                }
            } else {
                val errMsg = result.exceptionOrNull()?.message.orEmpty()
                _uiState.update { current ->
                    current.copy(
                        isUpdatingProfile = false,
                        snackbarMessage = if (current.language == AppLanguage.BN) {
                            if (errMsg.isNotBlank()) errMsg else "প্রোফাইল হালনাগাদ ব্যর্থ হয়েছে"
                        } else {
                            if (errMsg.isNotBlank()) errMsg else "Could not update profile"
                        }
                    )
                }
            }
        }
    }

    fun uploadProfilePhoto(uri: Uri) {
        val session = _uiState.value.session ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingProfile = true) }
            val compressed = compressImageForUpload(
                context = getApplication<Application>().applicationContext,
                uri = uri
            )
            val bytes = compressed.getOrNull()?.bytes
            if (bytes == null) {
                val errDetail = compressed.exceptionOrNull()?.message.orEmpty()
                _uiState.update { current ->
                    current.copy(
                        isUpdatingProfile = false,
                        snackbarMessage = if (current.language == AppLanguage.BN) {
                            "ছবি প্রসেস করতে সমস্যা হয়েছে $errDetail".trim()
                        } else {
                            "Could not process image $errDetail".trim()
                        }
                    )
                }
                return@launch
            }
            val objectPath = "avatars/${session.id}/${System.currentTimeMillis()}.jpg"
            val uploadRes = api.uploadPostImage(objectPath, bytes, session.accessToken)
            val publicUrl = uploadRes.getOrNull()
            if (publicUrl.isNullOrBlank()) {
                val errMsg = uploadRes.exceptionOrNull()?.message.orEmpty()
                _uiState.update { current ->
                    current.copy(
                        isUpdatingProfile = false,
                        snackbarMessage = if (current.language == AppLanguage.BN) {
                            if (errMsg.isNotBlank()) errMsg else "প্রোফাইল ছবি আপলোড ব্যর্থ হয়েছে"
                        } else {
                            if (errMsg.isNotBlank()) errMsg else "Failed to upload profile photo"
                        }
                    )
                }
                return@launch
            }
            val saveRes = api.updateProfile(
                userId = session.id,
                fullName = null,
                avatarUrl = publicUrl,
                accessToken = api.currentAccessToken.ifBlank { session.accessToken }
            )
            if (saveRes.isSuccess) {
                val serverProfile = saveRes.getOrNull()
                val latestSession = _uiState.value.session ?: session
                val updated = latestSession.copy(
                    avatarUrl = serverProfile?.avatarUrl ?: publicUrl,
                    displayName = serverProfile?.fullName?.takeIf { it.isNotBlank() } ?: latestSession.displayName,
                    bio = serverProfile?.bio ?: latestSession.bio,
                    accessToken = api.currentAccessToken.ifBlank { latestSession.accessToken },
                    refreshToken = api.currentRefreshToken.ifBlank { latestSession.refreshToken }
                )
                sessionStore.saveSession(updated)
                _uiState.update { current ->
                    current.copy(
                        session = updated,
                        profilesById = current.profilesById + (
                            updated.id to ProfileSummary(
                                id = updated.id,
                                fullName = updated.displayName,
                                avatarUrl = updated.avatarUrl,
                                role = if (updated.role == UserRole.ADMIN) "admin" else "user",
                                bio = updated.bio
                            )
                        ),
                        isUpdatingProfile = false,
                        snackbarMessage = if (current.language == AppLanguage.BN) {
                            "প্রোফাইল ছবি আপডেট হয়েছে"
                        } else {
                            "Profile photo updated"
                        }
                    )
                }
            } else {
                val errMsg = saveRes.exceptionOrNull()?.message.orEmpty()
                _uiState.update { current ->
                    current.copy(
                        isUpdatingProfile = false,
                        snackbarMessage = if (current.language == AppLanguage.BN) {
                            if (errMsg.isNotBlank()) errMsg else "প্রোফাইল সংরক্ষণ ব্যর্থ হয়েছে"
                        } else {
                            if (errMsg.isNotBlank()) errMsg else "Could not save profile photo"
                        }
                    )
                }
            }
        }
    }

    // ---------- Private 1-to-1 Real-Time Chat ----------

    fun openInbox() {
        val session = _uiState.value.session
        if (session == null) {
            _uiState.update {
                it.copy(
                    showAuthDialog = true,
                    authError = null,
                    pendingActionAfterAuth = PendingAction.OPEN_INBOX
                )
            }
            return
        }
        _uiState.update { it.copy(showInboxSheet = true, activeChatPartner = null) }
        updateChatPollingLoop()
        viewModelScope.launch {
            api.fetchChatMessages(session.id, session.accessToken).onSuccess { msgs ->
                _uiState.update { it.copy(chatMessages = msgs) }
            }
        }
    }

    fun dismissInbox() {
        _uiState.update { it.copy(showInboxSheet = false) }
        updateChatPollingLoop()
    }

    fun openChatWith(partner: ChatPartnerTarget) {
        val session = _uiState.value.session
        if (session == null) {
            _uiState.update {
                it.copy(
                    showAuthDialog = true,
                    authError = null,
                    pendingActionAfterAuth = PendingAction.OPEN_CHAT,
                    pendingChatPartner = partner
                )
            }
            return
        }
        if (partner.userId.isBlank() || partner.userId == session.id) return

        val resolvedAvatar = _uiState.value.avatarUrlFor(partner.userId, partner.avatarUrl)
        val resolvedPartner = partner.copy(avatarUrl = resolvedAvatar)
        _uiState.update { current ->
            current.copy(
                showInboxSheet = false,
                activeChatPartner = resolvedPartner,
                chatMessages = current.chatMessages.map {
                    if (it.senderId == partner.userId && it.receiverId == session.id && !it.isRead) {
                        it.copy(isRead = true)
                    } else it
                }
            )
        }
        updateChatPollingLoop()
        viewModelScope.launch {
            api.markChatMessagesRead(partner.userId, session.id, session.accessToken)
            api.fetchChatMessages(session.id, session.accessToken).onSuccess { msgs ->
                _uiState.update { current ->
                    current.copy(
                        chatMessages = msgs.map {
                            if (it.senderId == partner.userId && it.receiverId == session.id && !it.isRead) {
                                it.copy(isRead = true)
                            } else it
                        }
                    )
                }
            }
        }
    }

    fun closeChat() {
        _uiState.update { it.copy(activeChatPartner = null) }
        updateChatPollingLoop()
    }

    fun sendChatMessage(text: String) {
        val session = _uiState.value.session ?: return
        val partner = _uiState.value.activeChatPartner ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return

        val tempId = "tmp-${UUID.randomUUID()}"
        val optimistic = ChatMessage(
            id = tempId,
            senderId = session.id,
            receiverId = partner.userId,
            message = clean,
            createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }.format(java.util.Date()),
            isRead = false,
            isDemo = false
        )

        _uiState.update {
            it.copy(
                isSendingMessage = true,
                chatMessages = it.chatMessages + optimistic
            )
        }

        viewModelScope.launch {
            val res = api.sendChatMessage(
                senderId = session.id,
                receiverId = partner.userId,
                message = clean,
                accessToken = session.accessToken
            )
            if (res.isSuccess) {
                api.fetchChatMessages(session.id, session.accessToken).onSuccess { msgs ->
                    _uiState.update { current ->
                        current.copy(chatMessages = msgs, isSendingMessage = false)
                    }
                }.onFailure {
                    _uiState.update { it.copy(isSendingMessage = false) }
                }
            } else {
                val errMsg = res.exceptionOrNull()?.message.orEmpty()
                _uiState.update { current ->
                    current.copy(
                        isSendingMessage = false,
                        chatMessages = current.chatMessages.filterNot { it.id == tempId },
                        snackbarMessage = if (current.language == AppLanguage.BN) {
                            if (errMsg.isNotBlank()) errMsg else "মেসেজ পাঠানো যায়নি"
                        } else {
                            if (errMsg.isNotBlank()) errMsg else "Could not send message"
                        }
                    )
                }
            }
        }
    }

    fun publishCommunityPost(
        upazila: String,
        title: String,
        content: String,
        photoUri: Uri?
    ) {
        val session = _uiState.value.session ?: return
        if (content.isBlank()) {
            _uiState.update {
                it.copy(
                    snackbarMessage = if (it.language == AppLanguage.BN) "পোস্টের লেখা লিখুন" else "Please enter post text"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isPublishingPost = true) }
            var finalPhotoUrl: String? = null
            var compressionNote = ""

            if (photoUri != null) {
                val compressed = compressImageForUpload(
                    context = getApplication<Application>().applicationContext,
                    uri = photoUri
                )
                val compressedResult = compressed.getOrNull()
                if (compressedResult == null) {
                    val errDetail = compressed.exceptionOrNull()?.message.orEmpty()
                    _uiState.update {
                        it.copy(
                            isPublishingPost = false,
                            snackbarMessage = if (it.language == AppLanguage.BN) {
                                "ছবি প্রসেস করা যায়নি। অনুগ্রহ করে অন্য ছবি বেছে নিন। ${errDetail}".trim()
                            } else {
                                "Could not process selected photo. ${errDetail}".trim()
                            }
                        )
                    }
                    return@launch
                }

                compressionNote = " (${compressedResult.width}x${compressedResult.height}, ${compressedResult.sizeKb}KB)"
                if (api.isLiveBackendConnected && session.accessToken.isNotBlank()) {
                    val objectPath = "community/${session.id}/${System.currentTimeMillis()}.jpg"
                    val uploadRes = api.uploadPostImage(objectPath, compressedResult.bytes, session.accessToken)
                    if (uploadRes.isFailure) {
                        val errMsg = uploadRes.exceptionOrNull()?.message.orEmpty()
                        _uiState.update {
                            it.copy(
                                isPublishingPost = false,
                                snackbarMessage = if (it.language == AppLanguage.BN) {
                                    "ছবি আপলোড করা যায়নি। পোস্ট বাতিল হয়েছে। $errMsg".trim()
                                } else {
                                    "Photo upload failed. Post not published. $errMsg".trim()
                                }
                            )
                        }
                        return@launch
                    }
                    finalPhotoUrl = uploadRes.getOrNull()
                } else {
                    _uiState.update {
                        it.copy(
                            isPublishingPost = false,
                            snackbarMessage = if (it.language == AppLanguage.BN) {
                                "ছবি আপলোড করতে অনুগ্রহ করে লগইন করুন।"
                            } else {
                                "Please sign in to upload photos."
                            }
                        )
                    }
                    return@launch
                }
            }

            val isAdminPost = session.role == UserRole.ADMIN ||
                session.id == SirajganjConstants.OFFICIAL_ADMIN_USER_ID
            val postAuthorName = if (isAdminPost) "আমার সিরাজগঞ্জ" else session.displayName
            val post = CommunityPost(
                id = "cp-${UUID.randomUUID().toString().take(8)}",
                userId = session.id,
                authorName = postAuthorName,
                upazila = upazila,
                title = title.trim(),
                content = content.trim(),
                photoUrl = finalPhotoUrl,
                avatarUrl = if (isAdminPost) null else session.avatarUrl,
                createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }.format(java.util.Date()),
                reportCount = 0,
                isHidden = false,
                isOfficial = isAdminPost,
                isDemo = false
            )

            val publishToken = api.currentAccessToken.ifBlank { session.accessToken }
            val publishRes = api.publishCommunityPost(post, publishToken)
            if (publishRes.isFailure) {
                val errMsg = publishRes.exceptionOrNull()?.message.orEmpty()
                _uiState.update {
                    it.copy(
                        isPublishingPost = false,
                        snackbarMessage = if (it.language == AppLanguage.BN) {
                            "পোস্ট প্রকাশ করা যায়নি: $errMsg"
                        } else {
                            "Could not publish post: $errMsg"
                        }
                    )
                }
                return@launch
            }

            // Immediately refresh the feed from Supabase so the real server row & uploaded image_url display
            val latestToken = api.currentAccessToken.ifBlank { session.accessToken }
            val refreshedPosts = api.fetchCommunityPosts(latestToken).getOrNull()
            _uiState.update { current ->
                current.copy(
                    isPublishingPost = false,
                    showPostComposerSheet = false,
                    communityPosts = if (!refreshedPosts.isNullOrEmpty()) {
                        refreshedPosts
                    } else {
                        listOf(post) + current.communityPosts
                    },
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        "পোস্ট তাৎক্ষণিকভাবে প্রকাশিত হয়েছে$compressionNote"
                    } else {
                        "Post published instantly$compressionNote"
                    }
                )
            }
        }
    }

    fun openCommentsSheet(post: CommunityPost) {
        _uiState.update { it.copy(activeCommentsPost = post, isLoadingComments = true) }
        viewModelScope.launch {
            val token = _uiState.value.session?.accessToken
            api.fetchPostComments(post.id, token).onSuccess { fetched ->
                _uiState.update { current ->
                    val others = current.postComments.filterNot { it.postId == post.id }
                    current.copy(
                        postComments = others + fetched,
                        isLoadingComments = false
                    )
                }
            }.onFailure { err ->
                val errMsg = err.message.orEmpty()
                _uiState.update { current ->
                    current.copy(
                        isLoadingComments = false,
                        snackbarMessage = if (errMsg.isNotBlank()) errMsg else null
                    )
                }
            }
        }
    }

    fun openPostDetail(post: CommunityPost) {
        _uiState.update { it.copy(activePostDetail = post) }
    }

    fun dismissPostDetail() {
        _uiState.update { it.copy(activePostDetail = null) }
    }

    fun openUserProfile(target: ChatPartnerTarget) {
        if (target.userId.isBlank()) return
        val isOfficial = target.userId == SirajganjConstants.OFFICIAL_ADMIN_USER_ID ||
            _uiState.value.isAdminUser(target.userId)
        val normalized = if (isOfficial) {
            target.copy(name = "আমার সিরাজগঞ্জ", avatarUrl = null)
        } else target
        _uiState.update { it.copy(activeUserProfile = normalized) }
    }

    fun dismissUserProfile() {
        _uiState.update { it.copy(activeUserProfile = null) }
    }

    fun dismissCommentsSheet() {
        _uiState.update { it.copy(activeCommentsPost = null, isLoadingComments = false) }
    }

    fun submitPostComment(text: String, parentCommentId: String? = null) {
        val post = _uiState.value.activeCommentsPost ?: return
        val session = _uiState.value.session ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return

        // Admin comments/replies automatically post under official "আমার সিরাজগঞ্জ" identity
        val isAdminComment = session.role == UserRole.ADMIN ||
            session.id == SirajganjConstants.OFFICIAL_ADMIN_USER_ID
        val effectiveAuthorName = if (isAdminComment) "আমার সিরাজগঞ্জ" else session.displayName
        val effectiveAvatarUrl = if (isAdminComment) null else session.avatarUrl

        val tempId = "tmp-c-${UUID.randomUUID()}"
        val optimistic = PostComment(
            id = tempId,
            postId = post.id,
            userId = session.id,
            authorName = effectiveAuthorName,
            avatarUrl = effectiveAvatarUrl,
            comment = clean,
            parentCommentId = parentCommentId?.takeIf { it.isNotBlank() },
            createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }.format(java.util.Date())
        )

        _uiState.update {
            it.copy(
                isSubmittingComment = true,
                postComments = it.postComments + optimistic
            )
        }

        viewModelScope.launch {
            val res = api.submitPostComment(optimistic, session.accessToken)
            if (res.isSuccess) {
                api.fetchPostComments(post.id, session.accessToken).onSuccess { fetched ->
                    _uiState.update { current ->
                        val others = current.postComments.filterNot { it.postId == post.id }
                        current.copy(
                            postComments = others + fetched,
                            isSubmittingComment = false
                        )
                    }
                }.onFailure {
                    _uiState.update { it.copy(isSubmittingComment = false) }
                }
            } else {
                val errMsg = res.exceptionOrNull()?.message.orEmpty()
                _uiState.update { current ->
                    current.copy(
                        isSubmittingComment = false,
                        postComments = current.postComments.filterNot { it.id == tempId },
                        snackbarMessage = if (current.language == AppLanguage.BN) {
                            if (errMsg.isNotBlank()) errMsg else "কমেন্ট পোস্ট করা যায়নি"
                        } else {
                            if (errMsg.isNotBlank()) errMsg else "Could not post comment"
                        }
                    )
                }
            }
        }
    }

    fun togglePostLike(postId: String) {
        val session = _uiState.value.session
        if (session == null) {
            _uiState.update {
                it.copy(
                    showAuthDialog = true,
                    snackbarMessage = if (it.language == AppLanguage.BN) {
                        "লাইক দিতে প্রথমে লগইন করুন"
                    } else {
                        "Sign in to like this post"
                    }
                )
            }
            return
        }

        val currentLikes = _uiState.value.postLikesByPost[postId] ?: emptySet()
        val wasLiked = session.id in currentLikes
        val nextLikes = if (wasLiked) currentLikes - session.id else currentLikes + session.id

        _uiState.update { current ->
            current.copy(postLikesByPost = current.postLikesByPost + (postId to nextLikes))
        }

        viewModelScope.launch {
            val result = if (wasLiked) {
                api.removePostLike(postId, session.id, session.accessToken)
            } else {
                api.addPostLike(postId, session.id, session.accessToken)
            }
            if (result.isFailure) {
                val errMsg = result.exceptionOrNull()?.message.orEmpty()
                _uiState.update { current ->
                    val reverted = if (wasLiked) {
                        (current.postLikesByPost[postId] ?: emptySet()) + session.id
                    } else {
                        (current.postLikesByPost[postId] ?: emptySet()) - session.id
                    }
                    current.copy(
                        postLikesByPost = current.postLikesByPost + (postId to reverted),
                        snackbarMessage = if (current.language == AppLanguage.BN) {
                            if (errMsg.isNotBlank()) errMsg else "লাইক আপডেট করা যায়নি"
                        } else {
                            if (errMsg.isNotBlank()) errMsg else "Could not update like"
                        }
                    )
                }
            }
        }
    }

    fun toggleSavePost(postId: String) {
        val currentSaved = _uiState.value.savedPostIds
        val willSave = postId !in currentSaved
        val updated = if (willSave) currentSaved + postId else currentSaved - postId
        _uiState.update { current ->
            current.copy(
                savedPostIds = updated,
                snackbarMessage = if (willSave) {
                    if (current.language == AppLanguage.BN) "পোস্টটি সংরক্ষিত হয়েছে" else "Post saved"
                } else {
                    if (current.language == AppLanguage.BN) "সংরক্ষিত পোস্ট থেকে সরানো হয়েছে" else "Removed from saved posts"
                }
            )
        }
        viewModelScope.launch {
            sessionStore.saveSavedPostIds(updated)
        }
    }

    fun reportCommunityPost(postId: String) {
        val session = _uiState.value.session
        if (session == null) {
            _uiState.update {
                it.copy(
                    showAuthDialog = true,
                    snackbarMessage = if (it.language == AppLanguage.BN) {
                        "রিপোর্ট করতে প্রথমে লগইন করুন"
                    } else {
                        "Please sign in to report a post"
                    }
                )
            }
            return
        }
        if (postId in _uiState.value.reportedPostIds) return

        viewModelScope.launch {
            api.reportCommunityPost(postId, session.id, accessToken = session.accessToken)
            _uiState.update { current ->
                var wasHidden = false
                val updated = current.communityPosts.map { post ->
                    if (post.id == postId) {
                        val nextReports = post.reportCount + 1
                        val hideNow = nextReports >= 3
                        if (hideNow) wasHidden = true
                        post.copy(reportCount = nextReports, isHidden = hideNow)
                    } else post
                }
                current.copy(
                    communityPosts = updated,
                    reportedPostIds = current.reportedPostIds + postId,
                    snackbarMessage = when {
                        wasHidden && current.language == AppLanguage.BN -> "৩টি রিপোর্টের কারণে পোস্টটি লুকানো হয়েছে"
                        wasHidden -> "Post auto-hidden after 3 reports"
                        current.language == AppLanguage.BN -> "পোস্টটি রিপোর্ট করা হয়েছে"
                        else -> "Post reported"
                    }
                )
            }
        }
    }

    fun submitReview(rating: Int, comment: String) {
        val target = _uiState.value.activeReviewTarget ?: return
        val session = _uiState.value.session ?: return
        if (rating !in 1..5) return

        viewModelScope.launch {
            val review = ItemReview(
                id = "rev-${UUID.randomUUID().toString().take(8)}",
                itemId = target.itemId,
                itemCategory = target.itemCategory,
                userId = session.id,
                authorName = session.displayName,
                rating = rating,
                comment = comment.trim(),
                avatarUrl = session.avatarUrl,
                createdAt = if (_uiState.value.language == AppLanguage.BN) "এইমাত্র" else "Just now",
                isDemo = session.isDemoSession || !api.isLiveBackendConnected
            )
            api.submitItemReview(review, session.accessToken)
            _uiState.update { current ->
                current.copy(
                    itemReviews = listOf(review) + current.itemReviews,
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        "আপনার রিভিউ প্রকাশিত হয়েছে"
                    } else {
                        "Review published"
                    }
                )
            }
        }
    }

    fun saveBloodDonor(
        name: String,
        bloodGroup: String,
        upazila: String,
        phone: String,
        lastDonatedDate: String,
        isAvailable: Boolean
    ) {
        val session = _uiState.value.session ?: return
        if (name.isBlank() || phone.isBlank()) return
        viewModelScope.launch {
            val existing = _uiState.value.bloodDonors.find { it.userId == session.id }
            val donor = BloodDonor(
                id = existing?.id ?: "bd-${UUID.randomUUID().toString().take(8)}",
                name = name.trim(),
                bloodGroup = bloodGroup,
                upazila = upazila,
                phone = phone.trim(),
                lastDonatedDate = lastDonatedDate.ifBlank { "তথ্য দেওয়া হয়নি" },
                isAvailable = isAvailable,
                userId = session.id,
                isVerified = session.role == UserRole.ADMIN,
                isDemo = session.isDemoSession
            )
            api.submitDonor(donor, session.accessToken)
            _uiState.update { current ->
                val updatedList = if (existing != null) {
                    current.bloodDonors.map { if (it.id == existing.id) donor else it }
                } else {
                    listOf(donor) + current.bloodDonors
                }
                current.copy(
                    bloodDonors = updatedList,
                    showDonorFormSheet = false,
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        if (existing != null) "ডোনার প্রোফাইল আপডেট হয়েছে" else "রক্তদাতা হিসেবে যুক্ত হয়েছেন"
                    } else {
                        if (existing != null) "Donor profile updated" else "Registered as blood donor"
                    }
                )
            }
        }
    }

    /**
     * Instant-publish directory entries:
     * - Doctors, Clinics, Transport, and Places publish IMMEDIATELY for signed-in users
     *   with isVerified = false ("Community Added" badge) or true for Admins ("Verified").
     * - Emergency numbers remain strictly editable by Admins only.
     */
    fun submitServiceEntry(
        category: SubmissionCategory,
        title: String,
        subtitle: String,
        phone: String,
        upazila: String,
        addressOrTime: String
    ) {
        val session = _uiState.value.session ?: return
        if (title.isBlank() || phone.isBlank()) return
        if (category == SubmissionCategory.EMERGENCY && session.role != UserRole.ADMIN) {
            _uiState.update {
                it.copy(
                    snackbarMessage = if (it.language == AppLanguage.BN) {
                        "জরুরি নম্বর শুধুমাত্র অ্যাডমিন যুক্ত বা পরিবর্তন করতে পারবেন"
                    } else {
                        "Only admins can manage emergency numbers"
                    }
                )
            }
            return
        }

        val isVerifiedNow = session.role == UserRole.ADMIN
        val newId = UUID.randomUUID().toString().take(8)

        viewModelScope.launch {
            when (category) {
                SubmissionCategory.EMERGENCY -> {
                    val item = EmergencyService(
                        id = "em-$newId",
                        name = title.trim(),
                        type = when {
                            subtitle.contains("অ্যাম্বুলেন্স") || subtitle.contains("ambulance", true) -> EmergencyType.AMBULANCE
                            subtitle.contains("ফায়ার") || subtitle.contains("fire", true) -> EmergencyType.FIRE_SERVICE
                            subtitle.contains("বিদ্যুৎ") || subtitle.contains("electric", true) -> EmergencyType.ELECTRICITY
                            else -> EmergencyType.POLICE
                        },
                        phone = phone.trim(),
                        upazila = upazila,
                        address = addressOrTime.trim().ifBlank { upazila },
                        isVerified = true,
                        isDemo = session.isDemoSession
                    )
                    _uiState.update { it.copy(emergencyServices = listOf(item) + it.emergencyServices) }
                }

                SubmissionCategory.HEALTH -> {
                    val item = HealthService(
                        id = "hs-$newId",
                        name = title.trim(),
                        type = when {
                            title.contains("হাসপাতাল") || title.contains("hospital", true) -> HealthType.HOSPITAL
                            title.contains("ক্লিনিক") || title.contains("clinic", true) -> HealthType.CLINIC
                            else -> HealthType.DOCTOR
                        },
                        specialty = subtitle.trim().ifBlank { "স্বাস্থ্য সেবা" },
                        chamberTime = addressOrTime.trim().ifBlank { upazila },
                        phone = phone.trim(),
                        upazila = upazila,
                        address = addressOrTime.trim().ifBlank { upazila },
                        isVerified = isVerifiedNow,
                        isDemo = session.isDemoSession
                    )
                    api.publishHealthService(item, session.accessToken)
                    _uiState.update { it.copy(healthServices = listOf(item) + it.healthServices) }
                }

                SubmissionCategory.TRANSPORT -> {
                    val item = TransportSchedule(
                        id = "tr-$newId",
                        name = title.trim(),
                        mode = if (subtitle.contains("ট্রেন") || subtitle.contains("train", true)) {
                            TransportMode.TRAIN
                        } else TransportMode.BUS,
                        route = subtitle.trim().ifBlank { upazila },
                        departureTime = addressOrTime.trim().ifBlank { "যোগাযোগ করুন" },
                        stationOrCounter = upazila,
                        phone = phone.trim(),
                        upazila = upazila,
                        isVerified = isVerifiedNow,
                        isDemo = session.isDemoSession
                    )
                    api.publishTransportSchedule(item, session.accessToken)
                    _uiState.update { it.copy(transportSchedules = listOf(item) + it.transportSchedules) }
                }

                SubmissionCategory.PLACES -> {
                    val item = HeritagePlace(
                        id = "pl-$newId",
                        name = title.trim(),
                        upazila = upazila,
                        description = subtitle.trim().ifBlank { addressOrTime.trim() },
                        mapsUrl = "https://www.google.com/maps/search/?api=1&query=${title.trim()}+Sirajganj",
                        imageKey = "jamuna_hardpoint",
                        categoryTag = "কমিউনিটি স্থান",
                        isVerified = isVerifiedNow,
                        isDemo = session.isDemoSession
                    )
                    api.publishHeritagePlace(item, session.accessToken)
                    _uiState.update { it.copy(heritagePlaces = listOf(item) + it.heritagePlaces) }
                }
            }

            _uiState.update { current ->
                current.copy(
                    showSubmitServiceSheet = false,
                    snackbarMessage = when {
                        isVerifiedNow && current.language == AppLanguage.BN -> "ভেরিফায়েড সেবা হিসেবে সরাসরি প্রকাশিত হয়েছে"
                        isVerifiedNow -> "Published as Verified (Admin)"
                        current.language == AppLanguage.BN -> "‘কমিউনিটি সংযোজিত’ ব্যাজসহ তাৎক্ষণিকভাবে প্রকাশিত হয়েছে"
                        else -> "Published instantly with Community Added badge"
                    }
                )
            }
        }
    }

    fun approvePendingSubmission(submission: PendingSubmission) {
        val session = _uiState.value.session ?: return
        if (session.role != UserRole.ADMIN) return
        viewModelScope.launch {
            api.approveSubmission(submission.id, session.accessToken)
            submitServiceEntry(
                category = submission.category,
                title = submission.title,
                subtitle = submission.subtitle,
                phone = submission.phone,
                upazila = submission.upazila,
                addressOrTime = submission.addressOrTime
            )
            _uiState.update { current ->
                current.copy(
                    pendingSubmissions = current.pendingSubmissions.filterNot { it.id == submission.id },
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        "‘${submission.title}’ ভেরিফাই ও প্রকাশিত হয়েছে"
                    } else {
                        "‘${submission.title}’ verified and published"
                    }
                )
            }
        }
    }

    fun rejectPendingSubmission(id: String) {
        val session = _uiState.value.session ?: return
        if (session.role != UserRole.ADMIN) return
        viewModelScope.launch {
            api.deleteSubmission(id, session.accessToken)
            _uiState.update { current ->
                current.copy(
                    pendingSubmissions = current.pendingSubmissions.filterNot { it.id == id },
                    snackbarMessage = if (current.language == AppLanguage.BN) "মুছে ফেলা হয়েছে" else "Deleted"
                )
            }
        }
    }

    fun deleteEmergencyService(id: String) {
        if (!_uiState.value.isAdmin) return
        _uiState.update { it.copy(emergencyServices = it.emergencyServices.filterNot { e -> e.id == id }) }
    }

    fun deleteHealthService(id: String) {
        if (!_uiState.value.isAdmin) return
        _uiState.update { it.copy(healthServices = it.healthServices.filterNot { e -> e.id == id }) }
    }

    fun deleteBloodDonor(id: String) {
        if (!_uiState.value.isAdmin) return
        _uiState.update { it.copy(bloodDonors = it.bloodDonors.filterNot { e -> e.id == id }) }
    }

    fun verifyHealthService(id: String) {
        if (!_uiState.value.isAdmin) return
        _uiState.update { current ->
            current.copy(
                healthServices = current.healthServices.map {
                    if (it.id == id) it.copy(isVerified = true) else it
                }
            )
        }
    }

    // ---------- Admin Hero Banner Slide Management ----------

    fun addHeroSlide(
        title: String,
        subtitle: String,
        photoUri: Uri?,
        linkUrl: String = "",
        isSponsored: Boolean = false
    ) {
        val session = _uiState.value.session ?: return
        if (session.role != UserRole.ADMIN || title.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingSlide = true) }
            var finalImageUrl: String? = null
            var localFallbackKey: String? = "jamuna_hardpoint"

            if (photoUri != null) {
                localFallbackKey = null
                val compressed = compressImageForUpload(
                    context = getApplication<Application>().applicationContext,
                    uri = photoUri
                )
                compressed.onSuccess { result ->
                    if (api.isLiveBackendConnected && session.accessToken.isNotBlank()) {
                        val path = "slides/${System.currentTimeMillis()}.jpg"
                        finalImageUrl = api.uploadPostImage(path, result.bytes, session.accessToken)
                            .getOrNull() ?: photoUri.toString()
                    } else {
                        finalImageUrl = photoUri.toString()
                    }
                }.onFailure {
                    finalImageUrl = photoUri.toString()
                }
            }

            val nextOrder = (_uiState.value.heroSlides.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val newSlide = HeroSlide(
                id = "slide-${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                subtitle = subtitle.trim(),
                imageUrl = finalImageUrl,
                localDrawableKey = localFallbackKey,
                linkUrl = linkUrl.trim().takeIf { it.isNotBlank() },
                isSponsored = isSponsored,
                sortOrder = nextOrder,
                isActive = true,
                isDemo = !api.isLiveBackendConnected
            )
            api.createHeroSlide(newSlide, session.accessToken)
            _uiState.update { current ->
                current.copy(
                    isUploadingSlide = false,
                    showAddSlideSheet = false,
                    heroSlides = current.heroSlides + newSlide,
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        "নতুন ব্যানার স্লাইড যুক্ত হয়েছে"
                    } else {
                        "New hero slide added"
                    }
                )
            }
        }
    }

    fun toggleSlideActive(id: String) {
        val session = _uiState.value.session ?: return
        if (session.role != UserRole.ADMIN) return
        val target = _uiState.value.heroSlides.find { it.id == id } ?: return
        val updated = target.copy(isActive = !target.isActive)
        viewModelScope.launch {
            api.updateHeroSlide(updated, session.accessToken)
            _uiState.update { current ->
                current.copy(
                    heroSlides = current.heroSlides.map { if (it.id == id) updated else it }
                )
            }
        }
    }

    fun moveSlideUp(id: String) {
        reorderSlide(id, direction = -1)
    }

    fun moveSlideDown(id: String) {
        reorderSlide(id, direction = 1)
    }

    private fun reorderSlide(id: String, direction: Int) {
        val session = _uiState.value.session ?: return
        if (session.role != UserRole.ADMIN) return
        val sorted = _uiState.value.heroSlides.sortedBy { it.sortOrder }.toMutableList()
        val index = sorted.indexOfFirst { it.id == id }
        val targetIndex = index + direction
        if (index == -1 || targetIndex !in sorted.indices) return

        val swapped = sorted[index]
        sorted[index] = sorted[targetIndex]
        sorted[targetIndex] = swapped
        val reindexed = sorted.mapIndexed { idx, slide -> slide.copy(sortOrder = idx) }

        viewModelScope.launch {
            api.updateHeroSlide(reindexed[index], session.accessToken)
            api.updateHeroSlide(reindexed[targetIndex], session.accessToken)
            _uiState.update { it.copy(heroSlides = reindexed) }
        }
    }

    fun deleteHeroSlide(id: String) {
        val session = _uiState.value.session ?: return
        if (session.role != UserRole.ADMIN) return
        viewModelScope.launch {
            api.deleteHeroSlide(id, session.accessToken)
            _uiState.update { current ->
                current.copy(
                    heroSlides = current.heroSlides.filterNot { it.id == id },
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        "স্লাইড মুছে ফেলা হয়েছে"
                    } else {
                        "Slide deleted"
                    }
                )
            }
        }
    }

    // ---------- Local Sports & Tournaments Module ----------

    fun publishSportsEvent(
        title: String,
        sportType: SportType,
        status: MatchStatus,
        teamA: String,
        teamB: String,
        venue: String,
        upazila: String,
        matchDateTime: String,
        scoreOrResult: String,
        posterUri: Uri?
    ) {
        val session = _uiState.value.session ?: return
        if (title.isBlank() || teamA.isBlank() || teamB.isBlank() || venue.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPublishingMatch = true) }
            var finalPosterUrl: String? = null

            if (posterUri != null) {
                val compressed = compressImageForUpload(
                    context = getApplication<Application>().applicationContext,
                    uri = posterUri
                )
                compressed.onSuccess { result ->
                    if (api.isLiveBackendConnected && session.accessToken.isNotBlank()) {
                        val path = "sports/${session.id}/${System.currentTimeMillis()}.jpg"
                        finalPosterUrl = api.uploadPostImage(path, result.bytes, session.accessToken)
                            .getOrNull() ?: posterUri.toString()
                    } else {
                        finalPosterUrl = posterUri.toString()
                    }
                }.onFailure {
                    finalPosterUrl = posterUri.toString()
                }
            }

            val event = SportsEvent(
                id = "sp-${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                sportType = sportType,
                status = status,
                teamA = teamA.trim(),
                teamB = teamB.trim(),
                venue = venue.trim(),
                upazila = upazila,
                matchDateTime = matchDateTime.trim().ifBlank {
                    if (_uiState.value.language == AppLanguage.BN) "শিগগিরই ঘোষণা" else "TBA"
                },
                scoreOrResult = scoreOrResult.trim(),
                posterUrl = finalPosterUrl,
                organizerUserId = session.id,
                isVerified = session.role == UserRole.ADMIN,
                isDemo = !api.isLiveBackendConnected
            )
            api.publishSportsEvent(event, session.accessToken)

            _uiState.update { current ->
                current.copy(
                    isPublishingMatch = false,
                    showSportsFormSheet = false,
                    editingSportsEvent = null,
                    sportsEvents = listOf(event) + current.sportsEvents,
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        "ম্যাচ তাৎক্ষণিকভাবে প্রকাশিত হয়েছে"
                    } else {
                        "Match published instantly"
                    }
                )
            }
        }
    }

    fun updateSportsEventStatus(id: String, status: MatchStatus, scoreOrResult: String) {
        val session = _uiState.value.session ?: return
        val existing = _uiState.value.sportsEvents.find { it.id == id } ?: return
        if (session.role != UserRole.ADMIN && existing.organizerUserId != session.id) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPublishingMatch = true) }
            api.updateSportsEventStatus(id, status, scoreOrResult.trim(), session.accessToken)
            _uiState.update { current ->
                current.copy(
                    isPublishingMatch = false,
                    showSportsFormSheet = false,
                    editingSportsEvent = null,
                    sportsEvents = current.sportsEvents.map {
                        if (it.id == id) it.copy(status = status, scoreOrResult = scoreOrResult.trim()) else it
                    },
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        "ম্যাচের অবস্থা ও স্কোর হালনাগাদ হয়েছে"
                    } else {
                        "Match status & score updated"
                    }
                )
            }
        }
    }

    fun deleteSportsEvent(id: String) {
        val session = _uiState.value.session ?: return
        if (session.role != UserRole.ADMIN) return
        viewModelScope.launch {
            api.deleteSportsEvent(id, session.accessToken)
            _uiState.update { current ->
                current.copy(
                    sportsEvents = current.sportsEvents.filterNot { it.id == id },
                    snackbarMessage = if (current.language == AppLanguage.BN) {
                        "ম্যাচ মুছে ফেলা হয়েছে"
                    } else {
                        "Match deleted"
                    }
                )
            }
        }
    }
}
