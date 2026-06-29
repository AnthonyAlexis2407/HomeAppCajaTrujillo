package com.example.appmobilcajatrujillo.data.remote

import com.example.appmobilcajatrujillo.data.model.AuthResponse
import com.example.appmobilcajatrujillo.data.model.LoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseAuthApi {
    @POST("cliente/login")
    suspend fun login(
        @Body body: LoginRequest
    ): Response<AuthResponse>
}

