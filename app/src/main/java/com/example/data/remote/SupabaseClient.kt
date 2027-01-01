package com.example.data.remote

import com.example.data.model.UserRole
import com.example.data.model.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ProfileDetails(
    val role: UserRole,
    val fullName: String,
    val avatarUrl: String?,
    val bio: String?
)

private data class HttpCallResult(
    val code: Int,
    val isSuccessful: Boolean,
    val body: String
)

/**
 * Modular Supabase REST + GoTrue Auth client with automatic JWT refresh retry
 * and readable error extraction across all Auth, REST, and Storage requests.
 */
class SupabaseClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val refreshMutex = Mutex()

    @Volatile
    var currentAccessToken: String = ""
        private set

    @Volatile
    var currentRefreshToken: String = ""
        private set

    @Volatile
    private var tokenRefreshListener: (suspend (accessToken: String, refreshToken: String) -> Unit)? = null

    val isConfigured: Boolean
        get() = SupabaseConfig.isConfigured

    fun setSessionTokens(accessToken: String, refreshToken: String) {
        currentAccessToken = accessToken
        currentRefreshToken = refreshToken
    }

    fun clearSessionTokens() {
        currentAccessToken = ""
        currentRefreshToken = ""
    }

    fun setTokenRefreshListener(listener: (suspend (accessToken: String, refreshToken: String) -> Unit)?) {
        tokenRefreshListener = listener
    }

    private fun isAuthExpired(code: Int, body: String): Boolean {
        if (code == 401) return true
        val lower = body.lowercase()
        return lower.contains("jwt expired") ||
            lower.contains("invalid jwt") ||
            lower.contains("token is expired") ||
            lower.contains("bad_jwt")
    }

    suspend fun refreshAccessToken(explicitRefreshToken: String? = null, failedAccessToken: String? = null): Result<Pair<String, String>> =
        refreshMutex.withLock {
            withContext(Dispatchers.IO) {
                if (!isConfigured) {
                    return@withContext Result.failure(IllegalStateException("Supabase সংযুক্ত নেই"))
                }
                // If another concurrent call already rotated the token, reuse it without double-refreshing.
                if (!failedAccessToken.isNullOrBlank() &&
                    currentAccessToken.isNotBlank() &&
                    currentAccessToken != failedAccessToken
                ) {
                    return@withContext Result.success(currentAccessToken to currentRefreshToken)
                }

                val tokenToUse = explicitRefreshToken?.takeIf { it.isNotBlank() } ?: currentRefreshToken
                if (tokenToUse.isBlank()) {
                    return@withContext Result.failure(
                        IllegalStateException("সেশনের মেয়াদ শেষ হয়েছে, অনুগ্রহ করে পুনরায় লগইন করুন।")
                    )
                }

                try {
                    val payload = JSONObject().put("refresh_token", tokenToUse).toString()
                    val request = Request.Builder()
                        .url("${SupabaseConfig.authBaseUrl}/token?grant_type=refresh_token")
                        .addHeader("apikey", SupabaseConfig.anonKey)
                        .addHeader("Content-Type", "application/json")
                        .post(payload.toRequestBody(jsonMediaType))
                        .build()

                    httpClient.newCall(request).execute().use { response ->
                        val body = response.body?.string().orEmpty()
                        if (!response.isSuccessful) {
                            return@withContext Result.failure(
                                IllegalStateException(
                                    extractAuthError(
                                        body,
                                        response.code,
                                        "সেশনের মেয়াদ শেষ হয়েছে, অনুগ্রহ করে পুনরায় লগইন করুন।"
                                    )
                                )
                            )
                        }
                        val json = JSONObject(body)
                        val newAccess = json.optString("access_token").trim()
                        val newRefresh = json.optString("refresh_token").trim().ifBlank { tokenToUse }
                        if (newAccess.isBlank()) {
                            return@withContext Result.failure(
                                IllegalStateException("নতুন সেশন টোকেন পাওয়া যায়নি, পুনরায় লগইন করুন।")
                            )
                        }
                        currentAccessToken = newAccess
                        currentRefreshToken = newRefresh
                        tokenRefreshListener?.invoke(newAccess, newRefresh)
                        Result.success(newAccess to newRefresh)
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }

    /**
     * Executes an authenticated HTTP request. If Supabase returns HTTP 401 or a JWT-expired
     * error and we have a refresh token, refreshes the session once and retries seamlessly.
     */
    private suspend fun executeWithAutoRefresh(
        providedToken: String?,
        allowRefresh: Boolean = true,
        buildRequest: (bearerToken: String?) -> Request
    ): HttpCallResult = withContext(Dispatchers.IO) {
        val initialToken = currentAccessToken.takeIf { !providedToken.isNullOrBlank() && it.isNotBlank() }
            ?: providedToken?.takeIf { it.isNotBlank() }

        val firstRes = httpClient.newCall(buildRequest(initialToken)).execute().use { resp ->
            HttpCallResult(resp.code, resp.isSuccessful, resp.body?.string().orEmpty())
        }

        if (allowRefresh &&
            !initialToken.isNullOrBlank() &&
            !firstRes.isSuccessful &&
            isAuthExpired(firstRes.code, firstRes.body) &&
            currentRefreshToken.isNotBlank()
        ) {
            val refreshed = refreshAccessToken(failedAccessToken = initialToken)
            if (refreshed.isSuccess) {
                val newAccess = refreshed.getOrThrow().first
                return@withContext httpClient.newCall(buildRequest(newAccess)).execute().use { retryResp ->
                    HttpCallResult(retryResp.code, retryResp.isSuccessful, retryResp.body?.string().orEmpty())
                }
            }
        }
        firstRes
    }

    suspend fun signInWithEmail(email: String, password: String): Result<UserSession> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) {
                return@withContext Result.failure(IllegalStateException("Supabase সংযুক্ত নেই"))
            }
            try {
                val payload = JSONObject()
                    .put("email", email)
                    .put("password", password)
                    .toString()
                val request = Request.Builder()
                    .url("${SupabaseConfig.authBaseUrl}/token?grant_type=password")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Content-Type", "application/json")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()

                val res = httpClient.newCall(request).execute().use { response ->
                    HttpCallResult(response.code, response.isSuccessful, response.body?.string().orEmpty())
                }
                if (!res.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException(extractAuthError(res.body, res.code, "লগইন ব্যর্থ হয়েছে (${res.code})"))
                    )
                }
                val json = JSONObject(res.body)
                val accessToken = json.optString("access_token")
                val refreshToken = json.optString("refresh_token")
                setSessionTokens(accessToken, refreshToken)

                val userObj = json.optJSONObject("user") ?: JSONObject()
                val userEmail = userObj.optString("email", email)
                val metadata = userObj.optJSONObject("user_metadata")
                val userId = userObj.optString("id", "live-user")
                val fallbackName = metadata?.optString("full_name")
                    .takeUnless { it.isNullOrBlank() }
                    ?: userEmail.substringBefore("@")

                val profileInfo = fetchProfileInternal(userId, accessToken)
                Result.success(
                    UserSession(
                        id = userId,
                        email = userEmail,
                        displayName = profileInfo.fullName.ifBlank { fallbackName },
                        role = profileInfo.role,
                        accessToken = currentAccessToken.ifBlank { accessToken },
                        refreshToken = currentRefreshToken.ifBlank { refreshToken },
                        avatarUrl = profileInfo.avatarUrl,
                        bio = profileInfo.bio,
                        isDemoSession = false
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun signUpWithEmail(
        email: String,
        password: String,
        fullName: String
    ): Result<UserSession> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("Supabase সংযুক্ত নেই"))
        }
        try {
            val payload = JSONObject()
                .put("email", email)
                .put("password", password)
                .put("data", JSONObject().put("full_name", fullName).put("role", "user"))
                .toString()
            val request = Request.Builder()
                .url("${SupabaseConfig.authBaseUrl}/signup")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody(jsonMediaType))
                .build()

            val res = httpClient.newCall(request).execute().use { response ->
                HttpCallResult(response.code, response.isSuccessful, response.body?.string().orEmpty())
            }
            if (!res.isSuccessful) {
                return@withContext Result.failure(
                    IllegalStateException(extractAuthError(res.body, res.code, "নিবন্ধন ব্যর্থ হয়েছে (${res.code})"))
                )
            }
            val json = JSONObject(res.body)
            val accessToken = json.optString("access_token")
            val refreshToken = json.optString("refresh_token")
            val userObj = json.optJSONObject("user") ?: json
            val userId = userObj.optString("id", "new-user")
            if (accessToken.isNotBlank()) {
                setSessionTokens(accessToken, refreshToken)
            }
            Result.success(
                UserSession(
                    id = userId,
                    email = userObj.optString("email", email),
                    displayName = fullName.ifBlank { email.substringBefore("@") },
                    role = UserRole.USER,
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    isDemoSession = false
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchProfileRoleAndName(
        userId: String,
        accessToken: String
    ): Pair<UserRole, String> {
        val info = fetchProfileInternal(userId, accessToken)
        return info.role to info.fullName
    }

    suspend fun fetchProfileDetails(
        userId: String,
        accessToken: String
    ): Triple<UserRole, String, String?> {
        val info = fetchProfileInternal(userId, accessToken)
        return Triple(info.role, info.fullName, info.avatarUrl)
    }

    suspend fun fetchProfileFullDetails(
        userId: String,
        accessToken: String
    ): ProfileDetails = fetchProfileInternal(userId, accessToken)

    /**
     * Updates ONLY full_name, avatar_url, and/or bio on the user's own profile row.
     * Uses `Prefer: return=representation` and falls back to upsert (merge-duplicates)
     * if the profile row did not yet exist. Security invariant: NEVER includes `role`.
     */
    suspend fun updateProfile(
        userId: String,
        fullName: String? = null,
        avatarUrl: String? = null,
        bio: String? = null,
        accessToken: String
    ): Result<ProfileDetails?> = withContext(Dispatchers.IO) {
        if (!isConfigured || userId.isBlank() || (accessToken.isBlank() && currentAccessToken.isBlank())) {
            return@withContext Result.failure(IllegalStateException("অ্যাকাউন্টে লগইন নেই"))
        }
        val payload = JSONObject()
        if (fullName != null) {
            payload.put("full_name", fullName.trim())
        }
        if (avatarUrl != null) {
            payload.put("avatar_url", avatarUrl)
        }
        if (bio != null) {
            val trimmedBio = bio.trim()
            payload.put("bio", if (trimmedBio.isEmpty()) JSONObject.NULL else trimmedBio)
        }
        if (payload.length() == 0) {
            return@withContext Result.success(null)
        }

        try {
            val patchRes = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/profiles?id=eq.$userId")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=representation")
                    .patch(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            }
            if (!patchRes.isSuccessful) {
                return@withContext Result.failure(
                    IllegalStateException(extractSupabaseError(patchRes.body, "প্রোফাইল আপডেট ব্যর্থ (${patchRes.code})"))
                )
            }

            val parsedUpdated = parseFirstProfileDetails(patchRes.body)
            if (parsedUpdated != null) {
                return@withContext Result.success(parsedUpdated)
            }

            // If PATCH returned empty array [], upsert the row (without touching `role`).
            val upsertPayload = JSONObject(payload.toString()).put("id", userId)
            val upsertRes = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/profiles?on_conflict=id")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "resolution=merge-duplicates,return=representation")
                    .post(upsertPayload.toString().toRequestBody(jsonMediaType))
                    .build()
            }
            if (!upsertRes.isSuccessful) {
                return@withContext Result.failure(
                    IllegalStateException(extractSupabaseError(upsertRes.body, "প্রোফাইল সংরক্ষণ ব্যর্থ (${upsertRes.code})"))
                )
            }
            Result.success(parseFirstProfileDetails(upsertRes.body))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseFirstProfileDetails(body: String): ProfileDetails? {
        if (body.isBlank()) return null
        return try {
            val arr = JSONArray(body)
            val obj = arr.optJSONObject(0) ?: return null
            val role = if (obj.optString("role", "user").equals("admin", ignoreCase = true)) {
                UserRole.ADMIN
            } else UserRole.USER
            val avatar = obj.optString("avatar_url").takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
            val bio = obj.optString("bio").takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
            ProfileDetails(role, obj.optString("full_name", ""), avatar, bio)
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun fetchProfileInternal(userId: String, accessToken: String): ProfileDetails {
        if (!isConfigured || userId.isBlank() || (accessToken.isBlank() && currentAccessToken.isBlank())) {
            return ProfileDetails(UserRole.USER, "", null, null)
        }
        return try {
            val res = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/profiles?select=role,full_name,avatar_url,bio&id=eq.$userId&limit=1")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .get()
                    .build()
            }
            if (!res.isSuccessful) {
                return fetchProfileFallbackWithoutBio(userId, accessToken)
            }
            parseFirstProfileDetails(res.body) ?: ProfileDetails(UserRole.USER, "", null, null)
        } catch (_: Exception) {
            ProfileDetails(UserRole.USER, "", null, null)
        }
    }

    private suspend fun fetchProfileFallbackWithoutBio(userId: String, accessToken: String): ProfileDetails {
        return try {
            val res = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/profiles?select=role,full_name,avatar_url&id=eq.$userId&limit=1")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .get()
                    .build()
            }
            if (!res.isSuccessful) {
                return fetchProfileFallbackWithoutAvatar(userId, accessToken)
            }
            parseFirstProfileDetails(res.body)?.copy(bio = null)
                ?: ProfileDetails(UserRole.USER, "", null, null)
        } catch (_: Exception) {
            ProfileDetails(UserRole.USER, "", null, null)
        }
    }

    private suspend fun fetchProfileFallbackWithoutAvatar(userId: String, accessToken: String): ProfileDetails {
        return try {
            val res = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/profiles?select=role,full_name&id=eq.$userId&limit=1")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .get()
                    .build()
            }
            if (!res.isSuccessful) return ProfileDetails(UserRole.USER, "", null, null)
            parseFirstProfileDetails(res.body)?.copy(avatarUrl = null, bio = null)
                ?: ProfileDetails(UserRole.USER, "", null, null)
        } catch (_: Exception) {
            ProfileDetails(UserRole.USER, "", null, null)
        }
    }

    fun googleOAuthAuthorizeUrl(redirectTo: String = "amarsirajganj://auth"): String {
        return "${SupabaseConfig.authBaseUrl}/authorize?provider=google&redirect_to=$redirectTo"
    }

    suspend fun fetchTable(
        table: String,
        queryParams: String = "select=*&order=created_at.desc",
        accessToken: String? = null
    ): Result<JSONArray> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("Supabase সংযুক্ত নেই"))
        }
        try {
            val hasUserToken = !accessToken.isNullOrBlank()
            val res = executeWithAutoRefresh(
                providedToken = accessToken,
                allowRefresh = hasUserToken
            ) { token ->
                val bearer = token.takeUnless { it.isNullOrBlank() }
                    ?: SupabaseConfig.anonKey.takeIf { SupabaseConfig.isAnonKeyJwt }
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/$table?$queryParams")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .apply {
                        if (!bearer.isNullOrBlank()) {
                            addHeader("Authorization", "Bearer $bearer")
                        }
                    }
                    .get()
                    .build()
            }
            if (!res.isSuccessful) {
                return@withContext Result.failure(
                    IllegalStateException(extractSupabaseError(res.body, "ডেটা লোড ব্যর্থ ($table: ${res.code})"))
                )
            }
            Result.success(JSONArray(res.body))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun insertRow(
        table: String,
        payload: JSONObject,
        accessToken: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("Supabase সংযুক্ত নেই"))
        }
        try {
            val res = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/$table")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=minimal")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            }
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(
                IllegalStateException(extractSupabaseError(res.body, "সংরক্ষণ ব্যর্থ (${res.code})"))
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateRow(
        table: String,
        id: String,
        payload: JSONObject,
        accessToken: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("Supabase সংযুক্ত নেই"))
        }
        try {
            val res = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/$table?id=eq.$id")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=minimal")
                    .patch(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            }
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(
                IllegalStateException(extractSupabaseError(res.body, "আপডেট ব্যর্থ (${res.code})"))
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun patchRows(
        table: String,
        queryParams: String,
        payload: JSONObject,
        accessToken: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("সংযোগ নেই"))
        }
        try {
            val res = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/$table?$queryParams")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=minimal")
                    .patch(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            }
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(
                IllegalStateException(extractSupabaseError(res.body, "আপডেট ব্যর্থ (${res.code})"))
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRow(
        table: String,
        id: String,
        accessToken: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("Supabase সংযুক্ত নেই"))
        }
        try {
            val res = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/$table?id=eq.$id")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .delete()
                    .build()
            }
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(
                IllegalStateException(extractSupabaseError(res.body, "মুছে ফেলা ব্যর্থ (${res.code})"))
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRows(
        table: String,
        queryParams: String,
        accessToken: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("Supabase সংযুক্ত নেই"))
        }
        try {
            val res = executeWithAutoRefresh(accessToken) { token ->
                Request.Builder()
                    .url("${SupabaseConfig.restBaseUrl}/$table?$queryParams")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer ${token.orEmpty()}")
                    .delete()
                    .build()
            }
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(
                IllegalStateException(extractSupabaseError(res.body, "মুছে ফেলা ব্যর্থ (${res.code})"))
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Uploads compressed image bytes to Supabase Storage bucket (default: `post-images`)
     * and returns the public object URL for saving inside `community_posts` or `profiles`.
     */
    suspend fun uploadToStorage(
        bucket: String = "post-images",
        objectPath: String,
        bytes: ByteArray,
        contentType: String = "image/jpeg",
        accessToken: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("Supabase সংযুক্ত নেই"))
        }
        try {
            val res = executeWithAutoRefresh(accessToken) { token ->
                val bearer = token.takeUnless { it.isNullOrBlank() } ?: SupabaseConfig.anonKey
                Request.Builder()
                    .url("${SupabaseConfig.url}/storage/v1/object/$bucket/$objectPath")
                    .addHeader("apikey", SupabaseConfig.anonKey)
                    .addHeader("Authorization", "Bearer $bearer")
                    .addHeader("Content-Type", contentType)
                    .addHeader("x-upsert", "true")
                    .post(bytes.toRequestBody(contentType.toMediaType()))
                    .build()
            }
            if (!res.isSuccessful) {
                return@withContext Result.failure(
                    IllegalStateException(extractSupabaseError(res.body, "ছবি আপলোড ব্যর্থ (${res.code})"))
                )
            }
            val publicUrl = "${SupabaseConfig.url}/storage/v1/object/public/$bucket/$objectPath"
            Result.success(publicUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractAuthError(body: String, code: Int, fallback: String): String {
        val rawMsg = if (body.isNotBlank()) {
            try {
                val obj = JSONObject(body)
                obj.optString("error_description")
                    .ifBlank { obj.optString("msg") }
                    .ifBlank { obj.optString("message") }
                    .ifBlank { obj.optString("error") }
                    .trim()
            } catch (_: Exception) {
                ""
            }
        } else ""
        if (rawMsg.isBlank() || rawMsg.equals("null", ignoreCase = true)) {
            return fallback
        }
        val lower = rawMsg.lowercase()
        val localized = when {
            lower.contains("invalid login credentials") -> "ভুল ইমেইল বা পাসওয়ার্ড"
            lower.contains("email not confirmed") -> "ইমেইল ভেরিফাই করা হয়নি — আপনার ইনবক্স চেক করুন"
            lower.contains("user already registered") || lower.contains("already exists") -> "এই ইমেইল দিয়ে আগেই অ্যাকাউন্ট খোলা হয়েছে"
            lower.contains("password should be at least") -> "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে"
            lower.contains("rate limit") || code == 429 -> "অনেকবার চেষ্টা করা হয়েছে, কিছুক্ষণ পর আবার চেষ্টা করুন"
            else -> null
        }
        return if (localized != null) "$localized ($rawMsg)" else "$fallback: $rawMsg"
    }

    private fun extractSupabaseError(body: String, fallback: String): String {
        if (body.isBlank()) return fallback
        return try {
            val obj = JSONObject(body)
            val msg = obj.optString("message")
                .ifBlank { obj.optString("error_description") }
                .ifBlank { obj.optString("error") }
                .ifBlank { obj.optString("msg") }
                .ifBlank { obj.optString("details") }
                .ifBlank { obj.optString("hint") }
                .trim()
            if (msg.isNotBlank() && !msg.equals("null", ignoreCase = true)) {
                "$fallback: $msg"
            } else fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
