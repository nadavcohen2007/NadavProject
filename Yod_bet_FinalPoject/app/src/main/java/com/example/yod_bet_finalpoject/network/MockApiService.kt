package com.example.yod_bet_finalpoject.network

import com.example.yod_bet_finalpoject.models.*
import kotlinx.coroutines.delay
import retrofit2.Response

class MockApiService : ApiService {
    companion object {
        private val persistentOrders = mutableListOf<Order>()
        private val tableStates = mutableMapOf<Int, String>()
        private var initialized = false
    }

    private fun initTableStates() {
        if (initialized) return
        for (i in 1..20) {
            tableStates[i] = if (i == 3 || i == 7) "Occupied" else if (i == 5) "Reserved" else "Available"
        }
        initialized = true
    }

    override suspend fun login(request: Map<String, String>): Response<LoginResponse> {
        delay(500) // Simulate network delay
        return Response.success(LoginResponse("mock_token", 1, "Guest", "Customer"))
    }

    override suspend fun register(request: Map<String, String>): Response<User> {
        delay(500)
        return Response.success(User(1, "Guest", "guest@example.com", "Customer"))
    }

    override suspend fun getCategories(): Response<List<Category>> {
        delay(500)
        val categories = listOf(
            Category(1, "Burgers", "https://images.unsplash.com/photo-1571091718767-18b5b1457add?w=500&q=80"),
            Category(2, "Drinks", "https://images.unsplash.com/photo-1544145945-f904253d0c7b?w=500&q=80"),
            Category(3, "Desserts", "https://images.unsplash.com/photo-1563729784474-d77dbb933a9e?w=500&q=80"),
            Category(4, "Pasta", "https://images.unsplash.com/photo-1473093226795-af9932fe5856?w=500&q=80")
        )
        return Response.success(categories)
    }

    override suspend fun getMenuItems(categoryId: Int?): Response<List<MenuItem>> {
        delay(500)
        val allItems = listOf(
            MenuItem(1, 1, "Classic Burger", "Beef patty with cheese, lettuce and tomato.", 12.99, "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800&q=80", true),
            MenuItem(2, 1, "Bacon Royale", "Double patty with crispy bacon and BBQ sauce.", 14.99, "https://images.unsplash.com/photo-1553979459-d2229ba7433b?w=800&q=80", true),
            MenuItem(3, 2, "Cold Brew", "Artisanal cold brew coffee with milk.", 4.50, "https://images.unsplash.com/photo-1517701604599-bb21010360a0?w=800&q=80", true),
            MenuItem(4, 2, "Mojito", "Refreshing mint and lime mocktail.", 6.50, "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=800&q=80", true),
            MenuItem(5, 3, "Chocolate Lava", "Warm cake with a liquid chocolate center.", 8.00, "https://images.unsplash.com/photo-1624353365286-3f8d62daad51?w=800&q=80", true),
            MenuItem(6, 4, "Truffle Pasta", "Tagliatelle with black truffle cream.", 18.00, "https://images.unsplash.com/photo-1473093226795-af9932fe5856?w=500&q=80", true)
        )
        
        val filtered = if (categoryId != null) allItems.filter { it.categoryId == categoryId } else allItems
        return Response.success(filtered)
    }

    override suspend fun placeOrder(token: String, request: CreateOrderRequest): Response<Order> {
        delay(1000)
        val newOrder = Order(
            id = (1000..9999).random(),
            status = "Pending",
            totalPrice = 0.0, // Corrected parameter name
            createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()),
            orderItems = emptyList()
        )
        persistentOrders.add(0, newOrder)
        // Mark table as occupied
        request.tableNumber?.let { tableStates[it] = "Occupied" }
        return Response.success(newOrder)
    }

    override suspend fun getMyOrders(token: String): Response<List<Order>> {
        return Response.success(persistentOrders)
    }

    // Tables Mock
    override suspend fun getTables(token: String): Response<List<Table>> {
        initTableStates()
        val tables = mutableListOf<Table>()
        for (i in 1..20) {
            val status = tableStates[i] ?: "Available"
            tables.add(
                Table(
                    id = i,
                    tableNumber = i,
                    capacity = if (i % 3 == 0) 6 else if (i % 2 == 0) 4 else 2,
                    status = status,
                    positionX = (i % 5) * 150,
                    positionY = (i / 5) * 150,
                    section = if (i <= 10) "Indoor" else "Outdoor",
                    currentTotal = if (status == "Occupied") (50..300).random().toDouble() else null
                )
            )
        }
        return Response.success(tables)
    }

    override suspend fun getSections(token: String): Response<List<String>> {
        return Response.success(listOf("All", "Indoor", "Outdoor"))
    }

    override suspend fun updateTableStatus(token: String, id: Int, status: String): Response<Unit> {
        tableStates[id] = status
        return Response.success(Unit)
    }
}
