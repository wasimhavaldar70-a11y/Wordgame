package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class SupabaseAuthRequest(
    val email: String,
    val password: String
)

data class SupabaseUserDto(
    val id: String,
    val email: String? = null
)

data class SupabaseAuthResponse(
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    val user: SupabaseUserDto? = null
)

data class EdgeSyncPayload(
    @Json(name = "idempotency_key") val idempotencyKey: String,
    @Json(name = "action_type") val actionType: String,
    @Json(name = "payload_json") val payloadJson: String
)

data class EdgeSyncResponse(
    val status: String = "ok",
    val message: String? = null
)

data class RemoteLeaderboardEntry(
    @Json(name = "player_id") val playerId: String,
    @Json(name = "display_name") val displayName: String,
    @Json(name = "avatar_emoji") val avatarEmoji: String = "🦊",
    @Json(name = "total_xp") val totalXp: Int,
    @Json(name = "levels_completed") val levelsCompleted: Int,
    @Json(name = "rank_title") val rankTitle: String = "Word Seeker"
)

interface SupabaseRestApi {
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Body body: SupabaseAuthRequest
    ): Response<SupabaseAuthResponse>

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(
        @Header("apikey") apiKey: String,
        @Body body: SupabaseAuthRequest
    ): Response<SupabaseAuthResponse>

    @POST("functions/v1/synchronize-player-progress")
    suspend fun synchronizeProgress(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearerToken: String,
        @Body payload: EdgeSyncPayload
    ): Response<EdgeSyncResponse>

    @GET("functions/v1/get-leaderboard")
    suspend fun getLeaderboard(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearerToken: String,
        @Query("scope") scope: String
    ): Response<List<RemoteLeaderboardEntry>>
}

/**
 * Connects to the user's Supabase project when SUPABASE_URL and SUPABASE_ANON_KEY are configured
 * via the AI Studio Secrets panel. Never stores or exposes service-role keys.
 */
class SupabaseCloudClient {

    private val baseUrl: String = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
    private val anonKey: String = BuildConfig.SUPABASE_ANON_KEY.trim()

    @Volatile
    private var accessToken: String? = null

    val isConfigured: Boolean
        get() = baseUrl.startsWith("https://") &&
            !baseUrl.contains("your-project.supabase.co") &&
            anonKey.isNotBlank() &&
            !anonKey.contains("YOUR_SUPABASE_ANON_KEY")

    private val api: SupabaseRestApi? by lazy {
        if (!isConfigured) return@lazy null
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .addInterceptor(logger)
            .build()

        Retrofit.Builder()
            .baseUrl("$baseUrl/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseRestApi::class.java)
    }

    suspend fun signIn(email: String, password: String): Result<SupabaseAuthResponse> {
        val service = api ?: return Result.failure(
            IllegalStateException("Configure SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets to enable cloud sign-in.")
        )
        return try {
            val response = service.signIn(anonKey, SupabaseAuthRequest(email, password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                accessToken = body.accessToken
                Result.success(body)
            } else {
                Result.failure(IllegalStateException("Sign-in failed (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, password: String): Result<SupabaseAuthResponse> {
        val service = api ?: return Result.failure(
            IllegalStateException("Configure SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets to enable cloud registration.")
        )
        return try {
            val response = service.signUp(anonKey, SupabaseAuthRequest(email, password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                accessToken = body.accessToken
                Result.success(body)
            } else {
                Result.failure(IllegalStateException("Sign-up failed (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        accessToken = null
    }

    suspend fun pushPendingSync(idempotencyKey: String, actionType: String, payloadJson: String): Boolean {
        val service = api ?: return false
        val token = accessToken ?: return false
        return try {
            val res = service.synchronizeProgress(
                apiKey = anonKey,
                bearerToken = "Bearer $token",
                payload = EdgeSyncPayload(idempotencyKey, actionType, payloadJson)
            )
            res.isSuccessful
        } catch (_: Exception) {
            false
        }
    }

    suspend fun fetchLeaderboard(scope: String): List<RemoteLeaderboardEntry>? {
        val service = api ?: return null
        val token = accessToken ?: anonKey
        return try {
            val res = service.getLeaderboard(anonKey, "Bearer $token", scope)
            if (res.isSuccessful) res.body() else null
        } catch (_: Exception) {
            null
        }
    }
}
