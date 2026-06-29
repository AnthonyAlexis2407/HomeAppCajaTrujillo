package com.example.appmobilcajatrujillo.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Cliente Retrofit para el backend FastAPI (Core Mobile).
 *
 * Inyecta automáticamente:
 *  - Content-Type: application/json
 *  - Authorization: Bearer <token> (si hay token guardado)
 *
 * No usa apikey de Supabase — el backend usa JWT Bearer tokens.
 */
object RetrofitClient {

    /** Token JWT del cliente autenticado. Se establece al hacer login. */
    @Volatile
    var authToken: String? = null

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val baseClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .addInterceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
                .addHeader(SupabaseConfig.HEADER_CONTENT, "application/json")

            // Inyectar Bearer token si existe (para endpoints protegidos)
            val token = authToken
            if (!token.isNullOrEmpty()) {
                requestBuilder.addHeader(SupabaseConfig.HEADER_AUTH, "Bearer $token")
            }

            chain.proceed(requestBuilder.build())
        }
        .build()


    /**
     * Recrea las instancias de Retrofit después de la auto-detección de URL.
     * Necesario porque `lazy` solo se evalúa una vez.
     */
    private var _authApi: SupabaseAuthApi? = null
    private var _api: SupabaseApi? = null

    fun getAuthApi(): SupabaseAuthApi {
        if (_authApi == null) {
            _authApi = Retrofit.Builder()
                .baseUrl(SupabaseConfig.BASE_URL)
                .client(baseClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(SupabaseAuthApi::class.java)
        }
        return _authApi!!
    }

    fun getApi(): SupabaseApi {
        if (_api == null) {
            _api = Retrofit.Builder()
                .baseUrl(SupabaseConfig.BASE_URL)
                .client(baseClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(SupabaseApi::class.java)
        }
        return _api!!
    }

    /**
     * Reinicia las instancias de API para que usen la nueva BASE_URL
     * después de la auto-detección. Llamar después de SupabaseConfig.autoDetectBaseUrl().
     */
    fun resetApis() {
        _authApi = null
        _api = null
    }
}