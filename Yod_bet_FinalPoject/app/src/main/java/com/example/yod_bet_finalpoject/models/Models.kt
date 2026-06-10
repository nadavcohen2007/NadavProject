package com.example.yod_bet_finalpoject.models

data class User(
    val id: Int,
    val username: String,
    val email: String,
    val role: String
)

data class LoginResponse(
    val token: String,
    val userId: Int,
    val username: String,
    val role: String
)

data class Category(
    val id: Int,
    val name: String,
    val imageUrl: String?
)

data class MenuItem(
    val id: Int,
    val categoryId: Int,
    val name: String,
    val description: String?,
    val price: Double,
    val imageUrl: String?,
    val isAvailable: Boolean
)

data class Order(
    val id: Int,
    val status: String,
    val totalPrice: Double,
    val createdAt: String,
    val orderItems: List<OrderItem>?
)

data class OrderItem(
    val id: Int,
    val menuItemId: Int,
    val quantity: Int,
    val note: String?,
    val priceAtOrder: Double,
    val menuItem: MenuItem?
)

data class CreateOrderRequest(
    val tableNumber: Int?,
    val items: List<CreateOrderItemRequest>
)

data class CreateOrderItemRequest(
    val menuItemId: Int,
    val quantity: Int,
    val note: String?
)
