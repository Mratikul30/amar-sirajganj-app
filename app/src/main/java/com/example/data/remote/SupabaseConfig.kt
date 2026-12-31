package com.example.data.remote

import com.example.BuildConfig

/**
 * Mirrors web env variables VITE_SUPABASE_URL and VITE_SUPABASE_ANON_KEY.
 * Values are injected from `.env` / AI Studio Secrets via the Secrets Gradle Plugin.
 */
object SupabaseConfig {
    val url: String
        get() = try {
            BuildConfig.SUPABASE_URL
                .trim()
                .removeSuffix("/")
                .removeSuffix("/rest/v1")
                .removeSuffix("/auth/v1")
                .removeSuffix("/")
        } catch (_: Throwable) {
            ""
        }

    val anonKey: String
        get() = try {
            BuildConfig.SUPABASE_ANON_KEY.trim()
        } catch (_: Throwable) {
            ""
        }

    val isAnonKeyJwt: Boolean
        get() = anonKey.startsWith("eyJ")

    val isConfigured: Boolean
        get() = url.isNotBlank() &&
            url.startsWith("https://") &&
            !url.contains("your-project") &&
            anonKey.isNotBlank() &&
            !anonKey.contains("YOUR_SUPABASE_ANON_KEY")

    val restBaseUrl: String
        get() = "$url/rest/v1"

    val authBaseUrl: String
        get() = "$url/auth/v1"

    val realtimeWebSocketUrl: String
        get() {
            val wsBase = url
                .replaceFirst("https://", "wss://")
                .replaceFirst("http://", "ws://")
            return "$wsBase/realtime/v1/websocket?apikey=$anonKey&vsn=1.0.0"
        }
}
