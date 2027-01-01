package com.example.data.remote

import com.example.data.DemoDataProvider
import com.example.data.model.AppPopup
import com.example.data.model.BloodDonor
import com.example.data.model.ChatMessage
import com.example.data.model.CommunityPost
import com.example.data.model.EmergencyService
import com.example.data.model.EmergencyType
import com.example.data.model.HealthService
import com.example.data.model.HealthType
import com.example.data.model.HeritagePlace
import com.example.data.model.HeroSlide
import com.example.data.model.ItemReview
import com.example.data.model.MatchStatus
import com.example.data.model.NoticeItem
import com.example.data.model.PendingSubmission
import com.example.data.model.PostComment
import com.example.data.model.ProfileSummary
import com.example.data.model.SportType
import com.example.data.model.SportsEvent
import com.example.data.model.SubmissionCategory
import com.example.data.model.TransportMode
import com.example.data.model.TransportSchedule
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import org.json.JSONArray
import org.json.JSONObject

data class DirectoryBundle(
    val emergencyServices: List<EmergencyService>,
    val healthServices: List<HealthService>,
    val bloodDonors: List<BloodDonor>,
    val transportSchedules: List<TransportSchedule>,
    val heritagePlaces: List<HeritagePlace>,
    val heroSlides: List<HeroSlide>,
    val sportsEvents: List<SportsEvent>,
    val communityPosts: List<CommunityPost>,
    val itemReviews: List<ItemReview>,
    val pendingSubmissions: List<PendingSubmission>,
    val postComments: List<PostComment> = emptyList(),
    val postLikesByPost: Map<String, Set<String>> = emptyMap(),
    val profilesById: Map<String, ProfileSummary> = emptyMap(),
    val notices: List<NoticeItem> = emptyList(),
    val activePopup: AppPopup? = null,
    val isDemoMode: Boolean
)

/**
 * Modular data-fetching API layer (equivalent to src/lib/api.ts).
 * Connects directly to Supabase tables when configured via BuildConfig,
 * with tasteful fallback data when credentials are not yet configured.
 */
class DirectoryApi(
    private val supabase: SupabaseClient = SupabaseClient()
) {
    val isLiveBackendConnected: Boolean
        get() = supabase.isConfigured

    val currentAccessToken: String
        get() = supabase.currentAccessToken

    val currentRefreshToken: String
        get() = supabase.currentRefreshToken

    fun setSessionTokens(accessToken: String, refreshToken: String) =
        supabase.setSessionTokens(accessToken, refreshToken)

    fun clearSessionTokens() = supabase.clearSessionTokens()

    fun setTokenRefreshListener(listener: (suspend (accessToken: String, refreshToken: String) -> Unit)?) =
        supabase.setTokenRefreshListener(listener)

    suspend fun loadDirectoryBundle(session: UserSession? = null): DirectoryBundle {
        if (!supabase.isConfigured) {
            return demoBundle()
        }

        val token = session?.accessToken
        val emergencyRes = supabase.fetchTable("emergency_services", "select=*", token)
        val healthRes = supabase.fetchTable("health_services", "select=*&order=is_verified.desc", token)
        val donorsRes = supabase.fetchTable(
            "blood_donors",
            "select=id,name,blood_group,upazila,phone,whatsapp_number,last_donated_date,is_available,user_id,is_verified",
            token
        ).let { res ->
            if (res.isSuccess) res else supabase.fetchTable("blood_donors", "select=*", token)
        }
        val transportRes = supabase.fetchTable("transport_schedules", "select=*&order=is_verified.desc", token)
        val placesRes = supabase.fetchTable("heritage_places", "select=*&order=is_verified.desc", token)
        val slidesRes = supabase.fetchTable("hero_slides", "select=*&order=sort_order.asc", token)
        val sportsRes = supabase.fetchTable(
            "sports_events",
            "select=id,user_id,sport_type,tournament_title,match_teams,upazila,venue,event_date,event_time,poster_url,status,result_text,is_verified,is_hidden,created_at&is_hidden=eq.false&order=is_verified.desc,created_at.desc",
            token
        ).let { res ->
            if (res.isSuccess) res
            else supabase.fetchTable("sports_events", "select=*&order=is_verified.desc,created_at.desc", token)
        }
        val postsRes = supabase.fetchTable("community_posts", "select=*&is_hidden=eq.false&order=created_at.desc", token)
        val reviewsRes = supabase.fetchTable("item_reviews", "select=*&order=created_at.desc", token)
        val pendingRes = supabase.fetchTable("submissions", "select=*&is_verified=eq.false", token)
        val commentsRes = supabase.fetchTable("post_comments", "select=*&order=created_at.asc&limit=500", token)
        val likesRes = supabase.fetchTable("post_likes", "select=post_id,user_id&limit=1000", token)
        val noticesRes = supabase.fetchTable(
            "notices",
            "select=*&is_active=eq.true&order=created_at.desc",
            token
        )
        val profilesMap = fetchProfilesMap(token)
        val activePopup = fetchLatestActivePopup(token)

        val anySucceeded = emergencyRes.isSuccess ||
            healthRes.isSuccess ||
            donorsRes.isSuccess ||
            postsRes.isSuccess ||
            slidesRes.isSuccess ||
            sportsRes.isSuccess ||
            noticesRes.isSuccess

        if (!anySucceeded) {
            return demoBundle()
        }

        val remoteActiveSlides = slidesRes.getOrNull()
            ?.let(::parseHeroSlides)
            ?.filter { it.isActive }
            .orEmpty()
        val parsedSlides = if (remoteActiveSlides.isNotEmpty()) {
            val remoteTitles = remoteActiveSlides.map { it.title.trim().lowercase() }.toSet()
            val mergedDefaults = DemoDataProvider.heroSlides
                .filter { it.title.trim().lowercase() !in remoteTitles }
                .mapIndexed { idx, slide -> slide.copy(sortOrder = remoteActiveSlides.size + idx) }
            remoteActiveSlides + mergedDefaults
        } else {
            DemoDataProvider.heroSlides
        }

        return DirectoryBundle(
            emergencyServices = emergencyRes.getOrNull()?.let(::parseEmergency)
                ?: DemoDataProvider.emergencyServices,
            healthServices = healthRes.getOrNull()?.let(::parseHealth)
                ?: DemoDataProvider.healthServices,
            bloodDonors = donorsRes.getOrNull()?.let(::parseDonors)
                ?: DemoDataProvider.bloodDonors,
            transportSchedules = transportRes.getOrNull()?.let(::parseTransport)
                ?: DemoDataProvider.transportSchedules,
            heritagePlaces = placesRes.getOrNull()?.let(::parsePlaces)
                ?: DemoDataProvider.heritagePlaces,
            heroSlides = parsedSlides,
            sportsEvents = sportsRes.getOrNull()?.let(::parseSportsEvents)
                ?: DemoDataProvider.sportsEvents,
            communityPosts = postsRes.getOrNull()?.let(::parseCommunityPosts)
                ?: DemoDataProvider.communityPosts,
            itemReviews = reviewsRes.getOrNull()?.let(::parseItemReviews)
                ?: DemoDataProvider.itemReviews,
            pendingSubmissions = pendingRes.getOrNull()?.let(::parseSubmissions)
                ?: DemoDataProvider.initialPendingSubmissions,
            postComments = commentsRes.getOrNull()?.let(::parsePostComments)
                ?: emptyList(),
            postLikesByPost = likesRes.getOrNull()?.let(::parsePostLikes)
                ?: emptyMap(),
            profilesById = profilesMap,
            notices = noticesRes.getOrNull()?.let(::parseNotices)
                ?: emptyList(),
            activePopup = activePopup,
            isDemoMode = false
        )
    }

    suspend fun signInWithEmail(email: String, password: String): Result<UserSession> =
        supabase.signInWithEmail(email, password)

    suspend fun signUpWithEmail(email: String, password: String, fullName: String): Result<UserSession> =
        supabase.signUpWithEmail(email, password, fullName)

    suspend fun refreshProfileRoleAndName(userId: String, accessToken: String): Pair<UserRole, String> =
        supabase.fetchProfileRoleAndName(userId, accessToken)

    suspend fun refreshProfileDetails(userId: String, accessToken: String): Triple<UserRole, String, String?> =
        supabase.fetchProfileDetails(userId, accessToken)

    suspend fun refreshProfileFullDetails(userId: String, accessToken: String): ProfileDetails =
        supabase.fetchProfileFullDetails(userId, accessToken)

    suspend fun updateProfile(
        userId: String,
        fullName: String? = null,
        avatarUrl: String? = null,
        bio: String? = null,
        accessToken: String
    ): Result<ProfileDetails?> = supabase.updateProfile(userId, fullName, avatarUrl, bio, accessToken)

    suspend fun fetchProfilesMap(accessToken: String? = null): Map<String, ProfileSummary> {
        if (!supabase.isConfigured) return emptyMap()
        val resWithExtras = supabase.fetchTable("profiles", "select=id,full_name,avatar_url,role,bio", accessToken)
        val arr = resWithExtras.getOrNull()
            ?: supabase.fetchTable("profiles", "select=id,full_name,avatar_url,role", accessToken).getOrNull()
            ?: supabase.fetchTable("profiles", "select=id,full_name,avatar_url", accessToken).getOrNull()
            ?: return emptyMap()
        return buildMap {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.safeString("id")
                if (id.isBlank()) continue
                put(
                    id,
                    ProfileSummary(
                        id = id,
                        fullName = o.safeString("full_name"),
                        avatarUrl = o.safeNullableString("avatar_url"),
                        role = o.safeString("role").ifBlank { "user" },
                        bio = o.safeNullableString("bio")
                    )
                )
            }
        }
    }

    suspend fun fetchLatestActivePopup(accessToken: String? = null): AppPopup? {
        if (!supabase.isConfigured) return null
        val res = supabase.fetchTable(
            "app_popups",
            "select=*&is_active=eq.true&order=created_at.desc&limit=1",
            accessToken
        )
        val arr = res.getOrNull() ?: return null
        val o = arr.optJSONObject(0) ?: return null
        val title = o.optString("title")
        val message = o.optString("message")
        if (title.isBlank() && message.isBlank()) return null
        return AppPopup(
            id = o.optString("id", "popup-latest"),
            title = title,
            message = message,
            imageUrl = o.optString("image_url").takeIf { it.isNotBlank() && it != "null" },
            buttonLabel = o.optString("button_label").takeIf { it.isNotBlank() && it != "null" },
            linkUrl = o.optString("link_url").takeIf { it.isNotBlank() && it != "null" },
            isActive = o.optBoolean("is_active", true),
            createdAt = o.optString("created_at", "")
        )
    }

    suspend fun fetchChatMessages(userId: String, accessToken: String): Result<List<ChatMessage>> {
        if (!supabase.isConfigured || userId.isBlank() || accessToken.isBlank()) {
            return Result.success(emptyList())
        }
        val query = "select=*&or=(sender_id.eq.$userId,receiver_id.eq.$userId)&order=created_at.asc&limit=300"
        return supabase.fetchTable("chat_messages", query, accessToken)
            .map(::parseChatMessages)
    }

    suspend fun sendChatMessage(
        senderId: String,
        receiverId: String,
        message: String,
        accessToken: String
    ): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) {
            return Result.failure(IllegalStateException("লগইন করে চেষ্টা করুন"))
        }
        val payload = JSONObject()
            .put("sender_id", senderId)
            .put("receiver_id", receiverId)
            .put("message", message.trim())
            .put("is_read", false)
        return supabase.insertRow("chat_messages", payload, accessToken)
    }

    suspend fun markChatMessagesRead(
        partnerId: String,
        myUserId: String,
        accessToken: String
    ): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val query = "sender_id=eq.$partnerId&receiver_id=eq.$myUserId&is_read=eq.false"
        return supabase.patchRows("chat_messages", query, JSONObject().put("is_read", true), accessToken)
    }

    fun googleAuthUrl(): String = supabase.googleOAuthAuthorizeUrl()

    suspend fun uploadPostImage(objectPath: String, bytes: ByteArray, accessToken: String): Result<String> =
        supabase.uploadToStorage(
            bucket = "post-images",
            objectPath = objectPath,
            bytes = bytes,
            contentType = "image/jpeg",
            accessToken = accessToken
        )

    // Hero Slides (Admin managed)
    suspend fun createHeroSlide(slide: HeroSlide, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val payload = JSONObject()
            .put("title", slide.title)
            .put("subtitle", slide.subtitle)
            .put("image_url", slide.imageUrl ?: JSONObject.NULL)
            .put("link_url", slide.linkUrl?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
            .put("is_sponsored", slide.isSponsored)
            .put("sort_order", slide.sortOrder)
            .put("is_active", slide.isActive)
        return supabase.insertRow("hero_slides", payload, accessToken)
    }

    suspend fun updateHeroSlide(slide: HeroSlide, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val payload = JSONObject()
            .put("title", slide.title)
            .put("subtitle", slide.subtitle)
            .put("link_url", slide.linkUrl?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
            .put("is_sponsored", slide.isSponsored)
            .put("sort_order", slide.sortOrder)
            .put("is_active", slide.isActive)
        return supabase.updateRow("hero_slides", slide.id, payload, accessToken)
    }

    suspend fun deleteHeroSlide(id: String, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        return supabase.deleteRow("hero_slides", id, accessToken)
    }

    // Sports & Tournaments (Instant publish for logged-in organizers)
    suspend fun publishSportsEvent(event: SportsEvent, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val combinedTeams = event.matchTeams.trim().ifBlank {
            listOf(event.teamA.trim(), event.teamB.trim())
                .filter { it.isNotBlank() }
                .joinToString(" বনাম ")
        }
        val dateVal = event.eventDate.trim().ifBlank { event.matchDateTime.trim() }
        val payload = JSONObject()
            .put("user_id", event.organizerUserId.ifBlank { JSONObject.NULL })
            .put("sport_type", event.sportType.name)
            .put("tournament_title", event.title)
            .put("match_teams", combinedTeams)
            .put("upazila", event.upazila)
            .put("venue", event.venue)
            .put("event_date", dateVal)
            .put("event_time", event.eventTime.trim())
            .put("poster_url", event.posterUrl ?: JSONObject.NULL)
            .put("status", event.status.name)
            .put("result_text", event.scoreOrResult)
            .put("is_verified", event.isVerified)
            .put("is_hidden", event.isHidden)
        return supabase.insertRow("sports_events", payload, accessToken)
    }

    suspend fun updateSportsEventStatus(
        id: String,
        status: MatchStatus,
        scoreOrResult: String,
        accessToken: String
    ): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val payload = JSONObject()
            .put("status", status.name)
            .put("result_text", scoreOrResult)
        return supabase.updateRow("sports_events", id, payload, accessToken)
    }

    suspend fun deleteSportsEvent(id: String, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        return supabase.deleteRow("sports_events", id, accessToken)
    }

    suspend fun submitDonor(donor: BloodDonor, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val payload = JSONObject()
            .put("name", donor.name)
            .put("blood_group", donor.bloodGroup)
            .put("upazila", donor.upazila)
            .put("phone", donor.phone)
            .put("last_donated_date", donor.lastDonatedDate)
            .put("is_available", donor.isAvailable)
            .put("user_id", donor.userId ?: "")
            .put("is_verified", donor.isVerified)
        return supabase.insertRow("blood_donors", payload, accessToken)
    }

    suspend fun publishCommunityPost(post: CommunityPost, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) {
            return Result.failure(IllegalStateException("লগইন করে চেষ্টা করুন"))
        }
        val cleanImageUrl = post.photoUrl?.trim()?.takeIf {
            it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)
        }
        val payload = JSONObject()
            .put("user_id", post.userId)
            .put("author_name", post.authorName)
            .put("upazila", post.upazila)
            .put("title", post.title)
            .put("content", post.content)
            .put("image_url", cleanImageUrl ?: JSONObject.NULL)
            .put("report_count", 0)
            .put("is_hidden", false)
        return supabase.insertRow("community_posts", payload, accessToken)
    }

    suspend fun reportCommunityPost(
        postId: String,
        reporterUserId: String,
        reason: String = "inappropriate",
        accessToken: String
    ): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val payload = JSONObject()
            .put("post_id", postId)
            .put("reporter_id", reporterUserId)
            .put("reason", reason)
        return supabase.insertRow("post_reports", payload, accessToken)
    }

    suspend fun fetchCommunityPosts(accessToken: String? = null): Result<List<CommunityPost>> {
        if (!supabase.isConfigured) return Result.success(DemoDataProvider.communityPosts)
        return supabase.fetchTable(
            "community_posts",
            "select=*&is_hidden=eq.false&order=created_at.desc",
            accessToken
        ).map(::parseCommunityPosts)
    }

    suspend fun fetchPostComments(postId: String, accessToken: String? = null): Result<List<PostComment>> {
        if (!supabase.isConfigured || postId.isBlank()) return Result.success(emptyList())
        return supabase.fetchTable(
            "post_comments",
            "select=*&post_id=eq.$postId&order=created_at.asc&limit=200",
            accessToken
        ).map(::parsePostComments)
    }

    suspend fun submitPostComment(comment: PostComment, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) {
            return Result.failure(IllegalStateException("লগইন করে চেষ্টা করুন"))
        }
        val trimmed = comment.comment.trim()
        val effectiveAuthor = if (comment.userId == com.example.data.model.SirajganjConstants.OFFICIAL_ADMIN_USER_ID) {
            "আমার সিরাজগঞ্জ"
        } else {
            comment.authorName.trim()
        }
        val payload = JSONObject()
            .put("post_id", comment.postId)
            .put("user_id", comment.userId)
            .put("author_name", effectiveAuthor)
            .put("body", trimmed)
            .put("content", trimmed)
        if (!comment.parentCommentId.isNullOrBlank()) {
            payload.put("parent_comment_id", comment.parentCommentId)
        }
        return supabase.insertRow("post_comments", payload, accessToken)
    }

    suspend fun addPostLike(postId: String, userId: String, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) {
            return Result.failure(IllegalStateException("লগইন করে চেষ্টা করুন"))
        }
        val payload = JSONObject()
            .put("post_id", postId)
            .put("user_id", userId)
        return supabase.insertRow("post_likes", payload, accessToken)
    }

    suspend fun removePostLike(postId: String, userId: String, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) {
            return Result.failure(IllegalStateException("লগইন করে চেষ্টা করুন"))
        }
        return supabase.deleteRows(
            "post_likes",
            "post_id=eq.$postId&user_id=eq.$userId",
            accessToken
        )
    }

    suspend fun submitItemReview(review: ItemReview, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val payload = JSONObject()
            .put("item_id", review.itemId)
            .put("item_category", review.itemCategory)
            .put("user_id", review.userId)
            .put("author_name", review.authorName)
            .put("rating", review.rating)
            .put("comment", review.comment)
        return supabase.insertRow("item_reviews", payload, accessToken)
    }

    suspend fun publishHealthService(item: HealthService, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val payload = JSONObject()
            .put("name", item.name)
            .put("type", item.type.name)
            .put("specialty", item.specialty)
            .put("chamber_time", item.chamberTime)
            .put("phone", item.phone)
            .put("upazila", item.upazila)
            .put("address", item.address)
            .put("is_verified", item.isVerified)
        return supabase.insertRow("health_services", payload, accessToken)
    }

    suspend fun publishTransportSchedule(item: TransportSchedule, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val payload = JSONObject()
            .put("name", item.name)
            .put("mode", item.mode.name)
            .put("route", item.route)
            .put("departure_time", item.departureTime)
            .put("station_or_counter", item.stationOrCounter)
            .put("phone", item.phone)
            .put("upazila", item.upazila)
            .put("notes", item.notes)
            .put("is_verified", item.isVerified)
        return supabase.insertRow("transport_schedules", payload, accessToken)
    }

    suspend fun publishHeritagePlace(item: HeritagePlace, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        val payload = JSONObject()
            .put("name", item.name)
            .put("upazila", item.upazila)
            .put("description", item.description)
            .put("maps_url", item.mapsUrl)
            .put("image_key", item.imageKey)
            .put("category_tag", item.categoryTag)
            .put("is_verified", item.isVerified)
        return supabase.insertRow("heritage_places", payload, accessToken)
    }

    suspend fun approveSubmission(id: String, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        return supabase.updateRow("submissions", id, JSONObject().put("is_verified", true), accessToken)
    }

    suspend fun deleteSubmission(id: String, accessToken: String): Result<Unit> {
        if (!supabase.isConfigured || accessToken.isBlank()) return Result.success(Unit)
        return supabase.deleteRow("submissions", id, accessToken)
    }

    private fun demoBundle(): DirectoryBundle = DirectoryBundle(
        emergencyServices = DemoDataProvider.emergencyServices,
        healthServices = DemoDataProvider.healthServices,
        bloodDonors = DemoDataProvider.bloodDonors,
        transportSchedules = DemoDataProvider.transportSchedules,
        heritagePlaces = DemoDataProvider.heritagePlaces,
        heroSlides = DemoDataProvider.heroSlides,
        sportsEvents = DemoDataProvider.sportsEvents,
        communityPosts = DemoDataProvider.communityPosts,
        itemReviews = DemoDataProvider.itemReviews,
        pendingSubmissions = DemoDataProvider.initialPendingSubmissions,
        isDemoMode = true
    )

    private fun parseHeroSlides(array: JSONArray): List<HeroSlide> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            add(
                HeroSlide(
                    id = o.safeString("id").ifBlank { "slide-$i" },
                    title = o.safeString("title"),
                    subtitle = o.safeString("subtitle"),
                    imageUrl = o.safeNullableString("image_url"),
                    localDrawableKey = o.safeNullableString("local_drawable_key"),
                    linkUrl = o.safeNullableString("link_url"),
                    isSponsored = o.optBoolean("is_sponsored", false),
                    sortOrder = o.optInt("sort_order", i),
                    isActive = o.optBoolean("is_active", true),
                    isDemo = false
                )
            )
        }
    }

    private fun parseSportsEvents(array: JSONArray): List<SportsEvent> = buildList {
        val teamSeparatorRegex = Regex("\\s+(?:বনাম|v/s|V/S|vs\\.?|VS\\.?|Vs\\.?|-)\\s+")
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val isHidden = if (o.has("is_hidden") && !o.isNull("is_hidden")) {
                o.optBoolean("is_hidden", false)
            } else false
            if (isHidden) continue

            val tournamentTitle = o.safeString("tournament_title", "title", "match_title", "name")
            val matchTeams = o.safeString("match_teams")
            var teamA = ""
            var teamB = ""
            if (matchTeams.isNotBlank()) {
                val parts = teamSeparatorRegex.split(matchTeams, limit = 2)
                if (parts.size == 2) {
                    teamA = parts[0].trim()
                    teamB = parts[1].trim()
                }
            } else {
                teamA = o.safeString("team_a", "team_1", "team1", "home_team")
                teamB = o.safeString("team_b", "team_2", "team2", "away_team")
            }

            val eventDate = o.safeString("event_date", "match_date", "date")
            val eventTime = o.safeString("event_time", "start_time")
            val combinedDateTime = listOf(eventDate, eventTime)
                .filter { it.isNotBlank() }
                .joinToString(" • ")
                .ifBlank { o.safeString("match_date_time") }

            val resultText = o.safeString("result_text", "score_or_result", "score", "result")
            val effectiveMatchTeams = matchTeams.ifBlank {
                if (teamA.isNotBlank() && teamB.isNotBlank()) "$teamA বনাম $teamB" else ""
            }

            add(
                SportsEvent(
                    id = o.safeString("id").ifBlank { "sp-$i" },
                    title = tournamentTitle,
                    sportType = runCatching { SportType.valueOf(o.safeString("sport_type").uppercase()) }
                        .getOrDefault(SportType.FOOTBALL),
                    status = runCatching { MatchStatus.valueOf(o.safeString("status").uppercase()) }
                        .getOrDefault(MatchStatus.UPCOMING),
                    teamA = teamA,
                    teamB = teamB,
                    venue = o.safeString("venue", "location", "ground"),
                    upazila = o.safeString("upazila").ifBlank { "সিরাজগঞ্জ সদর" },
                    matchDateTime = combinedDateTime,
                    scoreOrResult = resultText,
                    posterUrl = o.safeNullableString("poster_url", "image_url"),
                    organizerUserId = o.safeString("user_id", "organizer_user_id"),
                    isVerified = o.optBoolean("is_verified", false),
                    isDemo = false,
                    matchTeams = effectiveMatchTeams,
                    eventDate = eventDate,
                    eventTime = eventTime,
                    isHidden = false
                )
            )
        }
    }

    private fun parseEmergency(array: JSONArray): List<EmergencyService> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            add(
                EmergencyService(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    type = runCatching { EmergencyType.valueOf(o.optString("type")) }
                        .getOrDefault(EmergencyType.POLICE),
                    phone = o.optString("phone"),
                    upazila = o.optString("upazila", "সিরাজগঞ্জ সদর"),
                    address = o.optString("address"),
                    isNational = o.optBoolean("is_national", false),
                    isVerified = o.optBoolean("is_verified", true),
                    isDemo = false
                )
            )
        }
    }

    private fun parseHealth(array: JSONArray): List<HealthService> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            add(
                HealthService(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    type = runCatching { HealthType.valueOf(o.optString("type")) }
                        .getOrDefault(HealthType.DOCTOR),
                    specialty = o.optString("specialty"),
                    chamberTime = o.optString("chamber_time"),
                    phone = o.optString("phone"),
                    upazila = o.optString("upazila", "সিরাজগঞ্জ সদর"),
                    address = o.optString("address"),
                    isVerified = o.optBoolean("is_verified", false),
                    isDemo = false
                )
            )
        }
    }

    private fun parseDonors(array: JSONArray): List<BloodDonor> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            add(
                BloodDonor(
                    id = o.safeString("id").ifBlank { "bd-$i" },
                    name = o.safeString("name"),
                    bloodGroup = o.safeString("blood_group").ifBlank { "O+" },
                    upazila = o.safeString("upazila").ifBlank { "সিরাজগঞ্জ সদর" },
                    phone = o.safeString("phone"),
                    whatsappNumber = o.safeNullableString("whatsapp_number", "whatsapp"),
                    lastDonatedDate = o.safeString("last_donated_date"),
                    isAvailable = o.optBoolean("is_available", true),
                    userId = o.safeNullableString("user_id"),
                    isVerified = o.optBoolean("is_verified", true),
                    isDemo = false
                )
            )
        }
    }

    private fun parseTransport(array: JSONArray): List<TransportSchedule> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            add(
                TransportSchedule(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    mode = runCatching { TransportMode.valueOf(o.optString("mode")) }
                        .getOrDefault(TransportMode.BUS),
                    route = o.optString("route"),
                    departureTime = o.optString("departure_time"),
                    stationOrCounter = o.optString("station_or_counter"),
                    phone = o.optString("phone"),
                    upazila = o.optString("upazila", "সিরাজগঞ্জ সদর"),
                    notes = o.optString("notes"),
                    isVerified = o.optBoolean("is_verified", false),
                    isDemo = false
                )
            )
        }
    }

    private fun parsePlaces(array: JSONArray): List<HeritagePlace> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            add(
                HeritagePlace(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    upazila = o.optString("upazila", "সিরাজগঞ্জ সদর"),
                    description = o.optString("description"),
                    mapsUrl = o.optString("maps_url"),
                    imageKey = o.optString("image_key", "jamuna_hardpoint"),
                    categoryTag = o.optString("category_tag", "দর্শনীয় স্থান"),
                    isVerified = o.optBoolean("is_verified", false),
                    isDemo = false
                )
            )
        }
    }

    private fun JSONObject.safeString(vararg keys: String): String {
        for (key in keys) {
            if (!has(key) || isNull(key)) continue
            val value = optString(key, "").trim()
            if (value.isNotEmpty() && !value.equals("null", ignoreCase = true)) {
                return value
            }
        }
        return ""
    }

    private fun JSONObject.safeNullableString(vararg keys: String): String? =
        safeString(*keys).takeIf { it.isNotBlank() }

    private fun parseCommunityPosts(array: JSONArray): List<CommunityPost> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val isHidden = o.optBoolean("is_hidden", false)
            if (isHidden) continue
            val author = o.safeString("author_name").ifBlank { "নাগরিক" }
            val title = o.safeString("title")
            val bodyText = o.safeString("body", "content")
            val photoUrl = o.safeNullableString("image_url", "photo_url")
            val avatarUrl = o.safeNullableString("avatar_url")
            val createdAt = o.safeString("created_at").ifBlank { "সম্প্রতি" }
            val upazila = o.safeString("upazila").ifBlank { "সিরাজগঞ্জ সদর" }
            val isVerified = o.optBoolean("is_verified", false)
            val userId = o.safeString("user_id")
            val isOfficial = o.optBoolean("is_official", false) ||
                userId == com.example.data.model.SirajganjConstants.OFFICIAL_ADMIN_USER_ID ||
                author.equals("আমার সিরাজগঞ্জ", ignoreCase = true)
            add(
                CommunityPost(
                    id = o.safeString("id").ifBlank { "cp-$i" },
                    userId = userId,
                    authorName = author,
                    upazila = upazila,
                    title = title,
                    content = bodyText,
                    photoUrl = photoUrl,
                    avatarUrl = avatarUrl,
                    createdAt = createdAt,
                    reportCount = o.optInt("report_count", 0),
                    isHidden = isHidden,
                    isVerified = isVerified,
                    isOfficial = isOfficial,
                    isDemo = false
                )
            )
        }
    }

    private fun parsePostComments(array: JSONArray): List<PostComment> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val postId = o.safeString("post_id")
            val body = o.safeString("body", "content", "comment")
            if (postId.isBlank() || body.isBlank()) continue
            val userId = o.safeString("user_id")
            val authorName = o.safeString("author_name").ifBlank { "নাগরিক" }
            val isOfficial = o.optBoolean("is_official", false) ||
                userId == com.example.data.model.SirajganjConstants.OFFICIAL_ADMIN_USER_ID ||
                authorName.equals("আমার সিরাজগঞ্জ", ignoreCase = true)
            add(
                PostComment(
                    id = o.safeString("id").ifBlank { "pcm-$i" },
                    postId = postId,
                    userId = userId,
                    authorName = authorName,
                    avatarUrl = o.safeNullableString("avatar_url"),
                    comment = body,
                    parentCommentId = o.safeNullableString("parent_comment_id"),
                    createdAt = o.safeString("created_at").ifBlank { "সম্প্রতি" },
                    isOfficial = isOfficial
                )
            )
        }
    }

    private fun parsePostLikes(array: JSONArray): Map<String, Set<String>> {
        val map = mutableMapOf<String, MutableSet<String>>()
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val postId = o.safeString("post_id")
            val userId = o.safeString("user_id")
            if (postId.isNotBlank() && userId.isNotBlank()) {
                map.getOrPut(postId) { mutableSetOf() }.add(userId)
            }
        }
        return map
    }

    private fun parseNotices(array: JSONArray): List<NoticeItem> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val isActive = if (o.has("is_active") && !o.isNull("is_active")) {
                o.optBoolean("is_active", true)
            } else true
            if (!isActive) continue
            val title = o.safeString("title")
            val body = o.safeString("body", "message", "content", "description")
            if (title.isBlank() && body.isBlank()) continue
            add(
                NoticeItem(
                    id = o.safeString("id").ifBlank { "notice-$i" },
                    title = title,
                    body = body,
                    linkUrl = o.safeNullableString("link_url"),
                    buttonLabel = o.safeNullableString("button_label"),
                    isActive = true,
                    createdAt = o.safeString("created_at")
                )
            )
        }
    }

    private fun parseItemReviews(array: JSONArray): List<ItemReview> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            add(
                ItemReview(
                    id = o.optString("id"),
                    itemId = o.optString("item_id"),
                    itemCategory = o.optString("item_category"),
                    userId = o.optString("user_id"),
                    authorName = o.optString("author_name", "নাগরিক"),
                    rating = o.optInt("rating", 5).coerceIn(1, 5),
                    comment = o.optString("comment"),
                    avatarUrl = o.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" },
                    createdAt = o.optString("created_at", "সম্প্রতি"),
                    isDemo = false
                )
            )
        }
    }

    private fun parseChatMessages(array: JSONArray): List<ChatMessage> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val senderId = o.optString("sender_id")
            val receiverId = o.optString("receiver_id")
            val message = o.optString("message")
            if (senderId.isBlank() || receiverId.isBlank() || message.isBlank()) continue
            add(
                ChatMessage(
                    id = o.optString("id"),
                    senderId = senderId,
                    receiverId = receiverId,
                    message = message,
                    createdAt = o.optString("created_at", ""),
                    isRead = o.optBoolean("is_read", false),
                    isDemo = false
                )
            )
        }
    }

    private fun parseSubmissions(array: JSONArray): List<PendingSubmission> = buildList {
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            add(
                PendingSubmission(
                    id = o.optString("id"),
                    category = runCatching { SubmissionCategory.valueOf(o.optString("category")) }
                        .getOrDefault(SubmissionCategory.HEALTH),
                    title = o.optString("title"),
                    subtitle = o.optString("subtitle"),
                    phone = o.optString("phone"),
                    upazila = o.optString("upazila", "সিরাজগঞ্জ সদর"),
                    addressOrTime = o.optString("address_or_time"),
                    submittedByEmail = o.optString("submitted_by_email"),
                    submittedAt = o.optString("submitted_at"),
                    isVerified = o.optBoolean("is_verified", false)
                )
            )
        }
    }
}
