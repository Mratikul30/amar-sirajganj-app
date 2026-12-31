package com.example.data.remote

import com.example.data.model.UserRole
import com.example.data.model.UserSession
import kotlinx.coroutines.Dispatchers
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

/**
 * Modular Supabase REST + GoTrue Auth client (equivalent to src/lib/supabase.ts).
 * Gracefully returns failure results when Supabase credentials are not configured,
 * allowing the repository layer to fall back to clearly marked Bengali demo data.
 */
class SupabaseClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    val isConfigured: Boolean
        get() = SupabaseConfig.isConfigured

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

                httpClient.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException("লগইন ব্যর্থ হয়েছে (${response.code})")
                        )
                    }
                    val json = JSONObject(body)
                    val accessToken = json.optString("access_token")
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
                            accessToken = accessToken,
                            avatarUrl = profileInfo.avatarUrl,
                            bio = profileInfo.bio,
                            isDemoSession = false
                        )
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchProfileRoleAndName(
        userId: String,
        accessToken: String
    ): Pair<UserRole, String> = withContext(Dispatchers.IO) {
        val info = fetchProfileInternal(userId, accessToken)
        info.role to info.fullName
    }

    suspend fun fetchProfileDetails(
        userId: String,
        accessToken: String
    ): Triple<UserRole, String, String?> = withContext(Dispatchers.IO) {
        val info = fetchProfileInternal(userId, accessToken)
        Triple(info.role, info.fullName, info.avatarUrl)
    }

    suspend fun fetchProfileFullDetails(
        userId: String,
        accessToken: String
    ): ProfileDetails = withContext(Dispatchers.IO) {
        fetchProfileInternal(userId, accessToken)
    }

    /**
     * Updates ONLY full_name, avatar_url, and/or bio on the user's own profile row.
     * Security invariant: NEVER includes `role` in the update payload.
     */
    suspend fun updateProfile(
        userId: String,
        fullName: String? = null,
        avatarUrl: String? = null,
        bio: String? = null,
        accessToken: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured || userId.isBlank() || accessToken.isBlank()) {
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
            return@withContext Result.success(Unit)
        }
        return@withContext updateRow("profiles", userId, payload, accessToken)
    }

    private fun fetchProfileInternal(userId: String, accessToken: String): ProfileDetails {
        if (!isConfigured || userId.isBlank() || accessToken.isBlank()) {
            return ProfileDetails(UserRole.USER, "", null, null)
        }
        return try {
            val request = Request.Builder()
                .url("${SupabaseConfig.restBaseUrl}/profiles?select=role,full_name,avatar_url,bio&id=eq.$userId&limit=1")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@use fetchProfileFallbackWithoutBio(userId, accessToken)
                }
                val arr = JSONArray(response.body?.string().orEmpty())
                val obj = arr.optJSONObject(0) ?: return ProfileDetails(UserRole.USER, "", null, null)
                val role = if (obj.optString("role", "user").equals("admin", ignoreCase = true)) {
                    UserRole.ADMIN
                } else UserRole.USER
                val avatar = obj.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" }
                val bio = obj.optString("bio").takeIf { it.isNotBlank() && it != "null" }
                ProfileDetails(role, obj.optString("full_name", ""), avatar, bio)
            }
        } catch (_: Exception) {
            ProfileDetails(UserRole.USER, "", null, null)
        }
    }

    private fun fetchProfileFallbackWithoutBio(userId: String, accessToken: String): ProfileDetails {
        return try {
            val request = Request.Builder()
                .url("${SupabaseConfig.restBaseUrl}/profiles?select=role,full_name,avatar_url&id=eq.$userId&limit=1")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@use fetchProfileFallbackWithoutAvatar(userId, accessToken)
                }
                val arr = JSONArray(response.body?.string().orEmpty())
                val obj = arr.optJSONObject(0) ?: return ProfileDetails(UserRole.USER, "", null, null)
                val role = if (obj.optString("role", "user").equals("admin", ignoreCase = true)) {
                    UserRole.ADMIN
                } else UserRole.USER
                val avatar = obj.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" }
                ProfileDetails(role, obj.optString("full_name", ""), avatar, null)
            }
        } catch (_: Exception) {
            ProfileDetails(UserRole.USER, "", null, null)
        }
    }

    private fun fetchProfileFallbackWithoutAvatar(userId: String, accessToken: String): ProfileDetails {
        return try {
            val request = Request.Builder()
                .url("${SupabaseConfig.restBaseUrl}/profiles?select=role,full_name&id=eq.$userId&limit=1")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return ProfileDetails(UserRole.USER, "", null, null)
                val arr = JSONArray(response.body?.string().orEmpty())
                val obj = arr.optJSONObject(0) ?: return ProfileDetails(UserRole.USER, "", null, null)
                val role = if (obj.optString("role", "user").equals("admin", ignoreCase = true)) {
                    UserRole.ADMIN
                } else UserRole.USER
                ProfileDetails(role, obj.optString("full_name", ""), null, null)
            }
        } catch (_: Exception) {
            ProfileDetails(UserRole.USER, "", null, null)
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

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("নিবন্ধন ব্যর্থ হয়েছে (${response.code})")
                    )
                }
                val json = JSONObject(body)
                val accessToken = json.optString("access_token")
                val userObj = json.optJSONObject("user") ?: json
                Result.success(
                    UserSession(
                        id = userObj.optString("id", "new-user"),
                        email = userObj.optString("email", email),
                        displayName = fullName.ifBlank { email.substringBefore("@") },
                        role = UserRole.USER,
                        accessToken = accessToken,
                        isDemoSession = false
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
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
            val bearer = accessToken.takeUnless { it.isNullOrBlank() }
                ?: SupabaseConfig.anonKey.takeIf { SupabaseConfig.isAnonKeyJwt }
            val requestBuilder = Request.Builder()
                .url("${SupabaseConfig.restBaseUrl}/$table?$queryParams")
                .addHeader("apikey", SupabaseConfig.anonKey)
            if (!bearer.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $bearer")
            }
            val request = requestBuilder.get().build()

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("ডেটা লোড ব্যর্থ ($table: ${response.code})")
                    )
                }
                Result.success(JSONArray(body))
            }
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
            val request = Request.Builder()
                .url("${SupabaseConfig.restBaseUrl}/$table")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val respBody = response.body?.string().orEmpty()
                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(
                    IllegalStateException(extractSupabaseError(respBody, "সংরক্ষণ ব্যর্থ (${response.code})"))
                )
            }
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
            val request = Request.Builder()
                .url("${SupabaseConfig.restBaseUrl}/$table?id=eq.$id")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .patch(payload.toString().toRequestBody(jsonMediaType))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(IllegalStateException("আপডেট ব্যর্থ (${response.code})"))
            }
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
            val request = Request.Builder()
                .url("${SupabaseConfig.restBaseUrl}/$table?$queryParams")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .patch(payload.toString().toRequestBody(jsonMediaType))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(IllegalStateException("আপডেট ব্যর্থ (${response.code})"))
            }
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
            val request = Request.Builder()
                .url("${SupabaseConfig.restBaseUrl}/$table?id=eq.$id")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .delete()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(IllegalStateException("মুছে ফেলা ব্যর্থ (${response.code})"))
            }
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
            val request = Request.Builder()
                .url("${SupabaseConfig.restBaseUrl}/$table?$queryParams")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .delete()
                .build()

            httpClient.newCall(request).execute().use { response ->
                val respBody = response.body?.string().orEmpty()
                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(
                    IllegalStateException(extractSupabaseError(respBody, "মুছে ফেলা ব্যর্থ (${response.code})"))
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Uploads compressed image bytes to Supabase Storage bucket (default: `post-images`)
     * and returns the public object URL for saving inside `community_posts`.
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
            val bearer = accessToken.takeUnless { it.isNullOrBlank() } ?: SupabaseConfig.anonKey
            val request = Request.Builder()
                .url("${SupabaseConfig.url}/storage/v1/object/$bucket/$objectPath")
                .addHeader("apikey", SupabaseConfig.anonKey)
                .addHeader("Authorization", "Bearer $bearer")
                .addHeader("Content-Type", contentType)
                .addHeader("x-upsert", "true")
                .post(bytes.toRequestBody(contentType.toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val respBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException(extractSupabaseError(respBody, "ছবি আপলোড ব্যর্থ (${response.code})"))
                    )
                }
                val publicUrl = "${SupabaseConfig.url}/storage/v1/object/public/$bucket/$objectPath"
                Result.success(publicUrl)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractSupabaseError(body: String, fallback: String): String {
        if (body.isBlank()) return fallback
        return try {
            val obj = JSONObject(body)
            val msg = obj.optString("message").ifBlank { obj.optString("error") }
                .ifBlank { obj.optString("msg") }
                .ifBlank { obj.optString("details") }
            if (msg.isNotBlank() && !msg.equals("null", ignoreCase = true)) {
                "$fallback: $msg"
            } else fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
