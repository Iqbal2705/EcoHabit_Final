
package com.example.mobile_iqbal.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // URL harus ditulis langsung, tanpa tanda [ ] atau ( )
    private const val BASE_URL =
        "https://wgmpcmysknpwwkqmkpwc.supabase.co/rest/v1/"

    // Gunakan Publishable API Key dari Supabase
    private const val API_KEY =
        "sb_publishable_ge3PD7URdwiT3TokGUZ9Rw_tUK-J-sq"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
        redactHeader("apikey")
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("apikey", API_KEY)
                .build()

            chain.proceed(request)
        }
        .addInterceptor(logging)
        .build()

    val api: SupabaseApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApi::class.java)
    }
}
