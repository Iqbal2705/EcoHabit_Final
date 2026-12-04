package com.example.mobile_iqbal.data.remote

import com.example.mobile_iqbal.data.model.EcoGoal
import com.example.mobile_iqbal.data.model.EcoLog
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.DELETE
import retrofit2.http.Query

interface SupabaseApi {

    @GET("eco_goals")
    @Headers("Accept-Profile: mobile")
    suspend fun getEcoGoals(): List<EcoGoal>

    @POST("eco_goals")
    @Headers(
        "Content-Type: application/json",
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    suspend fun addEcoGoal(
        @Body goal: EcoGoal
    ): Response<List<EcoGoal>>

    @GET("eco_logs")
    @Headers("Accept-Profile: mobile")
    suspend fun getEcoLogs(): List<EcoLog>

    @POST("eco_logs")
    @Headers(
        "Content-Type: application/json",
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    suspend fun addEcoLog(
        @Body log: EcoLog
    ): Response<List<EcoLog>>

    // UPDATE TARGET
    @PATCH("eco_goals")
    @Headers(
        "Content-Type: application/json",
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    suspend fun updateEcoGoal(
        @Query("id") id: String,
        @Body goal: Map<String, @JvmSuppressWildcards Any>
    ): Response<List<EcoGoal>>

    // DELETE TARGET
    @DELETE("eco_goals")
    @Headers(
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    suspend fun deleteEcoGoal(
        @Query("id") id: String
    ): Response<List<EcoGoal>>

    // UPDATE AKTIVITAS
    @PATCH("eco_logs")
    @Headers(
        "Content-Type: application/json",
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    suspend fun updateEcoLog(
        @Query("id") id: String,
        @Body log: Map<String, @JvmSuppressWildcards Any>
    ): Response<List<EcoLog>>

    // DELETE AKTIVITAS
    @DELETE("eco_logs")
    @Headers(
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    suspend fun deleteEcoLog(
        @Query("id") id: String
    ): Response<List<EcoLog>>
}