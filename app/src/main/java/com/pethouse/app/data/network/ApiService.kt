package com.pethouse.app.data.network

import com.pethouse.app.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("users/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("users/")
    suspend fun register(@Body request: RegisterRequest): Response<UserResponse>

    @GET("pets/")
    suspend fun getPets(): Response<List<Pet>>

    @GET("pets/{id}")
    suspend fun getPet(@Path("id") id: Int): Response<Pet>



}