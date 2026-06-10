package com.example.yod_bet_finalpoject.network

import com.example.yod_bet_finalpoject.models.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Header

interface ApiService {

    // Auth
    @POST("auth/login")
    suspend fun login(@Body request: Map<String, String>): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: Map<String, String>): Response<User>

    // Menu
    @GET("menu/categories")
    suspend fun getCategories(): Response<List<Category>>

    @GET("menu/items")
    suspend fun getMenuItems(@Query("categoryId") categoryId: Int? = null): Response<List<MenuItem>>

    // Orders
    @POST("orders")
    suspend fun placeOrder(
        @Header("Authorization") token: String,
        @Body request: CreateOrderRequest
    ): Response<Order>

    @GET("orders")
    suspend fun getMyOrders(@Header("Authorization") token: String): Response<List<Order>>

    // Tables
    @GET("tables")
    suspend fun getTables(@Header("Authorization") token: String): Response<List<Table>>

    @GET("tables/sections")
    suspend fun getSections(@Header("Authorization") token: String): Response<List<String>>

    @PUT("tables/{id}/status")
    suspend fun updateTableStatus(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body status: String
    ): Response<Unit>
}
