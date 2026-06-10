package com.example.yod_bet_finalpoject.repository

import com.example.yod_bet_finalpoject.models.Table
import com.example.yod_bet_finalpoject.network.RetrofitClient
import retrofit2.Response

class TableRepository {
    private val api = RetrofitClient.instance

    suspend fun getTables(token: String): Response<List<Table>> {
        return api.getTables("Bearer $token")
    }

    suspend fun getSections(token: String): Response<List<String>> {
        return api.getSections("Bearer $token")
    }

    suspend fun updateTableStatus(token: String, tableId: Int, status: String): Response<Unit> {
        return api.updateTableStatus("Bearer $token", tableId, status)
    }
}
